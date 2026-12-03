import test from "node:test";
import assert from "node:assert/strict";
import { buildCausalGraphRenderPlan } from "../src/causal-graph-view.js";

const graph = {
  schemaVersion: "matrixgame.causal-graph.v1",
  nodes: [
    { id: "x@0", variableId: "x", tick: 0, time: 0, value: 1 },
    { id: "y@0", variableId: "y", tick: 0, time: 0, value: 2 },
    { id: "x@1", variableId: "x", tick: 1, time: 1, value: 3 },
    { id: "y@1", variableId: "y", tick: 1, time: 1, value: 4 }
  ],
  edges: [
    { id: "e1", sourceNodeId: "x@0", targetNodeId: "x@1" },
    { id: "e2", sourceNodeId: "y@0", targetNodeId: "x@1" },
    { id: "e3", sourceNodeId: "x@1", targetNodeId: "y@1" }
  ]
};

test("creates deterministic tick columns and variable rows", () => {
  const first = buildCausalGraphRenderPlan(graph);
  const second = buildCausalGraphRenderPlan(graph);
  assert.deepEqual(first, second);
  assert.deepEqual(first.variableRows, ["x", "y"]);
  assert.deepEqual(first.nodes.map(n => [n.id, n.x, n.y]), [
    ["x@0", 0, 0], ["y@0", 0, 112], ["x@1", 240, 0], ["y@1", 240, 112]
  ]);
});

test("filters nodes by tick and excludes edges with hidden endpoints", () => {
  const result = buildCausalGraphRenderPlan(graph, { minTick: 1, maxTick: 1 });
  assert.deepEqual(result.nodes.map(n => n.id), ["x@1", "y@1"]);
  assert.deepEqual(result.edges.map(e => e.id), ["e3"]);
});

test("supports view offsets and spacing without mutating graph", () => {
  const before = structuredClone(graph);
  const result = buildCausalGraphRenderPlan(graph, {
    minTick: 0, maxTick: 1, originX: 10, originY: 20, columnGap: 300, rowGap: 80
  });
  assert.equal(result.nodes.find(n => n.id === "x@1").x, 310);
  assert.equal(result.nodes.find(n => n.id === "y@0").y, 100);
  assert.deepEqual(graph, before);
});

test("rejects malformed graph and invalid time ranges", () => {
  assert.throws(() => buildCausalGraphRenderPlan({}), /Expected a valid/);
  assert.throws(() => buildCausalGraphRenderPlan(graph, { minTick: 2, maxTick: 1 }), /options/);
  assert.throws(() => buildCausalGraphRenderPlan(graph, { columnGap: 0 }), /options/);
});

test("empty graph produces a valid empty plan", () => {
  const result = buildCausalGraphRenderPlan({
    schemaVersion: "matrixgame.causal-graph.v1", nodes: [], edges: []
  });
  assert.equal(result.nodeCount, 0);
  assert.equal(result.edgeCount, 0);
});
