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
Travel update: 12 JVM tests and 3 Android 16 emulator tests passed. For train 12001 the test excludes BPL and SUW, retains NDLS and selects JHS. Bus district selection and background simulated arrival passed. Lint reported 0 errors and 6 warnings.
Bottom navigation update passed 12 JVM and 4 emulator tests, including lowercase msb on 40514 and preservation of MSB · CHENNAI BEACH across a Bus round trip. Lint reported 0 errors and 6 warnings.
Direct station search passed 12 unit tests and 4 emulator tests. Searching msb without a train number selected Chennai Beach. Viewing train 12001 and returning preserved MSB and 6 km.
Origin display verified for 12001, BPL at 14:40 in the historical archive. All 12 unit and 4 emulator tests passed.
Charminar update verified 19 entries per direction and HYB/TBM endpoints in the generated archive. All 12 unit tests and 4 emulator tests passed.
Report form verified on API 36 for train prefill, required fields, cancellation and alarm preservation. No public issue submitted. All 4 device tests and 12 unit tests passed.
Reviewed selected Chennai Beach in light and dark modes and the dark settings screen. Four emulator tests and 12 unit tests passed.
Location checks passed 13 JVM tests and 5 emulator tests, including the boundary override and reopening Saver settings. Battery savings have not been measured on physical devices.
Version 1.0.0 (2) passed 13 JVM and 5 debug instrumentation tests on API 36. Release lint reported zero errors and five UseKtx suggestions. APK signature, package metadata and AAB JAR signature verified. Physical release testing pending.
Version 1.0.1 passed 13 JVM and 5 emulator tests. Reviewed train, timetable and dark settings screenshots.
1.0.3 passed 15 JVM and five emulator tests. Search fixtures cover code priority, spacing, transpositions, missing letters and unrelated queries.
1.0.4 passed 17 JVM and six emulator tests including fuzzy train search and selecting 12760.
