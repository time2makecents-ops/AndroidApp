# JR Voice Test

Local XTTS-v2 speech service plus a simple Android client for personal voice testing.

## Current layout

- `android-app/`
- `tts-service/`
- `app/`
- `tests/`
- `voices/jr/{neutral,happy,sad,angry,excited,calm}/`
- `generated/`
- `cache/`
- `docs/`
- `scripts/`

## Voice samples

Put private recordings under `voices/jr/<style>/`. Audio files are ignored by Git.

## Shortest path

```powershell
.\.venv\Scripts\Activate.ps1
.\scripts\start-tts.ps1
.\scripts\build-android.ps1
.\scripts\install-android.ps1
```

Then check `http://127.0.0.1:8765/health`. For emulator testing, the app defaults to `10.0.2.2`; for a physical phone, pass `-ApiBaseUrl http://<pc-lan-ip>:8765/` to `scripts\build-android.ps1`.

## Status

- Environment audit: done
- Tool installation: XTTS Python environment, Android toolchain, and FFmpeg installed
- XTTS model: loaded successfully on CPU
- XTTS real synthesis: pass for neutral reference
- XTTS service: mocked API smoke test passed; real API smoke test passed
- Android app: built successfully; install remains blocked until a device or booted emulator is available
