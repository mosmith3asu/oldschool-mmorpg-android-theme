# 0005. Item icons are independent asset files referenced by stable string ids

- Status: Accepted
- Date: 2026-12-03

## Context

Users can swap an app's icon for one of our pixel-art item icons. Mason wants every
icon as its own file so the exact art can be changed later without touching code.

## Decision

- One PNG per icon in `core/icons/src/main/assets/icons/<id>.png` (32x32 art pixels),
  sources in `art/icons/<id>.aseprite`.
- `catalog.json` holds metadata: id, file, label, group, suggestion rules (intent
  categories + package hints), version.
- User choices persist the **string id**, never an Android resource int.
- Rendering uses nearest-neighbour scaling (`FilterQuality.None`) at integer multiples.
- CI `assetCheck` validates catalog ↔ files, size, palette, transparency, provenance.

## Alternatives considered

- `res/drawable-nodpi` resources: gets R ids and shrinking, but ids are build-time ints
  and the set can't be enumerated or extended without code.
- Vector drawables: crisp but wrong medium for pixel art.
- One sprite sheet: efficient, but breaks "each icon is its own file" and makes
  edits/merges harder.

## Consequences

- Redrawing an icon = replace one PNG + bump its version.
- Opens the door to downloadable/extra icon packs and exporting a standard icon pack later.
- We load and cache bitmaps ourselves (small LRU cache; 28–60 icons on screen).
