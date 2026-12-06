# Forecast Ledger Core — architecture

## Authority and boundaries

The module stores typed, immutable temporal records. It is not a world-state authority and does not execute a simulation. A `TemporalSnapshot` is a point-in-time input assembled from observations that were available at the declared cutoff. It is suitable for a run, while `ForecastRecord` and `EvaluationRecord` are separate outputs.

## Temporal availability

Every source observation keeps four timestamps separate:

- `eventTime`: when the event or measured period occurred.
- `sourcePublishedAt`: publication time of the source, if known.
- `providerAvailableAt`: when the provider exposed the record to consumers.
- `ingestedAt`: when this installation ingested it.

A record is usable at cutoff `T` only when `max(providerAvailableAt, ingestedAt) <= T`. Event time alone never makes a record available. This blocks delayed provider records and records ingested locally after the cutoff.

## Identity and reproducibility

Snapshot hashes are calculated from the cutoff and a stable, sorted representation of every retained observation. Run IDs use model ID/version, code version, dataset hash, seed and sorted parameter pairs. Forecast IDs bind the issue time, data cutoff, target window, baseline, forecast values and RunManifest ID.

The Java implementation uses SHA-256 and length-prefixed canonical fields. It intentionally does not promise bitwise reproducibility for floating-point model engines beyond the exact values encoded into the manifest and forecast.

## Forecast immutability

Java records and defensive copies protect the stored values from mutation. Any revision is a new forecast ID and must preserve its relationship to the previous record in a future ledger/persistence adapter. The current module does not implement database persistence or a revision chain.

## Baselines and metrics

The included baselines are deliberately simple and interpretable:

- `lastWeekBaseline`: sum the seven corresponding daily values from the previous week.
- `rollingFourWeekMeanBaseline`: mean the last 28 complete daily values and scale to the requested horizon.

Both require one observation per UTC day and a consistent unit. Missing observations cause an explicit error rather than imputation. Point metrics are MAE, RMSE and MASE. Probabilistic metrics such as CRPS or Brier score are intentionally not yet implemented; their definitions and input distributions should be added in a separate reviewed slice.

## Next adapters

1. A persistence/serialization adapter for the versioned JSON schemas.
2. A source adapter with licensing, retrieval, availability and revision metadata.
3. A rolling-origin backtest runner.
4. A read-only adapter for SceneSnapshot / Infinity Canvas layers.

None of those adapters should bypass the cutoff, snapshot hash or immutable forecast contract.
