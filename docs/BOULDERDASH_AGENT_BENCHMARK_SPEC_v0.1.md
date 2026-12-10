# BoulderDash Agent Benchmark v0.1

**Status:** PROPOSED contract.  
**Depends on:** stable game transitions and the rolling-rock regression fixture.  
**Goal:** compare different decision strategies under identical, reproducible conditions.

## 1. Core principle

All agents play the same world, observe through the same interface, and submit actions to the same physics engine.

An agent must not maintain its own competing version of BoulderDash physics. Otherwise a strong score may only show that the agent's private simulator disagrees with the real game.

The engine owns canonical state. The agent receives an observation and a list of legal actions, then returns one action and a decision trace.

## 2. Proposed contract

### Observation

A read-only observation should contain, at minimum:

- schema version, run ID and current tick;
- level/scenario ID and engine version;
- visible grid or allowed local view;
- player position and status;
- gem count and required-gem target;
- known rock positions and other relevant objects;
- legal actions;
- optional action budget and configured observation limits.

The first benchmark may use full-grid observation because it is a deterministic puzzle. Partial observation is a later research scenario and must be declared separately.

### Action

The first action schema mirrors the existing game controls:

- MOVE_UP
- MOVE_DOWN
- MOVE_LEFT
- MOVE_RIGHT
- WAIT

Actions outside the legal-action set are rejected without partial state mutation. The existing game functions `performMove(dx,dy)` and `performWait()` are the current transition entry points to wrap; agents must not call internal map mutation directly.

### DecisionTrace

Each decision should record:

- agent ID and strategy version;
- tick and observation hash;
- selected action;
- candidate actions considered;
- score or heuristic for each candidate, if applicable;
- reason an action was rejected;
- optional search depth, explored nodes or rollout count;
- deterministic tie-break information.

The trace explains a decision. It does not prove the policy is optimal.

### AgentManifest

Each agent package should declare:

- stable agent ID and semantic version;
- strategy family;
- supported observation and action schema versions;
- deterministic/randomness settings;
- configuration and resource limits;
- policy artifact hash, if the agent has weights or a genome;
- licence and provenance of imported artefacts.

### RunManifest

Each benchmark run should record:

- run ID and scenario/level ID;
- level definition hash and seed;
- engine commit and rule-set version;
- agent ID, version and configuration hash;
- action and tick budgets;
- initial state hash;
- ordered action/replay log;
- final state hash and terminal result;
- test environment and timestamps.

A benchmark result without a RunManifest is not independently reproducible.

## 3. Strategy families and when to use them

| Strategy | Best initial role | Important limit |
|---|---|---|
| Random | Baseline and test of legal-action handling | Not expected to solve meaningful puzzles reliably |
| Rule-Based | Interpretable reference agent | Depends on a hand-written priority model |
| BFS | Optimal shortest-path baseline on small finite state spaces when the state model and transition are exact | State explosion |
| Dijkstra | Paths where action or terrain costs differ | Also requires a complete state representation |
| A* | Larger deterministic puzzle search with an explicit heuristic | Optimality depends on admissible/consistent heuristic conditions |
| Minimax | Competitive, alternating, adversarial decision problems | Not the natural baseline for a single-player puzzle |
| Alpha-Beta | Faster Minimax search with pruning in suitable competitive trees | Same assumptions as Minimax; move ordering affects efficiency |
| MCTS | Larger branching spaces and approximate lookahead | Results depend on rollout policy, budget and exploration settings |
| Evolutionary search | Optimise policy parameters or action-priority genes across repeatable level sets | Fitness can overfit to the training levels |
| PPO / AlphaZero-style | Later learned policies after stable state/action contracts and sufficient training | Not a meaningful benchmark until training data and evaluation are documented |
| LLM / Hybrid | High-level planning, explanation or strategy proposal through the legal-action contract | Must not bypass the engine, execute arbitrary code or invent state |

A cooperative multi-agent scenario should define a shared objective and a coordination protocol. A zero-sum opponent scenario should use an explicitly adversarial payoff. Do not apply Minimax just because several agents exist.

## 4. Reference benchmark progression

### Stage 0 — engine verification

- fixed level fixtures;
- same engine as the human player;
- deterministic transition tests;
- replay and final state hash.

### Stage 1 — baselines

Implement Random and Rule-Based first. Their purpose is not to look intelligent. They provide lower bounds, control cases and regression checks.

### Stage 2 — exact search

Implement BFS on a small deterministic puzzle using an exact state key that includes all variables that affect future outcomes, including grid, player position, collected gems and terminal status.

Add A* only after the state model and transition function are exact. Every heuristic must document whether it is admissible, consistent or merely an empirical ranking function.

### Stage 3 — approximate and adaptive search

Add MCTS for larger branching problems. Add evolutionary policy tuning across a fixed training set and a separate holdout set. Store the genome and configuration with a content hash.

### Stage 4 — learned and hybrid agents

Only after a robust benchmark exists should learned policies be compared. A learned model must identify its training environment, training data provenance, architecture/version, weights hash and evaluation conditions.

LLMs can propose high-level plans, describe a trace or critique a strategy. Their action output must be validated against the declared schema and current legal-action list.

## 5. Fair comparison protocol

Every strategy must receive the same:

- level definitions and engine version;
- observation constraints;
- legal actions;
- action/tick budget;
- compute-time budget, where comparison of runtime matters;
- training/holdout split;
- terminal and reward definitions.

Do not compare a policy tested on curated levels with another policy tested on random levels and call the scores equivalent.

### Core metrics

| Metric | Meaning |
|---|---|
| Win rate | Fraction of runs reaching the defined objective |
| Moves / ticks | Effort and time inside the game |
| Deaths / failed runs | Safety and robustness under game rules |
| Deadlock rate | Runs that cannot make useful progress |
| Gem collection | Objective progress, not the only success criterion |
| Energy/resource use | Game resource efficiency |
| Decision latency | Time per action or planning step |
| Search cost | Nodes, rollouts or evaluations |
| Replay equality | Repeated run has the same state sequence or hash |
| Holdout performance | Generalisation beyond training levels |

For stochastic policies, report sample size and uncertainty intervals. Never report a single lucky run as general performance.

## 6. Search state and engine boundary

The current BoulderDash source uses a mutable `GameModel` and a read-only WorldSnapshot exporter. A snapshot exporter is not a search-state clone.

Before BFS/A* or MCTS is integrated, provide a safe way to evaluate a candidate action sequence without changing the live game. Options include:

- an immutable `GameState` with a pure transition function;
- a verified copy/fork operation for the model;
- a replay-based simulator that reconstructs a state from the initial level and action log.

Whichever path is chosen must be tested for complete state copying and independence. A search node must never mutate another search node or the live UI state.

The final chosen action still goes through the same validated engine transition as a human action.

## 7. Cross-agent collaboration and artefact exchange

Agents may exchange:

- action plans;
- DecisionTrace records;
- replay logs;
- level and scenario references;
- evolutionary genomes;
- trained weight artefacts;
- benchmark summaries and review findings.

Every shared artefact needs a schema version, creator, source run, engine compatibility range, policy version, content hash and licence/provenance record.

Do not exchange executable scripts as a shortcut for model transfer. Do not automatically load arbitrary serialized objects. Imported artefacts must be schema-validated, size-bounded and reviewed before they are used.

A model or genome is not automatically better because it came from another model. It must pass the same holdout benchmark.

## 8. Example module layout

The following is a proposed layout, not a claim that these files already exist:

~~~text
boulderdash-agent/
  agent-contract.schema.json
  observation.schema.json
  action.schema.json
  decision-trace.schema.json
  run-manifest.schema.json
  src/
    Agent.java
    RandomAgent.java
    RuleBasedAgent.java
    BreadthFirstAgent.java
    AStarAgent.java
  tests/
    AgentContractSelfTest.java
    RollingRockScenarioSelfTest.java
    ReplayDeterminismSelfTest.java
  examples/
    rolling-rock-level.json
  docs/
    BENCHMARKS.md
  module.json
~~~

Existing project layout and package conventions should be inspected before choosing final paths. Do not introduce a parallel Maven/Gradle project or a duplicate game engine merely to match this example.

## 9. Definition of done

The first agent benchmark slice is ready when:

- action and observation schemas are versioned;
- Random and Rule-Based agents can complete one controlled run;
- an exact search baseline solves the fixed rolling-rock puzzle if it is solvable;
- the engine alone resolves all rock movement and collision;
- the benchmark can replay an action log from the same initial level;
- results contain a RunManifest, decision trace and final state hash;
- tests check state immutability, illegal actions, collision and deterministic replay;
- performance metrics and known limits are published.

The benchmark should grow one strategy at a time. The objective is not to crown a universally smartest model. It is to discover which strategy performs best under which task, rules and constraints.
