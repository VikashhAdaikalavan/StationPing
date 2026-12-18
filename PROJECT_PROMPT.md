# StationPing — Premium Location-Based Travel Alarm

## 1. Project Overview

Build a production-quality native Android application called StationPing that alerts travellers when they approach their selected destination.

Traditional alarms depend on time, making them unreliable during delayed or unpredictable train and bus journeys. StationPing solves this problem by triggering an alarm based on geographic proximity.

**Tagline:** Sleep peacefully. Wake up before your destination.

The application must prioritize:

- Exceptional UI/UX
- Reliable location-based alarms
- Background operation
- Battery efficiency
- Offline functionality
- Simplicity and ease of use

## 2. Technology Stack

Use:

- Kotlin
- Jetpack Compose
- Material 3 with a customized visual design system
- MVVM architecture
- Kotlin Coroutines and StateFlow
- Fused Location Provider
- Android Foreground Services
- Jetpack DataStore
- Gradle Kotlin DSL
- Minimum Android SDK 29
- Current stable and compatible dependencies

Do not use Flutter, React Native, WebViews or web-based UI frameworks.

No backend or paid APIs should be required for the MVP.

## 3. UI/UX Design — Highest Priority

The application must have an exceptional, polished, distinctive interface comparable to professionally designed premium consumer applications.

Do not settle for a generic Material 3 template or an obviously AI-generated interface.

### Strict Design Tool Restrictions

- Do not use external websites or web applications for UI/UX design.
- Do not use Google Stitch, Figma, v0, Lovable, Uizard or similar external design platforms.
- Do not browse Dribbble, Behance, Pinterest or other design inspiration websites.
- Do not copy existing application designs.
- Do not outsource UI generation to external design services.
- Generate original design concepts directly using available local skills, Codex capabilities and built-in image generation, if available.
- Use native Jetpack Compose previews and Android emulator screenshots for visual evaluation.
- If image generation is unavailable, create original Compose-based visual prototypes instead of using external design websites.

Internet access is permitted for installing approved skills, downloading dependencies, retrieving technical documentation and obtaining legitimate development resources. It must not be used for external UI/UX design generation or inspiration.

### Design Skills

Consult TOOLING_SETUP.md and TOOLING.md.

Install and use relevant skills on demand:

- UI/UX Pro Max
- Taste Skill
- ImageGen Frontend Mobile
- High-End Visual Design
- Brandkit
- Impeccable
- Official Android Skills
- Android CLI
- Superpowers

Do not activate all skills simultaneously. Select the appropriate skills for each task.

Adapt any web-oriented design guidance to native Android components.

### Visual Design Principles

- Premium and minimalist visual identity
- Distinctive, recognizable branding
- Excellent typography
- Strong visual hierarchy
- Carefully considered whitespace
- Consistent spacing and alignment
- Purposeful micro-interactions
- Smooth transitions and animations
- Native edge-to-edge Android experience
- Beautiful light and OLED-friendly dark modes
- Accessible colors and touch targets
- Clear, glanceable travel information
- Comfortable interaction during nighttime journeys
- Thoughtful loading, error and empty states
- Subtle haptic feedback where appropriate

Avoid:

- Generic AI-generated layouts
- Excessive cards and containers
- Unnecessary gradients
- Excessive glassmorphism
- Arbitrary rounded corners
- Cluttered dashboards
- Decorative elements without purpose
- Excessive text
- Distracting animations
- Default-looking Material components without intentional styling

### Design Process

Before implementing the complete application:

1. Understand the product and intended user experience.
2. Establish an original visual identity.
3. Generate three substantially different design directions using available skills and local capabilities.
4. Present the design concepts for my approval.
5. Create DESIGN.md documenting the approved design system.
6. Build reusable native Compose components.
7. Implement the screens.
8. Render actual screenshots using an emulator.
9. Critique the screenshots using appropriate design skills.
10. Refine the implementation until it achieves a professional visual standard.

DESIGN.md must define:

- Brand identity
- Color tokens
- Typography scale
- Spacing system
- Iconography
- Component styling
- Motion guidelines
- Light and dark themes
- Accessibility standards

Do not proceed with the final visual implementation until I approve the design direction.

## 4. Core User Experience

The primary user flow should be extremely simple:

Open app → Select destination → Set alarm distance → Start journey → Receive alarm → Dismiss alarm.

A user should be able to configure a journey within a few seconds.

The application should support both railway and bus travellers without requiring train numbers, route information or scheduled arrival times.

## 5. Core Screens

### Home Screen

Include:

- StationPing branding
- Destination search
- Recently selected destinations
- Manual coordinate entry
- Configurable alarm radius
- Test alarm action
- Start journey action

Make the primary action visually prominent.

### Destination Selection Screen

Include:

- Searchable destination list
- Station names and station codes
- Recent destinations
- Manual latitude and longitude entry
- Clear destination confirmation

Use a bundled local station database initially.

### Active Journey Screen

Include:

- Large remaining-distance indicator
- Destination name
- Configured alarm radius
- Live journey progress visualization
- GPS status
- Location accuracy
- Last location update
- Cancel journey action

This screen should be visually distinctive and become the signature experience of StationPing.

Avoid presenting an estimated arrival time as reliable unless supported by sufficient data.

### Arrival Alarm Screen

Include:

- Prominent destination approaching message
- Destination name
- Distance at which the alarm was triggered
- Repeating alarm sound
- Vibration
- Large, easily accessible stop alarm button

The interface should be usable by someone who has just woken up.

### Settings Screen

Include:

- Alarm sound
- Vibration preferences
- Default alarm radius
- Theme selection
- Distance units
- Permission status
- Battery optimization guidance
- About and privacy information

Keep settings simple.

## 6. Functional Requirements

- Allow users to select a geographic destination.
- Allow an alarm radius between 1 and 20 km, with a default of 5 km.
- Allow one active journey at a time.
- Start location monitoring only after explicit user action.
- Continue tracking when the screen is locked or the app is minimized.
- Display live straight-line distance to the destination.
- Trigger an alarm when a fresh, sufficiently accurate location enters the configured radius.
- Support starting a journey while already inside the radius.
- Prevent duplicate alarm triggers.
- Continue alarm playback until explicitly dismissed.
- Allow cancellation at any time.
- Provide persistent journey notifications.
- Provide notification actions for cancelling a journey or stopping an alarm.
- Detect missing, inaccurate or stale GPS locations.
- Warn users about interrupted tracking.
- Support core functionality without internet connectivity.
- Release location listeners and other resources when no longer required.

## 7. Location Tracking Architecture

Use an Android foreground location service started while the application is visible.

Use Fused Location Provider for location updates.

Calculate geographic distance using the Haversine formula.

The basic trigger condition is:

distance_to_destination <= configured_alarm_radius

Only evaluate valid, sufficiently fresh and accurate location updates.

Do not rely exclusively on ordinary background geofencing events because delivery may be delayed.

Avoid requesting permanent background location permission unless a later requirement genuinely necessitates it.

Use current Android documentation to implement all required foreground service permissions and service types correctly.

## 8. Battery Optimization

Use adaptive location update intervals.

Initial proposed configuration:

| Distance remaining | Requested update interval |
|---|---|
| Above 50 km | 60 seconds |
| 20–50 km | 30 seconds |
| 10–20 km | 15 seconds |
| Below 10 km | 5 seconds |

Treat these as configurable starting values rather than guaranteed delivery intervals.

Improve the strategy using current movement speed, location accuracy, distance to the alarm boundary and real-world testing.

Avoid unnecessary wake locks, continuous network requests and excessive GPS polling.

Battery efficiency must not compromise alarm reliability.

## 9. Alarm System

Implement a dedicated alarm controller.

Requirements:

- Looping alarm sound
- Android alarm audio attributes using USAGE_ALARM
- Vibration support
- Explicit alarm dismissal
- Alarm notification
- Locked-screen compatibility within Android restrictions
- Proper audio resource cleanup
- Test alarm functionality

Respect Android audio policies, Do Not Disturb restrictions and user volume settings.

Do not silently change system volume or bypass operating system restrictions.

Warn users when their current settings may prevent an audible alarm.

Do not guarantee alarm delivery when the app is force-stopped, location is unavailable, or operating system restrictions prevent execution.

## 10. Trip State Management

Use an explicit state machine:

- IDLE
- ACQUIRING_LOCATION
- TRACKING
- LOCATION_UNAVAILABLE
- ALARM_TRIGGERED
- COMPLETED
- CANCELLED
- INTERRUPTED

Ensure:

- Correct state transitions
- No duplicate alarms
- No conflicting services
- Consistency between UI, service and notifications
- Correct cancellation behaviour
- Recovery from supported lifecycle changes
- Accurate reporting of interrupted journeys

The interface must never falsely indicate that tracking is active when the service has stopped.

## 11. Offline Functionality and Privacy

The core alarm must not depend on internet access.

Use:

- Locally stored station coordinates
- Local distance calculations
- Local preferences
- On-device location processing

No user account should be required.

Do not upload user locations or journey history to external servers.

Request only necessary permissions.

Clearly explain why location access is required.

If satellite positioning is unavailable, communicate the limitation instead of presenting outdated location data as current.

## 12. Code Architecture

Keep the codebase modular, readable and maintainable.

Separate:

- UI and reusable components
- Theme and design system
- ViewModels
- Location tracking
- Foreground services
- Alarm playback
- Destination repository
- Distance calculations
- Trip state management
- Persistence
- Notifications
- Testing utilities

Avoid excessive abstractions and premature architectural complexity.

Use dependency injection where it provides clear testing or maintenance benefits.

## 13. Testing Requirements

Create automated tests for:

- Haversine distance calculation
- Alarm radius boundary conditions
- Movement towards a destination
- Starting inside the radius
- Duplicate location updates
- Invalid coordinates
- Stale GPS information
- GPS signal loss
- Trip state transitions
- Journey cancellation
- Alarm dismissal
- Permission denial
- Service interruption

Implement a debug-only location simulator that can reproduce travel journeys without physically moving the device.

The simulator should support:

- Configurable starting coordinates
- Destination coordinates
- Movement speed
- Simulated GPS accuracy
- GPS signal interruptions
- Entering and leaving the alarm radius

Include manual testing for:

- Locked screens
- Minimized application
- Offline operation
- Battery saver
- Silent mode
- Do Not Disturb
- Bluetooth audio devices
- Long-duration journeys
- Different Android versions
- Manufacturer-specific battery restrictions

## 14. Development Milestones

### Milestone 1 — Planning and Product Design

- Inspect development environment
- Refine project requirements
- Install relevant skills on demand
- Create project documentation
- Generate original visual design concepts
- Establish the approved design system

### Milestone 2 — Core Application Prototype

- Initialize native Android project
- Implement coordinate selection
- Implement distance calculation
- Implement simulated location tracking
- Implement basic alarm triggering
- Write unit tests

### Milestone 3 — Real Location Tracking

- Integrate location provider
- Implement permission handling
- Implement live distance tracking
- Handle GPS inaccuracies and signal loss

### Milestone 4 — Background Execution and Alarm Reliability

- Implement foreground services
- Implement persistent notifications
- Implement alarm audio and vibration
- Test locked-screen operation
- Implement cancellation and dismissal

### Milestone 5 — Premium UI Implementation

- Implement approved design system
- Build reusable Compose components
- Implement all primary screens
- Add animations and haptics
- Add light and dark themes
- Render emulator screenshots
- Perform visual audits and iterative refinement

### Milestone 6 — Destination Database

- Bundle a verified railway station dataset
- Implement destination search
- Implement recent destinations
- Validate station coordinates
- Support arbitrary destinations

### Milestone 7 — Optimization and Testing

- Optimize battery consumption
- Test extended journeys
- Verify state management
- Improve accessibility
- Resolve visual inconsistencies
- Conduct performance profiling

### Milestone 8 — Production Preparation

- Prepare privacy policy
- Verify Google Play requirements
- Prepare release configuration
- Generate signed Android App Bundle
- Document known limitations

## 15. Persistent Documentation

Maintain these files in the project root:

- AGENTS.md — Development rules and persistent agent instructions
- PRD.md — Product requirements
- DESIGN.md — Approved design system
- TOOLING_SETUP.md — Skill installation instructions
- TOOLING.md — Installed skills and tools
- PLAN.md — Milestones and implementation progress
- ARCHITECTURE.md — Technical architecture
- TESTING.md — Test strategy and results
- README.md — Setup and project documentation

Update documentation whenever significant decisions or implementation changes occur.

## 16. Development Rules

- Build incrementally.
- Complete and verify each milestone before proceeding.
- Install skills only when they become useful.
- Verify installation instructions before executing them.
- Review third-party skills and scripts before trusting them.
- Use official Android