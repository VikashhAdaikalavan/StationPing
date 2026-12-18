Copy the following prompt into Codex. It instructs Codex to install skills on demand, rather than installing everything unnecessarily at the beginning.
StationPing — Development Skills and Tooling Setup
You are the lead development agent for StationPing, a premium native Android location-based alarm application built using Kotlin and Jetpack Compose.

The project requires excellent UI/UX, reliable background location tracking, efficient battery usage, and production-quality code.
1. Installation Policy
- Install skills and plugins only when required for the current development phase.
- Inspect existing installations before installing anything.
- Avoid duplicate installations.
- Verify installation commands against the latest official repository documentation before executing them.
- Prefer project-scoped installations unless global installation is necessary.
- Review third-party skill instructions and scripts for security risks.
- Request approval when administrative privileges, external accounts, sensitive permissions or paid services are required.
- Never overwrite existing project configurations without reviewing them.
- Verify that each installed skill is discoverable and functional.
- Maintain a TOOLING.md file documenting installed skills, versions, installation locations and purposes.
2. Environment Prerequisites
Check the availability of:
- Node.js LTS and npm
- Git
- Python 3
- Codex CLI
- Android Studio
- Android SDK
- Compatible JDK
- Android Emulator
- Android Debug Bridge (ADB)
Install or configure missing dependencies as needed.

The primary development environment is Windows. Use PowerShell-compatible commands.
3. UI/UX and Visual Design Skills
UI/UX Pro Max
Repository:
https://github.com/nextlevelbuilder/ui-ux-pro-max-skill

Installation:
npm install -g ui-ux-pro-max-cli
uipro init --ai codex
Use for:
- Design system generation
- Jetpack Compose UI guidance
- Color palettes and typography
- Mobile UX patterns
- Accessibility
- Component design
- Responsive layouts
This should be the primary UI/UX implementation skill.
ImageGen Frontend Mobile
Repository:
https://github.com/Leonxlnx/imagegen-skills

Installation:
npx skills add Leonxlnx/imagegen-skills --skill imagegen-frontend-mobile -a codex -g
Use for:
- High-fidelity mobile UI concepts
- Screen design exploration
- Visual references
- Consistent application screen flows
Verify that image generation is available before attempting to use this skill.

Generate multiple visual concepts and obtain my approval before implementing a major design direction.
Brandkit
Repository:
https://github.com/Leonxlnx/imagegen-skills

Installation:
npx skills add Leonxlnx/imagegen-skills --skill brandkit -a codex -g
Use for:
- App logo
- Brand identity
- App icon concepts
- Color identity
- Visual consistency
Impeccable
Repository:
https://github.com/pbakaus/impeccable

Installation:
npx impeccable install --providers=codex --scope=global
Initialization, if supported by the installed version:
$impeccable init
Use for:
- UI design criticism
- Visual refinement
- Typography improvements
- Spacing and alignment
- Accessibility audits
- Animation improvements
- Eliminating generic AI-generated design patterns
Use primarily after implementing the initial UI.

Review any proposed hooks before enabling them.
Taste Skill
Repository:
https://github.com/Leonxlnx/taste-skill

Installation:
npx skills add Leonxlnx/taste-skill --skill design-taste-frontend -a codex -g
Use for:
- Premium visual aesthetics
- Creative design direction
- Distinctive layouts
- Strong visual hierarchy
- Avoiding generic AI-generated interfaces
This skill is optional. Adapt its design principles to native Android instead of introducing web-specific technologies.
High-End Visual Design
Repository:
https://github.com/Leonxlnx/taste-skill-classics

Installation:
npx skills add Leonxlnx/taste-skill-classics --skill high-end-visual-design -a codex -g
Use when additional visual refinement or premium design inspiration is needed.
4. Android Development Plugins
Official Android Skills
Repository:
https://github.com/android/skills

Installation:
codex plugin marketplace add android/skills
codex plugin add android-skills@android-skills
Use for:
- Native Android development
- Kotlin best practices
- Jetpack Compose
- Android lifecycle management
- Permission handling
- Performance optimization
- Android compatibility
- Production readiness
Prioritize official Android guidance when it conflicts with generic development skills.
Official Android CLI Plugin
Repository:
https://github.com/android/android-cli-plugin

Installation:
codex plugin marketplace add android/android-cli-plugin
codex plugin add android-cli@android-cli-plugin
Use for:
- Building the application
- Running Android emulators
- Installing APKs
- Capturing screenshots
- Rendering Compose previews
- Inspecting UI layouts
- Reading application logs
- Debugging
- Performance profiling
- Automated device testing
Use emulator screenshots to evaluate actual visual quality instead of relying exclusively on source code inspection.
5. Software Engineering Skills
Superpowers
Repository:
https://github.com/obra/superpowers

Install through the Codex plugin marketplace using /plugins, or follow the repository's current Codex installation instructions.

Use for:
- Brainstorming
- Requirement analysis
- Implementation planning
- Test-driven development
- Systematic debugging
- Code reviews
- Verification before completion
- Refactoring
Use this throughout development when appropriate, without introducing unnecessary architectural complexity.
6. Project-Specific Custom Skills
Use the available skill-creation tooling, such as $skill-creator, to create reusable project-specific skills when recurring workflows justify them.

Potential custom skills:
- android-location-tracking
- foreground-service
- alarm-reliability
- battery-optimization
- journey-testing
- stationping-design-system
These skills should use current official Android documentation and enforce appropriate testing requirements.

Do not create custom skills that merely duplicate existing installed capabilities.
7. Optional Design Tools
Google Stitch:
https://stitch.withgoogle.com/

Use Google Stitch when high-fidelity UI design exploration or design reference generation is beneficial.

If available, use exported screenshots and design specifications as references for native Jetpack Compose implementation.

Do not replace the native Android application with a web application.
8. Skill Usage by Development Phase
Phase	Preferred skills
Requirement analysis	Superpowers
Brand identity	Brandkit
Visual exploration	ImageGen Frontend Mobile
Design system	UI/UX Pro Max
Premium aesthetic direction	Taste Skill
Android implementation	Android Skills
UI implementation	UI/UX Pro Max + Android Skills
Emulator and screenshot testing	Android CLI
Visual refinement	Impeccable
Functional testing	Superpowers + Android CLI
Performance optimization	Android Skills + Android CLI
Release preparation	Android Skills
Do not activate every design skill simultaneously. Select the appropriate skill for the task and resolve conflicting instructions using the approved design system.
9. Design Quality Standards
StationPing must look like a professionally designed consumer application, not a generic AI-generated project.

Enforce the following:
- Premium, distinctive visual identity
- Excellent typography and spacing
- Strong visual hierarchy
- Consistent iconography
- Purposeful micro-interactions
- Smooth animations
- Native edge-to-edge Android layouts
- Light and OLED-friendly dark modes
- Accessible contrast and touch targets
- Minimal cognitive load for sleepy travellers
- Clear and prominent alarm controls
- Consistent loading, error, empty and permission states
Avoid:
- Excessive cards
- Unnecessary gradients
- Generic dashboard layouts
- Excessive rounded containers
- Decorative glassmorphism
- Meaningless animations
- Inconsistent spacing
- Web-style components that feel unnatural on Android
Maintain a DESIGN.md file containing the approved design system, including colors, typography, spacing, component specifications and motion guidelines.

After implementing significant UI changes:
1. Build the application.
2. Launch it on an emulator.
3. Capture screenshots.
4. Compare against approved design references.
5. Critique the implementation using appropriate design skills.
6. Refine and repeat until the interface meets the approved quality standards.
10. Persistent Project Instructions
Maintain the following files:
- AGENTS.md — project-wide development instructions
- DESIGN.md — approved visual design system
- TOOLING.md — installed skills, plugins and dependencies
- PLAN.md — implementation milestones and progress
- README.md — project documentation and setup
Add an instruction to AGENTS.md requiring future coding agents to consult TOOLING.md and install relevant missing skills on demand.
11. Initial Action
For now:
1. Inspect the current development environment.
2. Identify installed skills, plugins and dependencies.
3. Create TOOLING.md.
4. Determine which skills are required for the current development phase.
5. Install only the immediately necessary missing skills.
6. Verify successful installation.
7. Report installed, missing and deferred tools.
Do not install every optional skill immediately.

Do not begin application implementation until the project requirements and initial development phase have been established.




Recommended workflow
Keep this prompt in a file called TOOLING_SETUP.md in your project root. That way, Codex can refer to it across development sessions.

Your initial project directory would look like this:
StationPing/
├── AGENTS.md
├── TOOLING_SETUP.md
├── TOOLING.md
├── DESIGN.md
├── PLAN.md
├── README.md
└── app/