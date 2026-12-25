# Matrixgame Development Orchestration & Continuity

**Living document · Version 1.0 · Updated 2026-12-19**  
**Purpose:** durable hand-off and execution map for human contributors and AI coding agents working on Matrixgame, Collective AI Games, Infinity Canvas and reusable simulation modules.

This file is the repository's operational source of truth for the next development sequence. It is not a claim that planned modules are implemented. Always verify current GitHub issue, PR and CI state before acting.

## 1. Session-start protocol — read this first

At the beginning of every new AI-assisted development session:

1. Read this document from top to bottom.
2. Read [AI Reading Guide](AI_READING_GUIDE.md), [Start Here](../00_START_HERE.md), [README](../README.md), and [Documentation Index](INDEX.md).
3. Inspect the live status and latest comments of every linked issue and pull request below. Do not trust this document's dated status snapshot as current.
4. Inspect the exact PR base/head branches, changed files, review comments, dependency chain and latest CI runs. Fetch relevant source files before editing.
5. Check whether a parent PR has merged. If it has, rebase or recreate the next branch from the new integrated base rather than blindly continuing a stale stack.
6. Select the highest-priority task that is unblocked, sufficiently specified and safe to complete without a new user decision.
7. Make one small, additive, reviewable change. Run the narrow tests, then the full relevant suite and CI. Update code, tests, module manifest, docs, index, issue and this continuity file as appropriate.
8. Report what changed, what was tested, what remains unverified, the next task and any decision needed from the user.

**Important:** this repository document preserves project memory between sessions, but it does not cause an AI agent to run continuously or in the background. Continue only when a new session or explicitly configured automation runs. Never claim background progress that did not occur.

## 2. Mission and engineering principles

Build a reusable, modular simulation and learning framework that can be shared across Infinity Canvas, ASTERION, Boulder Dash, MYCELIUM, Second Earth and future worlds.

- **Additive first:** preserve working behavior; avoid broad rewrites.
- **Reusable by contract:** engine-agnostic logical APIs, versioned schemas, module manifests, explicit inputs/outputs and capability boundaries.
- **Small vertical slices:** code + tests + runnable example + docs, not speculative architecture alone.
- **Deterministic where possible:** explicit time step, tick, seed, units, numerical method and provenance.
- **Scientific humility:** distinguish measured facts, source observations, model assumptions, hypotheses and fiction. A simulated causal edge is a computational dependency, not proof of real-world causation.
- **Read-only views by default:** visualization and inspectors do not silently mutate canonical simulation state.
- **Safe and accessible:** no arbitrary code execution, hidden network activity, hidden telemetry, unsolicited contact, or coercive/addictive gamification. Keyboard access and clear user feedback are first-class.
- **Human review gates:** do not merge stacked PRs, change public-facing policy, deploy, publish, or perform destructive actions without explicit approval.

## 3. Priority and sequencing rules

Use this order when selecting work:

1. **P0 — unblock and integrate the current foundation:** review the actual PR ancestry and merge/rebase in topological order only after checks pass and human review is available.
2. **P1 — complete the current Infinity Canvas causal-graph vertical slice:** validate the existing implementation in a browser, fix verified defects, and integrate after dependencies.
3. **P2 — reusable Input Action Map:** implement logical actions independent of physical keys and mouse bindings.
4. **P3 — Contextual Help & Mission Panel:** derive shortcuts from the live action registry; never duplicate shortcut tables.
5. **P4 — cross-world reuse:** integrate the same modules into ASTERION, Boulder Dash, MYCELIUM and Second Earth through adapters, not copied implementations.
6. **P5 — broader simulation and learning systems:** extend only when the smaller modules have tests, examples and stable contracts.

Within a priority, prefer work with high reuse, low risk, clear acceptance criteria and an executable test. Do not create a new module if an existing module can be extended cleanly.

## 4. Current tracked work — verify live before execution

### Foundation and causal graph

| Priority | Item | Current recorded status | Dependency / next action |
|---|---|---|---|
| P0 | [PR #168 — Axis Mapping](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/168) | Open draft; tests were not run according to its PR body | Inspect parent tactical-grid branch and run CI; verify integration contract |
| P0 | [PR #174 — Causal State Engine](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/174) | Open draft; reported CI pass: 79/79 | Inspect PR #173/#172 ancestry and integrate in exact dependency order |
| P0 | [PR #175 — Causal Graph Adapter](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/175) | Open draft; reported CI pass: 88/88 | Depends on #174 and Axis Mapping; verify branch ancestry before integration |
| P1 | [Issue #176 — Canvas causal trace import](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/176) | Implementation in [draft PR #177](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/177) | Browser smoke test; then integrate only after #175 and required ancestry |
| P1 | [PR #177 — Causal Graph Canvas View](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/177) | Open draft; reported Node 22 CI 94/94, syntax check and Canvas MVP workflow pass | Manual browser test still outstanding; preserve read-only overlay boundary |

The PRs are stacked across several feature branches. **Do not assume the numeric PR order alone is the merge order.** Read each PR's base/head and parent dependency before changing branches. If any parent is not ready, work on independent docs/tests/fixtures rather than attempting an unsafe merge.

### Next reusable UI modules

| Priority | Item | Planned outcome | Dependency |
|---|---|---|---|
| P2 | [Issue #178 — Input Action Map](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/178) | Runtime keyboard/mouse rebinding, contexts, conflict detection, profile schema, tests | After causal Canvas integration #177 |
| P3 | [Issue #179 — Contextual Help](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/179) | Runtime help, current bindings, mission and selected-object descriptions, accessibility | After #178; consume the same action registry |

The issues document intended sequencing. Where the GitHub connector cannot set native issue-blocking relationships, keep these links and dependency statements explicit; do not claim a native blocked-by relationship exists unless verified in GitHub.

## 5. Definition of done for every reusable module

A module is ready for review only when all applicable items are complete:

- [ ] Stable module ID, semantic version and concise purpose.
- [ ] Versioned input/output schemas with explicit units and null/unknown semantics.
- [ ] Small public API independent of a particular game where practical.
- [ ] Deterministic behavior or documented sources of nondeterminism.
- [ ] Input validation, bounded resource use and atomic failure behavior.
- [ ] Explicit permissions and state-mutation boundaries.
- [ ] Unit and integration tests, including edge cases and immutability.
- [ ] One small runnable example or fixture.
- [ ] Module manifest and focused documentation.
- [ ] README and documentation index updated.
- [ ] CI path filters include source, tests, schemas, docs and manifest.
- [ ] Accessibility and keyboard operation considered for user-facing UI.
- [ ] Evidence labels and known limitations stated.
- [ ] PR body records tests, dependencies and manual checks still pending.

A green CI run does not replace browser testing, scientific validation, peer review or user acceptance.

## 6. Reusable Input Action Map — design guardrails

- Physical inputs map to stable logical action IDs; game logic consumes action IDs only.
- Contexts (Canvas navigation, object editing, simulation, modal/help) define priority and consumption.
- Detect duplicate bindings and warn about browser/OS-reserved shortcuts before applying.
- Escape cancels capture; focus loss releases held actions and safely ends capture.
- Import validates the complete profile before replacing active bindings.
- Keep default mappings backward-compatible; gamepad is a future extension point.
- The module must not capture keys globally or execute arbitrary commands.

## 7. Contextual Help — design guardrails

- Generate shortcut lists from the active action registry, never from a second hard-coded list.
- Generate mission/object information from versioned descriptors.
- Help UI is descriptive and read-only; keyboard focus inside the panel must not trigger gameplay.
- Provide keyboard navigation, focus management, screen-reader labels and localization-ready keys.
- Missing metadata falls back to a safe generic explanation.

## 8. Autonomous execution policy and communication gates

An AI contributor may autonomously:
- inspect repository files, issues, PRs and CI;
- choose the highest-priority unblocked, well-specified task;
- edit code, tests, examples, schemas, manifests and documentation on a feature branch;
- run tests and CI, fix regressions, and open/update a draft PR;
- refresh this roadmap and leave a concise issue/PR progress comment.

An AI contributor must pause and ask for human input before:
- merging PRs or changing protected/default branches;
- changing architecture contracts that affect multiple existing games without compatibility tests;
- deleting or rewriting user work, historical source material, or data;
- adding dependencies with license/security implications;
- making external posts, contacting people, publishing personal information, or enabling multiplayer/network access;
- interpreting ambiguous scientific or medical claims as fact;
- making a product decision that materially changes the user's stated goals.

If a task is blocked, do not wait indefinitely: choose the next independent task of equal or lower priority and document the blocker.

## 9. Progress log

### 2026-12-03 — continuity plan established

- Added this durable orchestration document and made it a primary entry point for future AI-assisted sessions.
- Recorded the current PR stack #168, #174, #175, #177 and the next UI issues #178/#179.
- Established session-start protocol, priority policy, definition of done, safety boundaries and communication gates.
- Web research confirmed that GitHub supports issue dependencies and recommends smaller reviewable work, clear blockers and a single source of truth. This repository plan follows those principles; live native dependency links must still be checked in GitHub.
- Next recommended action: inspect and browser-test PR #177 while resolving the actual dependency ancestry of #168/#174/#175; then continue to #178.

### Update template

For each later session append:
- Date and completed issue/PR:
- Files/modules changed:
- Tests and exact results:
- CI run links/status:
- Remaining limitations:
- New risks or contradictions:
- Next highest-priority unblocked task:
- User decision needed (if any):


### 2026-12-18 — Matrixgame × Geodesic Observer world-model savepoint

- Added [Parallel World-Model and Knowledge-Evolution Savepoint](MATRIXGAME_GEODESIC_PARALLEL_WORLD_MODEL_AND_KNOWLEDGE_EVOLUTION_SAVEPOINT_2026-12-18.md) and indexed it.
- Created master quest [#272 — Genesis → Geometry → Dynamics → Matter](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/272), linked to the existing Gravity Lab #269, Strategy Lab #270 and Formal Methods Bridge #271. These are linked workstreams, not separate repositories or a replacement for the existing priority stack.
- Compared the historical 481-kB Matrixgame formula collection with the public Geodesic Observer v0.9.1 architecture and the visible WhatsApp outgoing message. No Aaron reply or agreement was inferred from the visible WhatsApp preview.
- Clarified key research boundaries: 2d lattice neighbours are not entropy; Pythagoras follows from Euclidean inner-product assumptions and does not select 3D; isotropic d-dimensional Gauss flux yields radial field scaling 1/r^(d-1); Newtonian dynamics and Geodesic Observer relativistic/spin-2 models remain distinct until an explicit bridge is proven.
- Next scientific slice: select one exact d-dimensional geometry / Gauss-law / orbital-stability statement, align its assumptions in Lean and Java/Python, and record independent reproducibility. Do not start a parallel gravity solver or a second knowledge/compiler schema.
- The existing P0/P1 PR ancestry and browser smoke-test priorities in Sections 3–4 remain in force; verify live PR status before coding.


### 2026-12-19 — Research Inbox → Quest Router and YouTube signal batch

- Captured the accessible 19 Dec browser batch in [research/inbox/2026-12-19-youtube-signal-batch.md](../research/inbox/2026-12-19-youtube-signal-batch.md); source summaries distinguish transcripts, metadata-only access, fiction, source reports and independent corroboration.
- Added [Research Inbox → Quest Router](RESEARCH_INBOX_AND_QUEST_ROUTER.md) and [Research Signal JSON Schema](../matrixgame-protocol/research-signal.schema.json). A new source is routed to ACTIVE_QUEST, BACKLOG, WATCHLIST or ARCHIVE; curiosity alone never creates a new project.
- Created [Issue #273 — Research Signals → Evidence-aware Quest Router](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/273). This is a non-blocking process/documentation improvement, not a new active implementation stream.
- Linked the process in the documentation index. Existing P0/P1 priority sequence remains unchanged; do not interrupt the current PR ancestry/browser verification work for this batch.
- Key cross-domain synthesis: dynamic systems can be compared through state → input/observation → transformation → feedback → adaptation → evidence → governance, but biological, AI, social, urban and physical mechanisms must not be conflated.
- Next step only after a stable P0/P1 checkpoint: validate one sample ResearchSignal JSON record and add a compact fixture; then route one signal to an existing quest.
- The current video analysis used accessible public transcripts/descriptions where available; the WELT Space cosmology page was unavailable/metadata-inconsistent and remains title-only. Some open tabs and private conversation pages were not fully accessible.


### 2026-12-19 — User-authorized isolated Farm Patch reference slice

- The user explicitly requested the first reproducible regenerative-farm simulation. To avoid disturbing the existing P0/P1 stack, the work is isolated on `feature/evolution-lab-farm-patch-v0-1-2026-12-19`; no parent PR branch, default-branch file or merge state was changed.
- Added a one-season, one-patch model in Python and a matching Java 11 implementation. Both consume the same synthetic CSV scenario with three management plans.
- The model reports root-zone water, mineral N, available P, soil organic carbon, runoff, drainage, ET, biomass/harvest/residues, nutrient uptake/leaching and four balance residuals.
- Added Python edge/balance tests, an executable dependency-free Java check runner, Java reference output, Python output, and a RunManifest JSON file.
- Local validation: `python -m pytest -q` on the isolated prototype reported **9 passed**; Java sources compiled with `javac --release 11`; the Java runner checked all three scenario rows and all four balance residuals; Python and Java outputs matched to the test tolerance.
- Scientific boundary: every input coefficient is labelled synthetic and uncalibrated. Harvest is dry biomass, not grain yield. Biological N fixation is represented as an explicit net-input proxy; leaching and decomposition are simplified. Zero mass-balance residuals establish bookkeeping consistency only, not predictive validity.
- The existing PR chain #168–#177 remains open and untouched; the manual Infinity Canvas smoke test is still outstanding. This prototype is not yet integrated with Causal State Engine, WorldSnapshot or Infinity Canvas.
- Next evidence step: replace the synthetic inputs with a sourced local weather series and a documented soil profile, then introduce within-season time steps and sensitivity/uncertainty analysis before adding Canvas presentation.


- Opened draft [PR #275 — Reproducible Farm Patch v0.1](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/275), 14 changed files. Live metadata confirms it is open/draft and mergeable against main; no Actions run or combined status was returned at the time of this check. Do not merge until review, CI policy and the existing P0/P1 sequencing are deliberately reconciled.


### 2026-12-19 — Evidence-to-Simulation and Input–Operation–Output contract

- Extended the isolated Farm Patch branch with an ERA5 daily snapshot for Darmstadt and Frankfurt, a source registry, metadata manifest and validated weather normalizer. The committed values are gridded reanalysis, not direct DWD station observations; the DWD station ZIP payload remains pending ingestion.
- Added [Input–Operation–Output Architecture v0.1](INPUT_OPERATION_OUTPUT_ARCHITECTURE_V01_2026-12-19.md), the JSON Schema `matrixgame-protocol/iop-run.schema.json`, an example run and tested Python primitives in `matrixgame_science/iop.py`.
- The IOO input vector keeps environmental, satellite, field, knowledge, human-report and user-feedback streams distinct. Unit, time, spatial support, provenance, privacy and rights metadata are first-class fields.
- The operation layer has explicit quality gates, alignment, fusion, model/evaluation and decision stages. Pareto review supports mixed maximize/minimize objectives and constraints but does not choose a winner automatically.
- Outcome evaluation has bias, MAE and RMSE helpers. Operation updates remain versioned proposals that must pass benchmarks and human review; no silent self-modification or hidden telemetry is introduced.
- The user framing of external data as an extension of natural perception is preserved as the design impulse. Human perception and preferences are useful inputs but do not become sensor facts.
- The existing P0/P1 PR ancestry and manual Infinity Canvas smoke-test priorities remain unchanged. The IOO contract is additive and isolated in PR #275; it is not yet a deployed service or integrated Canvas UI.
- CI on the latest implementation head must pass before this slice is reported as tested. Continue first with DWD daily observations versus ERA5, then one measured soil profile and one scoped satellite layer.


### 2026-12-19 — Satellite catalogue input and IOO perception extension

- Added `matrixgame_science/satellite_catalog.py` and focused tests to query the allow-listed Copernicus Data Space STAC v1 catalogue, validate Sentinel-2 L2A metadata, retain acquisition time/cloud percentage/product URL and validate pagination links.
- Captured a Darmstadt test-area scene index: 56 Sentinel-2 L2A catalogue records for 1 Apr–30 Sep 2025, 14 with tile-level cloud cover <=20%; verified one scene's red/NIR 10-metre bands and 20-metre SCL metadata. No raster pixels or NDVI values were ingested.
- Registered NASA SMAP L3 daily surface-soil-moisture retrievals and SMAP L4 surface/root-zone analysis as different evidence classes; neither is yet ingested. L4 is a data-assimilation/model product, not a direct observation.
- Updated the IOO example with a satellite catalogue signal while retaining the calibration gate as blocked. External observations, model estimates, simulations, human reports and user feedback remain separate signal types.
- CI discovered two integration defects after the first IOO/satellite pass: the Python sparse checkout omitted `matrixgame-protocol/`, and one test expected the wrong allow-list error wording. These were corrected; rerun the complete Python Actions suite on the current head before reporting validation complete.
- The Sentinel fetch script's output newline handling was corrected. Its catalogue refresh is metadata-only; image-band access remains OIDC-authenticated and is a later task.
- Next: confirm green CI, then ingest DWD historical station observations and one appropriately located measured HLNUG/LUCAS soil profile; after that, retrieve one Sentinel raster with authorized access, apply SCL masks and derive field-polygon reflectance/NDVI.
