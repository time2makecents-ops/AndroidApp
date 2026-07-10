# Verification Report

Updated: 2026-07-10

| Checkpoint | Result | Evidence |
| --- | --- | --- |
| 1. Local XTTS-v2 model loads | VERIFIED PASS | Model `tts_models/multilingual/multi-dataset/xtts_v2` loaded on CPU in `341.4` seconds. |
| 2. Local cloned synthesis | VERIFIED PASS | Neutral private reference produced a valid mono 24 kHz WAV in `74.22` seconds. |
| 3. FastAPI service starts | VERIFIED PASS | Uvicorn started on `127.0.0.1:8765`; startup logs reported application startup complete. |
| 4. API health and voices | VERIFIED PASS | `/health` returned `service_running=true`, CPU device, and XTTS model identifier. `/voices` returned JR plus six styles. |
| 5. API mocked behavior | VERIFIED PASS | `10` automated API tests passed, including caching and failure handling. |
| 6. Real API speech response | VERIFIED PASS | `/speak` returned HTTP `200`, MIME `audio/wav`, and a valid 24 kHz mono WAV of `3.425` seconds. |
| 7. Style-specific experiments | BLOCKED | Only neutral references are currently available; other style directories need recordings. |
| 8. Android build and installation | BLOCKED | Android Studio, SDK, Java/JDK, and ADB were missing during audit. |
| 9. Android end-to-end playback | BLOCKED | Depends on the Android toolchain and a connected emulator or phone. |
| 6. Android build and installation | BLOCKED | Android Studio, SDK, Java/JDK, and ADB were missing during audit. |
| 7. Android end-to-end playback | BLOCKED | Depends on a real reference recording, Android toolchain, and a connected emulator or phone. |

The service is intentionally CPU-only. No public network binding was enabled.
