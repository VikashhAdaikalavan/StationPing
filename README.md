# StationPing

Native Android destination alarms for train and bus journeys, built with Kotlin, Compose and an offline station list. The colorful Editorial design uses cream, peach, sky blue, coral and teal, with an OLED dark theme.

## License

Copyright © 2026 VikashhAdaikalavan. All rights reserved.

You may install and use the [official APK](https://github.com/VikashhAdaikalavan/StationPing/releases/latest) for personal, noncommercial use. Share the release link instead of redistributing the APK. Building, modifying or reusing StationPing requires prior written permission, subject to the exceptions in the [proprietary license](LICENSE).

Third-party [data](DATA_SOURCES.md), [fonts](app/src/main/assets/InstrumentSerif-OFL.txt) and dependencies retain their own terms.

## Development

Minimum Android version is 10 (API 29). The build uses AGP 9.0.1, Gradle 9.1.0 and Java source level 17. This workspace uses Oracle JDK 24.0.2. Install Android SDK platform 36 and build tools 36.0.0.

Set sdk.dir in local.properties to the SDK path. This workspace uses D:/Train alarm tracker/.tools/android-sdk.

PowerShell commands from the project root:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-24'
$env:GRADLE_USER_HOME = Join-Path (Get-Location) '.tools\gradle-home'
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:lintDebug
.\gradlew.bat :app:installDebug
```

The first build downloads dependencies. installDebug requires an emulator or connected device. Launch StationPing from its app icon. Grant precise location and notification access, select a station or enter coordinates, choose a 1–20 km radius, and start a journey.

Android Studio's Kotlin formatter uses .editorconfig. Android lint checks the app. No separate formatter executable is configured.

## Layout

- app/src/main/java/com/stationping/app contains journey logic, service, audio, persistence and Compose UI.
- app/src/main/assets contains the offline station dataset and font license.
- app/src/test contains JVM journey tests.
- DESIGN.md records visual references, and TESTING.md records verification status.

Debug builds provide a configurable journey simulator. See DATA_SOURCES.md for station-data validation limits, PRIVACY.md for data handling, and RELEASE.md for signing and release requirements.

## Testing and packaging

Run `./gradlew.bat :app:connectedDebugAndroidTest` on an emulator to exercise manual entry, background arrival and dismissal. Build optimized unsigned outputs with `./gradlew.bat :app:assembleRelease :app:bundleRelease`.

The local dist folder contains the packaged test builds. StationPing-simulator.apk includes developer controls. Select a destination, open Developer journey simulator and start the simulation. The default trip starts about 12 km away and crosses the 5 km boundary in about 12 seconds. Stop the alarm in the app or notification.

Both test variants use the same application ID. Installing one replaces the other. The unsigned bundle requires publisher signing before distribution.

Install dist/StationPing.apk for regular phone testing. This optimized build uses the local Android debug key and omits simulator controls. File checksums are in dist/SHA256.txt. See RELEASE.md before distribution.

## User manual

[Download the illustrated PDF](docs/StationPing-Guide.pdf) or save the [offline HTML guide](docs/StationPing-Guide.html) to your phone. The dist folder is generated locally and excluded from Git.

## Train, Bus and Anywhere

- **Train** searches offline stations by name or code. Enter MSB or Chennai Beach, select the station, set the radius and start the journey. No train number is required.
- **Bus** searches Tamil Nadu and Karnataka by area name. Try Koramangala, check the district and coordinates, then choose a radius around the area centre. A bus may bypass that point. Use a larger radius if needed.
- **Anywhere** accepts a name and decimal coordinates.

All searches work offline. Timetable times never trigger the alarm. See DATA_SOURCES.md for attribution and limits.

Use the bottom tabs to switch between Train, Bus and Anywhere. The optional Timetable button opens historical schedules for reference only. Browsing a schedule cannot select a destination or change the alarm.

Under Timetable, tap Report a mistake. Choose a category, describe the correction and select Copy report or Review on GitHub. GitHub issues are public. Omit personal and ticket information.
For private submissions, create a Formspree form, then set stationPingFormId in the local Gradle user properties and rebuild. Use the public form ID only. Without this setting the app offers the GitHub draft and clipboard. Test with an owner-controlled inbox before release.

## Location checks

Choose Settings → Location checks. The preference persists and applies during real journeys. Android controls actual delivery. The simulator keeps its own clock.

| Mode | 50 km or more | 20–50 km | Under 20 km |
|---|---:|---:|---:|
| Frequent | 15 s | 10 s | 5 s |
| Balanced (default) | 60 s | 30 s | 15 s |
| Saver | 120 s | 60 s | 30 s |

Initial acquisition and the last 10 km before the alarm boundary use 5-second requests in every mode. Longer intervals mean less frequent distance updates. Battery savings vary by device.
Version 1.0.0 release preparation and signing continuity are documented in docs/RELEASE-1.0.0.md.
Station search ignores case, spacing and punctuation. Exact matches rank first. Check the displayed station code before selecting a suggested match. Clearing a timetable filter restores route order.
Find your train stops supports fuzzy train names such as Charminr and partial numbers such as 1276. Exact numbers appear first. Confirm the train number before choosing among similar results.

## Direct APK updates (1.1.0)

Open Settings and scroll to Check for updates. Automatic checks are off by default. When enabled, the app checks on foreground entry after 24 hours since the last successful check. Failed checks can retry on later opens. No background polling. The app skips checks during journeys.

Tap Download to fetch the signed APK from the latest stable GitHub release. Tap Install and follow Android prompts. If Android asks, allow installs from StationPing, return and tap Install again. An expired cache file needs another download. Simulator builds use a different signing key and cannot install release updates.

## Journey reliability (1.2.0)

- Choose a destination and radius. Check alarm volume, precise location, notifications and any battery warnings. Start the journey while StationPing is visible.
- Tap **Set a wake-up time** before starting. Allow Android's Alarms & reminders access if prompted, then check the date and time. The alarm rings near your destination or at the chosen time, whichever comes first. Tracking then stops. A scheduled wake-up does not confirm arrival.
- Away from the final 10 km before the boundary, fast travel and reduced accuracy shorten the check interval. Stationary devices may check less often within the selected mode's maximum interval.
- After a missed location check, StationPing retries after two minutes and warns after five minutes without an accurate fix. An accepted fix clears the warning.
- Removing the app from Recents normally leaves the foreground service running. Android may restore it after process loss. If interrupted, reopen the app to resume or discard. After reboot, open the notification and start a new journey if you need to set another backup time.
- Force stop, revoked permissions, battery restrictions or a powered-off device can prevent alerts. Keep a separate clock alarm for critical trips.
