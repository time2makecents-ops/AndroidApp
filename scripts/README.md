# Scripts

PowerShell helpers:

- `setup-tts.ps1` creates the project venv and installs pinned TTS dependencies.
- `start-tts.ps1` starts the localhost service on `127.0.0.1:8765`.
- `test-tts.ps1` runs the mocked API tests.
- `build-android.ps1` builds the Android debug APK with the Gradle wrapper.
- `install-android.ps1` installs the APK to a connected device.
- `start-emulator.ps1` launches the local emulator AVD.

Scripts stop on required-command failures and do not open public network ports.
