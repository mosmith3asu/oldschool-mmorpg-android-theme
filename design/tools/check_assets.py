#!/usr/bin/env python3
"""Design-time version of the `assetCheck` rules in docs/VALIDATION.md §3.

    python3 design/tools/check_assets.py      # exit code 1 on any failure

Checks: catalog <-> files, ids, dimensions, transparency, palette, outline,
provenance rows, forbidden words, and WCAG contrast of the text token pairs in
every frame style. Phase 2 ports these rules to the Gradle task in build-logic.
"""

from __future__ import annotations

import csv
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "design" / "tools"))

from PIL import Image  # noqa: E402

from build import TOKENS, flatten, resolve  # noqa: E402
from pixelkit import RAMPS  # noqa: E402

ICONS = ROOT / "art" / "icons"
SIZES = {"item": 32, "tab": 26}
FORBIDDEN = ["runescape", "osrs", "jagex", "gielinor", "old school rs", "oldschool rs"]
SCAN = ["art", "design", "docs/research", "docs/reviews"]

# Text colour / background pairs that must pass. (fg token, bg token, minimum ratio)
CONTRAST_PAIRS = [
    ("color.text.gold", "color.inventory.bg", 4.5),
    ("color.text.parchment", "color.inventory.bg", 4.5),
    ("color.text.gold", "color.menu.bg", 4.5),
    ("color.text.parchment", "color.menu.bg", 4.5),
    ("color.text.muted", "color.menu.bg", 4.5),
    ("color.text.danger", "color.menu.bg", 4.5),
    ("color.text.gold", "color.frame.body", 4.5),
    ("color.text.parchment", "color.frame.body", 4.5),
    ("color.badge.count", "color.inventory.bg", 4.5),
    ("color.focus.ring", "color.inventory.bg", 3.0),
    ("color.text.item", "color.menu.bg", 4.5),
    ("color.text.parchment", "color.menu.header", 4.5),
    ("color.tab.selected", "color.tab.plate", 3.0),
    # Added in Phase 5 (docs/research/a11y-audit.md): pairs the screens actually draw.
    ("color.text.muted", "color.inventory.bg", 4.5),
    ("color.text.onDanger", "color.accent.danger", 4.5),
    ("color.focus.ring", "color.frame.body", 3.0),
    ("color.focus.ring", "color.menu.bg", 3.0),
    ("color.frame.outline", "color.tab.plate", 3.0),  # dark inner ring keeps focus visible on tab plates
]

errors: list[str] = []


def err(msg):
    errors.append(msg)


def lum(hexv):
    h = hexv.lstrip("#")[:6]
    c = [int(h[i:i + 2], 16) / 255 for i in (0, 2, 4)]
    c = [x / 12.92 if x <= 0.03928 else ((x + 0.055) / 1.055) ** 2.4 for x in c]
    return 0.2126 * c[0] + 0.7152 * c[1] + 0.0722 * c[2]


def ratio(a, b):
    la, lb = sorted((lum(a), lum(b)), reverse=True)
    return (la + 0.05) / (lb + 0.05)


def check_icons():
    palette = {tuple(int(h[i:i + 2], 16) for i in (1, 3, 5)) for tones in RAMPS.values() for h in tones}
    ink = tuple(int(RAMPS["ink"][0][i:i + 2], 16) for i in (1, 3, 5))
    cat = json.loads((ICONS / "catalog.json").read_text())
    ids = [e["id"] for e in cat["icons"]]
    if len(ids) != len(set(ids)):
        err("catalog: duplicate ids")
    files_in_catalog = set()
    for e in cat["icons"]:
        if not re.fullmatch(r"[a-z][a-z0-9_]*", e["id"]):
            err(f"{e['id']}: id is not snake_case")
        p = ICONS / e["file"]
        files_in_catalog.add(p.resolve())
        if not p.exists():
            err(f"{e['id']}: missing file {e['file']}")
            continue
        im = Image.open(p).convert("RGBA")
        want = SIZES[e["kind"]]
        if im.size != (want, want):
            err(f"{e['id']}: size {im.size}, want {want}x{want}")
        px = im.load()
        w, h = im.size
        opaque = set()
        for y in range(h):
            for x in range(w):
                r, g, b, a = px[x, y]
                if a not in (0, 255):
                    err(f"{e['id']}: semi-transparent pixel at {x},{y}")
                    return
                if a == 255:
                    opaque.add((x, y))
                    if (r, g, b) not in palette:
                        err(f"{e['id']}: off-palette colour #{r:02X}{g:02X}{b:02X} at {x},{y}")
                        break
        # outline: every opaque pixel that touches transparency (or the edge) is ink
        bad = 0
        for (x, y) in opaque:
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                if (x + dx, y + dy) not in opaque and px[x, y][:3] != ink:
                    bad += 1
                    break
        if bad:
            err(f"{e['id']}: {bad} silhouette pixels are not the ink outline colour")
    for kind in ("items", "tabs"):
        for p in (ICONS / kind).glob("*.png"):
            if p.resolve() not in files_in_catalog:
                err(f"{p.relative_to(ROOT)}: PNG has no catalog entry")
    return cat


def check_provenance(cat):
    path = ROOT / "art" / "provenance.csv"
    rows = {r["file"]: r for r in csv.DictReader(path.open())}
    for e in cat["icons"]:
        f = f"art/icons/{e['file']}"
        r = rows.get(f)
        if not r:
            err(f"provenance: no row for {f}")
        elif r.get("original", "").strip().lower() != "yes":
            err(f"provenance: {f} not attested original")


def check_words():
    pat = re.compile("|".join(re.escape(w) for w in FORBIDDEN), re.I)
    for d in SCAN:
        for p in (ROOT / d).rglob("*"):
            if p.is_dir() or p.suffix.lower() in (".png", ".gpl") or "check_assets.py" in p.name:
                continue
            try:
                text = p.read_text()
            except UnicodeDecodeError:
                continue
            for m in pat.finditer(text):
                line = text.count("\n", 0, m.start()) + 1
                err(f"forbidden word '{m.group(0)}' in {p.relative_to(ROOT)}:{line}")
        for p in (ROOT / d).rglob("*"):
            if pat.search(p.name):
                err(f"forbidden word in file name {p.relative_to(ROOT)}")


def check_contrast():
    base = json.loads((TOKENS / "base.json").read_text())
    base_index = {".".join(p): t["$value"] for p, t in flatten(base)}
    report = []
    for f in sorted(TOKENS.glob("theme.*.json")):
        doc = json.loads(f.read_text())
        tid = doc["$extensions"]["satchel.theme"]["id"]
        vals = {".".join(p): resolve(t["$value"], base_index) for p, t in flatten(doc)}
        for fg, bg, need in CONTRAST_PAIRS:
            r = ratio(vals[fg], vals[bg])
            report.append((tid, fg, bg, r, need))
            if r < need:
                err(f"contrast {tid}: {fg} on {bg} = {r:.2f}:1, need {need}:1")
    return report


if __name__ == "__main__":
    cat = check_icons()
    check_provenance(cat)
    check_words()
    report = check_contrast()
    if "-v" in sys.argv:
        for tid, fg, bg, r, need in report:
            print(f"{tid:10s} {fg:22s} on {bg:20s} {r:5.2f}:1 (min {need})")
    if errors:
        print("\n".join("FAIL " + e for e in errors))
        sys.exit(1)
    print(f"OK: {len(cat['icons'])} icons, provenance, forbidden words, {len(report)} contrast pairs")
