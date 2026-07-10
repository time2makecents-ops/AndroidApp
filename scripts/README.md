# Scripts

PowerShell helpers:

- `setup-tts.ps1` creates the project venv and installs pinned TTS dependencies.
- `start-tts.ps1` starts the localhost service on `127.0.0.1:8765`.
- `test-tts.ps1` runs the mocked API tests.

Scripts stop on required-command failures and do not open public network ports.
