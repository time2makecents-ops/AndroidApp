# Architecture

## Service Layer

- FastAPI exposes `/health`, `/voices`, and `/speak`.
- The XTTS model is loaded once and reused.
- Cached output WAVs are keyed by normalized text, voice, style, language, model ID, and reference-file metadata.

## Voice Layer

- Original recordings live under `voices/jr/<style>/`.
- Processed WAV copies, when needed, live under `cache/voice-processed/`.
- The service only uses reference WAVs and does not mutate originals.

## Android Layer

- `MainActivity` only hosts Compose.
- `JrVoiceViewModel` owns request state and playback state.
- `TtsApiClient` does the HTTP work.
- `PlaybackController` owns `MediaPlayer` and temp-file cleanup.

## Development Modes

- Emulator default: `10.0.2.2`.
- Physical phone: LAN base URL via build property override.
