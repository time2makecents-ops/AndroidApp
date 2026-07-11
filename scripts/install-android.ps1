param(
    [string]$ApkPath = (Join-Path (Resolve-Path (Join-Path $PSScriptRoot '..')).Path 'android-app\app\build\outputs\apk\debug\app-debug.apk'),
    [string]$DeviceSerial
)

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

$sdkRoot = Join-Path $env:LOCALAPPDATA 'Android\Sdk'
$adb = Join-Path $sdkRoot 'platform-tools\adb.exe'

if (-not (Test-Path $adb)) {
    throw "adb not found at $adb"
}
if (-not (Test-Path $ApkPath)) {
    throw "APK not found at $ApkPath"
}

$devices = & $adb devices
$connected = @($devices | Select-String "device$").Count
if ($connected -eq 0) {
    throw "No connected Android devices are available."
}

$installArgs = @('install', '-r')
if (-not [string]::IsNullOrWhiteSpace($DeviceSerial)) {
    $installArgs += @('-s', $DeviceSerial)
}
$installArgs += $ApkPath

Write-Host "Installing $ApkPath"
& $adb @installArgs
