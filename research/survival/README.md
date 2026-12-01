# LIFE Quest 013 — Deterministic Survival Simulation

## Purpose
This is a small, reproducible experiment for comparing agent policies under identical starting conditions. It is an abstract game model, not a real ecological forecast and not authoritative Java BoulderDash physics.

## Run
Requires Node.js 22 or newer.

```bash
node --test research/agents/survival-agent-policy.test.js research/survival/survival-simulation.test.mjs
node research/survival/run-survival-comparison.mjs
```

Optional scenario path:

```bash
node research/survival/run-survival-comparison.mjs research/survival/scenarios/corridor-forage-v1.json
```

## Architecture
- `research/agents/survival-agent-policy.js`: pure policy proposals; no world mutation.
- `survival-simulation.mjs`: world state, observations, action resolution and metrics.
- `scenarios/*.json`: versionable synthetic initial conditions.
- `run-survival-comparison.mjs`: deterministic JSON experiment output.
- `*.test.mjs`: repeatability, fairness, boundaries and behavior checks.

## Simulation contract
1. Every policy receives an independent copy of the same scenario.
2. Policy functions see only the agent state and the observation supplied for that turn.
3. The simulation resolver alone changes position, energy and resource availability.
4. Results include schema version, scenario ID, seed, policy configuration, action counts, resource yield, energy accounting and termination reason.
5. No timestamp or random external input is added to the result, so identical inputs serialize identically.

## Current model rules
- Rectangular grid with bounded coordinates.
- Manhattan-distance observation radius.
- One-use resources with an energy reward.
- Move, wait and collect each have explicit energy costs.
- Movement onto a resource automatically collects it; explicit collection is available when starting on a resource.
- Maximum tick count and energy depletion end a run.

## Known limitations
- The seed is provenance metadata for this fixed fixture; the current engine does not yet generate random maps from it.
- Movement uses open grid cells; obstacles, pathfinding and terrain costs are not yet integrated.
- No reproduction, health, age, social behavior, memory, learning or resource regeneration.
- Policy scores are scenario-dependent; one corridor is not evidence of general superiority.

## Extension sequence
1. Add a scenario suite and multi-seed deterministic map generator.
2. Add obstacles and path-aware movement using the tactical grid planner.
3. Add regeneration and resource competition.
4. Add repeated-interaction social policies (Tit-for-Tat, Forgiver, Defector).
5. Add ecological roles and population-level metrics.
6. Export a read-only WorldSnapshot for Infinity Canvas visualization.

## Evidence labels
- FACT: code and tests define the current simulation rules.
- MODEL: the simulated world and energy/resource dynamics.
- HYPOTHESIS: a policy that performs better here may be more robust in other scenarios.
- OPEN: generalization, ecological realism and Java integration remain untested.
