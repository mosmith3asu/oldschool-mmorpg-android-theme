# Heuristic evaluation of the Phase 1 prototype

Reviewer: Claude (expert review, before user testing) · Date: 2026-12-03 ·
Method: Nielsen's 10 usability heuristics, severity 0–4 (see [research plan](research-plan.md)).

An expert review catches the obvious problems so the five participants can spend their
time on the ones only real users find. Every item below is a hypothesis for round 1.

## Findings

| # | Heuristic | Finding | Severity | Proposed change |
| --- | --- | --- | --- | --- |
| H1 | Recognition rather than recall | The 14 tabs are icon-only. New users must guess what each opens; actions (Search, Notifications) look the same as panels. | 3 | Show the tab name in a small parchment tooltip while a tab is pressed, and a one-time coach mark after first run. Test in round 1 before building. |
| H2 | Recognition rather than recall | Labels are off by default. With item icons, "which one is Email?" may need recall (scroll vs letter). | 3 | If A2 fails in testing, default labels to "On long-press" and show labels for 2 s after each page change. |
| H3 | Visibility of system status | An empty slot does nothing on tap. | 2 | Done in prototype: tapping an empty slot says "Long-press an empty slot to add something." |
| H4 | Flexibility and efficiency | Customizing an App tab opens on the App list, so switching it to a panel takes an extra tap (seen in T3). | 2 | Order the sheet as Panel, App, Action always, and open on Panel. Measure in T3 first. |
| H5 | Consistency and standards | Dropping an app on another app swaps them (DESIGN.md §4). Most Android launchers create a folder instead. | 2 | Decision for Mason: keep swap (inventory feel) or create a pouch (platform habit). Watch for it in T1. |
| H6 | Error prevention | Dragging an app onto a tab silently replaces what the tab did. | 1 | Undo toast is in place. Consider a confirm only when replacing a Panel tab. |
| H7 | Match with the real world | Calibration presets are estimates, not measured device positions. "Use preset" may line up on screen but not on a real phone. | 2 | Phase 4: measure sensor positions on the reference devices (VALIDATION.md §6.3) and label presets by measured model families. |
| H8 | Aesthetic and minimalist design | The lock screen shows the gate title, clock, notifications and plaque. Several notifications could overlap the title tablet. | 2 | Phase 4 screenshot check per device (VALIDATION.md §6.4). Option: hide the title when notifications are showing. |
| H9 | Help and documentation | No in-app help beyond toasts and onboarding. | 1 | Add an "Examine" style hint to Options (for example "How do I add a widget?"). |
| H10 | User control and freedom | Remove, Uninstall, tab changes, icon changes and page removal all have Undo or a confirm. | 0 | Keep. |
| H11 | Error messages | Errors say what happened and what to do ("Not enough room. The Clock widget needs 4 by 2 empty slots. Try another page."). | 0 | Keep; follow DESIGN.md §9. |
| H12 | Accessibility (extra) | Tab plates are 36 art px. On a 360 dp phone the scale gives about 48 dp, right at the minimum. | 2 | Keep the 6-visible-plus-overflow fallback from DESIGN.md §6 for narrow screens; verify on the 360 dp device. |

## What works well

- One long-press menu for every item, with the primary action first in gold.
- Every gesture has a non-gesture path: Move in the menu, nudge buttons and arrow keys in
  calibration, keyboard menu (Shift+F10 or M).
- Settings use the system font for body text, so the pixel font never carries long reading.
- Sound is off by default; flames have a low-power mode and respect "Remove animations".
