import {
  accelerations, buildSnapshot, cloneState, measure, preset, step,
  validateConfig, validateState
} from "./gravity-engine.mjs";
import { evaluateSimulation } from "./decision-engine.mjs";

const $ = (id) => document.getElementById(id);
const COLORS = ["#73ddea", "#b6a2ff", "#ffbd79", "#8be0ad", "#ff8ba6", "#90a9ff", "#f0e78a"];
let scenarioKey = "binary";
let scenarioMeta = preset(scenarioKey);
let customScenario = null;
let config = { ...scenarioMeta.config };
let initialState = cloneState(scenarioMeta.state);
let state = cloneState(initialState);
let initialEnergy = measure(state, config).total;
let running = false;
let selectedId = state.bodies[0].id;
let speed = 8;
let zoom = 1;
let stepCounter = 0;
let trails = new Map();
let driftHistory = [];
let lastDecisionStatus = "";
let events = [];
const canvas = $("universe");
const ctx = canvas.getContext("2d");
const energyCanvas = $("energy-chart");
const energyCtx = energyCanvas.getContext("2d");

function number(id) {
  const value = Number($(id).value);
  if (!Number.isFinite(value)) throw new TypeError("Ungültige Zahl: " + id);
  return value;
}
function fmt(value, digits = 6) {
  if (!Number.isFinite(value)) return "—";
  if (Math.abs(value) !== 0 && (Math.abs(value) >= 1e6 || Math.abs(value) < 1e-5)) return value.toExponential(3);
  return value.toFixed(digits);
}
function getConfigFromInputs() {
  const next = { G: number("g"), softening: number("softening"), dt: number("dt") };
  validateConfig(next);
  return next;
}
function log(message, level = "info") {
  events.unshift({ time: state.time, message, level });
  events = events.slice(0, 40);
  $("event-log").innerHTML = "";
  for (const item of events) {
    const row = document.createElement("div");
    row.className = "event";
    const time = document.createElement("time");
    time.textContent = "t=" + fmt(item.time, 4);
    const text = document.createElement("span");
    text.textContent = item.message;
    if (item.level === "warn") text.style.color = "#ffca7a";
    if (item.level === "error") text.style.color = "#ff9aa2";
    row.append(time, text);
    $("event-log").append(row);
  }
  $("log-count").textContent = events.length + " events";
}
function stop() {
  running = false;
  $("run").textContent = "▶ Start";
  $("run-state").textContent = "PAUSED";
  $("run-state").className = "pill status";
}
function start() {
  running = true;
  $("run").textContent = "Ⅱ Pause";
  $("run-state").textContent = "RUNNING";
  $("run-state").className = "pill status";
  log("Simulation fortgesetzt.");
}
function resetScenario({ preserveCurrentConfig = false } = {}) {
  stop();
  scenarioMeta = scenarioKey === "custom" ? structuredClone(customScenario) : preset(scenarioKey);
  if (!preserveCurrentConfig) config = { ...scenarioMeta.config };
  $("g").value = config.G;
  $("softening").value = config.softening;
  $("dt").value = config.dt;
  initialState = cloneState(scenarioMeta.state);
  state = cloneState(initialState);
  initialEnergy = measure(state, config).total;
  selectedId = state.bodies[0].id;
  stepCounter = 0;
  driftHistory = [];
  lastDecisionStatus = "";
  clearTrails();
  populateBodySelect();
  loadBodyEditor();
  $("scenario-title").textContent = scenarioMeta.title;
  $("scenario-note").textContent = scenarioMeta.note;
  log("Szenario geladen: " + scenarioMeta.title + ".");
  refresh();
}
function clearTrails() {
  trails = new Map(state.bodies.map((body) => [body.id, []]));
  stepCounter = 0;
}
function populateBodySelect() {
  const select = $("body-select");
  select.innerHTML = "";
  for (const body of state.bodies) {
    const option = document.createElement("option");
    option.value = body.id; option.textContent = body.id + " · m=" + body.mass;
    select.append(option);
  }
  if (!state.bodies.some((body) => body.id === selectedId)) selectedId = state.bodies[0].id;
  select.value = selectedId;
}
function loadBodyEditor() {
  const body = state.bodies.find((entry) => entry.id === selectedId) || state.bodies[0];
  if (!body) return;
  $("body-id").value = body.id;
  $("body-mass").value = body.mass;
  $("body-x").value = body.position.x;
  $("body-y").value = body.position.y;
  $("body-z").value = body.position.z;
  $("body-vx").value = body.velocity.x;
  $("body-vy").value = body.velocity.y;
  $("body-vz").value = body.velocity.z;
}
function draftBodies() {
  return state.bodies.map((body) => {
    if (body.id !== selectedId) return structuredClone(body);
    return {
      id: $("body-id").value.trim(),
      mass: number("body-mass"),
      position: { x: number("body-x"), y: number("body-y"), z: number("body-z") },
      velocity: { x: number("body-vx"), y: number("body-vy"), z: number("body-vz") }
    };
  });
}
function applyDraft(nextBodies, message) {
  const next = { time: 0, bodies: nextBodies };
  validateState(next);
  config = getConfigFromInputs();
  scenarioKey = "custom";
  let customOption = $("scenario").querySelector('option[value="custom"]');
  if (!customOption) {
    customOption = document.createElement("option");
    customOption.value = "custom";
    customOption.textContent = "Eigenes Szenario";
    $("scenario").append(customOption);
  }
  $("scenario").value = "custom";
  customScenario = {
    title: "Eigenes Szenario",
    note: "Bearbeiteter Anfangszustand. Die Anfangswerte und Modellparameter sind explizit konfiguriert.",
    config: { ...config },
    state: cloneState(next)
  };
  initialState = cloneState(next);
  state = cloneState(next);
  initialEnergy = measure(state, config).total;
  selectedId = state.bodies[0].id;
  $("g").value = config.G; $("softening").value = config.softening; $("dt").value = config.dt;
  clearTrails(); populateBodySelect(); loadBodyEditor();
  $("scenario-title").textContent = customScenario.title;
  $("scenario-note").textContent = customScenario.note;
  lastDecisionStatus = ""; driftHistory = [];
  log(message);
  refresh();
}
function selectBody(id) {
  selectedId = id;
  $("body-select").value = id;
  loadBodyEditor();
  renderBodyTable();
  drawScene();
}
function updateParameters() {
  const previous = config;
  try {
    config = getConfigFromInputs();
    // Recompute the reference energy with the new model parameters.
    initialEnergy = measure(initialState, config).total;
    if (scenarioKey === "custom" && customScenario) customScenario.config = { ...config };
    log("Modellparameter aktualisiert: G=" + config.G + ", ε=" + config.softening + ", Δt=" + config.dt + ".");
    refresh();
  } catch (error) {
    config = previous;
    $("g").value = config.G; $("softening").value = config.softening; $("dt").value = config.dt;
    showError(error.message);
  }
}
function showError(message) {
  stop();
  $("decision").className = "halt";
  $("decision-title").textContent = "Eingabe nicht übernommen";
  $("decision-reason").textContent = message;
  $("decision-reasons").innerHTML = "";
  log(message, "error");
}
function recordTrail() {
  stepCounter += 1;
  if (stepCounter % 4 !== 0) return;
  for (const body of state.bodies) {
    if (!trails.has(body.id)) trails.set(body.id, []);
    const trail = trails.get(body.id);
    trail.push({ x: body.position.x, y: body.position.y });
    if (trail.length > 900) trail.shift();
  }
}
function advance(count = 1) {
  try {
    for (let i = 0; i < count; i += 1) {
      state = step(state, config, config.dt);
      recordTrail();
    }
    refresh();
  } catch (error) {
    showError(error.message);
  }
}
function getMetrics() {
  return measure(state, config, initialEnergy);
}
function refresh() {
  const metrics = getMetrics();
  $("metric-time").textContent = fmt(state.time, 6);
  $("metric-energy").textContent = fmt(metrics.total, 7);
  $("metric-energy-parts").textContent = "K " + fmt(metrics.kinetic, 4) + " · U " + fmt(metrics.potential, 4);
  $("metric-drift").textContent = (metrics.energyDrift * 100).toFixed(5) + "%";
  $("metric-momentum").textContent = fmt(metrics.momentum, 7);
  $("metric-distance").textContent = metrics.minDistance === Infinity ? "—" : fmt(metrics.minDistance, 6);
  $("overlay-time").textContent = "t = " + fmt(state.time, 6);
  $("overlay-bodies").textContent = state.bodies.length + (state.bodies.length === 1 ? " body" : " bodies");
  driftHistory.push(metrics.energyDrift);
  if (driftHistory.length > 300) driftHistory.shift();
  renderDecision(metrics);
  renderBodyTable();
  drawScene();
  drawEnergyChart();
}
function renderDecision(metrics) {
  const result = evaluateSimulation(metrics, config, { driftLimit: number("drift-limit") });
  const panel = $("decision");
  panel.className = result.status.toLowerCase();
  $("decision-title").textContent = result.title;
  $("decision-reason").textContent = result.reason;
  $("decision-reasons").innerHTML = "";
  for (const reason of result.reasons) {
    const li = document.createElement("li"); li.textContent = reason; $("decision-reasons").append(li);
  }
  $("apply-recommendation").classList.toggle("hidden", result.action !== "halve-dt");
  if (result.status !== lastDecisionStatus && lastDecisionStatus !== "") {
    log("Decision Engine: " + result.status + " — " + result.title + ".", result.status === "CONTINUE" ? "info" : "warn");
  }
  lastDecisionStatus = result.status;
}
function renderBodyTable() {
  let accel;
  try { accel = accelerations(state.bodies, config); } catch { accel = state.bodies.map(() => ({ x: NaN, y: NaN, z: NaN })); }
  const tbody = $("body-rows");
  tbody.innerHTML = "";
  state.bodies.forEach((body, index) => {
    const row = document.createElement("tr");
    if (body.id === selectedId) row.className = "selected";
    const values = [
      body.id, fmt(body.mass, 4), fmt(body.position.x, 5), fmt(body.position.y, 5),
      fmt(body.velocity.x, 5), fmt(body.velocity.y, 5),
      fmt(Math.hypot(body.velocity.x, body.velocity.y, body.velocity.z), 5),
      fmt(Math.hypot(accel[index].x, accel[index].y, accel[index].z), 5)
    ];
    values.forEach((value) => { const td = document.createElement("td"); td.textContent = value; row.append(td); });
    row.addEventListener("click", () => selectBody(body.id));
    tbody.append(row);
  });
}
function resizeCanvas(target, context) {
  const rect = target.getBoundingClientRect();
  const dpr = Math.max(1, Math.min(2, window.devicePixelRatio || 1));
  target.width = Math.round(rect.width * dpr);
  target.height = Math.round(rect.height * dpr);
  context.setTransform(dpr, 0, 0, dpr, 0, 0);
  return { width: rect.width, height: rect.height };
}
function drawScene() {
  const viewSize = resizeCanvas(canvas, ctx);
  const { width, height } = viewSize;
  ctx.clearRect(0, 0, width, height);
  const scale = Math.min(width, height) / 5.2 * zoom;
  const cx = width / 2, cy = height / 2;
  const px = (x) => cx + x * scale;
  const py = (y) => cy - y * scale;

  ctx.save();
  ctx.strokeStyle = "#263a52"; ctx.lineWidth = 1; ctx.globalAlpha = .5;
  for (let k = -10; k <= 10; k += 1) {
    const x = px(k), y = py(k);
    if (x >= 0 && x <= width) { ctx.beginPath(); ctx.moveTo(x, 0); ctx.lineTo(x, height); ctx.stroke(); }
    if (y >= 0 && y <= height) { ctx.beginPath(); ctx.moveTo(0, y); ctx.lineTo(width, y); ctx.stroke(); }
  }
  ctx.globalAlpha = .8; ctx.strokeStyle = "#5b7897";
  ctx.beginPath(); ctx.moveTo(0, cy); ctx.lineTo(width, cy); ctx.moveTo(cx, 0); ctx.lineTo(cx, height); ctx.stroke();
  ctx.restore();

  state.bodies.forEach((body, index) => {
    const color = COLORS[index % COLORS.length];
    const trail = trails.get(body.id) || [];
    if (trail.length > 1) {
      ctx.beginPath(); trail.forEach((point, i) => { const x = px(point.x), y = py(point.y); if (i === 0) ctx.moveTo(x, y); else ctx.lineTo(x, y); });
      ctx.strokeStyle = color; ctx.globalAlpha = .37; ctx.lineWidth = 1.5; ctx.stroke(); ctx.globalAlpha = 1;
    }
    const x = px(body.position.x), y = py(body.position.y);
    const radius = Math.max(5, Math.min(15, 5 + Math.sqrt(body.mass) * 2.4));
    const glow = ctx.createRadialGradient(x, y, 0, x, y, radius * 2.8);
    glow.addColorStop(0, color + "65"); glow.addColorStop(1, color + "00");
    ctx.fillStyle = glow; ctx.beginPath(); ctx.arc(x, y, radius * 2.8, 0, Math.PI * 2); ctx.fill();
    ctx.fillStyle = color; ctx.beginPath(); ctx.arc(x, y, radius, 0, Math.PI * 2); ctx.fill();
    if (body.id === selectedId) {
      ctx.strokeStyle = "#ffffff"; ctx.lineWidth = 1.5; ctx.beginPath(); ctx.arc(x, y, radius + 5, 0, Math.PI * 2); ctx.stroke();
    }
    ctx.font = "12px system-ui"; ctx.fillStyle = "#e9f2ff"; ctx.fillText(body.id, x + radius + 7, y - radius - 5);
  });
  ctx.fillStyle = "#8197b3"; ctx.font = "10px system-ui"; ctx.fillText("x →", width - 36, cy - 9); ctx.fillText("y ↑", cx + 9, 14);
}
function drawEnergyChart() {
  const size = resizeCanvas(energyCanvas, energyCtx);
  const { width, height } = size;
  energyCtx.clearRect(0, 0, width, height);
  if (driftHistory.length < 2) {
    energyCtx.fillStyle = "#738ba7"; energyCtx.font = "11px system-ui"; energyCtx.fillText("Noch keine Messreihe – Simulation starten.", 10, 25);
    return;
  }
  const max = Math.max(1e-10, ...driftHistory);
  const top = 8, bottom = height - 12, usable = bottom - top;
  energyCtx.strokeStyle = "#2c415b"; energyCtx.beginPath(); energyCtx.moveTo(0, bottom); energyCtx.lineTo(width, bottom); energyCtx.stroke();
  energyCtx.beginPath();
  driftHistory.forEach((value, i) => {
    const x = (i / (driftHistory.length - 1)) * width;
    const y = bottom - (value / max) * usable;
    if (i === 0) energyCtx.moveTo(x, y); else energyCtx.lineTo(x, y);
  });
  energyCtx.strokeStyle = "#71d9e3"; energyCtx.lineWidth = 2; energyCtx.stroke();
  energyCtx.fillStyle = "#8ea4bd"; energyCtx.font = "10px system-ui";
  energyCtx.fillText("max " + max.toExponential(2), 8, 13);
}
function applyHalfDt() {
  config.dt *= 0.5;
  $("dt").value = config.dt;
  if (scenarioKey === "custom" && customScenario) customScenario.config = { ...config };
  log("Δt auf " + config.dt + " halbiert. Die Änderung gilt ab dem nächsten Integrationsschritt.", "warn");
  refresh();
}
function exportSnapshot() {
  const snapshot = buildSnapshot(state, config, getMetrics(), scenarioKey);
  const blob = new Blob([JSON.stringify(snapshot, null, 2)], { type: "application/json" });
  const url = URL.createObjectURL(blob);
  const anchor = document.createElement("a");
  anchor.href = url; anchor.download = "matrixgame-gravity-snapshot-" + new Date().toISOString().replaceAll(":", "-") + ".json";
  anchor.click(); URL.revokeObjectURL(url);
  log("JSON-Snapshot exportiert. Es wurde nichts automatisch hochgeladen.");
}
async function importSnapshot(file) {
  const parsed = JSON.parse(await file.text());
  if (parsed.schemaVersion !== 1 || !parsed.state || !parsed.parameters) throw new TypeError("Unbekanntes Snapshot-Format; erwartet wird schemaVersion 1.");
  const importedConfig = {
    G: Number(parsed.parameters.G),
    softening: Number(parsed.parameters.softening),
    dt: Number(parsed.parameters.dt)
  };
  validateConfig(importedConfig);
  validateState(parsed.state);
  stop();
  config = importedConfig;
  state = cloneState(parsed.state);
  initialState = cloneState(state);
  initialEnergy = measure(state, config).total;
  selectedId = state.bodies[0].id;
  scenarioKey = "custom";
  customScenario = {
    title: "Importierter Snapshot",
    note: "Importierter Zustand · " + (parsed.engine || "unbekannte Engine") + ". Energie-Drift wird ab dem Importzustand gemessen.",
    config: { ...config },
    state: cloneState(state)
  };
  let option = $("scenario").querySelector('option[value="custom"]');
  if (!option) {
    option = document.createElement("option"); option.value = "custom"; option.textContent = "Import / eigenes Szenario";
    $("scenario").append(option);
  }
  $("scenario").value = "custom";
  $("scenario-title").textContent = customScenario.title;
  $("scenario-note").textContent = customScenario.note;
  $("g").value = config.G; $("softening").value = config.softening; $("dt").value = config.dt;
  clearTrails(); populateBodySelect(); loadBodyEditor();
  log("Snapshot geladen. Referenzenergie wurde auf den importierten Zustand gesetzt.");
  refresh();
}

$("run").addEventListener("click", () => running ? stop() : start());
$("step").addEventListener("click", () => { stop(); advance(1); });
$("reset").addEventListener("click", () => resetScenario({ preserveCurrentConfig: true }));
$("scenario").addEventListener("change", (event) => {
  scenarioKey = event.target.value;
  if (scenarioKey === "custom" && customScenario) { resetScenario({ preserveCurrentConfig: false }); }
  else resetScenario();
});
["g", "softening", "dt"].forEach((id) => $(id).addEventListener("change", updateParameters));
$("drift-limit").addEventListener("change", refresh);
$("speed").addEventListener("input", (event) => {
  speed = Number(event.target.value); $("speed-value").textContent = speed; $("speed-readout").textContent = speed + "×";
});
$("zoom").addEventListener("input", (event) => { zoom = Number(event.target.value); $("zoom-value").textContent = zoom.toFixed(2) + "×"; drawScene(); });
$("clear-trails").addEventListener("click", () => { clearTrails(); log("Bahnspuren geleert; Simulationszustand unverändert."); drawScene(); });
$("body-select").addEventListener("change", (event) => selectBody(event.target.value));
$("apply-body").addEventListener("click", () => {
  try { applyDraft(draftBodies(), "Bearbeiteter Anfangszustand übernommen."); }
  catch (error) { showError(error.message); }
});
$("add-body").addEventListener("click", () => {
  const bodies = state.bodies.map((body) => structuredClone(body));
  const index = bodies.length;
  const last = bodies[bodies.length - 1];
  const id = "M" + (index + 1);
  bodies.push({
    id, mass: 0.5,
    position: { x: last.position.x + 0.55, y: last.position.y + 0.35, z: 0 },
    velocity: { x: last.velocity.x, y: last.velocity.y + 0.2, z: 0 }
  });
  try { applyDraft(bodies, "Neuer Massepunkt " + id + " hinzugefügt; Anfangszustand zurückgesetzt."); }
  catch (error) { showError(error.message); }
});
$("remove-body").addEventListener("click", () => {
  if (state.bodies.length <= 1) { showError("Mindestens ein Massepunkt muss erhalten bleiben."); return; }
  const removed = selectedId;
  const bodies = state.bodies.filter((body) => body.id !== selectedId).map((body) => structuredClone(body));
  applyDraft(bodies, "Massepunkt " + removed + " entfernt; Anfangszustand zurückgesetzt.");
});
$("apply-recommendation").addEventListener("click", applyHalfDt);
$("export").addEventListener("click", exportSnapshot);
$("import-file").addEventListener("change", async (event) => {
  const file = event.target.files?.[0];
  if (!file) return;
  try { await importSnapshot(file); }
  catch (error) { showError("Import fehlgeschlagen: " + error.message); }
  event.target.value = "";
});
canvas.addEventListener("click", (event) => {
  const rect = canvas.getBoundingClientRect();
  const x = event.clientX - rect.left, y = event.clientY - rect.top;
  const scale = Math.min(rect.width, rect.height) / 5.2 * zoom;
  const cx = rect.width / 2, cy = rect.height / 2;
  let nearest = null, nearestDistance = Infinity;
  for (const body of state.bodies) {
    const bx = cx + body.position.x * scale, by = cy - body.position.y * scale;
    const distance = Math.hypot(x - bx, y - by);
    if (distance < nearestDistance) { nearestDistance = distance; nearest = body.id; }
  }
  if (nearest && nearestDistance < 38) selectBody(nearest);
});
window.addEventListener("resize", () => { drawScene(); drawEnergyChart(); });

function animate() {
  if (running) advance(speed);
  requestAnimationFrame(animate);
}

resetScenario();
requestAnimationFrame(animate);
