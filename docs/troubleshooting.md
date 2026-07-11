# Troubleshooting

## `adb devices` shows `offline`

- Reboot the emulator or stop the emulator process and start it again with `.\scripts\start-emulator.ps1`.
- If it still stays offline, use a physical phone for the first install pass.

## Android build fails on SDK mismatch

- Check that `compileSdk` matches an installed platform in `C:\Users\Accordion to JR\AppData\Local\Android\Sdk\platforms`.
- This project currently uses API 36 with build-tools `36.0.0`.

## Service returns cleartext or network errors

- Keep the service on `127.0.0.1` for emulator testing.
- For a physical phone, use a LAN address and `usesCleartextTraffic="true"` only for this local development app.

## XTTS synthesis fails

- Confirm a WAV reference exists under the active voice root.
- Keep the voice reference directories separate by style.
- Reuse the processed WAV copies rather than the raw recordings if resampling becomes unstable on this CPU.
