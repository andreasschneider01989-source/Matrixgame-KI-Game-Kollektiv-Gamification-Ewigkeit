# LIFE Quest 015 — Repeated Interaction & Social Survival Strategies

## Purpose
Compare three deterministic strategies in a repeated, two-agent resource-sharing game. This is a synthetic game-theory experiment, not a model of real human behavior, animal ecology or geopolitics.

## Strategies
- `TIT_FOR_TAT`: cooperate in the first round, then copy the opponent's previous action.
- `FORGIVER`: cooperate initially; after an opponent defection, retaliate for one round and then return to cooperation.
- `DEFECTOR`: always defect / withhold cooperation.

Strategies are pure proposal functions. They receive only their own recorded interaction history.

## Payoff model
Each matrix entry is an energy delta for players A and B:
- Cooperate / Cooperate: +2 / +2 (shared resource).
- Cooperate / Defect: -2 / +4 (cooperator is exploited).
- Defect / Cooperate: +4 / -2.
- Defect / Defect: -1 / -1 (mutual conflict).

Energy is bounded by the scenario's maximum. A match ends when either agent's energy reaches zero or the round limit is reached. These values are game parameters, not empirical measurements.

## Run
```bash
node --test research/social/repeated-interaction-simulation.test.mjs
node research/social/run-social-comparison.mjs
```

## Metrics
Cooperation rate, resources shared, resources withheld, per-agent energy accounting, mutual survival and termination reason. The suite compares all six unordered pairings, including self-play. The committed reference output is `results/repeated-dilemma-seed42.v1.json`; CI regenerates the CLI output and compares it byte-for-byte with this artifact.

## Reproducibility and boundaries
- Scenario seed is provenance metadata for this fixed payoff fixture; no random map or stochastic strategy is generated.
- Both players choose simultaneously from histories available before the round.
- Identical scenario and strategies yield byte-identical JSON.
- No network, external API, personal data or automatic code execution.
- LIFE Quest 013/014 baselines remain unchanged.
- Agent-authored algorithm proposals and additional perception channels are planned separately in LIFE Quest 016–018 (#155).
