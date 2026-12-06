# Matrixgame Forecast Ledger Core v0.1

Engine-neutral Java 17 module for point-in-time data snapshots, deterministic run manifests, immutable forecast records, simple baselines and post-horizon evaluation. Dependency-free; intended for reuse by WORLD MEMORY, LUMINI, physics, Gaia, energy and agent-simulation adapters.

## What it does

- Preserves `eventTime`, optional `sourcePublishedAt`, `providerAvailableAt` and `ingestedAt` as distinct timestamps.
- Builds a temporal snapshot using both provider availability and local ingestion time. A late-arriving record cannot leak into an earlier forecast merely because its event date is old.
- Creates canonical SHA-256 identifiers for data snapshots, run manifests and forecasts. Parameter insertion order does not affect the run hash.
- Stores forecasts as immutable Java records. A corrected forecast must be a new record, not a mutation of the issued forecast.
- Provides two daily-count baselines: last week's matching days and the rolling 28-day mean scaled to the target horizon.
- Refuses to evaluate a forecast before its target window has closed.
- Computes MAE, RMSE and MASE (with an explicitly supplied naive scale). It intentionally keeps point-error metrics separate from probabilistic scoring metrics.

## Compile and test

Requires JDK 17+; no Maven or third-party dependency is needed:

```bash
mkdir -p out
javac --release 17 -Xlint:all -Werror -d out $(find src tests -name '*.java')
java -cp out matrixgame.forecast.ForecastLedgerSelfTest
```

Expected output: `33 assertions passed across 7 test groups.`

## Import into Eclipse

Use `File → Import → General → Existing Projects into Workspace`, then choose this folder. The project metadata targets Java 17.

## Scope and limitations

This module does not fetch GDELT or any other live source, parse arbitrary JSON, fit statistical models, run asynchronous jobs, claim causal relationships, or display a visualization. It is the small reusable contract layer before adapters and UI are added. The daily baseline functions expect one UTC-midnight observation per day and a consistent unit. The rolling baseline requires all 28 daily values; missingness remains explicit and is not silently filled.

A successful compile and deterministic self-test verify software behavior, not the scientific validity or representativeness of an external dataset. For GDELT, event counts remain news-coded event counts, not a census of real-world events.

## Integration path

1. Extend issue #67 with this module's temporal replay contract.
2. Add a synthetic fixture and schema check in CI.
3. Connect a licensed, source-audited public dataset adapter only after temporal availability and rights are verified.
4. Add rolling-origin backtests and probabilistic scoring separately.
5. Feed immutable forecast/evaluation artifacts to SceneSnapshot and Infinity Canvas as read-only layers.

Related: issue #67 (WORLD MEMORY 001), issue #200 (real-world data adapters), issue #194 (Scenario IR and action resolver), PR #212 (Forecast-to-Reality architecture).
