# 0010. Near-copy of the reference screens, drawn with our own art

- Status: Accepted, option 2 (Mason chose "Near-copy of the screens" on 2026-12-03)
- Date: 2026-12-03

## Context

After Phase 1, Mason asked for the look to be "much closer to the reference images" (two
screenshots of the inspiring game: its inventory and its login screen) so that it "looks
and feels" like that game. ADR 0002 still applies: no third-party name, logo, sprites,
fonts or screenshots, and reference images are mood only. We are selling the app, so a
pixel-level copy would risk takedown on Google Play.

What made the Phase 1 look feel different from the references:

- Inventory: a heavy 9-slice stone border, warm brown tab plates with an orange glow on
  the selected tab, and a menu with a light border.
- Gate: a warm brick wall with a pointed arch and portcullis, a carved title tablet, small
  fire bowls on pedestals and a wooden Play Now plaque.

The references instead show stone pillars beside the inventory, grey stone tab plates
with a dark red selected tab, and a login screen with a grey brick hall, two big columns,
an arched passage onto misty light, braziers on tall iron stands and a dark slate login
panel with a framed Play Now box.

## Options

1. **Same composition and feel, our own drawing.** Copy the layout ideas, the materials
   and the colour mood; draw every pixel ourselves; no logo, no title art, no
   game-specific labels (such as a world switcher).
2. **Near-copy.** Trace proportions and colours from the screenshots as closely as possible.

## Decision

Option 2 within the limits of ADR 0002's amendment: composition, proportions, colours
and generic wording follow the references, while the name, logo, sprites (including tab
icons), fonts and screenshots stay out. The first pass (option 1) made these changes:

- New `fieldstone` ramp (grey with a green cast) for the gate's brick hall, columns and
  misty light.
- Tab plates in stone (`tab.plate`, `tab.highlight`, `tab.shadow`), selected tab pressed in
  with a dark red fill (`tab.selected` = `red.0`, 3.8:1 or better on the plate).
- Inventory frame: fluted pillars left and right with capitals and bases.
- Right-click menu: ink header ("Choose option"), item names in `text.item` orange after
  each verb, `text.danger` lifted to `red.4` for contrast.
- Gate: brick hall, two columns, arched passage, braziers on twisted stands with taller
  flames, and a marbled slate login panel (88 x 60 art px) whose greeting is the user's
  gate title and whose Play Now box holds the fingerprint socket. Geometry in DESIGN.md §3.5.

The near-copy pass then added:

- Wording: the menu header reads "Choose Option"; the default gate greeting is
  "Welcome to Satchel" (the user can change it).
- Granite colours sampled from the references and rebuilt from the palette: inventory
  and menu background `stone.1`, menu header text `stone.3`.
- Tab plates with rounded corners and darker mottling; the selected tab has a dark red
  fill, a brighter red rim and the ink inset.

The almost-identical pass (Mason, 2026-12-03) then added:

- Tab icons redrawn with the reference subjects (same ids, so the launcher picks them up)
  and default bars in the reference order (DESIGN.md §7.2).
- Login panel reshaped toward the reference (104 x 60, box 72 x 31), no socket ring, our
  own gold "Satchel" wordmark where the reference has its logo.
- Heavier stone mottling on tab plates.

All colours pass the existing contrast checks; every token change is additive, so the
launcher only needs re-recorded screenshot goldens.

## Consequences

- The app reads as the same genre at a glance while staying clear of ADR 0002.
- The launcher's `TabButton` and `ItemMenu` pick up the new colours now (goldens
  re-recorded in this PR); drawing the stone bevel, the "Choose option" header and the
  orange item names in Compose is Phase 3 work on those components.
- The Android wallpaper (Phase 4) must use the geometry in DESIGN.md §3.5 instead of the
  earlier arch-and-plaque layout.
- ADR 0002 is amended to allow the near-copy; the legal risk for a paid app is higher and
  Mason accepted it.
