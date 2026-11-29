# BoulderDash Phase 2B — Editor and GameModel integration

**Branch:** `feature/boulderdash-phase-2b-editor-integration`  
**Depends on:** Phase 2A JSON core, stacked on Phase 1

## Delivered

- Swing settings dialog for board width/height, seed, dirt density, rock count, gem count, gem target, and turn/realtime mode.
- JSON file import and export through native Swing file chooser dialogs.
- Validated `LevelDefinition` is converted into the authoritative `GameModel`.
- Level validation occurs before the current model is replaced.
- Imported levels remain active on restart; restart restores their original tile layout and seed.
- Applying a new generated configuration returns to the built-in procedural mode.
- Existing play controls and variable projection continue to reference the same model instance.

## Level import mapping

| JSON | Runtime |
|---|---|
| `#` | Boundary rock |
| `.` | Empty |
| `d` | Dirt |
| `R` | Pushable rock |
| `G` | Gem |
| `P` | Player start |
| `E` | Exit |

## Validation and tests

The Phase 2B workflow compiles the complete Swing application, JSON model, and both test suites with Java 17. It runs:
- JSON round-trip and invalid-definition tests.
- Imported dimensions, player start, gem target and entity count.
- Player movement after import.
- Restart restoration of the imported level.
- Model-to-JSON export round-trip.
- Runtime reconfiguration and preservation after rejected import.

## Known boundaries

- The editor currently configures generated worlds through a settings dialog; it is not yet a mouse-based tile painting editor.
- Imported level JSON supports the documented schema v1 only.
- Basic reachability treats rocks as blocking and does not model push sequences or falling-rock timing.
- The model export serializes the current board and player position as a fresh level, not a savegame. The required-gem target is capped at the number of gems still present. Export while standing on the exit is rejected because schema v1 requires distinct player and exit cells.
- Manual visual verification of Swing dialogs, file chooser behavior, keyboard focus, and variable projection is still required on a desktop.

## Run locally (PowerShell)

```powershell
mkdir build\boulderdash
javac -d build\boulderdash MatrixgameBoulderDash.java src\boulderdash\LevelDefinition.java tests\boulderdash\LevelDefinitionSelfTest.java tests\boulderdash\BoulderDashLevelIntegrationSelfTest.java
java -Djava.awt.headless=true -cp build\boulderdash matrixgame.boulderdash.LevelDefinitionSelfTest
java -Djava.awt.headless=true -cp build\boulderdash matrixgame.boulderdash.BoulderDashLevelIntegrationSelfTest
java -cp build\boulderdash matrixgame.boulderdash.MatrixgameBoulderDash
```
