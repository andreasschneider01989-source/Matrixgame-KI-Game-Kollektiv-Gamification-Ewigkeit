# Change log — 0.4.5

## Research Canvas and forecast ledger

- Added a standalone pan/zoom research view with a source-linked four-layer project map, a Newton point-mass baseline, and a separately marked open hypothesis.
- Added claim status, evidence status, implementation status, source, equation, and unit fields. Formalization is documented as evidence about formal consequences, not proof of physical completeness.
- Added manual forecast entry, later outcome entry, and Brier scoring for resolved binary forecasts. Forecasts start uncalibrated.
- Added deterministic Monte Carlo sampling for the Newton baseline, with the seed, model inputs, assumptions, and results recorded in local JSONL export.
- Added a direct `ResearchWorkspace.main()` entry point for Eclipse and a `RunResearchCanvas.bat` launcher. Both direct start paths print a short console message.
- Added `RESEARCH_CONTEXT.md` and `RESEARCH_CONTEXT.json` as a durable contributor and AI handoff. The handoff states what is implemented, what remains an open hypothesis, and which modules would make the next research steps testable.

## Verification

- 35 of 35 software self-tests passed, including nine tests for forecast validation, scoring, dates, Newton dimensions, deterministic Monte Carlo behavior, quantiles, and JSON escaping.
- The standalone research class compiles without the simulation class.
- The direct research-window launch was visually observed. These software checks do not prove physical hypotheses or validate every interactive UI path.

## Open work

- Define formula records with units, domains, assumptions, derivations, sources, and dimensional checks.
- Add provenance-aware, time-stamped data imports and immutable raw-data hashes.
- Compare forecasts to simple baselines with chronological walk-forward validation and no future-data leakage.
- Reproduce known physical benchmarks before evaluating candidate model extensions.
