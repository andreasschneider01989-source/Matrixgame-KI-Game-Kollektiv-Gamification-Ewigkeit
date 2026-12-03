import test from "node:test";
import assert from "node:assert/strict";
import {
  DEFAULT_GRAVITATIONAL_CONSTANT,
  gravitationalAcceleration,
  gravitationalForceOnB,
  applyNewtonianGravity
} from "../src/newtonian-gravity.js";

const close = (actual, expected, relative = 1e-10) =>
  assert.ok(Math.abs(actual - expected) <= Math.max(Math.abs(expected) * relative, 1e-14), actual + " != " + expected);

test("pair force follows inverse-square magnitude and points toward source", () => {
  const a = { id: "A", massKg: 10, positionM: { x: 0, y: 0, z: 0 } };
  const b = { id: "B", massKg: 20, positionM: { x: 2, y: 0, z: 0 } };
  const f = gravitationalForceOnB(a, b);
  close(f.x, -DEFAULT_GRAVITATIONAL_CONSTANT * 10 * 20 / 4);
  close(f.y, 0);
});

test("pair force has equal and opposite reaction", () => {
  const a = { id: "A", massKg: 5, positionM: { x: 0, y: 0, z: 0 } };
  const b = { id: "B", massKg: 7, positionM: { x: 0, y: 3, z: 4 } };
  const f = gravitationalForceOnB(a, b);
  close(Math.hypot(f.x, f.y, f.z), DEFAULT_GRAVITATIONAL_CONSTANT * 35 / 25);
});

test("world gravity accumulates pair forces without mutating input", () => {
  const bodies = [
    { id: "A", massKg: 2, positionM: { x: 0, y: 0, z: 0 }, velocityMps: { x: 0, y: 0, z: 0 } },
    { id: "B", massKg: 3, positionM: { x: 10, y: 0, z: 0 }, velocityMps: { x: 0, y: 0, z: 0 } },
    { id: "C", massKg: 4, positionM: { x: 20, y: 0, z: 0 }, velocityMps: { x: 0, y: 0, z: 0 } }
  ];
  const result = applyNewtonianGravity(bodies);
  assert.equal(bodies[0].forceN, undefined);
  assert.ok(result[0].forceN.x > 0);
  assert.ok(result[2].forceN.x < 0);
  close(result.reduce((sum, b) => sum + b.forceN.x, 0), 0);
});

test("Earth surface point-mass estimate is reproducible from GM/r^2", () => {
  const earthMu = 3.98600435507e14;
  const meanRadius = 6_371_000;
  close(gravitationalAcceleration(earthMu, meanRadius), 9.820250, 2e-5);
});

test("coincident bodies and invalid constants are rejected", () => {
  const a = { id: "A", massKg: 1, positionM: { x: 0, y: 0, z: 0 } };
  const b = { id: "B", massKg: 1, positionM: { x: 0, y: 0, z: 0 } };
  assert.throws(() => gravitationalForceOnB(a, b), /coincident/);
  assert.throws(() => gravitationalForceOnB(a, b, -1), /positive/);
});

test("empty and single-body worlds remain valid", () => {
  assert.deepEqual(applyNewtonianGravity([]), []);
  const one = { id: "solo", massKg: 1, positionM: { x: 1, y: 2, z: 3 }, velocityMps: { x: 0, y: 0, z: 0 } };
  assert.equal(applyNewtonianGravity([one]).length, 1);
});
