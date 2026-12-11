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

## Infinity Canvas — active chunk world v3

The Evolution world now uses signed world coordinates rather than treating 320×200 as a hard wall. Units may move into negative and positive coordinates beyond the starter region. The old dashed starter-area rectangle is removed from the Canvas.

- Chunk size: 64×64 world cells.
- Chunks are generated deterministically from the world seed and signed chunk coordinates when they enter the visible view or when an Evolution unit crosses into unexplored territory.
- Every generated chunk receives a biome identity and active habitat entities: water, seeds, multiple plant species and mature trees.
- The five biomes are meadow, forest, wetland, highland and dry steppe. Their species distributions and water density differ.
- Chunks and their entities remain loaded in memory during the current session. Unvisited chunks regenerate from the seed after a restart; player modifications are not yet saved to disk.
- To keep rendering responsive when zoomed far out, visible chunk generation is capped to an 9×9 window around the camera. Panning farther continues streaming new regions.
- Coordinates are practically unbounded within a safety range of ±1,000,000,000 cells. This is a finite integer representation, not a mathematical infinity.

The live habitat now has six species: meadow flower, fern, berry bush, apple tree, cactus and moss. Their germination, maturity and fruit intervals differ. Species identity carries from seed to plant to tree; fruits use the ordinary FOOD collection path with species-specific energy values. The HUD shows current biome, signed chunk position, loaded/procedural chunk counts and observed species diversity.

The Canvas is not merely painted scenery beyond the map: generated chunks contain GameWorld objects and participate in the same perception, collision, movement and habitat-tick systems. The initial starter region remains 320×200 only as the original spawn/evolution setup area, not as the outer world boundary.

## Tests and verification

**Verified GitHub Actions run:** [Evolution Quest Live Habitat — successful run](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/48680735474).

- Java 17 compilation: successful.
- Deterministic self-test suite: **122 checks passed**.
- Existing 320×200 / Tick-306 regression preserved: population 56, births 44, deaths 18, all six teams retained a citadel, six Level-2 units produced and alive.
- Reproducible 80-tick run, seed `20261116`, world 320×200: population 41, births 15, deaths 0, six citadels, two Level-2 units produced.
- The workflow produced an HTML Canvas report and retains it as a GitHub Actions artifact.

The workflow also packages a runnable Java 17 JAR, a Windows starter batch file and this quickstart as the `matrixgame-evolution-quest-starter` artifact. The GUI has not been manually acceptance-tested on the user's Windows/Eclipse desktop yet.

## Next coherent increments

1. Save/load of modified chunks and player-created habitats across JAR restarts.
2. Seasonal cycles, soil moisture diffusion, nutrient budgets and species-specific spread.
3. Unit-to-unit messages and task requests for watering, gathering, exploration and habitat restoration.
4. Compare Minimax, Alpha-Beta, MCTS, evolutionary policies and cooperative multi-agent strategies on shared tactical and ecological benchmarks.



## Infinity Canvas v3 — verification scope

New deterministic tests verify that negative coordinates and coordinates beyond the starter rectangle are valid, procedural signed chunks contain active habitat entities, revisiting the same seed/chunk recreates the same ecology, all six species exist in the starter region, and a unit can cross the negative chunk seam without an invisible map wall.

## Tactical Unit Fight adapter — 11 December 2026

The new **Unit Fight Arena** button creates an isolated tactical copy from the existing Evolution GameObject model. It maps each selected living unit's team, current/max HP, attack damage, armor and energy into a UnitFightProfile. Up to three living units from team 0 and team 1 are copied into the test arena.

- Both teams act in deterministic rounds; each living unit targets the opponent with the lowest remaining HP.
- Attack strength is reduced as energy runs down and is mitigated by the target's armor.
- The result reports the competitive winner, surviving units and remaining HP separately from a shared survival score.
- The arena runs on copied values. It does not damage, remove, move or otherwise modify the units in the live Evolution world.

**Important boundary:** this is the first adapter and a small tactical GAME/MODEL, not yet a full import of the historical Unit Fight source files. It does not yet use Minimax as its tactical controller. The existing Minimax / Alpha-Beta button remains a separate teaching micro-quest. A later adapter can compare Minimax, Alpha-Beta, MCTS and cooperative policies against the same UnitFightProfile interface.

## Standalone Windows JAR v4 — Performance & Seasons

The build now creates a direct executable MatrixgameEvolutionQuest.jar and a complete Windows ZIP with:
- Start-Evolution-Quest.bat — launches the JAR from its own folder and reports startup errors.
- Test-Evolution-Quest.bat — runs the full deterministic self-test suite and keeps the output window open.
- QUICKSTART.md, VERSION.txt, SHA256SUMS.txt and the generated HTML Canvas report.

The Windows test launcher and CI invoke the packaged JAR with the explicit -Djava.awt.headless=true setting. This is important on machines where a display environment variable exists but no display server is reachable. The CI job tests the packaged JAR itself with java -jar ... --self-test, rather than testing only loose class files. This catches manifest and packaging errors that a compile-only test would miss.

The interactive Swing GUI still requires a desktop environment. CI verifies compilation, the headless test path, the packaged JAR manifest and the reproducible batch simulation; manual acceptance on the user's Windows desktop remains pending.

## Performance & seasonal ecology v4 — 11 December 2026

### Hot-path indexes

The active simulation now maintains:
- a cell-to-objects index for collision and interaction queries;
- a chunk-to-objects index for viewport rendering and chunk streaming;
- an ID index for object resolution;
- cached per-type counts for HUD, limits and ecosystem statistics.

Object add/remove, movement, push and scenario reset update these indexes. Regression tests independently rebuild expected cell/chunk/ID/type membership and compare it with the live indexes. The renderer queries only visible chunks rather than sorting every object in the world on every repaint.

### Chunk sleep / wake

The Canvas streams visible chunks into the active simulation set. Chunks outside the camera window are parked when they contain no active mobile units or buildings. Their GameObject instances and changed habitat values are retained in a per-session dormant-chunk cache, outside the per-tick controller and perception loops. When the camera returns, the same instances are reactivated and spatial indexes rebuilt for those entities.

Living creatures, buildings and interactive mobile units keep their chunks active, so agents are not silently frozen while travelling away from the camera. The parked cache is still in process memory; this is not yet a disk-backed persistence format. Unvisited chunks remain deterministic from the world seed.

### Four seasons and soil climate

- Seasonal cycle: spring, summer, autumn and winter, 120 ticks per season.
- Climate updates every four ticks to avoid unnecessary per-tick work.
- Five biome rainfall baselines and season-specific rainfall/growth coefficients influence soil moisture.
- Adjacent water provides local moisture recharge.
- Seed germination depends on species-specific moisture requirements.
- Plant maturity and tree fruit timers depend on season and moisture; soil nutrients gradually replenish and are consumed by vegetation.
- Species identity and soil/moisture values carry from seed to plant to tree.

The seasonal and moisture rules are deterministic game-model parameters, not calibrated field ecology.

### Benchmark mode

The executable JAR supports:

`java -Djava.awt.headless=true -jar MatrixgameEvolutionQuest.jar --benchmark 300 20261116 320 200`

The run performs a short warm-up, then reports average, median (p50), p95 and maximum simulation tick time together with active object and chunk counts. Timings depend on the user's CPU, Java runtime, memory and background load; CI reports them as diagnostics rather than asserting a hardware-dependent pass/fail threshold.


### v4 build verification

- Final push build: [workflow run #65](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/48689598060) — success.
- Final PR validation: [workflow run #66](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/48689605412) — success.
- **139 deterministic self-tests passed** from the packaged executable JAR.
- Tick-306 regression: population 89, births 68, deaths 11, food collected 569, all six teams retained at least one citadel; 10 Level-2 units alive and 8 produced.
- 80-tick run: population 42, births 15, deaths 0, food collected 110, all six teams with citadels and 3 Level-2 units alive/produced.
- Benchmark after 30 warm-up ticks and 270 measured ticks on the GitHub runner: average 9.815 ms, p50 9.783 ms, p95 16.090 ms, max 22.817 ms; 1,666 active objects, 59 creatures, 16 active chunks and 16 parked chunks.
- Every SHA-256 entry in the final Windows package verified successfully. The individual JAR was downloaded and run through the 139-check self-test in the build container.

Benchmark numbers are specific to the CI machine and JVM. They are diagnostic, not a promise of the same timing on the user's desktop. GUI acceptance on the user's Windows machine remains a manual check.

---

## Evolution Quest v5 — gameplay visibility, colony economy and camera

**Date:** 11 December 2026  
**Source:** `feature/evolution-quest-gameplay-camera-v5-2026-12-11`  
**Status:** Java 17 CI passed on 11 December 2026 (PR workflow run #73).

### Verified result — deterministic 306-tick regression

```text
tick=306 | population=48 | births=16 | deaths=3 (starvation=0, combat=3)
food=375 | citadels=16 | teamsWithCitadel=6 | depots=6
crystals=98 | storedGems=16 | heavyUnits=7
level2Live=11 | level2Produced=11
```

All six teams established at least one citadel. The run collected food and crystals, built depots, stored crystals, produced heavy guardians, and produced Level-2 cells. The expanded death ledger distinguishes starvation from all combat deaths.

- 142 deterministic self-tests passed in the packaged JAR.
- Java 17 compilation and package checks passed.
- CI benchmark (GitHub runner, not the user's desktop): average 6.433 ms, p50 5.968 ms, p95 11.830 ms, max 16.299 ms; 1,414 active objects, 47 creatures, 12 active chunks and 14 cached chunks.
- Reproducible 80-tick simulation and package checksum validation passed.
- Build run: `https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/48692284163`.

### What changed after v4 feedback

- Startup now frames the whole starter world rather than focusing on a single central habitat seed at 10× zoom. The six team starting areas are visible together, so autonomous movement, gathering and construction can be observed.
- Each team start receives a nearby crystal patch. Procedurally generated 64×64 chunks also contain deterministic crystal nodes.
- The six-team HUD shows crystal collection, stored depot crystals, depot count, heavy guardians, live Level-2 population and stored biomass.
- The existing food → biomass → team citadel → Level-2 production loop is retained.
- The crystal logistics loop is extended: units can route toward crystals, build a team depot, bring crystals back to their own depot and produce a 60-HP heavy guardian after eight stored crystals. Depot storage and production are team-locked.
- Depots are kept active during chunk streaming and heavy guardians can spawn around depots in signed-world coordinates.
- Long-distance seed-care detours no longer take priority over the core colony economy; adjacent habitat care remains active.

### Camera navigation

- Right/middle drag uses one pixel-based camera pan helper and scales correctly with the current zoom.
- Drag release always ends an active pan, even when Swing reports a different mouse-button mask on release.
- Mouse-wheel zoom has a testable cursor-anchor helper: the world coordinate beneath the cursor remains fixed while zooming.
- Added deterministic checks for cursor-anchored zoom and 120×-zoom pixel-accurate panning without changing entity coordinates.
- The initial 0 key / overview button frames the starter world and six teams together.

### Verification still required

The expanded 306-tick regression now additionally checks that autonomous teams collect crystals, create depots, store crystals and produce heavy guardians. The Java 17 GitHub Actions workflow packages the standalone JAR, Windows launch/test scripts, quickstart and HTML report. CI results and measured counts must be recorded only after the workflow completes. Manual GUI acceptance on the user's Windows desktop remains necessary for final mouse feel and display acceptance.

---

## Evolution Quest v6 — observability, crystals and persistent sandbox

**Date:** 11 December 2026  
**Source:** feature/evolution-quest-observability-v6-2026-12-11  
**Status:** Java 17 CI passed on 11 December 2026 (PR workflow run #82).

### Verified result

- **149 deterministic self-tests passed** in the packaged JAR.
- Java 17 compilation, packaged-JAR launch checks, 80-tick simulation and all SHA-256 package checks passed.
- The 306-tick economy regression produced: 98 collected crystals, 6 team depots, 16 stored crystals, 7 heavy guardians, 16 citadels across all six teams, and 11 Level-2 units produced/live.
- GitHub CI benchmark: average 6.136 ms, p50 5.069 ms, p95 12.147 ms, max 17.493 ms; 1,414 active objects, 47 creatures, 12 active chunks and 14 cached chunks. These measurements are specific to the GitHub runner, not the user's desktop.
- The downloaded final JAR independently passed the same 149-check self-test; all archive checksums verified.
- Manual mouse/rendering acceptance on the user's Windows desktop remains pending.

Build: https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/48694629714

### Gameplay and visibility

- The opening camera focuses on the first living settlement at a readable scale rather than compressing the 320×200 starter world into a tiny overview.
- Six team-focus buttons and keyboard shortcuts 1–6 centre the selected people and follow its living units/buildings. If that people becomes extinct, the camera automatically switches to another living people. Shortcut 0 / **Alle Völker** returns to the complete overview and releases auto-follow.
- Team-follow zoom adapts to the settlement's occupied bounds, but manual wheel zoom keeps the user's chosen scale. Manual panning releases follow so the user can explore freely.
- At wide zoom, screen-space markers retain visible silhouettes for creatures, heavy guards, crystals, food, water, seeds, plants, trees, citadels and depots.
- The biosphere HUD now shows population roles and per-team population counts alongside habitat diversity, climate, storage, crystals and production.

### Crystal brush

- Added **Kristall setzen** to the habitat tools.
- A click on a free cell creates a visible, collectable stack of eight gems. The GameWorld.placeCrystal helper validates the target, updates all spatial indexes and rejects occupied cells.
- Crystal placement has deterministic headless regression checks.

### Open biosphere versus lineage challenge

- The default six-team sandbox no longer sets gameOver when the blue lineage meets its victory threshold or becomes extinct. This prevents a single team's objective from freezing the entire ecosystem.
- The original blue-lineage win/loss rules remain available through an explicit **Linien-Quest** toggle. The challenge is opt-in; the open biosphere is the default.
- Self-tests cover both blue-team extinction and victory-threshold cases in the default sandbox, plus the optional challenge's extinction outcome.

### Verification

Java 17 compilation, packaged JAR self-tests, benchmark, reproducible simulation and package checksum validation run in GitHub Actions. Manual GUI acceptance on the user's Windows desktop remains the final check for camera feel and rendering clarity.

