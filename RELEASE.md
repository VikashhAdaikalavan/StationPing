# Release preparation

Run the debug build, JVM tests and lint before producing a release bundle. Keep publisher-owned signing credentials outside source control.

Build an unsigned release bundle with ./gradlew.bat :app:bundleRelease. Use Android Studio's Generate Signed Bundle workflow with the publisher's upload key for distribution.

## Remaining release evidence

- Validate locked-screen audio, notification actions, denied permissions, DND and Bluetooth routing on physical devices.
- Measure overnight battery use and manufacturer-specific interruption behavior.
- Review community station coordinates and dataset freshness for the intended launch region.
- Supply publisher contact details in the privacy policy and store listing.
- Verify current Play foreground-service declarations, target SDK and alarm presentation requirements before submission.
- Complete accessibility checks with TalkBack, large text and narrow screens.

Debug builds expose the journey simulator. Release builds hide it and reject simulation requests.

Force-stop, unavailable location, denied permissions, device power restrictions and muted alarm audio can prevent alerts. The app reports observable interruption and signal loss. It cannot notify the user while Android has prevented all execution.
Version 1.0.0 signed artifacts are in dist/1.0.0. See docs/RELEASE-1.0.0.md for key backup and signing instructions. Complete the remaining release evidence and Play Console declarations before public rollout.
