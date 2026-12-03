# 0008. Design tokens as DTCG JSON; icon sources as code, exported to art/icons

- Status: Accepted (Phase 1 vision review, signed off by Mason 2026-12-03)
- Date: 2026-12-03

## Context

Phase 1 needs a token set that both the HTML prototype and, later, Compose can use, and a
first batch of about 30 original item icons that can be redrawn one at a time without
code changes (ADR 0005). Nobody on the project draws pixel art yet, and the icons must be
provably original (ADR 0002).

## Decision

1. **Tokens** are W3C Design Tokens (DTCG) JSON in `design/tokens/`: `base.json`
   (palette ramps, art sizes, spacing, type, motion) and one `theme.<id>.json` per frame
   style with semantic aliases. This is the format Tokens Studio for Figma reads and writes.
   `design/tools/build.py` generates `tokens.css` for the prototype; Phase 2 adds a Gradle
   task that generates `DesignTokens.kt` from the same files.
2. **The art palette is a token group** (`ramp.*`). `design/palette.gpl` is generated from
   it for Aseprite/LibreSprite, and the asset check rejects any off-palette pixel.
3. **Icon sources are small drawing functions** (`art/icons/items.py`, `tabs.py`, using
   `design/tools/pixelkit.py`): shapes on a 32 x 32 or 26 x 26 grid with rule-based
   shading and a 1 px ink outline. The build exports one PNG per icon to
   `art/icons/items/` and `art/icons/tabs/` and writes `art/icons/catalog.json`.
4. **Shipped PNGs live in `art/icons/`.** In Phase 3, `core/icons` adds that folder as an
   assets source directory instead of copying files to
   `core/icons/src/main/assets/icons/` (amends the path in ADR 0005; ids, catalog and
   one-file-per-icon are unchanged).
5. **Hand-drawn art can replace any generated icon** by overwriting the PNG and listing
   its id in `HAND_DRAWN` in `build.py`. The catalog records `"source": "hand"` or
   `"pixelkit"`.
6. Tab plates are **36 x 36** art px (was 33 x 36), so App tabs can show a 32 px item icon.

## Alternatives considered

- Hand-drawn `.aseprite` sources only: best art, but no one is available to draw 45
  icons now, and binary sources diff badly.
- ASCII sprite maps: diffable, but slow to author and hard to shade consistently.
- Style Dictionary config: good later for multi-platform output; overkill for one CSS
  file today. The DTCG files are compatible with it.

## Consequences

- One command rebuilds tokens, palette, icons, catalog and contact sheet; another checks
  them (dimensions, palette, outline, transparency, provenance, forbidden words, contrast).
- Icons have a consistent light source and outline, but they read as "clean programmer
  art". Hero icons (Inventory satchel, Companions, Play Now plaque) are good candidates
  for a hand-drawn pass before release.
- The icons were authored by an AI assistant as code. They are original (no reference
  image traced or sampled; see `art/provenance.csv`), but purely machine-made works may
  get limited copyright protection in some countries. That affects our ability to stop
  copycats, not our right to ship them. A human redraw or substantial edit of the hero
  icons would strengthen it.
