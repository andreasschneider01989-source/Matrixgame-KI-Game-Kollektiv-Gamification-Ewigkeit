# BoulderDash Q84.1 — Fixed-seed simulation benchmark

**Issue:** #120  
**Branch:** `feature/boulderdash-benchmark-q84-1`  
**Depends on:** Phase 2G editor and Phase 3 single-pass entity synchronization

## Purpose

Measure the simulation before attempting further performance optimization. The benchmark is separate from normal gameplay and correctness tests.

## Measurements

- Nanoseconds per environment tick, reported per run and as a median.
- Per-thread allocated bytes per tick when the JVM exposes the supported management counter; otherwise reports `-1`.
- Entity projection rebuild count, checked against the exact expected count.
- Deterministic final-state fingerprint across independent runs.

## Method

- Fixed configuration: 28 × 18, seed 840001, 34 rocks, 13 gems.
- Warm-up occurs before the measured interval.
- Default run: 5,000 warm-up ticks, 20,000 measured ticks, 5 repetitions.
- CI uses a smaller smoke profile and checks determinism and accounting, not elapsed-time thresholds.

## Interpretation

Wall-clock results depend on CPU, JVM, OS, power state, and background load. Compare runs only under recorded, reasonably similar conditions. Do not describe a speedup unless a baseline and candidate are measured with the same setup.

## Run locally

Compile the game source and benchmark class, then execute:

```bash
javac -encoding UTF-8 -d build/boulderdash MatrixgameBoulderDash.java src/boulderdash/LevelDefinition.java src/boulderdash/LevelEditorPanel.java benchmarks/boulderdash/BoulderDashSimulationBenchmark.java
java -Djava.awt.headless=true -cp build/boulderdash matrixgame.boulderdash.BoulderDashSimulationBenchmark
```

Optional arguments: `warmupTicks measuredTicks runs`.

The harness does not modify gameplay rules, random generation, level formats, or the editor.

## First recorded reference run (2026-11-29)

GitHub Actions runner, Ubuntu, Eclipse Temurin Java 17.0.21+2; configuration 28 × 18, seed 840001; 5,000 warm-up ticks, 20,000 measured ticks, 5 repetitions.

| Run | ns / tick | allocated bytes / tick |
|---:|---:|---:|
| 1 | 4,552 | 20,376 |
| 2 | 4,448 | 20,376 |
| 3 | 3,659 | 20,376 |
| 4 | 3,754 | 20,376 |
| 5 | 5,007 | 20,376 |
| **Median** | **4,448** | **20,376** |

All five runs produced the same final-state fingerprint. Each run recorded 25,001 entity projection rebuilds: one initial build plus one per warm-up/measured tick. The observed tick-time range shows normal runner/runtime variability.

This is the first reference measurement, not a before/after comparison. It does **not** establish a speedup or a general hardware-independent performance guarantee. Future changes should be compared against this same harness and configuration, preferably on the same runner class.
