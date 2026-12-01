import test from "node:test";
import assert from "node:assert/strict";
import { readFile } from "node:fs/promises";
import { proposeSocialAction } from "./social-strategy-policy.mjs";
import { runSocialMatchup, runSocialStrategySuite, serializeSocialSuite } from "./repeated-interaction-simulation.mjs";

const scenario = JSON.parse(await readFile(new URL("./scenarios/repeated-dilemma-v1.json", import.meta.url), "utf8"));

test("Tit-for-Tat cooperates first and then copies the opponent", () => {
  assert.equal(proposeSocialAction("TIT_FOR_TAT", []), "COOPERATE");
  assert.equal(proposeSocialAction("TIT_FOR_TAT", [{ selfAction: "COOPERATE", opponentAction: "DEFECT" }]), "DEFECT");
});

test("Forgiver retaliates once and then returns to cooperation", () => {
  const history = [
    { selfAction: "COOPERATE", opponentAction: "DEFECT" },
    { selfAction: "DEFECT", opponentAction: "DEFECT" }
  ];
  assert.equal(proposeSocialAction("FORGIVER", history), "COOPERATE");
});

test("Defector always withholds cooperation", () => {
  assert.equal(proposeSocialAction("DEFECTOR", []), "DEFECT");
  assert.equal(proposeSocialAction("DEFECTOR", [{ selfAction: "DEFECT", opponentAction: "COOPERATE" }]), "DEFECT");
});

test("mutual cooperation shares resources and preserves positive energy", () => {
  const result = runSocialMatchup(scenario, "TIT_FOR_TAT", "TIT_FOR_TAT");
  assert.equal(result.metrics.resourcesShared, result.roundsPlayed);
  assert.equal(result.metrics.cooperationRate, 1);
  assert.equal(result.metrics.mutualSurvival, true);
  assert.equal(result.metrics.A.energyBalanceDelta, 0);
  assert.equal(result.metrics.B.energyBalanceDelta, 0);
});

test("defection against a cooperative agent is recorded as withheld resource", () => {
  const result = runSocialMatchup(scenario, "TIT_FOR_TAT", "DEFECTOR");
  assert.ok(result.metrics.resourcesWithheld > 0);
  assert.ok(result.metrics.cooperationRate < 1);
});

test("suite includes all six unique unordered matchups", () => {
  assert.equal(runSocialStrategySuite(scenario).matchups.length, 6);
});

test("suite replay is byte-equivalent", () => {
  const a = serializeSocialSuite(runSocialStrategySuite(scenario));
  const b = serializeSocialSuite(runSocialStrategySuite(scenario));
  assert.equal(a, b);
});

test("invalid history is rejected", () => {
  assert.throws(() => proposeSocialAction("TIT_FOR_TAT", [{ selfAction: "BAD", opponentAction: "COOPERATE" }]), /History entries/);
});

test("scenario fixture is not mutated", () => {
  const before = JSON.stringify(scenario);
  runSocialStrategySuite(scenario);
  assert.equal(JSON.stringify(scenario), before);
});

test("energy accounting balances for every matchup, including depletion and overflow", () => {
  for (const result of runSocialStrategySuite(scenario).matchups) {
    assert.equal(result.metrics.A.energyBalanceDelta, 0, result.policies.A + "/" + result.policies.B + " player A");
    assert.equal(result.metrics.B.energyBalanceDelta, 0, result.policies.A + "/" + result.policies.B + " player B");
  }
});

test("swapping player order preserves symmetric payoff outcomes", () => {
  const forward = runSocialMatchup(scenario, "TIT_FOR_TAT", "DEFECTOR");
  const reverse = runSocialMatchup(scenario, "DEFECTOR", "TIT_FOR_TAT");
  assert.equal(forward.roundsPlayed, reverse.roundsPlayed);
  assert.equal(forward.final.energyA, reverse.final.energyB);
  assert.equal(forward.final.energyB, reverse.final.energyA);
  assert.equal(forward.metrics.cooperationRate, reverse.metrics.cooperationRate);
  assert.equal(forward.metrics.resourcesShared, reverse.metrics.resourcesShared);
  assert.equal(forward.metrics.resourcesWithheld, reverse.metrics.resourcesWithheld);
});
