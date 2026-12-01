import { SOCIAL_POLICIES, proposeSocialAction } from "./social-strategy-policy.mjs";

export const SOCIAL_RESULT_SCHEMA = "1.0.0";
export const DEFAULT_PAYOFFS = Object.freeze({
  COOPERATE_COOPERATE: Object.freeze([2, 2]),
  COOPERATE_DEFECT: Object.freeze([-2, 4]),
  DEFECT_COOPERATE: Object.freeze([4, -2]),
  DEFECT_DEFECT: Object.freeze([-1, -1])
});

function clone(value) { return JSON.parse(JSON.stringify(value)); }

function validateScenario(scenario) {
  if (!scenario || typeof scenario.id !== "string" || !scenario.id.trim()) throw new Error("Scenario requires an id.");
  if (!Number.isInteger(scenario.seed) || !Number.isInteger(scenario.rounds) || scenario.rounds < 1) throw new Error("Scenario requires an integer seed and rounds >= 1.");
  if (!Number.isFinite(scenario.startEnergy) || scenario.startEnergy <= 0
      || !Number.isFinite(scenario.maxEnergy) || scenario.maxEnergy < scenario.startEnergy) {
    throw new Error("Scenario energy bounds are invalid.");
  }
  const payoffs = scenario.payoffs ?? DEFAULT_PAYOFFS;
  for (const key of Object.keys(DEFAULT_PAYOFFS)) {
    const pair = payoffs[key];
    if (!Array.isArray(pair) || pair.length !== 2 || pair.some(value => !Number.isFinite(value))) {
      throw new Error("Payoff " + key + " must contain two finite energy deltas.");
    }
  }
}

function payoffKey(actionA, actionB) {
  return actionA + "_" + actionB;
}

function applyDelta(energy, delta, maxEnergy, metrics, player) {
  const raw = energy + delta;
  if (delta > 0) metrics[player].energyGained += delta;
  if (delta < 0) metrics[player].energySpent += Math.min(energy, -delta);
  const overflow = Math.max(0, raw - maxEnergy);
  metrics[player].energyOverflow += overflow;
  return Math.max(0, Math.min(maxEnergy, raw));
}

export function runSocialMatchup(scenario, policyA, policyB) {
  validateScenario(scenario);
  if (!SOCIAL_POLICIES.includes(policyA) || !SOCIAL_POLICIES.includes(policyB)) {
    throw new Error("Both policies must be supported social strategies.");
  }

  const payoffs = { ...DEFAULT_PAYOFFS, ...(scenario.payoffs ?? {}) };
  const historyA = [];
  const historyB = [];
  const metrics = {
    A: { cooperationActions: 0, defectionActions: 0, resourcesShared: 0, resourcesWithheld: 0, energyGained: 0, energySpent: 0, energyOverflow: 0 },
    B: { cooperationActions: 0, defectionActions: 0, resourcesShared: 0, resourcesWithheld: 0, energyGained: 0, energySpent: 0, energyOverflow: 0 }
  };
  let energyA = scenario.startEnergy;
  let energyB = scenario.startEnergy;
  let roundsPlayed = 0;
  let termination = "MAX_ROUNDS_REACHED";

  for (let round = 0; round < scenario.rounds && energyA > 0 && energyB > 0; round += 1) {
    // Both proposals use only the history available before this simultaneous round.
    const actionA = proposeSocialAction(policyA, historyA);
    const actionB = proposeSocialAction(policyB, historyB);
    const [deltaA, deltaB] = payoffs[payoffKey(actionA, actionB)];

    if (actionA === "COOPERATE") metrics.A.cooperationActions += 1;
    else { metrics.A.defectionActions += 1; metrics.A.resourcesWithheld += 1; }
    if (actionB === "COOPERATE") metrics.B.cooperationActions += 1;
    else { metrics.B.defectionActions += 1; metrics.B.resourcesWithheld += 1; }

    if (actionA === "COOPERATE" && actionB === "COOPERATE") {
      metrics.A.resourcesShared += 1;
      metrics.B.resourcesShared += 1;
    }

    energyA = applyDelta(energyA, deltaA, scenario.maxEnergy, metrics, "A");
    energyB = applyDelta(energyB, deltaB, scenario.maxEnergy, metrics, "B");
    historyA.push({ selfAction: actionA, opponentAction: actionB });
    historyB.push({ selfAction: actionB, opponentAction: actionA });
    roundsPlayed += 1;
  }

  if (energyA <= 0 && energyB <= 0) termination = "BOTH_DEPLETED";
  else if (energyA <= 0) termination = "PLAYER_A_DEPLETED";
  else if (energyB <= 0) termination = "PLAYER_B_DEPLETED";

  const balanceA = Number((scenario.startEnergy + metrics.A.energyGained - metrics.A.energySpent - metrics.A.energyOverflow - energyA).toFixed(8));
  const balanceB = Number((scenario.startEnergy + metrics.B.energyGained - metrics.B.energySpent - metrics.B.energyOverflow - energyB).toFixed(8));
  const totalActions = roundsPlayed * 2;

  return {
    scenarioId: scenario.id,
    seed: scenario.seed,
    policies: { A: policyA, B: policyB },
    initial: { energyA: scenario.startEnergy, energyB: scenario.startEnergy },
    final: { energyA, energyB },
    roundsPlayed,
    termination,
    metrics: {
      A: { ...metrics.A, energyBalanceDelta: balanceA },
      B: { ...metrics.B, energyBalanceDelta: balanceB },
      cooperationRate: totalActions === 0 ? 0 : Number(((metrics.A.cooperationActions + metrics.B.cooperationActions) / totalActions).toFixed(4)),
      resourcesShared: metrics.A.resourcesShared,
      resourcesWithheld: metrics.A.resourcesWithheld + metrics.B.resourcesWithheld,
      mutualSurvival: energyA > 0 && energyB > 0
    }
  };
}

export function runSocialStrategySuite(scenario, policies = SOCIAL_POLICIES) {
  validateScenario(scenario);
  if (!Array.isArray(policies) || policies.length === 0
      || policies.some(policy => !SOCIAL_POLICIES.includes(policy))
      || new Set(policies).size !== policies.length) {
    throw new Error("policies must be a non-empty list of supported strategies.");
  }
  const matchups = [];
  for (let i = 0; i < policies.length; i += 1) {
    for (let j = i; j < policies.length; j += 1) {
      matchups.push(runSocialMatchup(scenario, policies[i], policies[j]));
    }
  }
  return {
    schemaVersion: SOCIAL_RESULT_SCHEMA,
    experiment: "LIFE_QUEST_015",
    scenario: { id: scenario.id, seed: scenario.seed, rounds: scenario.rounds, startEnergy: scenario.startEnergy, maxEnergy: scenario.maxEnergy, payoffs: clone(scenario.payoffs ?? DEFAULT_PAYOFFS) },
    matchups
  };
}

export function serializeSocialSuite(result) {
  return JSON.stringify(result, null, 2) + "\n";
}
