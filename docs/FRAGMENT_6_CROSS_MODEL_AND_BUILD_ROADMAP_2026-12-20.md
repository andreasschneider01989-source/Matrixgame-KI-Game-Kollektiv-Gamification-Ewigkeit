# Fragment des Übergangs 6 — Cross-Model-Wissen, Build-Roadmap und Lernschnittstellen

**Snapshot:** 20 December 2026  
**Status:** additive continuity note / research routing  
**Epistemic labels:** OBSERVATION / MODEL / PROPOSAL / OPEN  
**Purpose:** Keep readable contributions from current multi-model sessions discoverable, route them to existing Matrixgame structures, and make future restarts composable rather than isolated.

## 1. Capture boundary and provenance

This note records the current browser-visible research pass. It is not a full export of the user's Google account, all model histories, private chats or every open tab.

### Model responses readable in this session

| Source | Captured scope | Status |
|---|---|---|
| Claude | A response summary describing a proposed Java ToxicityEngine and README, signed signal channels, safety gate and feedback learning | Summary readable; actual artifact source not inspected, compiled or tested |
| DeepSeek | Signed-signal analogy, toxicology / neurobiology / policy synthesis, and proposed agent-framework integrations | Response text readable; scientific claims still require source-level verification |
| Gemini | Shared-state integrity, branch IDs, turn sequence, state hashes and replayability for cross-model games | Response text readable; proposal, not implementation |
| Meta AI | Preserve negative feedback, offer constructive alternatives and avoid coercive gamification | Response text readable |
| Perplexity | Evidence labels, scientific boundaries, harm-reduction and cross-scale synthesis | Response text readable; response claims are not substitutes for primary sources |
| Mistral | Signal decay, craving ODE, reward-source diversification and Guardian rules | Response text readable; numerical parameters are unvalidated hypotheses, not clinical or scientific measurements |
| Qwen | Signal-Kern / Guardian proposal and reference to a large historical attachment | Partial response page readable; full attached corpus not recovered |
| Grok | Tab title and URL visible | Conversation body unavailable in current browser read permission; content not captured |

### Other visible browser sources

The following sources were visible as page metadata. Their page bodies, complete transcripts, comments or Google Docs content were not readable through the current browser connection. Do not infer their contents from their titles.

**Google Docs / Sheets metadata-only**
- “Fragment des Übergangs 6 bzw. Matrixgame-Journal Fortsetzung”
- “Kollektive Formelsammlung für das Matrixgame”
- “Kollektive Planung zu effizienten Verbesserung der KI”
- “Stoffwechsel”
- “Studie zum Damage durch Drogen”
- “Tagesziele”

**YouTube metadata-only**
- “Wenn die KI alle Grenzen sprengt”
- “Wie dumme Einzelteile zusammen intelligent werden — Emergenz”
- “Wie wird die Zukunft der Menschheit aussehen?”
- “Kannst du dein Bewusstsein auf einem Computer speichern und ewig leben?”
- “Der letzte Mensch — Ein Blick in unsere ferne Zukunft”
- “Was passiert, wenn KI immer intelligenter wird?”
- “Entstehung des Lebens — Wo kommen wir her?”
- “KI im Kopf — Upgrade fürs Gehirn?”
- “Zwischen Heilung und Kontrollverlust: Die Zukunft mit künstlicher Intelligenz”
- “Wie das Jetzt zur Geschichte wurde — Das Zeitalter der Menschen”

Other personal account, social, mail and messaging tabs were not read or archived. No private message, health/legal information, address, precise location, login information, account identifier or third-party personal information is included here.

## 2. Cross-model synthesis: accepted, deferred and rejected

### Accepted common direction

1. **Keep source and state provenance.** Every useful contribution should have a source identity, date, scope, version and capture status.
2. **Preserve opposing evidence.** Positive and negative signals should not be collapsed into a single “good feeling” value. The signed split x-plus = max(0,x), x-minus = max(0,-x), x = x-plus - x-minus is a useful mathematical representation, but not a validated clinical model.
3. **Offer constructive alternatives.** Learning loops should keep choice, rest, abstention and repair available. Avoid streak coercion, shame or compulsive reward mechanics.
4. **Compare models independently first.** Several answers based on the same prompt or source are correlated interpretations, not independent evidence. Consensus is not a truth metric.
5. **Make games replayable.** A downstream agent should verify the exact parent state and ruleset before acting. A narrative description is not the authoritative game state.
6. **Keep human control.** AI may propose, edit, test and review; merges, publication, sensitive data sharing and consequential external actions remain human-governed.

### Deferred or rejected without further evidence

- Numeric craving decay constants, 30–90 day recalibration windows, HHI thresholds and other model-suggested thresholds remain HYPOTHESES.
- LLM majority votes do not upgrade a claim's evidence level.
- A reported artifact is not code until its source, licence, build and tests are inspected.
- Do not introduce a second knowledge schema, another physics engine or a separate Canvas implementation when a suitable Matrixgame component already exists.
- Do not treat simulated emotion, health, consciousness or “collective consciousness” scores as measurements of people.

## 3. Existing architecture to reuse

The following contracts and components are already present in the repository or existing reviewable branches:

| Existing component | Reuse |
|---|---|
| Research Signal schema + Research Inbox / Quest Router | Capture sources without automatically spawning new projects |
| Knowledge Node and Evidence Schema | Typed claims, source provenance, uncertainty, negative results and review state |
| Cross-Model Session Handoff Format (Q94 / PR #204) | Portable handover envelope between ChatGPT, Gemini, Qwen, DeepSeek, Mistral and manual notes |
| Matrixgame shared game-state schema | Coarse game snapshot and general events |
| Causal State Engine / Causal Graph Adapter / Infinity Canvas causal view | State transitions and visualization after the P0/P1 chain is verified |
| Grid Physics Core / PR #207 | Quadtree/octree, density, AABB impact response, unit combat |
| LUMINI scalar compiler and Model IR | Typed equations, units and deterministic formula evaluation |
| WorldSnapshot / RunManifest / read-only Canvas path | Reproducible transfer from Java/Python simulations to visualization |
| Gaia Commons / Living Biosphere work | Later measured-data and conservation-aware Earth-system experiments |

Use the [Research Inbox and Quest Router](RESEARCH_INBOX_AND_QUEST_ROUTER.md), [Research Signal schema](../matrixgame-protocol/research-signal.schema.json), [Knowledge Node and Evidence Schema](KNOWLEDGE_NODE_AND_EVIDENCE_SCHEMA.md) and [Q94 Cross-Model Session Handoff draft, PR #204](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/204) as the common workflow. Q94 is still a reviewable draft; its branch file is not yet on the default branch. Do not create a replacement “super schema”.

## 4. Modular roadmaps and active priorities

### A. Knowledge and continuity

- Capture a source as metadata-only, excerpt, transcript, file or primary-source evidence; state which level was actually read.
- Extract claims and proposed code artifacts separately.
- Link each accepted finding to an existing module or quest.
- Keep unresolved and inaccessible material in OPEN / WATCHLIST rather than pretending it was read.
- On a fresh session, read the index and continuity guide first; then inspect current branch ancestry, tests and PR status.

### B. Physics and Unit-Fight collision roadmap

Existing PR #207 provides an AABB reference. The current user-requested next geometry increment is **round bodies**:
- 2D circular disks with radius, mass and areal density in kg/m².
- 3D spheres with radius, mass and volumetric density in kg/m³.
- Contact normal, penetration, impulse, restitution, momentum checks and positional correction.
- Separate physical normal-energy accounting from game-health damage.
- Later: friction, angular momentum, rolling, Hertzian contact, thermal conduction, plasticity/fracture and continuous collision detection.
- Later: read-only WorldSnapshot adapter and Infinity Canvas integration.

Do not describe the first impulse model as an experimentally calibrated materials simulator. Its material parameters and damage conversion need measured reference data before real-material claims.

### C. Infinity Canvas and real measurements

The intended pipeline remains:

**measured observation → validation → typed model → deterministic simulation → invariant checks → versioned snapshot → read-only Canvas → human review**

- The Java/Python engine owns physical state and model calculations.
- Canvas controls own camera, zoom, projection and selection only.
- LUMINI should gradually bridge human-readable formulae to typed, unit-aware model inputs.
- Only validated data should become a forcing series; preserve missing values, quality flags, source version, time basis, spatial support and licensing.
- Neural networks can aid prediction only with suitable training data, holdout tests and calibration; they do not supply causal proof automatically.

### D. IDE, language and AI-assisted development

**Recommendation:** adopt VS Code as a second development surface, not as a forced replacement for Eclipse.

- VS Code officially supports Java through the Extension Pack for Java (language support, debugger, test runner, Maven and project tools). The Java debugger provides breakpoints, stepping, variable inspection and call stacks. See [VS Code Java documentation](https://code.visualstudio.com/docs/languages/java) and [debugging](https://code.visualstudio.com/docs/java/java-debugging).
- VS Code's Python extension adds interpreter selection, IntelliSense, linting, tests and debugging; the Python interpreter is installed separately. See [VS Code Python documentation](https://code.visualstudio.com/docs/languages/python).
- Microsoft describes VS Code as a distribution of Code - OSS with additional Microsoft-specific customizations and licensing; be precise: the Code - OSS source is MIT-licensed, but the branded distribution is not simply identical to the open-source repository. See [VS Code FAQ](https://code.visualstudio.com/Docs/supporting/FAQ).
- Mistral Vibe has an official VS Code extension. It can read workspace context, propose/edit files and run commands under configurable approvals. The current install flow requires a Mistral account and plan or API access; keep approval settings restrictive for the first experiments. See [Mistral Vibe VS Code setup](https://docs.mistral.ai/vibe/code/vs-code-extension) and [Code overview](https://docs.mistral.ai/vibe/code).
- Suggested gradual workflow: first open a copy of an existing Matrixgame Java module; compile with the terminal; run one deterministic test; inspect one breakpoint; then ask Vibe to explain a file before granting edit permissions. Keep Eclipse as the known-good fallback.

### E. Python learning and visual coding

The remembered web learning tool cannot be identified with certainty from the currently readable tabs. These are strong candidates:
- [Python Tutor](https://pythontutor.com/) — step-by-step visualization of Python, Java, C, C++ and JavaScript execution, useful for understanding variables, objects and call stacks.
- [Python Land](https://learn.python.land/) — short interactive browser lessons with runnable code and free starting material.
- [Exercism Python](https://exercism.org/tracks/python) — structured concept exercises, automated analysis and volunteer mentoring; the Python track is free.

Suggested order: Python Tutor for mental models → Python Land for concepts → Exercism for repeated practice → small Matrixgame data-analysis quests. Do not register for paid learning services until the free workflow has been tried.

### F. Lua, Steam and EVE Online

- **LÖVE (Love2D)** is a free, open-source Lua framework for 2D games on Windows, macOS, Linux and mobile platforms. It is a useful later comparison for Matrixgame's 2D game interaction, not a replacement for the Java physics core. See [LÖVE](https://love2d.org/).
- **Steam** can be used as a discovery and play surface for training games and simulations. Game availability, cost, redistribution rights and mod/API permissions must be checked per title. A Steam library is not automatically a reusable scientific dataset or public API.
- **EVE Online** is a useful case study for persistent economies, markets, logistics, governance and player coordination. Its official EVE Swagger Interface (ESI) offers public and authenticated endpoints; character- or corporation-scoped endpoints require SSO and permissions. Treat it as an optional market-simulation data source, not a live connected project. See [official ESI overview](https://developers.eveonline.com/docs/services/esi/overview/).

## 5. Proposed quests and acceptance criteria

| Quest | Smallest useful deliverable | Acceptance condition |
|---|---|---|
| F6-01 Source archive | Dated model/tab batch with access status and safe source references | Future AI can distinguish read content from title-only metadata |
| F6-02 Cross-model review | Independent-first, source-audited, dissent-preserving handoff | No evidence score increase from repeated model agreement alone |
| PHYS-02 Round body core | Java 2D disk / 3D sphere collision and energy ledger | javac lint-as-error; repeatable tests for momentum, elasticity and energy partition |
| PHYS-03 Material calibration | Source-linked material-property dataset | Each material value has units, source, temperature/strain-rate scope and uncertainty |
| CANVAS-02 Read-only snapshot | Round-body snapshot rendered in existing Canvas | Renderer does not alter physical state; snapshot version and units visible |
| LUMINI-02 Dynamic bridge | Typed mass/radius/density/energy formula records | Unit checks pass; dynamic state remains in the existing engine until supported |
| DEV-01 VS Code onboarding | One Java run/debug session and one Git review | User can open, compile, test and inspect a branch without breaking Eclipse workflow |
| LEARN-01 Python micro-track | Three short exercises linked to a model | User can edit/run one script and explain its state change in English |
| GAME-01 Motivation loop | One small optional play/test/learn cycle | Rest and pause remain valid; no streak punishment or personal ranking |

## 6. XP and learning design

XP is symbolic progress for completed, verified work — never a measurement of human worth, health, consciousness or future success.

- Source archived with an explicit read/access status: +100 XP.
- One independent counterargument checked against a source: +150 XP.
- Deterministic Java test added and passed: +250 XP.
- Physical model connected to a documented unit/invariant: +300 XP.
- Read-only Canvas view validated against a snapshot: +300 XP.
- A useful correction or failed test documented honestly: +100 XP.
- Voluntary rest or stopping at a sensible boundary: no penalty.

**Session rule:** one main technical quest at a time; all other ideas remain discoverable in BACKLOG. A project may be restarted for motivation, but the first step should be to reuse its existing schemas, tests, interfaces and lessons.

## 7. Immediate next actions

1. Preserve this note and its source-status distinctions in the Fragment 6 index.
2. Continue the round-body extension as a reviewable PR stacked on PR #207; do not merge around the existing P0/P1 chain.
3. Validate momentum, energy closure and deterministic replay in Java before writing a Canvas adapter.
4. Add one Python Tutor / Python Land exercise that independently calculates disk mass from radius and areal density.
5. Test VS Code and Mistral Vibe on a copy or worktree, preserving Eclipse as the fallback.
6. Return to the inaccessible Google Docs and transcripts only through an authorized file connection or a user-supplied export; do not infer their content.

**North star:** restart freely, preserve knowledge, reuse tested foundations, and make every new experiment easier to inspect, replay and improve.


## 8. Round-body prototype now available as a reviewable implementation

- [PR #277 — Grid Physics: 2D disk / 3D sphere collision v0.2](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/277) is a draft stacked on [PR #207](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/207), not on `main`.
- The Java extension includes circular disks with areal density, spheres with volumetric density, radius/mass consistency, normal impulse/restitution, a declared thermal/deformation energy ledger, a lumped temperature estimate, and a separate gameplay-damage conversion.
- Local tests on 20 Dec: Java 17 compile with `-Xlint:all -Werror`; 35 round-body assertions across 11 test groups; deterministic JSON generation; JSON parse; HTML ID/static checks and JavaScript syntax check all passed.
- GitHub Actions initially exposed a one-byte fixture newline mismatch; the fixture was normalized. A subsequent precision review changed mass/density consistency to a relative/ULP-aware tolerance and added a tiny-body rejection test. Latest GitHub Actions run [#50676742825](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/50676742825) for head `e76b3fdabaa202a5a3bfa4e9ade289dbe9dc6d5d` completed **SUCCESS**: compile, existing grid tests, 35 round-body assertions and fixture comparison all passed.
- The prototype remains a frictionless, non-rotating normal-impulse MODEL. Heat and deformation fractions, material data, temperature rise and game health mapping are illustrative parameters, not calibrated physical predictions.
- No live Infinity Canvas or Unit-Fight integration has been made. The P0/P1 chain and PR #207 dependency remain in force.


## 9. Open Play & Build — gemeinsame Spiel- und Lernplattform

- Added [Matrixgame Open Play & Build — gemeinsame Spiel- und Lernplattform](MATRIXGAME_OPEN_GAMING_AND_COLLECTIVE_BUILD_PLATFORM_ROADMAP_2026-12-20.md) on this documentation branch.
- The roadmap links existing Canvas (#69 / #177 / #182), keyboard Action Map (#178), Contextual Help (#179), WorldSnapshot/BoulderDash (#97 / #140), Grid Physics (#207 / #277), legacy Unit bridge (#208), strategy/evolution (#100), human collaboration (#162), scientific education (#221), and cross-model proposal/review (#158 / #160 / PR #204).
- Architecture contract: one authoritative simulation state; Canvas is read-only for snapshots; humans and AI use the same validated logical action map; 2D first, declared 3D later; declarative blocks before arbitrary code execution.
- New quests: #279 first playable shared 2D world with a human-controlled Unit and a baseline AI using the same action interface; #280 evidence-aware neurotransmitter / psychopharmacology teaching simulator; #281 Matrixgame Go strategy and learning-transfer benchmark.
- Q280 is general education only: no personal health records, diagnosis, prescriptions, dose selection, self-experiment protocols or individualized medication conclusions. Public fixtures are synthetic or correctly licensed.
- Q281 separates game-relative performance from general intelligence and requires direct transfer measures before educational claims.
- PR #278 is a child draft of PR #277: it adds a one-click Windows start path and a local Node.js HTTP server for the standalone read-only round-body viewer.
- Important usability correction: `RoundBodyCollisionDemo` JAR is a deterministic JSON snapshot generator, not a GUI. The HTML page uses `fetch()`, so direct `file://` opening may fail. Use `modules/grid-physics-core/START_ROUND_COLLISION_VIEWER_WINDOWS.bat` (ausführliche [Startanleitung](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/blob/feature/round-collision-viewer-launcher-2026-12-20/modules/grid-physics-core/ROUND_BODY_VIEWER_START_HERE.md)) from the extracted repository/module package; Node.js 22+ is required. The server binds to `127.0.0.1`, uses a free port, serves only two allowlisted demo files and has no write route.
- The standalone viewer is **not** yet wired into Infinity Canvas and does not provide live keyboard motion, AI control, Unit-Fight or BoulderDash interaction. Those remain sequenced through #177 / #182 / #178 / #179 / #208 / #279.
- No PR was merged. The existing P0/P1 chain #168 → #174 → #175 → #177 and Issue #272 gate remain unchanged.
- Suggested human entry tasks: test the local viewer and instructions; sketch a tiny 2D level; review mission text; propose one deterministic playtest; or independently review a model with evidence labels. Participation remains opt-in and attribution/licensing should be explicit.


### Implementation detail verified — keyboard and acceleration

- Main `MatrixGameUI` currently maps A / Esc / Delete / Space / P to select, deselect, delete, camera reset and pause. It does not yet bind movement acceleration.
- The existing `Unit` already stores acceleration, velocity, mass, radius and max speed; the existing `PhysicsEngine` integrates acceleration into velocity and velocity into position each update. This is a reusable base, but legacy Units still need #208's explicit unit-scale / collision-policy adapter.
- Older BoulderDash code uses discrete direction commands through Swing `InputMap` / `ActionMap`; that is not yet a shared cross-game action service.
- Source links: [MatrixGameUI](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/blob/main/src/main/java/de/matrixgame/ui/MatrixGameUI.java), [Unit](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/blob/main/src/main/java/de/matrixgame/core/Unit.java), [PhysicsEngine](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/blob/main/src/main/java/de/matrixgame/physics/PhysicsEngine.java).
- Q279 should consume the shared logical action contract from #178 for both human and AI inputs; it should not add direct key listeners or a parallel movement engine.

### PR #278 viewer launcher verification

- [PR #278](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/278) remains OPEN / DRAFT / unmerged, stacked on [PR #277](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/277).
- The latest launcher head is `1f3fa4cfcfb4e8730a13c3175a685a5717e11835`.
- GitHub Actions push run [#50682675108](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/50682675108) and PR run [#50682682604](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/50682682604) both completed **SUCCESS**. The parent Grid Physics PR check [#50682682571](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/50682682571) also completed **SUCCESS**.
- The launcher uses a non-cone sparse checkout limited to `/modules/grid-physics-core/` because the repository contains unrelated legacy filenames that cannot be checked out on the Linux runner. Node syntax and HTTP tests ran successfully after the checkout scope was narrowed.
- Manual Windows double-click verification has **not yet** been performed by the user. Node.js 22+ is required for this launcher. The viewer remains standalone and read-only; it is not Infinity Canvas integration.

### Public repository hygiene — review required

A CI checkout log exposed that some pre-existing public-repository file names appear to include contact/location-like personal information. No such content was copied into the new documents, and no existing file was deleted or renamed as part of this work. Because the repository is public, please review legacy filenames and directory names, rename/redact where appropriate, and assess whether any corresponding content remains in public Git history or cached artifacts. Renaming a file does not erase its past commits; history cleanup requires a separate, carefully reviewed process.


### Public repository hygiene quest

- Created [Q282 — Audit public repository paths, artifacts and history for personal information](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/282) after checkout logs surfaced a possible pre-existing filename/path privacy issue.
- Q282 intentionally does not repeat any value or exact path. It requests a human-reviewed inventory of public filenames, contents, issues/comments, workflow logs, releases, caches and Git history.
- No deletion, rename, history rewrite, artifact invalidation or force-push was performed or authorized. Renaming a current path does not erase historical commits, forks or cached copies.


### Mini-game editor quest

- Added [Q283 — Declarative mini-game block editor and portable game packages](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/283).
- This is sequenced after the first Q279 playable slice and reuses existing Canvas (#69 / #177 / #182), WorldSnapshot (#97), BoulderDash (#106 / #140), Input Action Map (#178), Contextual Help (#179) and LUMINI. First slice: compose one tiny 2D grid level from typed blocks, validate it, run it, export/import a reproducible snapshot and inspect it read-only. Arbitrary code execution and a public game marketplace are out of scope.
