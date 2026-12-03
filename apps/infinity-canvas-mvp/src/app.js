import { parseDocument, searchObjects, serializeDocument } from "./model.js";
import { adaptWorldSnapshot } from "./world-snapshot-adapter.js";
import { createWorldGridRenderPlan } from "./world-snapshot-grid.js";
import { findTacticalRoute } from "./tactical-grid-planner.js";
import { discoverNumericVariables, projectSnapshotVariables } from "./axis-mapping.js";
import { buildCausalGraph, toAxisMappingSnapshot } from "./causal-graph-adapter.js";
import { buildCausalGraphRenderPlan } from "./causal-graph-view.js";

const canvas = document.querySelector("#world");
const ctx = canvas.getContext("2d");
const inspector = document.querySelector("#inspector");
const objectList = document.querySelector("#object-list");
const search = document.querySelector("#search");
const status = document.querySelector("#status");
const colors = { Mission:"#63d7ff", Quest:"#a78bfa", KnowledgeNode:"#64d99b", Evidence:"#f6c85f", SimulationRun:"#ff9671", Agent:"#f08ac7" };
let doc;
let camera = { x: innerWidth / 2, y: innerHeight / 2, zoom: 1 };
let selectedId = null;
let drag = null;
let visibleObjects = [];
let causalGraph = null;
let causalGraphMaxTick = Number.MAX_SAFE_INTEGER;
let selectedCausalNodeId = null;
let visibleCausalPlan = null;

function resize() {
  const dpr = Math.max(1, window.devicePixelRatio || 1);
  canvas.width = Math.floor(canvas.clientWidth * dpr);
  canvas.height = Math.floor(canvas.clientHeight * dpr);
  ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
  draw();
}
function toScreen(o) { return { x: o.x * camera.zoom + camera.x, y: o.y * camera.zoom + camera.y }; }
function draw() {
  if (!doc) return;
  const w = canvas.clientWidth, h = canvas.clientHeight;
  ctx.clearRect(0, 0, w, h);
  ctx.fillStyle = "#08111f"; ctx.fillRect(0, 0, w, h);
  const step = Math.max(24, 72 * camera.zoom);
  ctx.strokeStyle = "rgba(145,180,220,.09)"; ctx.lineWidth = 1; ctx.beginPath();
  const ox = ((camera.x % step) + step) % step, oy = ((camera.y % step) + step) % step;
  for (let x = ox; x < w; x += step) { ctx.moveTo(x,0); ctx.lineTo(x,h); }
  for (let y = oy; y < h; y += step) { ctx.moveTo(0,y); ctx.lineTo(w,y); }
  ctx.stroke();
  const byId = new Map(doc.objects.map(o => [o.id,o]));
  for (const r of doc.relations) {
    const a=byId.get(r.from), b=byId.get(r.to); if(!a||!b) continue;
    const p=toScreen(a), q=toScreen(b);
    ctx.strokeStyle="rgba(153,183,220,.34)"; ctx.lineWidth=1.5; ctx.beginPath(); ctx.moveTo(p.x,p.y); ctx.lineTo(q.x,q.y); ctx.stroke();
    ctx.fillStyle="#9fb4ce"; ctx.font="11px system-ui"; ctx.fillText(r.label || "", (p.x+q.x)/2+5,(p.y+q.y)/2-5);
  }
  visibleObjects = searchObjects(doc, search.value);
  drawCausalGraphLayer();
  for (const o of visibleObjects) {
    const p=toScreen(o), radius=Math.max(7,13*camera.zoom);
    if(p.x < -180 || p.y < -80 || p.x>w+180 || p.y>h+80) continue;
    ctx.beginPath(); ctx.arc(p.x,p.y,radius,0,Math.PI*2);
    ctx.fillStyle=colors[o.type] || "#fff"; ctx.fill();
    ctx.lineWidth=o.id===selectedId?4:1.5; ctx.strokeStyle=o.id===selectedId?"#fff":"rgba(255,255,255,.5)"; ctx.stroke();
    ctx.fillStyle="#edf5ff"; ctx.font="12px system-ui"; ctx.textAlign="center";
    ctx.fillText(o.title,p.x,p.y+radius+17); ctx.textAlign="start";
  }
  document.querySelector("#zoom").textContent=(camera.zoom*100).toFixed(0)+"%";
  document.querySelector("#count").textContent=visibleObjects.length+" / "+doc.objects.length+" objects";
  renderList();
}
function drawCausalGraphLayer() {
  if (!causalGraph) { visibleCausalPlan = null; return; }
  visibleCausalPlan = buildCausalGraphRenderPlan(causalGraph, {
    minTick: 0,
    maxTick: causalGraphMaxTick,
    originX: 80,
    originY: 40
  });
  const byId = new Map(visibleCausalPlan.nodes.map(node => [node.id, node]));
  ctx.save();
  ctx.lineWidth = 2;
  for (const edge of visibleCausalPlan.edges) {
    const source = byId.get(edge.sourceNodeId);
    const target = byId.get(edge.targetNodeId);
    if (!source || !target) continue;
    const a = toScreen(source), b = toScreen(target);
    ctx.strokeStyle = "rgba(246,200,95,.62)";
    ctx.beginPath();
    ctx.moveTo(a.x, a.y);
    ctx.lineTo(b.x, b.y);
    ctx.stroke();
  }
  for (const node of visibleCausalPlan.nodes) {
    const p = toScreen(node);
    const width = Math.max(100, 150 * camera.zoom);
    const height = Math.max(34, 42 * camera.zoom);
    if (p.x < -width || p.y < -height || p.x > canvas.clientWidth + width || p.y > canvas.clientHeight + height) continue;
    ctx.fillStyle = node.id === selectedCausalNodeId ? "#73551c" : "#26384d";
    ctx.strokeStyle = node.id === selectedCausalNodeId ? "#fff0b0" : "#f6c85f";
    ctx.lineWidth = node.id === selectedCausalNodeId ? 3 : 1.5;
    ctx.beginPath();
    ctx.roundRect(p.x - width / 2, p.y - height / 2, width, height, 8);
    ctx.fill();
    ctx.stroke();
    ctx.fillStyle = "#fff4d1";
    ctx.font = "11px system-ui";
    ctx.textAlign = "center";
    ctx.fillText(node.label, p.x, p.y + 4);
  }
  ctx.restore();
}

function renderCausalControls() {
  const panel = document.querySelector("#causal-controls");
  panel.replaceChildren();
  if (!causalGraph) {
    panel.textContent = "No causal trace imported.";
    return;
  }
  visibleCausalPlan = buildCausalGraphRenderPlan(causalGraph, { minTick: 0, maxTick: causalGraphMaxTick, originX: 80, originY: 40 });
  const heading = document.createElement("p");
  heading.textContent = causalGraph.nodeCount + " nodes · " + causalGraph.edgeCount
    + " declared dependencies · ticks 0–" + (causalGraph.tickRange?.max ?? 0);
  panel.append(heading);
  const label = document.createElement("label");
  label.textContent = "Visible through tick " + causalGraphMaxTick;
  label.style.display = "block";
  const slider = document.createElement("input");
  slider.type = "range";
  slider.min = "0";
  slider.max = String(causalGraph.tickRange?.max ?? 0);
  slider.step = "1";
  slider.value = String(Math.min(causalGraphMaxTick, Number(slider.max)));
  slider.disabled = Number(slider.max) === 0;
  slider.style.width = "100%";
  slider.addEventListener("input", () => {
    causalGraphMaxTick = Number(slider.value);
    label.textContent = "Visible through tick " + causalGraphMaxTick;
    draw();
    refreshAccessibleItems();
  });
  label.append(slider);
  panel.append(label);
  const searchLabel = document.createElement("label");
  searchLabel.textContent = "Find variable, event or rule";
  searchLabel.style.display = "block";
  const filter = document.createElement("input");
  filter.type = "search";
  filter.placeholder = "Filter graph items…";
  filter.setAttribute("aria-label", "Filter causal graph nodes and edges");
  filter.style.width = "100%";
  searchLabel.append(filter);
  panel.append(searchLabel);
  const nodeDetails = document.createElement("details");
  const nodeSummary = document.createElement("summary");
  nodeSummary.textContent = "Keyboard-accessible nodes";
  nodeDetails.append(nodeSummary);
  const nodeList = document.createElement("nav");
  nodeList.setAttribute("aria-label", "Causal graph nodes");
  nodeDetails.append(nodeList);
  panel.append(nodeDetails);
  const edgeDetails = document.createElement("details");
  const edgeSummary = document.createElement("summary");
  edgeSummary.textContent = "Keyboard-accessible dependencies";
  edgeDetails.append(edgeSummary);
  const edgeList = document.createElement("nav");
  edgeList.setAttribute("aria-label", "Causal graph dependencies");
  edgeDetails.append(edgeList);
  panel.append(edgeDetails);
  function refreshAccessibleItems() {
    const query = filter.value.trim().toLocaleLowerCase();
    nodeList.replaceChildren();
    const matchingNodes = visibleCausalPlan?.nodes.filter(node =>
      [node.id, node.variableId, node.tick, node.value, node.eventIds.join(" ")]
        .some(value => String(value).toLocaleLowerCase().includes(query))) ?? [];
    for (const node of matchingNodes.slice(0, 100)) {
      const button = document.createElement("button");
      button.type = "button";
      button.className = "object-row";
      button.textContent = node.variableId + " · tick " + node.tick + " · " + node.value;
      button.setAttribute("aria-pressed", String(node.id === selectedCausalNodeId));
      button.addEventListener("click", () => selectCausalNode(node.id));
      nodeList.append(button);
    }
    const nodeNote = document.createElement("small");
    nodeNote.textContent = matchingNodes.length + " matching nodes · showing " + Math.min(100, matchingNodes.length);
    nodeList.append(nodeNote);
    edgeList.replaceChildren();
    const matchingEdges = visibleCausalPlan?.edges.filter(edge =>
      [edge.id, edge.eventId, edge.ruleId, edge.sourceNodeId, edge.targetNodeId]
        .some(value => String(value).toLocaleLowerCase().includes(query))) ?? [];
    for (const edge of matchingEdges.slice(0, 100)) {
      const button = document.createElement("button");
      button.type = "button";
      button.className = "object-row";
      button.textContent = edge.sourceNodeId + " → " + edge.targetNodeId + " · " + edge.ruleId;
      button.addEventListener("click", () => selectCausalEdge(edge.id));
      edgeList.append(button);
    }
    const edgeNote = document.createElement("small");
    edgeNote.textContent = matchingEdges.length + " matching dependencies · showing " + Math.min(100, matchingEdges.length);
    edgeList.append(edgeNote);
  }
  filter.addEventListener("input", refreshAccessibleItems);
  refreshAccessibleItems();
  const clear = document.createElement("button");
  clear.type = "button";
  clear.className = "object-row";
  clear.textContent = "Remove causal overlay";
  clear.addEventListener("click", () => {
    causalGraph = null;
    selectedCausalNodeId = null;
    causalGraphMaxTick = Number.MAX_SAFE_INTEGER;
    panel.replaceChildren();
    panel.textContent = "No causal trace imported.";
    inspector.textContent = "Select an object to inspect it.";
    status.textContent = "Causal graph overlay removed; canvas document unchanged.";
    draw();
  });
  panel.append(clear);
}

function selectCausalEdge(id) {
  const edge = causalGraph?.edges.find(item => item.id === id);
  if (!edge) return;
  selectedId = null;
  selectedCausalNodeId = null;
  inspector.replaceChildren();
  const heading = document.createElement("h3");
  heading.textContent = "Declared dependency";
  inspector.append(heading);
  for (const [key, value] of Object.entries(edge)) {
    const p = document.createElement("p");
    const strong = document.createElement("strong");
    strong.textContent = key + ": ";
    const span = document.createElement("span");
    span.textContent = String(value);
    p.append(strong, span);
    inspector.append(p);
  }
  const note = document.createElement("small");
  note.textContent = "This edge records a declared computational input in the model trace. It is not independent evidence of empirical causation.";
  inspector.append(note);
  draw();
}

function selectCausalNode(id) {
  const node = causalGraph?.nodes.find(item => item.id === id);
  if (!node) return;
  selectedId = null;
  selectedCausalNodeId = id;
  inspector.replaceChildren();
  const heading = document.createElement("h3");
  heading.textContent = node.variableId + " · tick " + node.tick;
  inspector.append(heading);
  for (const [key, value] of Object.entries(node)) {
    const p = document.createElement("p");
    const strong = document.createElement("strong");
    strong.textContent = key + ": ";
    const span = document.createElement("span");
    span.textContent = Array.isArray(value) ? value.join(", ") : String(value);
    p.append(strong, span);
    inspector.append(p);
  }
  const related = causalGraph.edges.filter(edge =>
    edge.sourceNodeId === node.id || edge.targetNodeId === node.id);
  const edgeHeading = document.createElement("h4");
  edgeHeading.textContent = "Declared dependencies (" + related.length + ")";
  inspector.append(edgeHeading);
  for (const edge of related) {
    const p = document.createElement("p");
    p.textContent = edge.sourceNodeId + " → " + edge.targetNodeId
      + " · rule " + edge.ruleId + " · event " + edge.eventId;
    inspector.append(p);
  }
  const note = document.createElement("small");
  note.textContent = "Graph edges represent declared computational inputs, not proof of empirical real-world causation. The imported trace and canonical simulation state remain unchanged.";
  inspector.append(note);
  renderVariableAxisInspector(toAxisMappingSnapshot(causalGraph));
  draw();
}

function renderList() {
  objectList.replaceChildren();
  for (const o of visibleObjects) {
    const b=document.createElement("button"); b.className="object-row"; b.type="button";
    b.textContent=o.type+" · "+o.title; b.setAttribute("aria-pressed",String(o.id===selectedId));
    b.addEventListener("click",()=>select(o.id)); objectList.append(b);
  }
}
function renderWorldSnapshotInspector(object) {
  const snapshot = object.snapshot;
  const plan = createWorldGridRenderPlan(snapshot);
  const heading = document.createElement("h4");
  heading.textContent = "World grid · read-only";
  inspector.append(heading);

  const summary = document.createElement("p");
  summary.textContent = plan.gridWidth + " × " + plan.gridHeight + " cells · "
    + plan.entities.length + " entities · tick " + snapshot.tick;
  inspector.append(summary);

  const wrap = document.createElement("div");
  wrap.style.overflow = "auto";
  wrap.style.padding = "8px";
  wrap.style.background = "#08111f";
  wrap.style.border = "1px solid #34506e";
  wrap.style.borderRadius = "8px";

  const gridCanvas = document.createElement("canvas");
  gridCanvas.width = plan.pixelWidth;
  gridCanvas.height = plan.pixelHeight;
  gridCanvas.tabIndex = 0;
  gridCanvas.setAttribute("role", "img");
  gridCanvas.setAttribute("aria-label", "Read-only BoulderDash grid. Click a cell to inspect its tile.");
  gridCanvas.style.display = "block";
  gridCanvas.style.maxWidth = "100%";
  gridCanvas.style.height = "auto";
  gridCanvas.style.imageRendering = "pixelated";
  const gridCtx = gridCanvas.getContext("2d");
  if (!gridCtx) throw new Error("Could not create grid preview context.");

  const tileColors = {
    rock: "#73808f",
    dirt: "#7e4e2b",
    empty: "#161d27",
    gem: "#1eaabe",
    exit: "#419150"
  };
  for (const tile of plan.tiles) {
    const px = tile.x * plan.cellSize;
    const py = tile.y * plan.cellSize;
    gridCtx.fillStyle = tileColors[tile.kind];
    gridCtx.fillRect(px, py, plan.cellSize, plan.cellSize);
    gridCtx.strokeStyle = "rgba(255,255,255,.12)";
    gridCtx.lineWidth = 1;
    gridCtx.strokeRect(px + .5, py + .5, Math.max(0, plan.cellSize - 1), Math.max(0, plan.cellSize - 1));
  }
  for (const entity of plan.entities) {
    const cx = (entity.x + .5) * plan.cellSize;
    const cy = (entity.y + .5) * plan.cellSize;
    const radius = Math.max(2, plan.cellSize * .28);
    gridCtx.lineWidth = Math.max(1, plan.cellSize * .08);
    if (entity.entityType === "PLAYER") {
      gridCtx.fillStyle = "#ffd241";
      gridCtx.strokeStyle = "#111827";
      gridCtx.beginPath(); gridCtx.arc(cx, cy, radius, 0, Math.PI * 2); gridCtx.fill(); gridCtx.stroke();
    } else if (entity.entityType === "GEM") {
      gridCtx.fillStyle = "#b4ffff";
      gridCtx.beginPath(); gridCtx.moveTo(cx, cy-radius); gridCtx.lineTo(cx+radius, cy); gridCtx.lineTo(cx, cy+radius); gridCtx.lineTo(cx-radius, cy); gridCtx.closePath(); gridCtx.fill();
    } else if (entity.entityType === "ROCK") {
      gridCtx.strokeStyle = "#e5e7eb";
      gridCtx.beginPath(); gridCtx.arc(cx, cy, radius, 0, Math.PI * 2); gridCtx.stroke();
    } else if (entity.entityType === "EXIT") {
      gridCtx.strokeStyle = "#ffffff";
      gridCtx.strokeRect(cx-radius, cy-radius, radius*2, radius*2);
    }
  }
  wrap.append(gridCanvas);
  inspector.append(wrap);

  const selection = document.createElement("p");
  selection.textContent = "Select a cell to inspect it and preview a route from the player.";
  inspector.append(selection);
  const player = plan.entities.find(entity => entity.entityType === "PLAYER");
  let plannedRoute = null;
  const clearRoute = document.createElement("button");
  clearRoute.type = "button";
  clearRoute.className = "object-row";
  clearRoute.textContent = "Route preview löschen";
  clearRoute.addEventListener("click", () => {
    plannedRoute = null;
    selection.textContent = "Route preview gelöscht. Wähle ein neues Ziel.";
    redrawGrid();
  });
  inspector.append(clearRoute);

  function redrawGrid() {
    gridCtx.clearRect(0, 0, gridCanvas.width, gridCanvas.height);
    for (const tile of plan.tiles) {
      const px = tile.x * plan.cellSize;
      const py = tile.y * plan.cellSize;
      gridCtx.fillStyle = tileColors[tile.kind];
      gridCtx.fillRect(px, py, plan.cellSize, plan.cellSize);
      gridCtx.strokeStyle = "rgba(255,255,255,.12)";
      gridCtx.lineWidth = 1;
      gridCtx.strokeRect(px + .5, py + .5, Math.max(0, plan.cellSize - 1), Math.max(0, plan.cellSize - 1));
    }
    if (plannedRoute?.path.length) {
      gridCtx.save();
      gridCtx.strokeStyle = "#ffe16b";
      gridCtx.lineWidth = Math.max(2, plan.cellSize * .16);
      gridCtx.setLineDash([Math.max(3, plan.cellSize * .2), Math.max(2, plan.cellSize * .12)]);
      gridCtx.beginPath();
      plannedRoute.path.forEach((point, index) => {
        const cx = (point.x + .5) * plan.cellSize;
        const cy = (point.y + .5) * plan.cellSize;
        if (index === 0) gridCtx.moveTo(cx, cy); else gridCtx.lineTo(cx, cy);
      });
      gridCtx.stroke();
      gridCtx.restore();
    }
    for (const entity of plan.entities) {
      const cx = (entity.x + .5) * plan.cellSize;
      const cy = (entity.y + .5) * plan.cellSize;
      const radius = Math.max(2, plan.cellSize * .28);
      gridCtx.lineWidth = Math.max(1, plan.cellSize * .08);
      if (entity.entityType === "PLAYER") {
        gridCtx.fillStyle = "#ffd241";
        gridCtx.strokeStyle = "#111827";
        gridCtx.beginPath(); gridCtx.arc(cx, cy, radius, 0, Math.PI * 2); gridCtx.fill(); gridCtx.stroke();
      } else if (entity.entityType === "GEM") {
        gridCtx.fillStyle = "#b4ffff";
        gridCtx.beginPath(); gridCtx.moveTo(cx, cy-radius); gridCtx.lineTo(cx+radius, cy); gridCtx.lineTo(cx, cy+radius); gridCtx.lineTo(cx-radius, cy); gridCtx.closePath(); gridCtx.fill();
      } else if (entity.entityType === "ROCK") {
        gridCtx.strokeStyle = "#e5e7eb";
        gridCtx.beginPath(); gridCtx.arc(cx, cy, radius, 0, Math.PI * 2); gridCtx.stroke();
      } else if (entity.entityType === "EXIT") {
        gridCtx.strokeStyle = "#ffffff";
        gridCtx.strokeRect(cx-radius, cy-radius, radius*2, radius*2);
      }
    }
  }

  gridCanvas.addEventListener("click", event => {
    const rect = gridCanvas.getBoundingClientRect();
    const localX = (event.clientX - rect.left) * gridCanvas.width / rect.width;
    const localY = (event.clientY - rect.top) * gridCanvas.height / rect.height;
    const x = Math.floor(localX / plan.cellSize);
    const y = Math.floor(localY / plan.cellSize);
    const tile = plan.tiles[y * plan.gridWidth + x];
    if (!tile) return;
    if (!player) {
      selection.textContent = "Cell (" + x + ", " + y + ") · " + tile.kind + " · no PLAYER entity found for route planning.";
      return;
    }
    try {
      plannedRoute = findTacticalRoute(plan, { x: player.x, y: player.y }, { x, y });
      selection.textContent = "Cell (" + x + ", " + y + ") · " + tile.kind + " · "
        + (plannedRoute
          ? "route cost " + plannedRoute.cost + " · " + plannedRoute.steps + " steps · heuristic preview only."
          : "no route under the current planning policy.");
      redrawGrid();
    } catch (error) {
      plannedRoute = null;
      selection.textContent = "Route preview unavailable: " + error.message;
      redrawGrid();
    }
  });

  redrawGrid();

  const entityHeading = document.createElement("h4");
  entityHeading.textContent = "Entities";
  inspector.append(entityHeading);
  const entityList = document.createElement("nav");
  entityList.setAttribute("aria-label", "Snapshot entities");
  for (const entity of plan.entities) {
    const button = document.createElement("button");
    button.type = "button";
    button.className = "object-row";
    button.textContent = entity.entityType + " · " + entity.id + " · (" + entity.x + ", " + entity.y + ")";
    button.addEventListener("click", () => {
      const source = snapshot.entities.find(item => item.id === entity.id);
      selection.textContent = entity.entityType + " · " + entity.id + " · Grid ("
        + entity.x + ", " + entity.y + ") · Variables "
        + JSON.stringify(source?.variables ?? {});
    });
    entityList.append(button);
  }
  inspector.append(entityList);
  const note = document.createElement("small");
  note.textContent = "Canonical grid coordinates are read-only. Canvas camera and layout state are separate.";
  inspector.append(note);
  renderVariableAxisInspector(snapshot);
}

function renderVariableAxisInspector(snapshot) {
  const variables = discoverNumericVariables(snapshot);
  const section = document.createElement("section");
  section.style.marginTop = "18px";
  section.style.paddingTop = "12px";
  section.style.borderTop = "1px solid #34506e";
  const heading = document.createElement("h4");
  heading.textContent = "Variable projection · read-only";
  section.append(heading);
  if (!variables.length) {
    const empty = document.createElement("p");
    empty.textContent = "No numeric entity variables in this snapshot. Add finite numeric values to entities[].variables to enable axis mapping.";
    section.append(empty);
    inspector.append(section);
    return;
  }
  const controls = document.createElement("div");
  controls.style.display = "grid";
  controls.style.gridTemplateColumns = "1fr 1fr";
  controls.style.gap = "8px";
  const makeSelect = (axis, selectedId) => {
    const label = document.createElement("label");
    label.textContent = axis + " axis";
    label.style.display = "grid";
    label.style.gap = "4px";
    const select = document.createElement("select");
    select.setAttribute("aria-label", axis + " axis variable");
    select.style.minWidth = "0";
    select.style.width = "100%";
    select.style.color = "#e7f0fc";
    select.style.background = "#172940";
    select.style.border = "1px solid #34506e";
    select.style.borderRadius = "7px";
    select.style.padding = "7px";
    for (const variable of variables) {
      const option = document.createElement("option");
      option.value = variable.id;
      option.textContent = variable.name + (variable.unit ? " [" + variable.unit + "]" : " [unit n/a]");
      select.append(option);
    }
    select.value = selectedId;
    label.append(select);
    return select;
  };
  const xSelect = makeSelect("X", variables[0].id);
  const ySelect = makeSelect("Y", (variables[1] ?? variables[0]).id);
  controls.append(xSelect, ySelect);
  section.append(controls);
  const plot = document.createElement("canvas");
  plot.width = 520;
  plot.height = 300;
  plot.style.display = "block";
  plot.style.width = "100%";
  plot.style.height = "auto";
  plot.style.marginTop = "10px";
  plot.style.background = "#08111f";
  plot.style.border = "1px solid #34506e";
  plot.setAttribute("role", "img");
  plot.setAttribute("aria-label", "Scatter plot of selected numeric variables for snapshot entities.");
  section.append(plot);
  const summary = document.createElement("p");
  summary.setAttribute("aria-live", "polite");
  section.append(summary);
  const legend = document.createElement("small");
  section.append(legend);

  function redraw() {
    const xVariable = variables.find(item => item.id === xSelect.value);
    const yVariable = variables.find(item => item.id === ySelect.value);
    const result = projectSnapshotVariables(snapshot, {
      xVariable: xSelect.value,
      yVariable: ySelect.value,
      scaleMode: "LINEAR"
    }, plot.width, plot.height, 48);
    const context = plot.getContext("2d");
    context.clearRect(0, 0, plot.width, plot.height);
    context.fillStyle = "#08111f";
    context.fillRect(0, 0, plot.width, plot.height);
    context.strokeStyle = "#7890aa";
    context.lineWidth = 1;
    context.beginPath();
    context.moveTo(48, 12); context.lineTo(48, 252); context.lineTo(504, 252);
    context.stroke();
    context.fillStyle = "#c5d4e7";
    context.font = "12px system-ui";
    context.textAlign = "center";
    context.fillText(xVariable.name + (xVariable.unit ? " [" + xVariable.unit + "]" : ""), 276, 286);
    context.save();
    context.translate(14, 132);
    context.rotate(-Math.PI / 2);
    context.fillText(yVariable.name + (yVariable.unit ? " [" + yVariable.unit + "]" : ""), 0, 0);
    context.restore();
    context.textAlign = "start";
    if (result.points.length) {
      for (const point of result.points) {
        context.beginPath();
        context.arc(point.screenX, point.screenY, 5, 0, Math.PI * 2);
        context.fillStyle = "#63d7ff";
        context.fill();
        context.strokeStyle = "#e7f0fc";
        context.stroke();
      }
      context.fillStyle = "#9eb5ce";
      context.font = "10px system-ui";
      context.fillText(result.xDomain.min.toPrecision(4), 48, 268);
      context.textAlign = "right";
      context.fillText(result.xDomain.max.toPrecision(4), 504, 268);
      context.textAlign = "start";
      context.fillText(result.yDomain.max.toPrecision(4), 52, 22);
      context.fillText(result.yDomain.min.toPrecision(4), 52, 246);
    } else {
      context.fillStyle = "#f6c85f";
      context.fillText("No finite value pairs available for this axis selection.", 62, 140);
    }
    summary.textContent = result.visibleCount + " plotted · " + result.missingOrInvalid
      + " missing/invalid · LINEAR scale";
    legend.textContent = "X: " + xVariable.name + " · Y: " + yVariable.name
      + " · projection only; source snapshot unchanged.";
  }
  xSelect.addEventListener("change", redraw);
  ySelect.addEventListener("change", redraw);
  redraw();
  inspector.append(section);
}

function select(id) {
  selectedId=id; selectedCausalNodeId=null; const o=doc.objects.find(x=>x.id===id);
  inspector.replaceChildren();
  if(!o){ inspector.textContent="Select an object to inspect it."; draw(); return; }
  const h=document.createElement("h3"); h.textContent=o.title; inspector.append(h);
  for(const [k,v] of Object.entries(o)) {
    if(k === "snapshot") continue;
    const p=document.createElement("p"); const strong=document.createElement("strong"); strong.textContent=k+": ";
    const span=document.createElement("span"); span.textContent=typeof v==="object"?JSON.stringify(v):String(v);
    p.append(strong,span); inspector.append(p);
  }
  if(o.snapshot?.grid) renderWorldSnapshotInspector(o);
  draw();
}
function setDocument(next) {
  doc=next; selectedId=null; select(null);
  status.textContent="Loaded "+doc.objects.length+" typed objects · schema "+doc.schemaVersion;
}
async function loadFixture() {
  const res=await fetch("./data/matrixgame-canvas-demo.v1.json");
  if(!res.ok) throw new Error("Could not load demo fixture ("+res.status+")");
  setDocument(parseDocument(await res.text()));
}
function download() {
  const blob=new Blob([serializeDocument(doc)],{type:"application/json"});
  const url=URL.createObjectURL(blob); const a=document.createElement("a");
  a.href=url; a.download=doc.documentId+".json"; a.click(); URL.revokeObjectURL(url);
}
function screenToWorld(x,y){return {x:(x-camera.x)/camera.zoom,y:(y-camera.y)/camera.zoom};}
canvas.addEventListener("pointerdown",e=>{
  canvas.setPointerCapture(e.pointerId);
  const rect=canvas.getBoundingClientRect(), x=e.clientX-rect.left,y=e.clientY-rect.top;
  const graphHit = [...(visibleCausalPlan?.nodes ?? [])].reverse().find(node => {
    const p = toScreen(node);
    return Math.abs(p.x - x) <= Math.max(54, 75 * camera.zoom)
      && Math.abs(p.y - y) <= Math.max(20, 21 * camera.zoom);
  });
  const hit=[...visibleObjects].reverse().find(o=>{const p=toScreen(o);return Math.hypot(p.x-x,p.y-y)<Math.max(16,20*camera.zoom);});
  if (graphHit) { selectCausalNode(graphHit.id); drag=null; }
  else if(hit){select(hit.id);drag={kind:"object",id:hit.id,lastX:x,lastY:y};}
  else drag={kind:"pan",lastX:x,lastY:y};
});
canvas.addEventListener("pointermove",e=>{
  if(!drag)return; const r=canvas.getBoundingClientRect(),x=e.clientX-r.left,y=e.clientY-r.top;
  const dx=x-drag.lastX,dy=y-drag.lastY;
  if(drag.kind==="pan"){camera.x+=dx;camera.y+=dy;}
  else {const o=doc.objects.find(v=>v.id===drag.id);if(o){o.x+=dx/camera.zoom;o.y+=dy/camera.zoom;}}
  drag.lastX=x;drag.lastY=y;draw();
});
canvas.addEventListener("pointerup",()=>drag=null);
canvas.addEventListener("pointercancel",()=>drag=null);
canvas.addEventListener("wheel",e=>{
  e.preventDefault(); const r=canvas.getBoundingClientRect(),sx=e.clientX-r.left,sy=e.clientY-r.top;
  const before=screenToWorld(sx,sy); camera.zoom=Math.min(4,Math.max(.15,camera.zoom*Math.exp(-e.deltaY*.001)));
  camera.x=sx-before.x*camera.zoom;camera.y=sy-before.y*camera.zoom;draw();
},{passive:false});
search.addEventListener("input",draw);
document.querySelector("#save").addEventListener("click",download);
document.querySelector("#load").addEventListener("click",()=>document.querySelector("#file").click());
document.querySelector("#file").addEventListener("change",async e=>{
  const f=e.target.files?.[0];if(!f)return;
  try{setDocument(parseDocument(await f.text()));status.textContent="Imported "+f.name;}
  catch(err){status.textContent="Import rejected: "+err.message;}
  e.target.value="";
});
document.querySelector("#load-snapshot").addEventListener("click",()=>document.querySelector("#snapshot-file").click());
document.querySelector("#load-causal").addEventListener("click",()=>document.querySelector("#causal-file").click());
document.querySelector("#causal-file").addEventListener("change",async e=>{
  const file=e.target.files?.[0]; if(!file)return;
  try {
    const parsed=JSON.parse(await file.text());
    const nextGraph=buildCausalGraph(parsed);
    causalGraph=nextGraph;
    causalGraphMaxTick=nextGraph.tickRange?.max ?? 0;
    selectedCausalNodeId=null;
    renderCausalControls();
    status.textContent="Imported causal trace · "+nextGraph.nodeCount+" nodes · "+nextGraph.edgeCount+" dependencies · read-only overlay.";
    draw();
  } catch(error) {
    status.textContent="Causal trace rejected: "+error.message;
  }
  e.target.value="";
});
document.querySelector("#snapshot-file").addEventListener("change",async e=>{
  const f=e.target.files?.[0];if(!f)return;
  try{const snapshot=JSON.parse(await f.text());setDocument(adaptWorldSnapshot(snapshot));status.textContent="Imported read-only WorldSnapshot: "+snapshot.snapshotId;}
  catch(err){status.textContent="WorldSnapshot rejected: "+err.message;}
  e.target.value="";
});
document.querySelector("#reset").addEventListener("click",async()=>{camera={x:innerWidth/2,y:innerHeight/2,zoom:1};await loadFixture();draw();});
window.addEventListener("resize",resize);
window.addEventListener("keydown",e=>{if(e.key==="Escape")select(null);if((e.key==="+"||e.key==="=")&&!e.target.matches("input")){camera.zoom=Math.min(4,camera.zoom*1.15);draw();}if(e.key==="-"&&!e.target.matches("input")){camera.zoom=Math.max(.15,camera.zoom/1.15);draw();}});
renderCausalControls();
loadFixture().then(resize).catch(e=>{status.textContent=e.message;});
