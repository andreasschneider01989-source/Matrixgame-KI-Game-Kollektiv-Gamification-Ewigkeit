/**
 * Pure proposal policies for the LIFE Quest 011 survival-agent experiment.
 * Policies can inspect only the agent state and the observation passed to them.
 * They never read or mutate hidden world state.
 */

const POLICIES = new Set(["BLIND_FORAGER", "ALWAYS_WAIT", "PERCEPTION_GATED"]);
const HEADINGS = Object.freeze({
  NORTH: Object.freeze({ dx: 0, dy: -1 }),
  EAST: Object.freeze({ dx: 1, dy: 0 }),
  SOUTH: Object.freeze({ dx: 0, dy: 1 }),
  WEST: Object.freeze({ dx: -1, dy: 0 })
});

function validCoordinate(value) {
  return Number.isInteger(value);
}

function validateAgent(agent) {
  if (!agent || !validCoordinate(agent.x) || !validCoordinate(agent.y)
      || !Number.isFinite(agent.energy) || agent.energy < 0) {
    throw new Error("Agent requires integer coordinates and non-negative finite energy.");
  }
}

function validateObservation(observation) {
  if (!observation || !Array.isArray(observation.visibleResources)) {
    throw new Error("Observation must provide a visibleResources array.");
  }
  for (const resource of observation.visibleResources) {
    if (!resource || !validCoordinate(resource.x) || !validCoordinate(resource.y)) {
      throw new Error("Visible resources require integer coordinates.");
    }
  }
}

/**
 * @param {{x:number,y:number,energy:number}} agent
 * @param {{visibleResources:Array<{x:number,y:number,id?:string,reachable?:boolean}>}} observation
 * @param {{policy:string,energyReserve?:number,heading?:string}} options
 * @returns {{policy:string,action:string,target?:{x:number,y:number},reason:string}}
 */
export function proposeSurvivalAction(agent, observation, options = {}) {
  validateAgent(agent);
  validateObservation(observation);

  const policy = options.policy ?? "PERCEPTION_GATED";
  if (!POLICIES.has(policy)) throw new Error("Unknown survival policy: " + policy);
  const energyReserve = options.energyReserve ?? 1;
  if (!Number.isFinite(energyReserve) || energyReserve < 0) {
    throw new Error("energyReserve must be a non-negative finite number.");
  }

  if (policy === "ALWAYS_WAIT") {
    return { policy, action: "WAIT", reason: "baseline: always wait" };
  }

  if (agent.energy <= energyReserve) {
    return { policy, action: "WAIT", reason: "energy reserve reached" };
  }

  if (policy === "BLIND_FORAGER") {
    const heading = options.heading ?? "EAST";
    const delta = HEADINGS[heading];
    if (!delta) throw new Error("heading must be NORTH, EAST, SOUTH or WEST.");
    return {
      policy,
      action: "MOVE",
      target: { x: agent.x + delta.dx, y: agent.y + delta.dy },
      reason: "baseline: move without using resource observations"
    };
  }

  const resources = observation.visibleResources
    .filter(resource => resource.reachable !== false)
    .map(resource => ({
      ...resource,
      distance: Math.abs(resource.x - agent.x) + Math.abs(resource.y - agent.y)
    }))
    .sort((a, b) => a.distance - b.distance || a.y - b.y || a.x - b.x
      || String(a.id ?? "").localeCompare(String(b.id ?? "")));

  const current = resources.find(resource => resource.x === agent.x && resource.y === agent.y);
  if (current) {
    return { policy, action: "COLLECT", target: { x: current.x, y: current.y },
      reason: "resource observed on current tile" };
  }

  const target = resources[0];
  if (!target) {
    return { policy, action: "WAIT", reason: "no reachable resource in observation" };
  }

  const dx = target.x - agent.x;
  const dy = target.y - agent.y;
  const next = Math.abs(dx) >= Math.abs(dy)
    ? { x: agent.x + Math.sign(dx), y: agent.y }
    : { x: agent.x, y: agent.y + Math.sign(dy) };

  return {
    policy,
    action: "MOVE",
    target: next,
    reason: "move one step toward nearest observed resource"
  };
}
