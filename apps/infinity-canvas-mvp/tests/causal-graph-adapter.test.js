import test from "node:test";
import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import { buildCausalGraph, toAxisMappingSnapshot } from "../src/causal-graph-adapter.js";
import { projectSnapshotVariables } from "../src/axis-mapping.js";

function fixture() {
  const events = [
    { eventId:"ev_1", tick:1, time:1, dt:1, modelId:"model_a", ruleId:"update_velocity", target:"velocity", before:0, after:2, delta:2, causes:[{variableId:"acceleration",sourceTick:0,value:2}] },
    { eventId:"ev_2", tick:1, time:1, dt:1, modelId:"model_a", ruleId:"update_position", target:"position", before:0, after:2, delta:2, causes:[{variableId:"velocity",sourceTick:0,value:0}] },
    { eventId:"ev_3", tick:2, time:2, dt:1, modelId:"model_a", ruleId:"update_position", target:"position", before:2, after:5, delta:3, causes:[{variableId:"velocity",sourceTick:1,value:2}] }
  ];
  return {
    events,
    causalEdges: [
      {from:{variableId:"acceleration",tick:0},to:{variableId:"velocity",tick:1},ruleId:"update_velocity",eventId:"ev_1"},
      {from:{variableId:"velocity",tick:0},to:{variableId:"position",tick:1},ruleId:"update_position",eventId:"ev_2"},
      {from:{variableId:"velocity",tick:1},to:{variableId:"position",tick:2},ruleId:"update_position",eventId:"ev_3"}
    ]
  };
}

test("builds stable time-indexed nodes and causal edges", () => {
  const graph = buildCausalGraph(fixture());
  assert.equal(graph.schemaVersion, "matrixgame.causal-graph.v1");
  assert.equal(graph.nodeCount, 6);
  assert.equal(graph.edgeCount, 3);
  assert.deepEqual(graph.tickRange, {min:0,max:2});
  assert.deepEqual(graph.nodes.map(node => node.id), [
    "acceleration@0","position@0","velocity@0","velocity@1","position@1","position@2"
  ].sort((a,b) => {
    const [av,at]=[a.slice(0,a.lastIndexOf("@")),Number(a.slice(a.lastIndexOf("@")+1))];
    const [bv,bt]=[b.slice(0,b.lastIndexOf("@")),Number(b.slice(b.lastIndexOf("@")+1))];
    return at-bt || av.localeCompare(bv);
  }));
  assert.equal(graph.edges[0].sourceNodeId, "acceleration@0");
  assert.equal(graph.edges[0].targetNodeId, "velocity@1");
});

test("output is deterministic and independent of input array order", () => {
  const trace = fixture();
  const first = buildCausalGraph(trace);
  const second = buildCausalGraph({events:[...trace.events].reverse(),causalEdges:[...trace.causalEdges].reverse()});
  assert.deepEqual(first, second);
});

test("rejects a missing, duplicated or mismatched causal edge", () => {
  const trace = fixture();
  assert.throws(() => buildCausalGraph({...trace,causalEdges:trace.causalEdges.slice(1)}), /missing/);
  assert.throws(() => buildCausalGraph({...trace,causalEdges:[...trace.causalEdges,trace.causalEdges[0]]}), /exactly one/);
  const wrong = fixture();
  wrong.causalEdges[0].ruleId = "other_rule";
  assert.throws(() => buildCausalGraph(wrong), /exactly one/);
});

test("rejects duplicate event IDs and inconsistent deltas", () => {
  const trace = fixture();
  trace.events[1].eventId = trace.events[0].eventId;
  assert.throws(() => buildCausalGraph(trace), /unique/);
  const bad = fixture();
  bad.events[0].delta = 99;
  assert.throws(() => buildCausalGraph(bad), /delta/);
});

test("rejects conflicting values for the same variable at the same tick", () => {
  const trace = fixture();
  trace.events[2].causes[0].value = 7;
  assert.throws(() => buildCausalGraph(trace), /Conflicting values/);
});

test("requires source tick to precede event by exactly one step", () => {
  const trace = fixture();
  trace.events[0].causes[0].sourceTick = 3;
  assert.throws(() => buildCausalGraph(trace), /exactly one tick/);
});

test("rejects invalid traces, getters and resource-limit overflow", () => {
  assert.throws(() => buildCausalGraph(null), /object/);
  assert.throws(() => buildCausalGraph({events:[],causalEdges:[]},{maxEvents:0}), /limits/);
  const getterTrace = {};
  Object.defineProperty(getterTrace,"events",{get(){throw new Error("must not execute");}});
  getterTrace.causalEdges = [];
  assert.throws(() => buildCausalGraph(getterTrace), /events must be an array/);
  assert.throws(() => buildCausalGraph({...fixture(),events:[...fixture().events, ...fixture().events]}, {maxEvents:3}), /maxEvents/);
});

test("projects causal graph nodes through the existing axis mapping module", () => {
  const snapshot = toAxisMappingSnapshot(buildCausalGraph(fixture()));
  assert.equal(snapshot.entities.length, 6);
  assert.equal(snapshot.variableDescriptors.find(item=>item.id==="time").unit, "s");
  assert.equal(snapshot.variableDescriptors.find(item=>item.id==="value").unit, "");
  const projection = projectSnapshotVariables(snapshot,{xVariable:"time",yVariable:"value"},500,320);
  assert.equal(projection.visibleCount, 6);
  assert.ok(projection.points.every(point=>Number.isFinite(point.screenX)&&Number.isFinite(point.screenY)));
});

test("empty trace returns a valid empty graph", () => {
  const graph = buildCausalGraph({events:[],causalEdges:[]});
  assert.equal(graph.nodeCount,0);
  assert.equal(graph.edgeCount,0);
  assert.equal(graph.tickRange,null);
});

test("imports the documented two-tick Newtonian demo trace fixture", () => {
  const trace = JSON.parse(readFileSync(new URL("../data/causal-newtonian-demo.v1.json", import.meta.url), "utf8"));
  const graph = buildCausalGraph(trace);
  assert.equal(graph.tickRange.min, 0);
  assert.equal(graph.tickRange.max, 2);
  assert.equal(graph.nodeCount, 8);
  assert.equal(graph.edgeCount, 8);
  const projection = projectSnapshotVariables(toAxisMappingSnapshot(graph), {
    xVariable: "time", yVariable: "value", scaleMode: "LINEAR"
  }, 520, 300);
  assert.equal(projection.visibleCount, 8);
});
