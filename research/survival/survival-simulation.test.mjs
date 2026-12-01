import test from "node:test";
import assert from "node:assert/strict";
import { readFile } from "node:fs/promises";
import { runSurvivalComparison, serializeComparison } from "./survival-simulation.mjs";

const scenario = JSON.parse(await readFile(
  new URL("./scenarios/corridor-forage-v1.json", import.meta.url), "utf8"));

test("all policies start from identical initial conditions", () => {
  const result = runSurvivalComparison(scenario);
  for (const entry of result.results) assert.deepEqual(entry.initial, { x: 2, y: 3, energy: 6 });
});

test("comparison replay is deterministic", () => {
  assert.equal(serializeComparison(runSurvivalComparison(scenario)), serializeComparison(runSurvivalComparison(scenario)));
});

test("always-wait baseline consumes energy and eventually depletes", () => {
  const entry = runSurvivalComparison(scenario).results.find(item => item.policy === "ALWAYS_WAIT");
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
  const entry = runSurvivalComparison({ ...scenario, visionRadius: 0 },
    { policies: ["PERCEPTION_GATED"] }).results[0];
  assert.equal(entry.metrics.resourcesCollected, 0);
  assert.equal(entry.metrics.waits, entry.metrics.ticks);
});

test("result carries versioned provenance and policy configuration", () => {
  const result = runSurvivalComparison(scenario);
  assert.equal(result.schemaVersion, "1.0.0");
  assert.equal(result.experiment, "LIFE_QUEST_013");
  assert.equal(result.scenario.seed, 42);
  assert.deepEqual(result.policyConfig.policies, ["BLIND_FORAGER", "ALWAYS_WAIT", "PERCEPTION_GATED"]);
});

test("scenario validation rejects out-of-bounds resources", () => {
  assert.throws(() => runSurvivalComparison({ ...scenario, resources: [{ id: "bad", x: 99, y: 0, energy: 1 }] }), /Resources require/);
});

test("world fixture is not mutated by a comparison", () => {
  const before = JSON.stringify(scenario);
  runSurvivalComparison(scenario);
  assert.equal(JSON.stringify(scenario), before);
});

test("energy accounting balances exactly, including overflow at the energy cap", () => {
  for (const entry of runSurvivalComparison(scenario).results) {
    assert.equal(entry.metrics.energyBalanceDelta, 0, entry.policy);
    assert.ok(entry.metrics.energyOverflow >= 0);
  }
});

test("insufficient energy cannot create negative energy or move", () => {
  const tiny = {
    ...scenario,
    startEnergy: 1,
    maxEnergy: 1,
    resources: [{ id: "nearby", x: 3, y: 3, energy: 4 }],
    costs: { move: 2, wait: 1, collect: 1 }
  };
  const entry = runSurvivalComparison(tiny, {
    policies: ["PERCEPTION_GATED"], energyReserve: 0
  }).results[0];
  assert.equal(entry.final.energy, 0);
  assert.equal(entry.metrics.moves, 0);
  assert.equal(entry.metrics.insufficientEnergyActions, 1);
  assert.equal(entry.metrics.energyBalanceDelta, 0);
});
