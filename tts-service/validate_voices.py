from __future__ import annotations

import argparse
import json
import math
import wave
from pathlib import Path


def inspect_wav(path: Path) -> dict[str, object]:
    with wave.open(str(path), "rb") as wav:
        channels = wav.getnchannels()
        sample_rate = wav.getframerate()
        frames = wav.getnframes()
        sample_width = wav.getsampwidth()
        raw = wav.readframes(frames)
    duration = frames / sample_rate if sample_rate else 0
    max_sample = (1 << (sample_width * 8 - 1)) - 1 if sample_width else 1
    samples = [int.from_bytes(raw[i : i + sample_width], "little", signed=True) for i in range(0, len(raw), sample_width)]
    peak = max((abs(sample) for sample in samples), default=0) / max_sample
    rms = math.sqrt(sum(sample * sample for sample in samples) / len(samples)) / max_sample if samples else 0
    return {
        "file": str(path),
        "format": "WAV",
        "sample_rate": sample_rate,
        "channels": channels,
        "duration_seconds": round(duration, 3),
        "peak": round(peak, 6),
        "clipping": peak >= 0.999,
        "near_silence": rms < 0.01,
    }


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("root", nargs="?", type=Path, default=Path(__file__).resolve().parents[1] / "voices" / "jr")
    args = parser.parse_args()
    files = sorted(args.root.rglob("*.wav"))
    print(json.dumps([inspect_wav(path) for path in files], indent=2))


if __name__ == "__main__":
    main()
