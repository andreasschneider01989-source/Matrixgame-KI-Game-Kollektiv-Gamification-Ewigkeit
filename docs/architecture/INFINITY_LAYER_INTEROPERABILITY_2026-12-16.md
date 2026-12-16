# Infinity Layer / Collective AI Game — Interoperability Architecture

**Status:** architecture proposal and quest specification, 2026-12-16. Not yet implemented as a unified editor.

## Objective
Connect multiple existing Matrixgame, learning, simulation and gamification projects without forcing them into one codebase. Each project remains independently runnable; typed adapters make components interoperable.

## Core design
An **Infinity Layer** is a versioned graph of components. A node declares:
- `kind` and `version`;
- `inputs` and `outputs` with types;
- configuration and parameter schema;
- source repository / revision;
- test status and evidence;
- execution constraints and resource budget.

An edge connects compatible output and input types. Invalid or unverified links are visible instead of silently coerced.

## Initial component types
1. **GameDefinition:** board/state schema, legal actions, turn order, terminal condition, score/utility.
2. **GameEngine:** validates and applies actions; serializes/replays states.
3. **Agent:** chooses actions from a state under a profile and budget.
4. **EvaluationProfile:** feature weights, strategy switches, version and random seed.
5. **SearchMethod:** Minimax, Alpha-Beta, MaxN, MCTS, later learned policy/value.
6. **Match/Tournament:** pairings, colour assignment, Komi, initial state, seeds, budget and stop conditions.
7. **Dataset:** positions, transitions, outcomes, provenance and train/evaluation split.
8. **Simulator:** domain-specific state transitions, scenario inputs, objectives and uncertainty.
9. **Report/Quest:** findings, test evidence, progress and next actions.

## Current proof of concept
Matrixgame Go supplies the first usable pipeline:
`GameEngine → Legal Moves → Agent/Search → Evaluation Profile → Match/Tournament → CSV/Report`

Current implementations include Go engine, Minimax, Alpha-Beta, MaxN, independent Black/White weights, opening policies, paired colour-swap tournament and CSV export.

## Adapter rule
Existing projects are integrated through thin adapters, not copied wholesale:
- Tic-Tac-Toe: benchmark for exhaustive perfect Minimax.
- Matrixgame Go: variable rectangular board, group-capture game and asymmetric agent contest.
- Ludi: archival game definitions and reference implementations; selected rules become fixtures/adapters.
- Language/Boolean/Equation learning modules: typed quests and evidence records.
- Future climate/biosphere/personal scenario projects: domain simulators with their own state and objective schemas.

## Proposed common records
- **ExperimentConfig:** game version, initial state, profile IDs/hashes, algorithm, depth/time/node budget, seed, Komi and pairing.
- **GameRecord:** ordered actions, state hashes, outcome, score and termination reason.
- **SearchMetrics:** nodes, leaves, depth, time, cutoffs, cache hits and evaluator calls.
- **EvidenceRecord:** claim, test/protocol, result, environment, code revision and confidence/limitations.
- **QuestRecord:** objective, prerequisites, artifact links, acceptance tests and status.

Prefer stable, documented JSON schemas with explicit schema versions. Do not treat untyped free-form metadata as an execution contract.

## Research and learning path
1. Formalize the Go adapter and record/replay format.
2. Add a second game to validate that the contracts are genuinely reusable.
3. Build the first graph editor view for Game → Agent → Tournament → Report.
4. Add MCTS and self-play as pluggable SearchMethod / Dataset producers.
5. Add policy/value learning as optional nodes with model versioning and held-out evaluation.
6. Add external community / open-source connectors only where API, licence, data provenance and maintenance are clear.

## Safety and quality gates
- Human approval for writes, external publication or costly compute.
- Source provenance and licence recorded for imported code/content.
- Deterministic replay and test evidence for every game engine.
- Clear status labels: IMPLEMENTED, TESTED, EXPERIMENTAL, PROPOSED, BLOCKED.
- Resource budgets and cancellation for all search/training operations.
- No claim of personal-future optimization or collective benefit without explicit objectives, uncertainty analysis and user control.

## Acceptance criteria for first editor prototype
- Display nodes and typed edges.
- Reject incompatible input/output types.
- Open each component's source/docs and status.
- Save/load a versioned graph file.
- Render a pipeline with Matrixgame Go as the first fully connected example.
