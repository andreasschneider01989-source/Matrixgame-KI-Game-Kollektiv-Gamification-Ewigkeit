const DEFAULT_LIMITS = Object.freeze({ maxEvents: 50000, maxEdges: 100000 });
const ID_PATTERN = /^[A-Za-z_][A-Za-z0-9_]*$/;

function record(value) {
  return value !== null && typeof value === "object" && !Array.isArray(value);
}

function own(value, key) {
  if (!record(value)) return undefined;
  const descriptor = Object.getOwnPropertyDescriptor(value, key);
  return descriptor && Object.hasOwn(descriptor, "value") ? descriptor.value : undefined;
}

function fail(message) {
  throw new Error(message);
}

function nodeId(variableId, tick) {
  return variableId + "@" + tick;
}

function closeEnough(a, b) {
  return Math.abs(a - b) <= 1e-10 * Math.max(1, Math.abs(a), Math.abs(b));
}

/**
 * Convert a Causal State Engine event trace into a deterministic, renderer-neutral
 * graph. Edges mean "declared computational input to output", not empirical proof.
 */
export function buildCausalGraph(trace, options = {}) {
  const limits = { ...DEFAULT_LIMITS, ...options };
  if (Object.values(limits).some(value => !Number.isSafeInteger(value) || value < 1)) {
    fail("Graph limits must be positive safe integers.");
  }
  if (!record(trace)) fail("Causal trace must be an object.");
  const events = own(trace, "events");
  const causalEdges = own(trace, "causalEdges");
  if (!Array.isArray(events) || events.length > limits.maxEvents) {
    fail("Trace events must be an array within maxEvents.");
  }
  if (!Array.isArray(causalEdges) || causalEdges.length > limits.maxEdges) {
    fail("Trace causalEdges must be an array within maxEdges.");
  }

  const nodes = new Map();
  const seenEventIds = new Set();
  const expectedEdges = new Map();

  function addNode(variableId, tick, time, value, eventId) {
    if (typeof variableId !== "string" || !ID_PATTERN.test(variableId)
        || !Number.isSafeInteger(tick) || tick < 0
        || !Number.isFinite(time) || !Number.isFinite(value)) {
      fail("Causal graph node contains an invalid variable, tick, time or value.");
    }
    const id = nodeId(variableId, tick);
    const existing = nodes.get(id);
    if (existing) {
      if (!closeEnough(existing.value, value) || !closeEnough(existing.time, time)) {
        fail("Conflicting values or times for state node " + id + ".");
      }
      if (eventId) existing.eventIds.add(eventId);
      return id;
    }
    nodes.set(id, {
      id, variableId, tick, time, value, eventIds: new Set(eventId ? [eventId] : [])
    });
    return id;
  }

  for (const event of events) {
    if (!record(event)) fail("Each causal event must be an object.");
    const eventId = own(event, "eventId");
    const tick = own(event, "tick");
    const time = own(event, "time");
    const dt = own(event, "dt");
    const modelId = own(event, "modelId");
    const ruleId = own(event, "ruleId");
    const target = own(event, "target");
    const before = own(event, "before");
    const after = own(event, "after");
    const delta = own(event, "delta");
    const causes = own(event, "causes");

    if (typeof eventId !== "string" || !eventId.trim() || seenEventIds.has(eventId)) {
      fail("Causal event IDs must be unique non-empty strings.");
    }
    if (!Number.isSafeInteger(tick) || tick < 1 || !Number.isFinite(time)
        || !Number.isFinite(dt) || dt <= 0) fail("Causal event time fields are invalid.");
    if (typeof modelId !== "string" || !ID_PATTERN.test(modelId)
        || typeof ruleId !== "string" || !ID_PATTERN.test(ruleId)
        || typeof target !== "string" || !ID_PATTERN.test(target)) fail("Causal event identity fields are invalid.");
    if (![before, after, delta].every(Number.isFinite) || !closeEnough(after - before, delta)) {
      fail("Causal event delta does not match after - before.");
    }
    if (!Array.isArray(causes)) fail("Causal event causes must be an array.");

    seenEventIds.add(eventId);
    const sourceTick = tick - 1;
    addNode(target, sourceTick, time - dt, before, eventId);
    addNode(target, tick, time, after, eventId);

    for (const cause of causes) {
      if (!record(cause)) fail("Each causal input must be an object.");
      const variableId = own(cause, "variableId");
      const causeTick = own(cause, "sourceTick");
      const value = own(cause, "value");
      if (causeTick !== sourceTick) fail("Causal input tick must be exactly one tick before its event.");
      const from = addNode(variableId, causeTick, time - dt, value, eventId);
      const to = nodeId(target, tick);
      const key = eventId + "|" + from + "|" + to;
      if (expectedEdges.has(key)) fail("Duplicate causal input in event " + eventId + ".");
      expectedEdges.set(key, { eventId, from, to, ruleId, sourceValue: value, targetValue: after, delta });
    }
  }

  const edges = [];
  const seenEdges = new Set();
  for (const edge of causalEdges) {
    if (!record(edge)) fail("Each causal edge must be an object.");
    const eventId = own(edge, "eventId");
    const ruleId = own(edge, "ruleId");
    const from = own(edge, "from");
    const to = own(edge, "to");
    if (!record(from) || !record(to)) fail("Causal edge endpoints must be objects.");
    const fromVariable = own(from, "variableId");
    const fromTick = own(from, "tick");
    const toVariable = own(to, "variableId");
    const toTick = own(to, "tick");
    const key = eventId + "|" + nodeId(fromVariable, fromTick) + "|" + nodeId(toVariable, toTick);
    const expected = expectedEdges.get(key);
    if (!expected || expected.ruleId !== ruleId || seenEdges.has(key)) {
      fail("Causal edge does not match exactly one declared event input.");
    }
    seenEdges.add(key);
    edges.push({
      id: "edge:" + key,
      sourceNodeId: expected.from,
      targetNodeId: expected.to,
      eventId: expected.eventId,
      ruleId: expected.ruleId,
      sourceValue: expected.sourceValue,
      targetValue: expected.targetValue,
      delta: expected.delta
    });
  }
  if (seenEdges.size !== expectedEdges.size) fail("Causal trace is missing one or more declared input edges.");

  const orderedNodes = [...nodes.values()]
    .sort((a, b) => a.tick - b.tick || a.variableId.localeCompare(b.variableId))
    .map(node => ({ ...node, eventIds: [...node.eventIds].sort() }));
  edges.sort((a, b) => a.eventId.localeCompare(b.eventId) || a.sourceNodeId.localeCompare(b.sourceNodeId));

  return {
    schemaVersion: "matrixgame.causal-graph.v1",
    nodeCount: orderedNodes.length,
    edgeCount: edges.length,
    tickRange: events.length
      ? { min: Math.min(...events.map(event => own(event, "tick") - 1)), max: Math.max(...events.map(event => own(event, "tick"))) }
      : null,
    nodes: orderedNodes,
    edges
  };
}

/**
 * Adapt graph nodes to the read-only entity shape consumed by axis-mapping.js.
 * "value" has no declared physical unit in the event contract, so its unit stays blank.
 */
export function toAxisMappingSnapshot(graph) {
  if (!record(graph) || own(graph, "schemaVersion") !== "matrixgame.causal-graph.v1"
      || !Array.isArray(own(graph, "nodes"))) {
    fail("Expected a matrixgame.causal-graph.v1 graph.");
  }
  const nodes = own(graph, "nodes");
  if (!Array.isArray(nodes)) fail("Causal graph nodes must be an array.");
  return {
    schemaVersion: "matrixgame.causal-graph-snapshot.v1",
    entities: nodes.map(node => ({
      id: own(node, "id"),
      entityType: "CAUSAL_VARIABLE",
      variables: { time: own(node, "time"), value: own(node, "value"), tick: own(node, "tick") }
    })),
    variableDescriptors: [
      { id: "time", name: "Simulation time", unit: "s", description: "Simulation clock derived from the trace." },
      { id: "value", name: "Variable value", unit: "", description: "Unit is not declared by the causal event trace." },
      { id: "tick", name: "Tick", unit: "", description: "Discrete simulation iteration." }
    ]
  };
}
