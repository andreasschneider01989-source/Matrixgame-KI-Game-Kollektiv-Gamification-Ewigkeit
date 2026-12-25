# Matrixgame Cognitive Lab v0.2 — Condition Quest

Standalone Java 17+ learning application. No external runtime dependencies.

## Start the desktop app

- Windows: double-click \`run-gui.bat\` to compile the source and open the Swing window.
- Build a runnable JAR: double-click \`build-gui-jar.bat\`, then run \`dist/matrixgame-cognitive-lab-gui-0.2.0.jar\`.
- Linux/macOS: \`./run-gui.sh\` or \`./build-gui-jar.sh\`.
- Headless build and tests: \`./test-gui.sh\` (Windows: \`test-gui.bat\`).

The desktop app has five tabs: Sudoku, Boolean Logic, Linear Systems, I/O Forecast, and **Condition Quest**.

## Condition Quest — generic rule-based gamification

The new engine separates three concerns:

1. **Game adapter:** turns a game's current state into an immutable \`GameSnapshot\` of typed facts (Boolean, numeric or text).
2. **Condition rules:** compose predicates with \`ALL\`, \`ANY\`, \`NOT\`, comparisons and existence checks. Each rule has a signed point value, severity, a fundamental-constraint flag, a trigger policy and a session cap.
3. **Scoring session:** evaluates state transitions, writes an event ledger, applies a time limit and supports exact Undo. The timer never moves backwards when an action is undone.

Supported trigger policies:

- \`RISING_EDGE\`: points are applied when a condition changes from false to true. A maximum activation count prevents reward farming.
- \`COUNT_INCREASE\`: points are applied per integer increase in a named counter, up to a configured cap. This supports events such as collecting items or increasing a measurable progress counter.

### Sudoku scoring example

- +1 for each correctly placed number (once per cell per session).
- +4 for each correctly solved row.
- +4 for each correctly solved column.
- +5 for each correctly solved 3×3 box.
- +30 for a fully correct Sudoku.
- −2 for an incorrect entry.
- −3 for each duplicate pair in a row or column.
- −4 for each duplicate pair in a 3×3 box.

The first playable round is five minutes. It includes a move selector, score and countdown, an event ledger, Undo and a local high-score save. Undo restores the previous board, score and rule ledger exactly; the clock continues. High scores are written only to \`~/.matrixgame/condition-quest-highscores.jsonl\` and are never uploaded automatically.

The Sudoku adapter uses the known solution to distinguish correct placements from merely filled cells. That is acceptable for this training prototype; a competitive hidden-solution mode would need separate trusted validation.

## Reuse in other simulations

The same API can score any state facts exposed by an adapter. For example:

- Physics: \`physics.massResidualAbs <= tolerance\` and \`physics.energyResidualAbs <= tolerance\` are hard/fundamental quality gates. The included preset subtracts large penalties when residuals exceed explicit tolerances.
- Strategy: \`supplySecure == true\`, \`objectiveCaptured == true\`, \`friendlyFire == false\`.
- Resource management: increase of \`recycledMass\`, \`energyEfficiency\`, or \`habitatCoverage\`.
- Logic and statement lists: combine required and forbidden Boolean predicates with \`ALL\`, \`ANY\`, and \`NOT\`.

The engine itself does not calculate physics or judge real-world claims. Domain adapters must supply correctly defined facts, units, tolerances and evidence. A passing software test only checks code against the declared rules.

## Tests

\`ConditionQuestSelfTest\` exercises condition composition, edge-trigger anti-farming, capped counter rewards, exact Undo, monotonic timer, expiry, Sudoku reward/penalty accounting, fundamental physics conservation penalties and local JSONL high-score writing. The Swing component smoke test verifies the five-tab UI can be constructed without a display server.

## Existing algorithms retained

- Boolean expression and truth-table work.
- Gaussian elimination with partial pivoting: UNIQUE / INFINITE / NONE.
- Sudoku MRV/backtracking solver.
- Input–Operation–Output residual and tolerance model.

This remains a standalone Cognitive Lab module; it does not silently alter the existing Infinity Canvas runtime.


## Portable ruleset example

The rule model, scoring lifecycle and physics-conservation example are specified in [CONDITION_QUEST_ENGINE_0.2.md](docs/CONDITION_QUEST_ENGINE_0.2.md). An illustrative Sudoku ruleset fragment and JSON Schema are in [examples/condition-quest/](examples/condition-quest/).

The JSON ruleset is a portable format example and is **not loaded by the v0.2 application yet**. The first Sudoku adapter currently constructs its typed rule list in Java. A data-driven JSON loader and visual rule editor are planned follow-ups.
