import test from "node:test";
import assert from "node:assert/strict";
import { createWorldGridRenderPlan } from "../src/world-snapshot-grid.js";

const snapshot = {
  grid: { width: 3, height: 3, rows: ["###", "#.#", "#E#"] },
  entities: [
    { id: "PLAYER", entityType: "PLAYER", gridPosition: { x: 1, y: 1 } },
    { id: "EXIT", entityType: "EXIT", gridPosition: { x: 1, y: 2 } }
  ]
};

test("grid render plan maps every supported tile deterministically", () => {
  const plan = createWorldGridRenderPlan(snapshot, 90, 60);
  assert.equal(plan.gridWidth, 3);
  assert.equal(plan.gridHeight, 3);
  assert.equal(plan.cellSize, 20);
  assert.equal(plan.tiles.length, 9);
  assert.equal(plan.tiles[4].kind, "empty");
  assert.equal(plan.tiles[7].kind, "exit");
  assert.deepEqual(plan.entities[0], { id: "PLAYER", entityType: "PLAYER", x: 1, y: 1 });
});

test("grid rendering plan does not mutate snapshot data", () => {
  const before = structuredClone(snapshot);
  createWorldGridRenderPlan(snapshot);
  assert.deepEqual(snapshot, before);
});

test("unknown tiles, malformed dimensions and out-of-bounds entities are rejected", () => {
  assert.throws(() => createWorldGridRenderPlan({
    ...snapshot, grid: { width: 1, height: 1, rows: ["?"] }
  }), /Unsupported tile symbol/);
  assert.throws(() => createWorldGridRenderPlan({
    ...snapshot, grid: { width: 3, height: 3, rows: ["##", "#.#", "#E#"] }
  }), /dimensions/);
  assert.throws(() => createWorldGridRenderPlan({
    ...snapshot,
    entities: [{ id: "PLAYER", entityType: "PLAYER", gridPosition: { x: 3, y: 1 } }]
  }), /out-of-bounds/);
});

test("fractional coordinates and invalid preview bounds are rejected", () => {
  assert.throws(() => createWorldGridRenderPlan({
    ...snapshot,
    entities: [{ id: "PLAYER", entityType: "PLAYER", gridPosition: { x: 1.5, y: 1 } }]
  }), /out-of-bounds/);
  assert.throws(() => createWorldGridRenderPlan(snapshot, 0, 60), /positive finite/);
});
