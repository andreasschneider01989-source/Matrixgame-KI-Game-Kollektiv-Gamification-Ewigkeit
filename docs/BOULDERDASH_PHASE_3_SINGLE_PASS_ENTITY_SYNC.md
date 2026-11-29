# BoulderDash Phase 3 — Single-pass entity synchronization

**Branch:** `feature/boulderdash-phase-3-single-pass-entity-sync`  
**Depends on:** Phase 2E transactional editor foundation  
**Issue:** #113

## Goal

Reduce avoidable work in the deterministic simulation while preserving the exact game rules and the projection's consistency.

## Finding

Before this change, an accepted player move called `rebuildEntities()` inside `movePlayer()`. The accepted action then called `tickEnvironment()`, which performed another `rebuildEntities()` after gravity. Both calls scanned the complete grid and recreated the projection entities.

## Change

- Removed the intermediate rebuild from `movePlayer()`.
- Kept the authoritative rebuild at the end of `tickEnvironment()`.
- Added the diagnostic `entityRebuildCount` metric to make the scan count regression-testable.
- Added tests that assert exactly one entity-index rebuild per accepted move and verify gem collection / rock push-and-fall projection consistency.

## Expected complexity impact

For an accepted player action, the entity projection now performs one full-grid rebuild instead of two. This halves the number of full-grid scans used specifically for entity projection in that action path. It does not claim a measured wall-clock speedup; no benchmark has been run.

## Compatibility boundary

No change to:
- map generation or random seed behavior;
- movement, pushing, gravity, energy, score, or tick rules;
- rendering or variable-axis projection semantics;
- level import/export or editor draft behavior.

The optimization relies on the current action pipeline: `performMove()` always invokes `tickEnvironment()` after a successful `movePlayer()`. Direct low-level `movePlayer()` calls are not the public turn API.

## Validation

The Java 17 workflow compiles the full Swing source and runs:
- simulation core self-tests;
- JSON level tests;
- model/level integration tests;
- mouse-editor and history regression tests.

Manual Windows GUI verification remains pending.


The predecessor branch also defines a pull-request merge-ref workflow for the same simulation, JSON, integration, and editor regression suites. Its result is tracked separately from the branch-push run.
