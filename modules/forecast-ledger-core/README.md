# Matrixgame Forecast Ledger Core v0.2 (stacked on PR #216)

Engine-neutral Java 17 module for point-in-time data snapshots, deterministic run manifests, immutable forecast records, simple baselines, rolling-origin backtests and post-horizon evaluation. Dependency-free; intended for reuse by WORLD MEMORY, LUMINI, physics, Gaia, energy and agent-simulation adapters.

## What it does

- Preserves `eventTime`, optional `sourcePublishedAt`, `providerAvailableAt` and `ingestedAt` as distinct timestamps.
- Builds a temporal snapshot using both provider availability and local ingestion time. A late-arriving record cannot leak into an earlier forecast merely because its event date is old.
- Creates canonical SHA-256 identifiers for data snapshots, run manifests and forecasts. Parameter insertion order does not affect the run hash.
- Stores forecasts as immutable Java records. A corrected forecast must be a new record, not a mutation of the issued forecast.
- Provides two daily-count baselines: last week's matching days and the rolling 28-day mean scaled to the target horizon.
- Runs chronological rolling-origin backtests with a separate as-of training snapshot and post-horizon outcome snapshot at each origin.
- Refuses to evaluate a forecast before its target window has closed.
- Computes MAE and RMSE; MASE is optional and requires an explicitly justified common naive scale. Probabilistic scoring remains separate.

## Compile and test

Requires JDK 17+; no Maven or third-party dependency is needed:

```bash
mkdir -p out
javac --release 17 -Xlint:all -Werror -d out $(find src tests -name '*.java')
java -cp out matrixgame.forecast.ForecastLedgerSelfTest
java -cp out matrixgame.forecast.RollingOriginBacktestSelfTest
python tests/validate_fixture.py
```

Expected Java output:
- `33 assertions passed across 7 test groups.`
- `14 assertions passed across 4 backtest test groups.`

## Import into Eclipse

Use `File → Import → General → Existing Projects into Workspace`, then choose this folder. The project metadata targets Java 17.

## Scope and limitations

This module does not fetch GDELT or any other live source, parse arbitrary JSON, fit statistical models, run asynchronous jobs, claim causal relationships, persist to a database, or display a visualization. The rolling-origin runner is limited to one daily aggregate series with one observed value per UTC date and a consistent unit. It fails on missing, duplicate or non-midnight target outcomes and does not silently impute them.

The runner cannot independently prove that source daily totals are finalized. A source adapter must guarantee that the value for a date represents the intended complete daily bucket before exposing it as an observed record. Feeds with partial intraday totals require a source-specific finality rule. Source revisions that create multiple values per day require an explicit revision-selection policy before this runner is suitable.

A successful compile and deterministic self-test verify software behavior, not the scientific validity or representativeness of an external dataset. For GDELT, event counts remain news-coded event counts, not a census of real-world events.

## Integration path

1. Keep the temporal replay contract and code linked to issue #67.
2. Add a licensed, source-audited public dataset adapter only after temporal availability, completeness and rights are verified.
3. Extend the rolling-origin runner with source-specific revision and completeness handling; preserve a final untouched holdout.
4. Add probabilistic scoring separately once calibrated forecast distributions exist.
5. Feed immutable forecast/evaluation artifacts to SceneSnapshot and Infinity Canvas as read-only layers, only after the world-state integration contract is ready.

See [ROLLING_ORIGIN_BACKTEST.md](docs/ROLLING_ORIGIN_BACKTEST.md) for the execution contract and data assumptions.

Related: issue #67 (WORLD MEMORY 001), issue #200 (real-world data adapters), issue #194 (Scenario IR and action resolver), PR #212 (Forecast-to-Reality architecture), PR #216 (Forecast Ledger Core base).
