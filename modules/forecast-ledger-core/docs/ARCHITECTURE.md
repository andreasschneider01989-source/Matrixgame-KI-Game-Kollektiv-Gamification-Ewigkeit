# Forecast Ledger Core — architecture

## Authority and boundaries

The module stores typed, immutable temporal records. It is not a world-state authority and does not execute a simulation. A `TemporalSnapshot` is a point-in-time input assembled from observations that were available at the declared cutoff. It is suitable for a run, while `ForecastRecord` and `EvaluationRecord` are separate outputs.

## Temporal availability

Every source observation keeps four timestamps separate:

- `eventTime`: when the event or measured period occurred.
- `sourcePublishedAt`: publication time of the source, if known.
- `providerAvailableAt`: when the provider exposed the record to consumers.
- `ingestedAt`: when this installation ingested it.

A record is usable at cutoff T only when max(providerAvailableAt, ingestedAt) <= T. Event time alone never makes a record available. This blocks delayed provider records and records ingested locally after the cutoff.

## Identity and reproducibility

Snapshot hashes are calculated from the cutoff and a stable, sorted representation of every retained observation. Run IDs use model ID/version, code version, dataset hash, seed and sorted parameter pairs. Forecast IDs bind the issue time, data cutoff, target window, baseline, forecast values and RunManifest ID.

The Java implementation uses SHA-256 and length-prefixed canonical fields. It intentionally does not promise bitwise reproducibility for floating-point model engines beyond the exact values encoded into the manifest and forecast.

## Forecast immutability

Java records and defensive copies protect the stored values from mutation. Any revision is a new forecast ID and must preserve its relationship to the previous record in a future ledger/persistence adapter. The current module does not implement database persistence or a revision chain.

## Baselines, backtest and metrics

The included baselines are deliberately simple and interpretable:

- `lastWeekBaseline`: sum the matching daily values from the previous week.
- `rollingFourWeekMeanBaseline`: mean the last 28 complete daily values and scale to the requested horizon.

`RollingOriginBacktestRunner` evaluates both baselines at each chronological origin. It builds the training snapshot from records available by that origin's cutoff and excludes event dates at or beyond the target window. It builds a separate outcome snapshot at the declared evaluation cutoff and refuses to score until the target window has closed. Missing, duplicate, non-midnight, or mixed-unit daily outcomes fail explicitly.

The runner assumes the source adapter exposes finalized daily aggregates; it cannot infer finality from timestamps alone. Multiple daily revisions also require an explicit source-specific selection policy. Overlapping forecast horizons are allowed, so pooled sample counts are forecast-origin/horizon pairs rather than unique calendar days.

Point metrics are MAE and RMSE. MASE is available only when an externally justified positive scale is supplied. Probabilistic metrics such as CRPS or Brier score are not implemented; add them only after calibrated forecast distributions or suitable event probabilities exist.

See [ROLLING_ORIGIN_BACKTEST.md](ROLLING_ORIGIN_BACKTEST.md) for its full execution contract and assumptions.

## Next adapters

1. A persistence/serialization adapter for the versioned JSON schemas.
2. A source adapter with licensing, retrieval, availability, revision and daily-completeness metadata.
3. A read-only adapter for SceneSnapshot / Infinity Canvas layers.

None of those adapters should bypass the cutoff, snapshot hash, finality policy or immutable forecast contract.
