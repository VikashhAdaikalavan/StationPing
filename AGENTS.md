# Repository Guidelines

`PROJECT_PROMPT.md` takes precedence over `TOOLING_SETUP.md`. Generate original UI concepts locally or with built-in image generation. External design platforms and inspiration websites are prohibited. Technical documentation and dependency downloads are permitted.

StationPing is a native Android location alarm for train travellers, built with Kotlin and Jetpack Compose. Consult `PLAN.md` for the current phase and `TOOLING.md` before starting work. Install relevant missing skills on demand following `TOOLING_SETUP.md`. Verify each installation and record its version, location, and purpose.

Obtain approval on requirements before implementation and present multiple visual concepts for approval before committing to a major design direction. Record approved decisions in `DESIGN.md`. After significant UI changes, build and launch on an emulator, capture screenshots, compare them with approved references, and refine the interface.

## Project Structure

Use `app/src/main/java/com/stationping/app/` for Kotlin, `app/src/main/assets/` for station data and licenses, and `app/src/main/res/` for fonts and drawables.

Keep alarm decisions separate from location tracking and notification delivery. Pass sample positions into the alarm logic so contributors can test it without a device or a train journey.

## Build, Test, and Development

Use `./gradlew.bat :app:assembleDebug` to build, `./gradlew.bat :app:testDebugUnitTest` for JVM tests and `./gradlew.bat :app:lintDebug` for Android lint. Install on a connected device with `./gradlew.bat :app:installDebug`. Consult README.md for SDK and JDK setup. Keep formatting consistent with .editorconfig.

## Coding Style and Naming

Indent Kotlin with four spaces. Use PascalCase for classes and composables, camelCase for functions and properties, and explicit units such as `distanceMeters`.

## Testing Guidelines

Run Compose tests in `app/src/androidTest` with `./gradlew.bat :app:connectedDebugAndroidTest`. JUnit 4 tests live under app/src/test. Name tests after observable behavior, such as `triggers_once_when_entering_radius`. Cover positions just inside, exactly on, and just outside the alarm boundary. Use synthetic coordinates in fixtures. No numeric coverage threshold is configured.

## Commits and Pull Requests

This workspace has no Git history. As a starting convention, use short imperative commit subjects such as `Prevent duplicate arrival alarms`.

In each pull request, describe the behavior change, link any related issue, and report the checks you ran. Include screenshots for visible changes and reproduction steps for device-specific behavior.
