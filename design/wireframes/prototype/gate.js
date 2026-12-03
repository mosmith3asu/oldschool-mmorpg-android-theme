/* The Login Gate lock-screen scene, drawn at low resolution and scaled with
   hard pixels: a grey brick hall, two fluted columns framing an arched passage
   that opens onto misty light, and two iron braziers on twisted stands with
   procedural pixel flames. The slate login panel with Play Now is a DOM
   overlay (app.js) so it can move with calibration.
   All x values are art px on a 120 px wide canvas; y values are fractions of
   the screen height. GATE is shared with app.js and the Android wallpaper. */
(function () {
  "use strict";

  const GATE = {
    artW: 120,
    floor: 0.86,                 // where the wall meets the floor
    colL: [20, 40], colR: [80, 100], colBase: 0.80,
    archL: 44, archR: 76, archSpring: 0.47,
    bowlX: [10, 110], bowlY: 0.60,
    // login panel, in art px; (ax, ay) is the sensor anchor inside it
    panel: { w: 104, h: 60, ax: 52, ay: 38, box: { x: 16, y: 17, w: 72, h: 31 } },
    wordmark: 0.32,              // centre of our own wordmark, below the clock and notifications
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

    const fireW = 22, fireH = 44;
    const fires = GATE.bowlX.map((x) => ({ x: x - fireW / 2, grid: new Uint8Array(fireW * fireH) }));
    const fireCols = [null, v("red-0"), v("red-1"), v("ember-0"), v("ember-1"), v("ember-2"), v("ember-3"), v("ember-4"), v("bone-4")];
    const MAX = fireCols.length - 1;
    const bowlTop = Math.round(H * GATE.bowlY);

    function stepFire(f) {
      const gr = f.grid;
      for (let x = 0; x < fireW; x++) {
        const edge = Math.min(x, fireW - 1 - x);
        gr[(fireH - 1) * fireW + x] = edge < 3 ? MAX - 3 - Math.floor(Math.random() * 3) : MAX - Math.floor(Math.random() * 2);
      }
      for (let y = 1; y < fireH; y++) {
        for (let x = 0; x < fireW; x++) {
          const src = gr[y * fireW + x];
          const r = Math.floor(Math.random() * 3);
          const dx = Math.min(fireW - 1, Math.max(0, x - r + 1));
          gr[(y - 1) * fireW + dx] = Math.max(0, src - (Math.random() < 0.27 ? 1 : 0));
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
    for (let i = 0; i < 60; i++) fires.forEach(stepFire);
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

  // 4x4 ordered dither, so gradients stay crisp pixel art
  const BAYER = [0, 8, 2, 10, 12, 4, 14, 6, 3, 11, 1, 9, 15, 7, 13, 5];
  const dither = (x, y, t, tones) => {
    const n = tones.length - 1;
    const f = Math.max(0, Math.min(0.999, t)) * n;
    const i = Math.floor(f);
    return tones[Math.min(n, i + ((f - i) * 16 > BAYER[(y & 3) * 4 + (x & 3)] ? 1 : 0))];
  };

  function drawScene(g, W, H, v) {
    const r = window.Sprites.rng(42);
    const P = (c, x, y, w = 1, h = 1) => { g.fillStyle = v(c); g.fillRect(x, y, w, h); };
    const floorY = Math.round(H * GATE.floor);
    const fires = GATE.bowlX.map((x) => [x, Math.round(H * GATE.bowlY) - 16]);

    // ---- brick hall wall
    P("fieldstone-0", 0, 0, W, H);
    for (let row = 0, y = 0; y < floorY; row++, y += 8) {
      const off = row % 2 ? 8 : 0;
      for (let x = -off; x < W; x += 16) {
        const cx = x + 8, cy = y + 4;
        const heat = Math.min(...fires.map(([fx, fy]) => Math.hypot(cx - fx, (cy - fy) * 1.3)));
        const warm = heat < 20 || (heat < 30 && r() < 0.5);
        const body = warm ? (r() < 0.5 ? "stone-2" : "stone-1") : ["fieldstone-1", "fieldstone-2", "fieldstone-2"][Math.floor(r() * 3)];
        P(body, x + 1, y + 1, 15, 7);
        P(warm ? "stone-3" : body === "fieldstone-1" ? "fieldstone-2" : "fieldstone-3", x + 1, y + 1, 15, 1);
        P(warm ? "stone-0" : "fieldstone-1", x + 1, y + 7, 15, 1);
        if (r() < 0.3) P("fieldstone-0", x + 3 + Math.floor(r() * 10), y + 3 + Math.floor(r() * 3));
      }
    }

    // ---- passage between the columns: dark vault, round arch, misty light
    const pL = GATE.colL[1], pR = GATE.colR[0];
    const L = GATE.archL, R = GATE.archR, mid = (L + R) / 2, rad = (R - L) / 2;
    const spring = Math.round(H * GATE.archSpring);
    for (let y = 0, row = 0; y < floorY; y += 5, row++) {
      for (let x = pL - (row % 2 ? 5 : 0); x < pR; x += 10) {
        const t = y / floorY;
        P(t < 0.5 ? "fieldstone-1" : "fieldstone-2", Math.max(pL, x + 1), y + 1, Math.min(9, pR - Math.max(pL, x + 1)), 4);
      }
    }
    const inArch = (x, y, grow) => {
      if (x < L - grow || x > R + grow || y > floorY) return false;
      if (y >= spring) return true;
      return Math.hypot(x - mid, y - spring) <= rad + grow;
    };
    const farTop = spring + Math.round(H * 0.06), farBot = floorY - Math.round(H * 0.05), farL = mid - 6, farR = mid + 6;
    for (let y = 0; y < floorY; y++) for (let x = pL; x < pR; x++) {
      if (inArch(x, y, 4) && !inArch(x, y, 0)) {
        // voussoir ring
        const seg = Math.floor((Math.atan2(y - spring, x - mid) + Math.PI) * 4);
        const lit = x < mid;
        P(inArch(x, y, 1) ? "ink-0" : seg % 2 ? (lit ? "fieldstone-3" : "fieldstone-2") : lit ? "fieldstone-2" : "fieldstone-1", x, y);
        continue;
      }
      if (!inArch(x, y, 0)) continue;
      // distance to the far opening drives the light
      const dx = Math.max(farL - x, 0, x - farR), dy = Math.max(farTop - y, 0, y - farBot);
      const d = Math.hypot(dx, dy * 0.8);
      let t = 1 - d / 15;
      if (y > farBot) t -= 0.12; // floor slightly darker than the air
      P(dither(x, y, t, ["fieldstone-0", "fieldstone-1", "fieldstone-2", "fieldstone-3", "fieldstone-4"]), x, y);
    }
    // receding floor seams in the passage
    for (let y = farBot + 2; y < floorY; y += 3) {
      const k = (y - farBot) / (floorY - farBot);
      P("fieldstone-1", Math.round(farL - k * (farL - L)), y, Math.round((farR - farL) + k * ((R - L) - (farR - farL))), 1);
    }

    // ---- fluted columns, full height, with stepped plinths
    const baseY = Math.round(H * GATE.colBase);
    [[GATE.colL, false], [GATE.colR, true]].forEach(([[c0, c1], mirror]) => {
      const w = c1 - c0;
      for (let i = 0; i < w; i++) {
        const j = mirror ? w - 1 - i : i; // j = 0 on the side lit by the brazier
        let tone;
        if (j === 0 || j === w - 1) tone = "ink-0";
        else if (j <= 3) tone = "fieldstone-3";
        else if (j >= w - 3) tone = "fieldstone-2";
        else tone = j % 3 === 1 ? (j > w * 0.6 ? "fieldstone-0" : "fieldstone-1") : j > w * 0.6 ? "fieldstone-1" : "fieldstone-2";
        P(tone, c0 + i, 0, 1, baseY);
      }
      for (let y = 30; y < baseY - 6; y += 34) {
        P("fieldstone-1", c0 + 1, y, w - 2, 1);
        P("fieldstone-3", c0 + 1, y + 1, w - 2, 1);
      }
      // plinth: two steps
      const step = (x0, x1, y0, y1) => {
        P("ink-0", x0, y0, x1 - x0, y1 - y0);
        P("fieldstone-2", x0 + 1, y0 + 1, x1 - x0 - 2, y1 - y0 - 1);
        P("fieldstone-3", x0 + 1, y0 + 1, x1 - x0 - 2, 1);
        P("fieldstone-1", x0 + 1, y1 - 1, x1 - x0 - 2, 1);
      };
      const mY = baseY + Math.round((floorY - baseY) / 2);
      step(c0 - 2, c1 + 2, baseY, mY + 1);
      step(c0 - 4, c1 + 4, mY, floorY + 2);
    });

    // ---- floor flagstones, lit along the middle by the passage
    for (let y = floorY; y < H; y++) {
      const rowH = 3 + Math.floor((y - floorY) / 6);
      const row = Math.floor((y - floorY) / rowH);
      for (let x = 0; x < W; x++) {
        const w = 12 + row * 3;
        const seam = (x + row * 5) % w === 0 || (y - floorY) % rowH === 0;
        const glow = 1 - Math.abs(x - mid) / 34 - (y - floorY) / (H - floorY) * 0.4;
        P(seam ? "fieldstone-0" : dither(x, y, 0.25 + glow * 0.5, ["fieldstone-1", "fieldstone-2", "fieldstone-3"]), x, y);
      }
    }
    P("ink-0", 0, floorY, W, 1);

    // ---- brazier stands: twisted iron rod, curled arms, three splayed feet
    GATE.bowlX.forEach((cx) => {
      const top = Math.round(H * GATE.bowlY) + 6;
      for (let y = top; y < floorY - 4; y++) {
        P("ink-0", cx - 3, y, 6, 1);
        for (let i = 0; i < 4; i++) P((y + i) % 4 < 2 ? "iron-3" : "iron-1", cx - 2 + i, y);
      }
      // collar halfway down
      const k = Math.round((top + floorY) / 2);
      P("ink-0", cx - 4, k - 1, 8, 4); P("iron-2", cx - 3, k, 6, 2); P("iron-3", cx - 3, k, 3, 1);
      // curled arms under the bowl
      [[-1, 1]].forEach(() => {
        [-1, 1].forEach((s) => {
          [[3, 0], [4, 1], [5, 2], [5, 3], [4, 4], [3, 4]].forEach(([ax, ay]) => P("iron-2", cx + s * ax - (s < 0 ? 1 : 0), top + ay));
        });
      });
      // feet
      for (let i = 0; i < 6; i++) {
        P("iron-2", cx - 3 - i, floorY - 4 + Math.floor(i * 0.8));
        P("iron-2", cx + 2 + i, floorY - 4 + Math.floor(i * 0.8));
        P("ink-0", cx - 3 - i, floorY - 3 + Math.floor(i * 0.8));
        P("ink-0", cx + 2 + i, floorY - 3 + Math.floor(i * 0.8));
      }
      P("iron-2", cx - 1, floorY - 4, 2, 4);
    });
  }

  function drawBowl(g, cx, y, v) {
    const P = (c, x, yy, w = 1, h = 1) => { g.fillStyle = v(c); g.fillRect(x, yy, w, h); };
    // a wide shallow iron bowl, rim lit from above by the coals
    const rows = [[11, "ink-0"], [11, "iron-3"], [11, "iron-2"], [10, "iron-2"], [10, "iron-1"], [9, "iron-1"], [7, "iron-0"], [5, "iron-0"], [3, "ink-0"]];
    rows.forEach(([hw, c], i) => {
      P("ink-0", cx - hw - 1, y - 1 + i, hw * 2 + 2, 1);
      if (c !== "ink-0") P(c, cx - hw, y - 1 + i, hw * 2, 1);
    });
    P("iron-4", cx - 10, y, 4, 1);
    P("ember-3", cx - 9, y - 1, 18, 1);
    P("ember-2", cx - 7, y - 2, 3, 1); P("ember-2", cx + 2, y - 2, 4, 1);
    P("iron-3", cx - 9, y + 1, 2, 1);
  }

  window.Gate = { GATE, mount };
})();
