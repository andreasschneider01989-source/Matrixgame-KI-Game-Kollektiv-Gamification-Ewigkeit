# Rolling-Origin Backtest v0.1

## Goal

The runner evaluates simple daily-count baselines over multiple historical forecast origins. At each origin it reconstructs the records that were available at the declared data cutoff, issues forecasts for the next UTC day onward, and evaluates only after the target horizon has closed.

## Execution contract

1. `dataCutoff` must be no later than `issuedAt`.
2. The training snapshot includes only records that were provider-available and locally ingested by `dataCutoff`, with `eventTime` before the target window.
3. The target starts at the next UTC midnight after `issuedAt` and spans `horizonDays` complete UTC dates.
4. The outcome snapshot is reconstructed at `evaluationCutoff`; evaluation is rejected unless that cutoff is at or after `targetEnd`.
5. Each target date must have exactly one observed daily outcome with the same unit as the training data. Missing, suppressed, duplicate or non-midnight daily outcomes are not silently imputed.
6. Both baselines are evaluated against the same target actuals for each origin. Reports contain pooled MAE and RMSE; MASE is omitted unless a positive, externally justified `naiveScale` is explicitly supplied.

## Baselines

- `last_week`: sum the matching UTC weekdays from the preceding week across the target horizon.
- `rolling_28_day_mean`: average the last 28 complete UTC daily values before the target window and scale to the horizon.

The current runner is limited to one daily aggregate series with one observed value per date and a consistent unit. Source revisions that produce multiple records for one day fail closed until an adapter defines a revision-selection policy.

## Important data assumption

The runner cannot independently prove that a source's daily aggregate has been finalized. The source adapter must guarantee that an observed daily value represents the intended complete daily bucket before making it available for forecasting. For feeds that publish partial intraday totals, this version must not be used without a source-specific finality/completeness rule. Provider availability and local ingestion are still checked independently by `TemporalSnapshot`.

## Reproducibility and boundaries

Each forecast binds to a point-in-time training snapshot hash and a deterministic run manifest. Each evaluation binds to an outcome snapshot hash. Forecasts are not written into the simulation world and no live source is queried. Overlapping forecast horizons are allowed; pooled score sample counts refer to forecast-origin/horizon pairs, not unique calendar days.

## Compile and run

```bash
javac --release 17 -Xlint:all -Werror -d out $(find src tests -name '*.java')
java -cp out matrixgame.forecast.ForecastLedgerSelfTest
java -cp out matrixgame.forecast.RollingOriginBacktestSelfTest
python tests/validate_fixture.py
```
