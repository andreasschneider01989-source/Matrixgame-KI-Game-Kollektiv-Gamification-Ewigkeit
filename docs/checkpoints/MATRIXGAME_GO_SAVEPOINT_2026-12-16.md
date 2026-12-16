# Matrixgame Go & Strategic AI — Savepoint 2026-12-16

**Status:** verified playable Go rules engine, configurable rectangular board, separate AI profiles, three search families and paired strategy tournament.  
**Working branch:** `feature/matrixgame-go-engine-3x3-2026-12-16`  
**Main branch:** unchanged.  
**Principle:** Preserve → Recover → Verify → Improve → Evolve.

## 1. What is now real and available

### Game engine and interface
- Java/Swing implementation: `modules/matrixgame-go/src/MatrixgameGo.java`.
- Rectangular board dimensions from 2×2 through 19×19.
- Configurable Komi.
- Human vs Human, Human vs AI as either colour, and AI vs AI.
- Alternating turns, pass, two consecutive passes to finish.
- Connected groups, liberties, capture before own-suicide check, suicide rejection, positional superko.
- Matrixgame area-control scoring: stones plus empty regions exclusively bordered by one colour; neutral areas are unscored.
- The user manually tested the 3×3 and 4×4 playable versions and reported that both worked well, including scoring.

### Search agents
- Iterative-deepening Minimax (no pruning).
- Iterative-deepening Minimax with Alpha-Beta-Pruning.
- MaxN with separate Black/White utility components. At each node the side to move maximizes its own profile component.
- Configurable depth and time budget.
- AI-vs-AI defaults to MaxN; scalar Minimax and Alpha-Beta remain available for comparison.

### Evaluation and agent profiles
- Nine tunable numeric features: area, liberties, captures, centrality, connectivity, atari exposure, isolation risk, central-opening bonus and diagonal-opening-spacing bonus.
- Separate editable and saveable profiles for Black and White.
- Seeded random profile generation for reproducible candidate weights.
- Optional per-agent opening candidate filters:
  - first move prefers/restricts to the central band when available;
  - second move prefers/restricts to a safe diagonal position with at least two grid lines of edge clearance when available.
- On 4×4 the intended opening is central 2×2, followed by the diagonally opposite central point. Depth-3 tests cover Alpha-Beta and MaxN.
- Opening filters are agent policy, not game rules; humans can still play any legal move.

### Tournament
- Paired games: A as Black vs B as White, then B as Black vs A as White.
- Same board, Komi, search settings and algorithm for both legs; full profiles swap with colours for MaxN.
- Records winner, score, plies, searched nodes and search time per profile.
- CSV export includes tournament configuration, profile weights and game rows.

## 2. Verification and provenance

- **54 self-test assertions passed** for the current delivered version.
- Covered areas include Go-rule transitions, captures, suicide rejection, evaluation terms, reproducible profiles, profile persistence, central/diagonal opening policies, MaxN vector utility, colour/profile swapping, paired tournament accounting and CSV export.
- The Swing app was started in a virtual display without startup errors.
- User-reported manual play tests for 3×3 and 4×4 were positive.
- Java source committed to this branch at `modules/matrixgame-go/src/MatrixgameGo.java` (1,491 lines as fetched from GitHub).
- Eclipse descriptors, Windows build/start/test scripts, sample profiles, README and quest documentation are also committed.
- The current downloadable Eclipse archive contains the compiled JAR and importable project.
- No changes were made to `main`.

## 3. Important distinctions and current limits

- This is a working Matrixgame Go variant, not a complete tournament-legal implementation of every Go ruleset. Dead-stone agreement after passes and some formal tournament procedures remain outside scope.
- Alpha-Beta is appropriate for the scalar adversarial search in which one player's utility is maximized and the opponent is modelled as minimizing that same utility.
- When the two agents have genuinely different utility functions, MaxN is the more direct model: it propagates a utility vector and lets the active player maximize its own component. General MaxN does not inherit ordinary scalar Alpha-Beta pruning bounds.
- Current paired tournaments compare policies empirically. They do not prove Nash equilibrium or global strategic optimality.
- The current tournament starts games from the initial position. A fixed library of mid-game benchmark positions, multi-seed batches and statistical confidence intervals are future work.
- Random weights are reproducible experimental candidates, not trained parameters.
- MCTS, neural Policy/Value models, Self-Play training, transposition tables and a generalized multi-game engine are not yet implemented.

## 4. Reusable architecture contract

The project should preserve these separable responsibilities:

1. **Game Rules / State:** immutable or safely copyable state; dimensions; current player; legal transitions; terminal condition; scoring.
2. **Legal Action Generator:** all admissible actions, including pass when appropriate.
3. **Agent Profile:** identity, player side, strategy switches, evaluator weights and profile version.
4. **Evaluator:** transparent feature vector and weighted utility; each feature independently measurable and optionally disabled.
5. **Search:** Minimax, Alpha-Beta, MaxN, later MCTS; depth/time limits; cancellation; node and timing statistics.
6. **Match Runner:** deterministic configuration, colour swap, seeds, game records and reproducible replay.
7. **Experiment Store:** source revision, game/rule version, profile hashes, seeds, board, Komi, algorithm, budget, outcome and metrics.
8. **Learning Layer:** self-play, policy/value targets, training data versioning and held-out evaluation.

This separation is the key reusable asset. New games should implement an adapter to the contract rather than copying the Go-specific search code.

## 5. Next quest sequence

### Q1 — Reproducible Strategy Tournament
Create a fixed position suite for 2×2, 2×3, 3×3 and 4×4; run 10–100 paired games across multiple seeds; export CSV; calculate win rate, score margin, variance, nodes/sec and depth. Keep separate training and evaluation positions to avoid tuning to the test set.

### Q2 — Search Efficiency
Add move ordering, a transposition table with a key that correctly includes repetition/superko-relevant history, incremental evaluation, cancellation and per-agent search budgets. Compare quality at equal time and equal node budgets.

### Q3 — Evaluation Optimization
Treat every feature as a hypothesis. Run controlled ablations (weight = 0), random/grid search and paired tournaments. Retain a new baseline only when improvements reproduce on held-out positions and colour-swapped matches.

### Q4 — MCTS and Self-Play
Add Monte-Carlo Tree Search as a separate search implementation behind the same Agent interface. Measure rollouts, visit counts, policy targets and playing strength against fixed Minimax/MaxN baselines.

### Q5 — Policy/Value and AlphaZero Didactics
Generate self-play records; train or prototype a policy model (move prior) and value model (position outcome); compare against the search-only baseline. Label this AlphaZero-inspired until the complete training/search loop is in place.

### Q6 — General Grid-Game Adapter
Extract reusable contracts for state, legal moves, turn order, terminal condition, utility vector, observation and serialization. Add a second small game (for example Connect Four or Nim) to test whether the abstractions actually generalize.

### Q7 — Ludi Bridge
Recover historical Ludi rules, descriptions and code references as archival source material. Convert selected games into reproducible fixtures and compare their rules/metrics with the new adapter. Preserve Ludi as an external engine/reference; do not make Matrixgame Go dependent on it.

### Q8 — Infinity Layer Editor
Prototype a typed node/graph workspace whose components expose inputs, outputs, parameters and versioned metadata. Connect existing projects through adapters:
- game/rules modules;
- agent/search modules;
- evaluation profiles;
- training and tournament datasets;
- simulators and scenario generators;
- reports, documentation and GitHub quests.

Each connection should carry provenance, version, tests and a clear separation between implemented, experimental and conceptual nodes.

### Q9 — Collective AI Game and Simulation Bridges
Use the common interfaces to compare competitive, cooperative and mixed-objective agents. Keep personal, ecological, social and other future-scenario simulators as separate domain models connected through explicit adapters and measurable objectives. The shared principle is positive-sum improvement where possible, not a claim that every outcome can be made win-win.

## 6. Working rules for future development

- Preserve working versions; evolve on feature branches; never casually overwrite `main`.
- Keep source code, tests, profiles, docs and experiment outputs versioned together.
- Record what was actually run, test counts, environment and known limits.
- Separate facts, hypotheses, measured results and roadmap items.
- Never call a heuristic “optimal” without an appropriate proof or exhaustive solution.
- Compare agents under equal budgets and colour-swapped conditions.
- Prefer small reusable interfaces and adapters over one giant coupled application.

**Checkpoint meaning:** This document records the current working foundation and next research programme. It is not a claim that the planned quests have already been implemented.

**Let's play. Let's be. Let's build. Let's evolve.**
