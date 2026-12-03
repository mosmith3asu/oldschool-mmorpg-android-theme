# Validation and Verification

Status: draft v1 · Owner: Mason · Last updated: 2026-12-03

How we make sure what we build is (a) on vision and on brand, (b) original, (c)
correct, accessible and fast, and (d) ready for the Play Store.

- **Verification** = did we build it right? (tests, lint, benchmarks)
- **Validation** = did we build the right thing? (vision reviews, usability tests)

---

## 1. Definition of Done (every PR)

- [ ] Linked to a plan item or issue
- [ ] CI green: spotless, detekt, lint, asset check, unit tests, screenshot tests, build
- [ ] New UI has `@Preview`s (light, large font, RTL) and Roborazzi goldens
- [ ] Accessibility: content descriptions, custom actions where gestures are used, ATF checks pass
- [ ] Vision checklist in the PR template ticked (§2)
- [ ] Any new asset has a provenance entry (§3)
- [ ] Docs/ADR updated if behaviour or a decision changed

The checklist lives in `.github/pull_request_template.md`.

## 2. Vision and brand checklist

Asked in every PR that touches UI, art, copy or sound:

1. Which vision pillar does this serve? (DESIGN.md §1) Does it weaken any?
2. Uses only design tokens (no hard-coded colours, sizes, durations)?
3. Pixel art at integer scale, `FilterQuality.None`, no blur?
4. Copy follows the voice guide (DESIGN.md §9)?
5. Works with sounds off, animations off, large font, TalkBack?
6. Could a stranger mistake this for an official product of any game company? (must be **no**)

**Screenshot-based brand review:** CI publishes the screenshot diff for every UI PR.
Mason (product owner) reviews those images, not code, to approve look-and-feel.

## 3. Automated asset checks (`./gradlew assetCheck`)

A custom Gradle task in `build-logic`, run in CI:

| Check | Rule |
| --- | --- |
| Catalog ↔ files | Every `catalog.json` entry has a PNG; every PNG has an entry; ids unique, `snake_case` |
| Dimensions | Item icons exactly 32x32, tab icons 26x26, frame tiles per spec |
| Transparency | Background pixels fully transparent; no semi-transparent pixels except allowed shadow alpha |
| Palette | Every opaque pixel is in `design/palette.gpl` (or within a declared extension palette) |
| Outline | Non-transparent shape has a 1 px outline from the outline colours |
| Contrast | Token pairs used for text meet 4.5:1 (computed from tokens JSON) |
| Provenance | Every shipped asset has a row in `art/provenance.csv` (author, date, tool, licence, "original" attestation) |
| Forbidden words | Strings, store text and asset names contain none of: `runescape`, `osrs`, `jagex`, `gielinor` and other third-party marks (list in `build-logic`) |

### Originality review (manual, per new asset batch)

- Drawn from scratch, not traced from game screenshots. Since the ADR 0002 amendment,
  screen layouts may follow the reference screens and UI colours may be sampled from
  them, but only as palette tones we rebuild; sprite and icon pixels are never sampled.
- Side-by-side check against the reference screenshots: matching screen composition,
  wording and icon subjects is OK (ADR 0002 amendment); a pixel-for-pixel match with a
  specific game sprite, or anything traced or sampled from one, = redraw. No logo or
  lookalike logo.
- Reverse image search on the batch before release.

## 4. Usability validation

Two rounds minimum (Phase 1 prototype, Phase 5 app), 5 participants each: mix of
launcher-customizers and retro MMO fans, plus 1 TalkBack user if possible.

Core tasks and targets:

| # | Task | Target |
| --- | --- | --- |
| T1 | Add Camera to an empty inventory slot | ≥ 4/5 succeed unaided, < 30 s |
| T2 | Give Contacts the "Companions" item icon | ≥ 4/5, < 45 s |
| T3 | Replace a bottom tab with the Music panel | ≥ 4/5, < 60 s |
| T4 | Add a 4x2 clock widget | ≥ 4/5, < 60 s |
| T5 | Turn off sounds and flames | 5/5, < 30 s |
| T6 | Align the Play Now plaque with the fingerprint icon | ≥ 4/5, < 90 s |

Plus: Single Ease Question after each task (target ≥ 5.5/7), System Usability Scale
at the end (target ≥ 75), and one question: *"In three words, how does this feel?"* —
we want words like *nostalgic, cozy, fun*, not *confusing, cluttered, fake*.

Findings go to `docs/research/usability-round-N.md` with severity and the change made.

## 5. Vision reviews (phase gates)

At the end of each phase in PLAN.md §6, a 30-minute review with Mason:

1. Demo on a real phone (record a short screen capture into the PR / release notes).
2. Walk the vision pillars: green / amber / red per pillar.
3. Review open risks and ADRs.
4. Decide: proceed / adjust / cut.

Outcome recorded in `docs/reviews/phase-N.md`.

## 6. Technical verification

### 6.1 Test pyramid

| Layer | What | Tool |
| --- | --- | --- |
| Unit | Grid placement (collisions, spans, swaps), tab assignment, icon suggestion, settings serialization, Room migrations | JUnit, Turbine, Room testing |
| Component / screen | Each design-system component and screen state | Compose UI test on Robolectric |
| Screenshot | Components × {default, pressed, focused, disabled} × {font 1.0, 2.0} × {LTR, RTL}; key screens on phone and tablet sizes | Roborazzi |
| Accessibility | Semantics tests (slot announcements, custom actions, 48 dp targets, focus); ATF checks (`enableAccessibilityChecks`) on the design system, inventory and Options; token contrast in `check_assets.py`; emulator smoke run of labels and keyboard focus (`AccessibilitySmokeTest`); scripted TalkBack / Switch Access passes (manual, [a11y-audit.md](research/a11y-audit.md)) | Compose UI test + ATF, UiAutomator, TalkBack |
| Integration | Become Home, Home press returns to inventory, install/uninstall updates grid, widget bind + configure, work profile | UiAutomator on Gradle Managed Devices |
| Performance | Cold/warm start, panel switch, drag jank, wallpaper frame time | Macrobenchmark + Baseline Profile in `:benchmarks` (`performance.yml`, ADR 0013), JankStats |

### 6.2 Performance budgets

| Metric | Budget (mid-range device, release build) |
| --- | --- |
| Launcher warm start (Home press to first frame) | < 300 ms |
| Cold start | < 800 ms |
| Drag & drop | 0 frozen frames, < 1% janky frames |
| Wallpaper | ≤ 4 ms CPU per frame; paused when not visible |
| Battery (lock-screen wallpaper visible, 1 h screen-off with periodic wakes) | < 1% extra drain vs. a static wallpaper |
| APK download size | < 10 MB |

### 6.3 Device matrix (manual, before each closed-test build)

| Device | Why |
| --- | --- |
| Pixel with in-display fingerprint, latest Android | Reference device, lock-screen live wallpaper path |
| Samsung Galaxy with in-display fingerprint (One UI latest) | Largest OEM, different keyguard + wallpaper picker |
| Phone with side / rear fingerprint | Plaque default placement |
| Small screen (~360 dp wide) | Tab touch targets |
| Tablet or foldable (emulator OK) | Layout doesn't break |
| API 29 emulator | Minimum SDK |
| Device with work profile | Work apps, paused profile |

### 6.4 Lock-screen verification

- Plaque within ±4 dp of the fingerprint icon after calibration on reference devices.
- Clock and notifications never overlap the plaque or title (screenshots per device).
- Animation stops when screen off / wallpaper not visible (verify with frame logging).
- Unlock still works if our app is force-stopped or uninstalled (system fallback).

## 7. Release readiness checklist

- [ ] Targets the current Play-required API level (36+ as of 2026-12)
- [ ] No `INTERNET` permission in merged manifest; Data safety form = "no data collected"
- [ ] All Play policy items in [RELEASE.md](RELEASE.md) done
- [ ] Store listing passes forbidden-words check and originality review
- [ ] Closed test: 12+ testers, 14+ days, feedback triaged
- [ ] Crash-free on closed test (Play Console vitals), no ANRs
- [ ] Phase 5 usability targets met
- [ ] Final vision review signed off by Mason
