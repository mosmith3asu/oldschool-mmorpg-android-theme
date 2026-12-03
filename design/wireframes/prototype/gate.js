/* The Login Gate lock-screen scene, drawn at low resolution and scaled with
   hard pixels: brick wall, pointed stone arch with a raised portcullis, a
   carved title tablet, two fire bowls with procedural pixel flames.
   Layout fractions (GATE) are shared with the DOM overlay in app.js. */
(function () {
  "use strict";

  const GATE = {
    artW: 120,
    titleTop: 0.315, titleBottom: 0.385,   // carved tablet, below the clock safe zone
    archTop: 0.42, floor: 0.86,
    archL: 30, archR: 90,
    bowlY: 0.68,
  };

  function mount(host, opts) {
    const root = document.documentElement;
    const v = (n) => getComputedStyle(root).getPropertyValue("--ramp-" + n).trim();
    const rect = host.getBoundingClientRect();
    const W = GATE.artW;
    const H = Math.max(200, Math.round(W * (rect.height / Math.max(1, rect.width))));
    const cv = document.createElement("canvas");
    cv.width = W;
    cv.height = H;
    cv.className = "gate-canvas";
    cv.setAttribute("aria-hidden", "true");
    host.prepend(cv);
    const g = cv.getContext("2d");
    const bg = document.createElement("canvas");
    bg.width = W;
    bg.height = H;
    drawScene(bg.getContext("2d"), W, H, v);

    const fireW = 18, fireH = 30;
    const fires = [
      { x: 14 - fireW / 2, grid: new Uint8Array(fireW * fireH) },
      { x: W - 14 - fireW / 2, grid: new Uint8Array(fireW * fireH) },
    ];
    const fireCols = [null, v("red-0"), v("red-1"), v("ember-0"), v("ember-1"), v("ember-2"), v("ember-3"), v("ember-4"), v("bone-4")];
    const MAX = fireCols.length - 1;
    const bowlTop = Math.round(H * GATE.bowlY);

    function stepFire(f) {
      const gr = f.grid;
      for (let x = 0; x < fireW; x++) {
        const edge = Math.min(x, fireW - 1 - x);
        gr[(fireH - 1) * fireW + x] = edge < 2 ? MAX - 3 - Math.floor(Math.random() * 3) : MAX - Math.floor(Math.random() * 2);
      }
      for (let y = 1; y < fireH; y++) {
        for (let x = 0; x < fireW; x++) {
          const src = gr[y * fireW + x];
          const r = Math.floor(Math.random() * 3);
          const dx = Math.min(fireW - 1, Math.max(0, x - r + 1));
          gr[(y - 1) * fireW + dx] = Math.max(0, src - (r & 1) - (Math.random() < 0.08 ? 1 : 0));
        }
      }
    }

    function draw() {
      g.drawImage(bg, 0, 0);
      for (const f of fires) {
        for (let y = 0; y < fireH; y++) for (let x = 0; x < fireW; x++) {
          const c = f.grid[y * fireW + x];
          if (!c) continue;
          g.fillStyle = fireCols[c];
          g.fillRect(Math.round(f.x) + x, bowlTop - fireH + y + 2, 1, 1);
        }
        drawBowl(g, Math.round(f.x + fireW / 2), bowlTop, v);
      }
    }

    // warm up so a static frame still shows flames
    for (let i = 0; i < 40; i++) fires.forEach(stepFire);
    draw();

    let fps = opts.fps || 0, raf = 0, last = 0, running = false;
    function loop(t) {
      if (!running) return;
      raf = requestAnimationFrame(loop);
      if (document.hidden || !fps) return;
      if (t - last < 1000 / fps) return;
      last = t;
      fires.forEach(stepFire);
      draw();
    }
    function start() {
      if (running || !fps) return;
      running = true;
      raf = requestAnimationFrame(loop);
    }
    function stop() {
      running = false;
      cancelAnimationFrame(raf);
    }
    function setFps(n) {
      fps = n;
      if (!n) stop(); else start();
    }
    start();
    return { canvas: cv, W, H, stop, start, setFps, destroy() { stop(); cv.remove(); } };
  }

  function drawScene(g, W, H, v) {
    const r = window.Sprites.rng(42);
    const floorY = Math.round(H * GATE.floor);
    // brick wall
    g.fillStyle = v("stone-0");
    g.fillRect(0, 0, W, H);
    for (let row = 0, y = 0; y < floorY; row++, y += 7) {
      const off = row % 2 ? 6 : 0;
      for (let x = -off; x < W; x += 13) {
        const edgeDist = Math.min(x + 6, W - x - 6) / (W / 2);
        const lit = Math.abs(y - H * GATE.bowlY) < H * 0.18 && (x < 34 || x > W - 34);
        const tones = lit ? ["stone-2", "stone-3", "sand-2"] : edgeDist < 0.35 ? ["stone-1", "stone-1", "stone-2"] : ["stone-1", "stone-2", "stone-2"];
        g.fillStyle = v(tones[Math.floor(r() * tones.length)]);
        g.fillRect(x + 1, y + 1, 12, 6);
        g.fillStyle = v(lit ? "stone-4" : "stone-3");
        g.fillRect(x + 1, y + 1, 12, 1);
        if (r() < 0.25) { g.fillStyle = v("stone-0"); g.fillRect(x + 2 + Math.floor(r() * 9), y + 3 + Math.floor(r() * 3), 1, 1); }
      }
    }
    // archway opening (pointed arch): two circles meeting at the apex
    const L = GATE.archL, R = GATE.archR, top = Math.round(H * GATE.archTop);
    const span = R - L, rad = span * 0.85;
    const springY = top + Math.round(Math.sqrt(rad * rad - (rad - span / 2) ** 2));
    const inArch = (x, y, grow) => {
      if (x < L - grow || x > R + grow || y > floorY) return false;
      if (y >= springY) return true;
      const d1 = Math.hypot(x - (L + rad), y - springY);
      const d2 = Math.hypot(x - (R - rad), y - springY);
      return d1 <= rad + grow && d2 <= rad + grow;
    };
    // voussoir ring
    for (let y = 0; y < floorY; y++) for (let x = 0; x < W; x++) {
      if (inArch(x, y, 6) && !inArch(x, y, 0)) {
        const band = (Math.floor(Math.atan2(y - springY, x - (L + R) / 2) * 6) + 20) % 2;
        g.fillStyle = v(x + y < (L + R) / 2 + springY ? (band ? "stone-3" : "stone-4") : band ? "stone-2" : "stone-3");
        g.fillRect(x, y, 1, 1);
      }
    }
    // dark passage with receding steps and faint distant light
    for (let y = 0; y < floorY; y++) for (let x = 0; x < W; x++) {
      if (!inArch(x, y, 0)) continue;
      const depth = (y - top) / (floorY - top);
      let c = "ink-0";
      if (depth > 0.55) c = (Math.floor((y - top) / 4) % 2) ? "stone-0" : "granite-0";
      if (Math.abs(x - (L + R) / 2) < 8 && depth > 0.35 && depth < 0.6) c = depth > 0.45 ? "teal-0" : "granite-1";
      g.fillStyle = v(c);
      g.fillRect(x, y, 1, 1);
    }
    // raised portcullis
    const pcBottom = top + Math.round((floorY - top) * 0.36);
    for (let y = top - 2; y <= pcBottom; y++) for (let x = L; x <= R; x++) {
      if (!inArch(x, y, 0)) continue;
      const vert = (x - L) % 6 === 2, hor = (y - top) % 8 === 5;
      if (vert || hor) { g.fillStyle = v(vert ? "iron-1" : "iron-2"); g.fillRect(x, y, 1, 1); }
    }
    for (let x = L + 2; x <= R; x += 6) {
      g.fillStyle = v("iron-2");
      g.fillRect(x, pcBottom + 1, 1, 2);
      g.fillStyle = v("iron-3");
      g.fillRect(x, pcBottom + 3, 1, 1);
    }
    // carved title tablet
    const tT = Math.round(H * GATE.titleTop), tB = Math.round(H * GATE.titleBottom);
    g.fillStyle = v("ink-0"); g.fillRect(14, tT - 1, W - 28, tB - tT + 2);
    g.fillStyle = v("stone-2"); g.fillRect(15, tT, W - 30, tB - tT);
    g.fillStyle = v("stone-4"); g.fillRect(15, tT, W - 30, 1); g.fillRect(15, tT, 1, tB - tT);
    g.fillStyle = v("stone-0"); g.fillRect(15, tB - 1, W - 30, 1); g.fillRect(W - 16, tT, 1, tB - tT);
    g.fillStyle = v("stone-1"); g.fillRect(18, tT + 3, W - 36, tB - tT - 6);
    // floor flagstones
    for (let y = floorY; y < H; y++) {
      const rowH = 3 + Math.floor((y - floorY) / 6);
      const row = Math.floor((y - floorY) / rowH);
      for (let x = 0; x < W; x++) {
        const w = 10 + row * 3;
        const seam = (x + row * 5) % w === 0 || (y - floorY) % rowH === 0;
        g.fillStyle = v(seam ? "stone-0" : (x + row) % 3 ? "stone-2" : "stone-1");
        g.fillRect(x, y, 1, 1);
      }
    }
    g.fillStyle = v("ink-0");
    g.fillRect(0, floorY, W, 1);
    // pedestals under the fire bowls
    [14, W - 14].forEach((cx) => {
      const y0 = Math.round(H * GATE.bowlY) + 5;
      g.fillStyle = v("ink-0"); g.fillRect(cx - 5, y0, 10, floorY - y0 + 2);
      g.fillStyle = v("stone-3"); g.fillRect(cx - 4, y0, 8, floorY - y0 + 1);
      g.fillStyle = v("stone-4"); g.fillRect(cx - 4, y0, 1, floorY - y0 + 1);
      g.fillStyle = v("stone-1"); g.fillRect(cx + 3, y0, 1, floorY - y0 + 1);
      g.fillStyle = v("ink-0"); g.fillRect(cx - 7, floorY - 2, 14, 4);
      g.fillStyle = v("stone-2"); g.fillRect(cx - 6, floorY - 1, 12, 2);
    });
  }

  function drawBowl(g, cx, y, v) {
    g.fillStyle = v("ink-0"); g.fillRect(cx - 10, y - 1, 20, 7);
    g.fillStyle = v("iron-2"); g.fillRect(cx - 9, y, 18, 2);
    g.fillStyle = v("iron-1"); g.fillRect(cx - 8, y + 2, 16, 2);
    g.fillStyle = v("iron-0"); g.fillRect(cx - 6, y + 4, 12, 1);
    g.fillStyle = v("iron-3"); g.fillRect(cx - 9, y, 4, 1);
    g.fillStyle = v("ember-3"); g.fillRect(cx - 6, y - 1, 12, 1);
  }

  window.Gate = { GATE, mount };
})();
