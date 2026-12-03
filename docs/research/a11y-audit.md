# Accessibility audit (Phase 5)

- Date: 2026-12-03 · Build: `main` after PR #20 plus the Phase 5 branch
- Standard: WCAG 2.2 AA where it applies to mobile, Android accessibility guidance, and
  the requirements in [DESIGN.md §6](../DESIGN.md#6-accessibility)
- Method: code review of every screen against §6, the token contrast check
  (`design/tools/check_assets.py -v`), Compose semantics tests on Robolectric, and the
  manual TalkBack / Switch Access passes below (to be run on a phone before the closed
  test; results go in the last table).

Severity: **High** blocks a task for some users · **Medium** makes a task slow or
confusing · **Low** polish.

## Findings and fixes

| # | Area | Finding | Sev. | Status |
| --- | --- | --- | --- | --- |
| A1 | Contrast | Parchment text on the red danger fill (danger buttons, "Drop here to remove") was 4.23:1, under 4.5:1. | High | Fixed: new token `text.onDanger` (bone, 4.79:1) in all three frame styles; the pair is now checked. |
| A2 | Contrast | The gold focus colour is only 1.8 to 2.8:1 on the light stone tab plates. | Medium | Fixed: the focus ring is two-tone (gold outside, ink inside), so one edge always passes 3:1. Pairs added to the check. |
| A3 | Keyboard / Switch Access | No visible focus indicator anywhere. | High | Fixed: `Modifier.focusRing` (gold + ink, 3 dp) on tabs, buttons, menu entries, settings rows, pickers and inventory slots. |
| A4 | Keyboard | Inventory slots couldn't take keyboard or D-pad focus; the grid only had a touch gesture detector. | High | Fixed: slots are focusable; Enter / D-pad centre opens, Menu or Shift+F10 opens the item menu. |
| A5 | Focus order | Empty slots were composed before items, so keyboard focus jumped around the grid. | Medium | Fixed: slots are emitted in row-major order (top tabs, grid, bottom tabs). |
| A6 | Non-gesture alternatives | Slot actions offered Open menu, Move and Remove, but not Change icon (§6). | Medium | Fixed: "Change icon" custom action on app slots. Test: `InventoryAccessibilityTest`. |
| A7 | Touch targets | On low-density phones (for example 720 px at 2x) tab plates are 36 dp. | Medium | Fixed: tab buttons keep a 48 dp minimum target around the plate. Test: `AccessibilityTest`. |
| A8 | Screen reader | Options rows read "Haptics, On, switch, on" and "black diamond, Granite, radio button". | Low | Fixed: visible On/Off words and ◆/◇ markers are hidden from TalkBack; the role already announces the state. Same fix on the gate setup and tab editor. |
| A9 | Screen reader | Options section titles weren't headings, so TalkBack users couldn't jump between groups. | Low | Fixed: section titles are headings; they're upper-cased with the user's locale. |
| A10 | Localization | Two strings were built by concatenation (widget size row, "automatic" note), which breaks word order in other languages. | Low | Fixed: single format strings with translator comments. |
| A11 | Sound | Sounds could have become the only feedback for drop and remove. | Low | By design: every cue pairs with a visible change; sounds default off and never play in silent or vibrate mode (ADR 0014). |
| A12 | Text scaling | All text is in sp and labels truncate with the full name in the slot description. There is no pixel font in the launcher yet, so the "swap to system font at 1.3x" rule has nothing to swap. | Info | Re-check when a pixel font is chosen (pending decision). |
| A13 | Motion | The gate wallpaper already draws one still frame when "Remove animations" is on, and Compose page animations follow the system animation scale. | Info | No change. |
| A14 | Lock screen text | The gate's pixel font covers Latin letters only; a custom title in another script draws fallback glyphs. | Medium | Fixed: a line with any character the pixel font lacks is drawn in the system font (bold, same centre, cap height and shadows, fitted to the panel). Test: `GateTextTest`. |
| A15 | Narrow screens | §6 asks for 6 tabs + overflow below 336 dp. Seven 48 dp targets fit from 336 dp up, which covers current phones. | Low | Open, low priority. |
| A16 | Automated checks | VALIDATION.md §6.1 lists ATF checks inside Compose tests. The first tests asserted semantics directly instead. | Low | Fixed: the Accessibility Test Framework (`enableAccessibilityChecks()`) runs on Robolectric over the design-system sample, the inventory and Options in every CI run. |
| A17 | Keyboard | On the CI emulator, 50 injected Tab key presses never put focus on a tab or slot (no node reported as focused), although Robolectric tests show the slots and tabs are focusable. It may be how the emulator injects keys, or initial keyboard focus may really be missing. | Medium | Open: check with a real keyboard in the manual keyboard pass below; if focus doesn't enter, request initial focus on the first tab when a key event arrives. |

## Automated coverage added

- `core/designsystem/.../AccessibilityTest.kt`: 48 dp targets and roles for tabs, stone
  buttons and menu entries, at pixel scale 1 on an mdpi phone.
- `feature/inventory/.../InventoryAccessibilityTest.kt`: slot announcements, the full set
  of custom actions (Open menu, Move, Change icon, Remove) and that they do what they say,
  move-by-accessibility, and that slots take focus.
- `design/tools/check_assets.py`: now also checks muted text on the inventory, text on
  danger fills, and the focus ring on frames, menus and tab plates.
- Design-system goldens re-recorded for the danger-button text colour and the 48 dp
  tab target (`DesignSystemSample*.png`).
- `AccessibilityChecksTest` (design system), `InventoryAccessibilityTest` and
  `SettingsAccessibilityChecksTest`: Google's Accessibility Test Framework on Robolectric
  (labels, touch targets, traversal order). Contrast stays with `check_assets.py`, which
  checks the token pairs directly.
- The Macrobenchmarks find views by their spoken labels, so a renamed or missing
  description fails the performance run too (ADR 0013).

## Emulator smoke run (no phone needed)

TalkBack and Switch Access ship in Android Accessibility Suite from the Play Store, which
the AOSP emulator images used in CI don't have. What can run there does, in
`performance.yml` on the release build (`AccessibilitySmokeTest`):

- every slot on page 1 exposes a spoken label to the accessibility tree (28 of 28).

A keyboard-focus check was tried there too and failed (A17), so keyboard focus moves to
the manual pass.

The passes below still need a phone, because they check what is actually spoken and how
scanning feels.

## Manual passes (run on a phone)

Use a release-like build (`./gradlew :app:installBenchmarkRelease` or the CI debug APK),
Granite frame style, default tabs, starter inventory.

**TalkBack** (Settings → Accessibility → TalkBack):

1. Swipe through the home screen. Expected order: top tabs left to right, slots 1 to 28
   row by row, page indicator, bottom tabs. Each slot says "*App*, slot *n* of 28, page
   *p*" or "Empty slot *n*, page *p*".
2. On an app slot, open the actions menu (three-finger tap or the TalkBack menu). Expected:
   Open menu, Move, Change icon, Remove. Move Camera to an empty slot using only Move.
3. Double-tap and hold a tab. Expected: "Customize tab" opens the tab editor.
4. Open Options. Swipe by headings. Toggle Sound effects; it should say "on" once.
5. Turn on Remove animations; the gate preview shows a still frame.

**Switch Access** (one switch, auto-scan, or two switches: Next + Select):

1. Scan reaches every tab and every slot; the item menu opens with Select.
2. Complete T1 (add Camera to a slot) and T3 (replace a bottom tab) without touch.

**Keyboard** (Bluetooth keyboard or `adb shell input keyevent`): Tab / arrow keys move the
gold ring through tabs and slots; Enter opens; Menu opens the item menu.

| Pass | Device / Android | Date | Result | Issues |
| --- | --- | --- | --- | --- |
| TalkBack | | | | |
| Switch Access | | | | |
| Keyboard | | | | |
