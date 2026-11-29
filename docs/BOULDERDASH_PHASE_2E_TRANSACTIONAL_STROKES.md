# BoulderDash Phase 2E — Transactional brush strokes

**Branch:** `feature/boulderdash-phase-2e-transactional-strokes`  
**Depends on:** Phase 2D editor history  
**Pull request / issue:** #112 (draft PR)

## Goal

A mouse drag represents one user intention and should therefore be one undoable edit, regardless of how many cells it paints.

## Delivered in this branch

- Mouse press begins a draft transaction.
- Drag events paint into the active transaction.
- Mouse release commits the transaction as one undo step.
- No-op strokes do not create history entries.
- Explicit cancellation restores the pre-stroke draft without disturbing existing history.
- Undo/redo buttons are disabled when their respective stacks are empty and refreshed after every transition.
- Existing direct single-cell edits and marker moves remain undoable.
- The 100-state history cap and draft-only isolation remain intact.

## Regression coverage

The headless editor self-test covers:
- Multi-cell stroke grouping into one undo step.
- Undo and redo of the entire stroke.
- Cancellation and restoration of the pre-stroke draft.
- Preservation of an existing redo step after cancellation.
- No-op stroke suppression.
- Initial, undo, redo, apply, and new-edit button states.
- Existing marker, gem, validation, atomic-apply, and history-cap behavior.

## Design boundary

This is editor-draft history only. It does not rewind simulation ticks, player actions, or savegames. Applying a validated draft still uses the existing LevelDefinition validation and atomic model update.

## Validation

**Passed:** GitHub Actions run 46222936045, "BoulderDash Phase 2E Transactional Strokes" (Java 17 compilation plus JSON, model-integration, and editor transaction regression suites).

Also passed in the same validation batch:
- Phase 2C Mouse Editor: run 46222935957.
- Phase 2D Editor History: run 46222936016.
- Phase 2 JSON core: run 46222935943.

The older Phase 1 and Phase 2B runs (46222935973 and 46222936005) failed before the latest base-branch workflow-scope corrections were added. Their rerun/trigger behavior is not yet verified on a refreshed PR merge ref.

Actual mouse interaction and layout on Windows remain unverified.
