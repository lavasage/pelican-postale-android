$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
Push-Location $root
try {
    & .\gradlew.bat --offline :app:assembleDebug
    if ($LASTEXITCODE) { throw 'Android build failed' }
    $sdk = if ($env:ANDROID_HOME) { $env:ANDROID_HOME } else { $env:ANDROID_SDK_ROOT }
    $tools = Join-Path $sdk 'build-tools/35.0.0'
    $apk = Join-Path $root 'app/build/outputs/apk/debug/app-debug.apk'
    & "$tools/apksigner.bat" verify --verbose $apk
    if ($LASTEXITCODE) { throw 'Signature verification failed' }
    & "$tools/zipalign.exe" -c -P 16 4 $apk
    if ($LASTEXITCODE) { throw 'APK alignment check failed' }
    $folder = Join-Path $root 'dist'
    New-Item -ItemType Directory -Path $folder -Force | Out-Null
    $destination = Join-Path $folder 'Pelican-Postale-0.13.1.apk'
    Copy-Item -LiteralPath $apk -Destination $destination -Force
    Get-FileHash -Algorithm SHA256 -LiteralPath $destination | Format-List
} finally { Pop-Location }
