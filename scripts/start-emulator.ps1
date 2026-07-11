param(
    [string]$AvdName = 'jr_voice_test_api35'
)

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

$sdkRoot = Join-Path $env:LOCALAPPDATA 'Android\Sdk'
$emulator = Join-Path $sdkRoot 'emulator\emulator.exe'

if (-not (Test-Path $emulator)) {
    throw "emulator.exe not found at $emulator"
}

$args = @(
    '-avd', $AvdName,
    '-no-window',
    '-no-audio',
    '-no-snapshot',
    '-no-snapshot-load',
    '-no-snapshot-save',
    '-wipe-data',
    '-gpu', 'swiftshader_indirect'
)

Write-Host "Starting emulator AVD $AvdName"
Start-Process -FilePath $emulator -ArgumentList $args -WindowStyle Hidden
