# StationPing tooling

## Android implementation tooling

Gradle 9.1.0 is installed under .tools/gradle-9.1.0. Its wrapper was generated successfully. Android SDK 36 and build tools 36.0.0 are installed under .tools/android-sdk, alongside platform tools, emulator and command-line tools. Builds use the installed Oracle JDK 24.0.2 with Java source compatibility 17. AGP is pinned to 9.0.1 and Compose compiler to 2.2.10.

Official Android skills are installed project-locally under .agents/skills. Retained skills are agp-9-upgrade, android-cli, android-permissions-security, edge-to-edge, testing-setup and jetpack-compose-performance. The installer initially added the whole catalog. Unrelated skills were removed and skills-lock.json was corrected. No optional hooks were enabled.

The new Android CLI is bundled in cmdline-tools/latest/bin/android.exe. Use --no-metrics. Its SDK package syntax uses slashes, for example platforms/android-36. The legacy sdkmanager wrapper misparsed semicolon-separated arguments, so installation was corrected using Android CLI.

Android CLI reports version 1.1.17205650. The API 36 Google APIs x86_64 emulator image revision 7 was downloaded from Google's repository. Its SHA-1 matches the official metadata, c6bf44bdcd885bb902b4ba752d111a073ad7a817. A local StationPing virtual device resides under .tools/avd. WHPX acceleration is available.

## Taste skill installation

Installed `design-taste-frontend` (self-reported tasteskill 2.5.1) under `.agents/skills/design-taste-frontend` using the upstream documented command with project scope, Codex targeting and noninteractive confirmation. Source is https://github.com/Leonxlnx/taste-skill. Installation command was `npx.cmd --yes skills add https://github.com/Leonxlnx/taste-skill --skill design-taste-frontend --agent codex --yes`.

The installer reported successful copying and security ratings of Critical Risk (Gen), zero alerts (Socket), and Medium Risk (Snyk). These are scanner reports, not a completed security audit. SKILL.md was read in full. It includes a Claude Stop hook and executable web-check scripts. Bundled scripts and hooks have not been executed or enabled as part of this task.

Apply its alignment, typography, concise copy, coherent components and restrained layout guidance to native Android. PROJECT_PROMPT.md overrides its website scaffolding, external inspiration, photo search and browser-check instructions. Use built-in ImageGen for concepts and Compose/emulator verification during implementation. Automatic skill discovery is expected on the next turn. The instructions are usable directly in this session.

Milestone 1 uses installed Superpowers brainstorming and the built-in ImageGen skill. No additional installation is needed for this concept review. PROJECT_PROMPT.md prohibits external design platforms, including Stitch. This restriction supersedes earlier optional-tool suggestions below.

Windows inventory for 2026-12-16. The initial phase was requirements discovery. Superpowers is the only phase-specific dependency. Codex lists its brainstorming skill and the installed instructions are readable. This audit required zero installations.

## Local dependencies

| Tool | Verified version | Installation location | Purpose |
| --- | --- | --- | --- |
| Node.js LTS (Jod), npm | 22.18.0, 10.9.3 | `C:\Program Files\nodejs` | Design tool installers when needed |
| Git | 2.49.0.windows.1 | `C:\Program Files\Git` | Version control |
| Python | 3.13.6 | `%USERPROFILE%\AppData\Local\Programs\Python\Python313` | Development scripts |
| Codex CLI | 0.177.1 | Installed Windows Codex app, `app\resources\codex.exe` | Agent and plugin commands |
| JDK | 24.0.2 | `C:\Program Files\Java\jdk-24` | Java compiler. Validate compatibility when choosing Gradle and Android Gradle Plugin versions. |

Android Studio, Android SDK, emulator, and ADB were undetected on PATH and in the checked default locations. The project-local SDK and emulator listed above were installed after this inventory. Codex returned its version with a sandbox warning about temporary PATH aliases.

## Skills and plugins

Locations below are relative to `%USERPROFILE%\.codex`.

| Package | Version and location | Use |
| --- | --- | --- |
| Superpowers | `plugins/cache/openai-curated-remote/superpowers/7.1.0` | Requirements, planning, testing and review |
| ImageGen, skill creator, skill installer, OpenAI docs | System-managed under `skills/.system` | Image generation, skill maintenance and API guidance |

Other cached packages include browser and computer controls, Codex app tools, visualization, templates, Pages, plugin management, Sites, video understanding, work pets, documents, PDF, presentations and spreadsheets. The host supplies these independently of StationPing.

## Installed Android skill revisions

The computedHash entries in skills-lock.json identify the installed revisions under .agents/skills. The host lists all six Android skills. Use agp-9-upgrade for build compatibility, android-cli for emulator work, android-permissions-security for permissions, edge-to-edge for system insets, testing-setup for Android tests and jetpack-compose-performance for UI profiling.
