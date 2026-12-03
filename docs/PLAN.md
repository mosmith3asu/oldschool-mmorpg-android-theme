# Implementation Plan

Status: draft v1 · Owner: Mason · Last updated: 2026-12-03

This is the master plan. Design detail lives in [DESIGN.md](DESIGN.md), quality gates
in [VALIDATION.md](VALIDATION.md), store steps in [RELEASE.md](RELEASE.md), and the
reasoning behind big choices in [adr/](adr/).

---

## 1. Goals

1. **Product.** A paid ($0.99) Android launcher + lock-screen wallpaper that makes a
   phone feel like a retro medieval-fantasy MMO client:
   - Home screen = a stone-framed **inventory of 4 columns x 7 rows (28 slots)** holding
     apps and widgets.
   - **Top and bottom tab bars** (7 tabs each) that switch panels or launch apps, fully
     customizable.
   - Optional **pixel-art item icons** that replace an app's icon, each icon shipped as
     its own asset file so it can be redrawn later without code changes.
   - Lock screen = a **torch-lit login gate** with animated flames and a "Play Now"
     plaque positioned under the in-display fingerprint sensor.
2. **Portfolio.** Show, with real artifacts in this repo, the practices a mobile
   front-end team expects: UX research, interactive wireframes, a design system with
   tokens, accessibility, modular architecture, automated tests (unit, UI, screenshot,
   accessibility, performance), CI/CD and a store release.
3. **Stay on vision.** Every change is checked against the vision pillars and brand
   rules in [DESIGN.md](DESIGN.md#1-vision-pillars) using the gates in
   [VALIDATION.md](VALIDATION.md).

### Non-goals for v1

- Replacing the system lock screen or its security (not possible, see section 3).
- Any Jagex / RuneScape intellectual property (see section 2).
- Network features, accounts, analytics or ads. The app ships **without the INTERNET
  permission** ([ADR 0006](adr/0006-offline-no-internet-permission.md)).
- Tablets and foldables get a correct, usable layout but no bespoke design in v1.

---

## 2. Decided: original art, not RuneScape assets

The reference screenshots are Old School RuneScape (OSRS). Its name, logo, icons, sprites,
fonts and login art belong to Jagex. Jagex's
[Fan Content Policy](https://legal.jagex.com/docs/policies/fan-content-policy) only
covers non-commercial fan work, and it specifically excludes making software or apps
(it names "companion, guide and other apps") with Jagex property. Commercial use needs
a separate licence, which Jagex says it generally won't grant for small productions.
Google Play also removes apps that use others' trademarks or copyrighted art without
permission (Intellectual Property and Impersonation policies).

| Option | What you get | Risk |
| --- | --- | --- |
| **A. Original art "in the spirit of" (recommended)** | Our own stone frames, pixel items, flames, font and name. Same mood: 2000s MMO client, chunky stone UI, pixel items, torch-lit gate. | Low. Look can be close in *genre* but must not copy specific sprites, layouts pixel-for-pixel, logo or name. |
| B. Ask Jagex for a commercial licence | Real OSRS look. | Very unlikely to be granted for a solo $0.99 app; months of delay. |
| C. Ship OSRS assets anyway | Exact look. | Takedown, Play account strike or termination, possible legal claim. Not an option for a paid app. |

**Decided: Option A** (confirmed by Mason 2026-12-03). It is recorded in
[ADR 0002](adr/0002-original-art-no-third-party-ip.md). Practical consequences:

- Public name, icon, screenshots and store text must not say "RuneScape", "OSRS",
  "Jagex", or use "Old School" in a way that suggests affiliation. The repo name can
  stay; the store name is chosen in Phase 0 after a quick trademark search.
- Working codename: **Project Satchel** (placeholder, not the store name).
- Every icon maps to a *phone function* using *generic* medieval objects (a sealed
  letter for Messages, a hourglass for Clock), drawn from scratch. "Friends list" for
  Contacts becomes our own "companions" icon, not a redraw of the OSRS one.
- No fan-made "RuneScape fonts". Use an OFL-licensed pixel font or draw our own.

---

## 3. Decision needed: what the lock screen can really do

**Constraint.** Since Android 5, third-party apps cannot replace the keyguard, read the
fingerprint sensor directly, or move the system's fingerprint icon. "Lock screen apps"
that draw an overlay on top are insecure, break biometrics and notifications, and fight
Play policy. We won't build one.

**What *is* feasible** ([ADR 0003](adr/0003-lock-screen-via-wallpaper.md)):

| Approach | How it works | Verdict |
| --- | --- | --- |
| **Live wallpaper on the lock screen** | A `WallpaperService` draws the stone archway, torches with animated pixel flames, and a "Play Now" plaque. The user positions the plaque once so it sits **under the system's in-display fingerprint icon**. They unlock with the real sensor, so they're literally "pressing Play Now". | **Primary.** Real security untouched. Needs a device spike: whether a third-party live wallpaper can go on the lock screen depends on Android version and OEM (Pixel's picker on Android 14+ offers home / lock / both; others vary). |
| **Static lock-screen image (fallback)** | The app renders the same scene (no animation) to a bitmap and sets it with `WallpaperManager.setBitmap(..., FLAG_LOCK)` (public API since Android 7). | **Fallback** for devices where live wallpapers can't go on the lock screen. Works everywhere. |
| **Unlock transition in the launcher** | When the launcher becomes visible after unlock, it can play a short "gate opens → inventory" transition. The live wallpaper can also react via `WallpaperManager.sendWallpaperCommand`. | **Optional flourish**, off when the system "remove animations" setting is on. |
| Activity shown over the keyguard (`setShowWhenLocked`) | Our own screen on top of the lock screen. | Rejected: can't use the fingerprint sensor itself, can't place the system biometric prompt, policy-sensitive, poor battery and notification behaviour. |
| Replace the keyguard / device-admin lockers | — | Rejected: impossible or unsafe on modern Android. |

Known limits to tell users in the listing: the system clock, notifications and shortcuts
still draw on top of our art; the fingerprint icon location differs per device (hence
calibration); phones with side or rear sensors or face unlock show the plaque as
decoration at a default spot.

---

## 4. Architecture

### 4.1 Platform and stack

| Concern | Choice | Notes |
| --- | --- | --- |
| Language | Kotlin (latest stable 2.x) | Coroutines + Flow |
| UI | Jetpack Compose (BOM), custom design system on `compose.foundation` | Not Material-styled; we draw our own stone UI. Material 3 only for a few system-like dialogs if needed. |
| Min / target SDK | `minSdk 29` (Android 10, `RoleManager.ROLE_HOME`), `targetSdk` = latest stable (Play requires **36+** for new apps since 2026-08-31) | Lock-screen-specific wallpaper features gated to API 34+ |
| DI | Hilt | |
| Persistence | Room (layout, tabs, icon overrides) + Proto DataStore (settings) | Schemas exported and migration-tested |
| Launcher APIs | `LauncherApps`, `UserManager` (work profile), `AppWidgetHost`, `LauncherApps.PinItemRequest` (pinned shortcuts/widgets), `RoleManager` | Package visibility via `<queries>` for `MAIN/LAUNCHER` — no `QUERY_ALL_PACKAGES` |
| Wallpaper | `WallpaperService` + `Canvas` on a low-res bitmap, nearest-neighbour upscaled | Procedural pixel fire + sprite layers; 12–20 fps cap; pauses when not visible |
| Images | Pixel art PNGs drawn with `FilterQuality.None` and integer scaling | See icon pipeline in DESIGN.md §7 |
| Build | Gradle Kotlin DSL, version catalog, `build-logic` convention plugins | |

### 4.2 Module layout

```
:app                         Application, HomeActivity (launcher), navigation, Hilt entry
:wallpaper                   LoginGateWallpaperService, flame renderer, calibration store
:core:model                  Pure Kotlin models (HomeItem, TabSlot, IconId, Settings)
:core:data                   Repositories: apps (LauncherApps), layout (Room), settings (DataStore), icons
:core:database               Room DB, DAOs, migrations
:core:datastore              Proto DataStore + serializers
:core:designsystem           Tokens, StoneFrame, PixelImage, PixelText, TabButton, ContextMenu, sounds/haptics
:core:icons                  Icon catalog loader (assets/icons/catalog.json), suggestion engine
:core:testing                Fakes, test rules, screenshot test helpers
:feature:inventory           4x7 grid, drag & drop, widgets, pages, long-press menu
:feature:tabs                Top/bottom bars, panel host, tab customization
:feature:panels              Built-in panels: Spellbook (app drawer), Stats, Companions, Music, Quests
:feature:iconpicker          Browse and assign item icons to apps
:feature:settings            Settings screens, backup/restore, lock-screen calibration
:feature:onboarding          First run: set as Home, pick preset, wallpaper setup
:feature:gate                Lock screen setup: Align Play Now, presets, apply live or still (ADR 0011)
:benchmarks                  Baseline Profile generator + Macrobenchmark (startup, scroll, drag jank; ADR 0013)
```

Why modules: faster builds, enforced boundaries (features can't touch each other's
internals), and it's what reviewers expect to see. Recorded in
[ADR 0004](adr/0004-compose-multimodule-udf.md).

### 4.3 App architecture pattern

Unidirectional data flow (UDF), per the official Android architecture guide:

```
LauncherApps / Room / DataStore ──► Repository (Flow) ──► ViewModel (StateFlow<UiState>)
                                                              ▲              │
                                                     UiEvent  │              ▼
                                                        Composable screen (stateless)
```

- Screens are stateless composables taking `UiState` + lambdas, which makes previews
  and screenshot tests trivial.
- App list changes come from `LauncherApps.Callback` (install / remove / update /
  suspend / work profile pause) turned into a `callbackFlow`.

### 4.4 Data model (first cut)

```kotlin
// Inventory: 28 slots per page, row-major index 0..27
data class SlotPos(val page: Int, val index: Int)

sealed interface HomeItem {
    val pos: SlotPos
    data class App(override val pos: SlotPos, val component: ComponentKey) : HomeItem
    data class Shortcut(override val pos: SlotPos, val pkg: String, val id: String, val user: UserKey) : HomeItem
    data class Widget(override val pos: SlotPos, val appWidgetId: Int, val spanX: Int, val spanY: Int) : HomeItem
    data class Pouch(override val pos: SlotPos, val title: String, val children: List<ComponentKey>) : HomeItem // folder
}

enum class Bar { TOP, BOTTOM }
data class TabSlot(val bar: Bar, val index: Int /* 0..6 */, val target: TabTarget)
sealed interface TabTarget {
    data class Panel(val id: PanelId) : TabTarget      // INVENTORY, SPELLBOOK, STATS, ...
    data class LaunchApp(val component: ComponentKey) : TabTarget
    data class Action(val id: ActionId) : TabTarget    // NOTIFICATIONS, SEARCH, SETTINGS, ...
    data object Empty : TabTarget
}

@JvmInline value class IconId(val value: String)       // stable string, e.g. "sealed_letter"
data class IconOverride(val component: ComponentKey, val icon: IconId)
```

`IconId` is a stable string tied to a file name, never an `R.drawable` int, so assets
can be renamed/redrawn and saved layouts keep working
([ADR 0005](adr/0005-icons-as-independent-asset-files.md)).

### 4.5 Permissions (target list)

| Permission | Why | Notes |
| --- | --- | --- |
| `SET_WALLPAPER` | Static lock-screen fallback | Normal permission |
| `BIND_APPWIDGET` (via user consent flow) | Host widgets | `ACTION_APPWIDGET_BIND` dialog when needed |
| `REQUEST_DELETE_PACKAGES` | "Uninstall" in the item menu opens the system uninstall dialog | Normal permission (Phase 2) |
| `EXPAND_STATUS_BAR` | Optional "open notifications" tab action | Normal permission |
| Notification listener (opt-in) | Badges as item "stack counts", Music panel media controls | Off by default, prominent explanation |
| **Not requested** | `INTERNET`, `QUERY_ALL_PACKAGES`, `ACCESSIBILITY_SERVICE`, location, contacts | Contacts panel uses the system picker / `ContactsContract` shortcuts only if we add it, behind a runtime prompt |

"Double-tap to lock" is out of v1: it needs an AccessibilityService or device admin,
both of which carry Play policy and trust costs.

---

## 5. Tooling

### 5.1 Design tooling

| Tool | Use | Showcases |
| --- | --- | --- |
| **Figma** | Moodboard (original refs only), low-fi wireframes, hi-fi components with variants, **interactive prototype** of core flows | Component libraries, auto layout, prototyping |
| **Tokens Studio → JSON → Kotlin** | Colours, spacing, type, radii, motion as design tokens; a Gradle task generates `DesignTokens.kt` | Design ↔ code single source of truth |
| **In-repo interactive wireframe** (`/prototype`, static HTML) | Clickable 4x7 grid + tab bars that anyone can open on a phone browser, used in usability tests | Rapid prototyping without the app |
| **Aseprite** (or LibreSprite / Pixelorama, free) | Pixel art: icons, frames, flame sprites. Source `.aseprite` files committed under `art/` | Asset pipeline discipline |
| Compose `@Preview` + Android Studio Layout Inspector | Live component catalogue | Dev-design handoff |

### 5.2 Engineering tooling

| Area | Tool |
| --- | --- |
| Static analysis | Android Lint (`warningsAsErrors`, custom baseline), **detekt** + compose rules, **ktlint** via Spotless |
| Unit tests | JUnit, kotlinx-coroutines-test, **Turbine** (Flow), Truth |
| UI tests | Compose UI test, **Robolectric** for JVM UI tests, **UiAutomator** for Home-button / launcher-role flows |
| Screenshot tests | **Roborazzi** on Robolectric, generated from `@Preview`s; golden images committed, diffed in CI |
| Accessibility tests | Accessibility Test Framework checks in Compose UI tests; manual TalkBack / Switch Access passes |
| Performance | **Macrobenchmark** (cold start, panel switch, drag jank), **Baseline Profiles**, Compose compiler stability reports, JankStats |
| Robustness | StrictMode in debug, **LeakCanary** in debug |
| Device testing | **Gradle Managed Devices** (emulators in CI), physical: one Pixel with UDFPS + one Samsung with UDFPS minimum |
| Dependencies | Version catalog, **Renovate** or Dependabot |
| CI | **GitHub Actions** (section 5.3) |
| Release | **Gradle Play Publisher** (or fastlane `supply`) to the internal track; Play App Signing |
| Docs | ADRs (this folder), `CHANGELOG.md` (Keep a Changelog), Conventional Commits, PR template with vision checklist |

### 5.3 CI pipeline (GitHub Actions)

On every PR:

1. `spotlessCheck detekt lint` (fail on new issues)
2. `assetCheck` — custom Gradle task: icon sizes, palette, transparency, catalog
   consistency, provenance entry (VALIDATION.md §3)
3. `testDebugUnitTest` (includes Robolectric + Compose JVM tests)
4. `verifyRoborazziDebug` — screenshot diff; on failure, upload diff images as an
   artifact and comment the link
5. `assembleDebug` and upload APK artifact (handy for testers)

Nightly / on `main`:

6. Instrumented tests on Gradle Managed Devices (API 29, 34, latest)
7. Macrobenchmark on a managed device, results stored as an artifact for trend checks
8. Baseline Profile regeneration check
   (7 and 8: `.github/workflows/performance.yml`, weekly, on demand, or the
   `run-benchmarks` PR label; ADR 0013)

On tag `v*`: build signed AAB → upload to Play **internal** track. Promotion to closed
/ production stays manual.

---

## 6. Phases and milestones

Sizes are relative (S ≈ a few days, M ≈ 1–2 weeks, L ≈ 2–4 weeks of part-time work).
Each phase ends with a **vision review** (VALIDATION.md §5) where Mason signs off.

### Phase 0 — Foundations and spikes (S–M)

- [x] Repo, PR template, CI skeleton, version catalog, convention plugins, module layout
      ([ADR 0007](adr/0007-build-toolchain-baseline.md))
- [ ] Branch protection on `main` (require the CI check) — repo setting, Mason
- [ ] **Lock-screen spike** (manual, protocol in [spikes/lock-screen.md](spikes/lock-screen.md);
      spike wallpaper ships in the debug APK) on a Pixel (Android 14+) and a Samsung with in-display
      fingerprint: can our live wallpaper be applied to the lock screen only? Does the
      engine know which surface it's on (`WallpaperService.Engine#getWallpaperFlags`,
      API 34+)? How do the clock, notifications and AOD overlap? Record results in ADR 0003.
- [ ] **Pixel-art rendering spike**: crisp nearest-neighbour scaling at common
      densities, 9-slice stone frame, frame time of the fire effect
- [ ] Pick store name + package name (package name is permanent), trademark search
- [ ] Pick font (OFL pixel font candidate vs. custom) and confirm licence

**Exit:** spikes written up, name chosen, CI green on an empty app.

### Phase 1 — UX discovery and design (M)

- [x] Vision pillars and brand rules agreed (DESIGN.md §1–2)
- [x] Proto-personas + jobs-to-be-done ([personas.md](research/personas.md))
- [ ] 5 short interviews with launcher users / retro MMO fans — script ready:
      [research-plan.md](research/research-plan.md), [interview-guide.md](research/interview-guide.md)
- [ ] Original moodboard (photos of stone, torches, medieval objects; *no* game screenshots in the shipped art)
- [x] Low-fi wireframes: home, tab panels, long-press menu, icon picker, settings, onboarding, calibration
      ([design/wireframes/](../design/wireframes/))
- [x] Interactive prototype (in-repo HTML) of the 6 core tasks, with a usability test mode
      ([design/wireframes/prototype/](../design/wireframes/prototype/)) — Figma copy still to do
- [x] Heuristic evaluation before testing ([heuristics.md](research/heuristics.md))
- [ ] Usability test round 1 (5 participants), synthesis, changes — script ready:
      [usability-test-script.md](research/usability-test-script.md)
- [x] Hi-fi design + design tokens ([design/tokens/](../design/tokens/), ADR 0008); first 31 item icons
      + 14 tab icons drawn ([art/icons/](../art/icons/))

**Exit:** prototype passes usability targets (VALIDATION.md §4), tokens exported.
Phase 1 vision review: [docs/reviews/phase-1.md](reviews/phase-1.md), signed off by Mason on
2026-12-03 with the near-copy look (ADR 0010). Interviews, moodboard and usability round 1
remain open and need participants.

### Phase 2 — Launcher MVP (L)

Architecture choices: [ADR 0009](adr/0009-launcher-mvp-architecture.md).

- [x] Become Home (`RoleManager` prompt), handle Home press, back, predictive back, edge-to-edge
- [x] App repository with work profile + `LauncherApps.Callback`
- [x] Inventory: 4x7 grid, persistence, tap to launch, drag to move/swap, multiple pages
- [x] Long-press context menu (Open / Move / Examine (app info) / Remove / Uninstall);
      "Change icon" moves to Phase 3 with the icon picker
- [x] Tab bars with default panels: Inventory, Spellbook (A–Z app drawer + search), Options
- [x] Widgets placed on the grid (pulled forward from Phase 3; resize handles stay in Phase 3)
- [x] Design tokens generated from `design/tokens` (`generateDesignTokens`), frame style setting
- [x] Design system v1 components + screenshot tests (catalogue per frame style, inventory)
- [ ] Daily-driver week on Mason's phone (exit gate)

**Exit:** usable as daily driver for 1 week by Mason with no crash.

### Phase 3 — Customization (L)

- [x] Icon catalog + icon picker + suggestions; per-app overrides ([ADR 0012](adr/0012-icon-and-tab-customization.md))
- [x] "Retro-ize" filter for apps without a hand-made icon (optional setting)
- [x] Tab customization (assign panel / app / action to any of 14 tabs, reorder)
- [x] Settings: icon style, auto-suggest, item icons per app, customize tabs, home page,
      left-handed mode, haptics (lock-screen settings are Phase 4)
- [ ] Widget resize handles within the grid, and pinned shortcuts (hosting, spans and configure flow landed in Phase 2)
- [ ] Pouches (folders), hidden apps, badges as stack counts (opt-in)
- [ ] Remaining panels: Stats, Music, Companions, Quests
- [ ] Backup / restore layout to a JSON file via the system file picker

### Phase 4 — Lock screen and wallpaper (M)

Architecture choices: [ADR 0011](adr/0011-login-gate-wallpaper-implementation.md).

- [x] `LoginGateWallpaperService`: archway scene, procedural pixel flames, idle animation
      (flames, sparks, flickering torchlight; 12 / 8 fps; still when off or animations removed)
- [x] Plaque calibration screen + presets (`:feature:gate`; sensor-group presets, device presets
      follow the lock-screen spike)
- [x] Static lock-screen fallback (`setBitmap` with `FLAG_LOCK`)
- [x] Near-copy layout (DESIGN.md §3.5): 104 x 60 login panel with the fingerprint icon in the
      Play Now box, "Swipe up to play" without an in-display sensor, gold "Satchel" wordmark
- [ ] Unlock transition (respects "remove animations")
- [ ] Battery check: < 1% per hour on lock screen in typical use (VALIDATION.md §6)

### Phase 5 — Polish, accessibility, performance (M)

- [x] Accessibility audit + fixes (DESIGN.md §6): [a11y-audit.md](research/a11y-audit.md).
      Code fixes, ATF checks in CI and an emulator smoke run done; the manual TalkBack and
      Switch Access passes on a phone are still to run (table at the end of the audit)
- [x] Baseline Profile + Macrobenchmarks (`:benchmarks`, ADR 0013); emulator runs in
      `performance.yml`. Still to check on a real mid-range phone: warm start < 500 ms,
      0 janky frames in the drag benchmark
- [x] Sound effects (original, synthesized; ADR 0014), haptics, both as Options toggles
- [x] String externalization for localization: all UI text in resources, no concatenated
      strings, per-app language config, pseudolocales in debug (DESIGN.md §9.1)
- [ ] Usability test round 2 on the real app: script ready in
      [usability-round-2.md](research/usability-round-2.md); sessions to run

### Phase 6 — Release (M, includes 14 days of closed testing)

- [ ] See [RELEASE.md](RELEASE.md). Closed test with 12+ testers for 14+ days, store
      listing, pricing, launch.

### Post-launch ideas (not committed)

- Export our icon set in the common third-party icon-pack format so it also works in
  other launchers (bigger audience)
- More icon packs / seasonal frames
- Tablet / foldable layouts, landscape inventory
- Glance widgets (e.g., a "Stats" widget) for other launchers

---

## 7. Risks

| Risk | Impact | Mitigation |
| --- | --- | --- |
| IP: art drifts too close to OSRS | Takedown / strike | ADR 0002, provenance log, originality review per asset (VALIDATION.md §3) |
| Lock-screen live wallpaper not supported on some OEMs | Core vision feature degraded | Static fallback; clear listing copy; spike in Phase 0 |
| Fingerprint icon position unknown | Plaque misaligned | Calibration + presets; plaque is decorative, unlock always works |
| Launchers are complex (widgets, work profile, OEM quirks) | Bugs, 1-star reviews | Phase 2 daily-driver gate; device matrix (VALIDATION.md §6) |
| Pixel font hurts readability | Accessibility | Setting to switch to system font; auto-switch at large font scales |
| Paid apps convert worse than free | Low sales | Strong screenshots + preview video; optional later: free with $0.99 unlock |
| 14-day / 12-tester closed test (new personal Play accounts) | Release delay | Recruit testers during Phase 5 |

---

## 8. Sources checked (2026-12-03)

- Jagex Fan Content Policy: https://legal.jagex.com/docs/policies/fan-content-policy
- Play target API level requirements: https://developer.android.com/google/play/requirements/target-sdk
- Play testing requirements for new personal accounts: https://support.google.com/googleplay/android-developer/answer/14151465
- Android 14 lock-screen live wallpaper background: https://www.xda-developers.com/android-14-independent-lock-screen-live-wallpaper/
- `WallpaperManager` reference: https://developer.android.com/reference/android/app/WallpaperManager
- `WallpaperService.Engine` reference: https://developer.android.com/reference/android/service/wallpaper/WallpaperService.Engine
