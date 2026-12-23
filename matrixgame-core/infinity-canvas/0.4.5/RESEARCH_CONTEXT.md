# Research context — Matrixgame Infinity Canvas 0.4.5

This file is the durable handoff for future contributors and AI agents. Read it with `README.md` and `PROTOKOLL.md` before extending the research canvas. It records the current state; it does not mean a future model will automatically remember this conversation.

## Aim

Build a shared, testable workspace for comparing mathematical and physical models, recording assumptions and evidence, and improving forecasts through later outcomes. Keep personal and collective goals in view, but measure them as separate outcomes (for example resources, capabilities, decisions, and reported wellbeing) instead of combining them into an unsupported single score.

## Input → operation → output → update

1. **Input:** state the question, terms, units, data source, time window, assumptions, and what would count as an outcome.
2. **Operation:** select a baseline and model, record the version and parameters, then run a deterministic calculation or forecast.
3. **Output:** save the result, uncertainty or sensitivity range, seed, provenance, and limitations.
4. **Update:** compare with an independently observable outcome, score the error, and revise the model only after preserving the prior result.

Do not let a visually connected graph imply that a causal relationship has been established. Mark a relation as a proposed dependency until evidence supports a causal interpretation.

## Implemented in 0.4.5

- A pan/zoom graph shows four layers described by Aron's project, a Newton point-mass baseline, and a separate open hypothesis from the collective formula collection.
- Claims, evidence, and software implementation status are separate fields. Evidence labels mean: `E0` unassessed, `E1` source-linked, `E2` corroborated, `E3` reproduced, `E4` reviewed or formalized. For Aron, `E4` is explicitly limited to formal consequences of the definitions that were formalized; it does not establish that the definitions fully describe physical reality.
- The baseline is `a = G·M/r²` with a dimensional check in `m/s²`. Its Monte Carlo view samples independently uniform input ranges using a recorded seed. The histogram and 5–95% interval describe the chosen input variation; they are not measured uncertainty, a probability that a hypothesis is true, or an orbital simulation.
- Forecasts are entered manually with a binary target, deadline, probability, method, and model reference. Resolved forecasts receive a Brier score. A small set of scores is not evidence of calibration.
- Research records can be exported locally as JSONL. There is no automatic upload from the program.

## Current research status

- **Aron's project:** use its four-layer structure as a source-linked map of ideas. Check each definition, dependency, and physical prediction against the project source and independent references before treating it as established physics.
- **Newton baseline:** a classical comparison model is implemented. Add an exact reference and clearly specified domain before using it as a research result.
- **Sixth-electron-mass idea:** open hypothesis only. It needs a precise definition, units, an independently measurable prediction, and a test that could falsify it.
- **World formula / model unification:** research goal, not a result of this version. Any candidate must reduce to known tested models in their established regimes and state where it differs.
- **Bitcoin and equities:** the conversation raised an unverified timing/relative-performance question. No result or probability is recorded because the asset or benchmark, currency, dates, time zone, price source, and meaning of “fell before” are not yet fixed. Do not infer causation from a chart association.

## Next useful modules

1. Add formula records with symbol definitions, units, domain, assumptions, derivation steps, source links, and a dimensional-consistency check.
2. Add time-stamped data imports with source, license/terms, timezone, missing-data policy, and immutable raw-data hashes.
3. For forecasting, compare a simple baseline with candidate models using chronological walk-forward evaluation, no future-data leakage, Brier/log score for probabilities, and error intervals for numeric targets.
4. For physics, reproduce a known benchmark first; then test a candidate model against that benchmark in a specified regime. Keep algebraic consistency, numerical agreement, and empirical confirmation as separate evidence.
5. For resource or wellbeing goals, define an observable outcome and a review period. Treat any personal finance forecast as uncertain and compare it with a non-model baseline before acting on it.

## Reproducibility

In this workspace, the 0.4.5 source compiled, the direct research-window launch was visually observed, and `MatrixgameInfinityCanvas --selftest` reported 35/35 passing. These tests cover software behavior; they do not prove the physical hypotheses or validate every interactive UI path.

See `RESEARCH_CONTEXT.json` for the same core context in a machine-readable form.
