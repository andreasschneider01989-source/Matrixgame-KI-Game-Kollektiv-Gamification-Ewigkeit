# Causal Graph Adapter v0.1

**Status:** additive prototype; Node 22 CI PASS on 2026-12-03 (88/88 full-suite tests).  
**Module ID:** `org.matrixgame.visualization.causal-graph-adapter`

## Purpose

Convert the Causal State Engine's event trace into a deterministic, time-indexed graph. The adapter is renderer-neutral: it does not draw, mutate the simulation, infer causal relations, or execute model rules. It also exposes a read-only entity snapshot compatible with the existing Axis Mapping projection.

## Pipeline

`Causal State Engine trace → Causal Graph → Axis Mapping → Canvas projection`

The core graph uses variable-time nodes (`variableId@tick`) and edges representing declared computational inputs to state updates. Event IDs and rule IDs remain attached as provenance.

## Validation guarantees

- Unique event IDs; finite values and times; positive time steps.
- `delta ≈ after - before` within a scale-aware numerical tolerance.
- Every input comes from exactly the preceding tick.
- Repeated variable/tick nodes must agree on value and simulation time.
- Each declared input must map to exactly one matching edge; no missing, duplicate or invented edge is accepted.
- Deterministic sorting makes output independent of input array order.
- Positive resource limits bound event and edge counts.
- Getter-backed properties are read as absent rather than invoked.
- No network, filesystem, dynamic code or canonical-state write.

## Epistemic boundary

A graph edge means: **the simulation rule declared this variable as an input when computing that output**. It does not establish that the same relationship is causal in the real world. Empirical causal claims need separate measurements and study design. The event trace does not carry physical units for variable values, so the adapter intentionally leaves the value unit blank; simulation time is declared in seconds.

## Axis Mapping bridge

`toAxisMappingSnapshot(graph)` returns read-only entities with `time`, `value` and `tick` variables. The existing `projectSnapshotVariables` can then map any two dimensions onto canvas axes. This is a data adapter only; the Canvas UI is not yet wired to import a causal trace directly.

## Design references

- [ECS.js](https://github.com/PJensen/ecs-js): deterministic, caller-driven simulation state.
- [swarm-simulator](https://github.com/RossAdrian/swarm-simulator): tick-by-tick logs separated from visualization and replay inspection.
- [LiteGraph](https://github.com/next-gx/litegraph): editable node/edge graph interaction on Canvas2D.
- [SameSim](https://github.com/ImCYMBIOT/samesim): deterministic event ordering and pluggable domain adapters.

These are architectural inspirations only, not runtime dependencies or validation evidence for this module.

## Tests

`node --test apps/infinity-canvas-mvp/tests/causal-graph-adapter.test.js`

The tests cover deterministic ordering, event/edge consistency, duplicate IDs, delta integrity, source tick checks, conflicting node values, getter safety, resource limits, empty traces, and compatibility with Axis Mapping.
