import { proposeSurvivalActionV2 } from "./survival-agent-policy-v2.mjs";
import { GENERATOR_VERSION } from "./seeded-scenario-generator.mjs";

export const POLICIES_V2 = ["BLIND_FORAGER", "ALWAYS_WAIT", "PERCEPTION_GATED"];
const clone = value => JSON.parse(JSON.stringify(value));
const distance = (a, b) => Math.abs(a.x - b.x) + Math.abs(a.y - b.y);

function observe(scenario, world, agent) {
  return {
    width: scenario.width, height: scenario.height,
    visibleResources: world.resources.filter(r => r.remaining && distance(r, agent) <= scenario.visionRadius).map(({ id, x, y }) => ({ id, x, y })),
    visibleObstacles: world.obstacles.filter(p => distance(p, agent) <= scenario.visionRadius)
  };
}

export function runScenarioV2(scenario, policies = POLICIES_V2) {
  const blocked = new Set((scenario.obstacles ?? []).map(p => p.x + "," + p.y));
  if (blocked.has(scenario.start.x + "," + scenario.start.y)) throw new Error("Start cell cannot be blocked");
  for (const p of [...(scenario.obstacles ?? []), ...scenario.resources]) {
    if (!Number.isInteger(p.x) || !Number.isInteger(p.y) || p.x < 0 || p.y < 0 || p.x >= scenario.width || p.y >= scenario.height) throw new Error("Map item outside grid");
  }
  const results = policies.map(policy => {
    const world = { obstacles: clone(scenario.obstacles ?? []), resources: clone(scenario.resources).map(r => ({ ...r, remaining: 1 })) };
    const agent = { ...scenario.start, energy: scenario.startEnergy };
    const metrics = { ticks: 0, moves: 0, waits: 0, blockedMoves: 0, resourcesCollected: 0, energySpent: 0, energyGained: 0, energyOverflow: 0 };
    for (let t = 0; t < scenario.maxTicks && agent.energy > 0; t += 1) {
      const proposal = proposeSurvivalActionV2(agent, observe(scenario, world, agent), { policy });
      const costs = { move: 1, wait: 1, collect: 1, ...(scenario.costs ?? {}) };
      if (proposal.action === "MOVE") {
        const p = proposal.target, k = p.x + "," + p.y;
        if (distance(p, agent) !== 1 || p.x < 0 || p.y < 0 || p.x >= scenario.width || p.y >= scenario.height || blocked.has(k)) {
          metrics.blockedMoves += 1; metrics.waits += 1;
          const spent = Math.min(agent.energy, costs.wait); agent.energy -= spent; metrics.energySpent += spent;
        } else if (agent.energy < costs.move) { metrics.energySpent += agent.energy; agent.energy = 0; }
        else {
          agent.energy -= costs.move; metrics.energySpent += costs.move; agent.x = p.x; agent.y = p.y; metrics.moves += 1;
          const resource = world.resources.find(r => r.remaining && r.x === agent.x && r.y === agent.y);
          if (resource && agent.energy >= costs.collect) {
            agent.energy -= costs.collect; metrics.energySpent += costs.collect; resource.remaining = 0;
            const total = agent.energy + resource.energy; metrics.energyOverflow += Math.max(0, total - scenario.maxEnergy);
            agent.energy = Math.min(scenario.maxEnergy, total); metrics.energyGained += resource.energy; metrics.resourcesCollected += 1;
          }
        }
      } else if (proposal.action === "COLLECT") {
        const resource = world.resources.find(r => r.remaining && r.x === agent.x && r.y === agent.y);
        if (resource && agent.energy >= costs.collect) {
          agent.energy -= costs.collect; metrics.energySpent += costs.collect; resource.remaining = 0;
          const total = agent.energy + resource.energy; metrics.energyOverflow += Math.max(0, total - scenario.maxEnergy);
          agent.energy = Math.min(scenario.maxEnergy, total); metrics.energyGained += resource.energy; metrics.resourcesCollected += 1;
        } else {
          metrics.waits += 1; const spent = Math.min(agent.energy, costs.wait); agent.energy -= spent; metrics.energySpent += spent;
        }
      } else {
        metrics.waits += 1; const spent = Math.min(agent.energy, costs.wait); agent.energy -= spent; metrics.energySpent += spent;
      }
      metrics.ticks += 1;
    }
    const finalEnergy = Math.max(0, agent.energy);
    metrics.energyBalanceDelta = Number((scenario.startEnergy - metrics.energySpent + metrics.energyGained - metrics.energyOverflow - finalEnergy).toFixed(8));
    return { policy, final: { x: agent.x, y: agent.y, energy: finalEnergy }, metrics, termination: finalEnergy === 0 ? "ENERGY_DEPLETED" : "MAX_TICKS_REACHED" };
  });
  return { schemaVersion: "2.0.0", generatorVersion: scenario.generatorVersion ?? GENERATOR_VERSION, scenario: clone(scenario), results };
}

export function summarizeRuns(runs) {
  const fields = ["ticks", "resourcesCollected", "blockedMoves", "energyOverflow", "energyBalanceDelta"];
  const summary = {};
  for (const policy of POLICIES_V2) {
    const entries = runs.flatMap(run => run.results.filter(r => r.policy === policy));
    summary[policy] = {};
    for (const field of fields) {
      const values = entries.map(r => r.metrics[field]).sort((a, b) => a - b);
      const n = values.length, mean = values.reduce((a, b) => a + b, 0) / n;
      summary[policy][field] = { mean: Number(mean.toFixed(4)), median: n % 2 ? values[(n - 1) / 2] : Number(((values[n / 2 - 1] + values[n / 2]) / 2).toFixed(4)), min: values[0], max: values[n - 1] };
    }
  }
  return { runCount: runs.length, policies: summary };
}
