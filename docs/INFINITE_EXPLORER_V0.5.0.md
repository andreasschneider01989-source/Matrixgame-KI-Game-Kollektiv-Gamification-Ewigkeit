# Infinite Explorer v0.5.0 — Economy, Tactics and Quest Integration

## Scope
A self-contained browser vertical slice extending the 0.4 grid with resource processing, explicit crafting, a pressure-plate puzzle and a tactical cave enemy. It reuses patterns from repository-owned economy, BoulderDash, combat and Condition Quest PRs without pretending those runtimes are already connected.

## Terminology
- **Unit:** controllable / autonomous triangle (Scout, Harvester, Engineer, Guardian).
- **Boulder / Felsblock:** movable yellow rock object, not a Unit.
- **Pressure plate:** fixed tile (31,19); a Boulder on it opens both gates.
- **Gates:** fixed tiles (38,14) and (38,16); the gate state also holds open until an occupied gate cell is clear.
- **Cave Guardian:** hostile enemy with 40 HP.

## Resource symbols
Green B = biomass; orange Fe = ore; purple diamond = crystal; yellow circle = Boulder; colored triangle = Unit; cyan ring = selected Unit. Use the Biomass / Ore / Crystal commands in the right panel to send the selected Unit to the nearest matching deposit. On arrival, the tile stock decreases and faction inventory increases.

## Production economy (all amounts are game inventory units / ME)
| Building | Cost | Effect |
|---|---|---|
| Sawmill | 4 Biomass + 2 Ore | Enables timber recipe |
| Smelter | 4 Biomass + 3 Ore + 1 Crystal | Enables metal recipe |
| Solar Field | 4 Biomass + 2 Ore + 1 Crystal | +2 Energy every 6 ticks |
| Workshop | 4 Biomass + 2 Ore + 1 Crystal | Tools, research and equipment |
| Grove | 8 Biomass + 2 Ore | +1 Biomass every 12 ticks |
| Solar Beacon | 3 Biomass + 7 Ore + 3 Crystal | Infrastructure / legacy quest |

Recipes:
- 3 Biomass → 2 Timber (Sawmill).
- 3 Ore + 2 Energy → 1 Metal (Smelter).
- 2 Timber + 1 Metal → 1 Tool (Workshop).
- 2 Crystals + 1 Metal → Metallurgy technology (Workshop).
- 1 Tool + 1 Metal + 1 Crystal → 2 Pulse Cutter charges (Workshop + Metallurgy).

Recipe inputs, station requirements and tech prerequisites are checked before inventory changes. Failed recipes spend nothing. These game units do not claim SI mass/energy conservation.

## Tactical cave
1. Place a Unit at (28,19), directly left of the marked Felsblock at (29,19).
2. Push right twice: (29,19) → (30,19) → pressure plate (31,19). The Unit moves into the old rock tile after each push.
3. Both cave gates open.
4. Reach the Cave Guardian at (41,16).
5. Fire the Pulse Cutter from an orthogonally adjacent tile. Each charge deals 20 damage; two hits defeat the 40 HP Guardian. The first non-lethal strike may draw a 5 HP retaliation.

A push is only horizontal, requires an empty walkable destination, and cannot release the plate while a Unit / Guardian occupies a gate tile. Gate logic also preserves an open gate until an occupied tile is clear.

## Questbook
13 explicit quest conditions:
Q01 visit four terrain types; Q02 harvest 12 Biomass; Q03 harvest 8 Ore; Q04 build a Grove; Q05 build a Solar Beacon; Q06 capture a neutral control point; Q07 push a Felsblock; Q08 build Sawmill, Smelter, Solar Field and Workshop; Q09 craft 2 Timber and 3 Metal; Q10 craft one Tool; Q11 unlock Metallurgy; Q12 activate the pressure plate; Q13 defeat the Cave Guardian.

## Java / Eclipse modules
- `java/BoulderGridPhysics.java`: discrete gravity, resting, diagonal roll, horizontal push, collision accounting and rock-count invariant.
- `java/MatrixgameCraftingEconomy.java`: typed materials/buildings/recipes, transactional build/craft, tech gating, timed Solar/Grove production and event receipts.
Both are standalone Java 17+ reference classes with executable self-tests. They are not yet wired to the browser world loop.

## Verification performed locally
- Browser startup / UI smoke: PASS; 13 quest cards, no console/page errors.
- Crafting + tactics scenario: four production buildings, biomass/ore/crystal harvesting, timber, three metal batches, Tool, Metallurgy, Pulse Cutter, two-step Felsblock puzzle, gate occupancy hold, gate close/reopen, Guardian defeat, save / restore.
- Separate exploration / expansion scenario: four terrain types; Grove; Solar Beacon; Guardian-role agent captures neutral points.
- Across two controlled browser scenarios, all 13 quest conditions were exercised; they were not completed in one single playthrough.
- Java compile with `--release 17 -Xlint:all -Werror`: PASS.
- Java self-tests: Boulder physics 3 groups; crafting economy 3 groups.
- HTML source check: PASS (92 unique IDs, 118 UI references).

User's Windows desktop acceptance for v0.5.0 remains pending.

## Existing repository modules to integrate through explicit adapters
- PR #285 Economy & Technology: richer material catalog, logistics, diplomacy and production.
- PR #236 Boulder Dash / Grid Lab: canonical cave levels, editor and undo/redo.
- PR #227 deterministic BoulderDash agent: legal-action planning and puzzle solving.
- PR #288 Combat quests / Tower Fire Control: supply, screens, siege and interception.
- PR #293 Condition Quest Engine: declarative predicates, event-ledger scoring and adapters.
- PR #286 destructible structures: health, rubble, salvage and construction sites.

Recommended integration order:
1. Versioned read-only WorldSnapshot JSON bridge.
2. Grid event → Condition Quest fact adapter.
3. BoulderDash scenario adapter while preserving its GameModel as authority.
4. Economy / combat adapters with deterministic commands and snapshot diffs.
5. Multi-agent tournaments; multiplayer only after deterministic ownership, persistence migration and conflict resolution are specified.

Local agents remain deterministic heuristics, not remote language models. GitHub Hub is navigation only; no automatic commit or data upload occurs from the running game. No changes to main are part of this PR.
