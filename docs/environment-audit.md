# Environment Audit

Audit date: 2026-07-10

## Workspace / Git

- Git repository: VERIFIED, local repo on `main` tracking `origin/main`
- Current branch: `main`
- Remotes: `origin -> https://github.com/time2makecents-ops/AndroidApp.git`

## Machine

- Windows version: VERIFIED, Microsoft Windows 10 Home 10.0.19045 build 19045
- CPU model: VERIFIED, AMD A6-3620 APU with Radeon(tm) HD Graphics, 4 cores / 4 logical processors
- Total RAM: VERIFIED, 16,629,161,984 bytes
- GPU model: VERIFIED, AMD Radeon HD 6530D
- GPU VRAM: VERIFIED, 536,870,912 bytes reported by WMI
- GPU vendor: VERIFIED, AMD
- NVIDIA driver version: NOT REQUIRED, no NVIDIA GPU detected
- CUDA availability in installed PyTorch environment: VERIFIED, `False`
- Free disk space on project drive: VERIFIED, 99.45 GB free on C:

## General Tools

- Git: VERIFIED, `git version 2.53.0.windows.1`
- Python installations: VERIFIED
  - `python`: 3.12.10
  - `py` launcher: VERIFIED
  - `py -0p`: 3.13, 3.12, and 3.10 installations detected
- Python launcher status: VERIFIED
- pip availability: VERIFIED
- uv: MISSING
- FFmpeg: VERIFIED, `8.1.2-full_build-www.gyan.dev`
- Java/JDK: VERIFIED, Temurin JDK 17.0.19 at `C:\Program Files\Eclipse Adoptium\jdk-17.0.19.10-hotspot`
- Android Studio: VERIFIED, `C:\Program Files\Android\Android Studio\bin\studio64.exe`
- Android SDK: VERIFIED, `C:\Users\Accordion to JR\AppData\Local\Android\Sdk`
- ANDROID_HOME / ANDROID_SDK_ROOT: MISSING globally; scripts set them per process
- ADB: VERIFIED, `37.0.0`
- Connected Android devices: VERIFIED, `emulator-5554` present but offline
- Gradle installation: NOT REQUIRED globally; Gradle wrapper generated under `android-app/`
- GitHub CLI: VERIFIED installed
- GitHub CLI auth: MISSING in this Windows profile
- Emulator: VERIFIED installed, `36.6.11.0`

## Project TTS Environment

- Virtual environment: VERIFIED, `.venv` using Python `3.12.10`
- PyTorch: VERIFIED, `2.13.0+cpu`
- Torchaudio: VERIFIED, `2.11.0+cpu`
- TorchCodec: VERIFIED, `0.14.0+cpu`
- NumPy: VERIFIED, `1.26.4`
- SciPy: VERIFIED, `1.14.1`
- Transformers: VERIFIED, `4.57.3`
- `coqui-tts`: VERIFIED, `0.27.5`
- FastAPI: VERIFIED, `0.139.0`
- Uvicorn: VERIFIED, `0.51.0`
- Pydantic: VERIFIED, `2.13.4`
- HTTPX: VERIFIED, `0.28.1`
- SoundFile: VERIFIED, `0.14.0`
- XTTS-v2 model loading: VERIFIED, `tts_models/multilingual/multi-dataset/xtts_v2`
- XTTS-v2 real synthesis: VERIFIED, neutral reference produced a valid WAV
- XTTS-v2 style experimentation: BLOCKED for non-neutral styles until style-specific WAVs are added

## Notes

- The project environment is intentionally CPU-only because the detected AMD Radeon HD 6530D is not a practical supported acceleration target for this Windows setup.
- Android Studio, SDK, platform-tools, build-tools, and an AVD are installed in the user profile.
