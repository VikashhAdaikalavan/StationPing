# StationPing test strategy

## Automated verification

Use JVM tests for Haversine reference distances, identical points, poles, antimeridian crossings and invalid coordinates. Test exact radius boundaries, approach and departure, starting inside, duplicate and out-of-order fixes, stale timestamps and poor accuracy.

Exercise every state transition, cancellation races, permission denial, service interruption and alarm dismissal using injected clocks and fake location/audio interfaces. Verify persisted state and one alarm effect per journey.

## Simulator and devices

Provide a debug-only simulator with start/destination coordinates, speed, accuracy and signal interruption controls. Include repeated radius crossings and a high-speed approach.

Instrument Compose accessibility and main flows. Test Android 10, permission behavior on Android 12/13, foreground service restrictions on Android 14+, and the current supported release. Run locked-screen, background, offline, battery-saver, silent, DND, Bluetooth and long-journey scenarios. Add manufacturer devices before release.

## Visual and battery checks

Compare emulator captures against the approved concept in light and dark modes, large font settings and narrow screens. Verify contrast, touch targets, TalkBack order and reduced motion.

Measure battery drain against a matched idle baseline on the same device, recording duration, fix rates, screen state and power mode. Establish targets after baseline measurements.

## Results

All 12 JUnit journey tests passed. Android lint reported zero errors and 13 warnings about dependency versions and Kotlin extensions. The debug APK and optimized unsigned release bundle built successfully.

The Android 16 API 36 emulator passed the Compose journey test. It entered manual coordinates, started the simulator, moved the activity to the background, observed the alarm, reopened the app and dismissed it. The final run took 21.365 seconds. See [active tracking](screenshots/verified-active.png) and [arrival with notification](screenshots/verified-arrival.png).

A separate screen-off simulation with MYSORE JN showed a Stop alarm notification and arrival at 4.8 km within the 5 km radius. This verifies simulated state and notification presentation. Real GPS delivery, audible playback, vibration and battery performance still need physical testing. Permission denial and process interruption need device coverage.

Gradle reports are under app/build/reports/tests/testDebugUnitTest and app/build/reports/androidTests/connected/debug.

On December 18, the optimized release APK passed release lint and APK signature verification. The local debug key signs this test copy. Installation and cold launch succeeded on API 36. The home screen displayed the 5 km radius, search, recents, manual entry and alarm controls. The automated journey used the simulator build.
