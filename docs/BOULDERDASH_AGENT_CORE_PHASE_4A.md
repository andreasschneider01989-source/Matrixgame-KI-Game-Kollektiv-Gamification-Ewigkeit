# BoulderDash Phase 4A — deterministic agent core

**Status:** exploratory headless implementation; Draft PR only.  
**Authority:** MatrixgameBoulderDash.GameModel remains the sole transition authority.

## What is implemented

- Immutable Observation objects copy the board rows and expose the legal-action mask.
- ActionProposal separates an agent recommendation from execution. The executor rejects stale proposals whose source tick no longer matches the live model.
- Bounded breadth-first search explores copied GameModel instances. Every accepted successor is produced by performMove or performWait; gravity, pushing, energy and terminal rules are not reimplemented.
- Search results distinguish SOLVED, NO_SOLUTION (the bounded reachable graph was exhausted), and LIMIT_REACHED (no claim of unsolvability).
- Single-player UCT Monte-Carlo Tree Search uses seeded, bounded rollouts. Its reward function is an explicitly heuristic MODEL, not an optimality guarantee.
- BoulderDashNeuralPolicy provides a configurable weighted directed acyclic graph: input, hidden and action-output neurons; supported activations; add/remove/reweight connections; cycle and invalid-weight checks.

## Verified game rules reused

- UP/DOWN/LEFT/RIGHT use grid offsets (0,-1), (0,1), (-1,0), (1,0).
- WAIT advances one turn and one environment tick.
- An accepted move advances exactly one environment tick.
- Rocks can be pushed horizontally only when the cell beyond is EMPTY.
- Gravity runs after the accepted player action, scans rows bottom-up in the existing model order, and moves a rock down one cell when the next cell is EMPTY. A falling rock entering the player's cell ends the game.
- The exit only completes the quest after the required gem count has been collected.

## Boundaries

- The neural graph is configurable but NOT trained. Its weights are explicit model parameters, not learned knowledge and not biological neuron measurements.
- MCTS is stochastic exploration made reproducible through a supplied seed; it is not proof of optimality.
- BFS is exact relative to the copied GameModel transition function, but only within the configured depth/state limits.
- The action search is headless. No live Swing controls, Canvas mutation, remote model calls, multiplayer or external network access are added here.
- No health, motivation or stress value in the simulator should be interpreted as a clinical measurement or direct predictor of a real person's state.

## Validation

The dedicated Java 17 workflow compiles the existing game/editor source plus the new agent classes, then runs the existing simulation, JSON-level, integration, editor/history and WorldSnapshot regression suites together with the new agent tests.

Manual Windows/Eclipse/Swing verification remains pending. CI success does not establish visual GUI correctness or local IDE integration.
