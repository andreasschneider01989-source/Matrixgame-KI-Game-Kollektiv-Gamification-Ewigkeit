import test from "node:test";
import assert from "node:assert/strict";
import { readFile } from "node:fs/promises";
import { runSurvivalComparison, serializeComparison } from "./survival-simulation.mjs";

const scenario = JSON.parse(await readFile(
  new URL("./scenarios/corridor-forage-v1.json", import.meta.url), "utf8"));

test("all policies start from identical initial conditions", () => {
  const result = runSurvivalComparison(scenario);
  for (const entry of result.results) {
    assert.deepEqual(entry.initial, { x: 2, y: 3, energy: 6 });
  }
});

test("comparison replay is deterministic", () => {
  const first = serializeComparison(runSurvivalComparison(scenario));
  const second = serializeComparison(runSurvivalComparison(scenario));
  assert.equal(first, second);
});

test("always-wait baseline consumes energy and eventually depletes", () => {
  const result = runSurvivalComparison(scenario);
  const entry = result.results.find(item => item.policy === "ALWAYS_WAIT");
  assert.equal(entry.termination, "ENERGY_DEPLETED");
  assert.equal(entry.metrics.resourcesCollected, 0);
  assert.equal(entry.metrics.waits, entry.metrics.ticks);
});

test("foraging policies collect resources in the corridor", () => {
  const result = runSurvivalComparison(scenario);
  for (const policy of ["BLIND_FORAGER", "PERCEPTION_GATED"]) {
    const entry = result.results.find(item => item.policy === policy);
    assert.ok(entry.metrics.resourcesCollected > 0, policy + " should collect resources");
    assert.ok(entry.metrics.energyGained > 0);
  }
});

test("perception-gated policy acts only on visible resources", () => {
  const narrow = { ...scenario, visionRadius: 0 };
  const result = runSurvivalComparison(narrow, { policies: ["PERCEPTION_GATED"] });
  const entry = result.results[0];
  assert.equal(entry.metrics.resourcesCollected, 0);
  assert.equal(entry.metrics.waits, entry.metrics.ticks);
});

test("result carries versioned provenance and policy configuration", () => {
  const result = runSurvivalComparison(scenario);
  assert.equal(result.schemaVersion, "1.0.0");
  assert.equal(result.experiment, "LIFE_QUEST_013");
  assert.equal(result.scenario.seed, 42);
  assert.deepEqual(result.policyConfig.policies,
    ["BLIND_FORAGER", "ALWAYS_WAIT", "PERCEPTION_GATED"]);
});

test("scenario validation rejects out-of-bounds resources", () => {
  const invalid = { ...scenario, resources: [{ id: "bad", x: 99, y: 0, energy: 1 }] };
  assert.throws(() => runSurvivalComparison(invalid), /Resources require/);
});

test("world fixture is not mutated by a comparison", () => {
  const before = JSON.stringify(scenario);
  runSurvivalComparison(scenario);
  assert.equal(JSON.stringify(scenario), before);
});
