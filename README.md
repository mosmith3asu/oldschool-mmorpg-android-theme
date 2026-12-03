# oldschool-mmorpg-android-theme

An Android home-screen launcher and lock-screen wallpaper with the look and feel of a
retro, early-2000s medieval-fantasy MMO: a stone-framed **28-slot inventory** for your
apps and widgets, customizable **tab bars** above and below it, pixel-art **item icons**
you can swap onto any app, and a **torch-lit login gate** with animated flames on the
lock screen.

Planned release: Google Play, paid, **$0.99**.

It is also a portfolio project that shows modern Android front-end engineering
(Kotlin, Jetpack Compose, multi-module architecture, screenshot testing, CI) and UX
practice (research, interactive wireframes, design tokens, accessibility, usability
testing).

> **Originality rule.** This project ships only **original** art, sound, fonts and
> names. It does not use any Jagex / RuneScape / Old School RuneScape names, logos,
> icons, fonts, sprites or screenshots. See
> [ADR 0002](docs/adr/0002-original-art-no-third-party-ip.md).

## Documentation

| Doc | What it answers |
| --- | --- |
| [docs/PLAN.md](docs/PLAN.md) | What we're building, architecture, tooling, phases and milestones |
| [docs/DESIGN.md](docs/DESIGN.md) | Vision pillars, screens, interactions, settings, accessibility, art and icon pipeline, UX practices |
| [docs/VALIDATION.md](docs/VALIDATION.md) | How we check we're on vision: brand checklist, automated gates, usability tests, release QA |
| [docs/RELEASE.md](docs/RELEASE.md) | Google Play release steps for a $0.99 paid app |
| [docs/adr/](docs/adr/) | Architecture Decision Records: the "why" behind key choices |
| [design/](design/README.md) | Design tokens, icon pipeline and the clickable wireframe |
| [docs/research/](docs/research/research-plan.md) | Research plan, interview and usability test scripts, personas, heuristic review |

## Status

Phase 0 (foundations) is done: the project builds, CI is green, and the debug APK contains
a lock-screen wallpaper spike. Phase 1 (UX discovery and design) has design tokens, 45
original pixel icons and a clickable wireframe of the home and lock screens in
[design/](design/README.md). Phase 2 (launcher MVP) makes the app a Home screen: the 4x7
inventory with pages, drag and drop and widgets, two tab bars, the Spellbook app drawer
and Options ([ADR 0009](docs/adr/0009-launcher-mvp-architecture.md)). Phase 4 adds the animated
login-gate lock screen with Play Now calibration and a still-image fallback
([ADR 0011](docs/adr/0011-login-gate-wallpaper-implementation.md)). See
[docs/PLAN.md](docs/PLAN.md), section "Phases".

## Build

Requires JDK 17+ (CI uses 21) and the Android SDK (Android Studio sets this up).

```sh
./gradlew assembleDebug            # debug APK in app/build/outputs/apk/debug
./gradlew spotlessApply detekt     # format, then static analysis
./gradlew lintDebug                # Android Lint
./gradlew testDebugUnitTest :core:model:test   # unit + Robolectric tests
./gradlew verifyRoborazziDebug     # screenshot tests against committed goldens
./gradlew recordRoborazziDebug     # re-record goldens locally, or label a PR `record-screenshots` to have CI commit them
```

## Modules

| Module | Purpose |
| --- | --- |
| `:app` | Application, `HomeActivity` (the launcher), panel host, Hilt root |
| `:wallpaper` | Login-gate scene renderer, live wallpaper, still lock-screen image and gate settings ([ADR 0011](docs/adr/0011-login-gate-wallpaper-implementation.md)) |
| `:core:model` | Pure Kotlin models and inventory placement rules (`InventoryGrid`) |
| `:core:designsystem` | Generated design tokens (`generateDesignTokens`) and stone UI components, screenshot-tested |
| `:core:data` | Apps (`LauncherApps`, work profile), layout, tabs and settings repositories |
| `:core:database`, `:core:datastore` | Room (layout, tabs) and DataStore (settings) |
| `:core:icons` | Icon catalog and PNGs shipped from `art/icons` |
| `:core:testing` | Shared test rules and fakes |
| `:feature:inventory`, `:feature:tabs`, `:feature:panels`, `:feature:settings`, `:feature:onboarding` | Inventory grid and widgets, tab bars, Spellbook, Options, set-as-Home prompt |
| `:feature:iconpicker` | Icon picker (Phase 3) |
| `:feature:gate` | Lock screen setup: Align Play Now, presets, flames, apply live or still |

Shared Gradle config lives in `build-logic/` convention plugins; versions in
`gradle/libs.versions.toml` ([ADR 0007](docs/adr/0007-build-toolchain-baseline.md)).
