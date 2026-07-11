from __future__ import annotations

import os
import sys
from pathlib import Path

import pytest

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "tts-service"))

import service


def _reference_candidates() -> list[Path]:
    roots = [
        Path(os.getenv("JR_VOICE_ROOT", "cache/voice-processed")) / "jr" / "neutral",
        Path("voices") / "jr" / "neutral",
    ]
    candidates: list[Path] = []
    for root in roots:
        candidates.extend(sorted(root.glob("*.wav")))
    return [path for path in candidates if path.is_file()]


@pytest.mark.skipif(os.getenv("RUN_REAL_XTTS") != "1", reason="Set RUN_REAL_XTTS=1 to run the live XTTS integration test")
def test_real_xtts_synthesizes_audio(tmp_path):
    refs = _reference_candidates()
    if not refs:
        pytest.skip("No WAV voice references are available")

    backend = service.XTTSBackend()
    request = service.SpeakRequest(
        text="Testing the local XTTS pipeline.",
        voice="jr",
        style="neutral",
        language="en",
    )
    output = tmp_path / "real-xtts.wav"
    backend.synthesize(request, output)

    assert output.exists()
    assert output.stat().st_size > 44
