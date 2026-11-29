# BoulderDash Phase 2E — Transactional brush strokes

**Branch:** `feature/boulderdash-phase-2e-transactional-strokes`  
**Depends on:** Phase 2D editor history  
**Issue:** #112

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

GitHub Actions runs on Java 17. Automated results must be recorded separately from manual Windows GUI verification. Actual mouse interaction and layout remain unverified until tested on the user's desktop.
