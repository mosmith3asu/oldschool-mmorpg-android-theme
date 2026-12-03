# 0007. Build toolchain baseline

- Status: Accepted
- Date: 2026-12-03

## Context

Phase 0 needs a build that is green in CI on day one. The newest Android Gradle Plugin
line (9.x) moves Kotlin into AGP ("built-in Kotlin") and changes the DSL; several plugins
we use (Hilt, Roborazzi, detekt) had to catch up with it.

## Decision

Start on a widely used, mutually compatible set, all pinned in
`gradle/libs.versions.toml`:

- Gradle 8.14.3, AGP 8.13, Kotlin 2.2.21, KSP 2.2.21-2.0.4, JDK 21 in CI (bytecode 17)
- `compileSdk` / `targetSdk` 36 (meets Play's 2026 target rule), `minSdk` 29
- detekt 1.23.8 (pinned to its own Kotlin 2.0.21) + compose-rules 0.4.22
- Spotless with ktlint 1.7.1 (`android_studio` style, see `.editorconfig`)
- Roborazzi 1.50 on Robolectric 4.16 for screenshot tests

Convention plugins in `build-logic/` hold all shared config, so the upgrade touches
one place.

## Consequences

- Upgrading to AGP 9 / Gradle 9 is a planned follow-up (Dependabot will open the PRs):
  drop `org.jetbrains.kotlin.android`, move to the new DSL, bump plugins together.
- detekt 2.x (when stable) removes the Kotlin pin.
