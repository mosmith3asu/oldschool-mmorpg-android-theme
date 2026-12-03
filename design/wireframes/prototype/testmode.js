/* Moderator panel for usability round 1 (docs/VALIDATION.md §4, docs/research/usability-test-script.md).
   Each task resets the prototype to a known start state, times the attempt,
   detects success from the prototype state, then asks the Single Ease Question. */
(function () {
  "use strict";
  const P = window.Proto;
  const host = document.getElementById("testmode");
  const KEY = "satchel-proto-results-v1";

  const TASKS = [
    {
      id: "T1", target: 30, text: "Add the Camera app to an empty slot in your inventory.",
      setup(s) { strip(s, "camera"); s.tabs.bottom = s.tabs.bottom.map((t) => (t.t === "app" && t.id === "camera" ? { t: "empty" } : t)); },
      done: (s) => s.pages.some((p) => p.some((it) => it && it.t === "app" && it.id === "camera")),
    },
    {
      id: "T2", target: 45, text: "Give Contacts the “Companions banner” item icon.",
      setup(s) { strip(s, "contacts"); s.pages[0][20] = P.app("contacts"); s.overrides.contacts = { mode: "own" }; },
      done: (s) => s.overrides.contacts && s.overrides.contacts.mode === "item" && s.overrides.contacts.icon === "companions_banner",
    },
    {
      id: "T3", target: 60, text: "Change one of the bottom tabs so it opens the Music panel.",
      setup(s) { s.tabs.bottom[6] = { t: "app", id: "gallery" }; },
      done: (s) => s.tabs.bottom.some((t) => t.t === "panel" && t.id === "music"),
    },
    {
      id: "T4", target: 60, text: "Add a clock widget that is 4 slots wide and 2 tall.",
      setup(s) { s.pages[0][4] = null; },
      done: (s) => s.pages.some((p) => p.some((it) => it && it.t === "widget" && it.k === "clock" && it.w === 4 && it.h === 2)),
    },
    {
      id: "T5", target: 30, text: "Turn off the sound effects and the lock-screen flames.",
      setup(s) { s.settings.sounds = true; s.settings.flames = "on"; },
      done: (s) => !s.settings.sounds && s.settings.flames === "off",
    },
    {
      id: "T6", target: 90, text: "Line up the Play Now plaque with the fingerprint icon on the lock screen.",
      setup(s) { s.plaque = { x: 0.42, y: 0.7 }; s.device.preset = "udfps_low"; },
      done: (s, ui, run) => ui.lastCalib && ui.lastCalib.at >= run.start && ui.lastCalib.dist !== null && ui.lastCalib.dist <= 4,
    },
  ];

  function strip(s, id) {
    s.pages.forEach((p, pi) => p.forEach((it, i) => { if (it && it.t === "app" && it.id === id) s.pages[pi][i] = null; }));
    s.pages.forEach((p) => p.forEach((it) => { if (it && it.t === "pouch") it.apps = it.apps.filter((x) => x !== id); }));
  }

  let results = [];
  try { results = JSON.parse(localStorage.getItem(KEY) || "[]"); } catch (e) { results = []; }
  const saveResults = () => { try { localStorage.setItem(KEY, JSON.stringify(results)); } catch (e) { /* blocked */ } };
  let run = null; // { task, start, end, ok, seq }
  let participant = "P1";
  let tick = 0;

  function start(task) {
    const s = P.defaultState("classic");
    s.view = "home";
    s.onboarded = true;
    task.setup(s);
    P.setState(s);
    run = { task, start: Date.now(), end: null, ok: null, seq: null };
    clearInterval(tick);
    tick = setInterval(paint, 250);
    paint();
    document.body.classList.remove("proto-open");
  }

  function finish(ok) {
    if (!run || run.end) return;
    run.end = Date.now();
    run.ok = ok;
    clearInterval(tick);
    paint();
  }

  function rate(n) {
    if (!run) return;
    run.seq = n;
    const secs = Math.round((run.end - run.start) / 100) / 10;
    results.push({ participant, task: run.task.id, success: run.ok, seconds: secs, target: run.task.target, withinTarget: run.ok && secs <= run.task.target, seq: n, at: new Date().toISOString() });
    saveResults();
    run = null;
    paint();
  }

  P.onChange((s) => {
    if (run && !run.end && run.task.done(s, P.ui, run)) finish(true);
  });

  function csv() {
    const head = "participant,task,success,seconds,target,within_target,seq,at";
    return [head].concat(results.map((r) => [r.participant, r.task, r.success, r.seconds, r.target, r.withinTarget, r.seq, r.at].join(","))).join("\n");
  }

  function paint() {
    const live = run ? (() => {
      const secs = ((run.end || Date.now()) - run.start) / 1000;
      if (!run.end) {
        return `<div class="tm-live" role="status"><h3>${run.task.id} running</h3><p class="tm-text">${run.task.text}</p>
          <div class="timer">${secs.toFixed(1)} s <span class="tm-meta">target ${run.task.target} s</span></div>
          <div class="chips"><button type="button" data-tm="giveup">Participant gave up</button><button type="button" data-tm="success">Mark success</button></div></div>`;
      }
      return `<div class="tm-live" role="status"><h3>${run.task.id} ${run.ok ? "done" : "not completed"} · ${secs.toFixed(1)} s</h3>
        <p class="tm-text">Ask: “Overall, how easy or difficult was this task?” 1 = very difficult, 7 = very easy.</p>
        <div class="seq" role="group" aria-label="Single Ease Question">${[1, 2, 3, 4, 5, 6, 7].map((n) => `<button type="button" data-tm="seq:${n}">${n}</button>`).join("")}</div></div>`;
    })() : "";
    const last = (id) => [...results].reverse().find((r) => r.task === id && r.participant === participant);
    host.innerHTML = `
      <label class="small" for="tmP">Participant</label>
      <select id="tmP" class="tbtn">${["P1", "P2", "P3", "P4", "P5", "Pilot"].map((p) => `<option ${p === participant ? "selected" : ""}>${p}</option>`).join("")}</select>
      <div class="tm-tasks" style="margin-top:8px">${TASKS.map((t) => {
        const r = last(t.id);
        return `<div class="tm-task ${run && run.task === t ? "active" : ""}"><span class="tm-id">${t.id}</span><span class="tm-text">${t.text}<br><span class="tm-meta">Target under ${t.target} s${r ? ` · last: <span class="tm-res ${r.withinTarget ? "pass" : "fail"}">${r.success ? r.seconds + " s" : "gave up"}${r.seq ? ", SEQ " + r.seq : ""}</span>` : ""}</span></span>
          <button type="button" class="tbtn" data-tm="start:${t.id}" ${run && !run.end ? "disabled" : ""}>Start</button></div>`;
      }).join("")}</div>
      ${live}
      ${results.length ? `<div class="tm-table-wrap"><table class="tm-table"><thead><tr><th>Who</th><th>Task</th><th>Result</th><th>Time</th><th>SEQ</th></tr></thead><tbody>
        ${results.slice(-12).reverse().map((r) => `<tr><td>${r.participant}</td><td>${r.task}</td><td class="tm-res ${r.withinTarget ? "pass" : "fail"}">${r.success ? (r.withinTarget ? "Pass" : "Slow") : "Gave up"}</td><td>${r.seconds} s</td><td>${r.seq ?? ""}</td></tr>`).join("")}
        </tbody></table></div>
        <textarea class="tm-csv" readonly aria-label="Results as CSV" id="tmCsv">${csv()}</textarea>
        <div class="chips" style="margin-top:6px"><button type="button" data-tm="copy">Copy results (CSV)</button><button type="button" data-tm="clear">Clear results</button></div>` : ""}`;
  }

  host.addEventListener("click", (e) => {
    const b = e.target.closest("[data-tm]");
    if (!b) return;
    const [cmd, arg] = b.dataset.tm.split(":");
    if (cmd === "start") start(TASKS.find((t) => t.id === arg));
    else if (cmd === "giveup") finish(false);
    else if (cmd === "success") finish(true);
    else if (cmd === "seq") rate(+arg);
    else if (cmd === "copy") {
      const t = document.getElementById("tmCsv");
      const fb = () => { t.focus(); t.select(); };
      try { navigator.clipboard.writeText(t.value).then(() => { b.textContent = "Copied"; }, fb); } catch (err) { fb(); }
    } else if (cmd === "clear") { results = []; saveResults(); paint(); }
  });
  host.addEventListener("change", (e) => { if (e.target.id === "tmP") { participant = e.target.value; paint(); } });

  paint();
})();
