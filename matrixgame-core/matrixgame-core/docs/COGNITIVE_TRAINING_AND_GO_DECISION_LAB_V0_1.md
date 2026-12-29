# Cognitive Training & Go Decision Lab v0.1

**Status:** experimental, deterministic Java reference implementation. This is a tested first slice, not a finished user interface, clinical intervention, or trained AlphaZero system.

## Why these tasks belong together

The face/name exercise trains associative encoding and retrieval: bind a visual identity to a name, an interest, and a remembered conversational topic, then retrieve the association when a cue is shown. The visual four-back task trains updating and comparison in working memory: decide whether the current visual pattern matches the pattern exactly four trials earlier.

The Go sandbox then provides a different kind of training: choose among legal actions, anticipate responses, and compare the consequences of strategies. These tasks share a reusable event/trace model but remain distinct cognitive and game domains. A score in one task is not evidence of improvement in a different ability.

## Implemented Java modules

### 1. Shared game contract

`matrixgame.strategy.GameDefinition<S,A>` describes:
- player count and player-to-move,
- legal actions and immutable state transition,
- terminal-state detection,
- one utility value per player,
- stable state and action keys.

The contract lets the same algorithms run against small test trees and the multi-colour Go adapter. Implementations must not mutate supplied states.

### 2. Search algorithms

`matrixgame.strategy.SearchAlgorithms` includes:

| Algorithm | Decision rule | Intended use |
|---|---|---|
| Minimax + alpha-beta | Root player maximizes its utility; the opponent minimizes it; alpha/beta bounds prune branches | Two-player, zero-sum search and exact small-tree teaching examples |
| Max^n | Player to move maximizes their own component of the utility vector | Non-zero-sum games with three or more players |
| Paranoid | Root player assumes all other players coordinate against it | Conservative N-player baseline |
| UCT MCTS | Iterative selection, expansion, random rollout and backpropagation; each node selects by the active player's utility | High-branching games and a stepping stone toward policy/value-guided search |

All search results retain a utility vector and counters (nodes, leaves, pruned branches, iterations, rollout plies). Action ordering and tie-breaking are stable. MCTS runs can be reproduced with a fixed seed.

**Important distinction:** Minimax/Alpha-Beta is only valid as a direct adversarial model for a two-player zero-sum game. Max^n and Paranoid express different assumptions about multi-player incentives. The Matrixgame label “N-Max-Max” remains a project-specific family name and is not silently treated as a synonym for Max^n.

### 3. Multiplayer Go v0.1

`matrixgame.go.MultiplayerGo` is a compact rule engine for 2–8 players and board sizes 2–25. The first variant makes these decisions explicit:

- A group consists of orthogonally connected stones of the same colour.
- A liberty is an adjacent empty intersection.
- After a placement, every adjacent opponent group with zero liberties is removed. In a multi-colour position, several different colours can be captured by the same move.
- Suicide is forbidden.
- Positional superko prevents recreating a board position already seen in the same game.
- In N-player games, the game ends after one complete cycle of consecutive passes; the move cap and a full board also end play.
- Area scoring counts stones and empty regions bordered by exactly one colour; regions bordered by multiple colours are neutral. Komi is configurable per player.

This is a named **multi-colour Go-inspired rules variant**, not standard tournament Go. It does not yet include a visual editor, undo/redo, SGF import/export, territory adjudication negotiation, or a full ruleset comparison. Before public competition, rules must be reviewed and frozen under a versioned rules profile.

### 4. Cognitive training tasks

`matrixgame.cognition.MemoryTrainingGames` includes two data-only exercises:

**Face/name/context recall**
- Each fictional character has a stable character ID, a face-pattern ID, a name, a hobby, and a recent conversation topic.
- Recall is scored per field rather than all-or-nothing.
- A suggested conversation opener is a prompt for the human, never an auto-send action.
- A future UI can animate the face pattern while keeping profile data local.

**Visual N-back**
- The generator supports a configurable lag; use `lag=4` for the user's four-previous-images exercise.
- The current pattern is compared to the exact pattern at `index - lag`.
- Reports hits, misses, false alarms, correct rejections, accuracy, and unanswered trials.
- A seed makes a session reproducible.

The current Java classes contain task logic and data contracts only; rendering, animation, sound, touch/mouse controls, spaced scheduling, adaptive difficulty and cloud sync are future adapters.

## Test evidence

The dependency-free self-checks are wired into the Matrix Core test scripts:
- `StrategyAndGoSelfCheck`: exact tiny-tree search parity, deterministic tie-breaking, alpha-beta pruning, two-colour capture, multi-colour capture, suicide rejection, N-player pass-cycle ending, and MCTS action legality.
- `MemoryTrainingSelfCheck`: fictional face/name recall scoring, conversational cue, 4-back reference correctness, and confusion-matrix scoring.

The local first-slice build was compiled with Java 21 and `-Xlint:all`; both self-check programs passed. GitHub Actions remains the authoritative integration check after this branch is pushed.

## Evidence-aware learning design

Training should be evaluated on at least four separate outcomes:
1. **Task performance:** accuracy, false positives/negatives, response time and difficulty.
2. **Retention:** repeat a comparable test after a delay, not immediately after practice alone.
3. **Transfer:** test an untrained but related task and a real-world task separately.
4. **Wellbeing and usability:** effort, frustration, voluntary stop/pause, and whether the exercise remains enjoyable.

Repeated practice commonly improves performance on the practiced task. Broader transfer to general intelligence or unrelated daily performance is much less certain; therefore this project does not award “IQ increase” or claim that a short mini-game rewires the brain in a measurable global way. Use short sessions, voluntary breaks, no streak penalties and no XP loss.

Research orientation:
- Pappa et al. (2020), systematic review/meta-analysis of working-memory updating training: behavioural gains were strongest on trained tasks; near transfer was moderate and far transfer to general cognitive domains was not supported in that review. https://doi.org/10.1016/j.neubiorev.2020.07.027
- Troyer et al. (2006), face/name learning: semantic processing of names and attention to facial features supported recall in the studied sample. https://doi.org/10.1093/geronb/61.2.P67
- Face/name practice should be tested for real-world transfer rather than assumed to transfer automatically; one study found that office-based gains did not simply reproduce in naturalistic settings. https://pubmed.ncbi.nlm.nih.gov/28825510/

These findings inform design choices; they do not prove that the Matrixgame implementation is a clinical or cognitive enhancement treatment.

## Next implementation quests

1. **Go Editor adapter:** pre-placed stones, board-size/player-count selectors, scenario presets, undo/redo and versioned JSON/SGF-like export.
2. **Search dashboard:** choose algorithm, depth/iterations/seed, compare predicted utility vectors and actual outcome, show a decision trace.
3. **Tournament harness:** run Minimax, Max^n, Paranoid and MCTS against random, greedy and each other over fixed seeds; report confidence intervals and compute budgets.
4. **Face/name UI:** visual cards, study/recall phases, delayed retrieval and optional mnemonic hints.
5. **Four-back UI:** render geometric visual tokens, accept “same/different”, record latency and confusion-matrix statistics.
6. **Cross-task quest router:** one optional short cognitive task plus one strategy task; never force both into every daily routine.

Connect these tasks to Strategy Lab issue #270 and the Matrixgame Quest Hub #300. Do not fork another source of truth.


## Storage split: static definitions vs. dynamic play

Keep the Git repository as the versioned source for **static, shareable artifacts**: engine code, rule profiles, schema versions, synthetic benchmark boards, deterministic test vectors, and documentation. Do not commit private daily scores, real acquaintance profiles, conversations, or personal medical/social data.

For local play, use a per-run append-only journal under `%USERPROFILE%/.matrixgame/runs/<run-id>/` (Windows) or `~/.matrixgame/runs/<run-id>/` (Linux/macOS):

- `manifest.json`: game/ruleset version, engine build, algorithm/profile, seed, player slots (pseudonymous), initial state hash, start timestamp, and storage schema version.
- `events.jsonl`: ordered turn/decision events with before/after state hashes, actor index, legal-action keys, selected action, predicted utility vector, search budget/statistics, and timestamp.
- `snapshots/<turn>.json`: optional serialized engine state at the initial position and periodic checkpoints. The engine is authoritative; event replay and snapshot hash must agree.
- `result.json`: terminal utility vector, scoring ruleset, run duration, and replay-validation status.

Write each event atomically (temporary file then rename), preserve the original event, and create a new correction event rather than silently rewriting history. A stable run ID, monotonic turn index, ruleset version and deterministic seed make replays auditable. Keep local sessions local by default. A future sync adapter needs explicit opt-in, encryption, scoped credentials, deletion/export support, and a private store; public GitHub is not a suitable repository for raw personal play histories.

For face/name/context training, synthetic character cards are the public test fixture. Real acquaintance information must remain private and should not include a copied conversation transcript. Store only the minimum fields needed for the exercise and allow deletion. Aggregate cognitive results by attempt (accuracy, hit/miss/false-alarm counts, median response latency, lag, stimulus count, seed, and voluntary difficulty) without interpreting them as a clinical diagnosis or a global IQ score.


## Visual Working-Memory Quest — Wortfracht v0.1

The existing Java MemoryTrainingGames contracts cover synthetic face/name/context recall and visual N-back. This additive browser slice explores a different task: dynamic membership plus spatial remapping.

- Three distinguishable containers have stable identities and changing screen positions.
- Initial word memberships are shown, followed by deterministic add, remove and shuffle events.
- The recall phase queries words without showing their current contents; the player answers left, centre, right, or unassigned.
- A seeded rules engine separates canonical assignments from presentation positions.
- Difficulty levels 1–25 increase items, updates and queries gradually. XP is earned for correct answers and completing a round; incorrect responses do not subtract points and a level is not forcibly advanced.
- The UI has no forced timer, streak, notification, network request, or telemetry. A summary is exported only through an explicit user action.
- This is a task-specific learning prototype. It does not claim general IQ gains, clinical benefit, or broad transfer.
- Future adapters may render the same state through Java Swing, the existing Infinity Canvas, or a 2D Grid. Do not mix task-state transitions with rendering coordinates.

Runnable artifact: apps/multiword-box-lab/index.html.
