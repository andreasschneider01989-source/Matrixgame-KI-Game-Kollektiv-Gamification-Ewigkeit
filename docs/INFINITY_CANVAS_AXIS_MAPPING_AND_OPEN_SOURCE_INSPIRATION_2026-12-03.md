# Infinity Canvas – Variable Axis Mapping MVP 1

**Status:** additive prototype on `feature/infinity-canvas-axis-mapping-2026-12-03`  
**Parent:** `feature/infinity-canvas-tactical-grid-planner-2026-12-01`  
**Issue:** #167

## Purpose

Add a deterministic, read-only scatter projection of numeric entity variables. The original snapshot remains canonical and unchanged. This first increment supports LINEAR scaling only.

## Data contract

- Source: `WorldSnapshot.entities[].variables`.
- Demo: `apps/infinity-canvas-mvp/data/asterion-axis-demo.v1.json` (fictional, seed 42, three entities and three declared variables). Import it through the Canvas **Import WorldSnapshot** control.
- Optional metadata: `WorldSnapshot.variableDescriptors` (array or keyed object); supported fields are `id/key/name/label/unit/description`.
- Numeric variables without metadata remain usable but display an empty unit and an explicit "unit not declared" description.
- An entity is plotted only when both selected values are finite numbers.
- Missing, null, NaN and infinite values are excluded and counted.
- Constant domains are expanded by a small deterministic margin to avoid division by zero.
- No values or units are invented. The Canvas does not infer a physical dimension from a variable name.

## API

`discoverNumericVariables(snapshot)` returns stable variable descriptors.

`projectSnapshotVariables(snapshot, mapping, width, height, padding)` returns screen points, data domains, visible count and invalid/missing count.

The view projection is deterministic and does not mutate the source snapshot.

## Current limitations

- LINEAR only; LOG and other transforms are deliberately rejected.
- No interpolation, causal inference or forecasting.
- No arbitrary expression execution.
- A variable without a descriptor has no declared unit.
- The Snapshot Inspector now exposes X/Y selectors and a read-only scatter plot. Browser/manual verification remains pending.

## Inspiration and design transfer

- **Battle for Wesnoth:** hex-grid tactical play, explicit unit capabilities, terrain and campaign progression. Transfer the clarity of tile costs, unit state and explainable action previews; do not copy combat-centric objectives.
- **Freeciv / FreeOrion:** turn-based 4X layers for technology, diplomacy, exploration and resource constraints. Transfer long-horizon planning, tech trees and multi-turn consequences.
- **Mindustry:** visible production chains, bottlenecks, logistics and automation. Transfer inspectable material-flow networks and bottleneck quests.
- **OpenTTD:** network planning, throughput, routing and economic feedback. Transfer route overlays and measurable system performance.
- **OpenSpiel:** common game API and algorithms across cooperative, general-sum, sequential/simultaneous and imperfect-information games. Use as an algorithmic reference or optional Python experiment adapter, not as a required Canvas dependency.
- **PettingZoo:** explicit multi-agent environment interfaces, with sequential AEC and simultaneous Parallel APIs. Useful for future agent scheduling contracts.
- **Mesa:** modular agent-based modeling, spatial grids, data collection, analysis and browser visualization. Useful as a research comparison for MYCELIUM and Second Earth scenarios.

The design lesson is to separate the authoritative simulation, agent API, strategy policy, visualization, and learning/quest layer. The same world snapshot should support multiple views and multiple game rules.

## Next implementation quests

1. Verify the integrated Snapshot Inspector with real WorldSnapshot fixtures and browser testing.
2. Add descriptor/unit legend and exportable view-state JSON.
3. Add causal and communication edge overlays as independent layers.
4. Add a time scrubber over stored snapshots/events.
5. Add an ASTERION fixture with explicit fictional physics parameters and a stable seed.
6. Add agent action proposals with observation boundaries and deterministic resolution.


## Upstream references

These links are research references, not copied code or bundled dependencies:

- Battle for Wesnoth: https://github.com/wesnoth/wesnoth
- Freeciv: https://github.com/freeciv/freeciv
- Mindustry: https://github.com/Anuken/Mindustry
- OpenTTD: https://github.com/OpenTTD/OpenTTD
- OpenSpiel: https://github.com/google-deepmind/open_spiel
- PettingZoo: https://github.com/Farama-Foundation/PettingZoo
- Mesa: https://github.com/mesa/mesa

Before copying or adapting code, assets, maps, rulesets or data, review the exact upstream license and any asset/data-specific terms. This prototype currently contains original Matrixgame code only.
