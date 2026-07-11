from __future__ import annotations

import argparse
import json
import os
import sys
import time
from contextlib import contextmanager
from dataclasses import dataclass, asdict
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))

import service

DEFAULT_SENTENCES = [
    "Someone left the chicken coop open again.",
    "Please send the report by noon.",
]


@dataclass
class ExperimentResult:
    input_text: str
    reference_files: list[str]
    style_selection: str
    generation_settings: dict[str, object]
    output_filename: str | None
    generation_duration_s: float | None
    compute_device: str
    errors: list[str]


@contextmanager
def patched_reference_files(references: list[Path]):
    original = service.reference_files
    service.reference_files = lambda _style: references  # type: ignore[assignment]
    try:
        yield
    finally:
        service.reference_files = original  # type: ignore[assignment]


def all_wav_refs(voice_root: Path) -> list[Path]:
    return sorted(path for path in voice_root.glob("**/*.wav") if path.is_file())


def style_refs(voice_root: Path, style: str) -> list[Path]:
    return sorted(path for path in (voice_root / "jr" / style).glob("*.wav") if path.is_file())


def run_experiment(voice_root: Path, output_root: Path, sentences: list[str]) -> list[ExperimentResult]:
    backend = service.XTTSBackend()
    backend.load()
    results: list[ExperimentResult] = []

    strategies = [
        ("A_neutral_only", style_refs(voice_root, "neutral")),
        ("C_mixed_reference", all_wav_refs(voice_root)),
    ]

    for sentence in sentences:
        for style_name, refs in strategies:
            errors: list[str] = []
            output_name: str | None = None
            duration: float | None = None
            if not refs:
                errors.append("No reference WAVs available")
            else:
                request = service.SpeakRequest(
                    text=sentence,
                    voice="jr",
                    style="neutral",
                    language="en",
                )
                output_dir = output_root / style_name.replace("_", "-")
                output_dir.mkdir(parents=True, exist_ok=True)
                output_path = output_dir / "output.wav"
                start = time.perf_counter()
                with patched_reference_files(refs):
                    try:
                        backend.synthesize(request, output_path)
                        output_name = str(output_path.relative_to(output_root))
                        duration = time.perf_counter() - start
                    except Exception as exc:  # noqa: BLE001 - capture exact synthesis failure in manifest
                        errors.append(str(exc))

            results.append(
                ExperimentResult(
                    input_text=sentence,
                    reference_files=[str(path) for path in refs],
                    style_selection=style_name,
                    generation_settings={
                        "voice": "jr",
                        "style": "neutral",
                        "language": "en",
                        "model": service.MODEL_ID,
                    },
                    output_filename=output_name,
                    generation_duration_s=duration,
                    compute_device="cpu",
                    errors=errors,
                ),
            )

        for style in service.STYLES:
            refs = style_refs(voice_root, style)
            errors = []
            output_name = None
            duration = None
            style_selection = f"B_{style}"
            if not refs:
                errors.append(f"No reference WAVs available for style={style}")
            else:
                request = service.SpeakRequest(
                    text=sentence,
                    voice="jr",
                    style=style,
                    language="en",
                )
                output_dir = output_root / style_selection
                output_dir.mkdir(parents=True, exist_ok=True)
                output_path = output_dir / "output.wav"
                start = time.perf_counter()
                with patched_reference_files(refs):
                    try:
                        backend.synthesize(request, output_path)
                        output_name = str(output_path.relative_to(output_root))
                        duration = time.perf_counter() - start
                    except Exception as exc:  # noqa: BLE001
                        errors.append(str(exc))

            results.append(
                ExperimentResult(
                    input_text=sentence,
                    reference_files=[str(path) for path in refs],
                    style_selection=style_selection,
                    generation_settings={
                        "voice": "jr",
                        "style": style,
                        "language": "en",
                        "model": service.MODEL_ID,
                    },
                    output_filename=output_name,
                    generation_duration_s=duration,
                    compute_device="cpu",
                    errors=errors,
                ),
            )

    return results


def main() -> int:
    parser = argparse.ArgumentParser(description="Run local XTTS style experiments")
    parser.add_argument("--voice-root", type=Path, default=Path(os.getenv("JR_VOICE_ROOT", "cache/voice-processed")))
    parser.add_argument("--output-root", type=Path, default=Path("generated/experiments"))
    parser.add_argument("--sentence", action="append", dest="sentences")
    args = parser.parse_args()

    sentences = args.sentences or DEFAULT_SENTENCES
    timestamp = time.strftime("%Y%m%d-%H%M%S")
    output_root = args.output_root / timestamp
    output_root.mkdir(parents=True, exist_ok=True)

    manifest = {
        "voice_root": str(args.voice_root),
        "output_root": str(output_root),
        "model": service.MODEL_ID,
        "results": [asdict(result) for result in run_experiment(args.voice_root, output_root, sentences)],
    }
    (output_root / "manifest.json").write_text(json.dumps(manifest, indent=2), encoding="utf-8")
    print(json.dumps(manifest, indent=2))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
