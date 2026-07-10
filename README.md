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
$env:TTS_HOME = "$PWD\cache\tts-models"
$env:COQUI_TOS_AGREED = "1"
uvicorn --app-dir tts-service service:app --host 127.0.0.1 --port 8765
```

Then check `http://127.0.0.1:8765/health`. Add your private WAV recordings
under `voices/jr/<style>/` before calling `/speak`.

## Status

- Environment audit: done
- Tool installation: XTTS Python environment and FFmpeg installed; Android tools pending
- XTTS model: loaded successfully on CPU
- XTTS real synthesis: waiting for private reference recordings
- XTTS service: mocked API smoke test passed; full voice test pending recordings
- Android app: not started
