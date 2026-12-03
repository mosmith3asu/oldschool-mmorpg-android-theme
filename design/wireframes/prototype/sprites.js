/* Runtime pixel sprites for the prototype: stone pillars and capitals, tab plates,
   slot wells, textures, the Play Now plaque, and stand-in "system" app icons.
   Every colour comes from the design tokens (generated/tokens.css). */
(function () {
  "use strict";

  const css = (el, name) => getComputedStyle(el).getPropertyValue(name).trim();

  function hexToRgb(h) {
    h = h.replace("#", "");
    return [parseInt(h.slice(0, 2), 16), parseInt(h.slice(2, 4), 16), parseInt(h.slice(4, 6), 16)];
  }

  function rng(seed) {
    let s = seed >>> 0;
    return () => {
      s = (s * 1664525 + 1013904223) >>> 0;
      return s / 4294967296;
    };
  }

  function canvas(w, h) {
    const c = document.createElement("canvas");
    c.width = w;
    c.height = h;
    const g = c.getContext("2d");
    g.imageSmoothingEnabled = false;
    return [c, g];
  }

  function px(g, x, y, col, w = 1, h = 1) {
    g.fillStyle = col;
    g.fillRect(x, y, w, h);
  }

  function themeColors(el) {
    const k = (n) => css(el, "--color-" + n);
    return {
      shadow: k("frame-shadow"), body: k("frame-body"), hi: k("frame-highlight"), edge: k("frame-edge"),
      ink: k("frame-outline"), bg: k("inventory-bg"), slot: k("inventory-slot"), hover: k("slot-hover"),
      plate: k("tab-plate"), plateHi: k("tab-highlight"), plateSh: k("tab-shadow"), sel: k("tab-selected"),
      selHi: css(el, "--ramp-red-1"), gold: k("text-gold"),
    };
  }

  /* 40x40 border-image (slice 4 14) for the inventory: a fluted stone pillar on
     each side and a thin dark lintel top and bottom. The pillar capitals and
     bases are separate sprites (capital()) laid over the corners. */
  const PILLAR = 14;
  function frame(c) {
    const W = 40, H = 40;
    const [cv, g] = canvas(W, H);
    const r = rng(7);
    px(g, 0, 0, c.bg, W, H);
    // lintels
    [0, H - 4].forEach((y) => {
      px(g, 0, y, c.ink, W, 4);
      px(g, 0, y + 1, c.shadow, W, 2);
      px(g, 0, y === 0 ? y + 1 : y + 2, c.body, W, 1);
    });
    // pillars: outer gap, ink edge, a shaft lit from the left with three flutes
    const shaft = [c.hi, c.plateHi, c.plate, c.hi, c.plate, c.edge, c.body, c.hi, c.body, c.shadow];
    const pillar = (x0, mirror) => {
      for (let i = 0; i < PILLAR; i++) {
        const x = mirror ? x0 + PILLAR - 1 - i : x0 + i;
        let col;
        if (i < 2) col = c.shadow;
        else if (i === 2 || i === PILLAR - 1) col = c.ink;
        else col = shaft[i - 3];
        px(g, x, 4, col, 1, H - 8);
      }
      // a faint joint between drums, and a little wear
      const sx = mirror ? x0 + 1 : x0 + 3;
      px(g, sx, 20, c.body, PILLAR - 4, 1);
      for (let i = 0; i < 8; i++) {
        const yy = 5 + Math.floor(r() * (H - 10)), xx = sx + Math.floor(r() * (PILLAR - 4));
        if (yy !== 20) px(g, xx, yy, r() < 0.5 ? c.hi : c.body);
      }
    };
    pillar(0, false);
    pillar(W - PILLAR, true);
    g.clearRect(PILLAR, 4, W - 2 * PILLAR, H - 8);
    return cv.toDataURL();
  }

  /* 18x10 pillar capital (bottom = false) or base (bottom = true), placed over
     the top and bottom ends of each pillar. */
  function capital(c, bottom) {
    const [cv, g] = canvas(18, 10);
    const rows = [
      [0, 18, c.ink], [1, 16, c.plateHi], [1, 16, c.plate], [1, 16, c.hi], [0, 18, c.ink],
      [2, 14, c.plateHi], [2, 14, c.edge], [2, 14, c.body], [1, 16, c.ink], [3, 12, c.ink],
    ];
    rows.forEach(([x, w, col], i) => {
      const y = bottom ? 9 - i : i;
      px(g, x, y, col, w, 1);
      if (col !== c.ink) { px(g, x, y, c.ink, 1, 1); px(g, x + w - 1, y, c.ink, 1, 1); }
    });
    return cv.toDataURL();
  }

  /* 36x36 tab plate: a rounded block of dressed stone, mottled darker, with a
     soft top-left light. Selected = pressed in (ink inset) with a dark red fill
     and a brighter red rim. */
  function plate(c, selected) {
    const [cv, g] = canvas(36, 36);
    const r = rng(selected ? 11 : 3);
    const R = 4;
    const inShape = (x, y, inset) => {
      const lo = inset, hi = 35 - inset, rr = R - inset;
      const cx = Math.min(Math.max(x, lo + rr), hi - rr), cy = Math.min(Math.max(y, lo + rr), hi - rr);
      return x >= lo && x <= hi && y >= lo && y <= hi && Math.hypot(x - cx, y - cy) <= rr + 0.35;
    };
    for (let y = 0; y < 36; y++) for (let x = 0; x < 36; x++) {
      if (!inShape(x, y, 0)) continue;
      let col;
      if (!inShape(x, y, 1)) col = c.ink;
      else if (selected) {
        if (!inShape(x, y, 3)) col = c.selHi;
        else if (x < 5 || y < 5) col = !inShape(x - 2, y - 2, 3) ? c.ink : c.sel;
        else col = c.sel;
      } else if (!inShape(x, y, 2)) col = y < 10 || x < 10 ? c.plateHi : c.plateSh;
      else col = c.plate;
      px(g, x, y, col);
    }
    for (let i = 0; i < 90; i++) {
      const x = 4 + Math.floor(r() * 28), y = 4 + Math.floor(r() * 28);
      if (!inShape(x, y, 4)) continue;
      px(g, x, y, selected ? (r() < 0.5 ? c.selHi : c.ink) : r() < 0.7 ? c.hi : c.edge);
    }
    if (!selected) { px(g, 2, 33, c.plateSh, 1, 1); }
    return cv.toDataURL();
  }

  /* 12x12 recessed well (slice 4) for widgets, pouches and panels. */
  function well(c) {
    const [cv, g] = canvas(12, 12);
    px(g, 0, 0, c.slot, 12, 12);
    px(g, 0, 0, c.ink, 12, 1); px(g, 0, 0, c.ink, 1, 12);
    px(g, 1, 1, c.shadow, 10, 1); px(g, 1, 1, c.shadow, 1, 10);
    px(g, 0, 11, c.hover, 12, 1); px(g, 11, 0, c.hover, 1, 12);
    return cv.toDataURL();
  }

  function texture(c) {
    const [cv, g] = canvas(16, 16);
    const r = rng(23);
    px(g, 0, 0, c.bg, 16, 16);
    for (let i = 0; i < 6; i++) px(g, Math.floor(r() * 16), Math.floor(r() * 16), r() < 0.5 ? c.slot : c.hover);
    return cv.toDataURL();
  }

  /* Slate login panel, 88x60 (window.Gate.GATE.panel): rounded marbled slate
     with a framed Play Now box. A socket ring at the panel anchor marks where
     the system fingerprint icon should sit. */
  function plaque(root) {
    const v = (n) => css(root, "--ramp-" + n);
    const P = window.Gate.GATE.panel;
    const W = P.w, H = P.h, B = P.box;
    const [cv, g] = canvas(W, H);
    const r = rng(5);
    // two octaves of value noise for the marbling
    const grid = (gw, gh) => Array.from({ length: (gw + 1) * (gh + 1) }, () => r());
    const n1 = grid(8, 6), n2 = grid(18, 12);
    const sample = (n, gw, gh, x, y) => {
      const fx = (x / W) * gw, fy = (y / H) * gh, x0 = Math.floor(fx), y0 = Math.floor(fy), tx = fx - x0, ty = fy - y0;
      const at = (i, j) => n[(y0 + j) * (gw + 1) + x0 + i];
      return (at(0, 0) * (1 - tx) + at(1, 0) * tx) * (1 - ty) + (at(0, 1) * (1 - tx) + at(1, 1) * tx) * ty;
    };
    const rad = 5;
    const inside = (x, y, inset) => {
      const cx = Math.min(Math.max(x + 0.5, rad + inset), W - rad - inset), cy = Math.min(Math.max(y + 0.5, rad + inset), H - rad - inset);
      return Math.hypot(x + 0.5 - cx, y + 0.5 - cy) <= rad - inset + 0.01 * inset && x >= inset && y >= inset && x < W - inset && y < H - inset;
    };
    for (let y = 0; y < H; y++) for (let x = 0; x < W; x++) {
      if (!inside(x, y, 0)) continue;
      let c;
      if (!inside(x, y, 1)) c = "ink-0";
      else if (!inside(x, y, 2)) c = "ink-0";
      else if (!inside(x, y, 3)) c = x + y < W * 0.4 + H * 0.4 && (y < 4 || x < 4) ? "granite-4" : y > H - 5 || x > W - 5 ? "granite-0" : "granite-3";
      else {
        const m = sample(n1, 8, 6, x, y) * 0.65 + sample(n2, 18, 12, x, y) * 0.35;
        const vein = Math.abs(sample(n2, 18, 12, x, y) - 0.5) < 0.025;
        c = vein ? "granite-1" : m > 0.62 ? "granite-3" : m < 0.4 ? "granite-1" : "granite-2";
      }
      px(g, x, y, v(c));
    }
    // Play Now box: ink frame, dark inset, faint speckle
    px(g, B.x, B.y, v("ink-0"), B.w, B.h);
    px(g, B.x + 2, B.y + 2, v("granite-1"), B.w - 4, B.h - 4);
    px(g, B.x + 2, B.y + 2, v("granite-0"), B.w - 4, 1); px(g, B.x + 2, B.y + 2, v("granite-0"), 1, B.h - 4);
    px(g, B.x + 1, B.y + B.h - 1, v("granite-3"), B.w - 1, 1); px(g, B.x + B.w - 1, B.y + 1, v("granite-3"), 1, B.h - 1);
    for (let i = 0; i < 40; i++) px(g, B.x + 3 + Math.floor(r() * (B.w - 6)), B.y + 3 + Math.floor(r() * (B.h - 6)), v("granite-2"));
    // socket ring
    const cx = P.ax, cy = P.ay;
    for (let y = cy - 9; y <= cy + 9; y++) for (let x = cx - 9; x <= cx + 9; x++) {
      const d = Math.hypot(x + 0.5 - cx, y + 0.5 - cy);
      if (d <= 8.6 && d > 7.4) px(g, x, y, v(y < cy ? "granite-0" : "granite-3"));
      else if (d <= 7.4) px(g, x, y, v("granite-1"));
    }
    return cv.toDataURL();
  }

  /* Stand-in for an app's own launcher icon: a smooth rounded square with a
     letter. Deliberately not pixel art, so the difference is visible. */
  const ownCache = {};
  function ownIcon(app) {
    if (ownCache[app.id]) return ownCache[app.id];
    const S = 96;
    const c = document.createElement("canvas");
    c.width = c.height = S;
    const g = c.getContext("2d");
    const grd = g.createLinearGradient(0, 0, 0, S);
    grd.addColorStop(0, app.color);
    grd.addColorStop(1, shade(app.color, -0.25));
    g.fillStyle = grd;
    roundRect(g, 6, 6, S - 12, S - 12, 22);
    g.fill();
    g.fillStyle = "#ffffff";
    g.font = "600 46px system-ui, sans-serif";
    g.textAlign = "center";
    g.textBaseline = "middle";
    g.fillText(app.glyph || app.name[0], S / 2, S / 2 + 2);
    return (ownCache[app.id] = c.toDataURL());
  }

  /* "Retro-ize": shrink the app's own icon to 16x16, snap every pixel to the
     art palette, outline it in ink, and show it at 32x32 with hard pixels. */
  const retroCache = {};
  function retroIcon(app, root) {
    if (retroCache[app.id]) return retroCache[app.id];
    const palette = paletteFrom(root);
    const src = document.createElement("canvas");
    src.width = src.height = 96;
    const sg = src.getContext("2d");
    const grd = sg.createLinearGradient(0, 0, 0, 96);
    grd.addColorStop(0, app.color);
    grd.addColorStop(1, shade(app.color, -0.25));
    sg.fillStyle = grd;
    roundRect(sg, 10, 10, 76, 76, 16);
    sg.fill();
    sg.fillStyle = "#ffffff";
    sg.font = "700 52px system-ui, sans-serif";
    sg.textAlign = "center";
    sg.textBaseline = "middle";
    sg.fillText(app.glyph || app.name[0], 48, 50);
    const [small, g] = canvas(16, 16);
    g.imageSmoothingEnabled = true;
    g.drawImage(src, 0, 0, 16, 16);
    const d = g.getImageData(0, 0, 16, 16);
    const [out, og] = canvas(32, 32);
    const solid = [];
    for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) {
      const i = (y * 16 + x) * 4;
      if (d.data[i + 3] < 128) continue;
      solid.push(x + "," + y);
      const p = nearest(palette, [d.data[i], d.data[i + 1], d.data[i + 2]]);
      px(og, x * 2, y * 2, p, 2, 2);
    }
    const ink = css(root, "--ramp-ink-0");
    const set = new Set(solid);
    for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) {
      if (set.has(x + "," + y)) continue;
      if ([[1, 0], [-1, 0], [0, 1], [0, -1]].some(([a, b]) => set.has(x + a + "," + (y + b)))) px(og, x * 2, y * 2, ink, 2, 2);
    }
    void small;
    return (retroCache[app.id] = out.toDataURL());
  }

  let paletteMemo = null;
  function paletteFrom(root) {
    if (paletteMemo) return paletteMemo;
    const st = getComputedStyle(root);
    const out = [];
    for (const ramp of ["stone", "granite", "fieldstone", "sand", "leather", "wood", "hide", "parchment", "bone", "gold", "iron", "red", "ember", "green", "blue", "violet", "teal"]) {
      for (let i = 0; i < 5; i++) {
        const v = st.getPropertyValue(`--ramp-${ramp}-${i}`).trim();
        if (v) out.push(v);
      }
    }
    return (paletteMemo = out);
  }

  function nearest(pal, rgb) {
    let best = pal[0], bd = Infinity;
    for (const h of pal) {
      const [r, g, b] = hexToRgb(h);
      const d = (r - rgb[0]) ** 2 * 0.3 + (g - rgb[1]) ** 2 * 0.59 + (b - rgb[2]) ** 2 * 0.11;
      if (d < bd) { bd = d; best = h; }
    }
    return best;
  }

  function shade(hex, amt) {
    const [r, g, b] = hexToRgb(hex);
    const f = (v) => Math.max(0, Math.min(255, Math.round(v + v * amt)));
    return "#" + [f(r), f(g), f(b)].map((v) => v.toString(16).padStart(2, "0")).join("");
  }

  function roundRect(g, x, y, w, h, r) {
    g.beginPath();
    g.moveTo(x + r, y);
    g.arcTo(x + w, y, x + w, y + h, r);
    g.arcTo(x + w, y + h, x, y + h, r);
    g.arcTo(x, y + h, x, y, r);
    g.arcTo(x, y, x + w, y, r);
    g.closePath();
  }

  window.Sprites = { themeColors, frame, capital, plate, well, texture, plaque, ownIcon, retroIcon, hexToRgb, rng, css };
})();
