# Matrixgame Evolution Quest — Live Habitat

**Date:** 11 December 2026  
**Engine:** `rhgr.MatrixgameUniversalGridLab_v13_0`  
**Status:** exploratory game-model extension, stacked draft PR  
**Evidence label:** deterministic software MODEL / GAME, not a biologically calibrated ecosystem.

## Purpose

This update extends the existing six-team Evolution Lab instead of replacing it with a separate mini-game. The same `GameWorld`, tick loop, immutable perception snapshots, legal-action resolver, genetic agents, food collection, reproduction, diplomacy, citadels and resource logistics remain authoritative.

The habitat quest makes water, seeds, plants, trees and fruit actual world entities. They can be inspected visually, placed by the human player, changed by world ticks and interacted with by the existing evolution agents.

## Habitat lifecycle

| Entity | Rule in this game model |
|---|---|
| WATER | Provides the local condition required for adjacent seed growth. |
| SEED | Gains one growth point per four wet ticks; three growth points create a PLANT. |
| PLANT | Grows for six world ticks, then becomes a TREE. |
| TREE | Produces a normal FOOD fruit every four ticks when a free adjacent cell exists. |
| Fruit | Uses the existing FOOD collection resolver, adding energy and one biomass inventory token to the collector. |

These are deliberately simple game rules. They are not claims about the timescale or physiology of real plants.

## Agent integration

The habitat rules are executed in the existing Evolution world tick. The existing `strategicEvolutionAction` now:

1. Keeps the existing urgent adjacent-food collection and hunger response first.
2. Cares for an adjacent seed with the existing typed `USE` action when the unit has a modest energy reserve.
3. Moves toward a visible seed when energy is stable, then cares for it on the next decision.
4. Continues with the existing founding, biomass delivery, reproduction and other strategy priorities.

The explicit agent-care action and fruit collection are covered by headless tests. Tree fruit is deliberately represented as ordinary FOOD so we do not create a second nutrition subsystem.

## Human participation

- `V`: switch between Boulder Dash and Evolution (Evolution is the default).
- Select **Wasser setzen**, **Samen setzen**, **Pflanze setzen** or **Baum setzen**, then left-click a free cell inside the active simulation.
- **Auswählen** returns to object selection.
- Select a creature and toggle **Ausgewählte Unit: KI/MENSCH** to take direct control.
- `Q/E` cycles the action modes. Choose `USE`, then use a direction key or direction button to care for an adjacent seed or water source.
- `T` toggles evolution auto-run; `P` pauses; the speed slider changes tick cadence.
- Right/middle mouse drag pans; the mouse wheel zooms; **Weltübersicht (0)** fits the active simulation.

The start view focuses on the seeded habitat. The HUD shows current water, seed, plant, tree, fruit-production, fruit-harvest and care-action counts.

## Minimax learning micro-quest

The **Minimax / Alpha-Beta** button demonstrates a small MAX/MIN decision tree with deterministic leaf values. The test verifies that alpha-beta pruning preserves the minimax value while evaluating fewer leaves.

This is intentionally separate from the six-team ecosystem. Classic minimax assumes a clearly defined adversarial two-player zero-sum utility. It is not automatically an optimal policy for multi-team ecology or cooperative resource allocation. Those scenarios need explicit multi-agent or shared-utility evaluations.

## Collective Flourishing Index (MODEL)

The HUD includes a transparent illustrative score:

- 35% population/survival signal
- 25% habitat count
- 25% food availability
- 15% distinct living genomes

The value is a game-design feedback signal, not a validated scientific, psychological or biological metric. It does not rank the worth of organisms or teams.

## Infinity boundary — accurate scope

The Evolution scenario no longer renders a solid wall perimeter around its active area. The existing procedural Infinity Frontier remains visible outside that area, and the camera can zoom and pan freely.

However, the active v0.13 simulation still has finite configured dimensions (the default interactive world is 320×200). The frontier beyond it is currently a procedural visual background, not yet a persistent, agent-simulated infinite chunk world. Movement and active ticks remain bounded by the current world model. This distinction is kept explicit in the HUD and interaction feedback.

## Tests and verification

The branch adds headless checks for:

- Minimax value preservation and alpha-beta pruning.
- Initial water/seed placement and adjacency.
- Seed germination and plant-to-tree growth.
- Tree fruit production and reuse of the existing food collection resolver.
- The existing Evolution strategy choosing the typed seed-care action.
- The existing v0.13 120-tick population accounting and 320×200 / Tick-306 regressions.

GitHub Actions compiles the Java 17 source, runs the full deterministic self-test suite, and produces an 80-tick HTML Canvas report from seed `20261116`.

## Next coherent increments

1. Persistent, loadable signed-coordinate chunks so the procedural frontier can become a real evolving world.
2. More plant and soil types with explicit water/energy/resource budgets.
3. Unit-to-unit messages and task requests for watering, gathering and habitat restoration.
4. A separate cooperative multi-agent evaluator alongside Minimax, Alpha-Beta, BFS and evolutionary policies.
