# 0002. Ship original art; no Jagex / RuneScape intellectual property

- Status: Accepted (confirmed by Mason, 2026-12-03); amended 2026-12-03, see "Amendment: near-copy of the reference screens"
- Date: 2026-12-03

## Context

The product is inspired by Old School RuneScape (OSRS): its login screen and inventory.
OSRS's name, logo, sprites, icons, fonts, music and screenshots are Jagex property.

- Jagex's Fan Content Policy (v1.4) limits fan use to **non-commercial** work and
  separately **excludes software and apps** made with Jagex property (it names
  "companion, guide and other apps"). Commercial use needs a separate licence, which
  Jagex says it generally won't grant for small-scale productions.
  Source: https://legal.jagex.com/docs/policies/fan-content-policy
- Google Play's Intellectual Property and Impersonation policies lead to removal and
  account strikes for apps using others' marks or copyrighted art without permission.
- We plan to sell the app for $0.99.

## Options

1. **Original art in the same genre** (stone UI, pixel items, torch-lit gate), our own
   name, font and sounds.
2. Request a commercial licence from Jagex.
3. Use OSRS assets without permission.

## Decision

Option 1. All shipped art, sound, fonts and names are original or properly licensed
(CC0 / OFL / bought with a commercial licence), with provenance recorded in
`art/provenance.csv`.

Specifically excluded: the RuneScape / Old School RuneScape name and logo, any sprite
or icon ripped, traced or recreated from the game (including the friends-list,
ignore-list, prayer, spellbook and stats tab icons), fan recreations of the game's
fonts, game screenshots in the store listing, and any wording implying affiliation.

Allowed: the *genre* — stone frames, pixel-art items, a 28-slot inventory grid, tab
bars, torches and a login-style gate. Layout conventions and generic medieval objects
aren't ownable; specific artwork is.

## Amendment: near-copy of the reference screens (2026-12-03)

Mason chose to match the two reference screens (the game's inventory and login screen)
as closely as possible instead of only matching the genre, accepting a higher risk of a
Play takedown or a complaint from Jagex against a paid app.

Now allowed, all drawn by us from scratch:

- The screens' composition and proportions: tab bars above and below the inventory,
  stone pillars beside it, a brick hall with two columns, braziers and an arched
  passage, and a rounded slate login panel with a framed box.
- Matching colours and materials (grey-brown stone, dark red selected tab, misty
  green-grey light, marbled slate).
- Generic UI wording the screens use: "Choose Option", "Play Now", "Welcome to …"
  (completed with our own name or the user's text), verb + item name menu options.

Still excluded, unchanged: the game's name and logo (and any lookalike logo), any sprite
or icon ripped, traced or recreated pixel for pixel, the game's fonts and fan recreations
of them, screenshots in the repo or store listing, music and sounds, and any wording that
implies affiliation.

Later the same day Mason asked for an "almost identical copy" and said not to worry about
the takedown risk, keeping the exclusions above. So the tab icons now show the same
subjects in the same order as the reference (crossed swords, bar chart, compass, ...),
each drawn from scratch in pixelkit on our palette at our own sizes, never traced or
sampled from the game's sprites. Reference screenshots stay out of the repo; they may
be used to measure proportions and sample colours, which are then rebuilt from the palette.

## Consequences

- More art work (~30 icons, frames, gate scene, flames) — also a portfolio strength.
- Store name and listing can't lean on "RuneScape" search traffic. Discovery relies on
  "retro", "pixel art", "MMO", "medieval" keywords and screenshots.
- Automated forbidden-words check and a manual originality review per asset batch
  (VALIDATION.md §3).
- If Jagex ever offers a licence, this ADR can be superseded.
- The 2026-12-03 amendment raises the takedown risk. Before publishing, the store listing
  must still avoid the game's name, and the originality review (VALIDATION.md §3) must
  confirm no sprite, logo or font was recreated.
