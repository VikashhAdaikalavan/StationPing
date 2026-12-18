# StationPing 1.0.0

Version code 2 · com.stationping.app · Android 10+ · target API 36

## Release notes

Set a wake-up alarm for a railway station, a bus destination in Tamil Nadu or Karnataka, or a custom location. Search offline, choose a 1–20 km radius and select Frequent, Balanced or Saver location checks. Browse historical train schedules independently of your alarm.

Distances are straight-line estimates. Confirm timetables before travelling. Signal loss, force-stop, power restrictions and audio settings may prevent alerts.

## Distribution

The signed APK is for clean installs. Earlier test builds use a different signing key. Uninstalling deletes settings and recent destinations. For testing upgrades use the debug-signed dist/StationPing.apk. Use the signed AAB for Play internal testing. Retain mapping.txt for crash reports and SHA256.txt for artifact verification.

## Signing continuity

The local PKCS12 key is in .tools/stationping-signing/release.p12. Its password is protected by Windows DPAPI for this user on this computer. Keep this directory out of source control and public releases. Before distribution, back up the key and separately store the recovered password in a password manager. Copying the DPAPI file alone will not allow recovery on another PC.

Use PowerShell 7 on the original machine to copy the password into a trusted password manager with clipboard sync and history disabled. Clear the clipboard immediately after saving.

```powershell
$protected = Get-Content .tools/stationping-signing/password.dpapi | ConvertTo-SecureString
[Net.NetworkCredential]::new('', $protected).Password | Set-Clipboard
```

After rebuilding the version 1.0.0 release outputs, run scripts/sign-v1.ps1 without -CreateKey. Preserve the original signed artifacts. Increase the version code for subsequent uploads.
