# LIFE Quest 016 — Perception Matrix

## Purpose
Evaluate configurable agent observation channels against the same fixed world. This is a synthetic software/game experiment, not an ecological forecast or a claim about real-world intelligence.

## Observation contract
`WorldState → ObservationEnvelope → PolicyProposal → Resolver → Metrics → VersionedResult`

The authoritative world remains separate from each agent's observation envelope. The builder returns only enabled channels; disabled channels are absent rather than represented by hidden values.

| Channel | Meaning | Default policy |
|---|---|---|
| `LOCAL_RADIUS` | Active resources within a configured Manhattan radius | opt-in per profile |
| `MAP_KNOWLEDGE` | Static terrain and static resource markers; no dynamic depletion state | opt-in, disabled in local-only profile |
| `LIVE_WORLD` | Current active-resource state across the map | opt-in |
| `COMMUNICATION` | Messages explicitly present in the agent inbox | opt-in |

Static map markers and dynamic live-world facts are intentionally separate. A map-aware agent can know where a resource marker is without being told whether that resource is currently active. Communication cannot appear unless the channel is enabled.

## Run
```bash
node --test research/perception/perception-matrix.test.mjs
node research/perception/run-perception-matrix.mjs
```

The fixed scenario compares `LOCAL_ONLY`, `MAP_AWARE` and `FULL_EXPERIMENTAL` profiles. Output is deterministic and reports channel configuration, visible item counts and serialized observation size.

## Safety and evidence boundaries
- The observation builder never returns the authoritative world object.
- Disabled channels are omitted and covered by serialization leak tests.
- No network, filesystem writes, external APIs, personal data or generated code execution.
- The fixture is synthetic; it does not demonstrate a universal benefit of full-map access.
- This quest implements the perception boundary only. It does not yet change the LIFE Quest 013/014 survival policy or claim agent performance improvements.
- Additive exploratory branch; prior experiments and stable code remain unchanged.
