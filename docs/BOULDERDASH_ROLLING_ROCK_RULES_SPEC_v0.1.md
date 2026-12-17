# BoulderDash Rolling Rock Rules v0.1

**Status:** PROPOSED specification, based on source inspection on 2026-12-08.  
**Target:** the BoulderDash WorldSnapshot feature line.  
**Not implemented by this document.** The current inspected `GameModel.tickEnvironment()` only moves rocks vertically into an EMPTY tile.

## 1. Why this change is needed

The current engine supports:

- a player digging through DIRT by moving into it;
- horizontal pushing of a ROCK into an EMPTY cell;
- one-cell vertical falling when the tile below a ROCK is EMPTY;
- a game-over condition if a falling rock enters the player's cell.

The inspected implementation does not include sideways rolling. Therefore an agent cannot solve a puzzle that depends on rolling, regardless of how sophisticated its search algorithm is.

The rule must be implemented in the world engine before agent benchmarking.

## 2. Proposed v0.1 rule

A ROCK may move at most one cell during one environment tick.

1. **Fall:** if the cell directly below the ROCK is EMPTY and not occupied by the player, the ROCK falls one cell.
2. **Roll support:** if the cell directly below contains ROCK or GEM, the ROCK may roll diagonally down around that support.
3. **Roll path:** a roll to side (s), where (s in {-1,+1}), is possible only when both the horizontal side cell ((x+s,y)) and the diagonal destination ((x+s,y+1)) are EMPTY and neither is occupied by the player.
4. **Direction priority:** v0.1 uses deterministic LEFT_THEN_RIGHT preference. If the left route is unavailable, the right route may be used. The policy must be explicit in the engine configuration or module documentation.
5. **No dirt tunnelling:** DIRT is not an eligible destination or roll support in v0.1. The player must clear the blocking DIRT and leave the cleared cell before it counts as an open roll path.
6. **Collision:** if a legal fall or roll would enter the player's cell, the game ends with the existing rock-hit outcome. The engine must not allow the agent to pass through the rock.
7. **No double movement:** a rock must not fall and then roll again during the same tick.

These rules are a project-specific proposal. They should be checked against the intended BoulderDash variant before being described as canonical classic-game physics.

## 3. Deterministic update semantics

A new rule must not depend accidentally on the order in which the map array is traversed.

Recommended implementation:

1. Read one immutable pre-tick grid snapshot.
2. Generate at most one movement intent per ROCK.
3. Resolve destination conflicts deterministically.
4. Resolve player collision before committing movement.
5. Commit accepted moves to the canonical map.
6. Rebuild the entity projection once after the complete environment tick.

A stable conflict order should be documented and tested. Suggested v0.1 order:

- lower rocks before higher rocks;
- then left-to-right source position;
- vertical FALL before diagonal ROLL when competing for the same destination.

The conflict rule is not a claim that the physical system is continuous or simultaneous. It is an explicit discrete-game update policy that makes replays deterministic.

## 4. Fixed puzzle fixture: dig, vacate, roll, collect

The fixture below tests the intended interaction. Coordinates are zero-based. The border is solid.

~~~text
#########
#.......#
#...PRd.#
#....G..#
#########
~~~

Legend: `#` wall, `.` empty, `P` player, `R` rock, `d` dirt, `G` gem.

Initial positions:

- Player: (4, 2)
- Rock: (5, 2)
- Dirt blocking the right roll lane: (6, 2)
- Gem supporting the rock: (5, 3)
- Diagonal destination: (6, 3), initially empty

Expected sequence:

1. The player reaches and clears the DIRT cell at (6, 2). The player temporarily occupies this cell.
2. The player moves out of the roll lane to a safe adjacent cell.
3. During the next environment tick, the rock sees GEM support at (5, 3), a clear horizontal cell at (6, 2), and an empty diagonal destination at (6, 3).
4. With LEFT_THEN_RIGHT priority, the left route is unavailable and the rock rolls right to (6, 3).
5. The gem at (5, 3) is no longer covered and can be collected by the player.

This fixture tests the important distinction between **digging** and **vacating**. Clearing dirt while standing in the cleared cell must not let a rock roll through the player's current position.

## 5. Required regression tests

| Test | Setup | Expected result |
|---|---|---|
| Vertical fall | ROCK with EMPTY below | Falls exactly one cell |
| Blocked fall | ROCK with wall or non-empty tile below | Does not fall vertically |
| Roll around ROCK | ROCK supported by ROCK, both side and diagonal destination open | Rolls according to priority |
| Roll around GEM | ROCK supported by GEM, both side and diagonal destination open | Rolls according to priority |
| Dirt blocks path | DIRT in horizontal side cell | No roll through DIRT |
| Dig but occupy | Player clears side DIRT and remains in the cell | Rock does not enter player cell |
| Dig and vacate | Player clears DIRT, then leaves; diagonal destination is open | Rock rolls one cell |
| Both paths open | Left and right paths are both available | LEFT_THEN_RIGHT is reproducible |
| Left blocked | Left route blocked, right route open | Rock rolls right |
| Collision | Player occupies the legal fall/roll destination | Game over; no overlap or hidden pass-through |
| One move per tick | A rock has further free cells below after moving | It moves only one cell in that tick |
| Multiple rocks | Two rocks can contend for one destination | Conflict resolution is deterministic |
| Projection sync | Rock moves during an environment tick | WorldSnapshot/entity projection shows the final cell |
| Replay | Same initial level and action sequence | Same final state hash |

Tests should be added beside the existing BoulderDash headless regression suites. Do not rely on the visual UI as the only evidence.

## 6. State and replay invariants

After every environment tick:

- each grid cell contains at most one tile value;
- the player is not overlapped by a ROCK;
- every ROCK has exactly one canonical grid position;
- no ROCK moves more than one cell per tick;
- each accepted movement is reflected in the entity projection;
- rejected actions do not partially mutate the world;
- the same level, engine version and action sequence produce the same state hash.

The snapshot exporter remains read-only. Exporting a snapshot must not advance ticks or change the grid.

## 7. Implementation boundary

Keep physics in the game engine. Do not put rolling rules into:

- BFS/A* search;
- Minimax or Alpha-Beta;
- MCTS;
- an LLM prompt;
- the Canvas renderer;
- the WorldSnapshot exporter.

All agents must call the same transition interface. The search state may be copied or replayed, but the transition rules must be the same as the live game.

## 8. Definition of done

This rule is ready for agent work only when:

- the fixture is represented as a versioned level definition;
- the new tests pass on the same physics engine used by the human player;
- direction priority and collision handling are explicit;
- a replay reproduces the same state hash;
- the WorldSnapshot reflects the final rock and gem positions;
- documentation says whether this is a project-specific variant or a verified recreation of a classic rule.

Until these conditions are met, mark rolling physics as PROPOSED, not IMPLEMENTED or TESTED.
