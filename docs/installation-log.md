# Installation Log

Date: 2026-07-10

## Verified actions

- Initialized a local Git repository on `main`; no remote was configured.
- Created `.venv` with Python `3.12.10`.
- Installed CPU PyTorch `2.13.0`, Torchaudio `2.11.0`, and TorchCodec `0.14.0`.
- Installed maintained `coqui-tts 0.27.5` and service dependencies.
- Installed shared FFmpeg `8.1.2` using WinGet package `Gyan.FFmpeg.Shared`.
- Diagnosed and pinned NumPy `1.26.4` because NumPy `2.4.6` could not initialize native DLLs on this CPU.
- Diagnosed and pinned Transformers `4.57.3` because Transformers `5.13.0` lacked the symbol imported by Coqui.
- Accepted the non-commercial CPML terms for this personal project.
- Loaded `tts_models/multilingual/multi-dataset/xtts_v2` successfully on CPU in `341.4` seconds.
- Diagnosed the legacy AMD CPU's PyTorch resampling failure and verified that disabling MKLDNN makes Torchaudio resampling pass.
- Generated a real neutral XTTS sample using a private reference: synthesis took `74.22` seconds and produced a `151116` byte WAV.
- Ran a mocked API smoke test successfully.
- Started Uvicorn successfully on `127.0.0.1:8765`; real `/health` and `/voices` checks passed.
- Sent a real `/speak` request through FastAPI successfully: HTTP `200`, `audio/wav`, `164428` bytes, `3.425` seconds.

## Pending

- Add private WAV references under `voices/jr/<style>/`.
- Complete style-specific XTTS experiments and manifest generation.
- Complete Android tool installation, Android build, and end-to-end playback.
