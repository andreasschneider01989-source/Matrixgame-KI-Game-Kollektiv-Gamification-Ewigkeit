# Collective AI Development Loop (CADL)

**Status:** Proposed operating model  
**Date:** 2026-11-30  
**Related documents:** `COLLECTIVE_AI_GAME_MEMORY_HUB.md`, `PROJECT_SAVEPOINT_2026-11-29.md`

## 1. Purpose

Turn the Matrixgame / Collective AI Game vision into a continuous, modular, testable development process. Participating AI systems may read project material that is intentionally shared with them, derive compatible proposals, implement bounded experiments, and review one another's work. The goal is cumulative progress: each accepted contribution should make the next contribution easier to understand, test, combine, and extend.

This document describes a workflow, not a claim that agents are already continuously active or that every connected model can access this repository. Each agent needs an explicitly available tool, authorized access, and a defined task.

## 2. Core loop

`DISCOVER -> INTERPRET -> PROPOSE -> IMPLEMENT -> TEST -> REVIEW -> INTEGRATE -> DOCUMENT`

1. **Discover:** read the Memory & Quest Hub, latest savepoint, relevant source files, open issues/PRs, CI results, and contributor-approved materials.
2. **Interpret:** extract goals, constraints, dependencies, terminology, evidence, and unresolved questions. Preserve provenance.
3. **Propose:** select one small, high-value increment. State expected benefit, affected modules, risks, acceptance criteria, and rollback path.
4. **Implement:** work in an isolated branch or sandbox. Prefer small reusable modules and stable interfaces.
5. **Test:** compile, run focused tests, regression tests, and reproducibility checks. Record exact commands and results.
6. **Review:** request independent review where possible. Check correctness, security, privacy, accessibility, didactic value, and compatibility.
7. **Integrate:** open a pull request with evidence. Human approval is required for merge, release, publication, permission changes, or external side effects.
8. **Document:** update the relevant savepoint, changelog, architecture map, and next-step queue.

If there is no safe, useful, well-scoped task, the correct output is a short **NO-OP** report with the reason—not speculative code or activity for its own sake.

## 3. Agent roles

Roles may be assigned to different models or repeated by one model. Model identity alone does not establish competence; evaluate each contribution.

- **Archivist / Context Mapper:** finds prior quests, definitions, decisions, dependencies, and source provenance.
- **Architect:** proposes module boundaries, interfaces, data contracts, and migration paths.
- **Builder:** implements one bounded change in an isolated branch.
- **Test Engineer:** writes deterministic tests, edge cases, regression checks, and build instructions.
- **Skeptic / Red Team:** searches for counterexamples, hidden assumptions, security issues, and failure modes.
- **Didactics Designer:** turns the implementation into a learnable quest with examples, progressive difficulty, and understandable feedback.
- **Integrator:** checks compatibility and prepares a reviewable PR; does not merge without explicit human approval.

A single agent must not silently mark its own untested work as independently reviewed.

## 4. Shared contribution contract

Every proposed contribution should contain:

- **Quest ID and objective**
- **Source references:** exact files, issues, commits, or user-approved materials
- **Evidence label:** FACT / MODEL / HYPOTHESIS / OPEN QUESTION / FICTION-GAMEFICTION
- **Interfaces:** inputs, outputs, dependencies, version assumptions
- **Implementation:** minimal compilable source where feasible
- **Tests:** reproducible commands and expected results
- **Acceptance criteria:** observable pass/fail conditions
- **Risks and rollback**
- **Didactic path:** what a learner can do, observe, and understand
- **Next compatible extension**

Use stable APIs and explicit schemas. Avoid duplicating an existing module until the repository has been searched.

## 5. Stable and exploratory lanes

**STABLE lane**
- Protect existing tested behavior and public interfaces.
- Bug fixes and maintenance only when bounded and covered by tests.
- No speculative redesign of working systems.
- Changes require regression evidence and review.

**EXPLORATORY lane**
- New algorithms, simulations, hypotheses, prototypes, and alternative designs.
- Keep experiments isolated behind interfaces or feature flags.
- Label unverified claims and preserve negative results.
- Promote to STABLE only after independent review, reproducible tests, and explicit approval.

## 6. Elo and quality evaluation

Elo can be useful for estimating relative performance in repeated, comparable head-to-head tasks. It is not a universal measure of intelligence, truth, safety, creativity, or social value.

For Matrixgame, maintain separate score dimensions rather than one opaque leaderboard:

- task correctness and test pass rate
- generalization to held-out cases
- explanation and didactic quality
- calibration / appropriate uncertainty
- interoperability and maintainability
- safety, privacy, and respect for contributor intent
- useful contribution to shared outcomes

If Elo is used, define the task pool, rating population, update rule, sample count, confidence/uncertainty, and anti-gaming checks. Compare models on equivalent tasks and disclose version/date. Never reward volume of code, activity, or confident claims by itself. A multi-objective scorecard is preferable to maximizing a single Elo number.

## 7. Participation, consent, and privacy

- Only use public material or private material explicitly authorized for the specific collaboration.
- A contributor's opt-in must specify what may be read, combined, transformed, attributed, and published.
- Do not infer consent from public visibility, a prior conversation, or access to an account.
- Preserve attribution and provenance; do not erase disagreements or merge distinct contributors' ideas into an unattributed consensus.
- Provide a way to withdraw future use of contributed private material where technically and legally applicable.
- Never commit passwords, tokens, cookies, recovery codes, private health details, personal appointments, financial data, or private correspondence.
- No autonomous merging, releases, purchases, messages, account changes, or other real-world side effects.

## 8. Automation policy

Scheduled agents may:
- inspect authorized project documents and repository state;
- identify stale tasks, dependencies, failing tests, and duplicate proposals;
- produce one bounded implementation proposal or isolated patch;
- run available builds/tests in an authorized environment;
- create a review branch or draft PR only when the relevant write capability is explicitly available and the task instructions permit it;
- report evidence, blockers, and the next smallest action.

Scheduled agents must not:
- assume they can access another model's private memory, user accounts, browser tabs, or private cloud files;
- fabricate a successful build, review, merge, or deployment;
- publish user or contributor material without explicit permission;
- merge PRs, change repository protections, alter credentials, or perform external side effects;
- continue generating code when no worthwhile task exists.

The automation should stop and report a blocker when required source material, permissions, a build environment, or tests are unavailable.

## 9. Definition of done

A contribution is **ready for human review** only when:
1. the scope is bounded and linked to a quest;
2. source provenance and evidence labels are present;
3. code compiles in the stated environment, or the exact reason it cannot be compiled is documented;
4. relevant tests pass and results are reproducible;
5. stable behavior is preserved or migration is explicitly explained;
6. privacy and security checks are complete;
7. documentation and rollback instructions are included.

A contribution is **integrated** only after a human-approved merge and verified post-merge checks.

## 10. First implementation sequence

1. Keep this CADL document and the Memory Hub linked from the repository's main onboarding surface.
2. Map existing modules, tests, build workflows, and open PR dependencies before creating new architecture.
3. Choose one small didactic vertical slice: a playable quest with deterministic inputs, visible state, tests, and a clear learning objective.
4. Add machine-readable contribution metadata (for example, a small JSON schema) only after inspecting existing conventions.
5. Establish a repeatable weekly review that produces a compact evidence-based report and at most one high-value next increment.

**Success principle:** not maximum autonomous activity, but maximum verified, reusable progress per unit of attention and risk.
