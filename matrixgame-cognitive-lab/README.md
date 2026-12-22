# Matrixgame Cognitive Lab v0.1.1

A standalone Java 17+ learning module for Boolean logic, linear systems, Sudoku, and evidence-aware Input–Operation–Output experiments. No external dependencies.

## Visible desktop GUI

- Windows: double-click `run-gui.bat` to compile the sources and open the Swing window.
- Windows JAR: run `build-gui-jar.bat`, then open `dist/matrixgame-cognitive-lab-gui-0.1.1.jar` on a desktop with Java 17+.
- POSIX: `./run-gui.sh` or `./build-gui-jar.sh`.
- Headless component smoke test: `test-gui.bat` on Windows or `./test-gui.sh` on Linux/macOS.
- Existing CLI training loop remains available: `run.bat` / `./run.sh`.

The Swing interface has four tabs:
1. Sudoku: editable 9×9 grid, validation, MRV/backtracking solve, and uniqueness signal.
2. Boolean logic: interactive three-variable expression and all eight truth-table rows.
3. Linear systems: unique solution, underdetermined 3-equation/4-variable system, and contradiction examples.
4. I/O forecast: editable input, model factor, observation and tolerance; shows residual and pass/fail.

## Core modules

- `BooleanLogicTask`: Boolean expressions and exhaustive truth-table equivalence checks.
- `LinearSystemSolver`: Gauss-Jordan elimination with partial pivoting; distinguishes UNIQUE, INFINITE and NONE, and returns a particular solution plus nullspace basis.
- `SudokuSolver`: 9x9 constraint solver using candidate filtering, Minimum Remaining Values (MRV), and backtracking. Counts solutions up to two.
- `ExperimentRecord`: compares prediction and observation using a residual and predefined tolerance; writes append-only JSONL.
- `TrainingSession`: attempts, correct answers, accuracy, points, and elapsed time. Speed is measured but not rewarded.

## Important boundaries

- Three consistent independent equations in four variables can leave one or more free parameters; this is a family of solutions, not a solver failure.
- The I/O values in the GUI are synthetic teaching examples, not real measurements.
- A passing software test confirms code behaviour against its tests; it does not prove a scientific model true.
- Swing is a visible desktop interface, not a browser Canvas and not yet an Infinity Canvas integration.
- Domain-specific scientific models require their own units, assumptions, data provenance, validity range and empirical validation.
- Do not store private user context in public code or experiment logs.

This module remains a stand-alone prototype. A later adapter can map Input/Observation → Solver/Operation → Result/Output → Feedback → Learn without silently changing existing Matrixgame core classes.
