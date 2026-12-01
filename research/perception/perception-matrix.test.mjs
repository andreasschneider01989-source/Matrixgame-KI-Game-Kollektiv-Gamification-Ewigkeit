import test from "node:test";
import assert from "node:assert/strict";
import { buildObservationEnvelope, PERCEPTION_CHANNELS } from "./observation-envelope.mjs";

const worldState = {
  width: 8,
  height: 5,
  staticMap: {
    terrain: ["........", "..##....", "........", "....#...", "........"],
    resourceMarkers: [{ id: "marker-near", x: 2, y: 1 }, { id: "marker-far", x: 7, y: 4 }]
  },
  resources: [
    { id: "near-active", x: 2, y: 1, active: true, energy: 3 },
    { id: "far-active", x: 7, y: 4, active: true, energy: 5 },
    { id: "depleted-hidden", x: 3, y: 2, active: false, energy: 4 }
  ]
};
const agent = { id: "agent-a", x: 1, y: 1 };
const inbox = [{ from: "agent-b", type: "RESOURCE_HINT", payload: { x: 7, y: 4 } }];

test("channel registry is explicit and stable", () => {
  assert.deepEqual(PERCEPTION_CHANNELS, ["LOCAL_RADIUS", "MAP_KNOWLEDGE", "LIVE_WORLD", "COMMUNICATION"]);
});

test("local-only profile reveals only active resources inside configured Manhattan radius", () => {
  const view = buildObservationEnvelope({ worldState, agent, profile: { channels: ["LOCAL_RADIUS"], localRadius: 2 }, inbox });
  assert.deepEqual(view.observations.local.resources.map(item => item.id), ["near-active"]);
  assert.equal("map" in view.observations, false);
  assert.equal("liveWorld" in view.observations, false);
  assert.equal("messages" in view.observations, false);
  assert.equal(JSON.stringify(view).includes("far-active"), false);
});

test("map knowledge exposes static layout but not dynamic active/depleted state", () => {
  const view = buildObservationEnvelope({ worldState, agent, profile: { channels: ["MAP_KNOWLEDGE"] } });
  assert.equal(view.observations.map.terrain.length, 5);
  assert.equal(view.observations.map.resourceMarkers.length, 2);
  assert.equal(JSON.stringify(view).includes("depleted-hidden"), false);
  assert.equal("liveWorld" in view.observations, false);
});

test("live-world channel exposes active dynamic resources but omits depleted resources", () => {
  const view = buildObservationEnvelope({ worldState, agent, profile: { channels: ["LIVE_WORLD"] } });
  assert.deepEqual(view.observations.liveWorld.activeResources.map(item => item.id), ["near-active", "far-active"]);
  assert.equal(JSON.stringify(view).includes("depleted-hidden"), false);
  assert.equal("map" in view.observations, false);
});

test("communication is opt-in and returns only the supplied inbox", () => {
  const hidden = buildObservationEnvelope({ worldState, agent, profile: { channels: [] }, inbox });
  assert.deepEqual(hidden.observations, {});
  const enabled = buildObservationEnvelope({ worldState, agent, profile: { channels: ["COMMUNICATION"] }, inbox });
  assert.deepEqual(enabled.observations.messages, inbox);
});

test("combined profile composes channels without mutating authoritative state", () => {
  const before = JSON.stringify(worldState);
  const view = buildObservationEnvelope({
    worldState, agent, inbox,
    profile: { channels: ["LOCAL_RADIUS", "MAP_KNOWLEDGE", "LIVE_WORLD", "COMMUNICATION"], localRadius: 1 }
  });
  assert.deepEqual(Object.keys(view.observations).sort(), ["liveWorld", "local", "map", "messages"].sort());
  assert.equal(JSON.stringify(worldState), before);
  assert.equal(Object.isFrozen(view.observations), true);
});

test("disabled channels do not leak through serialized envelope", () => {
  const view = buildObservationEnvelope({ worldState, agent, profile: { channels: ["LOCAL_RADIUS"], localRadius: 0 }, inbox });
  const serialized = JSON.stringify(view);
  for (const secret of ["far-active", "depleted-hidden", "marker-far", "RESOURCE_HINT"]) {
    assert.equal(serialized.includes(secret), false, secret + " leaked");
  }
});

test("same world and profile produce byte-identical envelopes", () => {
  const args = { worldState, agent, inbox, profile: { channels: ["MAP_KNOWLEDGE", "LOCAL_RADIUS"], localRadius: 2 } };
  assert.equal(JSON.stringify(buildObservationEnvelope(args)), JSON.stringify(buildObservationEnvelope(args)));
});

test("invalid profiles, positions and map dimensions are rejected", () => {
  assert.throws(() => buildObservationEnvelope({ worldState, agent, profile: { channels: ["UNKNOWN"] } }), /unsupported channels/);
  assert.throws(() => buildObservationEnvelope({ worldState, agent: { id: "x", x: 99, y: 0 }, profile: { channels: [] } }), /in-bounds/);
  assert.throws(() => buildObservationEnvelope({ worldState, agent, profile: { channels: ["MAP_KNOWLEDGE"] , localRadius: -1 } }), /localRadius/);
});

test("map profile fails closed when no static map is provided", () => {
  const { staticMap, ...withoutMap } = worldState;
  assert.throws(() => buildObservationEnvelope({ worldState: withoutMap, agent, profile: { channels: ["MAP_KNOWLEDGE"] } }), /requires worldState.staticMap/);
});
