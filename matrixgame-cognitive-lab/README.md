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


## Math Workshop — adaptive mathematics practice

The sixth desktop tab adds short, interactive practice sessions for:
- mental division and exact arithmetic;
- fractions and recurring decimals (exact fraction or rounded decimal accepted within a declared tolerance);
- base conversion (including bases 2, 8, 9, 10 and 16);
- virtual-page address bits and byte-addressed memory size;
- powers and roots;
- GCD/LCM;
- signed displacement in elementary kinematics;
- simplified disk-capacity calculations.

Correct answers award +2 XP. Incorrect answers do not remove points. A rolling five-answer window adjusts the next task's difficulty gently; a skill with sufficient recent evidence can be recommended for focused practice. There is no countdown, streak penalty, or leaderboard pressure.

### Local high scores and privacy

The learner explicitly chooses **Runde lokal speichern**. The app appends a JSONL record to `~/.matrixgame/math-training-highscores.jsonl` and stores a local best-XP value in Java Preferences. No network request or automatic GitHub upload is made. A future collective leaderboard should use a separate opt-in export/import contract and should not publish per-question histories by default.

### Mathematical conventions used by the tasks

- Page-number bits are `ceil(log2(pageCount))`; a page offset of `b` bits represents `2^b` bytes under byte addressing.
- The teaching disk-capacity formula assumes two usable surfaces per platter: `platters × 2 × cylinders × sectorsPerTrack × bytesPerSector`.
- Kinematics asks for the **signed displacement** `Δx = v × t`; negative values encode direction. Travelled path length is the absolute value.
- Fractions can be entered exactly (for example `7/6`) or as a decimal within the task's explicit tolerance.
- Powers with negative bases require clear parentheses. The task generator keeps the real-domain interpretation explicit rather than silently treating a negative number's even root as real.

Run both standard and GUI tests with `./test.sh` and `./test-gui.sh`; Windows launchers are also provided.
