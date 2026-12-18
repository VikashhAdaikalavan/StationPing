# StationPing

Native Android destination alarms for train and bus journeys, built with Kotlin, Compose and an offline station list. The colorful Editorial design uses cream, peach, sky blue, coral and teal, with an OLED dark theme.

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
