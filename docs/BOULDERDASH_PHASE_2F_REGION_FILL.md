# BoulderDash Phase 2F — Previewable connected-region fill

**Branch:** `feature/boulderdash-phase-2f-region-fill-final`  
**Depends on:** Phase 2E transactional brush strokes and Phase 3 simulation baseline  
**Issue:** #115

## Goal

Make larger level edits efficient and safe: inspect the affected connected region first, then apply one bulk operation that can be undone in one step.

## Delivered behavior

- Adds a one-shot `Fläche füllen` toggle beside the existing tile palette.
- Hovering while fill mode is active previews the connected region.
- A click fills the previewed region with the currently selected tile type.
- Uses iterative four-neighbor flood fill; no recursive call stack.
- The immutable outer boundary and player/exit markers are excluded.
- Marker tools cannot be used as bulk-fill targets.
- The entire region fill is one undo/redo transaction.
- Gem count and the required-gem spinner are recalculated once after the bulk operation.
- Same-tile and invalid fills are no-ops and do not create history entries.

## Regression coverage

The headless editor suite checks:
- Preview identifies only the connected source-tile region.
- Multi-cell fill changes the draft.
- One Undo restores the complete original grid; one Redo restores the fill.
- Boundary and unique player/exit markers remain unchanged.
- Filling a gem region updates the remaining-gem target; Undo restores both.
- Same-tile, boundary, and marker-tool fills are rejected without history pollution.

## Safety boundary

The fill operation modifies only the local editor draft. It does not mutate the running game model. The existing LevelDefinition validation and atomic Apply path remain the only way to commit an edited level into the simulation.

## Validation

A focused Java 17 pull-request workflow compiles the full Swing application and runs simulation, JSON, model-integration, and editor regression suites. The current PR merge-ref run passed. Windows mouse/hover rendering remains pending.
