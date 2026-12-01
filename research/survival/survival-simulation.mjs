import { proposeSurvivalAction } from "../agents/survival-agent-policy.js";

export const RESULT_SCHEMA_VERSION = "1.0.0";
export const POLICY_ORDER = Object.freeze(["BLIND_FORAGER", "ALWAYS_WAIT", "PERCEPTION_GATED"]);
const DEFAULT_COSTS = Object.freeze({ move: 1, wait: 1, collect: 1 });

function clone(value) { return JSON.parse(JSON.stringify(value)); }

function validateScenario(scenario) {
  if (!scenario || typeof scenario.id !== "string" || !scenario.id.trim()) throw new Error("Scenario requires a non-empty id.");
  if (!Number.isInteger(scenario.seed) || !Number.isInteger(scenario.width) || !Number.isInteger(scenario.height) || scenario.width < 2 || scenario.height < 2) throw new Error("Scenario requires integer seed and grid dimensions >= 2.");
  if (!scenario.start || !Number.isInteger(scenario.start.x) || !Number.isInteger(scenario.start.y) || scenario.start.x < 0 || scenario.start.y < 0 || scenario.start.x >= scenario.width || scenario.start.y >= scenario.height) throw new Error("Scenario start must be inside the grid.");
  if (!Number.isFinite(scenario.startEnergy) || scenario.startEnergy <= 0 || !Number.isFinite(scenario.maxEnergy) || scenario.maxEnergy < scenario.startEnergy) throw new Error("Scenario energy bounds are invalid.");
  if (!Number.isInteger(scenario.maxTicks) || scenario.maxTicks < 1 || !Number.isInteger(scenario.visionRadius) || scenario.visionRadius < 0 || !Array.isArray(scenario.resources)) throw new Error("Scenario requires maxTicks, visionRadius and resources.");
  const ids = new Set();
  for (const resource of scenario.resources) {
    if (!resource || typeof resource.id !== "string" || ids.has(resource.id) || !Number.isInteger(resource.x) || !Number.isInteger(resource.y) || resource.x < 0 || resource.y < 0 || resource.x >= scenario.width || resource.y >= scenario.height || !Number.isFinite(resource.energy) || resource.energy <= 0) throw new Error("Resources require unique ids, in-bounds coordinates and positive energy.");
    ids.add(resource.id);
  }
  const costs = { ...DEFAULT_COSTS, ...(scenario.costs ?? {}) };
  if (Object.values(costs).some(value => !Number.isFinite(value) || value < 0)) throw new Error("Action costs must be non-negative finite numbers.");
}

function cloneWorld(scenario) {
  return { width: scenario.width, height: scenario.height, resources: clone(scenario.resources).map(resource => ({ ...resource, remaining: 1 })) };
}

function observe(world, agent, radius) {
  return { visibleResources: world.resources.filter(resource => resource.remaining > 0 && Math.abs(resource.x - agent.x) + Math.abs(resource.y - agent.y) <= radius).map(({ id, x, y }) => ({ id, x, y, reachable: true })) };
}

function inside(world, point) {
  return Number.isInteger(point?.x) && Number.isInteger(point?.y) && point.x >= 0 && point.y >= 0 && point.x < world.width && point.y < world.height;
}

function spendEnergy(agent, amount, metrics) {
  const spent = Math.min(agent.energy, amount);
  agent.energy -= spent;
  metrics.energySpent += spent;
  return spent;
}

function resolveCollection(world, agent, target, metrics, costs, maxEnergy) {
  if (target.x !== agent.x || target.y !== agent.y) return false;
  const resource = world.resources.find(item => item.remaining > 0 && item.x === target.x && item.y === target.y);
  if (!resource) return false;
  if (agent.energy < costs.collect) {
    spendEnergy(agent, agent.energy, metrics);
    metrics.insufficientEnergyActions += 1;
    return false;
  }
  spendEnergy(agent, costs.collect, metrics);
  resource.remaining = 0;
  const afterReward = agent.energy + resource.energy;
  metrics.energyOverflow += Math.max(0, afterReward - maxEnergy);
  agent.energy = Math.min(maxEnergy, afterReward);
  metrics.energyGained += resource.energy;
  metrics.resourcesCollected += 1;
  return true;
}

function runOne(scenario, policy, options = {}) {
  const world = cloneWorld(scenario);
  const agent = { x: scenario.start.x, y: scenario.start.y, energy: scenario.startEnergy };
  const costs = { ...DEFAULT_COSTS, ...(scenario.costs ?? {}) };
  const metrics = { ticks: 0, moves: 0, waits: 0, explicitCollectActions: 0, blockedMoves: 0, insufficientEnergyActions: 0, resourcesCollected: 0, energySpent: 0, energyGained: 0, energyOverflow: 0 };
  let termination = "MAX_TICKS_REACHED";

  for (let tick = 0; tick < scenario.maxTicks && agent.energy > 0; tick += 1) {
    const observation = observe(world, agent, scenario.visionRadius);
    const proposal = proposeSurvivalAction(agent, observation, { policy, energyReserve: options.energyReserve ?? 1, heading: options.heading ?? "EAST" });

    if (proposal.action === "MOVE") {
      const distance = Math.abs(proposal.target.x - agent.x) + Math.abs(proposal.target.y - agent.y);
      if (inside(world, proposal.target) && distance === 1) {
        if (agent.energy < costs.move) {
          metrics.insufficientEnergyActions += 1;
          spendEnergy(agent, agent.energy, metrics);
        } else {
          spendEnergy(agent, costs.move, metrics);
          agent.x = proposal.target.x;
          agent.y = proposal.target.y;
          metrics.moves += 1;
          // Contact pickup is a shared environment rule, independent of policy.
          resolveCollection(world, agent, agent, metrics, costs, scenario.maxEnergy);
        }
      } else {
        metrics.blockedMoves += 1;
        metrics.waits += 1;
        spendEnergy(agent, costs.wait, metrics);
      }
    } else if (proposal.action === "COLLECT") {
      metrics.explicitCollectActions += 1;
      if (!resolveCollection(world, agent, proposal.target, metrics, costs, scenario.maxEnergy) && agent.energy > 0) {
        metrics.waits += 1;
        spendEnergy(agent, costs.wait, metrics);
      }
    } else {
      metrics.waits += 1;
      spendEnergy(agent, costs.wait, metrics);
    }
    metrics.ticks += 1;
  }

  if (agent.energy <= 0) termination = "ENERGY_DEPLETED";
  const finalEnergy = Math.max(0, agent.energy);
  const energyBalanceDelta = Number((scenario.startEnergy - metrics.energySpent + metrics.energyGained - metrics.energyOverflow - finalEnergy).toFixed(8));
  return {
    policy,
    initial: { x: scenario.start.x, y: scenario.start.y, energy: scenario.startEnergy },
    final: { x: agent.x, y: agent.y, energy: finalEnergy },
    metrics: { ...metrics, energyBalanceDelta, survivalRate: Number((metrics.ticks / scenario.maxTicks).toFixed(4)) },
    termination
  };
}

export function runSurvivalComparison(scenario, options = {}) {
  validateScenario(scenario);
  const policies = options.policies ?? POLICY_ORDER;
  if (!Array.isArray(policies) || policies.length === 0 || policies.some(policy => !POLICY_ORDER.includes(policy)) || new Set(policies).size !== policies.length) throw new Error("Policies must be a non-empty unique subset of the supported policy names.");
  return {
    schemaVersion: RESULT_SCHEMA_VERSION,
    experiment: "LIFE_QUEST_013",
    scenario: { id: scenario.id, seed: scenario.seed, width: scenario.width, height: scenario.height, start: clone(scenario.start), startEnergy: scenario.startEnergy, maxEnergy: scenario.maxEnergy, maxTicks: scenario.maxTicks, visionRadius: scenario.visionRadius, resources: clone(scenario.resources), costs: { ...DEFAULT_COSTS, ...(scenario.costs ?? {}) } },
    policyConfig: { policies: [...policies], energyReserve: options.energyReserve ?? 1, heading: options.heading ?? "EAST" },
    results: policies.map(policy => runOne(scenario, policy, options))
  };
}

export function serializeComparison(comparison) { return JSON.stringify(comparison, null, 2) + "\n"; }
