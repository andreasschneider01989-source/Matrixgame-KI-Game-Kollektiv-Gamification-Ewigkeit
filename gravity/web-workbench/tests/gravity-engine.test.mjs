import test from "node:test";
import assert from "node:assert/strict";
import { accelerations, measure, preset, step, buildSnapshot, validateState } from "../gravity-engine.mjs";
import { evaluateSimulation } from "../decision-engine.mjs";

test("equal binary masses have symmetric acceleration of magnitude 0.25", () => {
  const scenario = preset("binary");
  const a = accelerations(scenario.state.bodies, scenario.config);
  assert.ok(Math.abs(a[0].x - 0.25) < 1e-14);
  assert.ok(Math.abs(a[1].x + 0.25) < 1e-14);
  assert.ok(Math.abs(a[0].y + a[1].y) < 1e-14);
});

test("velocity-Verlet retains binary energy over one orbit within reference tolerance", () => {
  const scenario = preset("binary");
  const baseline = measure(scenario.state, scenario.config).total;
  let state = scenario.state;
  for (let i = 0; i < 12566; i += 1) state = step(state, scenario.config);
  const measured = measure(state, scenario.config, baseline);
  assert.ok(Math.abs(measured.minDistance - 2) < 2e-5);
  assert.ok(measured.energyDrift < 2e-8, "energy drift was " + measured.energyDrift);
});

test("momentum is conserved to floating point tolerance in binary scenario", () => {
  const scenario = preset("binary");
  let state = scenario.state;
  for (let i = 0; i < 2000; i += 1) state = step(state, scenario.config);
  assert.ok(measure(state, scenario.config).momentum < 1e-12);
});

test("unsoftened coincident bodies are rejected", () => {
  const scenario = preset("binary");
  const invalid = structuredClone(scenario.state);
  invalid.bodies[1].position = structuredClone(invalid.bodies[0].position);
  assert.throws(() => accelerations(invalid.bodies, scenario.config), /positive softening/);
});

test("state validation rejects duplicate IDs", () => {
  const scenario = preset("binary");
  scenario.state.bodies[1].id = scenario.state.bodies[0].id;
  assert.throws(() => validateState(scenario.state), /duplicate body id/);
});

test("snapshot declares model units and independent Java parity status", () => {
  const scenario = preset("binary");
  const metrics = measure(scenario.state, scenario.config);
  const snapshot = buildSnapshot(scenario.state, scenario.config, metrics, "binary");
  assert.equal(snapshot.schemaVersion, 1);
  assert.equal(snapshot.units.system, "MODEL");
  assert.match(snapshot.provenance.parityStatus, /binary baseline CI parity verified/);
});

test("single-body state has no pair distance and remains valid for decisions", () => {
  const scenario = preset("binary");
  const single = {
    time: 0,
    bodies: [{
      id: "solo", mass: 2,
      position: { x: 0, y: 0, z: 0 },
      velocity: { x: 0.1, y: 0, z: 0 }
    }]
  };
  const metrics = measure(single, scenario.config);
  assert.equal(metrics.minDistance, null);
  const decision = evaluateSimulation(metrics, scenario.config);
  assert.equal(decision.status, "CONTINUE");
});

test("decision rules recommend reducing dt when energy drift exceeds threshold", () => {
  const result = evaluateSimulation(
    { total: -1, energyDrift: 0.01, momentum: 0, minDistance: 1 },
    { G: 1, softening: 0, dt: 0.01 },
    { driftLimit: 1e-4 }
  );
  assert.equal(result.status, "REVIEW");
  assert.equal(result.action, "halve-dt");
});
