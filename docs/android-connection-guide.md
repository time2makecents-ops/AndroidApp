# Android Connection Guide

## Emulator

- The app defaults to `http://10.0.2.2:8765/`.
- Start the local TTS service first.
- The local emulator AVD on this machine currently stays `offline` in `adb devices`.
- If it later boots, install with:

```powershell
.\scripts\install-android.ps1
```

## Physical Phone

- Put the phone and PC on the same Wi-Fi network.
- Run the service bound only to the LAN interface when needed:

```powershell
uvicorn --app-dir tts-service service:app --host 0.0.0.0 --port 8765
```

- Open Windows Firewall only for the specific port if required.
- Rebuild the Android app with a LAN base URL override:

```powershell
.\scripts\build-android.ps1 -ApiBaseUrl http://<pc-lan-ip>:8765/
```

## Device Checks

1. Confirm `adb devices` shows the phone as `device`.
2. Verify `GET /health` from the phone path before trying `/speak`.
3. Keep the service private to your LAN.
