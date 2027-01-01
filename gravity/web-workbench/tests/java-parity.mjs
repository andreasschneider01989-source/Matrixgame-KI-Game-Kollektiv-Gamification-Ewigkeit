import assert from "node:assert/strict";
import { spawnSync } from "node:child_process";
import { measure, preset, step } from "../gravity-engine.mjs";

const steps = 12566;
const java = spawnSync("java", [
  "-cp", "../build", "gravity.GravitySnapshotCli", String(steps)
], { encoding: "utf8" });

if (java.error) throw java.error;
assert.equal(java.status, 0, "Java exporter failed: " + java.stderr);
const javaSnapshot = JSON.parse(java.stdout);
assert.equal(javaSnapshot.schemaVersion, 1);
assert.equal(javaSnapshot.steps, steps);

const scenario = preset("binary");
let browserState = scenario.state;
for (let index = 0; index < steps; index += 1) {
  browserState = step(browserState, scenario.config);
}
const browserMetrics = measure(browserState, scenario.config, measure(scenario.state, scenario.config).total);

function close(actual, expected, label, tolerance = 2e-12) {
  const difference = Math.abs(actual - expected);
  const allowed = tolerance * Math.max(1, Math.abs(actual), Math.abs(expected));
  assert.ok(difference <= allowed, label + ": difference " + difference + " exceeds " + allowed);
}

close(javaSnapshot.state.time, browserState.time, "simulation time");
assert.equal(javaSnapshot.state.bodies.length, browserState.bodies.length);
for (let index = 0; index < browserState.bodies.length; index += 1) {
  const expected = browserState.bodies[index];
  const actual = javaSnapshot.state.bodies[index];
  assert.equal(actual.id, expected.id);
  close(actual.mass, expected.mass, expected.id + " mass");
  for (const axis of ["x", "y", "z"]) {
    close(actual.position[axis], expected.position[axis], expected.id + " position." + axis);
    close(actual.velocity[axis], expected.velocity[axis], expected.id + " velocity." + axis);
  }
}
close(javaSnapshot.metrics.kinetic, browserMetrics.kinetic, "kinetic energy");
close(javaSnapshot.metrics.potential, browserMetrics.potential, "potential energy");
close(javaSnapshot.metrics.total, browserMetrics.total, "total energy");
close(javaSnapshot.metrics.momentum, browserMetrics.momentum, "momentum");
close(javaSnapshot.metrics.minDistance, browserMetrics.minDistance, "minimum distance");
close(javaSnapshot.metrics.energyDrift, browserMetrics.energyDrift, "relative energy drift");

process.stdout.write(
  "Java ↔ Browser parity: PASS (" + steps + " steps; max relative/absolute tolerance 2e-12).\\n"
);
