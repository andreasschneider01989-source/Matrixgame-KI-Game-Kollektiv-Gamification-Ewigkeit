/**
 * Deterministic, renderer-neutral layout for the causal graph Canvas layer.
 * Coordinates are view-space hints, never simulation-world coordinates.
 */
export function buildCausalGraphRenderPlan(graph, options = {}) {
  if (!graph || typeof graph !== "object" || Array.isArray(graph)
      || graph.schemaVersion !== "matrixgame.causal-graph.v1"
      || !Array.isArray(graph.nodes) || !Array.isArray(graph.edges)) {
    throw new Error("Expected a valid matrixgame.causal-graph.v1 graph.");
  }
  const minTick = options.minTick ?? 0;
  const maxTick = options.maxTick ?? Number.MAX_SAFE_INTEGER;
  const columnGap = options.columnGap ?? 240;
  const rowGap = options.rowGap ?? 112;
  const originX = options.originX ?? 0;
  const originY = options.originY ?? 0;
  if (![minTick, maxTick, columnGap, rowGap, originX, originY].every(Number.isFinite)
      || !Number.isSafeInteger(minTick) || !Number.isSafeInteger(maxTick)
      || minTick < 0 || maxTick < minTick || columnGap <= 0 || rowGap <= 0) {
    throw new Error("Causal graph view options are invalid.");
  }

  const filtered = graph.nodes.filter(node => node.tick >= minTick && node.tick <= maxTick);
  const variables = [...new Set(filtered.map(node => node.variableId))].sort();
  const variableRows = new Map(variables.map((id, index) => [id, index]));
  const nodes = filtered.map(node => ({
    ...node,
    x: originX + node.tick * columnGap,
    y: originY + variableRows.get(node.variableId) * rowGap,
    label: node.variableId + " = " + Number(node.value).toPrecision(5),
    variableRow: variableRows.get(node.variableId)
  }));
  const visibleIds = new Set(nodes.map(node => node.id));
  const edges = graph.edges
    .filter(edge => visibleIds.has(edge.sourceNodeId) && visibleIds.has(edge.targetNodeId))
    .map(edge => ({ ...edge }))
    .sort((a, b) => a.id.localeCompare(b.id));

  return {
    schemaVersion: "matrixgame.causal-graph-render-plan.v1",
    tickRange: { min: minTick, max: maxTick },
    variableRows: variables,
    nodes,
    edges,
    nodeCount: nodes.length,
    edgeCount: edges.length
  };
}
