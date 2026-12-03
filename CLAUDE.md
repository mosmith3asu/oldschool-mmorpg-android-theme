# Notes for Claude sessions

- Read `docs/PLAN.md` first; design in `docs/DESIGN.md`, checks in `docs/VALIDATION.md`,
  decisions in `docs/adr/`.
- Never add Jagex / RuneScape / OSRS names, logos, sprites, fonts or screenshots to the
  repo or store listing (ADR 0002). Reference screenshots are mood only.
- Lock screen = wallpaper approach (ADR 0003). Don't build keyguard replacements or overlays.
- Icons: one PNG per icon + `catalog.json`, persisted by string id (ADR 0005).
- No `INTERNET` permission, no analytics SDKs (ADR 0006).
- Record new significant decisions as ADRs. Keep docs in sync with code.
- Build config: convention plugins in `build-logic/`, versions only in
  `gradle/libs.versions.toml`. Features must not depend on other features.
- Before pushing: `./gradlew spotlessApply detekt lintDebug testDebugUnitTest verifyRoborazziDebug`.
