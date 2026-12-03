# 0009. Launcher MVP architecture (Phase 2)

- Status: Proposed (accept at the Phase 2 vision review)
- Date: 2026-12-03

## Context

Phase 2 turns the scaffold into a working Home app: the 4x7 inventory with pages, drag
and drop, widgets, two tab bars, the Spellbook and Options panels, work-profile apps and
live app updates. Several choices shape how later phases build on it.

## Decision

1. **Layout rules live in pure Kotlin.** `InventoryGrid` (`:core:model`) owns placement:
   one item per slot, widgets cover a rectangle and must fit the page, a 1x1 item dropped
   on another 1x1 item swaps, widgets move only into free space. Every edit returns a new
   item list or `null`, and is unit tested on the JVM.
2. **Room stores the layout keyed by slot** (`home_items`, primary key `page, slot_index`;
   `tabs`, key `bar, slot_index`). An edit reads the layout, applies an `InventoryGrid`
   rule and writes the whole layout back in one transaction (`replaceAll`) under a mutex.
   Layouts are tiny (at most 9 x 28 rows), and this makes swaps atomic without temporary
   keys. Unknown or invalid rows are skipped, never fatal. Schemas are exported to
   `core/database/schemas/`.
3. **Settings use Preferences DataStore for now** (labels, lock layout, page count, frame
   style, first-run flags). Proto DataStore (ADR 0004) can replace it when settings grow;
   only `SettingsDataSource` would change.
4. **Apps come from `LauncherApps` for every profile** in `LauncherApps.profiles`, with a
   `LauncherApps.Callback` plus managed-profile broadcasts turned into one shared Flow.
   Any change reloads the (small) list. Work apps carry a flag and the system's badged
   icon; paused profiles and suspended apps show dimmed. Package visibility comes from a
   `<queries>` block for `MAIN/LAUNCHER`; no `QUERY_ALL_PACKAGES`.
5. **One gesture detector per inventory.** A single `pointerInput` over the pager handles
   tap, long-press (menu) and long-press-then-move (drag), so a drag can cross slots and
   pages. Before the long-press the pager owns horizontal swipes; after it, moves are
   consumed in the Initial pass. Slots expose the same actions to TalkBack and Switch
   Access through semantics (click, long-click, custom actions "Open menu", "Move",
   "Remove"), and "Move" also exists as a tap-to-place mode for people who can't drag.
6. **Widgets:** one `AppWidgetHost` (in `:feature:inventory`) creating host views that
   detect long-press themselves. Binding uses `bindAppWidgetIdIfAllowed`, then the system
   `ACTION_APPWIDGET_BIND` dialog. The configure activity can only report back through
   `Activity.onActivityResult`, so `HomeActivity` forwards that one result code to the
   widget host. Default spans come from `targetCellWidth/Height` (Android 12+) or the
   provider's minimum size.
7. **Design tokens are generated at build time.** `satchel.design.tokens` (build-logic)
   reads `design/tokens/*.json` and generates `DesignTokens.kt`: `SatchelColors` with one
   instance per frame style, the art palette, spacing, type sizes, motion and art sizes.
   No hand-copied colour values remain in Kotlin.
8. **Icons ship from `art/icons/`** via `satchel.icon.assets`, which copies only the PNGs
   and `catalog.json` into the `icons/` assets folder of `:core:icons` (ADR 0008 §4).
9. **Default tabs and starter inventory resolve "phone functions" to the user's default
   apps** (`DefaultAppRole` → dialer, messaging, camera, browser…). Panels that arrive in
   Phase 3 (Stats, Quests, Companions, Music) show a short placeholder.

## Consequences

- Feature modules stay independent; the build fails if a feature depends on another.
- A visual restyle (new token values or redrawn icons in `design/` and `art/icons/`) needs
  no launcher code change: rebuild, then re-record the screenshot goldens.
- Moving an item is one DB write of the whole layout; fine at this size, revisit only if
  layouts grow by orders of magnitude.
- The deprecated `onActivityResult` path stays until widget configuration gets an
  ActivityResult-friendly API on our minimum SDK.
- Not in this phase: "Change icon" (Phase 3 icon picker), app shortcuts, pouches, tab
  customization, drag onto a tab, notifications action, widget resize handles.
