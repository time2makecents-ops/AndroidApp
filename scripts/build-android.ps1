param(
    [string]$ApiBaseUrl = $env:JR_TTS_BASE_URL
)

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

$repoRoot = Resolve-Path (Join-Path $PSScriptRoot '..')
$androidRoot = Join-Path $repoRoot 'android-app'
$sdkRoot = Join-Path $env:LOCALAPPDATA 'Android\Sdk'
$javaHome = 'C:\Program Files\Eclipse Adoptium\jdk-17.0.19.10-hotspot'

if (-not (Test-Path $javaHome)) {
    throw "JDK 17 not found at $javaHome"
}
if (-not (Test-Path $sdkRoot)) {
    throw "Android SDK not found at $sdkRoot"
}

$env:JAVA_HOME = $javaHome
$env:ANDROID_HOME = $sdkRoot
$env:ANDROID_SDK_ROOT = $sdkRoot
$env:PATH = "$javaHome\bin;$sdkRoot\platform-tools;$env:PATH"

$args = @('-p', $androidRoot, ':app:assembleDebug')
if (-not [string]::IsNullOrWhiteSpace($ApiBaseUrl)) {
    $args = @("-PjrTtsBaseUrl=$ApiBaseUrl") + $args
}

Write-Host "Building Android debug APK from $androidRoot"
& (Join-Path $androidRoot 'gradlew.bat') @args
