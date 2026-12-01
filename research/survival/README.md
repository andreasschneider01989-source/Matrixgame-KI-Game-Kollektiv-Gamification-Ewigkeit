# LIFE Quest 013 — Deterministic Survival Simulation

## Purpose
A small reproducible experiment comparing agent policies under identical starting conditions. It is an abstract game model, not a real ecological forecast and not authoritative Java BoulderDash physics.

## Run (Node.js 22+)
```bash
node --test research/agents/survival-agent-policy.test.js research/survival/survival-simulation.test.mjs
node research/survival/run-survival-comparison.mjs
```
An optional scenario JSON path may be passed to the CLI.

## Architecture
- `research/agents/survival-agent-policy.js`: pure action proposals; no world mutation.
- `survival-simulation.mjs`: world state, observations, action resolution and metrics.
- `scenarios/*.json`: versioned synthetic starting conditions.
- `run-survival-comparison.mjs`: deterministic JSON export.
- `*.test.mjs`: repeatability, fairness, boundaries and behavior tests.
- `results/*.json`: committed experiment outputs for future comparison.

## Simulation contract
1. Every policy receives an independent copy of the same scenario.
2. Policy functions see only the agent state and the observation supplied for that turn.
3. The simulation resolver alone changes position, energy and resource availability.
4. Results include schema version, scenario ID, seed, policy configuration, action counts, resource yield, energy accounting and termination reason.
5. No timestamps or external inputs enter the result; identical inputs serialize identically.
6. Contact pickup is a shared environment rule: entering a resource tile collects it, regardless of policy.

## Current model rules
- Rectangular grid, bounded coordinates, Manhattan-distance observation radius.
- One-use resources with explicit energy rewards.
- Move, wait and collect have explicit energy costs.
- Energy is capped; overflow is reported so energy accounting can be checked.
- Maximum tick count and energy depletion end a run.

## Baseline result (corridor-forage-v1, seed metadata 42)
The committed result file is `results/corridor-forage-seed42.v1.json`.
- BLIND_FORAGER: 17 ticks, 6 resources, 7 blocked moves.
- ALWAYS_WAIT: 6 ticks, no resources.
- PERCEPTION_GATED: 17 ticks, 6 resources, no blocked moves.
- All three ended by energy depletion; both foraging policies had equal survival duration in this scenario.
- Every run has `energyBalanceDelta = 0`, including energy overflow at the energy cap.

This is a single corridor fixture, not evidence that perception-gated agents are universally superior. It does show fewer blocked moves for the perception-gated policy under these specific rules.

## Known limitations
- The seed is provenance metadata for this fixed fixture; the engine does not yet generate random maps from it.
- Movement uses open grid cells; obstacles, pathfinding and terrain costs are not yet integrated.
- No reproduction, age, health, social behavior, memory, learning or resource regeneration.
- A blind forager can collect by physical contact even though it does not use resource observations.

## Extension sequence
1. Add a scenario suite and multi-seed deterministic map generator.
2. Add obstacles and path-aware movement using the tactical grid planner.
3. Add regeneration and resource competition.
4. Add repeated-interaction social policies (Tit-for-Tat, Forgiver, Defector).
5. Add ecological roles and population-level metrics.
6. Export a read-only WorldSnapshot for Infinity Canvas visualization.

## Evidence labels
- FACT: code and tests define current simulation rules.
- MODEL: the simulated world and energy/resource dynamics.
- HYPOTHESIS: a policy that performs better here may be more robust in other scenarios.
- OPEN: generalization, ecological realism and Java integration remain untested.
