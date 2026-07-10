$ErrorActionPreference = "Stop"
Set-StrictMode -Version Latest

$root = Split-Path -Parent $PSScriptRoot
Set-Location $root
$env:PYTHONPATH = Join-Path $root "tts-service"
& (Join-Path $root ".venv\Scripts\python.exe") -m pytest -q tests
if ($LASTEXITCODE -ne 0) { throw "TTS tests failed" }
