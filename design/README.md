# Design workspace

Phase 1 design outputs for Project Satchel (working name). Nothing here ships in the APK
except the icon PNGs and catalog in [`../art/icons/`](../art/icons/).

![Item and tab icons](icon-sheet.png)

## What's here

| Path | What it is |
| --- | --- |
| [`tokens/`](tokens/) | Design tokens (W3C DTCG JSON). `base.json` = palette ramps, art sizes, spacing, type, motion. `theme.*.json` = semantic colours for the three frame styles (Granite, Sandstone, Dark slate). Look and layout follow [ADR 0010](../docs/adr/0010-closer-to-reference-look.md) (near-copy of the reference screens). |
| [`palette.gpl`](palette.gpl) | The art palette for Aseprite / LibreSprite / GIMP. Generated. |
| [`icon-sheet.png`](icon-sheet.png) | Contact sheet of every icon at 4x. Generated. |
| [`wireframes/prototype/`](wireframes/prototype/) | The clickable wireframe (static HTML, no build step). |
| [`wireframes/screens/`](wireframes/screens/) | Exported PNGs of the key screens. |
| [`tools/pixelkit.py`](tools/pixelkit.py) | Tiny drawing kit the icon sources use: shapes, rule-based shading, ink outline. |
| [`tools/build.py`](tools/build.py) | Rebuilds tokens.css, palette.gpl, every icon PNG, catalog.json, icons.js and the contact sheet. |
| [`tools/check_assets.py`](tools/check_assets.py) | The `assetCheck` rules from VALIDATION.md §3, design-time version. |
| [`../art/icons/`](../art/icons/) | Icon sources (`items.py`, `tabs.py`), exported PNGs, `catalog.json`. |
| [`../art/provenance.csv`](../art/provenance.csv) | One row per shipped asset: author, tool, licence, originality attestation. |

Decisions behind this layout: [ADR 0008](../docs/adr/0008-design-tokens-and-icon-sources.md).

## Commands

Needs Python 3.10+ and Pillow (`pip install pillow`).

```sh
python3 design/tools/build.py          # regenerate everything from tokens + icon sources
python3 design/tools/check_assets.py   # fails on any rule break; -v prints the contrast table
```

## Open the prototype

Open `design/wireframes/prototype/index.html` in any browser (desktop or phone). It works
offline except for the pixel font, which loads from Google Fonts and falls back to
monospace. A published copy (private to Mason's claude.ai account): https://claude.ai/artifact/V8KAJMoyYxMs8FjF5riBJr

On a desktop the phone sits beside a moderator panel. On a phone the prototype fills the
screen; tap **Prototype** at the top for the panel.

### What it covers

- **Lock screen (Login Gate):** grey brick hall, two fluted columns framing an arched
  passage onto misty light, iron braziers on twisted stands with procedural pixel flames
  (12 fps, 8 fps low power, or off), our own gold "Satchel" wordmark, and a slate login
  panel: the custom gate title as its greeting, then a framed Play Now box where the
  fingerprint icon sits ("Swipe up to play" on phones without one). Plus a
  simulated system clock, notification and fingerprint icon. Unlock transition respects
  reduced motion.
- **Align Play Now:** drag the login panel, nudge 1 dp with buttons or arrow keys (8 dp with
  Shift), pick a device preset, live readout ("Lined up, 2 dp from the sensor", target
  ±4 dp), Test it, Save.
- **Home (Inventory):** 4 x 7 grid with pages, tap to open, long-press menu (Open, Move,
  Change icon, Examine, Shortcuts, Remove, Uninstall, Cancel), drag to move or swap, drag
  onto a tab to assign it, drag to the Drop strip to remove, Undo on every destructive
  action. Widgets (4x2 clock, 2x2 weather, 4x3 agenda, 2x2 note) and pouches (folders).
- **14 tabs:** tap to switch panel, open an app or run an action; long-press to set any
  tab to a Panel, App, Action or Empty.
- **Panels:** Inventory, Spellbook (A to Z with search), Stats, Companions, Quests, Music,
  Options. Companions and Music show a plain-language permission card first.
- **Icon picker:** Suggested, then groups; Use item icon / Use app's own icon / Retro-ize
  app icon (a live pixel filter snapped to the palette); live preview; Apply.
- **Options:** the ★ settings from DESIGN.md §5, working: pages, labels, lock layout,
  swipe-up action, left-handed mode, tabs, icon style, sounds, haptics, readable text,
  frame style, flames, unlock transition, gate title, hidden apps, badges, export layout.
- **First run:** Press Play, set as Home, Classic / Mine / Empty layout, gate + align,
  optional permissions.
- **Usability test mode:** T1–T6 from VALIDATION.md §4 with start states, timer,
  automatic success detection, Single Ease Question, and CSV export.

### Accessibility in the prototype

Every slot is a button announced as "Camera, slot 3 of 28, page 1" or "Empty slot 21".
Tabs announce name, type and bar. Keyboard: Tab moves, Enter opens, Shift+F10 or M opens
the item menu, arrow keys move in menus and calibration, Escape closes. Readable text
switches every pixel-font label to the system font. Reduced motion stops flames and
transitions.

## Rules for new art

1. Draw from scratch. Never trace, sample or colour-pick from game screenshots (ADR 0002).
2. Use only palette colours (`palette.gpl`); 1 px ink outline; light from the top-left.
3. Item icons 32 x 32, tab icons 26 x 26, transparent background, no semi-transparent pixels.
4. Add or update the row in `art/provenance.csv`.
5. Run `build.py` then `check_assets.py`.
