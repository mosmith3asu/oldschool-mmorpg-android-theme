# 0012. Icon and tab customization (Phase 3)

- Status: Proposed (accept at the Phase 3 review)
- Date: 2026-12-03

## Context

Phase 3 lets people choose an item icon per app, pixel-filter apps we have no art for, and
decide what each of the 14 tabs does. Icons must stay independent files referenced by
string id (ADR 0005), colours must come from the design files only (ADR 0008), and
features must not depend on each other (ADR 0004).

## Decision

1. **One rule decides an app's icon** (`IconRules` in `:core:model`, unit tested):
   a per-app pick always wins; otherwise, with "Use suggested item icons" on and any style
   but *App icons*, the best suggestion is used; otherwise *Item icons, pixel-filter the
   rest* retro-izes the app icon and the other styles keep the app's own icon. Suggestions
   come from `catalog.json` `suggestFor`: package hints first, then standard intent
   categories (`APP_MESSAGING`, `APP_MAPS`, ...) resolved against installed apps.
2. **Per-app picks live in Room** (`icon_overrides`, key = package, class, user serial;
   `kind` = item / app / retro plus the item's string id). Database version 2 adds the
   table with a Room `AutoMigration(1 → 2)`. Picks for an uninstalled package are deleted.
3. **Retro-ize is a pure function** (`RetroFilter`, `:core:icons`): scale to 30 px, binary
   alpha, snap every pixel to the art palette, add a 1 px outline in the palette's darkest
   colour → a 32 px item-sized icon drawn nearest-neighbour. The palette is read at runtime
   from `design/palette.gpl`, which the icon-assets build step now ships next to the
   catalog, so a palette change in `design/` needs no code change.
4. **`ThemedIcons` (`:core:data`) is the single icon source** for the inventory, tabs and
   picker; it returns the bitmap plus whether it is pixel art (nearest-neighbour at a whole
   scale) or an app icon (smooth scaling).
5. **Tab edits are pure list operations** (`TabEdits`): the 14 tabs form one ordered list
   (top bar, then bottom), so "Move earlier / later" can carry a tab across bars. Tabs
   are opened for editing by long-press (with a matching accessibility action), by tapping
   an empty tab, or from Settings → Tabs.
6. **`:app` hosts cross-feature screens.** The inventory reports "Change icon", tabs report
   "Customize", settings report "Item icons" / "Customize tabs"; `HomeScreen` shows the
   icon picker or tab editor inside the stone frame. No feature imports another.
7. **Notification and Quick-settings actions** call `StatusBarManager` reflectively with
   the normal `EXPAND_STATUS_BAR` permission, as other launchers do; if an OEM blocks it the
   tab does nothing. New tab actions: Quick settings, Wallpaper, Show/hide labels,
   Lock/unlock layout (stored by enum name; only append).

## Consequences

- Redrawing an item icon or changing the palette still needs no code change.
- The retro filter is deliberately simple; better results (dithering, shading) can replace
  `RetroFilter.apply` without touching callers.
- The reflective status-bar call may stop working on a future Android; it fails silently.
- Not in this ADR: widget resize, pouches, hidden apps, badges, Stats/Music/Companions/Quests
  panels, backup/restore, drag-onto-tab; Spellbook still shows apps' own icons.
