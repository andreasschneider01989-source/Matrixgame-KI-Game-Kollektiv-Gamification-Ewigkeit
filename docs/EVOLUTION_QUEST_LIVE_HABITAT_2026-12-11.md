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

**Verified GitHub Actions run:** [Evolution Quest Live Habitat — successful run](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/48680735474).

- Java 17 compilation: successful.
- Deterministic self-test suite: **122 checks passed**.
- Existing 320×200 / Tick-306 regression preserved: population 56, births 44, deaths 18, all six teams retained a citadel, six Level-2 units produced and alive.
- Reproducible 80-tick run, seed `20261116`, world 320×200: population 41, births 15, deaths 0, six citadels, two Level-2 units produced.
- The workflow produced an HTML Canvas report and retains it as a GitHub Actions artifact.

The workflow also packages a runnable Java 17 JAR, a Windows starter batch file and this quickstart as the `matrixgame-evolution-quest-starter` artifact. The GUI has not been manually acceptance-tested on the user's Windows/Eclipse desktop yet.

## Next coherent increments

1. Persistent, loadable signed-coordinate chunks so the procedural frontier can become a real evolving world.
2. More plant and soil types with explicit water/energy/resource budgets.
3. Unit-to-unit messages and task requests for watering, gathering and habitat restoration.
4. A separate cooperative multi-agent evaluator alongside Minimax, Alpha-Beta, BFS and evolutionary policies.

## Tactical Unit Fight adapter — 11 December 2026

The new **Unit Fight Arena** button creates an isolated tactical copy from the existing Evolution GameObject model. It maps each selected living unit's team, current/max HP, attack damage, armor and energy into a UnitFightProfile. Up to three living units from team 0 and team 1 are copied into the test arena.

- Both teams act in deterministic rounds; each living unit targets the opponent with the lowest remaining HP.
- Attack strength is reduced as energy runs down and is mitigated by the target's armor.
- The result reports the competitive winner, surviving units and remaining HP separately from a shared survival score.
- The arena runs on copied values. It does not damage, remove, move or otherwise modify the units in the live Evolution world.

**Important boundary:** this is the first adapter and a small tactical GAME/MODEL, not yet a full import of the historical Unit Fight source files. It does not yet use Minimax as its tactical controller. The existing Minimax / Alpha-Beta button remains a separate teaching micro-quest. A later adapter can compare Minimax, Alpha-Beta, MCTS and cooperative policies against the same UnitFightProfile interface.

## Standalone Windows JAR v2

The build now creates a direct executable MatrixgameEvolutionQuest.jar and a complete Windows ZIP with:
- Start-Evolution-Quest.bat — launches the JAR from its own folder and reports startup errors.
- Test-Evolution-Quest.bat — runs the full deterministic self-test suite and keeps the output window open.
- QUICKSTART.md, VERSION.txt, SHA256SUMS.txt and the generated HTML Canvas report.

The Windows test launcher and CI invoke the packaged JAR with the explicit -Djava.awt.headless=true setting. This is important on machines where a display environment variable exists but no display server is reachable. The CI job tests the packaged JAR itself with java -jar ... --self-test, rather than testing only loose class files. This catches manifest and packaging errors that a compile-only test would miss.

The interactive Swing GUI still requires a desktop environment. CI verifies compilation, the headless test path, the packaged JAR manifest and the reproducible batch simulation; manual acceptance on the user's Windows desktop remains pending.
