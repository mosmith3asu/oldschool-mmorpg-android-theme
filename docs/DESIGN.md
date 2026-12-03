# Design Spec

Status: draft v2 (Phase 1 design pass) · Owner: Mason · Last updated: 2026-12-03

Phase 1 outputs: tokens in [`design/tokens/`](../design/tokens/), icons in
[`art/icons/`](../art/icons/), clickable prototype in
[`design/wireframes/prototype/`](../design/wireframes/prototype/). See
[`design/README.md`](../design/README.md).

How the product looks, feels and behaves. Engineering plan: [PLAN.md](PLAN.md).
How we check it: [VALIDATION.md](VALIDATION.md).

---

## 1. Vision pillars

Every design and code review asks: *does this change strengthen at least one pillar
and weaken none?*

1. **"It feels like logging into an old MMO."** Chunky stone frames, warm torchlight,
   pixel items, satisfying clicks. Nostalgic, not parody.
2. **The inventory is the home screen.** 4 columns x 7 rows, items snap to slots,
   moving an app feels like moving an item.
3. **Everything is customizable, nothing is required.** Defaults look great; every
   themed element (icons, tabs, sounds, flames) can be changed or turned off.
4. **A real launcher first.** Fast, stable, works with widgets, work profiles and
   accessibility services. The theme never gets in the way of using the phone.
5. **Original and respectful.** Our own art, name and sounds. Evokes the genre;
   copies no game.

### Brand rules (quick reference)

| Do | Don't |
| --- | --- |
| Hand-drawn pixel art on a fixed grid, limited palette | Upscaled photos, gradients inside sprites, anti-aliased pixel edges |
| Warm stone browns/greys, gold/yellow text, ember oranges | Material-style flat cards, pure black/white UI |
| Short, playful item-flavoured copy ("Examine") | Lore or names from any existing game |
| Clicks, chimes, crackle, all optional | Sounds that play without the user enabling them in silent mode |
| Motion that is quick and snappy (≤ 200 ms for UI) | Long blocking animations; motion when "remove animations" is on |

---

## 2. Visual language

### 2.1 Palette (Phase 1 tokens)

| Token | Hex | Use |
| --- | --- | --- |
| `stone.900` | `#2B2620` | Deep frame shadow |
| `stone.700` | `#4A4237` | Frame body |
| `stone.500` | `#6B6153` | Frame highlight |
| `stone.700` | `#4A4237` | Inventory and menu background (Granite) |
| `slot.hover` | `#5A4E3C` | Pressed / drag-target slot |
| `text.gold` | `#FFD34D` | Primary label text on dark |
| `text.parchment` | `#F2E6C9` | Body text |
| `accent.ember` | `#FF7A1A` | Flames |
| `tab.selected` | `#4A100C` | Selected tab fill (dark red), drawn pressed in |
| `text.item` | `#FFB347` | Item names in the right-click menu |
| `accent.danger` | `#C8352C` | Destructive actions (Remove/Uninstall) |
| `badge.count` | `#FFFF00` | Stack-count badge number |

All text/background pairs must meet WCAG AA contrast (VALIDATION.md §3). Tokens live in
`design/tokens/*.json` and generate `core/designsystem/.../DesignTokens.kt`.

Phase 1 turned these into a full token set ([ADR 0008](adr/0008-design-tokens-and-icon-sources.md)):

- `base.json` holds the **art palette** as 18 ramps (ink, stone, granite, fieldstone, sand,
  leather, wood, hide, parchment, bone, gold, iron, red, ember, green, blue, violet, teal), plus
  art sizes, spacing, type and motion. Every sprite pixel must be one of these colours.
- `theme.granite.json` (default), `theme.sandstone.json` and `theme.slate.json` map the
  semantic tokens above (`color.frame.*`, `color.text.*`, `color.menu.*`, ...) onto
  the ramps. These are the three **Frame style** options in Settings.
- Destructive **text** uses `text.danger` (`red.4`, `#F5A08A`) because `#C8352C` is only
  3.0:1 on the dark menu. `accent.danger` stays for filled buttons.
- `design/tools/check_assets.py` checks 13 colour pairs in all three frame styles (all pass
  AA; `tab.selected` on `tab.plate` needs 3:1 as a non-text indicator).
- Closer-to-reference pass (2026-12-03, [ADR 0010](adr/0010-closer-to-reference-look.md)):
  stone-grey tab plates, dark red selected tab, a darker menu with an ink header, and the
  `fieldstone` ramp for the login gate's brick hall. Then, after Mason chose a near-copy,
  reference wording ("Choose Option", "Welcome to …"), rounded tab plates and colours
  sampled from the references (ADR 0002 amendment). Then, at Mason's request for an
  almost identical copy, tab icons with the reference subjects and order (§7.2), a
  reference-shaped login panel and our own "Satchel" wordmark where the logo sits.

### 2.2 Pixel grid

- Base unit: **1 art pixel = N device pixels**, N an integer chosen per screen
  (`floor(screenWidthPx / artWidth)`), so pixels never blur.
- Item icons: **32 x 32 art pixels**, transparent background, 1-art-pixel dark outline,
  light source top-left.
- Tab icons: **26 x 26 art pixels** on a **36 x 36** tab plate (was 33 x 36; square so a
  32 x 32 item icon fits on an App tab at 1:1). 7 plates = 252 art px, the width of the
  inventory frame.
- Frame: a fluted stone pillar on each side of the inventory (14 art px wide, tiled
  vertically) with capitals and bases (18 x 10) at the ends, and a thin dark lintel top and
  bottom. It stretches to any screen height without distortion.

### 2.3 Typography

- Display / labels: OFL-licensed pixel font (candidate chosen in Phase 0) at integer sizes.
- Body / settings: system font (Roboto / OEM) for readability.
- **Accessibility override:** when the system font scale ≥ 1.3 or the user enables
  "Readable text", all text switches to the system font.

---

## 3. Screens

### 3.1 Home: the Inventory

```
┌────────────────────────────────────────┐  ← status bar (transparent, edge-to-edge)
│ [⚔][📊][🧭][🎒][🧍][✦][📖]           │  ← TOP TAB BAR (7 tabs)
│ ┃ ┌────┬────┬────┬────┐ ┃              │
│ ┃ │ 🧪 │ 🧪 │ 🧪 │ 🧪 │ ┃              │
│ ┃ ├────┼────┼────┼────┤ ┃              │
│ ┃ │ 🗡 │ ⏳ │ 📜 │ 🗺 │ ┃              │  4 x 7 = 28 slots per page
│ ┃ ├────┴────┴────┴────┤ ┃              │  widgets span whole cells
│ ┃ │   WIDGET 4x2       │ ┃              │  (e.g. 4x2 clock/weather)
│ ┃ ├────┬────┬────┬────┤ ┃              │
│ ┃ │    │    │    │    │ ┃  ...         │
│ ┃ └────┴────┴────┴────┘ ┃              │
│ [👥][🙂][😠][🚪][🔧][🕺][🎵]           │  ← BOTTOM TAB BAR (7 tabs)
└────────────────────────────────────────┘  ← gesture nav area (insets respected)
        • ○ ○   page indicator (only if > 1 page)
```

(Emoji are placeholders for original pixel icons.)

- **Grid:** fixed 4 x 7 per page (brand). Users can add pages (swipe horizontally).
- **Slots:** empty slots show nothing (like an empty inventory). Labels off by default;
  setting: Off / On / On long-press.
- **Widgets:** occupy rectangular spans (1x1 up to 4x7). Resize handles snap to cells.
  The widget area gets a recessed "slot" background so foreign widgets still look framed.
- **Pouch (folder):** an item that opens a small 4 x N overlay grid.
- **Badges:** opt-in notification counts shown as the item stack number in the
  top-left corner in `badge.count` yellow.

### 3.2 Tab bars and panels

- Two bars, 7 tabs each = **14 configurable tabs**.
- Each tab is one of: **Panel** (switch the content inside the stone frame), **App**
  (launch), **Action** (system action), or **Empty**.
- The selected panel tab is drawn pressed in with a dark red fill (`tab.selected`); the
  inverted bevel is the non-colour cue.

Built-in panels (all original concepts):

| Panel | What it shows | Default tab |
| --- | --- | --- |
| Inventory | The 4x7 home grid | Top, centre |
| Spellbook | A–Z app drawer with search, as a grid of "spells" | Top |
| Stats | Battery, storage, screen time, steps (if available) shown as "skill levels" | Top |
| Companions | Starred contacts as shortcuts (opt-in, uses the system contacts provider) | Bottom left |
| Quests | Calendar agenda / tasks widget slot | Top |
| Music | Now-playing controls (needs notification access, opt-in) | Bottom right |
| Options | Launcher settings | Bottom |

Actions: Open notifications, Quick settings, Search, Launcher settings, Wallpaper
picker, Lock-screen calibration, Toggle labels, Lock / unlock layout.

Customizing (Phase 3): long-press any tab, tap an empty tab, or Settings → Tabs. Each tab
can be a panel, an app, an action or empty, and *Move earlier / later* walks all 14 tabs
(top bar first), so a tab can move between bars. Left-handed mode mirrors both bars.
Lock-screen calibration arrives with Phase 4.

### 3.3 Long-press context menu ("right-click menu")

A small dark menu at the touch point, styled like an old MMO right-click menu: an ink
header bar ("Choose Option"), then each option as a verb followed by the item name in
`text.item` orange, for example "Open **Camera**". Dark so every text colour passes AA:

`Open Camera` · `Move Camera` · `Change icon` · `Examine Camera` (app info) ·
`Shortcuts ▸` (app shortcuts) · `Remove Camera` · `Uninstall Camera` (red) · `Cancel`

Drag starts after a long-press + move, so the menu and drag don't fight.

### 3.4 Icon picker

- Opened from `Change icon` or Settings → Item icons.
- Shows **Suggested** (icons tagged for this app's category), then all icons grouped.
  Starter groups: Tools, Scrolls, Potions, Treasures, Gear. (Food, Weapons and
  Creatures come with later icon batches.)
- Options: `Use item icon` · `Use app's own icon` · `Retro-ize app icon` (pixel filter).
- Live preview in a slot before applying.
- Built (Phase 3): `Automatic` (back to the style setting + suggestion), `App's own icon`,
  `Retro-ize`, then Suggested and every item icon by group; `Apply` / `Cancel`. Settings →
  Icons → *Item icons per app* lists every app with its current icon.
  Rules and storage: [ADR 0012](adr/0012-icon-and-tab-customization.md).

### 3.5 Lock screen: the Login Gate (wallpaper)

```
┌──────────────────────────────┐
│ brick │ ║col║ vault ║col║ │  │ ← system clock + notifications (top ~28%)
│ hall  │ ║   ║ ╭───╮ ║   ║ │  │
│  🔥   │ ║   ║ │ ░ │ ║   ║   🔥│ ← iron braziers on twisted stands, pixel flames
│  ╤    │ ║   ║ │ ░ │ ║   ║   ╤ │   arched passage opening onto misty light
│  │ ┌──────────────────────┐ │ │
│  │ │ Welcome to Satchel   │ │ │ ← slate login panel; greeting = gate title
│  │ │ ┌──────────────────┐ │ │ │
│  │ │ │    Play Now      │ │ │ │ ← framed box; the system fingerprint icon (◉)
│  ┴ │ │       (◉)        │ │ ┴ │   sits in its socket ring
│    └──────────────────────┘   │
└──────────────────────────────┘
```

Geometry (on a canvas 120 art px wide; y as a fraction of screen height), shared by the
prototype (`gate.js`, `GATE`) and the wallpaper:

| Part | Where |
| --- | --- |
| Clock safe zone | y 0 to 0.28: nothing important drawn there |
| Columns | x 20–40 and 80–100, full height, plinths 0.80 to the floor at 0.86 |
| Arched passage | x 44–76, springline 0.47, round top; misty light at the far end (`fieldstone.3/4`) |
| Braziers | bowls centred at x 10 and 110, bowl top 0.60, stands to the floor; fire grid 22 x 44 |
| Wordmark | our own "Satchel" in gold, centred at y 0.32 (where the reference has its logo) |
| Login panel | 104 x 60 art px, sensor anchor at (52, 38) inside it; Play Now box 72 x 31 at (16, 17); greeting 7 and "Play Now" 20 art px below the panel top |

- No third-party logo or lookalike: our own plain gold wordmark only. The custom gate
  title is the panel's yellow greeting (default "Welcome to Satchel"). The fingerprint
  icon sits where the reference shows its second yellow line; phones without an
  in-display sensor show "Swipe up to play" there instead. Leave the clock and
  notification area clear.
- **Calibration:** Settings → Lock screen → "Align Play Now". The user drags the login panel
  over a phone outline (the panel moves; the scene stays); presets for common devices; "Test it" tells them to lock the
  phone and check. Stored per device in DataStore.
- Phones without an in-display sensor: login panel at the default lower-third position.
- Static fallback is rendered from the same scene at the device's resolution.

### 3.6 Onboarding (first run)

1. Welcome gate ("Press Play" to begin).
2. Set as Home app (system role dialog) with a one-line why.
3. Choose a starting layout: **Classic** (themed icons + suggestions applied), **Mine**
   (keep system icons), **Empty**.
4. Optional: set lock-screen wallpaper + align the Play Now panel.
5. Optional permissions, each with a plain-language reason: notification access
   (badges, music), contacts (Companions).

Every step is skippable and reachable later from Settings.

---

## 4. Interactions

| Gesture | Result |
| --- | --- |
| Tap item | Launch app (with a short "use" click sound if enabled) |
| Long-press item | Context menu |
| Long-press + drag | Move; drop on item = swap; drop on empty = move; drop on tab = assign to tab; drag to bottom "Drop" zone = remove |
| Long-press empty slot | Add: App · Widget · Shortcut · Pouch |
| Tap tab | Switch panel / launch / action |
| Long-press tab | Customize tab |
| Swipe up on inventory | Spellbook (app drawer) — configurable |
| Swipe down | Notifications — configurable |
| Swipe left/right | Pages |
| Home button on Home | Return to Inventory panel, page 1 |

Haptics: light click on slot snap, heavier on drop/remove. All interactions have an
accessible non-gesture alternative (§6).

---

## 5. Settings catalogue

Grouped as users would look for them. ★ = v1, ☆ = later.

**Layout**
- ★ Pages: add / remove / default page
- ★ Labels: Off / On / On long-press
- ★ Lock layout (prevent accidental moves)
- ★ Swipe-up / swipe-down / double-tap actions
- ★ Left-handed mode (mirror tab bars and drop zone)
- ☆ Inventory panel opacity (show wallpaper through)

**Tabs**
- ★ Assign each of 14 tabs (panel / app / action / empty)
- ★ Reset tabs to default
- ☆ Hide top or bottom bar

**Icons**
- ★ Icon style: Item icons where available / Item icons, pixel-filter the rest / App icons
  (a per-app choice in the icon picker always wins)
- ★ Per-app icon (icon picker)
- ★ Auto-apply suggested icons to newly installed apps (on/off)
- ☆ Import third-party icon pack

**Look and sound**
- ★ Sound effects on/off (default off; never in silent/vibrate) — done (Phase 5)
- ★ Haptics on/off — done
- ★ Readable text (system font everywhere)
- ★ Frame style: Granite / Sandstone / Dark slate (palette swaps)
- ☆ Seasonal frames

**Lock screen**
- ★ Apply login-gate wallpaper (live / static)
- ★ Align "Play Now" (moves the login panel)
- ★ Flame animation: On / Low power (8 fps) / Off
- ★ Unlock transition on/off
- ★ Title text on the gate (custom text, e.g., "Welcome, Mason")

**Apps**
- ★ Hidden apps
- ★ Work profile apps: show in Spellbook with badge / separate tab
- ★ Notification badges (requires notification access)

**Backup**
- ★ Export / import layout (JSON via system file picker)
- ★ Android Auto Backup of layout + settings (no account needed)

**About**
- ★ Licences, credits, privacy statement ("no data leaves your phone"), version

---

## 6. Accessibility

Target: **WCAG 2.2 AA** where it applies to mobile, plus Android accessibility guidance.

| Area | Requirement |
| --- | --- |
| Screen readers | Every slot announces "*App name*, slot *n* of 28, page *p*"; empty slots "Empty slot *n*". Themed icon never replaces the *app's* name in announcements. |
| Non-gesture alternatives | Custom accessibility actions on items: Move to slot…, Swap with…, Remove, Change icon, Open menu. Tabs: Customize. |
| Touch targets | ≥ 48 x 48 dp. Tabs on narrow phones (360 dp / 7 ≈ 51 dp) pass; on smaller widths bars switch to 6 visible + overflow. |
| Contrast | Text ≥ 4.5:1, large text and icons ≥ 3:1 against their actual background. |
| Text scaling | Supports system font scale to 200%; pixel font swaps to system font at ≥ 1.3. Labels truncate with full name in content description. |
| Motion | Honour "Remove animations" (`ANIMATOR_DURATION_SCALE == 0`): no flames animation, no unlock transition. Low-power flames option. |
| Colour | Never use colour alone: selected tab also gets a frame inset; badges use numbers. |
| Switch Access / keyboard | Logical focus order (top tabs → grid row-major → bottom tabs), visible focus ring in gold with a dark inner line (`Modifier.focusRing`) so it shows on light tab plates too. Slots: Enter opens, Menu or Shift+F10 opens the item menu. |
| Sound | All sounds optional, never the only feedback. |

Audit and manual test protocol: [research/a11y-audit.md](research/a11y-audit.md).

---

## 7. Art and icon asset pipeline

### 7.1 Each icon is an independent file

```
art/
  provenance.csv                       # who drew it, date, tool, "original" attestation
  icons/
    items.py, tabs.py                  # sources: each icon drawn by a small function
    catalog.json                       # metadata for all icons (shipped)
    items/sealed_letter.png            # 32x32, one file per icon (shipped)
    items/hourglass.png
    tabs/tab_inventory.png             # 26x26 tab icons (shipped)
    ...
design/tools/build.py                  # sources -> PNGs, catalog.json, contact sheet
design/tools/check_assets.py           # the assetCheck rules, design-time version
```

Phase 3 points `core/icons` at `art/icons` as an assets source folder, so the PNGs are
never copied ([ADR 0008](adr/0008-design-tokens-and-icon-sources.md)). A hand-drawn PNG (Aseprite,
LibreSprite) can replace any generated one: save it over the file, list its id in
`HAND_DRAWN` in `build.py`, bump its `version`.

`catalog.json` entry:

```json
{
  "id": "sealed_letter",
  "file": "sealed_letter.png",
  "label": "Sealed letter",
  "group": "scrolls",
  "suggestFor": {
    "intentCategories": ["android.intent.category.APP_MESSAGING"],
    "packages": ["com.google.android.apps.messaging", "com.samsung.android.messaging"]
  },
  "version": 1
}
```

- **To change an icon later:** replace `sealed_letter.png` (same id) and bump
  `version`. Every user who picked it sees the new art; no code change, no data
  migration.
- **To add an icon:** drop a new PNG + catalog entry. CI validates both.
- Saved overrides store the `id` string, never a resource int.
- Suggestions resolve the user's default app for standard intent categories
  (`APP_CONTACTS`, `APP_MESSAGING`, `APP_CALENDAR`, `APP_EMAIL`, `APP_BROWSER`,
  `APP_MAPS`, `APP_GALLERY`, `APP_MUSIC`, `APP_CALCULATOR`, `APP_MARKET`, …) plus
  package hints.

### 7.2 Starter icon set (original concepts)

| Phone function | Item concept |
| --- | --- |
| Contacts | Companions banner (our "friends" icon) |
| Phone | Brass horn |
| Messages | Sealed letter |
| Email | Wax-sealed scroll |
| Camera | Scrying lens |
| Gallery | Framed painting |
| Maps | Treasure map |
| Clock | Hourglass |
| Calendar | Almanac |
| Settings | Hammer and wrench |
| Browser | Crystal orb |
| Music | Lute |
| Store | Merchant's scales (changed from coin pouch so it doesn't look like Wallet's coin purse) |
| Calculator | Abacus |
| Weather | Weather vane |
| Notes | Quill and parchment |
| Files | Iron-bound chest |
| Wallet | Coin purse |
| Fitness | Leather boots |
| Games | Bone dice |
| Potions x4 | Generic coloured potion flasks for "favourites" |
| Flashlight | Lantern (added in Phase 1) |
| Books | Open book (added) |
| Video call | Hand mirror (added) |
| Passwords | Iron key (added) |
| Reminders | Brass bell (added) |
| Bank | Gold ingots (added) |
| News | Notice board (added) |

All 31 are drawn and exported (see `design/icon-sheet.png`), plus 14 tab icons. Since
the near-copy decision (ADR 0002 amendment) the tab icons use the reference screens'
subjects, drawn by us in pixelkit (`art/icons/tabs.py`), and the default bars follow the
reference order:

| Bar | Left to right |
| --- | --- |
| Top | crossed swords (Quick settings), bar chart (Stats), compass (Quests), rucksack (Inventory), armoured figure (Wallpaper), four-point star (Notifications), leather book (Spellbook) |
| Bottom | two faces (Companions), smiley (Search), cross face (Lock layout), gate door (Align Play Now), spanner (Options), waving figure (Toggle labels), harp (Music) |

### 7.3 Flames

Procedural "pixel fire" (a heat-propagation cellular automaton on a ~64 x 48 grid, a
classic technique) mapped to the ember palette, composited over hand-drawn brazier
sprites. Cheap to run, never repeats, adjustable fps.

### 7.4 Sound

Original or CC0 SFX only, each listed with source and licence in `art/provenance.csv`.
v1 ships four sounds synthesized by `design/tools/sfx.py` (ADR 0014): `use` (app opened),
`tab` (panel switched), `move` (item dropped in a slot) and `remove`. The lock screen
stays silent, so "gate open" and "fire crackle" are dropped for v1. Haptics: long-press
on menu open, a tick on slot snap, confirm on drop, reject on remove.

---

## 8. UX practices this project demonstrates

| Practice | Artifact in this repo |
| --- | --- |
| Vision and principles | §1 of this doc |
| Proto-personas, jobs-to-be-done | `docs/research/personas.md` (Phase 1) |
| User interviews + synthesis | `docs/research/interviews.md` (affinity map summary) |
| Journey map (install → set up → daily use) | `docs/research/journey.md` |
| Low-fi → hi-fi wireframes | Figma link + exported PNGs in `design/wireframes/` |
| Interactive prototype | Figma prototype + `prototype/` HTML |
| Usability testing (task-based, think-aloud) | `docs/research/usability-round-{1,2}.md` |
| Heuristic evaluation (Nielsen's 10) | `docs/research/heuristics.md` |
| Design system + tokens | `design/tokens/`, `core:designsystem`, component catalogue previews |
| Accessibility audit | `docs/research/a11y-audit.md` |
| Content design / UX copy guide | §9 |
| Design QA via screenshot tests | Roborazzi goldens per component and screen |

## 9. Voice and copy

- Short, warm, lightly playful. Item-flavoured verbs where they stay clear ("Examine"),
  plain words where clarity matters (permissions, errors, settings).
- Permission prompts: what, why, what happens if you say no. No guilt.
- Errors say what happened and what to do: "Couldn't add that widget. The app didn't
  allow it. Try another widget."

### 9.1 Localization

- Every user-facing string lives in a module's `res/values/strings.xml`; no text is built
  by concatenation, and placeholders carry a translator comment (`%1$s` app name, ...).
- `:app` generates the per-app language list (`generateLocaleConfig`,
  `res/resources.properties`), so Android 13+ shows each translation we add under
  Settings → Apps → Language.
- Debug builds include the pseudolocales en-XA (accented, ~30% longer) and ar-XB
  (right-to-left). Check new screens in both: labels must truncate cleanly and the
  layout must mirror (left-handed mode is separate from RTL).
- Not translated: our product name in the gate wordmark. The gate's pixel font covers
  unaccented Latin letters only; a line with any other character is drawn in the system
  font instead (a11y-audit.md A14).
