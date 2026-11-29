# BoulderDash Phase 2G — Rectangular selection, copy and move

**Branch:** `feature/boulderdash-phase-2g-rectangular-selection`  
**Depends on:** Phase 2F previewable region fill and Phase 2E transactional editor foundation  
**Issue:** #119

## Goal

Add a reusable rectangular region operation to the draft editor without changing the running simulation or weakening level validation.

## Delivered behavior

- Drag-selects a normalized rectangular area of interior cells.
- Shows a visible outline for the current selection.
- Copies the selected region into an editor-local clipboard.
- Previews a valid destination rectangle before paste or move.
- Pastes or moves the region as one Undo/Redo transaction.
- Supports overlapping source and destination rectangles for moves.
- Rejects boundary-crossing destinations and rectangles containing the unique player or exit marker.
- Keeps all changes in the local draft until the existing validated Apply operation.

## Regression coverage

- Selection coordinate normalization.
- Copy/paste and one-step undo/redo.
- Move and one-step undo/redo.
- Boundary rejection.
- Unique marker protection.
- Existing simulation, JSON, integration, and editor regression suites.

## Safety boundary

Clipboard data is local to the editor instance. Region operations never mutate the runtime model directly. The outer boundary remains immutable; player and exit markers are not copied or moved by this bulk tool.

## Validation

The Java 17 workflow compiles the Swing application and runs all four headless regression suites. Windows drag-selection and preview rendering remain pending manual verification.
