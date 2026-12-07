# Universal Grid Lab — Dynamic Zoom and adaptive evolution fidelity

**Status:** exploratory headless adapter, Draft PR.  
**Reference engine:** `MatrixgameUniversalGridLab_v13_0.GameWorld`.  
**Evidence label:** software experiment / MODEL, not an empirically calibrated ecology model.

## Why this simulator

The v0.13 Evolution Lab already includes six teams, inherited sensor/operation genes, immutable tick snapshots, central action resolution, food regeneration/collection, predation, reproduction, mutation, ecological-role adaptation, citadels, biomass delivery and Level-2 production.

The existing 64×64 frontier in `WorldCanvas` is a procedural render-only region outside the finite active world. It is not persistent chunk simulation. The active world still executes a full base tick.

## The key separation

- **Dynamic Zoom / Render LOD:** controls how the world is drawn (FULL, REGIONAL, CHUNK).
- **Simulation fidelity:** controls how much decision/perception work remote agents receive (EXACT, APPROXIMATE, LOW_ACTIVITY).

Changing the camera zoom must not change the simulation region plan or canonical state.

## First experiment modes

| Mode | Exact focus region | Remote active regions |
|---|---|---|
| EXACT_REFERENCE | Full policy and perception | Full policy and perception |
| SPATIAL_PERCEPTION_LOD | Full policy and perception | Cap sensor ranges to 3 cells |
| TEMPORAL_DECISION_LOD | Decision every base tick | Decision every Nth base tick |
| MODEL_LOD | Genetic evaluator | Existing simpler EvolutionController policy |
| COMBINED_APPROX | Full policy and perception | All three approximations |

**Important:** this first slice does not skip world ticks. Food regeneration, action resolution, resource handling and creature lifecycle/metabolism still advance on every base tick. Temporal LOD suppresses selected remote creature decisions only. Spatial LOD reduces the candidate perception window, but the global immutable WorldSnapshot is still created. Model LOD uses the same legal-action mask and central resolver with a simpler policy. These limits are deliberate and measured.

## Metrics

Each run reports:
- team populations, births, deaths, starvation and predation;
- food spawned, collected and remaining;
- buildings, stored resources, building divisions and elite production;
- average energy, fitness, generation and genome diversity;
- per-region object / creature / building / food counts and fidelity state;
- snapshot object views, decision contexts, perceived object views, full and simplified policy evaluations, skipped decision slots;
- observed elapsed milliseconds (not by itself a performance claim);
- canonical state digest excluding runtime and camera data.

Comparison reports absolute and relative population delta plus changes in births, deaths, food collected, buildings, energy and fitness. Matching digests are reported but not required; approximations are expected to diverge in some scenarios.

## Reproducibility

Use identical seed, world size, requested base ticks, focus chunk and temporal stride across modes. Repeat a mode to verify same-mode determinism before comparing it with EXACT_REFERENCE.

## Known limitations / later phases

- No spatial aggregation of creatures, buildings or resources yet.
- No persistent sleeping/wakeable chunk lifecycle.
- No world-level time-step skipping; all base ticks continue.
- No claim of mathematical equivalence or real ecological validity.
- Boundary synchronization and aggregate-state reconstruction are future model-specific work.
