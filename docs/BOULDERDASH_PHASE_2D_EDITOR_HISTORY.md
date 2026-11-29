# BoulderDash Phase 2D — Undo and Redo

**Branch:** `feature/boulderdash-phase-2d-editor-history`  
**Depends on:** Phase 2C mouse editor

## Delivered

- Bounded undo history (maximum 100 snapshots).
- Redo history that is cleared whenever a new edit is made after undo.
- Snapshot captures both the tile grid and gem target.
- Undo/redo available through toolbar buttons and Ctrl+Z / Ctrl+Y.
- Moving player and exit markers is treated as one atomic edit.
- Repainting the same tile is a no-op and does not pollute history.
- Reload/discard resets history to the currently loaded model.
- Successfully applying a validated draft resets history because the applied world becomes the new baseline.
- Existing draft isolation and LevelDefinition validation remain unchanged.

## Regression coverage

The editor suite checks undo/redo for player start, exit, and gem edits; gem counts are restored with snapshots; successful apply clears history; invalid drafts still do not mutate the runtime model.

## Design note

History is intentionally local to the editor draft. It is not a game undo system and does not reverse simulation ticks or player actions. The 100-state cap bounds memory use.

## Local build

```powershell
mkdir build\boulderdash
javac -d build\boulderdash MatrixgameBoulderDash.java src\boulderdash\LevelDefinition.java src\boulderdash\LevelEditorPanel.java tests\boulderdash\LevelDefinitionSelfTest.java tests\boulderdash\BoulderDashLevelIntegrationSelfTest.java tests\boulderdash\BoulderDashMouseEditorSelfTest.java
java -Djava.awt.headless=true -cp build\boulderdash matrixgame.boulderdash.BoulderDashMouseEditorSelfTest
```
