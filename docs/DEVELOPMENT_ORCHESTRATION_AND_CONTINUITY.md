# Matrixgame Development Orchestration & Continuity

**Living document · Version 1.0 · Updated 2026-12-03**  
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


### 2026-12-30 — Aristotle-to-Stringtheory playlist and Matrixgame learning bridge

- Captured the user's public playlist [Von Aristoteles zur Stringtheorie](https://www.youtube.com/playlist?list=PLmDf0YliVUvGGAE-3CbIEoJM3DJHAaRzj) as a 143-video ordered metadata map at `research/learning-paths/2026-12-30-aristoteles-to-stringtheorie-playlist.json`.
- Retrieved German auto-generated transcripts for episodes 1, 2, 3 and 5 only. All other entries remain `NOT_RETRIEVED` in the inventory; titles/descriptions are not treated as spoken content.
- Added the German synthesis [research/learning-paths/2026-12-30-aristoteles-to-stringtheorie-learning-path.md](../research/learning-paths/2026-12-30-aristoteles-to-stringtheorie-learning-path.md) and ResearchSignal `RS-20261230-002` using the existing schema v1.0.0.
- Added a historical-to-model teaching route and Approximation Archaeologist micro-quest to the existing Physics A–Z Atlas. This is documentation/quest design, not new runtime functionality.
- Main insight: preserve the distinction between conclusion truth, derivation validity and empirical support. Add an optional Approximation Ledger / DerivationRecord proposal to existing Knowledge Node and LUMINI/Model IR relationships; do not create a second knowledge graph or compiler.
- Linked the work to existing Gravity Lab #269 and Formal Methods Bridge #271. No third gravity solver and no new project are created; current P0/P1 engineering priorities remain unchanged.
- Next small slice when priorities permit: reproduce the exact horizon approximation and its error bound, then connect a Kepler/Newton circular-orbit benchmark to the existing Gravity Lab reference path.
- Source transcripts were auto-generated German ASR. No full transcript text was copied into the repository.


### 2026-12-30 — Cross-domain learning bridge and source expansion

- The main playlist transcript coverage grew to seven retrieved texts: episodes 1, 2, 3 and 5 via timed German auto-generated ASR; episodes 7, 9 and 58 via public page Transcript sections without cue timestamps. The 143-video index retains 136 NOT_RETRIEVED entries.
- Added the cross-domain blueprint and open-tab source register under research/learning-paths; added ResearchSignal RS-20261230-003 under research/inbox.
- Cross-domain routes connect Boolean truth tables to PR #293 / Issue #178 / Q279; Newton/potential/stationary action to Issue #22 / #269 / #271; reference frames to PR #325; neural generalization and game training to PR #324 / #304 / #291; fusion balance to LUMINI / RunManifest.
- The blueprint does not create a second graph, compiler, quest manager or simulation runtime. The Learning Quests remain backlog design routed into existing Quest Hub/Physics A–Z/Knowledge Forge.
- Scientific precision: stationary action is δS=0, not universally a global minimum; classical action and quantum path integrals are related but not identical; vectors need matching frame/origin/epoch/units; artificial neurons are not biological neurons; plasma Q is not net grid electricity.
- External learning evidence is qualified: the 2026 classroom meta-analysis reports positive average effects for retrieval, spacing and interleaving with moderators; a 2026 game-cognition meta-analysis reports small associations, not a universal intelligence effect.
- ITER's 19.11.2026 update is project progress, not commercial electricity. The older fusion explainer is not used as current project status.
- Access boundary: other ChatGPT conversation tabs were blocked by browser security; the Chemistry Telekolleg returned no transcript; no private personal data was exported.
- No merge, new gravity solver or runtime engine. Current P0/P1 dependency chain and the Q279 shared-world sequence remain authoritative.


### 2026-12-30 — Transcript tranche 4/6/8/10 and reusable research matrix

- Extended the Aristotle-to-Stringtheory playlist transcript set from 7 to 11 retrieved texts out of 143; 132 remain NOT_RETRIEVED (not evidence of no captions).
- Added episode analysis for Galilei's inclined-plane measurement and derivative chain; Newton's central-force/area-law link and Rømer; stellar spectroscopy, Doppler and Wien; Coulomb, Lorentz force, Faraday induction and Maxwell.
- Added a machine-readable research matrix with 12 reusable concept tokens, assumptions, tests, source status and cross-domain routes.
- Added public-tab provenance for mathematics, psychology, action potential, immune system and hypothetical mind-uploading material; additional playlist/portal tabs that were visible but not audited remain TAB_LISTED_ONLY.
- Google Docs host access and ChatGPT conversation content remained blocked; no alternate route used and no private account tabs were inspected.
- Current output is documentation, structured data and quest design only. No new runtime or gravity solver. Keep P0/P1 and Issue #22/#269/#271 dependencies authoritative.


### 2026-12-30 — Transcript tranche 11/12/13/14: atom, spacetime, energy

- Extended playlist coverage from 11 to 15 retrieved transcript texts out of 143; 128 remain NOT_RETRIEVED.
- Added episode report for atomic models/radioactivity/Rutherford/Bohr; special relativity and Lorentz factor; muons, proper time and twin paradox; rest energy, total energy and relativistic momentum.
- Extended machine-readable research matrix to eight analyzed episodes (4,6,8,10–14) and 22 reusable tokens with explicit quest tests.
- Added ResearchSignal RS-20261230-005; new OpenStax references cover Bohr's model, time dilation, length contraction, Lorentz transformation, relativistic energy and momentum.
- Four new proposed quests remain backlog/design only: ATOMIC_MODEL_COURT, RELATIVITY_FRAME_LAB, MUON_SURVIVAL_CHALLENGE, ENERGY_MOMENTUM_LEDGER.
- No new runtime or engine. LUMINI scalar Model IR 0.1.0 does not yet execute Lorentz transforms or 4-vector/worldline operations; follow Issue #22 and existing P0/P1 priorities.


### 2026-12-30 — Transcript tranche 15/16/17/18: Minkowski spacetime and general relativity

- Extended playlist coverage from 15 to 19 retrieved transcript texts out of 143; 124 remain NOT_RETRIEVED.
- Added episode report for special-relativity clarification, Minkowski diagrams/worldlines/proper time, local equivalence principle/tidal effects and metric/tensor/Einstein field equation.
- Extended research matrix to 12 analyzed episodes (4,6,8,10–18) and 34 reusable tokens with four additional quest tests.
- Added ResearchSignal RS-20261230-006 and four independent GR references (Einstein Online/AEI, IOP, Cambridge, Max Planck repository).
- New quest proposals remain backlog/design only: FRAME_CHECK_COURT, MINKOWSKI_WORLDLINE_LAB, EQUIVALENCE_ELEVATOR, METRIC_TENSOR_WORKSHOP.
- Critical scientific guardrails: local equivalence only; tidal effects remain; (G_{\mu\nu}) is the Einstein tensor, (G_N) Newton's constant; metric (g_{\mu\nu}) defines intervals; Einstein field equation is a nonlinear PDE system.
- No new GR runtime, tensor engine or gravity solver. Keep Issue #22/#269/#271 and current P0/P1 priority/dependency contracts authoritative.


### 2026-12-30 — Transcript tranche 19/20/21/22: Schwarzschild tests and geodesics

- Extended playlist coverage from 19 to 23 retrieved transcript texts out of 143; 120 remain NOT_RETRIEVED.
- Added episode report for gravitational clock rates/Schwarzschild radius; Schwarzschild metric and horizon chart; gravitational redshift/Pound-Rebka versus Shapiro delay; and geodesic proper-time extremum.
- Extended matrix to 16 analyzed episodes (4,6,8,10–22) and 46 reusable tokens with four additional quest tests.
- Added ResearchSignal RS-20261230-007 and seven independent references (Cambridge Schwarzschild, Cambridge infalling observer, Stanford redshift, Harvard Pound-Rebka, APS Shapiro paper, MIT geodesics, David Tong proper-time functional).
- New quest designs remain backlog only: GR_CLOCK_NETWORK, SCHWARZSCHILD_GEOMETRY_LAB, GRAVITY_SIGNAL_OBSERVATORY and GEODESIC_PATH_COURT.
- Scientific guardrails: static Schwarzschild clock formula only for static observers outside horizon; infaller proper time finite; Schwarzschild-coordinate singularity is not curvature singularity; Pound-Rebka frequency and Shapiro time delay are distinct; geodesic proper-time maximum is local, not universally global.
- No new GR runtime, metric engine or solver. Follow Issue #22/#269/#271 and current P0/P1 contracts.


### 2026-12-30 — Transcript tranche 23/24/25/26: Planck, Huygens/Fermat and double slit

- Extended playlist coverage from 23 to 27 retrieved transcript texts out of 143; 116 remain NOT_RETRIEVED.
- Added report for model-regime commentary, Planck blackbody quantization and ultraviolet catastrophe, Fermat stationary optical path/Huygens wavefronts, and Young's double slit with quantum detection.
- Extended matrix to 20 analyzed episodes (4,6,8,10–26) and 60 reusable tokens with four additional quest tests.
- Added ResearchSignal RS-20261230-008 and six independent references: OpenStax blackbody, Huygens and Young double-slit; University of Tennessee Fermat principle; Waterloo IQC and Harvard single-photon interference.
- New quests remain backlog/design only: MODEL_REGIME_COURT, PLANCK_SPECTRUM_LAB, WAVEFRONT_FERMAT_LAB, DOUBLE_SLIT_QUANTUM_LAB.
- Guardrails: Planck energy density per frequency must not be confused with radiance per wavelength; Fermat is stationary not universally least; classical wave fields differ from quantum amplitudes; which-path coupling does not require conscious observation.
- No quantum or wave runtime. Keep LUMINI scalar IR 0.1.0 constraints and Issue #22/#271/#293 routes authoritative.


### 2026-12-30 — Transcript tranche 27/28/29/30: photon, wavefunction, tunneling and Pauli

- Extended playlist coverage from 27 to 31 retrieved transcript texts out of 143; 112 remain NOT_RETRIEVED.
- Added detailed report for photoelectric effect and Compton scattering; wavefunction/Born rule/measurement; Schrödinger equation and tunneling; fermion/boson exchange symmetry and Pauli shell occupancy.
- Extended research matrix to 24 analyzed episodes (4,6,8,10–30) and 76 reusable tokens with four additional quest tests.
- Added ResearchSignal RS-20261230-009 and seven independent references (OpenStax photoelectric/Compton, Schrödinger equation, tunneling, Pauli, quantum chemistry; NIST CODATA).
- New quest designs remain backlog only: PHOTON_MATTER_COLLISION_LAB, WAVEFUNCTION_PROBABILITY_LAB, QUANTUM_BARRIER_LAB, PAULI_SHELL_BUILDER.
- Guardrails: photoelectric threshold depends on frequency/work function; Compton is separate; Born rule uses |psi|²; tunneling preserves energy; exchange symmetry applies to identical particles; neutron-star stability requires dense-matter EOS/beta equilibrium beyond a cartoon.
- No quantum runtime, complex-amplitude solver or many-body engine. Follow existing Issue #22/#271/#293 and Q279 priority contracts.


### 2026-12-30 — Transcript tranche 31/32/33/34: uncertainty and interpretation

- Extended playlist coverage from 31 to 35 retrieved transcript texts out of 143; 108 remain NOT_RETRIEVED.
- Added detailed report for Heisenberg uncertainty and energy-time distinctions; Casimir/Lamb precision topics; time-dependent Schrödinger equation/Ehrenfest/correspondence; common quantum misconceptions; and Copenhagen/Bohm/Everett interpretation families.
- Extended matrix to 28 analyzed episodes (4,6,8,10–34) and 93 reusable tokens; all new quest proposals carry explicit tests.
- Added ResearchSignal RS-20261230-010 and eight independent references (OpenStax uncertainty, MIT Quantum Physics I, Fitzpatrick/Ehrenfest, Scholarpedia/Casimir, Eides et al./bound-state QED, SEP/Bohm, SEP/Many Worlds, SEP/decoherence).
- New quest designs remain backlog only: UNCERTAINTY_REFERENCE_LAB, VACUUM_BOUNDARY_LAB, SCHRODINGER_CORRESPONDENCE_LAB, QUANTUM_MISCONCEPTION_COURT, QUANTUM_INTERPRETATION_COURT.
- Guardrails: energy-time relations are formulation-dependent; ideal Casimir formula has strict assumptions; Lamb-shift derivation is not fully present in the transcript; Schrödinger is nonrelativistic; expectation values not classical trajectories; interpretations are separate from the shared prediction formalism.
- No quantum runtime. Follow Issue #22/#271/#293 and Q279 dependency chain.

 
### 2026-12-30 — QED and path-integral learning tranche (PR #342)

- Added listener-friendly analysis for playlist episodes 35–38: quantum eraser, quantum electrodynamics, photon path amplitudes and Feynman path integrals.
- Retrieved four German auto-generated transcript tracks with timed cues (493, 1,065, 568 and 867 segments); ASR provenance is recorded in the playlist and source register.
- Added ResearchSignal RS-20261230-011 and updated playlist coverage to 39/143 retrieved, 104 NOT_RETRIEVED.
- Updated the research matrix with four episode records, 12 concept tokens and five cross-domain bridges; current snapshot is 32 analyzed episodes / 105 tokens.
- Added four backlog/design learning quests only. No QED runtime, path-integral solver, complex-amplitude engine or new knowledge graph was implemented.
- Scientific guardrails: the delayed-choice quantum eraser is conditional-correlation analysis, not retrocausality or signalling; stationary action is not necessarily a global minimum; virtual internal lines may be off-shell while four-momentum remains conserved at each vertex.
- Matrixgame transfer: preserve immutable raw event records, explicit coincidence/filter manifests, conditioned subsets and separately scoped claims.
- CI status: not yet verified for the latest branch head at the time of this entry. No merge performed.
- Next: verify JSON consistency, review PR #342 description and latest CI; then continue with the next chronological playlist segment only after inspecting its actual metadata and available transcript.
