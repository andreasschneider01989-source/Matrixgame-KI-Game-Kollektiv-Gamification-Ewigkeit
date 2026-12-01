import test from "node:test";
import assert from "node:assert/strict";
import { proposeSurvivalAction } from "./survival-agent-policy.js";

const agent = { x: 2, y: 2, energy: 8 };

test("always-wait baseline ignores visible resources", () => {
  assert.deepEqual(proposeSurvivalAction(agent, { visibleResources: [{ x: 2, y: 2 }] },
    { policy: "ALWAYS_WAIT" }),
  { policy: "ALWAYS_WAIT", action: "WAIT", reason: "baseline: always wait" });
});

test("blind forager moves by heading without using observations", () => {
  const empty = proposeSurvivalAction(agent, { visibleResources: [] },
    { policy: "BLIND_FORAGER", heading: "NORTH" });
  const resource = proposeSurvivalAction(agent, { visibleResources: [{ x: 2, y: 2 }] },
    { policy: "BLIND_FORAGER", heading: "NORTH" });
  assert.deepEqual(empty, resource);
  assert.deepEqual(empty.target, { x: 2, y: 1 });
});

test("perception-gated agent collects only an observed resource on its tile", () => {
  const action = proposeSurvivalAction(agent,
    { visibleResources: [{ id: "food", x: 2, y: 2 }] }, { policy: "PERCEPTION_GATED" });
  assert.equal(action.action, "COLLECT");
});

test("perception-gated agent ignores hidden resources and waits", () => {
  const action = proposeSurvivalAction(agent, { visibleResources: [] },
    { policy: "PERCEPTION_GATED" });
  assert.equal(action.action, "WAIT");
  assert.match(action.reason, /no reachable resource/);
});

test("chooses nearest observed resource with stable coordinate tie-break", () => {
  const observation = { visibleResources: [
    { id: "south", x: 2, y: 4 }, { id: "east", x: 4, y: 2 }
  ] };
  const first = proposeSurvivalAction(agent, observation, { policy: "PERCEPTION_GATED" });
  const second = proposeSurvivalAction(agent, observation, { policy: "PERCEPTION_GATED" });
  assert.deepEqual(first, second);
  assert.deepEqual(first.target, { x: 3, y: 2 });
});

test("low energy causes a wait rather than an energy-wasting move", () => {
  const action = proposeSurvivalAction({ ...agent, energy: 1 },
    { visibleResources: [{ x: 9, y: 9 }] },
    { policy: "PERCEPTION_GATED", energyReserve: 1 });
  assert.equal(action.action, "WAIT");
  assert.match(action.reason, /energy reserve/);
});

test("unreachable observations are excluded", () => {
  const action = proposeSurvivalAction(agent,
    { visibleResources: [{ x: 2, y: 2, reachable: false }, { x: 4, y: 2 }] },
    { policy: "PERCEPTION_GATED" });
  assert.equal(action.action, "MOVE");
  assert.deepEqual(action.target, { x: 3, y: 2 });
});

test("rejects malformed agent and observation data", () => {
  assert.throws(() => proposeSurvivalAction({ x: 0, y: 0, energy: -1 },
    { visibleResources: [] }), /Agent requires/);
  assert.throws(() => proposeSurvivalAction(agent, {}), /visibleResources/);
  assert.throws(() => proposeSurvivalAction(agent, { visibleResources: [{ x: 1.5, y: 0 }] }),
    /integer coordinates/);
});
