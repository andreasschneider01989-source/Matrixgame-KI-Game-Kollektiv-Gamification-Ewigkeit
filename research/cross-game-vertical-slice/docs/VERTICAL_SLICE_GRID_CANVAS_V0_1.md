# Cross-Game Vertical Slice: Grid ↔ Canvas v0.1

**Status:** PROPOSED / REFERENCE IMPLEMENTATION  
**Date:** 2026-12-28  
**Branch:** `feature/cross-game-vertical-slice-v0.1-2026-12-28`

## Goal

Prove one narrow, reusable learning loop across two domains:

1. A 2D grid adapter converts cells and movement costs into a weighted graph.
2. An Infinity Canvas adapter consumes a graph-shaped projection without owning or mutating the source world.
3. Both adapters run the same QuestSpec: find a minimum-cost route, explain the cost, and transfer the method to the other representation.
4. A deterministic run record captures seed, adapter, ruleset, actions, result, score vector and replay-relevant evidence.

This is a reference vertical slice, not a claim that the existing Java game or Canvas application is already connected to it.

## Architecture

```text
GridWorld / CanvasGraph
        │
        ▼
   DomainAdapter
        │
        ▼
 WeightedGraphView (read-only projection)
        │
        ▼
 Deterministic shortest-path solver
        │
        ▼
 CandidatePath + trace
        │
        ▼
 QuestEvaluator (shared QuestSpec)
        │
        ▼
 RunRecord + EventLedger + explanation
```

The Python reference implementation is deliberately small and dependency-free. It is an executable contract example, not a replacement for the Java simulation, Infinity Canvas, the existing formula compiler, Model IR, or canonical event infrastructure.

## Shared contract

- `QuestSpec`: objective, domains, task inputs, success conditions, hints and non-punitive scoring.
- `DomainAdapter`: translates a domain snapshot into a read-only graph view.
- `GraphView`: stable node IDs and non-negative weighted edges.
- `CandidatePath`: proposed route, total cost and solver trace.
- `RunRecord`: quest/version, adapter/ruleset, seed, actions, outcome and metric vector.
- `EventLedger`: ordered, append-only records for this run example.

A production integration should map these concepts to existing Matrixgame `WorldSnapshot`, `RunManifest` and immutable event-log contracts after an inventory confirms their exact current schemas. Do not create a second canonical world state or event store.

## Determinism and correctness

- Nodes and neighbors are processed in stable lexical order.
- Edge costs must be finite and non-negative.
- Equal-cost routes use a deterministic tie-break.
- The solver returns no route when the goal is unreachable.
- Grid coordinates use `[x, y]`; `#` means blocked, digits represent entry cost, and `S` / `G` mark start and goal.
- Canvas graph projections use explicit node IDs and weighted directed edges; undirected links must be represented in both directions.
- The solver's result is a proposal. A domain-specific authoritative engine must validate and apply any state-changing action.

## First quest

**Quest:** Route reasoning across representations.

Learner task:
1. Predict a route and its cost in a small grid.
2. Run the solver and inspect the path/cost trace.
3. Explain why a visually shorter route may be more expensive.
4. Solve an isomorphic Canvas graph.
5. State the transferable invariant: shortest path minimizes the sum of edge costs, not necessarily the number of edges.

Scoring is a vector, not a universal leaderboard scalar:
- task success;
- route correctness;
- explanation quality;
- transfer success;
- calibration;
- robustness;
- compute cost.

Hints and incorrect attempts have zero penalty. There is no speed bonus.

## Safe-point and recovery rules

- This work lives on a dedicated feature branch based on the existing LUMINI feature branch.
- No merge to `main` is performed automatically.
- The original game engines remain untouched.
- Every artifact is versioned and labelled PROPOSED / REFERENCE.
- A failed adapter or test can be rolled back by reverting this branch's commits.
- Do not infer user identity, emotion, or competence from scores.
- Public examples contain synthetic worlds only.

## Validation

Run from the repository root:

```bash
python research/cross-game-vertical-slice/tests/test_vertical_slice.py
```

Passing tests establish only the stated software invariants for this reference implementation. They do not prove integration with the existing Java/Canvas applications, learning transfer in human participants, or scientific validity of other simulation domains.

## Next integration gates

1. Inventory actual WorldSnapshot, RunManifest and event-log schemas on the target branch.
2. Add a read-only adapter for the real BoulderDash snapshot.
3. Add a read-only adapter for the actual Infinity Canvas graph export.
4. Run the same QuestSpec against both adapters and compare normalized evidence.
5. Add replay/hash compatibility only after canonical serialization rules are identified.
6. Extend to Sudoku or physics only after the first two adapters are demonstrated end-to-end.
