# Collective AI Game / Matrixgame — Memory & Quest Hub

**Created:** 2026-11-30  
**Status:** Initial durable project index  
**Repository:** `andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit`

> Purpose: give future ChatGPT sessions and collaborating language models a compact, reviewable re-entry point. This is a project index, not a claim that agents can run continuously or send proactive reminders without an enabled automation.

## Core principles

- **Human agency:** quests are invitations, never obligations. The user can pause, decline, or change priorities.
- **Small steps:** prefer one bounded next action over a large, overwhelming plan.
- **Evidence first:** distinguish FACT, MODEL, HYPOTHESIS, OPEN QUESTION, and FICTION/GAMEFICTION.
- **Reproducibility:** save source, inputs, outputs, tests, versions, and exact commands where relevant.
- **Stable vs exploratory:** protect tested features in STABLE MODE; isolate experiments in EXPLORATORY MODE.
- **No false certainty:** mathematical patterns are not physical discoveries until independently derived, tested, and reviewed.
- **Privacy by default:** this repository is public. Do not commit passwords, tokens, private health details, personal appointment data, financial account details, or private correspondence. Keep such reminders in a private calendar or personal task system.

## Current quest board

### Q0 — Account access and project continuity
**Status:** OPEN · **Priority:** foundational

The project owner wants to regain direct access to their GitHub account and complete the current password-validation / account-recovery flow.

Safe procedure:
1. Use only GitHub's official sign-in and account-recovery pages.
2. Complete any password validation or security checks directly in the browser.
3. Never paste passwords, recovery codes, session cookies, or personal access tokens into ChatGPT, issues, commits, or this repository.
4. Once access is restored, verify that two-factor authentication and recovery options are current.
5. Future AI sessions may help inspect repository state and prepare reviewed changes through the authorized GitHub integration; they must not ask for or store credentials.

### Q1 — Private administration reminder
**Status:** OPEN · **Priority:** time-sensitive when activated

A personal health-insurance-card / proof-of-coverage administrative task needs to be resolved before a scheduled appointment. The insurer, exact appointment date, and other personal details intentionally remain outside this public repository. Keep the actionable details in a private calendar/task manager. A future assistant should ask whether the task is still open before treating it as pending.

### Q2 — Java Blackbox Reconstruction Lab
**Status:** OPEN · **Priority:** high learning value

Build a didactic Java exercise in which a hidden arithmetic transformation maps input numbers to output numbers. A simple initial model is an affine transformation:

`y = a*x + b`

The learner (human or language model) receives input/output pairs and reconstructs the unknown operation sequence or equivalent intermediate code.

Suggested progression:
1. Start with integer `a` and `b`, positive inputs, and exact arithmetic.
2. Generate several input/output pairs; reserve unseen inputs for validation.
3. Ask the solver to infer `a` and `b`, show the derivation, and produce equivalent Java code.
4. Increase difficulty: operation order, multiple stages, negative values, overflow, integer division, modular arithmetic, and ambiguous transformations.
5. Score correctness, minimality, explanation quality, uncertainty handling, and generalization to held-out cases.
6. Compare LLM answers with a deterministic solver and tests; do not assume any model is infallible.

Teaching goal: turn pattern recognition into an explicit, explainable, testable method. Store generated datasets and large result tables as files (CSV/JSON), not huge chat dumps.

### Q3 — LUMINI Numbers / Prime Mapping
**Status:** OPEN · **Priority:** research exploration

Recover the authoritative LUMINI definition, number base, mapping rules, existing tables, and previous hypotheses from repository history and project documents before calculating anything.

Work plan:
1. Locate and cite the current definition and historical source files.
2. Specify the number base and mapping as executable functions with examples and edge cases.
3. Generate complete tables programmatically (Java or Python) and stream results to CSV/JSON; avoid relying on an IDE or chat window to print a huge table.
4. Analyze prime incidence, residue classes, frequency distributions, and possible biases against suitable baselines.
5. Record exact ranges, code version, seed (if any), and checksums so results can be reproduced.
6. Separate observed numerical regularities from conjectures about deeper meaning.

Open question: what, if anything, does the LUMINI mapping reveal about prime numbers beyond patterns expected from the chosen base and mapping?

### Q4 — Sextel Electron-Mass Model
**Status:** OPEN · **Priority:** research exploration

Investigate the proposed quotient of neutron mass by the proposed “Sextel electron mass,” its integer part, divisibility by 8 and 27, and the associated remainders.

Required safeguards:
1. First recover the exact definition and numerical value of “Sextel electron mass” from the user's source material. Do not invent or silently reinterpret it.
2. Record authoritative physical constants, units, source, and precision for neutron and electron masses.
3. Calculate using high-precision decimal or rational arithmetic; report the unrounded quotient, floor, fractional part, and remainder under a clearly defined integer scaling.
4. Test divisibility by 8 and 27, and compare the results with nearby integers and appropriate null/baseline models.
5. Explain the difference between mathematical floor, truncation toward zero, and Python's `//` semantics (especially for negative values).
6. Test any proposed factor-of-two relation between remainders explicitly; do not infer it from rounded display values.
7. Treat proposed 3D, cube-power, noble-gas, collective-consciousness, and fractal analogies as **HYPOTHESES**, not established physics. Seek independent derivations and falsifiable predictions.

Success criterion: a reproducible notebook or program, a concise report, and a clear statement of what the calculations do and do not support.


### Q5 — Gravity: Adaptive Time & Pairwise Convergence
**Status:** OPEN · **Priority:** high research value, non-urgent · **Mode:** EXPLORATORY

Research two distinct mechanisms without conflating them:

1. **Adaptive Newton integration:** preserve a convenient outer game-loop cadence while using smaller internal steps near close encounters or rapid acceleration changes. Compare fixed-step Euler, velocity-Verlet/leapfrog, and adaptive substepping against analytic Kepler cases or a validated high-accuracy reference.
2. **Pairwise monotone convergence:** test an optional, explicitly non-Newtonian operator that makes a selected two-body pair closer after each outer update. A monotone-distance rule is not implied by Newtonian attraction: elliptic and hyperbolic trajectories can recede after periapsis. Treat convergence as a separate damping/projection/game rule and measure its effects on energy, momentum, angular momentum, and centre of mass.

Existing starting point: `GravitySim15082026.txt`, including `KombiSchritt()`, `GravityGemini(int)`, `Gravity(int)`, and `MasseKugel.updatePosition(double)`. The source audit notes fixed `updatePosition(1.0)`, component-wise acceleration clipping in `GravityGemini`, and random/order-dependent pair updates in `Gravity`. Verify current implementations before changing them.

Detailed specification: [Gravity Quest GQ-01 — Adaptive Time & Pairwise Convergence](../research/GRAVITY_QUEST_ADAPTIVE_TIME_PAIRWISE_CONVERGENCE_2026-11-30.md).

Priority rule: this is not an urgent daily task. Keep personal balance and time-sensitive real-life tasks first. Offer at most one small voluntary research step per week, rotating it with Java Blackbox, LUMINI, and Sextel rather than presenting all tracks at once.

## Reminder and motivation protocol for future AI sessions

At the start of a relevant Matrixgame session:
1. Read this hub and the latest project savepoint.
2. Inspect current GitHub issues, pull requests, branches, and CI before claiming a task is complete or pending.
3. Ask whether time-sensitive private admin tasks are already resolved; do not expose their details in public project files.
4. Offer at most one small, concrete next step unless the user asks for a larger work session.
5. For research quests, retrieve original definitions and prior work before restarting calculations.
6. Record progress as dated, evidence-backed updates. Do not create duplicate reminders or duplicate project files unnecessarily.
7. Never claim to have scheduled a reminder unless an automation was actually created and confirmed.

Suggested check-in:
- What changed since the last savepoint?
- Which task is still relevant?
- What is the smallest useful next action?
- What evidence will show that it worked?
- Is the user choosing this voluntarily, with sufficient energy and time?

## Re-entry prompt

> Continue the Matrixgame / Collective AI Game from this Memory & Quest Hub and the latest project savepoint. First inspect the actual GitHub state (open PRs, CI, branches, and relevant files). Preserve stable tested behavior. Ask whether the private administration task is resolved without publishing personal details. Then select one small voluntary next step. For Java Blackbox, recover the exact previous specification if available. For LUMINI and Sextel, locate the original definitions before computing. Label facts, models, hypotheses, and unknowns explicitly. Never store credentials or private health/financial information in this public repository.

## Change log

- 2026-11-30: Initial hub created from the user's four research quests, GitHub account-access goal, and continuity requirements. Personal administrative details were deliberately minimized because this repository is public.
