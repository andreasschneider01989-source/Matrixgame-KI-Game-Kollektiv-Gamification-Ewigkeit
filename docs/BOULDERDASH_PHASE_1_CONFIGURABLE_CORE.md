# BoulderDash Phase 1 — Configurable deterministic core

**Status:** implementation branch / review required  
**Branch:** feature/boulderdash-phase-1-configurable-core  
**Issue:** #102

## Purpose
Turn the existing 2D BoulderDash MVP into a stable, reproducible foundation for later game modes, editable levels, simulation modules, agents, quests and Infinity Canvas integration. This phase preserves the existing Swing game and variable-projection view.

## Implemented
- Immutable GameConfig centralizes dimensions, seed, dirt density, rock count, gem count, required gems, tick interval and optional realtime mode.
- Defaults preserve the original 28×18 board, seed 42, 70% dirt, 34 rocks, 13 gems and 5 required gems.
- Turn-based mode is the default; realtime ticking is opt-in.
- performMove and performWait centralize accepted player actions and environment advancement.
- Invalid moves do not advance the world.
- Player age advances once per accepted player action, not again during the environment tick.
- Object placement uses configured counts and protects the starting corridor.
- The variable projection no longer adds a duplicate player point.

## Reproducibility contract
A level is determined by its immutable configuration and seed. Calling reset with the same configuration resets the random generator and restores the same starting map and counters.

## Automated checks
1. Original default dimensions and seed.
2. Deterministic generation and reset.
3. Exactly one tick and one age increment per accepted move.
4. Invalid moves do not advance the world.
5. Waiting advances exactly one turn.
6. Configured rock and gem counts are placed exactly.
7. Invalid configurations are rejected.

GitHub Actions compiles the game and test harness with Java 17 and executes the self-tests.

## Deliberately deferred
- External JSON level definitions and in-game level editor.
- Pluggable physics rules and entity behaviours.
- Resource/ecosystem modules and evolutionary experiments.
- Agent APIs and strategy comparisons.
- Quest, achievements and XP persistence.
- Versioned WorldSnapshot export and LUMINI adapter.
- Browser-based Infinity Canvas connection.

## Architecture guardrails
- STABLE MODE: keep current controls and analysis projection working.
- EXPLORATORY MODE: implement new mechanics behind explicit configuration or separate modules.
- INTEGRATION MODE: merge only after reproducible tests and review.

## Run locally

Compile and launch the Swing game from the repository root:

```powershell
mkdir build\boulderdash
javac -d build\boulderdash MatrixgameBoulderDash.java
java -cp build\boulderdash matrixgame.boulderdash.MatrixgameBoulderDash
```

Run the dependency-free regression checks:

```powershell
javac -d build\boulderdash MatrixgameBoulderDash.java tests\boulderdash\MatrixgameBoulderDashSelfTest.java
java -Djava.awt.headless=true -cp build\boulderdash matrixgame.boulderdash.MatrixgameBoulderDashSelfTest
```
