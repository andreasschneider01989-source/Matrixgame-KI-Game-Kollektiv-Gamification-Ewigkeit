# Matrixgame Cognitive Lab v0.1

A standalone Java 17+ learning module for Boolean logic, linear systems, Sudoku, and evidence-aware Input–Operation–Output experiments. No external dependencies.

## Run
- Windows: run \`test.bat\`, then \`run.bat\`.
- Linux/macOS: \`./test.sh\`, then \`./run.sh\`.

## Modules
- \`BooleanLogicTask\`: Boolean expressions and exhaustive truth-table equivalence checks.
- \`LinearSystemSolver\`: Gauss-Jordan elimination with partial pivoting; distinguishes UNIQUE, INFINITE and NONE, and returns a particular solution plus nullspace basis.
- \`SudokuSolver\`: 9x9 constraint solver using candidate filtering, Minimum Remaining Values (MRV), and backtracking. Counts solutions up to two.
- \`ExperimentRecord\`: compares prediction and observation using a residual and predefined tolerance; writes append-only JSONL.
- \`TrainingSession\`: attempts, correct answers, accuracy, points, and elapsed time. Speed is measured but not rewarded.

## Important mathematics
Three consistent independent equations in four variables normally leave one free parameter; that is a family of solutions, not a solver failure. A system can also have one solution or no solution due to contradiction.

## I/O feedback
Each experiment records input, operation, prediction, observation, residual (observed - predicted), tolerance, assumptions and evidence label. A small residual or a passing software test does not prove a scientific model true. The console example is synthetic, not a real measurement.

## Development principles
Correctness before speed; deterministic tests; explicit numerical tolerance; separate implementation, model support, empirical validation and hypothesis. Do not store private user context in public code or experiment logs.

## Roadmap
1. Add a reusable task registry, generators, difficulty levels and adaptive hints.
2. Generalize constraint interfaces for Sudoku and other finite-domain puzzles.
3. Add Minimax / Go as alternative decision strategies.
4. Add seeded experiments, negative controls and independent hypothesis review.
5. Add a goal-dependency planner with time, resources, probability ranges and uncertainty. Only multiply success probabilities when independence assumptions are justified.
6. Add domain-specific adapters for atomic, molecular, protein/biochemical, cellular, neural, immune and ageing models. Each level must define its own variables, units, mechanisms, validity range, sources and measurement-based validation. A shared software interface does not imply a shared biological mechanism.

This module is deliberately separate from the existing Matrixgame core. A later adapter can map Input/Observation -> Solver/Operation -> Result/Output -> Feedback -> Learn without changing current core classes.
