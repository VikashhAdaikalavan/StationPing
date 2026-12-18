param([switch]$CreateKey)
$ErrorActionPreference = "Stop"
$PSNativeCommandUseErrorActionPreference = $true
Set-Location (Split-Path $PSScriptRoot)
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-24'
$jdk = Join-Path $env:JAVA_HOME bin
$tools = '.tools/android-sdk/build-tools/36.0.0'
$vault = '.tools/stationping-signing'
$key = "$vault/release.p12"
$secret = "$vault/password.dpapi"
$prefix = 'dist/1.2.10/StationPing-1.2.10'
New-Item -ItemType Directory -Force dist/1.2.10 | Out-Null
try {
    if ($CreateKey) {
        if (Test-Path $vault) { throw 'Signing directory exists. Refusing to replace it.' }
        New-Item -ItemType Directory $vault | Out-Null
        $env:STATIONPING_SIGN_PASS = [Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
        ConvertTo-SecureString $env:STATIONPING_SIGN_PASS -AsPlainText -Force | ConvertFrom-SecureString | Set-Content $secret
        & "$jdk/keytool.exe" -genkeypair -storetype PKCS12 -keystore $key -alias stationping -keyalg RSA -keysize 3072 -validity 12000 -dname 'CN=StationPing' -storepass:env STATIONPING_SIGN_PASS
    }
    $protected = Get-Content $secret | ConvertTo-SecureString
    $env:STATIONPING_SIGN_PASS = [Net.NetworkCredential]::new('', $protected).Password
    & "$tools/apksigner.bat" sign --ks $key --ks-pass env:STATIONPING_SIGN_PASS --out "$prefix.apk" app/build/outputs/apk/release/app-release-unsigned.apk
    & "$tools/apksigner.bat" verify --print-certs "$prefix.apk"
    & "$jdk/jarsigner.exe" -keystore $key -storepass:env STATIONPING_SIGN_PASS -signedjar "$prefix.aab" app/build/outputs/bundle/release/app-release.aab stationping
    & "$jdk/jarsigner.exe" -verify "$prefix.aab"
    & "$tools/aapt.exe" dump badging "$prefix.apk" | Select-String 'package:|targetSdkVersion|sdkVersion|debuggable'
    Copy-Item app/build/outputs/mapping/release/mapping.txt dist/1.2.10/mapping.txt
    Get-FileHash "$prefix.apk","$prefix.aab","dist/1.2.10/mapping.txt" | ForEach-Object { $_.Hash + '  ' + (Split-Path $_.Path -Leaf) } | Set-Content dist/1.2.10/SHA256.txt
} finally {
    Remove-Item Env:STATIONPING_SIGN_PASS -ErrorAction SilentlyContinue
}
