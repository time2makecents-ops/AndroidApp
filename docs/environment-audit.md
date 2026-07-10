# Environment Audit

Audit date: 2026-07-10

## Workspace / Git

- Git repository: MISSING at audit start, then initialized locally for this project scaffold
- Current branch: `main`
- Remotes: none

## Machine

- Windows version: VERIFIED, Microsoft Windows 10 Home 10.0.19045 build 19045
- CPU model: VERIFIED, AMD A6-3620 APU with Radeon(tm) HD Graphics, 4 cores / 4 logical processors
- Total RAM: VERIFIED, 16,239,416 KB visible memory
- GPU model: VERIFIED, AMD Radeon HD 6530D
- GPU VRAM: VERIFIED, 536,870,912 bytes reported by WMI
- GPU vendor: VERIFIED, AMD
- NVIDIA driver version: NOT REQUIRED, no NVIDIA GPU detected
- CUDA availability in installed PyTorch environment: VERIFIED, `False`; PyTorch `2.13.0+cpu` selected
- Free disk space on project drive: VERIFIED, 108.14 GB free on C:

## General Tools

- Git: VERIFIED, `git version 2.53.0.windows.1`
- Python installations: VERIFIED
  - `python`: 3.12.10 at `C:\\Users\\Accordion to JR\\AppData\\Local\\Programs\\Python\\Python312\\python.exe`
  - `py` launcher: VERIFIED
  - `py -0p`: 3.13, 3.12, and 3.10 installations detected
- Python launcher status: VERIFIED
- pip availability: VERIFIED
  - Python 3.12 pip: 26.1
  - Python 3.10 pip: 23.0.1
- venv support: VERIFIED
- uv: MISSING
- FFmpeg: VERIFIED after installation, shared build `8.1.2` from WinGet (`Gyan.FFmpeg.Shared`)
- Java/JDK: MISSING
- Android Studio: MISSING
- Android SDK: MISSING
- ANDROID_HOME / ANDROID_SDK_ROOT: MISSING
- ADB: MISSING
- Connected Android devices: UNABLE TO VERIFY, adb not installed
- Gradle installation: MISSING
- GitHub CLI: MISSING
- GitHub CLI auth: NOT REQUIRED

## Project TTS Environment

- Virtual environment: VERIFIED, `.venv` using Python `3.12.10`
- PyTorch: VERIFIED, `2.13.0+cpu`
- Torchaudio: VERIFIED, `2.11.0+cpu`
- TorchCodec: VERIFIED, `0.14.0+cpu`, with FFmpeg shared DLLs
- NumPy: VERIFIED, `1.26.4`; the newer `2.4.6` failed native DLL initialization on this CPU
- SciPy: VERIFIED, `1.14.1`
- Transformers: VERIFIED, `4.57.3`; required because `5.13.0` removed a symbol imported by Coqui
- `coqui-tts`: VERIFIED, `0.27.5`
- FastAPI: VERIFIED, `0.139.0`
- Uvicorn: VERIFIED, `0.51.0`
- Pydantic: VERIFIED, `2.13.4`
- HTTPX: VERIFIED, `0.28.1`
- SoundFile: VERIFIED, `0.14.0`
- XTTS-v2 model loading: VERIFIED, model identifier `tts_models/multilingual/multi-dataset/xtts_v2`; CPU load time `341.4` seconds
- XTTS-v2 real synthesis: BLOCKED, no private WAV reference recording has been added yet

## Python Packages in Default Python 3.12

- `torch`: MISSING
- `TTS`: MISSING
- `fastapi`: VERIFIED
- `uvicorn`: VERIFIED
- `pydantic`: VERIFIED
- `httpx`: MISSING

## Notes

- Python package checks above were performed against the default Python 3.12 interpreter.
- The installed `fastapi`, `uvicorn`, and `pydantic` packages are in the user-site for Python 3.12, so an isolated virtual environment is still required.
- The project environment is intentionally CPU-only because the detected AMD Radeon HD 6530D is not a practical supported acceleration target for this Windows setup.
