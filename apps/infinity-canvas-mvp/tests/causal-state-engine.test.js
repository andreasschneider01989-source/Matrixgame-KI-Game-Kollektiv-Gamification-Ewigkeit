import test from "node:test";
import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import { stepCausalState } from "../src/causal-state-engine.js";
import { parseMathExpression } from "../src/math-expression.js";

const L = { M: 0, L: 1, T: 0, I: 0, Theta: 0, N: 0, J: 0 };
const V = { M: 0, L: 1, T: -1, I: 0, Theta: 0, N: 0, J: 0 };
const A = { M: 0, L: 1, T: -2, I: 0, Theta: 0, N: 0, J: 0 };
const T = { M: 0, L: 0, T: 1, I: 0, Theta: 0, N: 0, J: 0 };

function ast(source) {
  const result = parseMathExpression(source);
  assert.equal(result.valid, true, result.errors.join("; "));
  return result.ast;
}

function world() {
  return {
    schemaVersion: "matrixgame.causal-state.v1",
    worldId: "asterion",
    tick: 0,
    time: 0,
    variables: [
      { id: "x", value: 0, dimension: L },
      { id: "v", value: 0, dimension: V },
      { id: "a", value: 0.5, dimension: A }
    ]
  };
}

function motionModel() {
  return {
    id: "constant-acceleration",
    dt: 1,
    rules: [
      { id: "update-position", target: "x", expressionAst: ast("x + (v + a * dt) * dt") },
      { id: "update-velocity", target: "v", expressionAst: ast("v + a * dt") }
    ]
  };
}

test("advances a Newtonian-style state by one deterministic semi-implicit Euler tick", () => {
  const result = stepCausalState(world(), motionModel());
  assert.equal(result.valid, true, result.errors.join("; "));
  assert.equal(result.nextState.tick, 1);
  assert.equal(result.nextState.time, 1);
  assert.equal(result.nextState.variables.find(item => item.id === "x").value, 0.5);
  assert.equal(result.nextState.variables.find(item => item.id === "v").value, 0.5);
});

test("uses one immutable previous-state snapshot for all rules", () => {
  const result = stepCausalState(world(), motionModel());
  const positionEvent = result.events.find(event => event.target === "x");
  assert.deepEqual(positionEvent.causes.map(item => item.variableId), ["a", "v", "x"]);
  assert.equal(positionEvent.causes.find(item => item.variableId === "v").value, 0);
});

test("supports repeated ticks and deterministic replay from the same initial state", () => {
  const initial = world();
  const model = motionModel();
  const first = stepCausalState(initial, model);
  const second = stepCausalState(first.nextState, model);
  const replayFirst = stepCausalState(initial, model);
  const replaySecond = stepCausalState(replayFirst.nextState, model);
  assert.equal(second.nextState.tick, 2);
  assert.equal(second.nextState.time, 2);
  assert.equal(second.nextState.variables.find(item => item.id === "x").value, 1.5);
  assert.deepEqual(second, replaySecond);
});

test("emits stable event IDs and time-indexed causal edges", () => {
  const result = stepCausalState(world(), motionModel());
  assert.equal(result.events.length, 2);
  assert.equal(result.events[0].eventId, "asterion:1:update-position");
  assert.ok(result.causalEdges.some(edge =>
    edge.from.variableId === "v" && edge.from.tick === 0
    && edge.to.variableId === "x" && edge.to.tick === 1
  ));
});

test("rejects dimensionally invalid rules without partially changing state", () => {
  const state = world();
  const model = {
    id: "invalid-model",
    dt: 1,
    rules: [{ id: "bad-position", target: "x", expressionAst: ast("x + v") }]
  };
  const result = stepCausalState(state, model);
  assert.equal(result.valid, false);
  assert.equal(result.nextState, null);
  assert.deepEqual(result.events, []);
  assert.ok(result.errors.some(error => error.includes("dimensions")));
});

test("rejects duplicate rule targets to avoid order-dependent overwrites", () => {
  const model = motionModel();
  model.rules.push({ id: "second-position", target: "x", expressionAst: ast("x + 1") });
  const result = stepCausalState(world(), model);
  assert.equal(result.valid, false);
  assert.ok(result.errors.some(error => error.includes("Only one rule")));
});

test("rejects unknown variables and non-positive or non-finite time steps", () => {
  const unknown = motionModel();
  unknown.rules[0].expressionAst = ast("x + missing");
  assert.equal(stepCausalState(world(), unknown).valid, false);
  for (const dt of [0, -1, Infinity, NaN]) {
    assert.equal(stepCausalState(world(), { ...motionModel(), dt }).valid, false);
  }
});

test("does not mutate the input state or model", () => {
  const state = world();
  const model = motionModel();
  const beforeState = structuredClone(state);
  const beforeModel = structuredClone(model);
  stepCausalState(state, model);
  assert.deepEqual(state, beforeState);
  assert.deepEqual(model, beforeModel);
});

test("fails atomically when a computed value overflows", () => {
  const state = world();
  state.variables.find(item => item.id === "a").value = Number.MAX_VALUE;
  const model = {
    id: "overflow-model",
    dt: 2,
    rules: [{ id: "update-velocity", target: "v", expressionAst: ast("v + a * dt") }]
  };
  const result = stepCausalState(state, model);
  assert.equal(result.valid, false);
  assert.equal(result.nextState, null);
  assert.deepEqual(result.events, []);
});

test("rejects malformed or accessor-backed AST data without invoking getters", () => {
  let invoked = false;
  const unsafeAst = Object.defineProperty({}, "type", { get() { invoked = true; return "number"; } });
  const model = { id: "unsafe-model", dt: 1, rules: [{ id: "unsafe", target: "x", expressionAst: unsafeAst }] };
  const result = stepCausalState(world(), model);
  assert.equal(result.valid, false);
  assert.equal(invoked, false);
});

test("enforces configured variable, rule and AST limits", () => {
  const state = world();
  assert.equal(stepCausalState(state, motionModel(), { maxVariables: 2 }).valid, false);
  assert.equal(stepCausalState(state, motionModel(), { maxRules: 1 }).valid, false);
  assert.equal(stepCausalState(state, motionModel(), { maxAstNodes: 1 }).valid, false);
});

test("causal state, model and event schemas are valid JSON with stable identifiers", () => {
  const paths = [
    "../../../schemas/matrixgame.causal-state.v1.schema.json",
    "../../../schemas/matrixgame.causal-model.v1.schema.json",
    "../../../schemas/matrixgame.causal-events.v1.schema.json"
  ];
  const schemas = paths.map(path => JSON.parse(readFileSync(new URL(path, import.meta.url), "utf8")));
  assert.deepEqual(schemas.map(schema => schema.title), [
    "Matrixgame Causal State Engine v1",
    "Matrixgame Causal Transition Model v1",
    "Matrixgame Causal Events and Edges v1"
  ]);
});
