# BoulderDash Phase 2C — Mouse-based level editor

**Branch:** `feature/boulderdash-phase-2c-mouse-editor`  
**Depends on:** Phase 2B editor/model integration

## Delivered

- Dedicated **Level-Editor** tab; the existing play and variable-projection tabs remain intact.
- Palette tools: empty, dirt, rock, gem, player start, and exit.
- Left-click and click-drag paint the draft grid.
- Boundary cells are immutable.
- Player and exit markers remain unique; selecting their tools moves the existing marker.
- Gem target is bounded by the current gem count.
- Draft changes are isolated from the live game until the user validates and applies them.
- Applying a draft uses the existing versioned `LevelDefinition` validation and the model's atomic level-loading path.
- Invalid drafts do not replace the live model.
- Discard/reload restores the editor draft from the current runtime model.

## Design boundary

The editor is deliberately a draft editor, not a savegame editor. It does not change the simulation while painting. JSON persistence continues through the existing Level laden / Level speichern controls after a draft has been applied.

The first version uses the existing schema v1 tile alphabet:
`#` wall, `.` empty, `d` dirt, `R` rock, `G` gem, `P` player, `E` exit.

## Automated checks

The Phase 2C workflow compiles the complete Swing application and all three regression suites with Java 17. Pull-request workflows use a sparse checkout of the relevant Java sources and tests, avoiding unrelated legacy repository filenames on CI runners. The mouse-editor tests cover:
- Moving the unique player start and exit.
- Painting gems and updating the gem counter.
- Validating and applying a draft.
- Preserving immutable boundaries and unique player markers.
- Rejecting an unreachable exit without mutating the live model.

## Not yet verified

- Actual mouse interaction, drag behavior, layout scaling, and visual clarity on the user's Windows desktop.
- Undo/redo, rectangular selection, fill tools, copy/paste, and richer tile metadata are future increments.
- The editor uses a fixed tile grid; zoom/pan and Infinity Canvas integration remain separate future work.

## Local build

```powershell
mkdir build\boulderdash
javac -d build\boulderdash MatrixgameBoulderDash.java src\boulderdash\LevelDefinition.java src\boulderdash\LevelEditorPanel.java tests\boulderdash\LevelDefinitionSelfTest.java tests\boulderdash\BoulderDashLevelIntegrationSelfTest.java tests\boulderdash\BoulderDashMouseEditorSelfTest.java
java -Djava.awt.headless=true -cp build\boulderdash matrixgame.boulderdash.LevelDefinitionSelfTest
java -Djava.awt.headless=true -cp build\boulderdash matrixgame.boulderdash.BoulderDashLevelIntegrationSelfTest
java -Djava.awt.headless=true -cp build\boulderdash matrixgame.boulderdash.BoulderDashMouseEditorSelfTest
java -cp build\boulderdash matrixgame.boulderdash.MatrixgameBoulderDash
```
