"""pixelkit: a tiny pixel-art drawing kit for the Satchel icon set.

Icons are drawn with simple shapes on a fixed grid. Every shape names a palette
ramp (from design/tokens/base.json) and a base tone. Shading and outlines are
applied by rules, so the whole set shares one light source (top-left), one
outline colour and one palette:

  * bevel     top/left edge of a shape +1 tone, bottom/right edge -1 tone
  * sphere    radial light from the top-left of the shape's bounding box
  * cyl_v     vertical cylinder lit from the left
  * cyl_h     horizontal cylinder lit from the top
  * flat      the base tone only
  * selout    where a shape sits on top of another shape, its bottom/right
              edge darkens to tone 0 so overlapping parts read clearly
  * outline   every transparent pixel touching the silhouette (4-neighbour)
              becomes ink

Nothing here is traced or sampled from any existing game art. Shapes are
placed by hand-chosen coordinates in each icon's source function.
"""

from __future__ import annotations

import json
import math
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
TOKENS = ROOT / "design" / "tokens" / "base.json"


def load_ramps() -> dict[str, list[str]]:
    data = json.loads(TOKENS.read_text())
    ramps = {}
    for name, tones in data["ramp"].items():
        if name.startswith("$"):
            continue
        keys = sorted((k for k in tones if not k.startswith("$")), key=int)
        ramps[name] = [tones[k]["$value"] for k in keys]
    return ramps


RAMPS = load_ramps()


def hex_rgba(h: str) -> tuple[int, int, int, int]:
    h = h.lstrip("#")
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), 255)


class Sprite:
    def __init__(self, w: int = 32, h: int = 32):
        self.w, self.h = w, h
        self.shape = [[-1] * w for _ in range(h)]  # shape id per pixel
        self.fixed = [[None] * w for _ in range(h)]  # explicit (ramp, tone) detail pixels
        self.shapes: list[dict] = []

    # ---------------------------------------------------------------- shapes
    def _add(self, pts, ramp, tone, shade, selout=True):
        sid = len(self.shapes)
        pts = [(x, y) for (x, y) in pts if 0 <= x < self.w and 0 <= y < self.h]
        self.shapes.append(dict(ramp=ramp, tone=tone, shade=shade, selout=selout, pts=set(pts)))
        for x, y in pts:
            self.shape[y][x] = sid
            self.fixed[y][x] = None
        return sid

    def rect(self, x0, y0, x1, y1, ramp, tone=2, shade="bevel", **kw):
        pts = [(x, y) for y in range(y0, y1 + 1) for x in range(x0, x1 + 1)]
        return self._add(pts, ramp, tone, shade, **kw)

    def ellipse(self, cx, cy, rx, ry, ramp, tone=2, shade="sphere", **kw):
        pts = []
        for y in range(self.h):
            for x in range(self.w):
                dx = (x + 0.5 - cx) / rx
                dy = (y + 0.5 - cy) / ry
                if dx * dx + dy * dy <= 1.0:
                    pts.append((x, y))
        return self._add(pts, ramp, tone, shade, **kw)

    def poly(self, verts, ramp, tone=2, shade="bevel", **kw):
        pts = []
        for y in range(self.h):
            for x in range(self.w):
                if _inside(x + 0.5, y + 0.5, verts):
                    pts.append((x, y))
        return self._add(pts, ramp, tone, shade, **kw)

    def thick(self, x0, y0, x1, y1, w, ramp, tone=2, shade="bevel", **kw):
        """A straight bar of width w between two points (rounded ends)."""
        pts = []
        r = w / 2.0
        for y in range(self.h):
            for x in range(self.w):
                if _seg_dist(x + 0.5, y + 0.5, x0, y0, x1, y1) <= r:
                    pts.append((x, y))
        return self._add(pts, ramp, tone, shade, **kw)

    def ring(self, cx, cy, r_out, r_in, ramp, tone=2, shade="bevel", **kw):
        pts = []
        for y in range(self.h):
            for x in range(self.w):
                d = math.hypot(x + 0.5 - cx, y + 0.5 - cy)
                if r_in < d <= r_out:
                    pts.append((x, y))
        return self._add(pts, ramp, tone, shade, **kw)

    def erase(self, pts):
        for x, y in pts:
            if 0 <= x < self.w and 0 <= y < self.h:
                sid = self.shape[y][x]
                if sid >= 0:
                    self.shapes[sid]["pts"].discard((x, y))
                self.shape[y][x] = -1
                self.fixed[y][x] = None

    # --------------------------------------------------------------- details
    def px(self, x, y, ramp, tone):
        if 0 <= x < self.w and 0 <= y < self.h and self.shape[y][x] >= 0:
            self.fixed[y][x] = (ramp, tone)

    def pxs(self, pts, ramp, tone):
        for x, y in pts:
            self.px(x, y, ramp, tone)

    def line(self, x0, y0, x1, y1, ramp, tone):
        """1 px Bresenham line drawn as detail over existing shapes."""
        dx, dy = abs(x1 - x0), -abs(y1 - y0)
        sx, sy = (1 if x0 < x1 else -1), (1 if y0 < y1 else -1)
        err = dx + dy
        while True:
            self.px(x0, y0, ramp, tone)
            if x0 == x1 and y0 == y1:
                break
            e2 = 2 * err
            if e2 >= dy:
                err += dy
                x0 += sx
            if e2 <= dx:
                err += dx
                y0 += sy

    # ---------------------------------------------------------------- render
    def render(self, outline=True) -> Image.Image:
        w, h = self.w, self.h
        out = [[None] * w for _ in range(h)]
        bbox = {}
        for sid, s in enumerate(self.shapes):
            if s["pts"]:
                xs = [p[0] for p in s["pts"]]
                ys = [p[1] for p in s["pts"]]
                bbox[sid] = (min(xs), min(ys), max(xs), max(ys))

        def sid_at(x, y):
            if 0 <= x < w and 0 <= y < h:
                return self.shape[y][x]
            return -1

        for y in range(h):
            for x in range(w):
                sid = self.shape[y][x]
                if sid < 0:
                    continue
                if self.fixed[y][x]:
                    out[y][x] = self.fixed[y][x]
                    continue
                s = self.shapes[sid]
                ramp, tone, shade = s["ramp"], s["tone"], s["shade"]
                n = len(RAMPS[ramp])
                t = tone
                x0, y0, x1, y1 = bbox[sid]
                if shade == "bevel":
                    lit = sid_at(x - 1, y) != sid or sid_at(x, y - 1) != sid
                    dark = sid_at(x + 1, y) != sid or sid_at(x, y + 1) != sid
                    if lit and not dark:
                        t += 1
                    elif dark and not lit:
                        t -= 1
                elif shade == "sphere":
                    cx, cy = (x0 + x1 + 1) / 2, (y0 + y1 + 1) / 2
                    rx, ry = max(1, (x1 - x0 + 1) / 2), max(1, (y1 - y0 + 1) / 2)
                    lx, ly = cx - rx * 0.4, cy - ry * 0.45
                    d = math.hypot((x + 0.5 - lx) / rx, (y + 0.5 - ly) / ry)
                    if d < 0.22:
                        t += 2
                    elif d < 0.6:
                        t += 1
                    elif d > 1.15:
                        t -= 1
                elif shade == "cyl_v":
                    row = [px for px in range(x0, x1 + 1) if sid_at(px, y) == sid]
                    a, b = min(row), max(row)
                    f = (x - a) / max(1, b - a)
                    if f < 0.3:
                        t += 1
                    elif f > 0.72:
                        t -= 1
                elif shade == "cyl_h":
                    col = [py for py in range(y0, y1 + 1) if sid_at(x, py) == sid]
                    a, b = min(col), max(col)
                    f = (y - a) / max(1, b - a)
                    if f < 0.3:
                        t += 1
                    elif f > 0.72:
                        t -= 1
                # selective outline: bottom/right edge against an earlier shape
                if s["selout"]:
                    for nx, ny in ((x + 1, y), (x, y + 1)):
                        o = sid_at(nx, ny)
                        if o >= 0 and o < sid and self.shapes[o]["ramp"] != ramp:
                            t = 0
                    for nx, ny in ((x - 1, y), (x, y - 1)):
                        o = sid_at(nx, ny)
                        if o >= 0 and o < sid and self.shapes[o]["ramp"] != ramp and t == tone:
                            t = min(n - 1, tone + 1)
                out[y][x] = (ramp, max(0, min(n - 1, t)))

        img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
        pix = img.load()
        for y in range(h):
            for x in range(w):
                if out[y][x]:
                    r, t = out[y][x]
                    pix[x, y] = hex_rgba(RAMPS[r][t])
        if outline:
            ink = hex_rgba(RAMPS["ink"][0])
            solid = {(x, y) for y in range(h) for x in range(w) if out[y][x]}
            for y in range(h):
                for x in range(w):
                    if (x, y) in solid:
                        continue
                    if any((x + dx, y + dy) in solid for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                        pix[x, y] = ink
        return img


def _inside(px, py, verts):
    c = False
    n = len(verts)
    j = n - 1
    for i in range(n):
        xi, yi = verts[i]
        xj, yj = verts[j]
        if (yi > py) != (yj > py) and px < (xj - xi) * (py - yi) / (yj - yi) + xi:
            c = not c
        j = i
    return c


def _seg_dist(px, py, x0, y0, x1, y1):
    vx, vy = x1 - x0, y1 - y0
    L = vx * vx + vy * vy
    t = 0 if L == 0 else max(0, min(1, ((px - x0) * vx + (py - y0) * vy) / L))
    return math.hypot(px - (x0 + t * vx), py - (y0 + t * vy))
