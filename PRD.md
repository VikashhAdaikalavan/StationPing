# StationPing product requirements

## Purpose and scope

Help train and bus travellers rest and receive an alarm near a chosen geographic destination. Follow PROJECT_PROMPT.md as the authoritative brief. Its supplied text ends mid-sentence in section 16.

Android 10+ native Kotlin and Compose, offline core, one active journey, local station search and manual coordinates. No account or backend is required.

## Primary flow

Select a destination, adjust the 1–20 km radius (default 5 km), test audio if desired, and start. Request permissions in context. Show acquiring status until a valid fix arrives. Display straight-line distance, configured radius, accuracy and update age during travel. Alarm on the first qualifying fix inside the radius, including when starting inside it. Stop alarm completes the journey.

Home includes search, recents, coordinates, radius, test alarm and start. Destination selection confirms names, codes and coordinates. Settings covers sound, vibration, radius, units, theme, permissions, battery guidance and privacy.

## Proposed decision rules

These values require validation with simulation and devices.

- Accept finite coordinates within latitude ±90 and longitude ±180.
- Initially consider fixes fresh for 30 seconds and accurate within 100 m. Use monotonic elapsed time for age. Reject out-of-order fixes.
- Evaluate distance ≤ radius only on qualifying fixes. Show stale distance with its age, and mark location unavailable when fresh fixes stop.
- Offer immediate alarm after a qualifying inside-radius fix. Persist the triggered state before starting playback.
- Serialize cancellation and location events. Once cancelled or completed, subsequent fixes cannot trigger an alarm.
- After an unsupported service restart or reboot, show interrupted and require explicit restart. UI tracking status requires a live service signal.

## Acceptance

The complete core flow works without internet after installation. No duplicate alarm occurs for repeated updates. Sound loops until dismissal while execution remains available. Cancellation and dismissal release tracking, vibration and audio resources. The interface reports signal loss, denied permissions and interruption truthfully.

## Open decisions

Initial station dataset geography and licensing remain to be selected. Proposed first dataset is India, subject to approval. Bus destinations use manual coordinates initially. Quiet Travel (B) is the selected visual direction. Approximate-only location and notification denial require a clear degraded-readiness flow.
