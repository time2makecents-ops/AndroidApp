# Voice Recording Guide

Record your own voice in a quiet room and keep the original files unchanged.
The app uses style-specific reference sets; XTTS-v2 does not provide a
guaranteed built-in `emotion="angry"` control.

## Directory layout

Put recordings in `voices/jr/<style>/`, where `<style>` is one of:

`neutral`, `happy`, `sad`, `angry`, `excited`, `calm`

Multiple recordings per style are supported. M4A recordings are acceptable
as originals; the setup creates ignored 22.05 kHz mono WAV copies for XTTS.

## Recording practice

- Keep the microphone at a consistent distance and angle, roughly 15 to 30 cm away.
- Use a quiet room with soft furnishings; avoid fans, traffic, HVAC noise, and echo.
- Set input gain conservatively. Peaks should not hit 0 dBFS or sound distorted.
- Speak naturally and leave a short pause at the beginning and end.
- Aim for several clean clips of roughly 5 to 30 seconds each.
- Include varied phonetic patterns: numbers, names, short questions, consonant-heavy phrases, and normal conversational sentences.
- Perform the intended emotion genuinely but moderately; exaggerated acting can reduce usefulness as a style reference.
- Keep transcripts exact if you record transcripts for later evaluation.
- Record each style separately. Do not assume mixing all emotions produces controllable emotion.

Run the validator before synthesis:

```powershell
.\.venv\Scripts\python.exe tts-service\validate_voices.py cache\voice-processed\jr
```

The validator reports format, sample rate, channels, duration, clipping, and
near-silence indicators. It never modifies original recordings.
