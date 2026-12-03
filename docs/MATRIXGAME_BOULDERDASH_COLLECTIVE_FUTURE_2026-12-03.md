# MATRIXGAME – BOULDERDASH: Vom Flusswiderstand zum kollektiven Fortschritt

**Integrierter Forschungs-, Entwicklungs- und Gamification-Bericht**  
**Stand:** 2026-12-03  
**Modus:** STABLE FIRST · EXPLORATORY SECOND  
**Leitmotiv:** LET'S PLAY · LET'S BUILD · LET'S BE

## 0. Executive decision

BoulderDash is the preferred playable baseline for the next Matrixgame development cycle. Do not start another broad engine rewrite or make Infinity Canvas, cloud workspaces, subscriptions, terminal setup, or new accounts prerequisites.

The immediate objective is to recover and verify the last known-good playable BoulderDash/Grid Evolution state, then extend it additively. Preserve existing source, history, controls, editor behavior, tests, and working game rules. New capabilities must be isolated behind explicit interfaces and feature flags until validated.

The project should turn the familiar game loop into a reusable laboratory for:
- learning and scientific reasoning;
- agent cooperation and decision-making;
- resource and ecosystem dynamics;
- causal analysis and uncertainty;
- personal and collective quests;
- positive, measurable human outcomes.

The project does **not** optimize real-world attacks, weapons, targeting, or combat effectiveness. Military narratives may be studied as uncertain information and crisis-coordination case studies; transferable mechanics are warning quality, civilian protection, logistics, resilience, de-escalation, and recovery.

## 1. Evidence and provenance

### 1.1 User-provided and project-context evidence
- The user explicitly prefers BoulderDash as the most appealing playable direction.
- Earlier project notes describe a grid game with earth, rocks, gems, exit, gravity, collision, score, energy, and keyboard controls (arrows/WASD, wait, restart, pause).
- Prior notes describe configurable world dimensions, seed, terrain/object densities, gem target, turn-based default mode, optional real-time mode, and a rule that one player action creates one environment tick.
- Project notes report a configurable-core pull request (#103), follow-up editor work (#118/#119), benchmark work (#120), future-quest work (#122), and WorldSnapshot/Canvas work (#137–#141). These are historical project-note claims; check live GitHub state before treating any draft as merged or any test as current.
- Earlier notes report automated tests passing but manual Windows GUI verification still outstanding. Do not describe the game as locally verified until a human has actually launched and played it.
- A recent handoff document records the need to pause setup-heavy Infinity Canvas/Newton attempts and recover the known-good Grid Evolution baseline first.

### 1.2 Browser inspection boundary
The connected browser tab list showed Qwen, the Matrixgame Google Doc, GitHub Copilot, a Codespaces workspace, an ARTE AI-control video, a peace-discussion video, and other tabs. Qwen's visible conversation content was readable and included the Loop der Existenz and the user's long-running Matrixgame ideas. Some other tabs could not be read because the browser extension lacked access to their hosts. Their titles are not evidence of their full contents. Do not invent or attribute unseen recommendations to Claude, Gemini, Grok, Mistral, Perplexity, or other models.

### 1.3 External research anchors
- WHO Commission on Social Connection (30 June 2025): social connection is a public-health and societal resilience factor; practical responses include individual, relationship, community, and policy-level interventions. Source: https://www.who.int/publications/i/item/978240112360
- WHO mental-health fact sheet (11 September 2026): mental health is shaped by interacting individual, social, and structural factors; protective conditions include positive interactions, education, decent work, safe neighbourhoods, and community ties. Source: https://www.who.int/news-room/fact-sheets/detail/mental-health-strengthening-our-response
- Vaccaro, Almaatooq & Malone, Nature Human Behaviour (online 28 October 2024), systematic review/meta-analysis of 106 studies and 370 effect sizes: human-AI combinations did not on average outperform the best standalone human or AI performer; effects depended on task type. This is a warning against assuming that adding models automatically creates collective intelligence. Source: https://www.nature.com/articles/s41562-024-02024-1
- PNAS Nexus (19 February 2026), “Toward a science of human–AI teaming for decision making”: complementarity depends on task design, role partitioning, calibrated trust, shared mental models, memory, reasoning, attention, accountability, and continuous evaluation. Source: https://doi.org/10.1093/pnasnexus/pgag030
- Nature Communications (5 August 2026), “Collective problem decomposition improves the wisdom of deliberative crowds”: decomposing complex questions into smaller estimates can improve group judgement in the studied settings. Source: https://www.nature.com/articles/s41467-026-76365-y
- Historical Boulder Dash design account: simple grid rules and cellular-automaton-like interactions can produce emergent complexity. Source: https://code198x.com/vault/games/boulder-dash/
- GEEvo repository demonstrates simulation-driven evolutionary generation and balancing of graph-based game economies. It is an inspiration for controlled economy experiments, not a drop-in dependency. Source: https://github.com/FlorianRupp/GEEvo-game-economies

## 2. Scientific and design corrections

### 2.1 The Phi model is a project heuristic, not a physical law
Retain the user-defined concept:

Phi = (I × C × V × G × J) / (1 + rho)

where I = intelligence/quality of reasoning, C = creativity, V = connection/cooperation, G = collective benefit, J = joy/meaningful engagement, and rho = flow resistance.

Use it as a **design hypothesis and reflection aid**, not as a validated psychometric scale or a quantity that literally “explodes” when friction approaches zero. Define each factor operationally for a particular experiment, normalize ranges, record uncertainty, and test whether the score predicts useful outcomes. Avoid claiming that a game score directly measures dopamine, serotonin, happiness, or mental health.

### 2.2 Flow resistance should be decomposed
Do not use one vague resistance score alone. Track observable sources:
- setup friction: installs, accounts, permissions, commands;
- cognitive friction: unclear instructions, excessive context, too many choices;
- technical friction: bugs, broken controls, unstable builds;
- coordination friction: duplicated work, incompatible formats, unclear ownership;
- emotional friction: pressure, discouragement, loss of agency;
- evidence friction: missing sources, uncertain claims, irreproducible results.

A simple model:
rho_total = w_s*rho_setup + w_c*rho_cognitive + w_t*rho_technical + w_k*rho_coordination + w_e*rho_emotional + w_v*rho_validation

Weights are experimental parameters, not universal constants. Start with a short qualitative rating and calibrate only after collecting repeated observations.

### 2.3 Positive feedback without coercion
A game can encourage progress, but must not promise guaranteed happiness, productivity, health, or success. No streak punishment, no shame for rest, no pay-to-progress, no forced sharing, and no manipulative reward loops. Rest, uncertainty, asking for help, and stopping are valid actions.

## 3. The common Matrixgame loop

Use one cycle across game, science, personal quests, and collective projects:

1. OBSERVE — capture state, events, sources, and the player's actual experience.
2. VERIFY — label evidence, uncertainty, provenance, and missing information.
3. DECOMPOSE — split the challenge into smaller questions or testable mechanisms.
4. MODEL — define state variables, rules, constraints, and alternative explanations.
5. DECIDE — compare options against safety, wellbeing, autonomy, fairness, and feasibility.
6. ACT — run one small reversible experiment or game action.
7. MEASURE — compare outcome with a baseline and record side effects.
8. LEARN — update rules, confidence, and the next experiment.
9. SHARE — publish only reusable, privacy-safe knowledge with clear provenance.

Canonical causal chain:
Information → Interpretation → Emotion/Meaning → Decision → Action → Consequence → Feedback.

A key rule: a fast answer is not necessarily a good answer. The system should be able to ACCEPT, REJECT, MARK UNCERTAIN, ABSTAIN, or PROPOSE AN ALTERNATIVE.

## 4. BoulderDash as the first playable world

### 4.1 Stable baseline
First recover the known-good game and document:
- exact launch method and required runtime;
- controls and current UI;
- world dimensions and object types;
- tick order and gravity/collision rules;
- scoring and win/loss conditions;
- save/load format;
- deterministic seed behavior;
- available agents and known limitations.

Do not refactor while recovering the baseline. Preserve a tagged or otherwise immutable known-good revision before changes.

### 4.2 Core gameplay
Keep the satisfying original loop:
- explore a grid;
- move through earth;
- collect gems;
- understand falling rocks and environmental rules;
- open a route to the exit;
- learn from consequences.

Make the game more expressive through optional scenarios, not by making the basic game harder to understand.

### 4.3 Editor and configuration
A later additive editor milestone should support:
- place/remove earth, rocks, gems, player, exit, empty cells, and future object types;
- rectangular selection and fill;
- undo/redo;
- level validation and preview;
- JSON save/load with schema version;
- fixed random seed and reproducible generation;
- reset to known scenario.

Do not assume all editor features are currently merged or GUI-verified. Check the actual branch and test state.

### 4.4 Agents
Start with simple, explainable agents:
- Human: direct control.
- Random: baseline for comparison.
- RuleBased: safe local rules and clear priorities.
- Pathfinder: route planning on a known static map.
- Planner: limited lookahead.
- Cooperative: agents exchange observations and coordinate complementary tasks.

Advanced algorithms (MCTS, evolutionary search, reinforcement learning) should come only after deterministic state transitions, legal-action validation, baselines, and evaluation metrics exist.

For every agent, log:
- observation available at decision time;
- candidate legal actions;
- chosen action;
- concise reason;
- confidence/uncertainty;
- result and regret relative to a baseline.

Never hide a failure behind an animation or a success badge.

## 5. From Unit-Fight to Unit-Cooperation

Keep the engaging structure of units, maps, energy, resources, roles, events, and tactical choices, but use peaceful objectives.

Example units:
- Guardian: detects hazards, checks warnings, protects people.
- Scout: explores unknown terrain and marks uncertainty.
- Engineer: repairs bridges, sensors, power, or water infrastructure.
- Medic: supports health and evacuation in abstract, non-combat scenarios.
- Scientist: tests hypotheses and improves model quality.
- Logistician: routes supplies fairly and efficiently.
- Mediator: reduces conflict and builds agreements.
- Ecologist: restores soil, water, habitat, and biodiversity.
- Teacher/Archivist: explains results and preserves verified knowledge.

Scenario objectives:
- protect all civilians and vulnerable groups;
- keep essential services functioning;
- reduce misinformation and false alarms;
- restore water, energy, transport, and communications;
- reduce conflict intensity without coercion;
- distribute scarce resources fairly;
- improve ecological resilience.

Safety constraints are hard constraints, not tradable points. Human lives, rights, and dignity must never become expendable resources.

## 6. Reusable simulation architecture

Prefer small interfaces and stable data contracts. Proposed conceptual contracts (not a claim that all are already implemented):

- WorldState: canonical simulation state.
- Entity: object or agent identity and attributes.
- Observation: what an agent can legitimately perceive.
- Action: a proposed state transition.
- Rule: deterministic rule with explicit preconditions.
- AgentPolicy: chooses among legal actions.
- TickEngine: applies actions and environmental updates in a documented order.
- Event: immutable record of what happened and why.
- Metric: named measure with units, range, and definition.
- Evidence: source, provenance, confidence, and verification state.
- Experiment: seed, model version, parameters, baseline, and results.
- Scenario: initial state, objectives, constraints, and stopping conditions.
- ModuleManifest: version, capabilities, dependencies, inputs, outputs, and compatibility.

For compatibility with existing project work, map these concepts to existing or proposed names such as WorldSnapshot, EntitySnapshot, VariableDescriptor, RelationSnapshot, SimulationEvent, DecisionTrace, and RunManifest. Do not create duplicate schemas until the current code and specifications have been compared.

Important separation:
- simulation core owns state and rules;
- renderer displays state but does not silently mutate it;
- editor authors scenarios;
- agents propose actions;
- resolver validates and applies actions;
- analytics reads event traces;
- persistence stores versioned snapshots and manifests.

## 7. Second Earth: an ecological expansion pack

After BoulderDash stability, add an isolated ecological scenario using synthetic parameters first, then calibrated public datasets.

Possible variables:
- soil moisture and quality;
- water availability and flow;
- temperature and heat stress;
- vegetation cover;
- functional biodiversity;
- habitat connectivity;
- erosion and disturbance;
- energy and material inputs;
- uncertainty and data quality.

Compare scenarios rather than presenting a single utopian intervention as guaranteed:
A. baseline/no additional intervention;
B. native vegetation and soil protection;
C. combined water retention, habitat restoration, and locally appropriate biological measures.

Measure trade-offs: water demand, energy, cost, maintenance, ecological side effects, time to benefit, and resilience under drought/heat. Fungal or microbial interventions must be context-specific and evidence-led; do not assume introducing organisms is automatically beneficial.

A 2D game is a learning model, not a validated climate or ecosystem forecast. Validation requires real data, sensitivity analysis, uncertainty ranges, and expert review.

## 8. Collective AI workflow: make diversity useful

Do not ask many models the same question and count agreement as proof. Give roles that create independent value:

- Researcher: finds primary sources and dates.
- Analyst: decomposes the problem and states assumptions.
- Skeptic: seeks counterexamples, contradictions, and failure modes.
- Engineer: proposes the smallest implementation and tests.
- Evaluator: compares outcomes against baselines.
- Teacher/Archivist: creates concise, reusable explanations and records provenance.
- Human owner: sets goals, constraints, priorities, and approves consequential decisions.

Use a blind-first workflow where feasible: agents draft independently before seeing each other's answers. Then compare disagreements. Require at least one independent source or executable test for important factual claims. Calibrate confidence against observed accuracy.

Evaluation dimensions:
- factual accuracy and source quality;
- mathematical correctness and units;
- code compilation and test pass rate;
- ability to detect contradictions;
- calibration of confidence;
- privacy and safety;
- clarity and accessibility;
- cost, latency, and resource use;
- human usefulness compared with human-only and AI-only baselines.

Human-AI collaboration is a hypothesis to test, not a guaranteed synergy.

## 9. Gamification that rewards real progress

Use three quest sizes:

- Micro-quest: 2–10 minutes, one visible result.
- Sprint quest: 1–3 sessions, one tested capability.
- Epic quest: multi-stage outcome with milestones and evidence.

Award XP for:
- restoring a working baseline;
- finding and documenting a bug;
- improving a test;
- explaining a mechanism clearly;
- detecting an unsupported claim;
- making a useful contribution accessible to others;
- improving safety, accessibility, or reproducibility.

Do not award XP merely for long sessions, excessive output, model agreement, or unverified claims.

Suggested non-competitive collective indicators:
- Stability: known-good behavior preserved.
- Learning: knowledge or test coverage improved.
- Cooperation: useful handoffs and verified contributions.
- Resilience: graceful behavior under disturbances.
- Wellbeing: self-reported experience, optional and private.
- Joy: whether the activity remains engaging and meaningful.
- Flow resistance: barriers encountered and removed.

Keep these as separate indicators. Do not compress human wellbeing into a single leaderboard score.

## 10. Personal Future Quest: autonomy and sustainable momentum

The user's personal progress belongs in a private, voluntary layer. Public GitHub should contain generic schemas and synthetic examples only, not personal health, family, financial, or diary data.

A daily quest may be:
1. choose one priority;
2. choose a time/energy level (low, medium, high);
3. choose one small action or choose rest;
4. record outcome as DONE, PARTIAL, BLOCKED, or REST;
5. identify one friction source;
6. choose whether to continue, pause, or ask for help.

No assumption that a fixed 90-minute work block suits everyone. Offer flexible short focus periods and breaks. The best routine is the one that remains useful without creating pressure.

## 11. Roadmap: shortest reliable path

### R0 — Restore
Find and launch the last known-good BoulderDash/Grid Evolution version. Record the exact revision and controls. No refactor.

### R1 — Baseline tests
Test movement, legal actions, gravity, collisions, tick order, score, exit condition, reset, deterministic seeds, and save/load. Record actual results.

### R2 — Scenario configuration
Make dimensions, seed, object distribution, and objectives configurable without changing core rules.

### R3 — Editor reliability
Add/verify undo/redo, selection, fill, preview, validation, JSON persistence, and clear help.

### R4 — Explainable agents
Compare Human, Random, RuleBased, and Pathfinder on identical seeded scenarios. Log decisions and success/failure reasons.

### R5 — Unit-Cooperation
Add role-based agents and shared non-combat objectives such as rescue logistics, repair, and hazard reduction.

### R6 — WorldSnapshot bridge
Export/import a read-only, versioned snapshot. Verify that rendering cannot mutate the canonical game state.

### R7 — Second Earth expansion
Add ecological variables and scenarios behind a separate module boundary.

### R8 — Multi-model evaluation
Run identical tasks through multiple models, compare independent outputs, and score against external evidence and tests.

At every stage: preserve existing behavior, add tests before expansion, keep a rollback path, and stop if friction or uncertainty grows faster than value.

## 12. Definition of done

A milestone is complete only when:
- scope and non-goals are explicit;
- existing behavior is preserved or a migration is documented;
- inputs/outputs and units are specified;
- deterministic fixtures and seeds exist;
- tests have actually run and results are recorded;
- manual GUI verification is separately marked;
- known limitations and uncertainty are visible;
- privacy and safety review is complete;
- another developer or AI can reproduce the result.

CI success is not the same as a successful local GUI session. A README is not proof that the app runs on the user's computer. A proposed architecture is not an implemented module.

## 13. First playable mission: BOULDERDASH 001 – The Flow Garden

**Mode:** STABLE MODE  
**Goal:** collect the required gems and reach the exit using the existing rules.  
**Learning objective:** understand how local rules produce global behavior.  
**Optional reflection:** Which action reduced uncertainty? Which action created risk? What did the environment do on the next tick?

After the baseline works, introduce an EXPLORATORY scenario with two cooperative agents:
- one explores and maps safe paths;
- one collects or moves resources;
- both must reach the exit while minimizing wasted moves.

Later, replace gems with abstract ecological resources and add water/soil variables. Keep the original game playable.

## 14. Immediate next action

The next action is not to install another tool or start a new branch of the simulation. It is:

**GRID EVOLUTION / BOULDERDASH — BASELINE RESTORE**

Recover one known-good version. Launch it. Confirm one complete playable loop. Save that exact state. Only then choose the next small extension.

## 15. Project principles

- Additive, not destructive.
- Stable first, exploratory second.
- Evidence before enthusiasm.
- Reversibility before complexity.
- Human agency before automation.
- Cooperation before domination.
- Safety and dignity as hard constraints.
- Rest is a valid state.
- Small verified progress beats large unverified promises.
- Make the game better than the players found it.

**LET'S PLAY. LET'S BUILD. LET'S BE.**
