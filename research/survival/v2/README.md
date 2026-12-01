# LIFE Quest 014 — Scenario Suite & Multi-Seed Evaluation

This is a separate v2 experiment layer. It does not replace the LIFE Quest 013 engine, fixtures, baseline or history.

## Run
```bash
node --test research/survival/v2/survival-simulation-v2.test.mjs
node research/survival/v2/run-multi-seed-experiment.mjs
```

## Contents
- `seeded-scenario-generator.mjs`: xorshift32 PRNG; generator version `xorshift32-grid-v1`; stable seed-to-map serialization.
- `survival-agent-policy-v2.mjs`: pure action proposal using only supplied observations.
- `survival-simulation-v2.mjs`: obstacle-aware resolver and aggregate statistics.
- `run-multi-seed-experiment.mjs`: five authored scenarios plus generated seeds 42, 1337 and 2026; exports raw runs and aggregate summaries.
- `scenarios/`: one hand-authored map per file.

## Fairness and information boundaries
Each policy receives a fresh copy of the same map. The policy sees grid dimensions and only obstacles/resources within Manhattan vision radius. Unknown cells are treated as provisionally open; unseen obstacles can therefore cause a blocked move. The resolver alone owns authoritative obstacles and resources. Blind forager ignores observations; always-wait is a baseline.

## Metrics
For each policy, aggregate mean, median, minimum and maximum of survival ticks, resources collected, blocked moves, energy overflow and energy balance delta. Raw per-scenario runs are retained in the JSON output.

## Evidence and limits
FACT: deterministic code, fixed generator algorithm, versioned scenario fixtures and tests define this experiment.
MODEL: bounded grid, one-use energy resources, obstacles, movement and energy costs.
HYPOTHESIS: obstacle-aware perception may improve route efficiency across maps.
OPEN: the generated maps and agent policies are synthetic; this is not ecology, not a forecast, and not the Java BoulderDash implementation. No learning, reproduction, resource regeneration, social behavior or population dynamics are modeled. Statistical summaries over eight maps/seeds are descriptive, not proof of generalization.
