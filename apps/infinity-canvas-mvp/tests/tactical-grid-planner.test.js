import test from "node:test";
import assert from "node:assert/strict";
import { findTacticalRoute } from "../src/tactical-grid-planner.js";

function plan(rows) {
  const kinds = { "#": "rock", ".": "empty", d: "dirt", G: "gem", E: "exit" };
  return {
    gridWidth: rows[0].length,
    gridHeight: rows.length,
    tiles: rows.flatMap((row, y) => [...row].map((symbol, x) => ({
      x, y, symbol, kind: kinds[symbol]
    })))
  };
}

test("finds a deterministic minimum-cost route on open terrain", () => {
  const grid = plan(["....", "....", "...."]);
  const route = findTacticalRoute(grid, { x: 0, y: 1 }, { x: 3, y: 1 });
  assert.equal(route.cost, 3);
  assert.equal(route.steps, 3);
  assert.deepEqual(route.path, [
    { x: 0, y: 1 }, { x: 1, y: 1 }, { x: 2, y: 1 }, { x: 3, y: 1 }
  ]);
});

test("dirt has a higher planning cost than a clear detour", () => {
  const grid = plan([".....", ".....", "..d.."]);
  const route = findTacticalRoute(grid, { x: 0, y: 1 }, { x: 4, y: 1 });
  assert.equal(route.cost, 6);
  assert.equal(route.steps, 6);
  assert.ok(route.path.every(point => !(point.x === 2 && point.y === 1)));
});

test("rock blocks routes and unreachable goals return null", () => {
  const grid = plan([".#.", "###", "..."]);
  assert.equal(findTacticalRoute(grid, { x: 0, y: 0 }, { x: 2, y: 0 }), null);
  assert.equal(findTacticalRoute(grid, { x: 0, y: 0 }, { x: 1, y: 0 }), null);
});

test("tie breaking is stable and start equals goal has zero cost", () => {
  const grid = plan(["...", "...", "..."]);
  const first = findTacticalRoute(grid, { x: 1, y: 1 }, { x: 2, y: 2 });
  const second = findTacticalRoute(grid, { x: 1, y: 1 }, { x: 2, y: 2 });
  assert.deepEqual(first, second);
  assert.deepEqual(first.path, [
    { x: 1, y: 1 }, { x: 1, y: 0 }, { x: 2, y: 0 }, { x: 2, y: 1 }, { x: 2, y: 2 }
  ]);
  assert.deepEqual(findTacticalRoute(grid, { x: 1, y: 1 }, { x: 1, y: 1 }),
    { path: [{ x: 1, y: 1 }], cost: 0, steps: 0 });
});

test("rejects invalid coordinates and does not mutate the render plan", () => {
  const grid = plan(["...", "..."]);
  const before = structuredClone(grid);
  assert.throws(() => findTacticalRoute(grid, { x: -1, y: 0 }, { x: 2, y: 1 }), /in bounds/);
  assert.throws(() => findTacticalRoute(grid, { x: 0, y: 0 }, { x: 2.5, y: 1 }), /in bounds/);
  findTacticalRoute(grid, { x: 0, y: 0 }, { x: 2, y: 1 });
  assert.deepEqual(grid, before);
});
