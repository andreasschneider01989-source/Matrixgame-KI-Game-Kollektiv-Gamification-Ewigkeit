# MATRIXGAME — Cross-Game Learning & Simulation Architecture v0.1
**Status:** PROPOSED / EXPERIMENTAL  
**Date:** 2026-12-25  
**Purpose:** Reuse learning mechanics, scientific concepts, agent protocols and evidence across Matrixgame game modes without duplicating simulation engines.

## 1. Design thesis

A game is a domain-specific interface to a shared learning process. Chess, Go, Sudoku, a 2D grid, BoulderDash, Infinity Canvas, Earthmaker, gravity simulation and spaceship simulation have different state spaces and rules, but can share:
- typed concepts and actions;
- observation, hypothesis, decision, action and feedback records;
- quest definitions and evaluation rubrics;
- provenance, uncertainty and reproducible replay;
- human-readable explanations and LUMINI ConceptFrames.

Do not force all games into one ruleset. Reuse contracts and learning loops; keep each domain's legal moves and physics local.

## 2. Existing anchors to reuse

The following are repository-backed anchors or historical designs, not claims that every proposed integration is already implemented:
- Infinity Canvas MVP: pan/zoom, selection, inspector, search, JSON import/export, WorldSnapshot import, BoulderDash-grid view and Dijkstra route preview.
- Issue #167: variable-driven X/Y axis mapping with units, ranges, missing-value handling and reproducible tests.
- BoulderDash: Java grid game, score/inventory/motivation signals, editable JSON-level proposal in Issue #104.
- AlphaZero / Minimax / Stockfish discussions: learned policy proposals paired with rule validation, search and explainability; historical notes also propose Go→Chess→Tak transfer.
- Existing Matrixgame concepts: WorldSnapshot, RunManifest, immutable event log, deterministic replay, Knowledge Node/Evidence, LUMINI Formula DSL and Model IR.
- Earlier roadmap: flexible game modes, World Memory, Collective Improvement Network and shared research quests.

Implementation state must be checked per branch and CI. Historical notes and open issues are not proof of a merged feature.

## 3. Shared architecture

```text
GameMode (chess | go | sudoku | grid | sandbox | earth | gravity | spaceship)
  -> DomainAdapter
  -> ObservationFrame
  -> ConceptFrame / IntentFrame (LUMINI)
  -> CandidateAction(s)
  -> DomainRuleValidator
  -> Optional Search / Policy / Solver
  -> Authoritative Simulation Step
  -> Immutable Event + WorldSnapshot
  -> QuestEvaluator
  -> Feedback / Explanation / Replay
```

Core contracts:
- `GameModeManifest`: mode ID, version, domain, ruleset reference, supported action schema, observation schema, scoring profile, safety constraints.
- `ObservationFrame`: visible state, legal-action set (where computable), uncertainty, source and timestamp.
- `CandidateAction`: actor, typed action, preconditions, expected effects, confidence, rationale and provenance.
- `ActionReceipt`: accepted/rejected, validator results, state hash and event IDs.
- `QuestSpec`: learning objective, prerequisites, task generator, hints, rubric, success criteria and transfer task.
- `LearningEvidence`: attempt, response, correctness, explanation quality, calibration, elapsed effort and reviewer.
- `WorldSnapshot` and `RunManifest`: authoritative replay boundary; do not allow Canvas or an LLM to silently mutate authoritative simulation state.

## 4. Game families and reusable learning patterns

| Family | Domain invariant | Useful solver/agent pattern | Learning objective | Transfer |
|---|---|---|---|---|
| Chess | legal moves, alternating turns, check/checkmate | minimax, alpha-beta, policy/value network | tactics, planning, evaluation, explanation | Go search concepts; general adversarial reasoning |
| Go | liberties, territory, ko/superko ruleset | MCTS, policy/value networks | spatial influence, uncertainty, long-horizon planning | grid control, resource allocation |
| Tak / abstract strategy | game-specific placement and connection rules | minimax/MCTS according to branching | connectivity, tempo, initiative | graph theory and network design |
| Sudoku | row/column/box constraints; variant rules explicit | constraint propagation, backtracking, exact cover | deduction, constraint satisfaction, proof traces | scheduling, configuration, debugging |
| 2D Grid / BoulderDash | discrete cells, occupancy, tick order, deterministic seed | BFS/Dijkstra/A*, local policies | pathfinding, planning, resource trade-offs | robotics grids, warehouse routing, cave worlds |
| Infinity Canvas | inspectable graph/objects and projections | graph search, query, visual analytics | model reading, causal hypotheses, debugging | all domains through adapters |
| Minecraft-like sandbox | block rules, crafting recipes, ecology and resource loops | planning, multi-agent coordination, evolutionary policies | construction, systems thinking, cooperation | Earthmaker, civilization design |
| Earthmaker / Earth Simulator | conservation, coupled Earth systems, calibrated parameters | numerical solvers, scenario ensembles | climate, water, biodiversity, resilience | policy and sustainability |
| Gravity / N-body | Newtonian dynamics within declared approximation | numerical integration, event detection | vectors, conservation, stability, orbital mechanics | spaceship navigation and astrophysics |
| Spaceship simulator | mass, momentum, thrust, fuel, collision and mission constraints | trajectory planning, control and optimization | mechanics, feedback control, systems engineering | robotics and space science |

Solver choice is conditional, not universal: use constraint solvers for Sudoku, shortest-path algorithms for pathfinding, minimax for adversarial deterministic turns, MCTS for suitable large/stochastic search spaces, and numerical integration for physical dynamics. Never present an algorithm as a general intelligence guarantee.

## 5. Cross-game transfer protocol

A transfer quest teaches one abstract concept in at least two domains:
1. Introduce the concept in a simple domain.
2. Ask the learner to predict the result before execution.
3. Reveal a trace or counterexample.
4. Ask the learner to explain the invariant.
5. Present a structurally similar problem in a different game.
6. Score transfer separately from memorized performance.

Examples:
- Graph connectivity: Go influence / Tak connections / network resilience.
- Search frontier: chess minimax / grid A* / planning.
- Constraint propagation: Sudoku / resource allocation / configuration validation.
- Conservation: N-body energy/momentum / spaceship propellant accounting.
- Feedback control: spaceship stabilization / ecosystem resource management.
- Evidence quality: Infinity Canvas source nodes / Earth scenario calibration / forecast evaluation.

## 6. Fair scoring and learning metrics

Do not collapse all performance into one leaderboard number. Store a metric vector:
- task_success;
- rule_correctness;
- explanation_quality;
- transfer_success;
- calibration_error;
- robustness_under_seed_change;
- collaboration_contribution;
- safety_and_constraint_compliance;
- time_or_compute_cost.

Use normalized scores only for comparison within a declared benchmark. Keep raw values, units, ruleset version, difficulty, seed, attempt count and evaluator. A hint is not a failure. Incorrect attempts should be informative and should not automatically subtract XP. Reward verified explanation, correction, reproducibility, helpful review and transfer—not speed alone.

For collaborative play, prefer team objectives and contribution-aware rewards. Avoid zero-sum scoring where the learning goal is cooperative discovery. Competitive modes may exist, but must be explicit and separate.

## 7. Quest grammar and LUMINI bridge

A quest should be expressible as a typed ConceptFrame:
- `LEARNER` / agent;
- `OBSERVES` a state;
- `PREDICTS` an outcome;
- `PROPOSES` an action or explanation;
- `VALIDATES` against rules/evidence;
- `REFLECTS` on error or uncertainty;
- `TRANSFERS` to a new domain.

LUMINI is the shared semantic and instructional layer; the game-specific adapter owns legal actions. Natural-language prompts must never override domain validators or safety constraints.

## 8. World simulation and safety boundaries

Earth, climate, gravity and spaceship simulations must declare:
- model assumptions and approximation level;
- units and coordinate conventions;
- integration method and timestep;
- conservation/error diagnostics;
- stochastic seed and ensemble design;
- provenance and calibration data;
- uncertainty and out-of-domain limits.

For real-world conflict topics, prioritize civilian protection, de-escalation, resilience, logistics for humanitarian support and reconstruction. Do not optimize real-world attack execution.

## 9. Implementation roadmap

**Sprint A — Inventory and contract alignment**
- Map current schemas and implementations for WorldSnapshot, RunManifest, EventLog, Quest, KnowledgeNode and ConceptFrame.
- Mark each item IMPLEMENTED / PROPOSED / HISTORICAL / NEEDS_REVIEW.
- Identify duplicate or incompatible formats before coding.

**Sprint B — First shared QuestSpec**
- Add one schema and three example quests: graph search, constraint reasoning, conservation.
- Include test fixtures, provenance and non-punitive hint/error rules.

**Sprint C — Two adapters**
- Start with existing 2D Grid/BoulderDash and Infinity Canvas.
- Add chess/Go/Sudoku only as adapters after ruleset and licensing review; do not duplicate engines unnecessarily.

**Sprint D — Transfer benchmark**
- Evaluate whether learning in one domain improves performance in another.
- Use held-out tasks and baselines; report confidence intervals where sample size permits.

**Sprint E — World simulators**
- Add Earthmaker, N-body and spaceship scenarios through the same observation/action/event interfaces.
- Keep numerical engines authoritative and independently tested.

## 10. Acceptance criteria

- Existing game rules and tests remain unchanged.
- At least two adapters can consume the same QuestSpec without duplicating quest semantics.
- Every run records mode/version, ruleset, seed, task, action, result and evaluator.
- Replays reproduce the same state for deterministic modes.
- Scientific modes report units, assumptions and numerical diagnostics.
- Transfer is tested on unseen tasks, not inferred from one high score.
- LLM proposals are validated before execution; rejected actions remain auditable.
- Human reviewers can inspect the evidence and challenge conclusions.

## 11. Open questions

- Which exact current schemas should be canonical for QuestSpec and LearningEvidence?
- Which chess/Go/Sudoku engine integrations are already present, and what are their licenses?
- Which historical score protocols have complete terminal logs versus user-reported summaries?
- Which parts of Earthmaker and spaceship simulation are runnable versus design documents?
- What is the smallest vertical slice that proves cross-game transfer?

**Status reminder:** This document is a proposal and integration map. It does not claim that all listed modes are currently integrated, playable, scientifically validated or merged into the default branch.
