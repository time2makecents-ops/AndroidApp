from __future__ import annotations

import hashlib
import json
import logging
import os
import tempfile
import threading
import time
from pathlib import Path
from typing import Any, Callable

from fastapi import FastAPI, HTTPException, Request
from fastapi.responses import FileResponse, JSONResponse
from pydantic import BaseModel, Field, field_validator

LOGGER = logging.getLogger("jr-tts")
MODEL_ID = "tts_models/multilingual/multi-dataset/xtts_v2"
VOICE = "jr"
STYLES = ("neutral", "happy", "sad", "angry", "excited", "calm")
LANGUAGES = ("en",)
MAX_TEXT_LENGTH = int(os.getenv("JR_TTS_MAX_TEXT_LENGTH", "1000"))
ROOT = Path(__file__).resolve().parents[1]
VOICE_ROOT = Path(os.getenv("JR_VOICE_ROOT", str(ROOT / "voices"))).resolve()
CACHE_ROOT = ROOT / "cache" / "tts-audio"


class SpeakRequest(BaseModel):
    text: str = Field(min_length=1, max_length=MAX_TEXT_LENGTH)
    voice: str = VOICE
    style: str = "neutral"
    language: str = "en"

    @field_validator("text", "voice", "style", "language")
    @classmethod
    def strip_values(cls, value: str) -> str:
        return value.strip()


class TTSFailure(RuntimeError):
    pass


class VoiceUnavailable(TTSFailure):
    pass


class XTTSBackend:
    def __init__(self, model_factory: Callable[[str], Any] | None = None) -> None:
        self._model_factory = model_factory
        self._model: Any | None = None
        self._load_error: str | None = None
        self._lock = threading.Lock()

    @property
    def loaded(self) -> bool:
        return self._model is not None

    @property
    def load_error(self) -> str | None:
        return self._load_error

    def load(self) -> None:
        if self._model is not None:
            return
        with self._lock:
            if self._model is not None:
                return
            try:
                import torch

                # This legacy AMD CPU fails PyTorch's MKLDNN conv1d primitive.
                torch.backends.mkldnn.enabled = False
                if self._model_factory is None:
                    from TTS.api import TTS

                    self._model_factory = TTS
                self._model = self._model_factory(MODEL_ID).to("cpu")
                self._load_error = None
            except Exception as exc:
                self._load_error = str(exc)
                LOGGER.exception("XTTS model loading failed")
                raise TTSFailure("XTTS-v2 model could not be loaded") from exc

    def synthesize(self, request: SpeakRequest, output_path: Path) -> None:
        self.load()
        references = reference_files(request.style)
        if not references:
            raise VoiceUnavailable(
                f"No WAV reference recordings found for voice={VOICE}, style={request.style}"
            )
        with self._lock:
            try:
                self._model.tts_to_file(
                    text=request.text,
                    file_path=str(output_path),
                    speaker_wav=[str(path) for path in references],
                    language=request.language,
                    split_sentences=True,
                )
            except Exception as exc:
                LOGGER.exception("XTTS synthesis failed")
                raise TTSFailure("XTTS-v2 synthesis failed") from exc


def reference_files(style: str) -> list[Path]:
    style_root = (VOICE_ROOT / VOICE / style).resolve()
    if VOICE_ROOT.resolve() not in style_root.parents:
        raise VoiceUnavailable("Invalid voice reference path")
    return sorted(path for path in style_root.glob("*.wav") if path.is_file())


def voice_profile_version(style: str) -> list[dict[str, Any]]:
    return [
        {"name": path.name, "size": path.stat().st_size, "mtime_ns": path.stat().st_mtime_ns}
        for path in reference_files(style)
    ]


def cache_key(request: SpeakRequest) -> str:
    payload = {
        "text": " ".join(request.text.split()),
        "voice": request.voice,
        "style": request.style,
        "language": request.language,
        "model": MODEL_ID,
        "profile": voice_profile_version(request.style),
    }
    return hashlib.sha256(json.dumps(payload, sort_keys=True).encode("utf-8")).hexdigest()


def available_voices() -> dict[str, list[str]]:
    return {VOICE: list(STYLES)}


def create_app(backend: XTTSBackend | None = None) -> FastAPI:
    app = FastAPI(title="JR XTTS-v2 Service", version="0.1.0")
    app.state.backend = backend or XTTSBackend()
    app.state.started_at = time.time()

    @app.exception_handler(TTSFailure)
    async def tts_failure_handler(_: Request, exc: TTSFailure) -> JSONResponse:
        status = 503 if isinstance(exc, (VoiceUnavailable,)) else 500
        return JSONResponse(status_code=status, content={"error": str(exc)})

    @app.get("/health")
    def health() -> dict[str, Any]:
        backend = app.state.backend
        return {
            "service_running": True,
            "model_loaded": backend.loaded,
            "model_identifier": MODEL_ID,
            "compute_device": "cpu",
            "model_load_error": backend.load_error,
        }

    @app.get("/voices")
    def voices() -> dict[str, Any]:
        return {"voices": available_voices(), "reference_counts": {style: len(reference_files(style)) for style in STYLES}}

    @app.post("/speak")
    def speak(request: SpeakRequest) -> FileResponse:
        if request.voice not in (VOICE,):
            raise HTTPException(status_code=422, detail="Unsupported voice")
        if request.style not in STYLES:
            raise HTTPException(status_code=422, detail="Unsupported style")
        if request.language not in LANGUAGES:
            raise HTTPException(status_code=422, detail="Unsupported language")

        CACHE_ROOT.mkdir(parents=True, exist_ok=True)
        key = cache_key(request)
        cached = CACHE_ROOT / f"{key}.wav"
        if cached.is_file() and cached.stat().st_size > 44:
            return FileResponse(cached, media_type="audio/wav", filename="jr-xtts.wav")

        temp_path: Path | None = None
        try:
            with tempfile.NamedTemporaryFile(prefix="jr-xtts-", suffix=".wav", dir=CACHE_ROOT, delete=False) as handle:
                temp_path = Path(handle.name)
            app.state.backend.synthesize(request, temp_path)
            os.replace(temp_path, cached)
            temp_path = None
            return FileResponse(cached, media_type="audio/wav", filename="jr-xtts.wav")
        finally:
            if temp_path is not None:
                temp_path.unlink(missing_ok=True)

    return app


app = create_app()
