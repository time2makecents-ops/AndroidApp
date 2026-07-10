# TTS Service

The service uses the maintained `coqui-tts` package and the exact model
`tts_models/multilingual/multi-dataset/xtts_v2`.

Run from the project root after activating `.venv`:

```powershell
$env:TTS_HOME = "$PWD\cache\tts-models"
$env:COQUI_TOS_AGREED = "1"
uvicorn --app-dir tts-service service:app --host 127.0.0.1 --port 8765
```

The initial model load is CPU-only and can take several minutes on this
machine. Put private WAV references in `voices/jr/<style>/`; the service
never logs their contents or exposes their paths through the API.

Endpoints:

- `GET /health`
- `GET /voices`
- `POST /speak`

Use `python tts-service/validate_voices.py` to inspect recordings without
modifying the originals.
