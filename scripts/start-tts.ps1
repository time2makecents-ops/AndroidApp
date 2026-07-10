$ErrorActionPreference = "Stop"
Set-StrictMode -Version Latest

$root = Split-Path -Parent $PSScriptRoot
Set-Location $root
$python = Join-Path $root ".venv\Scripts\python.exe"
if (-not (Test-Path $python)) { throw "Missing .venv. Run scripts\setup-tts.ps1 first." }
if (-not (Get-Command ffmpeg -ErrorAction SilentlyContinue)) { throw "FFmpeg is not available on PATH." }

$env:TTS_HOME = Join-Path $root "cache\tts-models"
$env:COQUI_TOS_AGREED = "1"
$processed = Join-Path $root "cache\voice-processed"
$env:JR_VOICE_ROOT = if (Test-Path $processed) { $processed } else { Join-Path $root "voices" }

Write-Host "Starting JR XTTS-v2 on http://127.0.0.1:8765"
& $python -m uvicorn --app-dir (Join-Path $root "tts-service") service:app --host 127.0.0.1 --port 8765
