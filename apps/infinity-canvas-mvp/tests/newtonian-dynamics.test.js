import test from "node:test";
import assert from "node:assert/strict";
import { applyForce, applyPairForce, stepNewtonianWorld } from "../src/newtonian-dynamics.js";

const body = (id, overrides = {}) => ({
  id, massKg: 2,
  positionM: { x: 0, y: 0, z: 0 },
  velocityMps: { x: 0, y: 0, z: 0 },
  forceN: { x: 0, y: 0, z: 0 },
  ...overrides
});

test("Newton I: zero net force preserves uniform velocity", () => {
  const initial = body("a", { velocityMps: { x: 3, y: -2, z: 1 } });
  const next = stepNewtonianWorld([initial], 0.5).bodies[0];
  assert.deepEqual(next.velocityMps, initial.velocityMps);
  assert.deepEqual(next.positionM, { x: 1.5, y: -1, z: 0.5 });
});

test("Newton II: F = m*a and semi-implicit position update", () => {
  const initial = applyForce(body("a"), { x: 10, y: 0, z: 0 });
  const next = stepNewtonianWorld([initial], 0.5).bodies[0];
  assert.deepEqual(next.accelerationMps2, { x: 5, y: 0, z: 0 });
  assert.deepEqual(next.velocityMps, { x: 2.5, y: 0, z: 0 });
  assert.deepEqual(next.positionM, { x: 1.25, y: 0, z: 0 });
  assert.deepEqual(next.forceN, { x: 0, y: 0, z: 0 });
  assert.deepEqual(next.lastNetForceN, { x: 10, y: 0, z: 0 });
});

test("Newton III: pair interaction applies equal and opposite forces", () => {
  const a = body("a"), b = body("b", { massKg: 5 });
  const pair = applyPairForce(a, b, { x: 12, y: -4, z: 2 });
  assert.deepEqual(pair.bodyA.forceN, { x: -12, y: 4, z: -2 });
  assert.deepEqual(pair.bodyB.forceN, { x: 12, y: -4, z: 2 });
  const total = stepNewtonianWorld([pair.bodyA, pair.bodyB], 0.1).bodies;
  const momentumX = total.reduce((sum, item) => sum + item.massKg * item.velocityMps.x, 0);
  const momentumY = total.reduce((sum, item) => sum + item.massKg * item.velocityMps.y, 0);
  const momentumZ = total.reduce((sum, item) => sum + item.massKg * item.velocityMps.z, 0);
  assert.ok(Math.abs(momentumX) < 1e-12);
  assert.ok(Math.abs(momentumY) < 1e-12);
  assert.ok(Math.abs(momentumZ) < 1e-12);
});

test("force accumulation is additive and inputs are immutable", () => {
  const initial = body("a");
  const once = applyForce(initial, { x: 2, y: 0, z: 0 });
  const twice = applyForce(once, { x: 3, y: 0, z: 0 });
  assert.equal(twice.forceN.x, 5);
  assert.equal(initial.forceN.x, 0);
});

test("static bodies do not move but may participate in a reaction pair", () => {
  const a = body("anchor", { isStatic: true });
  const b = body("free");
  const pair = applyPairForce(a, b, { x: 4, y: 0, z: 0 });
  const next = stepNewtonianWorld([pair.bodyA, pair.bodyB], 1).bodies;
  assert.deepEqual(next[0].positionM, { x: 0, y: 0, z: 0 });
  assert.deepEqual(next[0].velocityMps, { x: 0, y: 0, z: 0 });
  assert.deepEqual(next[1].velocityMps, { x: 2, y: 0, z: 0 });
});

test("rejects invalid time steps, masses, duplicate ids and self-interactions", () => {
  assert.throws(() => stepNewtonianWorld([body("a")], 0), RangeError);
  assert.throws(() => stepNewtonianWorld([body("a", { massKg: 0 })], 1), TypeError);
  assert.throws(() => stepNewtonianWorld([body("a"), body("a")], 1), /unique/);
  assert.throws(() => applyPairForce(body("a"), body("a"), { x: 1, y: 0, z: 0 }), /different ids/);
});
