# StationPing design

## Selected direction

Latest user selection is **G — Editorial**, with a request for more color. Preserve its serif hierarchy, spacing and aligned rules. Explore butter-yellow surfaces, midnight-blue text, coral primary actions, peach destination emphasis, sky-blue radius controls and teal proximity indicators. Use black with cream and softened accents for dark mode. The native implementation uses the tokens below.

The subsequent instruction to finish everything authorizes implementation of this colorful G refinement. It supersedes the earlier B-only specification below. Native colors are cream #FFF3D4, ink #142448, coral #B93827, peach #FFD6BC, sky #C5E7F0 and teal #167568. Instrument Serif is bundled locally under its OFL license. Controls use the Android sans-serif font. Native screenshots remain the final visual verification source.

See [the colorful Editorial refinement](editorial-colour-concept.png), generated with built-in ImageGen using G as a reference. The prompt preserves serif hierarchy and aligned rules while introducing yellow, peach, blue, coral and teal across setup and active screens, with an OLED dark companion. The generated proximity scale is illustrative and needs proportional positioning in Compose. Exact rendered colors and contrast remain to be verified.

## Native visual review

The [setup screen](screenshots/setup.png) uses peach and sky blue to separate destination and radius. The [dark home](screenshots/home-dark.png) preserves the serif hierarchy. The [active screen](screenshots/verified-active.png) now opens at the top even after scrolling through simulator controls. The [arrival screen](screenshots/verified-arrival.png) keeps the stop button clear of the temporary system notification.

## Earlier concepts and proposals

The user initially selected **B — Quiet Travel**. Use the B column of the original concept board as the visual reference. Preserve its warm ivory surfaces, navy text, terracotta primary actions, serif destination and distance typography, generous whitespace, and horizontal proximity display.

Selection approves the overall direction. The following detailed specification extends that choice for review. Proposed font pairing is Instrument Serif for destination and distance, with Source Sans 3 for controls and supporting text, subject to licensing and native rendering checks.

## Quiet Travel specification

### Taste-guided exploration

See [the Taste-guided concept board](quiet-travel-taste-concepts.png), created with built-in ImageGen. Before implementation, remove the decorative Quiet Travel subtitle and duplicated distance values, label the proximity markers, restore recent destinations, and retain sans-serif controls for legibility. The board explores visual composition rather than complete screen behavior.

The user requested further designs using design-taste-frontend. Its transferable principles inform three additional proposals within Quiet Travel: G Editorial (airy serif hierarchy and fine rules), H Destination First (dominant destination typography and a stronger action region), and I Evening Edition (OLED black, ivory and coral). Preserve aligned edges, consistent controls, concise copy and clear primary actions. The original B selection remains the design baseline while these refinements are reviewed.

The generation brief requests paired setup and active screens for all three, with destination search, radius adjustment, test alarm, coordinates, settings access, straight-line distance, GPS metadata and cancellation. Generated artwork remains subject to native layout and semantic validation.

See [the refined six-screen board](quiet-travel-screens.png), generated with built-in ImageGen. The generation brief covers home, destination search, active journey in light and dark themes, arrival alarm and settings using the color tokens below, serif display type and sans-serif controls.

Review findings for implementation: add a visible selected state before destination confirmation, provide settings access from home, use separate current-position and alarm-threshold markers, and render flat fills matching exact tokens. Sample station metadata in artwork requires dataset verification. Actual Compose rendering and accessibility remain untested.

### Colors

| Role | Light | OLED dark |
| --- | --- | --- |
| Background | #FAF7F0 | #000000 |
| Primary text | #182139 | #FAF7F0 |
| Secondary text | #596174 | #B8BDC8 |
| Primary action | #A83C28 | #F3A18C |
| Text on primary action | #FFFFFF | #182139 |

Calculated sRGB contrast ratios are 14.92, 5.80 and 6.28 for light primary text, secondary text and button text respectively. Dark equivalents are 19.63, 11.15 and 7.82. These calculations validate the specified pairs. Actual rendered components still require device checks.

### Layout and components

Use 24 dp screen gutters, 32 dp section gaps and 16 dp row gaps. Primary actions are 56 dp tall with 12 dp corners. Stop alarm is at least 72 dp tall and full width. Preserve safe system insets and allow vertical scrolling when text grows. Put primary actions within comfortable lower-screen reach.

Use flat list rows and fine dividers. Search and coordinate fields have visible labels and inline errors. Radius controls use a minus button, readable value and plus button with 48 dp touch targets. Clamp at 1 and 20 km and announce changes accessibly. Use a consistent outlined icon family, with text labels on important actions.

### Screens and states

Home shows destination search, selected destination, recents, coordinate entry, radius, Test alarm and Start journey. Start remains unavailable until a valid destination is selected. Test alarm has an explicit stop action.

Destination selection distinguishes matching station names with code and region. A no-results state offers manual coordinates. Validate latitude and longitude independently, including pasted negative values.

Acquiring location shows “Finding your location” and cancellation. Tracking shows destination, distance, radius, accuracy and update age. The proximity scale runs from the initial qualifying distance on the left to zero at the right. Mark the alarm radius and current distance separately. Expand the scale if travelling farther away, and avoid implying route completion.

Location unavailable shows “Waiting for a fresh location” with the last known distance and its age. Interrupted tracking shows “Journey interrupted” and an explicit restart action. Permission denial offers a retry or settings action appropriate to the denial. Notification denial explains that notification controls may be unavailable.

Arrival shows “Approaching your destination”, destination name, trigger distance and Stop alarm. Dismissal leads to a quiet completion state with Start another journey. Cancellation stops monitoring immediately and shows confirmation.

Settings uses simple rows for sound, vibration, default radius, theme, units, permissions, battery guidance and privacy.

### Motion and accessibility

Use 180 ms fades for screen state changes and 220 ms transitions for proximity markers. Keep changing distance text stable and honor disabled animations. Use haptics for explicit actions where enabled. Announce significant tracking-state changes through TalkBack without repeatedly announcing each location update.

Test 200% text scaling, TalkBack traversal, large destination names, narrow screens and all critical actions without color cues.

## Concept exploration archive

See [the original concept board](design-concepts.png), generated with built-in ImageGen. The board explores hierarchy and appearance. Home search, recents, coordinate entry and test alarm remain required in the detailed screens. B's generated serif typography differs from the initial sans-serif proposal and is offered as a visual alternative. Dial and bar scales require explicit semantics before implementation.

Generation brief used three paired home and active-journey concepts, OLED black and mint with a circular dial, ivory and navy with terracotta and a horizontal bar, and navy and lime with a vertical distance ruler. All use Mysuru Junction, 12.4 km remaining, a 5 km alarm radius, GPS status, accuracy, update age and large journey controls.

**A — Night Instrument.** OLED black, mint controls, a central distance dial and plain status text. The dial shows proximity to the alarm boundary. This is the recommended direction for nighttime readability and a recognizable active journey screen. Its light theme uses pale neutral surfaces with dark green accents.

**B — Quiet Travel.** Warm ivory, navy text and terracotta actions. Large destination typography and a horizontal proximity bar produce a calm reading experience. Dark mode uses warm black with muted coral. This direction emphasizes destination identity.

**C — Distance Rail.** Deep navy, lime accents and condensed distance numerals beside a vertical distance scale. The scale represents straight-line distance, without implying train route knowledge. Light mode uses white with navy text and deep green controls. This direction offers the strongest graphic identity.

## Additional concepts archive

See [the second concept board](design-concepts-2.png), generated with built-in ImageGen. Generated scale markers are illustrative and require correction to match actual distance values before implementation.

- **D — Open Horizon.** Ice blue and cobalt with Instrument Sans, an open layout and a horizontal distance scale. Prioritizes readability and a spacious daytime appearance.
- **E — Night Type.** Black, warm white and amber with oversized Barlow Condensed distance numerals and a narrow edge indicator. Prioritizes the remaining distance during nighttime travel.
- **F — Soft Signal.** Off-white, forest green and restrained lavender with humanist typography and a semicircular proximity arc. Offers a softer, balanced visual identity.

The second generation brief requests paired setup and active screens for each direction, including destination search, radius adjustment, Test alarm and Start journey. Active screens show straight-line distance, alarm threshold, accuracy, update age and cancellation. These remain proposals pending selection and native Compose validation.

## Shared typography and interaction proposals

For selected concept B, use the proposed serif and sans-serif pairing above. Proposed sizes are 64 sp distance, 28 sp destination, 18 sp controls, 16 sp body and 14 sp metadata. Support system font scaling.

Use a 4 dp spacing unit with 8, 16, 24 and 32 dp intervals. Use at least 48 dp touch targets and a 64 dp stop-alarm control. Use consistent outlined icons with text for critical actions. Verify normal text contrast at 4.5:1 and large text and essential graphical controls at 3:1.

Transitions use brief 150–250 ms fades and position changes. Respect reduced motion, avoid continuous pulsing and preserve readable distance during updates. Signal loss uses an explicit message and update age. Alarm presentation prioritizes destination, trigger distance and Stop alarm.

All tokens are proposals. Record exact approved colors, component states and motion specifications after concept selection and contrast verification.

Visual direction B is selected. Refine destination selection and active alarm controls in light and OLED-friendly dark modes. Evaluate readability, touch targets and alarm visibility for a sleepy traveller.

After approval, record the selected reference images, color values, typography, spacing, component states and motion rules here. Include loading, empty, error and permission states.

The approved travel expansion retains Editorial G. Train, Bus and Anywhere open timetable, area and manual searches. The bus destination shows its district and approximate coordinates.
Train and Bus have separate search pages. Train rows lead with station codes. Recent destinations use serif names, transport icons, location details and a reuse arrow.
The bottom bar switches among Train, Bus and Anywhere during setup. Each page retains its own selection and recent destinations. Hide navigation during an active journey or alarm. Include railway codes alongside names on setup, active and arrival screens.
The Train tab opens directly to station search. Timetable is a separate read-only header action. Alarm setup uses station coordinates independently of train schedules.
Use 24 dp corners on the radius panel and a filled Timetable action with a clock icon.
Use the side profile of a streamlined electric train with a pantograph and a rectangular bus with two wheels in navigation and recent trips.
The Timetable header action uses an unfilled clock and subdued text. Report a mistake opens a draft with editable train details, category and correction.
The Train header now contains only the wordmark and Settings. Find your train stops sits below station search. The radius panel shares the 4 dp field shape and 1 dp outline, with cream text on #923F39 or #603030.
Current palette supersedes earlier button colours. Enabled primary actions, radius panels and selected navigation indicators share brick #923F39 in light mode and rosewood #803C49 in dark mode. Use cream text, apricot secondary actions on midnight plum, and a black light-mode outline for Find your train stops.
Location checks uses three selectable chips in Settings. Show the selected far interval and the shared 5-second approach rule with the preferred distance units.
Change destination uses a full-width 48 dp minimum action row aligned with the destination text, a thin top rule and a trailing edit icon.
Version 1.0.1 uses 52 dp minimum secondary actions with peach or plum fills, accent outlines, aligned icons and labels. A play or stop symbol shows the available test alarm action. External settings use a northeast arrow.
Version 1.0.2 replaces boxed secondary actions with underlined Instrument Serif italics. Settings use aligned rows, trailing chevrons and fine rules. Reserve solid fills for primary actions and stopping an active alarm.
The official railway enquiry uses a full-width outlined capsule. Station results put exact codes and names ahead of prefixes and spelling suggestions.

## Bell Pin launcher icon

Approved concept A uses a cream pin, red bell, gold clapper and two ringing arcs on brick red. Android supplies the launcher mask. The monochrome version uses a bell cutout for notifications and themed icons.
