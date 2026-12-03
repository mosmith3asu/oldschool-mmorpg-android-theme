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

> **Originality rule.** The screens deliberately follow the layout, colours and wording
> of the classic MMO screens that inspired them, but every pixel, sound and font is
> drawn or chosen by us. The project does not use any Jagex / RuneScape / Old School
> RuneScape names, logos, ripped or traced sprites, fonts, music or screenshots. See
> [ADR 0002](docs/adr/0002-original-art-no-third-party-ip.md) and its amendment.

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

## Wireframe (clickable prototype)

The look and every interaction were designed in a clickable HTML wireframe before the
Android code. Mason approved it on 2026-12-03 ([Phase 1 review](docs/reviews/phase-1.md)).

- **Try it:** open [`design/wireframes/prototype/index.html`](design/wireframes/prototype/index.html)
  in any browser, desktop or phone. No build step, works offline (the pixel font falls
  back to monospace). A hosted copy is at
  https://claude.ai/artifact/V8KAJMoyYxMs8FjF5riBJr (private to Mason's account).
- **Change it:** the colours, icons and sprites come from `design/tokens/` and `art/icons/`.
  Run `python3 design/tools/build.py`, then `python3 design/tools/check_assets.py`
  (needs Python 3.10+ and Pillow). The launcher reads the same files, so a change shows
  up in both. Details in [design/README.md](design/README.md).

| Lock screen | Home | Item menu | Align Play Now |
| --- | --- | --- | --- |
| <img src="design/wireframes/screens/01-lock-gate.png" width="190" alt="Login Gate lock screen"> | <img src="design/wireframes/screens/02-home-inventory.png" width="190" alt="Inventory home screen"> | <img src="design/wireframes/screens/03-item-menu.png" width="190" alt="Choose Option menu"> | <img src="design/wireframes/screens/09-align-play-now.png" width="190" alt="Align Play Now"> |

More screens (icon picker, widgets, tab editor, Spellbook, Options, first run, frame
styles) are in [`design/wireframes/screens/`](design/wireframes/screens/).

### Home: the inventory

- A 4 x 7 inventory between two fluted stone pillars, with pages. Tap an item to open
  it. Long-press for the **Choose Option** menu (Open, Move, Change icon, Examine,
  Shortcuts, Remove, Uninstall, Cancel). Drag to move or swap, or drop onto a tab.
- Widgets (clock, weather, agenda, note) span whole slots. Pouches work as folders.
- Three frame styles: Granite (default), Sandstone and Dark slate.

### The 14 tabs

Seven stone tabs above the inventory and seven below. Each can be a panel, an app, an
action or empty; long-press a tab to change it. The selected tab is pressed in with a
dark red fill.

| Bar | Default tabs, left to right (icon → what it does) |
| --- | --- |
| Top | crossed swords → Quick settings · bar chart → Stats · compass → Quests · rucksack → **Inventory** · armoured figure → Wallpaper · star → Notifications · book → Spellbook (all apps, A to Z) |
| Bottom | two faces → Companions · smiley → Search · cross face → Lock layout · door → Align Play Now · spanner → Options · waving figure → Toggle labels · harp → Music |

### Lock screen: the Login Gate

A live wallpaper, not a lock-screen replacement ([ADR 0003](docs/adr/0003-lock-screen-via-wallpaper.md)):

- A grey brick hall with two columns framing an arched passage that opens onto misty
  light, and iron braziers with animated pixel flames (12 fps, 8 fps in low power, or off).
- Our own gold **Satchel** wordmark below the system clock.
- A slate login panel: your greeting in yellow (default "Welcome to Satchel"), then a
  framed **Play Now** box. **Align Play Now** moves the panel so the phone's fingerprint
  icon sits inside the box; phones without an in-display sensor show "Swipe up to play".
- Layout numbers are in [DESIGN.md §3.5](docs/DESIGN.md).

### Usability test mode

Tap **Prototype** (or use the panel on a desktop) for the moderator controls: tasks T1–T6
from [VALIDATION.md §4](docs/VALIDATION.md) with start states, timing, automatic success
detection, the Single Ease Question and CSV export.

## Status

Phase 0 (foundations) is done: the project builds, CI is green, and the debug APK contains
a lock-screen wallpaper spike. Phase 1 (UX discovery and design) is signed off: design
tokens, 45 original pixel icons and the clickable wireframe above, restyled as a near-copy
of the reference screens ([ADR 0010](docs/adr/0010-closer-to-reference-look.md)). Phase 2 (launcher MVP) makes the app a Home screen: the 4x7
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
