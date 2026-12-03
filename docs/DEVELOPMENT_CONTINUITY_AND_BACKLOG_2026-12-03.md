# Development Continuity and Backlog Regeneration — 2026-12-03

**Status:** living planning artifact; reviewed against repository PRs and open issues on 2026-12-03.  
**Purpose:** keep the Matrixgame development sequence coherent, prevent duplicate foundations, and turn the next useful step into a testable task.

## 1. Current dependency stack

The current foundation is a deliberately stacked sequence. The PRs are drafts and must be reviewed and integrated in dependency order; a successful CI run on a later stack does not itself merge or approve its parents.

| Order | PR | Module / outcome | Dependency |
|---:|---:|---|---|
| 1 | #168 | Infinity Canvas variable-driven axis mapping | Tactical grid planner branch |
| 2 | #169 | Reusable Matrixgame module contract | #168 |
| 3 | #170 | Newtonian dynamics core | #169 |
| 4 | #171 | Newtonian gravity and Earth reference validation | #170 |
| 5 | #172 | Formula registry and validation contract | #171 |
| 6 | #173 | Safe math expression engine | #172 |
| 7 | #174 | Deterministic causal state engine | #173 |
| 8 | #175 | Causal graph adapter and Axis Mapping bridge | #174 |

**Integration rule:** review and merge from the oldest dependency upward. Do not merge a child while its parent remains unintegrated. Do not start a parallel competing implementation of axis mapping, formula parsing, SI dimensions, or causal trace generation.

## 2. Validation state

- PR #174's Formula Contract Validation completed with 79/79 tests passing, and its research-artifact and Infinity Canvas workflows passed.
- PR #175 initially exposed a missing event-ID set in the adapter. The CI failure was inspected, the implementation corrected, and the complete workflow rerun.
- PR #175 now passes the full Infinity Canvas suite: **88/88 tests**, plus research artifact validation and the Infinity Canvas MVP workflow.
- The graph adapter remains a tested prototype; Canvas UI trace import is still tracked separately as issue #176.
- A green test suite validates tested software behavior, not the empirical truth of a simulation's assumptions or its real-world causal interpretation.

## 3. Next integration task

Issue #176 — **Import causal traces and inspect time-indexed causal graphs** — is implemented in draft PR #177 and passes 94/94 Node 22 tests plus browser entrypoint syntax and Canvas MVP CI. It remains unmerged and stacked on PR #175.

The next reusable UI modules are tracked separately: issue #178 (runtime keyboard/mouse action mapping) followed by issue #179 (contextual help and mission panel). The help panel must consume the action registry rather than maintain a duplicate shortcut list.

Acceptance target:
1. Import a local `matrixgame.causal-events.v1` JSON trace.
2. Validate and transform it through `buildCausalGraph`.
3. Render a separate, read-only causal graph layer.
4. Reuse Axis Mapping for selectable X/Y variables.
5. Filter by tick/time and inspect event/rule provenance.
6. Keep the existing freeform Canvas, WorldSnapshot grid, route preview, and canonical simulation state unchanged.
7. Reject invalid imports atomically and explain why.

This issue intentionally follows PR #175. It is not a request to rebuild the Canvas renderer.

## 4. Existing work to regenerate, not duplicate

Repository search also surfaced ongoing work for:
- Java simulation snapshots → LUMINI → Infinity Canvas bridge;
- read-only BoulderDash grid rendering and tactical route previews;
- BoulderDash editor and level persistence;
- IDE-first AI pair programming and Java workflow;
- perception matrices, structured algorithm proposals, and multi-agent evaluation;
- public onboarding, accessibility, and collaboration architecture.

Regeneration rule: first check whether an existing issue, branch, PR, or module already covers a task. Update or connect that artifact rather than opening a near-duplicate. Keep old experimental branches as provenance until their status is understood.

## 5. Recommended sequence after #176

**A. Complete the data-to-view path**
- Import trace → validate → graph → axis projection → inspect node/edge → export a reproducible view configuration.

**B. Connect a real local simulation**
- Use a small Java/Eclipse simulation to export a versioned WorldSnapshot or causal trace.
- Keep the adapter explicit; do not make the Canvas depend directly on Java internals.
- Verify tick, units, model version, provenance, and stable IDs.

**C. Prove cross-domain reuse**
- Newtonian example: position, velocity, acceleration.
- MYCELIUM example: water, soil, biodiversity and fungal activity; distinguish model assumptions from measured field data.
- ASTERION / Second Earth: fictional scenario variables, explicitly labelled FICTION or MODEL.

**D. Add agent interaction only after observation is trustworthy**
- Agents first read snapshots and explain or propose.
- Host validates proposals and preconditions.
- Accepted actions become versioned events; the Canvas never writes canonical simulation state directly.

## 6. Architecture rules that should remain stable

- One canonical simulation state → one versioned snapshot/trace → multiple views.
- Simulation core, schemas, adapters, Canvas rendering and game/quest rules remain separate.
- Deterministic stepping, stable IDs, bounded inputs, immutable snapshots, reproducible tests.
- Axis coordinates are view coordinates; physical quantities retain explicit units.
- Causal graph edges represent declared computational dependencies, not automatically proven real-world causes.
- Empirical data, model assumptions, hypotheses and fiction remain visibly distinct.
- Add modules only when they have a narrow contract, tests, documentation, a manifest and a clear reuse case.

## 7. Backlog hygiene loop

At each development checkpoint:
1. Read open PRs and their base/head relationships.
2. Identify the oldest dependency blocker.
3. Search existing issues before creating new work.
4. Select one task with measurable acceptance criteria.
5. Implement the smallest additive slice.
6. Run targeted tests and the full relevant CI suite.
7. Update the manifest, docs index, PR status and this continuity artifact.
8. Leave unrelated tasks parked rather than mixing them into the current PR.

**Guiding metric:** reusable, verified capability delivered per unit of complexity—not number of files, modules, agents, or speculative features.
