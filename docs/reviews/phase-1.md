# Phase 1 vision review

Status: **signed off by Mason, 2026-12-03** (proceed with changes) · Prepared: 2026-12-03 · Format: VALIDATION.md §5

Open the prototype ([published preview](https://claude.ai/artifact/V8KAJMoyYxMs8FjF5riBJr), private to Mason's account, or
`design/wireframes/prototype/index.html`), ideally on your own phone, and walk through:
lock screen → unlock → move an app → change an icon → change a tab → Options → Align Play Now.

## 1. What's ready to review

| Item | Where |
| --- | --- |
| Clickable wireframe (home, 14 tabs, panels, menus, icon picker, widgets, pouches, settings, first run, lock screen, calibration) | `design/wireframes/prototype/` |
| Screen exports | `design/wireframes/screens/` |
| Design tokens + three frame styles | `design/tokens/` |
| 31 item icons + 14 tab icons, catalog, provenance | `art/icons/`, `design/icon-sheet.png`, `art/provenance.csv` |
| Asset and contrast checks (all passing) | `design/tools/check_assets.py` |
| Research plan, interview guide, usability script, personas, heuristic review | `docs/research/` |

Not done in this pass (needs a person, or later): the five interviews, usability round 1,
the moodboard, and a Figma copy of the prototype.

## 2. Pillar check (Claude's proposal; Mason decides)

| Pillar | Proposed | Why |
| --- | --- | --- |
| 1. Feels like logging into an old MMO | Green | Torch-lit gate with live pixel flames, stone frame, item icons, right-click style menu. |
| 2. The inventory is the home screen | Green | Fixed 4 x 7 grid, items snap, drag to move/swap, widgets span cells. |
| 3. Everything customizable, nothing required | Green | 14 tabs, per-app icons, three frame styles, sounds off by default, flames on/low/off. |
| 4. A real launcher first | Amber | Only testable for real in Phase 2. Risks: icon-only tabs (H1) and labels off by default (H2). |
| 5. Original and respectful | Amber | All art is drawn from scratch and passes the forbidden-word check. Still needs the side-by-side originality review and a reverse image search (VALIDATION.md §3). |

## 3. Decisions for Mason

1. **Drop an app on another app:** swap (current spec) or make a pouch (Android habit)? (H5)
2. **Labels default:** keep Off, or On long-press? Decide after testing A2.
3. **Accept ADR 0008** (DTCG tokens; icons drawn as code and exported to `art/icons/`;
   36 x 36 tab plates).
4. **Spec changes made in this pass** (already reflected in DESIGN.md): dark menu instead
   of parchment (contrast), Store icon is Merchant's scales, icon style option names,
   starter icon groups, `text.danger` token.
5. **Hand-drawn pass:** which hero icons (if any) to redraw by hand before release.
6. **Closer to the references** (added 2026-12-03, [ADR 0010](../adr/0010-closer-to-reference-look.md)):
   stone pillars and grey tab plates with a dark red selected tab, a darker menu with
   orange item names, and a new gate (brick hall, columns, misty passage, braziers on
   stands, slate login panel). Mason then chose a near-copy (ADR 0002 amendment): reference
   wording ("Choose Option", "Welcome to …"), rounded tab plates and sampled colours,
   still all our own art. Confirm the result.

## 4. Open risks

- Plaque presets are estimates until Phase 4 measures real devices (H7).
- Lock-screen notifications could overlap the title tablet (H8).
- Tab plates are right at 48 dp on 360 dp phones (H12).
- `core/designsystem/SatchelColors.kt` (from Phase 0) still uses placeholder colours that
  differ from the tokens. Phase 2 should generate `DesignTokens.kt` from `design/tokens/`
  and re-record the Roborazzi goldens.

## 5. Outcome

- [ ] Proceed to Phase 2 as is
- [x] Proceed with changes: the near-copy look of the reference screens (ADR 0002
      amendment, ADR 0010): stone pillars, reference tab icons and order, "Choose Option"
      menu, brick-hall Login Gate with a slate login panel and our own wordmark.
- [ ] Rework before Phase 2

Mason's words on the final preview: "That looks good." ADR 0008 is accepted with it.
Still open from §3, to settle in usability round 1: drop-on-app behaviour (swap or pouch),
the labels default, and which hero icons to redraw by hand.

Signed off by: Mason · Date: 2026-12-03
