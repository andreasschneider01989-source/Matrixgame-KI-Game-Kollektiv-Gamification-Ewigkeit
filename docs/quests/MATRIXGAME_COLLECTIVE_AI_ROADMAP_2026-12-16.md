# Matrixgame Go & Collective AI — Quest Roadmap

| ID | Quest | Status | Acceptance evidence |
|---|---|---|---|
| GO-01 | Go rules and playable UI on small rectangular boards | IMPLEMENTED / USER-TESTED | User played 3×3 and 4×4; 54 automated assertions in current build |
| GO-02 | Configurable dimensions and Komi | IMPLEMENTED | Board controls and scoring tests |
| GO-03 | Minimax and Alpha-Beta | IMPLEMENTED | Timed iterative deepening and move analysis |
| GO-04 | Evaluation profiles and opening features | IMPLEMENTED | Nine weights plus two policy switches per profile |
| GO-05 | Independent Black/White agents | IMPLEMENTED | Separate saved profiles and actual-turn agent selection |
| GO-06 | MaxN asymmetric search | IMPLEMENTED | Utility vector (Black, White); AI-vs-AI defaults to MaxN |
| GO-07 | Paired tournament and CSV | IMPLEMENTED | A/B then B/A colour swap; results and resources recorded |
| GO-08 | GitHub source Savepoint | IMPLEMENTED | Java source, Eclipse metadata, scripts, profiles, README and quests committed on feature branch |
| GO-09 | Fixed benchmark positions and multi-seed tournaments | NEXT | Reproducible corpus, confidence intervals, held-out tests |
| GO-10 | Transposition table and search efficiency | NEXT | Correct repetition-history key; equal-budget comparison |
| GO-11 | Evaluation optimization | NEXT | Ablation and held-out improvement across paired matches |
| GO-12 | MCTS and self-play | PROPOSED | Search benchmark against MaxN/Alpha-Beta |
| GO-13 | Policy/value and AlphaZero-inspired learning | PROPOSED | Versioned training data and held-out evaluation |
| GRID-01 | General GridGame adapter tested on a second game | NEXT | Same Agent/Tournament interfaces run another game |
| LUDI-01 | Ludi archive and rules bridge | PROPOSED | Sourced game fixtures and reproducible comparisons |
| INF-01 | Infinity Layer typed graph prototype | PROPOSED | Save/load graph, typed edges, source/status/provenance |
| COL-01 | Competitive/cooperative collective-agent experiments | PROPOSED | Explicit utility vectors and measurable objectives |
| SIM-01 | Scenario simulator adapters | PROPOSED | Separate domain models connected by versioned schemas |

## Execution order
GO-09 → GO-10 → GO-11 → GO-12 → GO-13 → GRID-01 → LUDI-01 / INF-01 → COL-01 / SIM-01.

## Definition of done for any quest
- A testable objective.
- A versioned source/document artifact.
- Acceptance tests and measured results.
- Known limitations and reproducible settings.
- A link from the Learning Engine index.
