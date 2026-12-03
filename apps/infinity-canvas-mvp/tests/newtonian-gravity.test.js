import test from "node:test";
import assert from "node:assert/strict";
import {
  DEFAULT_GRAVITATIONAL_CONSTANT,
  gravitationalAcceleration,
  gravitationalForceOnB,
  applyNewtonianGravity,
  keplerPeriodSeconds
} from "../src/newtonian-gravity.js";

const close = (actual, expected, relative = 1e-10) =>
  assert.ok(Math.abs(actual - expected) <= Math.max(Math.abs(expected) * relative, 1e-14), actual + " != " + expected);

test("pair force follows inverse-square magnitude and points toward source", () => {
  const a = { id: "A", massKg: 10, positionM: { x: 0, y: 0, z: 0 } };
  const b = { id: "B", massKg: 20, positionM: { x: 2, y: 0, z: 0 } };
  const f = gravitationalForceOnB(a, b);
  close(f.x, -DEFAULT_GRAVITATIONAL_CONSTANT * 10 * 20 / 4);
  close(f.y, 0);
  const farther = gravitationalForceOnB(a, { ...b, positionM: { x: 4, y: 0, z: 0 } });
  close(Math.abs(f.x) / Math.abs(farther.x), 4);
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

test("Earth-Sun ideal two-body period matches the sidereal-year scale", () => {
  const sunMu = 1.3271244004127942e20;
  const earthMu = 3.98600435507e14;
  const semiMajorAxis = 149597870700;
  const days = keplerPeriodSeconds(sunMu + earthMu, semiMajorAxis) / 86400;
  close(days, 365.25635, 2e-7);
});

test("Earth-Moon ideal two-body period is a close but simplified lunar reference", () => {
  const earthMu = 3.98600435507e14;
  const moonMu = 4.902800118e12;
  const meanDistance = 384400000;
  const days = keplerPeriodSeconds(earthMu + moonMu, meanDistance) / 86400;
  close(days, 27.284606, 2e-7);
  assert.ok(Math.abs(days - 27.321661) / 27.321661 < 0.002,
    "The idealized two-body result should remain within 0.2% of the sidereal-month reference.");
});
