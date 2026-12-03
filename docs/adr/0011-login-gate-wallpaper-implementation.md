# 0011. Login gate: one pure scene renderer for the live wallpaper, the still image and calibration

- Status: Proposed
- Date: 2026-12-03

## Context

Phase 4 turns the Phase 0 spike into the real lock-screen gate (ADR 0003): the scene from
DESIGN.md §3.5 (grey brick hall, two columns, arched passage onto misty light, braziers with
pixel flames, slate login panel with a Play Now box), animated, with a "Play Now" panel the
user lines up with their fingerprint icon, and a still-image fallback for phones that can't
put a live wallpaper on the lock screen. Three places draw the gate: the wallpaper engine,
the still image set with `FLAG_LOCK`, and the calibration preview. If they drew it
separately they would drift apart, and calibration would lie.

## Options

1. Draw the scene with Compose in the app and something else in the wallpaper.
2. Ship pre-rendered sprite sheets from `art/` and composite them.
3. One pure Kotlin renderer that paints the scene into a small ARGB buffer (120 art px
   wide), used by all three, with text drawn at device resolution in our own pixel font.

## Decision

Option 3.

- `wallpaper/…/scene/` is pure Kotlin (no Android types): `GateScene` (port of the design
  prototype's `gate.js` and plaque sprite, same geometry), `GateLayout` (geometry and the
  sensor anchor), `FlameField` and `Embers` (procedural fire), `GateText` + `PixelFont` (an
  original 5x7 bitmap font, so no third-party game font, ADR 0002), `GateSettings` and
  `SensorPreset`. It is unit tested on the JVM.
- Colours come only from the generated design tokens (`tokenGatePalette()` maps scene
  roles to `ramp.*`), so restyling `design/tokens/base.json` restyles the gate.
- `GateRenderer` scales the buffer with nearest-neighbour filtering onto an Android
  `Canvas`. The live wallpaper, `LockScreenWallpaper.applyStill` and the setup preview all
  use it, so calibration matches what the lock screen shows.
- Gate settings live in their own DataStore file (`login_gate`), owned by `:wallpaper`,
  because the wallpaper engine reads them and must not depend on launcher modules.
- The setup screen is a new `:feature:gate` module with its own full-screen, edge-to-edge
  activity, so the preview maps 1:1 onto the real lock screen. Options → "Set login gate
  wallpaper" opens it. A separate feature keeps Phase 3 work in `:feature:settings` free
  of conflicts.
- Motion: 12 fps (8 in low power) from the `motion.flames` tokens, nothing runs while the
  wallpaper is hidden, and with flames off or system animations removed the engine draws a
  single still frame. Idle animation is flames, rising sparks and dithered flickering
  torchlight on nearby bricks.
- Presets are broad groups (in-display low, in-display higher, side/back/face), not device
  models: Android has no public API for the sensor position. Device presets get added from
  the lock-screen spike results.

## Consequences

- One golden image (`feature/gate/src/test/screenshots/Gate_default.png`) covers the
  wallpaper's look on Android; scene geometry is checked by JVM tests.
- The prototype (`gate.js`) and the Kotlin scene must change together; DESIGN.md §3.5 is
  the shared geometry table.
- The token generator now also emits numeric motion tokens (`SatchelMotion.FLAMES_FPS_*`).
- 2026-12-03, after the near-copy decision: the panel is 104 x 60 with no socket ring (the
  fingerprint icon sits in the Play Now box, under the words), phones without an in-display
  sensor get "Swipe up to play" there, and our own gold "Satchel" wordmark sits at 0.32 of
  the screen height. All text, the wordmark included, is `GateText` runs in the pixel font.
- Still open: battery measurement on real phones (VALIDATION.md §6) and the unlock
  transition in the launcher.
