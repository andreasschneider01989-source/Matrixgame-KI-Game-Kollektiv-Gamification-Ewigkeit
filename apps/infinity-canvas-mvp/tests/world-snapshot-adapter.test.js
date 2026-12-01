import test from "node:test";
import assert from "node:assert/strict";
import { adaptWorldSnapshot } from "../src/world-snapshot-adapter.js";
import { validateDocument } from "../src/model.js";

const snapshot = {
  schemaVersion: "matrixgame.world-snapshot.v1",
  snapshotId: "boulderdash-seed-7-tick-0",
  modelVersion: "boulderdash-game-model-phase-3",
  scenarioId: "boulderdash-seed-7-12x10",
  epistemicStatus: "MODEL",
  tick: 0,
  configuration: { width: 3, height: 3, seed: 7 },
  status: { score: 0, gameOver: false },
  grid: { width: 3, height: 3, rows: ["###", "#.#", "###"] },
  entities: [
    { id: "PLAYER", entityType: "PLAYER", gridPosition: { x: 1, y: 1 }, variables: { energy: 1 } },
    { id: "EXIT", entityType: "EXIT", gridPosition: { x: 1, y: 1 }, variables: {} }
  ],
  units: { gridPosition: "GRID_CELL" },
  provenance: { source: "synthetic-test-fixture", seed: 7 }
};

test("WorldSnapshot adapts to one valid Canvas SimulationRun object", () => {
  const doc = adaptWorldSnapshot(snapshot);
  assert.deepEqual(validateDocument(doc), []);
  assert.equal(doc.objects.length, 1);
  assert.equal(doc.objects[0].type, "SimulationRun");
  assert.equal(doc.objects[0].status, "READ_ONLY");
  assert.equal(doc.objects[0].snapshot.snapshotId, snapshot.snapshotId);
  assert.equal(doc.extensions["x-matrixgame-canonicalStateReadOnly"], true);
});

test("canonical grid coordinates remain separate from Canvas layout coordinates", () => {
  const doc = adaptWorldSnapshot(snapshot, { x: 140, y: -25 });
  const object = doc.objects[0];
  assert.deepEqual({ x: object.x, y: object.y }, { x: 140, y: -25 });
  assert.deepEqual(object.snapshot.entities[0].gridPosition, { x: 1, y: 1 });
  assert.equal(object.snapshot.grid.rows[1], "#.#");
});

test("adapter does not mutate the source snapshot", () => {
  const before = structuredClone(snapshot);
  adaptWorldSnapshot(snapshot, { x: 50, y: 80 });
  assert.deepEqual(snapshot, before);
});

test("unsupported schema, malformed grid and invalid entity positions are rejected", () => {
  assert.throws(() => adaptWorldSnapshot({ ...snapshot, schemaVersion: "v0" }), /Unsupported/);
  assert.throws(() => adaptWorldSnapshot({
    ...snapshot, grid: { width: 4, height: 3, rows: ["###", "#.#", "###"] }
  }), /grid dimensions/);
  assert.throws(() => adaptWorldSnapshot({
    ...snapshot,
    entities: [{ id: "PLAYER", entityType: "PLAYER", gridPosition: { x: NaN, y: 1 } }]
  }), /finite grid position/);
});

test("invalid layout coordinates are rejected", () => {
  assert.throws(() => adaptWorldSnapshot(snapshot, { x: Infinity, y: 0 }), /layout coordinates/);
});
