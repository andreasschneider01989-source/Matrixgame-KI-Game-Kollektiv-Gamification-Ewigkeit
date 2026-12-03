import test from "node:test";
import assert from "node:assert/strict";
import { discoverNumericVariables, projectSnapshotVariables } from "../src/axis-mapping.js";

const snapshot = {
  entities: [
    { id: "a", entityType: "AGENT", variables: { energy: 10, motivation: 2, label: "x" } },
    { id: "b", entityType: "AGENT", variables: { energy: 20, motivation: 8 } },
    { id: "c", entityType: "RESOURCE", variables: { energy: -10, motivation: 5 } },
    { id: "d", entityType: "AGENT", variables: { energy: null, motivation: 1 } }
  ]
};

test("discovers numeric variables and ignores strings", () => {
  assert.deepEqual(discoverNumericVariables(snapshot).map(item => item.id), ["energy", "motivation"]);
});

test("projects values deterministically and preserves negative domains", () => {
  const mapping = { xVariable: "energy", yVariable: "motivation", scaleMode: "LINEAR" };
  const first = projectSnapshotVariables(snapshot, mapping, 400, 300);
  const second = projectSnapshotVariables(snapshot, mapping, 400, 300);
  assert.deepEqual(first, second);
  assert.equal(first.visibleCount, 3);
  assert.equal(first.missingOrInvalid, 1);
  assert.equal(first.xDomain.min, -10);
  assert.equal(first.xDomain.max, 20);
  assert.ok(first.points.every(point => point.screenX >= 42 && point.screenX <= 358));
});

test("constant domains expand safely", () => {
  const result = projectSnapshotVariables({
    entities: [{ id: "one", variables: { x: 5, y: 5 } }, { id: "two", variables: { x: 5, y: 5 } }]
  }, { xVariable: "x", yVariable: "y" }, 300, 200);
  assert.ok(result.xDomain.min < 5 && result.xDomain.max > 5);
  assert.ok(result.yDomain.min < 5 && result.yDomain.max > 5);
});

test("empty or invalid data is reported without fabricated points", () => {
  const result = projectSnapshotVariables({
    entities: [{ id: "one", variables: { x: NaN, y: 2 } }]
  }, { xVariable: "x", yVariable: "y" }, 300, 200);
  assert.deepEqual(result.points, []);
  assert.equal(result.missingOrInvalid, 1);
  assert.equal(result.visibleCount, 0);
});

test("rejects unsupported scale and invalid dimensions", () => {
  assert.throws(() => projectSnapshotVariables(snapshot, {
    xVariable: "energy", yVariable: "motivation", scaleMode: "LOG"
  }, 300, 200), /Only LINEAR/);
  assert.throws(() => projectSnapshotVariables(snapshot, {
    xVariable: "energy", yVariable: "motivation"
  }, 50, 20), /dimensions/);
});

test("projection does not mutate canonical snapshot", () => {
  const before = structuredClone(snapshot);
  projectSnapshotVariables(snapshot, { xVariable: "energy", yVariable: "motivation" }, 400, 300);
  assert.deepEqual(snapshot, before);
});

test("uses declared variable names and units without guessing units", () => {
  const described = {
    ...snapshot,
    variableDescriptors: [{ id: "energy", name: "Energy", unit: "J" }]
  };
  const energy = discoverNumericVariables(described).find(item => item.id === "energy");
  assert.equal(energy.name, "Energy");
  assert.equal(energy.unit, "J");
  const motivation = discoverNumericVariables(described).find(item => item.id === "motivation");
  assert.equal(motivation.unit, "");
});
