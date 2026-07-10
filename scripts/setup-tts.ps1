$ErrorActionPreference = "Stop"
Set-StrictMode -Version Latest

$root = Split-Path -Parent $PSScriptRoot
Set-Location $root
$python = Join-Path $root ".venv\Scripts\python.exe"

if (-not (Test-Path $python)) {
    py -3.12 -m venv (Join-Path $root ".venv")
}

& $python -m pip install -r (Join-Path $root "tts-service\requirements.txt")
if ($LASTEXITCODE -ne 0) { throw "TTS dependency installation failed" }

if (-not (Get-Command ffmpeg -ErrorAction SilentlyContinue)) {
    throw "FFmpeg is required. Install the shared Windows build before continuing."
}

Write-Host "TTS environment is ready: $python"
