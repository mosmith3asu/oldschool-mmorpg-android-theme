/* Runtime pixel sprites for the prototype: stone frame 9-slice, tab plates,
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
      plate: k("tab-plate"), ember: k("tab-selected"), gold: k("text-gold"),
    };
  }

  /* 24x24 stone border for border-image (slice 8). Outer ink line, lit bevel,
     chipped stone noise, inner recessed lip, studs in the corners. */
  function frame(c) {
    const [cv, g] = canvas(24, 24);
    const r = rng(7);
    px(g, 0, 0, c.body, 24, 24);
    for (let i = 0; i < 70; i++) {
      const x = Math.floor(r() * 24), y = Math.floor(r() * 24);
      px(g, x, y, r() < 0.5 ? c.hi : c.shadow);
    }
    // outer outline and bevel
    px(g, 0, 0, c.ink, 24, 1); px(g, 0, 23, c.ink, 24, 1); px(g, 0, 0, c.ink, 1, 24); px(g, 23, 0, c.ink, 1, 24);
    px(g, 1, 1, c.edge, 22, 1); px(g, 1, 1, c.edge, 1, 22);
    px(g, 1, 22, c.shadow, 22, 1); px(g, 22, 1, c.shadow, 1, 22);
    // inner recessed lip (inverted bevel) around the 8..15 centre
    px(g, 6, 6, c.shadow, 12, 1); px(g, 6, 6, c.shadow, 1, 12);
    px(g, 6, 17, c.hi, 12, 1); px(g, 17, 6, c.hi, 1, 12);
    px(g, 7, 7, c.ink, 10, 1); px(g, 7, 7, c.ink, 1, 10); px(g, 7, 16, c.ink, 10, 1); px(g, 16, 7, c.ink, 1, 10);
    // corner studs
    [[2, 2], [19, 2], [2, 19], [19, 19]].forEach(([x, y]) => {
      px(g, x, y, c.ink, 3, 3);
      px(g, x, y, c.edge, 2, 2);
      px(g, x, y, c.gold, 1, 1);
    });
    g.clearRect(8, 8, 8, 8);
    return cv.toDataURL();
  }

  /* 36x36 tab plate. Selected = pressed in (inverted bevel) plus an ember rim. */
  function plate(c, selected) {
    const [cv, g] = canvas(36, 36);
    const r = rng(selected ? 11 : 3);
    px(g, 0, 0, c.ink, 36, 36);
    px(g, 1, 1, selected ? c.shadow : c.plate, 34, 34);
    for (let i = 0; i < 40; i++) {
      const x = 2 + Math.floor(r() * 32), y = 2 + Math.floor(r() * 32);
      px(g, x, y, r() < 0.5 ? c.body : c.shadow);
    }
    if (selected) {
      px(g, 1, 1, c.ink, 34, 2); px(g, 1, 1, c.ink, 2, 34);
      px(g, 3, 3, c.ember, 30, 1); px(g, 3, 3, c.ember, 1, 30); px(g, 3, 32, c.ember, 30, 1); px(g, 32, 3, c.ember, 1, 30);
      px(g, 1, 34, c.hi, 34, 1); px(g, 34, 1, c.hi, 1, 34);
    } else {
      px(g, 1, 1, c.edge, 34, 1); px(g, 1, 1, c.edge, 1, 34);
      px(g, 1, 34, c.shadow, 34, 1); px(g, 34, 1, c.shadow, 1, 34);
    }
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
    for (let i = 0; i < 18; i++) px(g, Math.floor(r() * 16), Math.floor(r() * 16), r() < 0.6 ? c.slot : c.hover);
    return cv.toDataURL();
  }

  /* Wooden Play Now plaque, 64x40. A socket ring at (32,27) marks where the
     system fingerprint icon should sit. */
  function plaque(root) {
    const v = (n) => css(root, "--ramp-" + n);
    const [cv, g] = canvas(64, 40);
    const r = rng(5);
    px(g, 0, 0, v("ink-0"), 64, 40);
    px(g, 1, 1, v("wood-2"), 62, 38);
    for (let y = 1; y < 39; y += 6) px(g, 1, y + 5, v("wood-1"), 62, 1); // planks
    for (let i = 0; i < 90; i++) px(g, 1 + Math.floor(r() * 62), 1 + Math.floor(r() * 38), r() < 0.5 ? v("wood-3") : v("wood-1"));
    px(g, 1, 1, v("wood-4"), 62, 1); px(g, 1, 1, v("wood-4"), 1, 38);
    px(g, 1, 38, v("wood-0"), 62, 1); px(g, 62, 1, v("wood-0"), 1, 38);
    // iron corner brackets
    [[1, 1], [56, 1], [1, 32], [56, 32]].forEach(([x, y]) => {
      px(g, x, y, v("iron-1"), 7, 7); px(g, x + 1, y + 1, v("iron-3"), 5, 5); px(g, x + 3, y + 3, v("ink-0"), 1, 1);
    });
    // socket ring
    const cx = 32, cy = 27;
    for (let y = 0; y < 40; y++) for (let x = 0; x < 64; x++) {
      const d = Math.hypot(x + 0.5 - cx, y + 0.5 - cy);
      if (d <= 9 && d > 7.6) px(g, x, y, y < cy ? v("gold-1") : v("gold-3"));
      else if (d <= 7.6 && d > 6.6) px(g, x, y, v("ink-0"));
      else if (d <= 6.6) px(g, x, y, v("wood-0"));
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
    for (const ramp of ["stone", "granite", "sand", "leather", "wood", "hide", "parchment", "bone", "gold", "iron", "red", "ember", "green", "blue", "violet", "teal"]) {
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

  window.Sprites = { themeColors, frame, plate, well, texture, plaque, ownIcon, retroIcon, hexToRgb, rng, css };
})();
