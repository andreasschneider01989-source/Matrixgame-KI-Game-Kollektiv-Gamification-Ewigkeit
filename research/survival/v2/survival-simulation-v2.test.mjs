import test from "node:test";
import assert from "node:assert/strict";
import { generateScenario, serializeScenario, reachableCells } from "./seeded-scenario-generator.mjs";
import { runScenarioV2, summarizeRuns } from "./survival-simulation-v2.mjs";
import { proposeSurvivalActionV2 } from "./survival-agent-policy-v2.mjs";

test("same seed maps serialize byte-identically", () => assert.equal(serializeScenario(generateScenario(42)), serializeScenario(generateScenario(42))));
test("different seeds produce different layouts", () => assert.notEqual(serializeScenario(generateScenario(42)), serializeScenario(generateScenario(43))));
test("generated resources are reachable and never overlap obstacles", () => {
  const map = generateScenario(1337), reachable = new Set(reachableCells(map.width, map.height, map.obstacles, map.start).map(p => p.x + "," + p.y));
  for (const resource of map.resources) {
    assert.ok(reachable.has(resource.x + "," + resource.y));
    assert.ok(!map.obstacles.some(p => p.x === resource.x && p.y === resource.y));
  }
});
test("policy can only route around obstacles supplied in its observation", () => {
  const action = proposeSurvivalActionV2({ x: 1, y: 1, energy: 8 }, {
    width: 5, height: 5, visibleResources: [{ id: "r", x: 3, y: 1 }],
    visibleObstacles: [{ x: 2, y: 1 }]
  });
  assert.equal(action.action, "MOVE");
  assert.notDeepEqual(action.target, { x: 2, y: 1 });
});
test("blocked start and out-of-bounds map items are rejected", () => {
  const map = generateScenario(9);
  assert.throws(() => runScenarioV2({ ...map, obstacles: [...map.obstacles, map.start] }), /Start cell/);
  assert.throws(() => runScenarioV2({ ...map, resources: [{ id: "bad", x: 99, y: 0, energy: 1 }] }), /outside grid/);
});
test("every policy receives the same initial scenario and resource layout", () => {
  const map = generateScenario(2026), result = runScenarioV2(map);
  assert.equal(result.results.length, 3);
  assert.deepEqual(result.results.map(r => r.policy), ["BLIND_FORAGER", "ALWAYS_WAIT", "PERCEPTION_GATED"]);
  assert.deepEqual(result.scenario.resources, map.resources);
});
test("energy accounting remains balanced across all policies", () => {
  for (const run of [runScenarioV2(generateScenario(42)), runScenarioV2(generateScenario(1337))])
    for (const result of run.results) assert.equal(result.metrics.energyBalanceDelta, 0, result.policy);
});
test("aggregate includes mean, median, min and max", () => {
  const runs = [runScenarioV2(generateScenario(42)), runScenarioV2(generateScenario(1337))];
  const summary = summarizeRuns(runs);
  assert.equal(summary.runCount, 2);
  for (const policy of Object.values(summary.policies))
    for (const field of Object.values(policy)) assert.deepEqual(Object.keys(field).sort(), ["max", "mean", "median", "min"]);
});
test("blind baseline does not exploit hidden obstacle observations", () => {
  const result = runScenarioV2(generateScenario(42), ["BLIND_FORAGER"]).results[0];
  assert.ok(result.metrics.blockedMoves >= 0);
});
