# 0014. Sound and haptic feedback (Phase 5)

- Status: Proposed (accept at the Phase 5 review)
- Date: 2026-12-03

## Context

DESIGN.md asks for optional, original sound effects and haptics: a "use" click when an app
opens, a light tick on slot snap, a heavier one on drop and remove. Sounds must be off by
default, never play in silent or vibrate mode, and never be the only feedback (§5, §6).
ADR 0002 rules out any game audio, and we have no sound designer.

## Decision

1. **Sounds are synthesized in code.** `design/tools/sfx.py` builds four short WAVs from
   sine waves and seeded noise (`sfx_use`, `sfx_tab`, `sfx_move`, `sfx_remove`, 3 to 10 KB
   each, about -6 dBFS) into `core/designsystem/src/main/res/raw/`. Re-running the script
   gives identical files; each one has a row in `art/provenance.csv`.
2. **One feedback entry point.** `:core:designsystem` defines `Cue` (USE, TAB, MENU, SNAP,
   DROP, REMOVE) and `SatchelFeedback`, provided through `LocalSatchelFeedback`. Features
   call `perform(cue)` and never touch `SoundPool` or haptics directly, so they stay
   independent of each other and of the settings store. Previews and tests get the silent
   default.
3. **The shell owns the settings.** `HomeScreen` builds the feedback with
   `rememberSatchelFeedback(sounds, haptics)` from the Options toggles "Sound effects"
   (default off) and "Haptics" (default on). Sounds use a two-stream `SoundPool` with
   sonification attributes and are skipped unless the ringer mode is normal. Haptics use
   Compose's `HapticFeedbackType` (LongPress, SegmentTick, Confirm, Reject), which picks
   the best constant per Android version.
4. **No sound on the lock screen.** The gate wallpaper stays silent; a crackling fire on
   every screen wake would be the opposite of calm. "Gate open" and "fire crackle" from
   DESIGN.md §7.4 are dropped for v1.

## Consequences

- Adding a cue is one enum value, one mapping and (optionally) one generated file.
- Sound design is limited to what we can synthesize; if a real sound designer joins,
  their files replace the WAVs under the same names, with provenance rows.
- `InventoryUiState.haptics` is gone; the inventory no longer reads settings for feedback.
