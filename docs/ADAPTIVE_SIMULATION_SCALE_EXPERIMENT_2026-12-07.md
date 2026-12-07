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

## Initial CI sample — 7 December 2026

**Configuration:** Java 17, seed `20261116`, world `320×200`, 30 completed base ticks, focus chunk `(0,0)`, temporal stride 2. One run per mode on the same hosted runner.

| Mode | Population (Δ vs exact) | Births | Food collected | Decision contexts (Δ) | Perceived views (Δ) | Skipped decisions | Observed runtime |
|---|---:|---:|---:|---:|---:|---:|---:|
| EXACT_REFERENCE | 32 (reference) | 8 | 52 | 1,519 (0) | 25,568 (0) | 0 | 1,699 ms |
| SPATIAL_PERCEPTION_LOD | 33 (+1 / +3.1%) | 9 | 43 | 1,793 (+274) | 9,058 (-16,510 / -64.6%) | 0 | 573 ms |
| TEMPORAL_DECISION_LOD | 31 (-1 / -3.1%) | 7 | 39 | 864 (-655 / -43.1%) | 15,090 (-10,478 / -41.0%) | 377 | 597 ms |
| MODEL_LOD | 30 (-2 / -6.3%) | 6 | 42 | 1,529 (+10) | 26,551 (+983) | 0 | 673 ms |
| COMBINED_APPROX | 30 (-2 / -6.3%) | 6 | 25 | 1,037 (-482 / -31.7%) | 7,768 (-17,800 / -69.6%) | 368 | 372 ms |

All five runs completed 30 ticks, registered zero deaths and retained six buildings. The combined run used 56 full genetic-policy evaluations and 297 simplified-policy evaluations. The model-only run used 63 full and 405 simplified evaluations.

### Interpretation

- Spatial perception reduced the number of perceived object views by 64.6%, but decision contexts increased by 274. The changed perception altered agent activity and the population trajectory; fewer inputs per agent do not automatically mean fewer total decisions.
- Temporal decision LOD reduced decision-context construction by 43.1% and skipped 377 peripheral decision slots, while every base world/lifecycle tick still ran.
- Model LOD replaced many full genetic policy evaluations with the simpler policy, but did not reduce total contexts or perceived objects in this sample.
- Combined approximation reduced perceived views by 69.6% and decision contexts by 31.7%. Population was two units below the exact run; food collection was 27 lower.

The elapsed times are single-run observations, not a reproducible speedup benchmark. The result is a first within-model comparison, not evidence of equivalence or real-world ecological validity. Existing self-tests separately verify same-seed digest reproducibility for EXACT_REFERENCE and COMBINED_APPROX.
