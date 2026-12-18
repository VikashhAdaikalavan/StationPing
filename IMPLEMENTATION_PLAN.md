# StationPing implementation plan

The user approved completing the application after selecting colorful Editorial G.

## Constraints

Native Kotlin and Compose, minimum SDK 29, offline alarm, no account or paid API. One active journey, radius 1–20 km, default 5 km. Preserve the approved design and privacy requirements in PROJECT_PROMPT.md.

## Tasks

- [x] Configure a compatible Gradle/Android toolchain and app module.
- [x] Implement pure journey state, Haversine calculation, fix validation and simulator with JVM tests.
- [x] Implement DataStore preferences, recents and interrupted-journey persistence.
- [x] Implement Fused Location foreground service, serialized transitions, notification actions and alarm cleanup.
- [x] Implement colorful Editorial home, destination entry/search, active journey, arrival and settings in Compose.
- [x] Bundle documented destination data and debug simulation controls.
- [x] Build, run tests and lint, then exercise emulator flows and capture screenshots.
- [x] Document measured results, release setup, privacy and remaining physical-device checks.

## Review focus

Cancellation racing a location update must stay cancelled. Process loss must never display false tracking. Stale/out-of-order fixes cannot trigger. Starting inside the radius must ring once. Notification and precise-location denial must remain actionable.

## File responsibilities

Build files configure the app and tests. journey/Journey.kt owns pure transitions and distances. data/AppStore.kt owns local persistence. service/JourneyService.kt owns location and notification lifetime. alarm/AlarmPlayer.kt owns audio and vibration. ui/StationPingApp.kt owns screens and theme. MainActivity.kt owns permission requests. Tests exercise the pure engine and input validation.
