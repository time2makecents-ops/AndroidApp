# Installation Log

Date: 2026-07-10

## Verified actions

- Initialized a local Git repository on `main` and pushed it to `origin`.
- Created `.venv` with Python `3.12.10`.
- Installed CPU PyTorch `2.13.0`, Torchaudio `2.11.0`, and TorchCodec `0.14.0`.
- Installed maintained `coqui-tts 0.27.5` and service dependencies.
- Installed shared FFmpeg `8.1.2` using WinGet package `Gyan.FFmpeg.Shared`.
- Installed Temurin JDK 17.0.19 under `C:\Program Files\Eclipse Adoptium\jdk-17.0.19.10-hotspot`.
- Installed Android Studio `2026.1.1.10` under `C:\Program Files\Android\Android Studio`.
- Installed Android SDK command-line tools, platform-tools, build-tools `36.0.0`, platform `android-36`, and emulator/system-image packages under `C:\Users\Accordion to JR\AppData\Local\Android\Sdk`.
- Accepted the non-commercial CPML terms for this personal project.
- Loaded `tts_models/multilingual/multi-dataset/xtts_v2` successfully on CPU in `341.4` seconds.
- Diagnosed the legacy AMD CPU's PyTorch resampling failure and verified that disabling MKLDNN makes Torchaudio resampling pass.
- Generated a real neutral XTTS sample using a private reference: synthesis took `74.22` seconds and produced a `151116` byte WAV.
- Ran a mocked API smoke test successfully.
- Started Uvicorn successfully on `127.0.0.1:8765`; real `/health` and `/voices` checks passed.
- Sent a real `/speak` request through FastAPI successfully: HTTP `200`, `audio/wav`, `164428` bytes, `3.425` seconds.
- Generated the Gradle wrapper for `android-app/` and built `:app:assembleDebug` successfully.
- Created a local emulator AVD `jr_voice_test_api35`, but it remains `offline` in `adb devices` on this machine.

## Pending

- Add private WAV references under `voices/jr/<style>/` for style-specific testing.
- Complete emulator boot or connect a physical phone for `adb install` and on-device playback.
- Finish style-specific XTTS experiment outputs and manifest generation.
