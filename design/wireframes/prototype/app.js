/* Satchel clickable wireframe. Vanilla JS, no build step.
   State lives in S (saved to localStorage when allowed); transient UI in UI. */
(function () {
  "use strict";

  const ICONS = window.SATCHEL_ICONS;
  const { GATE } = window.Gate;
  const PANEL = GATE.panel;
  const $ = (s, r = document) => r.querySelector(s);
  const $$ = (s, r = document) => Array.from(r.querySelectorAll(s));
  const screenEl = $("#screen");
  const STORE_KEY = "satchel-proto-v1";
  const reducedMotion = () => window.matchMedia("(prefers-reduced-motion: reduce)").matches;
  const esc = (s) => String(s).replace(/[&<>"']/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" })[c]);

  // ------------------------------------------------------------------ data
  const APPS = [
    ["phone", "Phone", "#2E7D5B", "P", "brass_horn", "Rings out across the valley."],
    ["messages", "Messages", "#2F6FD1", "M", "sealed_letter", "Someone has written to you."],
    ["email", "Email", "#C0392B", "E", "wax_scroll", "Official correspondence. Probably a newsletter."],
    ["camera", "Camera", "#4A4A55", "C", "scrying_lens", "Captures a moment in glass."],
    ["gallery", "Gallery", "#D35400", "G", "framed_painting", "Every moment you kept."],
    ["maps", "Maps", "#27AE60", "M", "treasure_map", "X marks the coffee shop."],
    ["clock", "Clock", "#34495E", "C", "hourglass", "Time runs, whatever you do."],
    ["calendar", "Calendar", "#2980B9", "31", "almanac", "Days, marked and unmarked."],
    ["settings", "Settings", "#5D6D7E", "S", "hammer_wrench", "Tinker with the phone itself."],
    ["browser", "Browser", "#16A085", "B", "crystal_orb", "Peers into the wide world."],
    ["music", "Music", "#8E44AD", "♪", "lute", "Plays a tune for the road."],
    ["store", "Store", "#1E8449", "S", "merchant_scales", "Trade coin for wares."],
    ["calculator", "Calculator", "#7F8C8D", "=", "abacus", "Counts so you don't have to."],
    ["weather", "Weather", "#3498DB", "W", "weather_vane", "Which way the wind blows."],
    ["notes", "Notes", "#F1C40F", "N", "quill_parchment", "For thoughts worth keeping."],
    ["files", "Files", "#2C3E50", "F", "iron_chest", "Everything you stashed away."],
    ["wallet", "Wallet", "#117A65", "W", "coin_purse", "Lighter than it used to be."],
    ["fitness", "Fitness", "#E74C3C", "F", "leather_boots", "Every step counts."],
    ["games", "Games", "#6C3483", "G", "bone_dice", "Roll for it."],
    ["contacts", "Contacts", "#1F618D", "C", "companions_banner", "Your fellowship."],
    ["flashlight", "Flashlight", "#B7950B", "F", "lantern", "Light for dark corners."],
    ["books", "Books", "#196F3D", "B", "open_book", "Tales and tomes."],
    ["videocall", "Video call", "#2471A3", "V", "hand_mirror", "Faces from far away."],
    ["passwords", "Passwords", "#566573", "P", "iron_key", "Keys to every door."],
    ["reminders", "Reminders", "#CA6F1E", "R", "brass_bell", "Rings when it matters."],
    ["bank", "Bank", "#0E6655", "B", "gold_ingots", "Kept safe, mostly."],
    ["news", "News", "#922B21", "N", "notice_board", "Word from the town square."],
    ["podcasts", "Podcasts", "#7D3C98", "P", null, "Voices for the long walk."],
    ["chat", "Group chat", "#239B56", "G", null, "Forty unread. Again."],
    ["recorder", "Recorder", "#A93226", "R", null, "Keeps what was said."],
    ["translate", "Translate", "#1A5276", "T", null, "Speaks every tongue."],
  ].map(([id, name, color, glyph, icon, flavor]) => ({ id, name, color, glyph, icon, flavor }));
  const APP = Object.fromEntries(APPS.map((a) => [a.id, a]));
  const BADGES = { messages: 3, email: 12, chat: 40, reminders: 1 };

  const PANELS = {
    inventory: { label: "Inventory", icon: "tab_inventory" },
    spellbook: { label: "Spellbook", icon: "tab_spellbook", hint: "All apps, A to Z" },
    stats: { label: "Stats", icon: "tab_stats", hint: "Battery, storage, screen time, steps" },
    companions: { label: "Companions", icon: "tab_companions", hint: "Starred contacts" },
    quests: { label: "Quests", icon: "tab_quests", hint: "Today's agenda" },
    music: { label: "Music", icon: "tab_music", hint: "Now playing" },
    options: { label: "Options", icon: "tab_options", hint: "Launcher settings" },
  };
  const ACTIONS = {
    notifications: { label: "Open notifications", icon: "tab_notifications" },
    quick_settings: { label: "Quick settings", icon: "tab_quick_settings" },
    search: { label: "Search", icon: "tab_search" },
    wallpaper: { label: "Wallpaper picker", icon: "tab_wallpaper" },
    align_plaque: { label: "Align Play Now", icon: "tab_align_plaque" },
    labels: { label: "Toggle labels", icon: "tab_labels" },
    lock_layout: { label: "Lock layout", icon: "tab_lock_layout" },
  };
  const WIDGETS = {
    clock: { label: "Clock", w: 4, h: 2, from: "Clock" },
    weather: { label: "Weather", w: 2, h: 2, from: "Weather" },
    agenda: { label: "Agenda", w: 4, h: 3, from: "Calendar" },
    note: { label: "Sticky note", w: 2, h: 2, from: "Notes" },
  };
  const PRESETS = {
    udfps_low: { label: "In-display sensor, low (most phones)", sensor: { x: 0.5, y: 0.875 } },
    udfps_mid: { label: "In-display sensor, higher", sensor: { x: 0.5, y: 0.8 } },
    side: { label: "Side or back sensor (no icon)", sensor: null },
  };
  const ICON_GROUPS = [["tools", "Tools"], ["scrolls", "Scrolls"], ["potions", "Potions"], ["treasures", "Treasures"], ["gear", "Gear"]];

  // ----------------------------------------------------------------- state
  function emptyPage() {
    return new Array(28).fill(null);
  }
  const app = (id) => ({ t: "app", id });

  // Order follows the reference screens: icon subjects left to right, top then bottom.
  function defaultTabs() {
    return {
      top: [{ t: "action", id: "quick_settings" }, { t: "panel", id: "stats" }, { t: "panel", id: "quests" }, { t: "panel", id: "inventory" },
        { t: "action", id: "wallpaper" }, { t: "action", id: "notifications" }, { t: "panel", id: "spellbook" }],
      bottom: [{ t: "panel", id: "companions" }, { t: "action", id: "search" }, { t: "action", id: "lock_layout" }, { t: "action", id: "align_plaque" },
        { t: "panel", id: "options" }, { t: "action", id: "labels" }, { t: "panel", id: "music" }],
    };
  }

  function layoutFor(preset) {
    const p1 = emptyPage(), p2 = emptyPage();
    if (preset === "empty") return [p1];
    const ids1 = ["phone", "messages", "camera", "browser"];
    ids1.forEach((id, i) => (p1[i] = app(id)));
    p1[4] = { t: "widget", k: "clock", w: 4, h: 2 };
    ["gallery", "maps", "music", "calendar", "email", "notes", "weather", "store"].forEach((id, i) => (p1[12 + i] = app(id)));
    p1[23] = app("settings");
    p1[24] = { t: "pouch", name: "Games", apps: ["games", "chat", "podcasts"] };
    ["files", "wallet", "fitness", "contacts", "calculator", "books", "news", "bank"].forEach((id, i) => (p2[i] = app(id)));
    return [p1, p2];
  }

  function defaultState(preset = "classic") {
    return {
      v: 1,
      view: "lock",
      panel: "inventory",
      page: 0,
      pages: layoutFor(preset),
      tabs: defaultTabs(),
      overrides: preset === "mine" ? Object.fromEntries(APPS.map((a) => [a.id, { mode: "own" }])) : {},
      hidden: [],
      uninstalled: [],
      perm: { notif: false, contacts: false },
      settings: {
        labels: "off", lockLayout: false, swipeUp: "spellbook", leftHanded: false,
        iconStyle: "item", autoApply: true, sounds: false, haptics: true, readable: false, frame: "granite",
        flames: "on", unlockAnim: true, gateTitle: "Welcome to Satchel", badges: false,
      },
      device: { preset: "udfps_low" },
      plaque: { x: 0.5, y: 0.875 },
      onboarded: false,
    };
  }

  function load() {
    try {
      const raw = localStorage.getItem(STORE_KEY);
      if (!raw) return null;
      const s = JSON.parse(raw);
      return s && s.v === 1 ? s : null;
    } catch (e) {
      return null;
    }
  }
  function save() {
    try { localStorage.setItem(STORE_KEY, JSON.stringify(S)); } catch (e) { /* storage blocked: prototype still works */ }
  }

  let S = load() || defaultState();
  const UI = { menu: null, sheet: null, move: null, drag: null, openApp: null, search: "", onboardStep: 0, calib: null, undo: null };
  const listeners = [];

  function commit(opts = {}) {
    save();
    if (opts.render !== false) render();
    listeners.forEach((fn) => fn(S));
  }

  // ---------------------------------------------------------------- scale
  function computeScale() {
    const r = screenEl.getBoundingClientRect();
    const dpr = window.devicePixelRatio || 1;
    const art = 7 * 36 + 8;
    let s = Math.floor((r.width * dpr) / art) / dpr;
    if (s * art < 0.82 * r.width) s = Math.floor((r.width / art) * 4) / 4;
    s = Math.max(1, s);
    screenEl.style.setProperty("--px", s + "px");
    screenEl.style.setProperty("--gate-k", r.width / GATE.artW + "px");
  }

  let spriteFrame = null;
  function refreshSprites() {
    screenEl.dataset.frame = S.settings.frame;
    if (spriteFrame === S.settings.frame) return;
    spriteFrame = S.settings.frame;
    const c = window.Sprites.themeColors(screenEl);
    const set = (k, url) => screenEl.style.setProperty(k, `url("${url}")`);
    set("--img-frame", window.Sprites.frame(c));
    set("--img-cap", window.Sprites.capital(c, false));
    set("--img-base", window.Sprites.capital(c, true));
    set("--img-plate", window.Sprites.plate(c, false));
    set("--img-plate-sel", window.Sprites.plate(c, true));
    set("--img-well", window.Sprites.well(c));
    set("--img-tex", window.Sprites.texture(c));
    set("--img-plaque", window.Sprites.plaque(document.documentElement));
  }

  // ---------------------------------------------------------------- icons
  function iconFor(appId) {
    const a = APP[appId];
    const o = S.overrides[appId];
    const item = (id) => ({ src: ICONS[id].src, pixel: true, kind: "item", id });
    const own = () => ({ src: window.Sprites.ownIcon(a), pixel: false, kind: "own" });
    const retro = () => ({ src: window.Sprites.retroIcon(a, document.documentElement), pixel: true, kind: "retro" });
    if (o) {
      if (o.mode === "item" && ICONS[o.icon]) return item(o.icon);
      if (o.mode === "own") return own();
      if (o.mode === "retro") return retro();
    }
    if (S.settings.iconStyle === "system") return own();
    if (a.icon && S.settings.iconStyle !== "system") return item(a.icon);
    return S.settings.iconStyle === "retro" ? retro() : own();
  }

  function imgTag(ic, cls, alt = "") {
    return `<img class="${cls} ${ic.pixel ? "pix" : "own"}" src="${ic.src}" alt="${esc(alt)}" draggable="false">`;
  }

  // ------------------------------------------------------------- sounds
  let actx = null;
  function sfx(kind) {
    if (S.settings.haptics && navigator.vibrate) {
      try { navigator.vibrate(kind === "drop" || kind === "remove" ? 18 : 8); } catch (e) { /* not allowed */ }
    }
    if (!S.settings.sounds) return;
    try {
      actx = actx || new (window.AudioContext || window.webkitAudioContext)();
      const o = actx.createOscillator(), gn = actx.createGain();
      const f = { tap: 660, tab: 520, drop: 330, remove: 220, gate: 440 }[kind] || 600;
      o.type = "square";
      o.frequency.value = f;
      gn.gain.setValueAtTime(0.05, actx.currentTime);
      gn.gain.exponentialRampToValueAtTime(0.0001, actx.currentTime + (kind === "gate" ? 0.4 : 0.08));
      o.connect(gn).connect(actx.destination);
      o.start();
      o.stop(actx.currentTime + (kind === "gate" ? 0.4 : 0.09));
      if (kind === "gate") { o.frequency.setValueAtTime(440, actx.currentTime); o.frequency.setValueAtTime(660, actx.currentTime + 0.12); }
    } catch (e) { /* audio unavailable */ }
  }

  // ------------------------------------------------------------- layout helpers
  function occupancy(page) {
    const occ = new Array(28).fill(-1);
    page.forEach((it, i) => {
      if (!it) return;
      const w = it.t === "widget" ? it.w : 1, h = it.t === "widget" ? it.h : 1;
      const c0 = i % 4, r0 = Math.floor(i / 4);
      for (let r = r0; r < r0 + h; r++) for (let c = c0; c < c0 + w; c++) if (r < 7 && c < 4) occ[r * 4 + c] = i;
    });
    return occ;
  }
  function fits(page, i, w, h, ignore = -1) {
    const occ = occupancy(page);
    const c0 = i % 4, r0 = Math.floor(i / 4);
    if (c0 + w > 4 || r0 + h > 7) return false;
    for (let r = r0; r < r0 + h; r++) for (let c = c0; c < c0 + w; c++) {
      const o = occ[r * 4 + c];
      if (o !== -1 && o !== ignore) return false;
    }
    return true;
  }
  function firstFree(page) {
    const occ = occupancy(page);
    return occ.findIndex((o) => o === -1);
  }
  function findApp(appId) {
    for (let p = 0; p < S.pages.length; p++) {
      const i = S.pages[p].findIndex((it) => it && it.t === "app" && it.id === appId);
      if (i >= 0) return { p, i };
    }
    return null;
  }
  const installed = () => APPS.filter((a) => !S.uninstalled.includes(a.id));

  function snapshot() {
    return JSON.stringify(S);
  }
  function restore(snap) {
    S = JSON.parse(snap);
    commit();
  }

  // ------------------------------------------------------------- render
  function statusBar(light) {
    const d = new Date();
    const t = d.toLocaleTimeString([], { hour: "numeric", minute: "2-digit" }).replace(/\s?[AP]M/i, "");
    return `<div class="status ${light ? "light" : ""}" aria-hidden="true"><span>${t}</span><span class="sys-icons">
      <svg viewBox="0 0 16 12" width="16" height="12"><path d="M8 11 0 3a11 11 0 0 1 16 0z" fill="currentColor"/></svg>
      <svg viewBox="0 0 24 12" width="22" height="12"><rect x="0.5" y="0.5" width="20" height="11" rx="2" fill="none" stroke="currentColor"/><rect x="2" y="2" width="15" height="8" rx="1" fill="currentColor"/><rect x="21.5" y="4" width="2" height="4" fill="currentColor"/></svg>
      <span>87%</span></span></div>`;
  }
  function navBar() {
    return `<div class="navbar"><button type="button" class="pill" data-act="homepress" aria-label="Home"><span></span></button></div>`;
  }

  let gateCtl = null;
  function render() {
    computeScale();
    refreshSprites();
    screenEl.classList.toggle("readable", !!S.settings.readable);
    const focusKey = document.activeElement && document.activeElement.dataset ? document.activeElement.dataset.press || document.activeElement.id : null;
    if (gateCtl) { gateCtl.destroy(); gateCtl = null; }
    let html = "";
    if (S.view === "lock") html = renderLock();
    else if (S.view === "calibrate") html = renderCalibrate();
    else if (S.view === "onboarding") html = renderOnboarding();
    else html = renderHome();
    screenEl.innerHTML = html + `<div class="layer" id="layer"></div><div class="toast" id="toast" role="status" aria-live="polite"></div>`;
    if (S.view === "lock" || S.view === "calibrate" || S.view === "onboarding") mountGate();
    if (S.view === "home" && UI.openApp) renderOpenApp();
    renderLayer();
    if (focusKey) {
      const el = screenEl.querySelector(`[data-press="${CSS.escape(focusKey)}"]`) || document.getElementById(focusKey);
      if (el && screenEl.contains(el)) el.focus({ preventScroll: true });
    }
  }

  function flameFps() {
    if (reducedMotion() || S.settings.flames === "off") return 0;
    return S.settings.flames === "low" ? 8 : 12;
  }

  function mountGate() {
    const host = $(".gate", screenEl);
    if (!host) return;
    gateCtl = window.Gate.mount(host, { fps: flameFps() });
  }

  // ---- home
  function renderHome() {
    const hand = S.settings.leftHanded ? "left" : "right";
    return `${statusBar()}<div class="home" data-hand="${hand}">
      ${renderBar("top")}
      <section class="frame" aria-label="${esc(PANELS[S.panel].label)} panel">
        ${UI.move ? `<div class="movebar" role="status">Tap a slot to move ${esc(moveName())} <button type="button" data-act="cancelmove">Cancel</button></div>` : ""}
        <div class="panel" id="panel">${renderPanel()}</div>
      </section>
      ${renderBar("bottom")}
      <div class="tray">${renderTray()}</div>
    </div>${navBar()}`;
  }

  function moveName() {
    const it = S.pages[S.page][UI.move.from];
    return it ? itemName(it) : "item";
  }
  function itemName(it) {
    if (it.t === "app") return APP[it.id].name;
    if (it.t === "widget") return WIDGETS[it.k].label + " widget";
    if (it.t === "pouch") return it.name + " pouch";
    return "item";
  }

  function tabInfo(tab) {
    if (tab.t === "panel") return { label: PANELS[tab.id].label, kind: "panel", ic: { src: ICONS[PANELS[tab.id].icon].src, pixel: true } };
    if (tab.t === "action") return { label: ACTIONS[tab.id].label, kind: "action", ic: { src: ICONS[ACTIONS[tab.id].icon].src, pixel: true } };
    if (tab.t === "app" && APP[tab.id] && !S.uninstalled.includes(tab.id)) return { label: APP[tab.id].name, kind: "app", ic: iconFor(tab.id), app: true };
    return { label: "Empty", kind: "empty", ic: null };
  }

  function renderBar(bar) {
    const tabs = S.tabs[bar];
    const btns = tabs.map((tab, i) => {
      const inf = tabInfo(tab);
      const sel = tab.t === "panel" && tab.id === S.panel;
      const kindText = { panel: "panel", action: "action", app: "app", empty: "empty tab" }[inf.kind];
      const label = inf.kind === "empty" ? `Empty tab ${i + 1}, ${bar} bar` : `${inf.label}, ${kindText}, ${bar} bar`;
      return `<button type="button" class="tab ${sel ? "sel" : ""} k-${inf.kind}" data-press="tab:${bar}:${i}" aria-label="${esc(label)}" ${tab.t === "panel" ? `aria-pressed="${sel}"` : ""}>
        ${inf.ic ? imgTag(inf.ic, inf.app ? "ticon-app" : "ticon") : ""}</button>`;
    });
    return `<nav class="bar ${bar}" aria-label="${bar === "top" ? "Top" : "Bottom"} tabs">${btns.join("")}</nav>`;
  }

  function renderTray() {
    if (UI.drag) return `<div class="dropzone" data-drop="remove" aria-hidden="true">Drop here to remove</div>`;
    if (S.panel !== "inventory") return "";
    const dots = S.pages.map((_, p) => `<button type="button" class="dot ${p === S.page ? "on" : ""}" data-act="page:${p}" aria-label="Page ${p + 1} of ${S.pages.length}" ${p === S.page ? 'aria-current="page"' : ""}></button>`).join("");
    return S.pages.length > 1 ? `<div class="dots">${dots}</div>` : "";
  }

  function renderPanel() {
    switch (S.panel) {
      case "inventory": return renderInventory();
      case "spellbook": return renderSpellbook();
      case "stats": return renderStats();
      case "companions": return renderCompanions();
      case "quests": return renderQuests();
      case "music": return renderMusic();
      case "options": return renderOptions();
      default: return "";
    }
  }

  function renderInventory() {
    const page = S.pages[S.page];
    const occ = occupancy(page);
    const cells = [];
    const labels = S.settings.labels === "on";
    for (let i = 0; i < 28; i++) {
      const it = page[i];
      const n = `slot ${i + 1} of 28, page ${S.page + 1}`;
      const col = (i % 4) + 1, row = Math.floor(i / 4) + 1;
      const moveTarget = UI.move ? " movetarget" : "";
      if (it) {
        if (it.t === "app") {
          const a = APP[it.id];
          if (!a || S.uninstalled.includes(it.id)) continue;
          const badge = S.settings.badges && BADGES[it.id] ? `<span class="badge" aria-hidden="true">${BADGES[it.id]}</span>` : "";
          cells.push(`<button type="button" class="slot item${moveTarget}" style="grid-area:${row}/${col}" data-press="slot:${i}" aria-label="${esc(a.name)}, ${n}${S.settings.badges && BADGES[it.id] ? `, ${BADGES[it.id]} notifications` : ""}">
            ${badge}${imgTag(iconFor(it.id), "icon")}${labels ? `<span class="lbl">${esc(a.name)}</span>` : ""}</button>`);
        } else if (it.t === "widget") {
          cells.push(`<button type="button" class="slot widget w-${it.k}" style="grid-area:${row}/${col}/span ${it.h}/span ${it.w}" data-press="slot:${i}" aria-label="${esc(WIDGETS[it.k].label)} widget, ${it.w} by ${it.h}, starts at ${n}">${widgetBody(it)}</button>`);
        } else if (it.t === "pouch") {
          const kids = it.apps.filter((id) => !S.uninstalled.includes(id)).slice(0, 4);
          cells.push(`<button type="button" class="slot item pouch${moveTarget}" style="grid-area:${row}/${col}" data-press="slot:${i}" aria-label="${esc(it.name)} pouch with ${kids.length} apps, ${n}">
            <span class="pouch-grid">${kids.map((id) => imgTag(iconFor(id), "mini")).join("")}</span>${labels ? `<span class="lbl">${esc(it.name)}</span>` : ""}</button>`);
        }
      } else if (occ[i] === -1) {
        cells.push(`<button type="button" class="slot empty${moveTarget}" style="grid-area:${row}/${col}" data-press="slot:${i}" aria-label="Empty ${n}"></button>`);
      }
    }
    return `<div class="grid" id="grid">${cells.join("")}</div>`;
  }

  function widgetBody(it) {
    const now = new Date();
    if (it.k === "clock") {
      const t = now.toLocaleTimeString([], { hour: "numeric", minute: "2-digit" }).replace(/\s?[AP]M/i, "");
      const d = now.toLocaleDateString([], { weekday: "long", month: "short", day: "numeric" });
      return `<span class="w-clock"><span class="big">${t}</span><span class="sub">${esc(d)}</span></span>`;
    }
    if (it.k === "weather") return `<span class="w-weather">${imgTag({ src: ICONS.weather_vane.src, pixel: true }, "icon")}<span class="big">14°</span><span class="sub">Breezy</span></span>`;
    if (it.k === "agenda") return `<span class="w-agenda"><span class="sub">Today</span><span>09:30 Stand-up</span><span>12:00 Lunch with Bram</span><span>18:00 Climbing</span></span>`;
    if (it.k === "note") return `<span class="w-note">Buy bread. Feed the cat. Water the herbs.</span>`;
    return "";
  }

  function renderSpellbook() {
    const q = UI.search.trim().toLowerCase();
    const list = installed().filter((a) => !S.hidden.includes(a.id)).sort((a, b) => a.name.localeCompare(b.name)).filter((a) => !q || a.name.toLowerCase().includes(q));
    return `<div class="panel-body spell">
      <h2 class="ptitle">Spellbook</h2>
      <label class="search"><span class="vh">Search apps</span><input id="spellSearch" type="search" placeholder="Search apps" value="${esc(UI.search)}" autocomplete="off"></label>
      <div class="spellgrid">${list.map((a) => `<button type="button" class="spell-app" data-press="sapp:${a.id}" aria-label="${esc(a.name)}">${imgTag(iconFor(a.id), "icon")}<span class="lbl">${esc(a.name)}</span></button>`).join("") || `<p class="empty-note">No app called “${esc(UI.search)}”.</p>`}</div>
    </div>`;
  }

  function skill(icon, name, level, detail) {
    return `<div class="skill">${imgTag({ src: ICONS[icon].src, pixel: true }, "icon")}<div class="skill-main"><div class="skill-top"><span>${name}</span><span class="lvl">${level}</span></div>
      <div class="bar-track" aria-hidden="true"><span style="width:${Math.min(100, parseInt(level, 10))}%"></span></div><div class="sub">${detail}</div></div></div>`;
  }
  function renderStats() {
    return `<div class="panel-body"><h2 class="ptitle">Stats</h2><p class="note">Sample numbers.</p>
      ${skill("lantern", "Battery", "87", "About 1 day 4 h left")}
      ${skill("iron_chest", "Storage", "64", "82 GB used of 128 GB")}
      ${skill("hourglass", "Screen time", "45", "2 h 14 m today, 18 m less than yesterday")}
      ${skill("leather_boots", "Steps", "62", "6,204 of 10,000")}</div>`;
  }

  function permCard(kind) {
    const c = kind === "contacts"
      ? { t: "Show your starred contacts here?", b: "Companions reads starred contacts from your phone so you can call or message them in one tap. Nothing leaves your phone.", y: "Allow contacts" }
      : { t: "Show what's playing here?", b: "This needs notification access. Satchel uses it only for music controls and the badge numbers on items. Nothing leaves your phone. If you say no, the rest of Satchel works as normal.", y: "Allow notification access" };
    return `<div class="permcard"><h3>${c.t}</h3><p>${c.b}</p><div class="row"><button type="button" class="btn gold" data-act="perm:${kind}">${c.y}</button><button type="button" class="btn" data-act="notnow">Not now</button></div></div>`;
  }
  function renderCompanions() {
    if (!S.perm.contacts) return `<div class="panel-body"><h2 class="ptitle">Companions</h2>${permCard("contacts")}</div>`;
    const people = ["Ada", "Bram", "Cora", "Dain", "Elske", "Finn"];
    return `<div class="panel-body"><h2 class="ptitle">Companions</h2><div class="people">${people.map((p) => `<button type="button" class="person" data-act="toast:Opens ${p} in Contacts"><span class="crest" aria-hidden="true">${p[0]}</span><span>${p}</span></button>`).join("")}</div></div>`;
  }
  function renderQuests() {
    const rows = [["Today", [["09:30", "Stand-up"], ["12:00", "Lunch with Bram"], ["18:00", "Climbing"]]], ["Tomorrow", [["08:00", "Dentist"], ["19:30", "Board games at Cora's"]]]];
    return `<div class="panel-body"><h2 class="ptitle">Quests</h2>${rows.map(([d, ev]) => `<h3 class="day">${d}</h3><ul class="quests">${ev.map(([t, n]) => `<li><span class="time">${t}</span><span>${n}</span></li>`).join("")}</ul>`).join("")}
      <button type="button" class="btn" data-act="toast:Opens Calendar to add an event">Add quest</button></div>`;
  }
  function renderMusic() {
    if (!S.perm.notif) return `<div class="panel-body"><h2 class="ptitle">Music</h2>${permCard("notif")}</div>`;
    return `<div class="panel-body"><h2 class="ptitle">Music</h2><div class="np">${imgTag({ src: ICONS.lute.src, pixel: true }, "icon big")}<div><div class="track">Hearthside</div><div class="sub">The Tavern Trio</div></div></div>
      <div class="bar-track" aria-label="1 minute 12 of 3 minutes 40"><span style="width:33%"></span></div>
      <div class="row center"><button type="button" class="btn" data-act="toast:Previous track" aria-label="Previous track">⏮</button><button type="button" class="btn gold" data-act="toast:Paused" aria-label="Pause">⏸</button><button type="button" class="btn" data-act="toast:Next track" aria-label="Next track">⏭</button></div></div>`;
  }

  // ---- settings (Options panel)
  function seg(key, opts) {
    return `<div class="seg" role="radiogroup">${opts.map(([v, l]) => `<button type="button" role="radio" aria-checked="${S.settings[key] === v}" data-set="${key}=${v}">${l}</button>`).join("")}</div>`;
  }
  function sw(key, label, sub = "") {
    const on = !!S.settings[key];
    return `<div class="srow"><div class="stext"><span id="lbl-${key}">${label}</span>${sub ? `<span class="sub">${sub}</span>` : ""}</div>
      <button type="button" class="switch" role="switch" aria-checked="${on}" aria-labelledby="lbl-${key}" data-toggle="${key}" id="sw-${key}"><span></span></button></div>`;
  }
  function rowBtn(label, act, sub = "") {
    return `<button type="button" class="srow link" data-act="${act}"><span class="stext"><span>${label}</span>${sub ? `<span class="sub">${sub}</span>` : ""}</span><span aria-hidden="true">›</span></button>`;
  }
  function renderOptions() {
    const st = S.settings;
    return `<div class="panel-body settings">
      <h2 class="ptitle">Options</h2>
      <h3 class="sgroup">Layout</h3>
      <div class="srow col"><span class="stext">Pages <span class="sub">${S.pages.length} page${S.pages.length > 1 ? "s" : ""}</span></span><div class="row"><button type="button" class="btn" data-act="addpage">Add page</button><button type="button" class="btn" data-act="removepage" ${S.pages.length < 2 ? "disabled" : ""}>Remove last page</button></div></div>
      <div class="srow col"><span class="stext">Item labels</span>${seg("labels", [["off", "Off"], ["on", "On"], ["press", "On long-press"]])}</div>
      ${sw("lockLayout", "Lock layout", "Stops items moving by accident")}
      <div class="srow col"><span class="stext">Swipe up opens</span>${seg("swipeUp", [["spellbook", "Spellbook"], ["search", "Search"], ["none", "Nothing"]])}</div>
      ${sw("leftHanded", "Left-handed mode", "Mirrors the tab bars")}
      <h3 class="sgroup">Tabs</h3>
      ${rowBtn("Customize tabs", "tabmap", "Choose what each of the 14 tabs does")}
      ${rowBtn("Reset tabs", "resettabs")}
      <h3 class="sgroup">Icons</h3>
      <div class="srow col"><span class="stext">Icon style</span>${seg("iconStyle", [["item", "Item icons where available"], ["retro", "Item icons, pixel-filter the rest"], ["system", "App icons"]])}</div>
      ${sw("autoApply", "Suggest item icons for new apps")}
      ${rowBtn("Browse item icons", "browseicons", `${Object.values(ICONS).filter((i) => i.kind === "item").length} icons`)}
      <h3 class="sgroup">Look and sound</h3>
      ${sw("sounds", "Sound effects", "Never plays in silent or vibrate mode")}
      ${sw("haptics", "Haptics")}
      ${sw("readable", "Readable text", "Uses the system font everywhere")}
      <div class="srow col"><span class="stext">Frame style</span>${seg("frame", [["granite", "Granite"], ["sandstone", "Sandstone"], ["slate", "Dark slate"]])}</div>
      <h3 class="sgroup">Lock screen</h3>
      ${rowBtn("Preview login gate", "golock")}
      ${rowBtn("Align Play Now", "gocalibrate", "Line the plaque up with your fingerprint sensor")}
      <div class="srow col"><span class="stext">Flame animation</span>${seg("flames", [["on", "On"], ["low", "Low power"], ["off", "Off"]])}</div>
      ${sw("unlockAnim", "Unlock transition")}
      <div class="srow col"><label class="stext" for="gateTitle">Title on the gate</label><input id="gateTitle" class="text" maxlength="28" value="${esc(st.gateTitle)}"></div>
      <h3 class="sgroup">Apps</h3>
      ${rowBtn("Hidden apps", "hiddenapps", S.hidden.length ? `${S.hidden.length} hidden` : "None hidden")}
      ${sw("badges", "Notification badges", "Shows counts on items. Needs notification access.")}
      <h3 class="sgroup">Backup</h3>
      ${rowBtn("Export layout", "export", "Save your layout as a file")}
      <h3 class="sgroup">About</h3>
      ${rowBtn("Replay first-run setup", "goonboarding")}
      <p class="about">Satchel keeps everything on your phone. It has no internet permission, so nothing can leave. Prototype for Phase 1 design review.</p>
    </div>`;
  }

  // ---- lock screen
  function sensorPos() {
    return PRESETS[S.device.preset] ? PRESETS[S.device.preset].sensor : null;
  }
  function gateOverlay(mode) {
    const sensor = sensorPos();
    const now = new Date();
    const t = now.toLocaleTimeString([], { hour: "numeric", minute: "2-digit" }).replace(/\s?[AP]M/i, "");
    const d = now.toLocaleDateString([], { weekday: "long", month: "long", day: "numeric" });
    const pl = mode === "calibrate" && UI.calib ? UI.calib : S.plaque;
    const plaque = `<div class="plaque ${mode === "calibrate" ? "draggable" : ""}" id="plaque" style="left:calc(${pl.x * 100}% - ${PANEL.ax} * var(--gate-k));top:calc(${pl.y * 100}% - ${PANEL.ay} * var(--gate-k))"
        ${mode === "calibrate" ? 'tabindex="0" role="slider" aria-label="Play Now plaque position. Arrow keys move it 1 dp, Shift plus arrow 8 dp." aria-valuetext="' + calibText() + '"' : mode === "lock" ? 'role="img" aria-label="Play Now"' : ""}
        ${mode === "onboarding" ? 'data-act="onb-next" role="button" tabindex="0" aria-label="Play Now. Press to begin."' : ""}><span class="plaque-greet">${esc(S.settings.gateTitle || "Welcome to Satchel")}</span><span class="plaque-text">Play Now</span>${sensor ? "" : '<span class="plaque-sub">Swipe up to play</span>'}</div>`;
    const fp = sensor ? `<button type="button" class="fingerprint ${mode === "calibrate" ? "marker" : ""}" style="left:${sensor.x * 100}%;top:${sensor.y * 100}%" ${mode === "lock" ? 'data-act="unlock" aria-label="Fingerprint sensor. Press to unlock."' : 'tabindex="-1" aria-hidden="true"'}>
        <svg viewBox="0 0 24 24" width="30" height="30" aria-hidden="true"><path fill="none" stroke="currentColor" stroke-width="1.4" stroke-linecap="round" d="M6.5 5.5A8 8 0 0 1 20 11M4.2 9.5A8 8 0 0 0 4 11.5V14M8 20.5c-.6-1.5-1-3.2-1-5V11a5 5 0 0 1 10 0v1M12 11v4.5c0 2 .6 4 1.6 5.6M9.5 11a2.5 2.5 0 0 1 5 0v4c0 1.2.3 2.4.8 3.4M17 15.5c0 1 .1 2 .4 3"/></svg></button>` : "";
    const sys = mode === "lock" ? `<div class="sysclock" aria-hidden="true"><div class="t">${t}</div><div class="d">${esc(d)}</div></div>
      <div class="sysnotif" aria-hidden="true"><b>Messages</b> · Ada: See you at the climbing wall?</div>
      ${sensor ? "" : `<button type="button" class="sysunlock" data-act="unlock">Swipe up to unlock</button>`}` : "";
    const mark = `<div class="gate-mark" aria-hidden="true" style="top:${GATE.wordmark * 100}%">Satchel</div>`;
    return `${sys}${mark}${plaque}${fp}`;
  }

  function renderLock() {
    return `<div class="gate ${UI.opening ? "opening" : ""}" role="region" aria-label="Lock screen preview">${statusBar(true)}${gateOverlay("lock")}</div>
      <p class="proto-hint">Prototype: ${sensorPos() ? "press the fingerprint icon" : "press Swipe up to unlock"}.</p>`;
  }

  // ---- calibration
  function calibDist() {
    const sensor = sensorPos();
    if (!sensor || !UI.calib) return null;
    const r = screenEl.getBoundingClientRect();
    return Math.round(Math.hypot((UI.calib.x - sensor.x) * r.width, (UI.calib.y - sensor.y) * r.height));
  }
  function calibText() {
    const d = calibDist();
    if (d === null) return "No in-display sensor: the plaque sits in the lower third.";
    return d <= 4 ? `Lined up, ${d} dp from the sensor` : `${d} dp from the sensor`;
  }
  function renderCalibrate() {
    if (!UI.calib) UI.calib = { ...S.plaque };
    const d = calibDist();
    const ok = d !== null && d <= 4;
    return `<div class="gate calibrating" role="region" aria-label="Align Play Now">${statusBar(true)}${gateOverlay("calibrate")}
      <div class="calib-panel">
        <h2>Align Play Now</h2>
        <p>Drag the login panel so your fingerprint icon sits in the Play Now box, under the words. The dashed circle shows where your phone draws it.</p>
        <label class="calib-preset"><span>Your phone</span><select id="presetSel">${Object.entries(PRESETS).map(([k, p]) => `<option value="${k}" ${S.device.preset === k ? "selected" : ""}>${p.label}</option>`).join("")}</select></label>
        <div class="calib-read ${ok ? "ok" : ""}" role="status" aria-live="polite"><span aria-hidden="true">${d === null ? "•" : ok ? "✓" : "↕"}</span> ${calibText()}</div>
        <div class="nudge" role="group" aria-label="Nudge plaque 1 dp">
          <button type="button" data-act="nudge:0:-1" aria-label="Up 1 dp">▲</button><button type="button" data-act="nudge:0:1" aria-label="Down 1 dp">▼</button>
          <button type="button" data-act="nudge:-1:0" aria-label="Left 1 dp">◀</button><button type="button" data-act="nudge:1:0" aria-label="Right 1 dp">▶</button>
          <button type="button" data-act="snap" ${sensorPos() ? "" : "disabled"}>Use preset</button>
        </div>
        <div class="row"><button type="button" class="btn" data-act="calib-cancel">Cancel</button><button type="button" class="btn" data-act="calib-test">Test it</button><button type="button" class="btn gold" data-act="calib-save">Save</button></div>
      </div></div>`;
  }

  // ---- onboarding
  function renderOnboarding() {
    const st = UI.onboardStep;
    let card = "";
    if (st === 1) card = `<h2>Make Satchel your Home app</h2><p>Your phone will ask you to confirm. You can switch back any time in Android settings.</p>
      <div class="row"><button type="button" class="btn gold" data-act="onb-home">Set as Home</button><button type="button" class="btn" data-act="onb-next">Skip</button></div>`;
    if (st === 2) card = `<h2>Choose a starting layout</h2><div class="presets">
      ${[["classic", "Classic", "Item icons, a clock and your main apps"], ["mine", "Mine", "Your apps with their own icons"], ["empty", "Empty", "An empty inventory to fill yourself"]].map(([k, t, d]) =>
        `<button type="button" class="preset" data-act="onb-preset:${k}"><span class="pv">${k === "empty" ? "" : ["phone", "messages", "camera", "maps"].map((id) => imgTag(k === "mine" ? { src: window.Sprites.ownIcon(APP[id]), pixel: false } : { src: ICONS[APP[id].icon].src, pixel: true }, "mini")).join("")}</span><b>${t}</b><span class="sub">${d}</span></button>`).join("")}</div>`;
    if (st === 3) card = `<h2>Use the gate as your lock screen?</h2><p>Sets the login-gate wallpaper on your lock screen. Then you line up the Play Now plaque with your fingerprint sensor.</p>
      <div class="row"><button type="button" class="btn gold" data-act="onb-gate">Set and align</button><button type="button" class="btn" data-act="onb-next">Skip</button></div>`;
    if (st === 4) card = `<h2>Optional extras</h2>
      <div class="opt"><div><b>Badges and music</b><p>Needs notification access. Shows counts on items and music controls.</p></div><button type="button" class="btn ${S.perm.notif ? "done" : ""}" data-act="perm:notif" ${S.perm.notif ? "disabled" : ""}>${S.perm.notif ? "Allowed" : "Allow"}</button></div>
      <div class="opt"><div><b>Companions</b><p>Needs contacts. Shows your starred contacts.</p></div><button type="button" class="btn ${S.perm.contacts ? "done" : ""}" data-act="perm:contacts" ${S.perm.contacts ? "disabled" : ""}>${S.perm.contacts ? "Allowed" : "Allow"}</button></div>
      <p class="sub">You can change these later in Options.</p><div class="row"><button type="button" class="btn gold" data-act="onb-done">Enter</button></div>`;
    const steps = `<p class="onb-steps" aria-label="Step ${st + 1} of 5">${[0, 1, 2, 3, 4].map((i) => `<span class="${i <= st ? "on" : ""}"></span>`).join("")}</p>`;
    return `<div class="gate onboarding" role="region" aria-label="First run">${statusBar(true)}${gateOverlay(st === 0 ? "onboarding" : "plain")}
      ${st === 0 ? `<p class="onb-welcome">Press Play to begin</p>` : `<div class="onb-card" role="dialog" aria-modal="true" aria-label="Setup step ${st + 1}">${steps}${card}</div>`}
      </div>`;
  }

  // ------------------------------------------------------------- open app
  function renderOpenApp() {
    const a = APP[UI.openApp];
    const div = document.createElement("div");
    div.className = "openapp";
    div.setAttribute("role", "dialog");
    div.setAttribute("aria-label", a.name);
    div.innerHTML = `<div class="oa-bar"><b>${esc(a.name)}</b></div><div class="oa-body"><img src="${window.Sprites.ownIcon(a)}" alt="" width="72" height="72"><p>This is where ${esc(a.name)} would open.</p><p class="sub">Press the Home bar to go back.</p></div>`;
    screenEl.insertBefore(div, $(".navbar", screenEl));
  }

  // ------------------------------------------------------------- overlays
  function renderLayer() {
    const layer = $("#layer", screenEl);
    if (!layer) return;
    let h = "";
    if (UI.menu) h += renderMenu();
    if (UI.sheet) h += renderSheet();
    layer.innerHTML = h;
    layer.classList.toggle("active", !!(UI.menu || UI.sheet));
    if (UI.menu) {
      const first = $(".menu [role=menuitem]:not([disabled])", layer);
      if (first) first.focus({ preventScroll: true });
    } else if (UI.sheet && !UI.sheet.keepFocus) {
      const f = $(".sheet [autofocus], .sheet button, .sheet input", layer);
      if (f) f.focus({ preventScroll: true });
    }
  }

  function renderMenu() {
    const m = UI.menu;
    const r = screenEl.getBoundingClientRect();
    const w = 200, estH = 44 * m.items.length + 34;
    const x = Math.max(8, Math.min(m.x - r.left - w / 2, r.width - w - 8));
    const y = Math.max(28, Math.min(m.y - r.top - 10, r.height - estH - 24));
    const tgt = (it) => (m.target && !it.plain ? ` <span class="tgt">${esc(m.target)}</span>` : "");
    return `<div class="scrim clear" data-act="closemenu"></div><div class="menu" role="menu" aria-label="${esc(m.title)} menu" style="left:${x}px;top:${y}px">
      <div class="menu-title">${m.target ? "Choose Option" : esc(m.title)}</div>
      ${m.items.map((it, i) => `<button type="button" role="menuitem" class="${i === 0 ? "first" : ""} ${it.danger ? "danger" : ""}" data-mi="${i}" ${it.disabled ? "disabled" : ""}>${esc(it.label)}${tgt(it)}${it.sub ? " ▸" : ""}</button>`).join("")}
    </div>`;
  }

  /* target: an item name shown after each option, as in "Open Camera". */
  function openMenu(title, items, x, y, target) {
    UI.menu = { title, items, x, y, target };
    renderLayer();
  }
  function closeMenu() {
    UI.menu = null;
    renderLayer();
  }

  function sheet(kind, data = {}) {
    UI.menu = null;
    UI.sheet = { kind, ...data };
    renderLayer();
  }
  function closeSheet() {
    UI.sheet = null;
    renderLayer();
  }

  function renderSheet() {
    const s = UI.sheet;
    let title = "", body = "";
    if (s.kind === "addapp") {
      title = "Add an app";
      const list = installed().filter((a) => !S.hidden.includes(a.id)).sort((a, b) => a.name.localeCompare(b.name));
      body = `<div class="pick-list">${list.map((a) => `<button type="button" class="pick" data-act="place-app:${a.id}">${imgTag(iconFor(a.id), "icon")}<span>${esc(a.name)}</span>${findApp(a.id) ? '<span class="sub">Already in inventory</span>' : ""}</button>`).join("")}</div>`;
    } else if (s.kind === "addmenu") {
      title = "Add to this slot";
      body = `<div class="pick-list">
        <button type="button" class="pick" data-act="sheet:addapp">${imgTag({ src: ICONS.tab_spellbook.src, pixel: true }, "icon")}<span>App</span></button>
        <button type="button" class="pick" data-act="sheet:widgets">${imgTag({ src: ICONS.hourglass.src, pixel: true }, "icon")}<span>Widget</span></button>
        <button type="button" class="pick" data-act="toast:Shortcuts come from apps. Long-press an app in the Spellbook to add one.">${imgTag({ src: ICONS.iron_key.src, pixel: true }, "icon")}<span>Shortcut</span></button>
        <button type="button" class="pick" data-act="sheet:newpouch">${imgTag({ src: ICONS.coin_purse.src, pixel: true }, "icon")}<span>Pouch (folder)</span></button></div>`;
    } else if (s.kind === "widgets") {
      title = "Add a widget";
      body = `<div class="pick-list">${Object.entries(WIDGETS).map(([k, w]) => `<button type="button" class="pick" data-act="place-widget:${k}"><span class="wsize" aria-hidden="true">${w.w}×${w.h}</span><span>${w.label}<span class="sub">From ${w.from} · ${w.w} by ${w.h} slots</span></span></button>`).join("")}</div>`;
    } else if (s.kind === "newpouch") {
      title = "New pouch";
      const sel = s.sel || [];
      body = `<label class="field"><span>Name</span><input id="pouchName" class="text" value="${esc(s.name || "Pouch")}" maxlength="16"></label>
        <p class="sub">Choose apps to put in it.</p><div class="pick-list">${installed().map((a) => `<button type="button" class="pick ${sel.includes(a.id) ? "on" : ""}" role="checkbox" aria-checked="${sel.includes(a.id)}" data-act="pouchsel:${a.id}">${imgTag(iconFor(a.id), "icon")}<span>${esc(a.name)}</span></button>`).join("")}</div>
        <div class="row sticky"><button type="button" class="btn gold" data-act="pouch-create" ${sel.length ? "" : "disabled"}>Make pouch (${sel.length})</button></div>`;
    } else if (s.kind === "pouch") {
      const it = S.pages[S.page][s.i];
      title = it.name;
      body = `<div class="pouch-open">${it.apps.filter((id) => !S.uninstalled.includes(id)).map((id) => `<button type="button" class="spell-app" data-act="launch:${id}">${imgTag(iconFor(id), "icon")}<span class="lbl">${esc(APP[id].name)}</span></button>`).join("")}</div>`;
    } else if (s.kind === "icon") {
      return renderIconPicker();
    } else if (s.kind === "examine") {
      const a = APP[s.app];
      title = `Examine: ${a.name}`;
      body = `<div class="examine">${imgTag(iconFor(a.id), "icon big")}<p class="flavor">“${esc(a.flavor)}”</p><p class="sub">Version 4.2 · 38 MB · Installed from Store</p></div>
        <div class="row"><button type="button" class="btn" data-act="toast:Opens Android's App info for ${esc(a.name)}">App info</button></div>`;
    } else if (s.kind === "uninstall") {
      const a = APP[s.app];
      title = `Uninstall ${a.name}?`;
      body = `<p>Android will ask you to confirm. ${esc(a.name)} and its data are removed from the phone.</p><div class="row"><button type="button" class="btn" data-act="closesheet">Cancel</button><button type="button" class="btn danger" data-act="do-uninstall:${a.id}">Uninstall</button></div>`;
    } else if (s.kind === "tab") {
      return renderTabSheet();
    } else if (s.kind === "tabmap") {
      title = "Customize tabs";
      const row = (bar) => `<div class="tabmap">${S.tabs[bar].map((t, i) => { const inf = tabInfo(t); return `<button type="button" class="tab mini-tab k-${inf.kind}" data-act="edittab:${bar}:${i}" aria-label="${bar} tab ${i + 1}: ${esc(inf.label)}">${inf.ic ? imgTag(inf.ic, inf.app ? "ticon-app" : "ticon") : ""}</button>`; }).join("")}</div>`;
      body = `<p class="sub">Top bar</p>${row("top")}<p class="sub">Bottom bar</p>${row("bottom")}<p class="sub">Tip: long-press any tab on the home screen to change it.</p>
        <div class="row"><button type="button" class="btn" data-act="resettabs">Reset to default</button></div>`;
    } else if (s.kind === "hidden") {
      title = "Hidden apps";
      body = `<p class="sub">Hidden apps don't show in the Spellbook or search.</p><div class="pick-list">${installed().map((a) => `<button type="button" class="pick ${S.hidden.includes(a.id) ? "on" : ""}" role="checkbox" aria-checked="${S.hidden.includes(a.id)}" data-act="hide:${a.id}">${imgTag(iconFor(a.id), "icon")}<span>${esc(a.name)}</span></button>`).join("")}</div>`;
    } else if (s.kind === "export") {
      title = "Export layout";
      const data = JSON.stringify({ format: "satchel-layout", version: 1, pages: S.pages, tabs: S.tabs, iconOverrides: S.overrides }, null, 1);
      body = `<p class="sub">On the phone this opens the system file picker. Here is what the file holds.</p><textarea class="export" readonly id="exportText" aria-label="Layout file">${esc(data)}</textarea>
        <div class="row"><button type="button" class="btn gold" data-act="copyexport">Copy</button></div>`;
    } else if (s.kind === "shade") {
      title = "Notifications";
      body = `<p class="sub">Opens the Android notification shade.</p><ul class="shade"><li><b>Messages</b> Ada: See you at the climbing wall?</li><li><b>Calendar</b> Lunch with Bram at 12:00</li><li><b>Fitness</b> 6,204 steps so far</li></ul>`;
    } else if (s.kind === "browse") {
      title = "Item icons";
      body = ICON_GROUPS.map(([g, l]) => `<h3 class="sgroup">${l}</h3><div class="icon-grid">${Object.entries(ICONS).filter(([, v]) => v.kind === "item" && v.group === g).map(([id, v]) => `<div class="icon-cell">${imgTag({ src: v.src, pixel: true }, "icon", v.label)}<span class="sub">${esc(v.label)}</span></div>`).join("")}</div>`).join("");
    } else if (s.kind === "sethome") {
      title = "Choose a Home app";
      body = `<p class="sub">This is Android's dialog, shown for the prototype.</p><div class="pick-list"><button type="button" class="pick on" data-act="onb-next"><span>Satchel</span></button><button type="button" class="pick" data-act="onb-next"><span>Current Home app</span></button></div>`;
    }
    return `<div class="scrim" data-act="closesheet"></div><div class="sheet" role="dialog" aria-modal="true" aria-label="${esc(title)}">
      <div class="sheet-head"><h2>${esc(title)}</h2><button type="button" class="x" data-act="closesheet" aria-label="Close">✕</button></div><div class="sheet-body">${body}</div></div>`;
  }

  function renderIconPicker() {
    const s = UI.sheet;
    const a = APP[s.app];
    const ch = s.choice;
    let preview;
    if (ch.mode === "item") preview = { src: ICONS[ch.icon].src, pixel: true };
    else if (ch.mode === "own") preview = { src: window.Sprites.ownIcon(a), pixel: false };
    else preview = { src: window.Sprites.retroIcon(a, document.documentElement), pixel: true };
    const suggested = Object.entries(ICONS).filter(([id, v]) => v.kind === "item" && (id === a.icon)).map(([id]) => id);
    const cell = (id) => `<button type="button" class="icon-cell pickable ${ch.mode === "item" && ch.icon === id ? "on" : ""}" data-act="pickicon:${id}" aria-pressed="${ch.mode === "item" && ch.icon === id}" aria-label="${esc(ICONS[id].label)}">${imgTag({ src: ICONS[id].src, pixel: true }, "icon")}</button>`;
    return `<div class="scrim" data-act="closesheet"></div><div class="sheet tall" role="dialog" aria-modal="true" aria-label="Change icon for ${esc(a.name)}">
      <div class="sheet-head"><h2>Change icon: ${esc(a.name)}</h2><button type="button" class="x" data-act="closesheet" aria-label="Close">✕</button></div>
      <div class="picker-top"><div class="preview-slot" aria-label="Preview">${imgTag(preview, "icon")}</div>
        <div class="seg vertical" role="radiogroup" aria-label="Icon source">
          <button type="button" role="radio" aria-checked="${ch.mode === "item"}" data-act="pickmode:item">Use item icon</button>
          <button type="button" role="radio" aria-checked="${ch.mode === "own"}" data-act="pickmode:own">Use app's own icon</button>
          <button type="button" role="radio" aria-checked="${ch.mode === "retro"}" data-act="pickmode:retro">Retro-ize app icon</button>
        </div></div>
      <div class="sheet-body">
        ${suggested.length ? `<h3 class="sgroup">Suggested for ${esc(a.name)}</h3><div class="icon-grid">${suggested.map(cell).join("")}</div>` : `<p class="sub">No suggestion for this app yet. Pick any item.</p>`}
        ${ICON_GROUPS.map(([g, l]) => `<h3 class="sgroup">${l}</h3><div class="icon-grid">${Object.entries(ICONS).filter(([, v]) => v.kind === "item" && v.group === g).map(([id]) => cell(id)).join("")}</div>`).join("")}
      </div>
      <div class="row sheet-foot"><button type="button" class="btn" data-act="closesheet">Cancel</button><button type="button" class="btn gold" data-act="applyicon">Apply</button></div></div>`;
  }

  function renderTabSheet() {
    const s = UI.sheet;
    const cur = S.tabs[s.bar][s.i];
    const isCur = (t, id) => cur.t === t && (id === undefined || cur.id === id);
    const opt = (t, id, label, ic) => `<button type="button" class="pick ${isCur(t, id) ? "on" : ""}" aria-pressed="${isCur(t, id)}" data-act="settab:${t}:${id || ""}">${ic ? imgTag(ic, "icon") : '<span class="icon"></span>'}<span>${esc(label)}</span></button>`;
    let list = "";
    if (s.mode === "panel") list = Object.entries(PANELS).map(([id, p]) => opt("panel", id, p.label + (p.hint ? ` · ${p.hint}` : ""), { src: ICONS[p.icon].src, pixel: true })).join("");
    else if (s.mode === "app") list = installed().sort((a, b) => a.name.localeCompare(b.name)).map((a) => opt("app", a.id, a.name, iconFor(a.id))).join("");
    else if (s.mode === "action") list = Object.entries(ACTIONS).map(([id, p]) => opt("action", id, p.label, { src: ICONS[p.icon].src, pixel: true })).join("");
    return `<div class="scrim" data-act="closesheet"></div><div class="sheet tall" role="dialog" aria-modal="true" aria-label="Customize tab">
      <div class="sheet-head"><h2>${s.bar === "top" ? "Top" : "Bottom"} tab ${s.i + 1}: ${esc(tabInfo(cur).label)}</h2><button type="button" class="x" data-act="closesheet" aria-label="Close">✕</button></div>
      <div class="seg" role="tablist" aria-label="Tab type">
        ${[["panel", "Panel"], ["app", "App"], ["action", "Action"]].map(([m, l]) => `<button type="button" role="tab" aria-selected="${s.mode === m}" data-act="tabmode:${m}">${l}</button>`).join("")}
        <button type="button" role="tab" aria-selected="${cur.t === "empty"}" data-act="settab:empty:">Empty</button>
      </div>
      <div class="sheet-body"><div class="pick-list">${list}</div></div></div>`;
  }

  // ------------------------------------------------------------- toast
  let toastTimer = 0;
  function toast(msg, undoSnap) {
    const el = $("#toast", screenEl);
    if (!el) return;
    UI.undo = undoSnap || null;
    el.innerHTML = `<span>${esc(msg)}</span>${undoSnap ? '<button type="button" data-act="undo">Undo</button>' : ""}`;
    el.classList.add("show");
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => el.classList.remove("show"), undoSnap ? 5000 : 2600);
  }

  // ------------------------------------------------------------- actions
  function launch(appId) {
    sfx("tap");
    UI.openApp = appId;
    UI.menu = null;
    UI.sheet = null;
    render();
  }
  function homePress() {
    UI.openApp = null;
    UI.menu = null;
    UI.sheet = null;
    UI.move = null;
    S.panel = "inventory";
    S.page = 0;
    if (S.view !== "home") S.view = "home";
    commit();
  }

  function activateTab(bar, i) {
    const t = S.tabs[bar][i];
    sfx("tab");
    if (t.t === "panel") {
      S.panel = t.id;
      if (t.id !== "spellbook") UI.search = "";
      UI.move = null;
      commit();
      if (t.id === "spellbook") { const s = $("#spellSearch", screenEl); if (s && UI.focusSearch) s.focus(); }
    } else if (t.t === "app") launch(t.id);
    else if (t.t === "action") doAction(t.id);
    else toast("Empty tab. Long-press it to choose what it does.");
  }

  function doAction(id) {
    if (id === "notifications") sheet("shade");
    else if (id === "quick_settings") toast("Opens Android quick settings");
    else if (id === "search") { S.panel = "spellbook"; UI.focusSearch = true; commit(); const s = $("#spellSearch", screenEl); if (s) s.focus(); UI.focusSearch = false; }
    else if (id === "wallpaper") toast("Opens the Android wallpaper picker");
    else if (id === "align_plaque") goCalibrate();
    else if (id === "labels") { S.settings.labels = S.settings.labels === "on" ? "off" : "on"; commit(); toast(`Labels ${S.settings.labels === "on" ? "on" : "off"}`); }
    else if (id === "lock_layout") { S.settings.lockLayout = !S.settings.lockLayout; commit(); toast(S.settings.lockLayout ? "Layout locked" : "Layout unlocked"); }
  }

  function goCalibrate() {
    UI.calib = { ...S.plaque };
    UI.menu = null;
    UI.sheet = null;
    UI.calibReturn = S.view === "onboarding" ? "onboarding" : "home";
    S.view = "calibrate";
    commit();
  }

  function placeApp(appId, index) {
    const snap = snapshot();
    const page = S.pages[S.page];
    let i = index;
    if (i === undefined || page[i] || occupancy(page)[i] !== -1) i = firstFree(page);
    if (i < 0) { toast("This page is full. Add a page in Options, or remove something first."); return; }
    page[i] = app(appId);
    S.panel = "inventory";
    closeSheet();
    commit();
    sfx("drop");
    toast(`Added ${APP[appId].name}`, snap);
  }

  function placeWidget(k, index) {
    const w = WIDGETS[k];
    const page = S.pages[S.page];
    let i = index;
    let moved = false;
    if (i === undefined || !fits(page, i, w.w, w.h)) {
      moved = i !== undefined;
      i = -1;
      for (let j = 0; j < 28; j++) if (fits(page, j, w.w, w.h)) { i = j; break; }
    }
    if (i < 0) { toast(`Not enough room. The ${w.label} widget needs ${w.w} by ${w.h} empty slots. Try another page.`); return; }
    const snap = snapshot();
    page[i] = { t: "widget", k, w: w.w, h: w.h };
    closeSheet();
    commit();
    sfx("drop");
    toast(moved ? `Placed in the first space with ${w.w} by ${w.h} free slots` : `Added ${w.label} widget`, snap);
  }

  function moveItem(from, to) {
    const page = S.pages[S.page];
    if (from === to) return;
    const a = page[from], b = page[to];
    const occ = occupancy(page);
    if (a.t === "widget") {
      page[from] = null;
      if (b || !fits(page, to, a.w, a.h)) { page[from] = a; toast(`No room there. The widget needs ${a.w} by ${a.h} empty slots.`); return; }
      page[to] = a;
    } else if (b && b.t === "pouch" && a.t === "app") {
      if (!b.apps.includes(a.id)) b.apps.push(a.id);
      page[from] = null;
      toast(`Put ${APP[a.id].name} in ${b.name}`);
    } else if (b && b.t === "widget") {
      toast("Can't swap with a widget. Move the widget first.");
      return;
    } else if (!b && occ[to] !== -1) {
      toast("That slot is under a widget.");
      return;
    } else {
      page[to] = a;
      page[from] = b || null;
    }
    sfx("drop");
    commit();
  }

  function removeItem(i) {
    const snap = snapshot();
    const it = S.pages[S.page][i];
    S.pages[S.page][i] = null;
    commit();
    sfx("remove");
    toast(`Removed ${itemName(it)} from your inventory`, snap);
  }

  function itemMenu(i, x, y) {
    const it = S.pages[S.page][i];
    const locked = S.settings.lockLayout;
    if (it.t === "app") {
      const a = APP[it.id];
      openMenu(a.name, [
        { label: "Open", fn: () => launch(a.id) },
        { label: "Move", fn: () => { UI.move = { from: i }; closeMenu(); render(); }, disabled: locked },
        { label: "Change icon", plain: true, fn: () => openIconPicker(a.id) },
        { label: "Examine", fn: () => sheet("examine", { app: a.id }) },
        { label: "Shortcuts", sub: true, plain: true, fn: () => openMenu(`${a.name} shortcuts`, shortcutsFor(a), x, y) },
        { label: "Remove", fn: () => { closeMenu(); removeItem(i); }, disabled: locked },
        { label: "Uninstall", danger: true, fn: () => sheet("uninstall", { app: a.id }) },
        { label: "Cancel", plain: true, fn: closeMenu },
      ], x, y, a.name);
    } else if (it.t === "widget") {
      openMenu(WIDGETS[it.k].label + " widget", [
        { label: "Move", fn: () => { UI.move = { from: i }; closeMenu(); render(); }, disabled: locked },
        { label: "Resize", fn: () => { closeMenu(); toast("Resize handles snap to whole slots. Coming in Phase 3."); } },
        { label: "Remove", fn: () => { closeMenu(); removeItem(i); }, disabled: locked },
        { label: "Cancel", fn: closeMenu },
      ], x, y);
    } else if (it.t === "pouch") {
      openMenu(it.name + " pouch", [
        { label: "Open", fn: () => sheet("pouch", { i }) },
        { label: "Move", fn: () => { UI.move = { from: i }; closeMenu(); render(); }, disabled: locked },
        { label: "Remove", fn: () => { closeMenu(); removeItem(i); }, disabled: locked },
        { label: "Cancel", fn: closeMenu },
      ], x, y);
    }
  }

  function shortcutsFor(a) {
    const map = { messages: ["New message", "Ada"], camera: ["Selfie", "Video"], maps: ["Home", "Work"], phone: ["New contact", "Bram"] };
    const list = map[a.id] || ["New window"];
    return list.map((l) => ({ label: l, fn: () => { closeMenu(); toast(`Opens ${a.name}: ${l}`); } })).concat([{ label: "Cancel", fn: closeMenu }]);
  }

  function emptyMenu(i, x, y) {
    if (S.settings.lockLayout) { toast("Layout is locked. Unlock it in Options › Layout."); return; }
    UI.addAt = i;
    openMenu(`Empty slot ${i + 1}`, [
      { label: "Add app", fn: () => sheet("addapp") },
      { label: "Add widget", fn: () => sheet("widgets") },
      { label: "Add shortcut", fn: () => { closeMenu(); toast("Shortcuts come from apps. Long-press an app in the Spellbook to add one."); } },
      { label: "Add pouch", fn: () => sheet("newpouch", { sel: [] }) },
      { label: "Cancel", fn: closeMenu },
    ], x, y);
  }

  function spellMenu(appId, x, y) {
    const a = APP[appId];
    openMenu(a.name, [
      { label: "Open", fn: () => launch(appId) },
      { label: "Add to inventory", plain: true, fn: () => { closeMenu(); placeApp(appId); } },
      { label: "Change icon", plain: true, fn: () => openIconPicker(appId) },
      { label: "Examine", fn: () => sheet("examine", { app: appId }) },
      { label: "Hide", fn: () => { closeMenu(); S.hidden.push(appId); commit(); toast(`${a.name} hidden. Find it in Options › Hidden apps.`); } },
      { label: "Cancel", plain: true, fn: closeMenu },
    ], x, y, a.name);
  }

  function openIconPicker(appId) {
    const a = APP[appId];
    const cur = iconFor(appId);
    const choice = cur.kind === "item" ? { mode: "item", icon: cur.id } : cur.kind === "retro" ? { mode: "retro" } : { mode: a.icon ? "item" : "own", icon: a.icon || "potion_red" };
    if (choice.mode === "item" && !choice.icon) choice.icon = "potion_red";
    sheet("icon", { app: appId, choice });
  }

  function openTabSheet(bar, i) {
    const t = S.tabs[bar][i];
    sheet("tab", { bar, i, mode: t.t === "empty" ? "panel" : t.t });
  }

  // ------------------------------------------------------------- unlock
  function unlock() {
    sfx("gate");
    const go = () => { UI.opening = false; S.view = "home"; S.panel = "inventory"; S.page = 0; commit(); };
    if (S.settings.unlockAnim && !reducedMotion()) {
      UI.opening = true;
      const g = $(".gate", screenEl);
      if (g) g.classList.add("opening");
      setTimeout(go, 450);
    } else go();
  }

  // ------------------------------------------------------------- pointer input
  let press = null;
  const LONG_MS = 450;

  function targetInfo(el) {
    const [kind, a, b] = el.dataset.press.split(":");
    return { kind, a, b };
  }

  screenEl.addEventListener("pointerdown", (e) => {
    if (e.button !== 0) return;
    const plq = e.target.closest(".plaque.draggable");
    if (plq) { startPlaqueDrag(e, plq); return; }
    const t = e.target.closest("[data-press]");
    if (!t || UI.sheet) return;
    press = { el: t, x: e.clientX, y: e.clientY, id: e.pointerId, moved: false, long: false, dx: 0, dy: 0 };
    press.timer = setTimeout(() => {
      if (!press) return;
      press.long = true;
      onLong(press.el, press.x, press.y);
    }, LONG_MS);
  });

  window.addEventListener("pointermove", (e) => {
    if (!press || e.pointerId !== press.id) return;
    press.dx = e.clientX - press.x;
    press.dy = e.clientY - press.y;
    const d = Math.hypot(press.dx, press.dy);
    if (!press.long && d > 10) { clearTimeout(press.timer); press.moved = true; }
    if (press.long && !UI.drag && d > 12) startDrag(press.el, e);
    if (UI.drag) moveDrag(e);
  });

  window.addEventListener("pointerup", (e) => {
    if (!press || e.pointerId !== press.id) return;
    clearTimeout(press.timer);
    const p = press;
    press = null;
    if (UI.drag) { endDrag(e); return; }
    if (p.long) return;
    if (!p.moved) { onTap(p.el); return; }
    // swipe
    if (Math.abs(p.dx) > 50 && Math.abs(p.dx) > Math.abs(p.dy) && S.panel === "inventory") {
      const np = S.page + (p.dx < 0 ? 1 : -1);
      if (np >= 0 && np < S.pages.length) { S.page = np; commit(); }
    } else if (p.dy < -60 && Math.abs(p.dy) > Math.abs(p.dx) && S.panel === "inventory") {
      if (S.settings.swipeUp === "spellbook") { S.panel = "spellbook"; commit(); }
      else if (S.settings.swipeUp === "search") doAction("search");
    } else if (p.dy > 60 && Math.abs(p.dy) > Math.abs(p.dx) && S.panel === "inventory") {
      sheet("shade");
    }
  });
  window.addEventListener("pointercancel", () => { if (press) clearTimeout(press.timer); press = null; if (UI.drag) cancelDrag(); });
  screenEl.addEventListener("contextmenu", (e) => { if (e.target.closest("[data-press], .plaque")) e.preventDefault(); });

  function onTap(el) {
    const { kind, a, b } = targetInfo(el);
    if (kind === "slot") {
      const i = +a;
      const it = S.pages[S.page][i];
      if (UI.move) {
        const from = UI.move.from;
        UI.move = null;
        moveItem(from, i);
        render();
        return;
      }
      if (!it) { toast("Long-press an empty slot to add something."); return; }
      if (it.t === "app") launch(it.id);
      else if (it.t === "pouch") sheet("pouch", { i });
      else if (it.t === "widget") toast(`${WIDGETS[it.k].label} widget. Long-press to move or remove it.`);
    } else if (kind === "tab") activateTab(a, +b);
    else if (kind === "sapp") launch(a);
  }

  function onLong(el, x, y) {
    if (navigator.vibrate && S.settings.haptics) { try { navigator.vibrate(10); } catch (e) { /* ignore */ } }
    const { kind, a, b } = targetInfo(el);
    if (kind === "slot") {
      const i = +a;
      const it = S.pages[S.page][i];
      if (!it) emptyMenu(i, x, y);
      else itemMenu(i, x, y);
    } else if (kind === "tab") openTabSheet(a, +b);
    else if (kind === "sapp") spellMenu(a, x, y);
  }

  // ---- drag & drop
  function startDrag(el, e) {
    const { kind, a } = targetInfo(el);
    if (S.settings.lockLayout) return;
    let dragItem = null;
    if (kind === "slot") {
      const it = S.pages[S.page][+a];
      if (!it) return;
      dragItem = { from: +a, it };
    } else if (kind === "sapp") dragItem = { fromSpell: a, it: app(a) };
    else return;
    closeMenu();
    const src = el.querySelector("img");
    const ghost = document.createElement("div");
    ghost.className = "ghost";
    if (src) ghost.appendChild(src.cloneNode());
    screenEl.appendChild(ghost);
    UI.drag = { ...dragItem, ghost, over: null };
    if (dragItem.fromSpell) { S.panel = "inventory"; render(); screenEl.appendChild(ghost); }
    else { el.classList.add("dragging"); $(".tray", screenEl).innerHTML = renderTray(); }
    moveDrag(e);
  }
  function moveDrag(e) {
    const d = UI.drag;
    const r = screenEl.getBoundingClientRect();
    d.ghost.style.left = e.clientX - r.left + "px";
    d.ghost.style.top = e.clientY - r.top + "px";
    const under = document.elementFromPoint(e.clientX, e.clientY);
    const tgt = under && (under.closest("[data-press^='slot:'], [data-press^='tab:'], [data-drop]"));
    if (d.over && d.over !== tgt) d.over.classList.remove("over");
    if (tgt) tgt.classList.add("over");
    d.over = tgt;
  }
  function endDrag() {
    const d = UI.drag;
    UI.drag = null;
    d.ghost.remove();
    const tgt = d.over;
    if (!tgt) { render(); return; }
    const snap = snapshot();
    if (tgt.dataset.drop === "remove") {
      if (d.from !== undefined) { removeItem(d.from); return; }
      render();
      return;
    }
    const { kind, a, b } = targetInfo(tgt);
    if (kind === "slot") {
      const to = +a;
      if (d.fromSpell) { const page = S.pages[S.page]; if (page[to] || occupancy(page)[to] !== -1) { toast("That slot is taken. Drop on an empty slot."); render(); return; } placeApp(d.fromSpell, to); return; }
      moveItem(d.from, to);
      render();
    } else if (kind === "tab" && d.it.t === "app") {
      S.tabs[a][+b] = { t: "app", id: d.it.id };
      commit();
      sfx("drop");
      toast(`${APP[d.it.id].name} is now on ${a} tab ${+b + 1}`, snap);
    } else render();
  }
  function cancelDrag() {
    if (!UI.drag) return;
    UI.drag.ghost.remove();
    UI.drag = null;
    render();
  }

  // ---- plaque dragging in calibration
  function startPlaqueDrag(e, el) {
    e.preventDefault();
    const r = screenEl.getBoundingClientRect();
    const start = { x: e.clientX, y: e.clientY, cx: UI.calib.x, cy: UI.calib.y };
    el.setPointerCapture(e.pointerId);
    const mv = (ev) => {
      UI.calib.x = clamp(start.cx + (ev.clientX - start.x) / r.width, 0.2, 0.8);
      UI.calib.y = clamp(start.cy + (ev.clientY - start.y) / r.height, 0.45, 0.97);
      positionPlaque();
    };
    const up = () => { el.removeEventListener("pointermove", mv); el.removeEventListener("pointerup", up); updateCalibRead(); };
    el.addEventListener("pointermove", mv);
    el.addEventListener("pointerup", up);
  }
  const clamp = (v, a, b) => Math.max(a, Math.min(b, v));
  function positionPlaque() {
    const el = $("#plaque", screenEl);
    if (!el) return;
    el.style.left = `calc(${UI.calib.x * 100}% - ${PANEL.ax} * var(--gate-k))`;
    el.style.top = `calc(${UI.calib.y * 100}% - ${PANEL.ay} * var(--gate-k))`;
    el.setAttribute("aria-valuetext", calibText());
    updateCalibRead(true);
  }
  function updateCalibRead(quiet) {
    const el = $(".calib-read", screenEl);
    if (!el) return;
    const d = calibDist();
    const ok = d !== null && d <= 4;
    el.classList.toggle("ok", ok);
    el.innerHTML = `<span aria-hidden="true">${d === null ? "•" : ok ? "✓" : "↕"}</span> ${calibText()}`;
    if (quiet) el.setAttribute("aria-live", "off"); else el.setAttribute("aria-live", "polite");
  }
  function nudge(dx, dy) {
    const r = screenEl.getBoundingClientRect();
    UI.calib.x = clamp(UI.calib.x + dx / r.width, 0.2, 0.8);
    UI.calib.y = clamp(UI.calib.y + dy / r.height, 0.45, 0.97);
    positionPlaque();
    updateCalibRead();
  }

  // ------------------------------------------------------------- clicks (buttons with data-act etc.)
  screenEl.addEventListener("click", (e) => {
    const mi = e.target.closest("[data-mi]");
    if (mi && UI.menu) { UI.menu.items[+mi.dataset.mi].fn(); return; }
    const setEl = e.target.closest("[data-set]");
    if (setEl) {
      const [k, v] = setEl.dataset.set.split("=");
      S.settings[k] = v;
      if (k === "iconStyle") { /* overrides still win */ }
      commit();
      return;
    }
    const tog = e.target.closest("[data-toggle]");
    if (tog) {
      const k = tog.dataset.toggle;
      const needsPerm = k === "badges" && !S.settings.badges && !S.perm.notif;
      if (needsPerm) S.perm.notif = true;
      S.settings[k] = !S.settings[k];
      commit();
      if (needsPerm) toast("Notification access allowed (prototype). On the phone, Android asks first.");
      return;
    }
    const act = e.target.closest("[data-act]");
    if (!act) return;
    handleAct(act.dataset.act, act, e);
  });

  function handleAct(act, el) {
    const [cmd, a, b] = act.split(":");
    switch (cmd) {
      case "homepress": homePress(); break;
      case "closemenu": closeMenu(); break;
      case "closesheet": closeSheet(); break;
      case "cancelmove": UI.move = null; render(); break;
      case "page": S.page = +a; commit(); break;
      case "toast": toast(act.slice(6)); break;
      case "undo": if (UI.undo) { const s = UI.undo; UI.undo = null; restore(s); toast("Undone"); } break;
      case "sheet": sheet(a, a === "newpouch" ? { sel: [] } : {}); break;
      case "place-app": placeApp(a, UI.addAt); UI.addAt = undefined; break;
      case "place-widget": placeWidget(a, UI.addAt); UI.addAt = undefined; break;
      case "launch": launch(a); break;
      case "pouchsel": {
        const s = UI.sheet; s.name = ($("#pouchName", screenEl) || {}).value || s.name;
        s.sel = s.sel.includes(a) ? s.sel.filter((x) => x !== a) : s.sel.concat(a);
        renderLayer(); break;
      }
      case "pouch-create": {
        const s = UI.sheet; const name = (($("#pouchName", screenEl) || {}).value || "Pouch").trim() || "Pouch";
        const page = S.pages[S.page]; let i = UI.addAt;
        if (i === undefined || page[i] || occupancy(page)[i] !== -1) i = firstFree(page);
        if (i < 0) { toast("This page is full."); break; }
        page[i] = { t: "pouch", name, apps: s.sel }; UI.addAt = undefined; closeSheet(); commit(); toast(`Made the ${name} pouch`); break;
      }
      case "pickicon": UI.sheet.choice = { mode: "item", icon: a }; UI.sheet.keepFocus = true; renderLayer(); focusSel(`[data-act="pickicon:${a}"]`); break;
      case "pickmode": UI.sheet.choice = { ...UI.sheet.choice, mode: a, icon: UI.sheet.choice.icon || APP[UI.sheet.app].icon || "potion_red" }; UI.sheet.keepFocus = true; renderLayer(); focusSel(`[data-act="pickmode:${a}"]`); break;
      case "applyicon": {
        const s = UI.sheet; const snap = snapshot();
        S.overrides[s.app] = s.choice.mode === "item" ? { mode: "item", icon: s.choice.icon } : { mode: s.choice.mode };
        closeSheet(); commit(); toast(`Changed the icon for ${APP[s.app].name}`, snap); break;
      }
      case "do-uninstall": { const snap = snapshot(); S.uninstalled.push(a); closeSheet(); commit(); toast(`${APP[a].name} uninstalled`, snap); break; }
      case "tabmode": UI.sheet.mode = a; UI.sheet.keepFocus = true; renderLayer(); focusSel(`[data-act="tabmode:${a}"]`); break;
      case "settab": {
        const s = UI.sheet; const snap = snapshot();
        S.tabs[s.bar][s.i] = a === "empty" ? { t: "empty" } : { t: a, id: b };
        if (a === "panel" && S.panel !== b && !Object.values(S.tabs).flat().some((t) => t.t === "panel" && t.id === S.panel)) S.panel = "inventory";
        const back = s.fromMap; closeSheet(); commit(); toast(`${s.bar === "top" ? "Top" : "Bottom"} tab ${s.i + 1} set to ${tabInfo(S.tabs[s.bar][s.i]).label}`, snap);
        if (back) sheet("tabmap"); break;
      }
      case "edittab": { const t = S.tabs[a][+b]; sheet("tab", { bar: a, i: +b, mode: t.t === "empty" ? "panel" : t.t, fromMap: true }); break; }
      case "tabmap": sheet("tabmap"); break;
      case "resettabs": { const snap = snapshot(); S.tabs = defaultTabs(); closeSheet(); commit(); toast("Tabs reset", snap); break; }
      case "addpage": S.pages.push(emptyPage()); commit(); toast(`Added page ${S.pages.length}`); break;
      case "removepage": if (S.pages.length > 1) { const snap = snapshot(); S.pages.pop(); S.page = Math.min(S.page, S.pages.length - 1); commit(); toast("Removed the last page", snap); } break;
      case "browseicons": sheet("browse"); break;
      case "hiddenapps": sheet("hidden"); break;
      case "hide": S.hidden = S.hidden.includes(a) ? S.hidden.filter((x) => x !== a) : S.hidden.concat(a); save(); UI.sheet.keepFocus = true; renderLayer(); focusSel(`[data-act="hide:${a}"]`); render(); break;
      case "export": sheet("export"); break;
      case "copyexport": { const t = $("#exportText", screenEl); copyText(t); break; }
      case "golock": UI.openApp = null; S.view = "lock"; commit(); break;
      case "gocalibrate": goCalibrate(); break;
      case "goonboarding": S.view = "onboarding"; UI.onboardStep = 0; commit(); break;
      case "perm": S.perm[a] = true; commit(); toast(a === "notif" ? "Notification access allowed (prototype)" : "Contacts allowed (prototype)"); break;
      case "notnow": toast("No problem. You can allow it later in Options."); break;
      case "unlock": unlock(); break;
      case "nudge": nudge(+a, +b); break;
      case "snap": { const s = sensorPos(); if (s) { UI.calib = { x: s.x, y: s.y }; positionPlaque(); updateCalibRead(); } break; }
      case "calib-cancel": UI.calib = null; S.view = UI.calibReturn === "onboarding" ? "onboarding" : "home"; commit(); break;
      case "calib-test": S.plaque = { ...UI.calib }; UI.calib = null; S.view = "lock"; commit(); toast("Saved. On your phone: lock it and check the plaque sits under the fingerprint icon."); break;
      case "calib-save": {
        const d = calibDist();
        S.plaque = { ...UI.calib }; UI.calib = null; UI.lastCalib = { dist: d, at: Date.now() };
        S.view = UI.calibReturn === "onboarding" ? "onboarding" : "home";
        if (UI.calibReturn === "onboarding") UI.onboardStep = 4;
        commit(); toast(d !== null && d > 4 ? `Saved. The plaque is ${d} dp from the sensor.` : "Saved. Play Now is lined up."); break;
      }
      case "onb-next": UI.onboardStep = Math.min(4, UI.onboardStep + 1); UI.sheet = null; render(); break;
      case "onb-home": sheet("sethome"); break;
      case "onb-preset": { const keep = { settings: S.settings, perm: S.perm, plaque: S.plaque, device: S.device }; S = Object.assign(defaultState(a), keep, { view: "onboarding" }); UI.onboardStep = 3; commit(); break; }
      case "onb-gate": UI.onboardStep = 3; goCalibrate(); break;
      case "onb-done": S.onboarded = true; S.view = "home"; S.panel = "inventory"; S.page = 0; UI.onboardStep = 0; commit(); break;
      default: break;
    }
  }

  function focusSel(sel) {
    const el = $(sel, screenEl);
    if (el) el.focus({ preventScroll: true });
  }

  function copyText(t) {
    if (!t) return;
    const fallback = () => { t.focus(); t.select(); toast("Selected. Press Ctrl+C to copy."); };
    try {
      navigator.clipboard.writeText(t.value).then(() => toast("Copied"), fallback);
    } catch (e) { fallback(); }
  }

  // inputs
  screenEl.addEventListener("input", (e) => {
    if (e.target.id === "spellSearch") {
      UI.search = e.target.value;
      const body = $(".spellgrid", screenEl);
      const pos = e.target.selectionStart;
      const html = renderSpellbook();
      const tmp = document.createElement("div");
      tmp.innerHTML = html;
      body.replaceWith($(".spellgrid", tmp));
      e.target.setSelectionRange(pos, pos);
    } else if (e.target.id === "gateTitle") {
      S.settings.gateTitle = e.target.value;
      save();
    }
  });
  screenEl.addEventListener("change", (e) => {
    if (e.target.id === "presetSel") {
      S.device.preset = e.target.value;
      if (!PRESETS[S.device.preset].sensor) UI.calib = { x: 0.5, y: 0.78 };
      commit();
    }
  });

  // keyboard
  screenEl.addEventListener("keydown", (e) => {
    if (UI.menu) {
      const items = $$(".menu [role=menuitem]:not([disabled])", screenEl);
      const idx = items.indexOf(document.activeElement);
      if (e.key === "ArrowDown") { e.preventDefault(); items[(idx + 1) % items.length].focus(); return; }
      if (e.key === "ArrowUp") { e.preventDefault(); items[(idx - 1 + items.length) % items.length].focus(); return; }
      if (e.key === "Escape") { e.preventDefault(); closeMenu(); return; }
    }
    if (UI.sheet && e.key === "Escape") { e.preventDefault(); closeSheet(); return; }
    if (UI.move && e.key === "Escape") { UI.move = null; render(); return; }
    if (e.target.id === "plaque" && S.view === "calibrate") {
      const step = e.shiftKey ? 8 : 1;
      const m = { ArrowUp: [0, -step], ArrowDown: [0, step], ArrowLeft: [-step, 0], ArrowRight: [step, 0] }[e.key];
      if (m) { e.preventDefault(); nudge(m[0], m[1]); }
      return;
    }
    if (e.target.matches(".plaque[data-act]") && (e.key === "Enter" || e.key === " ")) { e.preventDefault(); handleAct("onb-next"); return; }
    const t = e.target.closest("[data-press]");
    if (!t || e.target !== t) return;
    if (e.key === "Enter" || e.key === " ") { e.preventDefault(); onTap(t); }
    else if (e.key === "ContextMenu" || (e.key === "F10" && e.shiftKey) || e.key === "m" || e.key === "M") {
      e.preventDefault();
      const r = t.getBoundingClientRect();
      onLong(t, r.left + r.width / 2, r.top + r.height / 2);
    }
  });
  // buttons with data-press handle Enter/Space themselves; stop the native click for keyboard
  screenEl.addEventListener("click", (e) => { if (e.detail === 0 && e.target.closest("[data-press]")) e.stopImmediatePropagation(); }, true);

  // ------------------------------------------------------------- prototype chrome
  $$("[data-go]").forEach((b) => b.addEventListener("click", () => go(b.dataset.go)));
  function go(where) {
    UI.menu = null; UI.sheet = null; UI.move = null; UI.openApp = null;
    if (where === "lock") S.view = "lock";
    else if (where === "home") { S.view = "home"; S.panel = "inventory"; }
    else if (where === "onboarding") { S.view = "onboarding"; UI.onboardStep = 0; }
    else if (where === "calibrate") { goCalibrate(); return; }
    else if (where === "settings") { S.view = "home"; S.panel = "options"; }
    commit();
    closeProto();
  }
  $("#resetAll").addEventListener("click", () => { S = defaultState(); UI.menu = UI.sheet = UI.move = UI.openApp = null; commit(); toast("Prototype reset"); });
  const protoBtn = $("#protoToggle");
  function closeProto() { document.body.classList.remove("proto-open"); protoBtn.setAttribute("aria-expanded", "false"); }
  protoBtn.addEventListener("click", () => {
    const open = document.body.classList.toggle("proto-open");
    protoBtn.setAttribute("aria-expanded", String(open));
  });

  let rz = 0;
  window.addEventListener("resize", () => { clearTimeout(rz); rz = setTimeout(() => { spriteFrame = null; render(); }, 120); });
  document.addEventListener("visibilitychange", () => { if (gateCtl) { if (document.hidden) gateCtl.stop(); else gateCtl.start(); } });
  setInterval(() => { if (!UI.sheet && !UI.menu && !UI.drag && !press && S.view !== "calibrate" && !(document.activeElement && document.activeElement.tagName === "INPUT")) { const clk = $(".w-clock .big, .sysclock .t", screenEl); if (clk) { const t = new Date().toLocaleTimeString([], { hour: "numeric", minute: "2-digit" }).replace(/\s?[AP]M/i, ""); if (clk.textContent !== t) render(); } } }, 15000);

  // ------------------------------------------------------------- API for test mode
  window.Proto = {
    get state() { return S; },
    get ui() { return UI; },
    setState(next) { S = next; UI.menu = UI.sheet = UI.move = UI.openApp = UI.calib = null; commit(); },
    defaultState, emptyPage, app, defaultTabs, APP,
    onChange(fn) { listeners.push(fn); },
    calibDist,
    toast: (m) => toast(m),
  };

  if (document.fonts && document.fonts.ready) document.fonts.ready.then(() => render());
  render();
})();
