# StationPing architecture proposal

## Structure

Use one Android app module initially with packages for ui, theme, viewmodel, journey, location, service, alarm, destinations, persistence and notifications. Kotlin, Compose, customized Material 3, MVVM, Coroutines, StateFlow, DataStore and Gradle Kotlin DSL follow the brief. Minimum SDK is 29.

Compose observes ViewModels. A service-owned journey coordinator serializes state changes and exposes StateFlow. Pure Haversine and trigger logic accept injected fixes and a clock. The debug location simulator implements the same location source contract as Fused Location Provider. Keep simulator entry points out of release builds.

DataStore holds preferences, recents and a compact journey record. Use atomic updates and a journey identifier to ignore late events from previous journeys. Persist transitions before notification or playback effects. Reconcile persisted active state with actual service availability on launch.

## States

IDLE → ACQUIRING_LOCATION → TRACKING → ALARM_TRIGGERED → COMPLETED.
Acquiring and tracking may enter LOCATION_UNAVAILABLE and recover on a qualifying fix.
Any active journey may enter CANCELLED. Service loss leads to INTERRUPTED.
Location loss does not silence an already triggered alarm.

## Android feasibility

Start the location foreground service from a visible activity after location access is granted. Declare the location service type and its applicable permissions. Android restricts background starts and while-in-use permission access. [Service types](https://developer.android.com/develop/background-work/services/fgs/service-types) and [start restrictions](https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start).

Android 13+ notification permission affects notification visibility, although foreground service startup itself does not require that grant. Explain reduced access to notification controls if denied. [Notification permission](https://developer.android.com/develop/ui/compose/notifications/notification-permission).

Use a dedicated alarm controller with USAGE_ALARM, looping playback and explicit cleanup. Validate service type requirements for sustained playback, audio focus and full-screen notification eligibility before Milestone 4. Full-screen presentation is a capability to verify on target devices.

## Reliability and unresolved risks

Fused Location Provider implies Google Play services availability. Validate the supported device baseline before release. Satellite fixes can work offline, but tunnels and poor reception remain limitations.

Use the brief's 60/30/15/5-second distance bands initially. Shorten intervals near the alarm boundary based on speed and uncertainty, then measure battery cost. Requested intervals are not delivery guarantees.

SDK, emulator and ADB were undetected in the environment audit. Select compatible stable Android Gradle Plugin, Gradle and JDK versions when provisioning Milestone 2. JDK 24 is installed but compatibility is unverified. Dataset license, coordinate provenance, audio routing, process death and manufacturer restrictions remain validation work.
