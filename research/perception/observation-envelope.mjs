export const PERCEPTION_CHANNELS = Object.freeze(["LOCAL_RADIUS", "MAP_KNOWLEDGE", "LIVE_WORLD", "COMMUNICATION"]);

function deepFreeze(value) {
  if (value && typeof value === "object" && !Object.isFrozen(value)) {
    Object.freeze(value);
    for (const child of Object.values(value)) deepFreeze(child);
  }
  return value;
}

function clone(value) {
  return JSON.parse(JSON.stringify(value));
}

function validateWorld(worldState) {
  if (!worldState || !Number.isInteger(worldState.width) || worldState.width < 1
      || !Number.isInteger(worldState.height) || worldState.height < 1
      || !Array.isArray(worldState.resources)) {
    throw new Error("World state requires positive integer dimensions and a resources array.");
  }
  for (const resource of worldState.resources) {
    if (!resource || typeof resource.id !== "string"
        || !Number.isInteger(resource.x) || !Number.isInteger(resource.y)
        || resource.x < 0 || resource.y < 0
        || resource.x >= worldState.width || resource.y >= worldState.height
        || typeof resource.active !== "boolean") {
      throw new Error("Resources require an id, in-bounds coordinates and an active flag.");
    }
  }
  if (worldState.staticMap !== undefined) {
    const map = worldState.staticMap;
    if (!map || !Array.isArray(map.terrain) || map.terrain.length !== worldState.height
        || map.terrain.some(row => typeof row !== "string" || row.length !== worldState.width)) {
      throw new Error("staticMap.terrain must contain one width-sized string per map row.");
    }
    if (!Array.isArray(map.resourceMarkers ?? [])) throw new Error("staticMap.resourceMarkers must be an array.");
  }
}

function validateProfile(profile) {
  if (!profile || !Array.isArray(profile.channels)) throw new Error("Perception profile requires a channels array.");
  if (new Set(profile.channels).size !== profile.channels.length
      || profile.channels.some(channel => !PERCEPTION_CHANNELS.includes(channel))) {
    throw new Error("Perception profile contains duplicate or unsupported channels.");
  }
  const radius = profile.localRadius ?? 1;
  if (!Number.isInteger(radius) || radius < 0) throw new Error("localRadius must be a non-negative integer.");
  return radius;
}

/**
 * Builds a capability-limited view. The authoritative world object is never returned.
 * Static map knowledge and dynamic world state are deliberately separate channels.
 */
export function buildObservationEnvelope({ worldState, agent, profile, inbox = [] }) {
  validateWorld(worldState);
  const localRadius = validateProfile(profile);
  if (!agent || typeof agent.id !== "string" || !Number.isInteger(agent.x)
      || !Number.isInteger(agent.y) || agent.x < 0 || agent.y < 0
      || agent.x >= worldState.width || agent.y >= worldState.height) {
    throw new Error("Agent requires an id and an in-bounds integer position.");
  }
  if (!Array.isArray(inbox)) throw new Error("inbox must be an array.");

  const enabled = new Set(profile.channels);
  const observations = {};

  if (enabled.has("LOCAL_RADIUS")) {
    observations.local = {
      radius: localRadius,
      resources: worldState.resources
        .filter(item => item.active && Math.abs(item.x - agent.x) + Math.abs(item.y - agent.y) <= localRadius)
        .map(({ id, x, y }) => ({ id, x, y }))
    };
  }

  if (enabled.has("MAP_KNOWLEDGE")) {
    if (!worldState.staticMap) throw new Error("MAP_KNOWLEDGE requires worldState.staticMap.");
    observations.map = clone({
      width: worldState.width,
      height: worldState.height,
      terrain: worldState.staticMap.terrain,
      resourceMarkers: worldState.staticMap.resourceMarkers ?? []
    });
  }

  if (enabled.has("LIVE_WORLD")) {
    observations.liveWorld = {
      activeResources: worldState.resources
        .filter(item => item.active)
        .map(({ id, x, y, energy }) => ({ id, x, y, ...(Number.isFinite(energy) ? { energy } : {}) }))
    };
  }

  if (enabled.has("COMMUNICATION")) {
    observations.messages = clone(inbox);
  }

  return deepFreeze({
    schemaVersion: "1.0.0",
    agent: { id: agent.id, position: { x: agent.x, y: agent.y } },
    profile: { channels: [...profile.channels].sort(), localRadius },
    observations
  });
}
