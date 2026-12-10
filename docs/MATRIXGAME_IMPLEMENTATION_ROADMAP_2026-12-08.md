# Matrixgame Implementation Roadmap — 8 December 2026

**Status:** proposed execution roadmap, based on a project-focused browser and repository review on 2026-12-08.  
**Scope:** Matrixgame / Collective AI Game, BoulderDash, Infinity Canvas, LUMINI, causal modelling and multi-model collaboration.  
**Important:** this is a plan and status snapshot. It does not claim that open draft branches are integrated or that proposed features already exist.

## 1. Mission in one sentence

Build a modular, evidence-aware environment in which humans and different AI strategies can explore the same world, use the same rules, compare decisions reproducibly, and contribute improvements through reviewable Open Source changes.

Guiding principles:

- Make the game better than we found it.
- Nicht verbieten, sondern überbieten.
- Wenn einer gewinnt, gewinnen alle.
- Let's play and let's be.

The system should make useful cooperation easier without hiding uncertainty, weakening security, or rewarding activity for its own sake.

## 2. Source review and confidence boundaries

The following open-tab sources were reviewed at different levels. A tab title is not proof of its full content. Some Google Docs and provider pages did not expose their document body to the connected browser, so their contents are marked UNKNOWN rather than inferred.

| Source | What was available | Project relevance | Evidence status |
|---|---|---|---|
| Fragment des Übergangs 6 / Matrixgame Journal | Document outline and selected visible text; long historical journal | Mission, Genesis-Core, formulas, causal learning, LUMINI, Guardian, collective intelligence and quests | OBSERVATION; not a full line-by-line audit |
| Minimax research Google Doc | Title and document surface only; body could not be read | Search algorithms and decision strategy comparison | UNKNOWN; use verified repository code and standard algorithm definitions |
| Matrixgame Go-Game Google Doc | Tab title; page body unavailable | Possible game-theoretic and strategy experiments | UNKNOWN |
| The History of Every Video Game Genre | YouTube transcript available | Sandbox, procedural generation, survival, cooperative/social and low-pressure play | Creative design input, not a technical specification |
| Prof. Schmidhuber interview | Title, chapter labels and description available | AI opportunity, labour, robotics, privacy, medicine, agency and future scenarios | Discussion prompts; verify factual claims independently |
| Gemini Matrixgame notebook preview | Visible title and beginning of a system-log summary | Encapsulation, redundancy, open-source continuity and collective development | Partial excerpt only |
| GitHub repository and live PRs | Repository metadata, PR bodies, changed files, selected source and CI logs | Actual implementation status and dependencies | Direct repository evidence, with the exact branch/commit noted below |

Several other open tabs concerned broad AI experiments, employment, consciousness, Second Earth, media, politics, personal accounts or unrelated entertainment. Their titles were noted for context, but inaccessible transcripts and private or unrelated pages were not treated as verified technical sources and were not copied into this specification.

## 3. Synthesis: one architecture, not another monolith

The most useful combination of the journal, LUMINI documents, Canvas plans and game prototypes is a shared, versioned data core with replaceable engines and read-only views.

### Layer A — Knowledge and provenance

Capture source material as structured claims, terms, equations, observations and proposals. Every item should carry:

- a stable ID and schema version;
- source, date, author or originating system where known;
- status: FACT, MODEL, HYPOTHESIS, OPEN, ANALOGY or FICTION;
- assumptions, units, uncertainty and review history;
- licence and permission information where relevant.

A transcript or AI response is a source to inspect, not proof that its claims are correct.

### Layer B — LUMINI and model compilation

Reuse the existing LUMINI direction: restricted input language → parser/AST → dimensional checks → Model IR → validated model package.

The current safe-math and formula-contract work deliberately avoids arbitrary code execution. Dimensional consistency is useful but does not prove algebraic correctness or empirical validity. Keep these limits visible.

### Layer C — Canonical world state and transition engine

A world engine owns state and rules. It advances the world through explicit actions and deterministic ticks where possible.

Use existing domain objects and contracts such as WorldSnapshot, EntitySnapshot, VariableDescriptor, SimulationEvent and RunManifest. Do not create a second quest, entity or snapshot system when an existing object can be extended.

### Layer D — Strategies and agents

Different strategies receive the same observation and legal action list, then return an action and a trace. The engine, not the agent, resolves physics.

Use the right algorithm for the task:

- Random and rule-based agents: baselines and regression controls.
- BFS / Dijkstra / A*: exact planning on small deterministic puzzle states.
- Minimax / Alpha-Beta: competitive, turn-based adversarial decisions.
- MCTS: larger branching search and approximate lookahead.
- Evolutionary search: tuning policies or strategy parameters across reproducible runs.
- PPO / AlphaZero-style learning: later, after stable interfaces, enough training data and clear evaluation.
- LLM or hybrid planner: high-level proposal and explanation through a restricted action schema, never direct arbitrary mutation of the game.

A cooperative objective is not automatically a Minimax problem. Model shared utility and coordination explicitly; do not assume that a proposed "MaxMax" label is itself an algorithm or a guarantee of better outcomes.

### Layer E — Multiple consistent views

One canonical snapshot should feed:

- the playable grid;
- the Infinity Canvas;
- a causal graph projection;
- a variable/axis inspector;
- a human-readable console;
- machine-readable JSON or JSONL;
- a replay and evaluation report.

Views should be read-only unless a clearly labelled user action changes the canonical state. A graph edge is a declared model dependency, not proof of real-world causation.

### Layer F — Collaboration and governance

People and AI systems can contribute through issues, module contracts, source changes, tests, evidence and review. The human maintainer retains control over merges and consequential changes. Public sharing must remain voluntary and must not expose credentials or private health/contact data.

## 4. What the browser sources add

### Game design: combine mechanics intentionally

The game-genre history suggests a useful design vocabulary rather than a recipe to copy:

- Sandbox: players can create and edit their own levels.
- Puzzle and strategy: decisions should have observable consequences.
- Procedural generation: useful after fixed, reproducible benchmark levels exist.
- Survival/resource mechanics: add meaningful constraints, not arbitrary grind.
- Cooperative/social play: allow shared goals and transparent coordination.
- Cozy or low-punishment patterns: make experimentation and learning recoverable.

The first BoulderDash benchmark should therefore be a hand-authored deterministic puzzle. Randomly generated challenges can follow later and should never replace the fixed regression fixture.

### AI and society: use as a risk and research agenda

The Schmidhuber interview's chapter topics point to questions about jobs, robotics, privacy, health technology, market expectations and human agency. These belong in a research and governance backlog. A video chapter label is not sufficient evidence for a factual conclusion, so claims must be checked against primary research before they become model parameters or public statements.

### The Matrixgame journal: preserve breadth, curate execution

The journal is a valuable historical source for the broad mission: fundamental concepts, mathematics, causal reasoning, learning, biology, ecology, technology and future worlds. Its size and mixed content make it unsuitable as a single technical specification. Preserve it as primary history, while using small reviewed contracts as the implementation source of truth.

## 5. Verified repository status — 2026-12-08

### Workspace bridge: PR #222

PR [#222 — Eclipse and VS Code workspace bridge](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/222) remains open, Draft, not merged and based on main.

**Windows CI PASS:** [IDE Workspace Bridge — run #58](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/48054646201).

| Worktree | Index entries | Selected | skip-worktree |
|---|---:|---:|---:|
| BoulderDash WorldSnapshot | 601 | 11 | 590 |
| Infinity Canvas BoulderDash | 528 | 12 | 516 |
| Forecast Ledger Backtest | 588 | 11 | 577 |
| Causal Engine and Canvas | 587 | 63 | 524 |

PowerShell parsing, first bootstrap, all four index/materialization checks, clean tracked worktrees and the second idempotency bootstrap passed. The second pass kept all four verified worktrees unchanged. Manual Eclipse/VS Code GUI validation on the user's desktop remains pending.

The Windows-compatible index path uses git read-tree without worktree update, a one-command core.protectNTFS=false override for index-only operations, NUL-delimited raw-byte skip-worktree marking, full index/flag verification and normal NTFS-protected checkout of explicitly selected files. The override is not persisted in Git configuration.

Earlier failing diagnostic runs remain in Actions history. Run #58 is the verified green result for this state.

### Existing building blocks

| PR | Current state | What it contributes | What remains |
|---|---|---|---|
| #138 | Open Draft, unmerged | Read-only BoulderDash WorldSnapshot exporter | Dependency review and CI / manual verification |
| #141 | Open Draft, unmerged | Read-only grid view of imported BoulderDash snapshots | Parent import branch and browser test |
| #168 | Open Draft, unmerged | Variable-axis mapping in Infinity Canvas | Verify test status and branch ancestry |
| #172–#175 | Open Draft, unmerged | Formula contract, safe expression engine, causal state and graph adapter | Review and integrate exact dependency chain |
| #177 | Open Draft, unmerged | Read-only causal trace overlay in Infinity Canvas | Manual browser interaction and dependency integration |
| #218 | Open Draft, unmerged | Rolling-origin forecast backtest | Separate research track; not a dependency of the first BoulderDash quest |
| #223 | Open issue | Measurable workflow friction and scoped permissions | Implement and test UX requirements |

PR #177 reports 94/94 Node tests and relevant CI checks passing in its PR description. Manual browser interaction remains unverified. These branches are not part of main merely because they are visible in the repository.

## 6. Important BoulderDash finding

The inspected source in the WorldSnapshot exporter branch currently implements vertical rock falling only: a rock moves down one cell when the tile below is EMPTY. The current `tickEnvironment()` does not implement lateral rolling.

This is a concrete implementation gap, not an agent-intelligence failure. The detailed proposed rule and fixture are in [BoulderDash Rolling Rock Rules v0.1](BOULDERDASH_ROLLING_ROCK_RULES_SPEC_v0.1.md).

The agent benchmark should be built only after the world transition rules are stable. See [BoulderDash Agent Benchmark v0.1](BOULDERDASH_AGENT_BENCHMARK_SPEC_v0.1.md).

## 7. Execution sequence

### Quest 0 — Make the workspace reproducible

1. Diagnose the 550/590 flag mismatch in PR #222.
2. Add diagnostics that preserve raw path bytes and report all index flag categories.
3. Re-run the Windows smoke test twice, including idempotency.
4. Only then mark the workspace bridge as tested.
5. Manually verify VS Code and Eclipse on the local Windows desktop.

**Exit condition:** Windows CI succeeds, the repeated bootstrap is idempotent, and manual desktop checks are recorded separately.

### Quest 1 — Make the BoulderDash rules explicit

1. Add the rolling-rock rule from the dedicated specification.
2. Add a fixed level fixture in which dirt blocks the lateral path.
3. Verify that clearing the dirt and leaving the cell allows the rock to roll.
4. Verify that the exposed gem can then be collected.
5. Check collision, boundary, deterministic ordering and snapshot consistency.

**Exit condition:** deterministic engine tests pass without the agent having to emulate physics.

### Quest 2 — Establish the agent benchmark

1. Define Observation, Action, DecisionTrace, AgentManifest and RunManifest.
2. Add Random and Rule-Based baselines.
3. Add BFS or A* for the small deterministic fixture.
4. Add MCTS and evolutionary policy tuning as separate strategies.
5. Add Minimax only for a genuinely adversarial multi-agent scenario.
6. Compare every agent on identical levels, seeds, action budgets and engine versions.

**Exit condition:** every result can be replayed and compared from its manifest.

### Quest 3 — Connect the collective layer

1. Define a versioned message envelope.
2. Permit exchange of plans, traces and model artefacts with explicit provenance.
3. Add independent review and challenge roles.
4. Keep external writes, merges, public posts and networked gameplay behind explicit human approval.

**Exit condition:** agents can learn from each other's verified traces without executing arbitrary imported code.

### Quest 4 — Reuse rather than duplicate

Connect the same snapshot, evidence, causal and agent contracts to other domains through adapters. Begin with one vertical slice at a time. Second Earth, ecology, physics and wider social simulations are future domains, not prerequisites for the first working game.

## 8. Measurement and responsible gamification

Measure what the system actually does:

- completion rate and reproducible win rate;
- moves, ticks, deaths and deadlocks;
- decision time and resource use;
- generalisation to previously unseen levels;
- replay equality and transition correctness;
- test failures and recovery time;
- contributor review and integration outcomes.

Keep raw counts and durations alongside any composite score. Do not interpret game variables as clinical measurements, human worth or real-world forecasts.

Suggested voluntary XP, awarded only for verifiable outcomes:

- +10: reproduce and specify a defect;
- +15: implement a small, reviewable change;
- +20: pass a new automated regression suite;
- +10: add a reproducible example or documentation;
- +15: complete an independent review;
- +20: integrate a verified module.

A failing test is useful information, not a personal failure. Do not reward repetitive activity, screen time or idea volume.

For permission friction, continue the measurable model in [Issue #223](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/223): repeated prompts, context switches, elapsed time, retries and ambiguity should be measured separately. Security-sensitive actions remain explicit.

## 9. Definition of done for the first public vertical slice

The first integrated release should demonstrate one complete, reviewable loop:

1. A fixed BoulderDash level is loaded.
2. The world advances according to tested rules.
3. An agent receives a defined observation and returns a legal action.
4. The engine applies that action and advances the same physics used by the human player.
5. A replay records the seed, level, engine version, agent version and actions.
6. Another strategy can replay the same scenario.
7. A WorldSnapshot and causal/decision trace can be inspected without mutating the world.
8. Tests, limitations and provenance are documented.
9. A contributor can reproduce the result from the repository instructions.

This is the first milestone. It is intentionally smaller than the long-term vision, but it creates the foundation on which the larger vision can actually grow.

## 10. Primary repository references

- [Development Orchestration & Continuity](DEVELOPMENT_ORCHESTRATION_AND_CONTINUITY.md)
- [AI Reading Guide](AI_READING_GUIDE.md)
- [Fragment 6 Synthesis and Future Architecture](FRAGMENT_6_SYNTHESIS_AND_FUTURE_ARCHITECTURE_2026-11-23.md)
- [Infinite Canvas Dual Interface and Quality Model](INFINITE_CANVAS_DUAL_INTERFACE_AND_QUALITY_MODEL_2026-11-11.md)
- [LUMINI Idea Compiler and Interoperability](LUMINI_IDEA_COMPILER_FILTERS_MULTILINGUAL_INTEROP_2026-11-11.md)
- [Safe Math Expression Engine](MATRIXGAME_SAFE_MATH_EXPRESSION_ENGINE_v0.1.md)
- [Workspace bridge implementation](IDE_WORKSPACE_BRIDGE.md)
- [BoulderDash WorldSnapshot source branch](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/blob/feature/boulderdash-worldsnapshot-exporter-2026-12-01/MatrixgameBoulderDash.java)
- [Video: The History of Every Video Game Genre](https://www.youtube.com/watch?v=Dbgdi7BzMR0)
- [Video: Prof. Schmidhuber — Was auf die Menschheit zukommt](https://www.youtube.com/watch?v=EadcpELtCIE)

For the next implementation session, verify live PR, branch and CI status again. This document is a durable hand-off, not an autonomous background process.
