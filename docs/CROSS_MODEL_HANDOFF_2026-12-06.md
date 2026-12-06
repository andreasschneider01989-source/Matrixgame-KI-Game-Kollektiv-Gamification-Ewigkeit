# Cross-model handoff — Matrixgame development, 2026-12-06

## Current objective
Advance Matrixgame from isolated grid and defense rules toward a validated, importable strategy/learning sandbox. Keep the next step small and reproducible.

## Repository
`andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit`

## Current GitHub work
- Parent draft PR #196: Universal Grid Lab v0.12.0 baseline + isolated tower rules.
- Stacked documentation draft PR #195: Plague Cure response-game design + Compiler Level 2 production loop + QUEST-001 + scenario-IR boundary/schema + docs index.
- Issue #194: Q-DEF-02 integration of Resilience Grid and Immune Learning into the canonical Universal Grid Lab.
- Docs branch: `docs/resilience-defense-compiler-loop-2026-12-06`.
- Parent code branch: `feature/defense-tower-prototype-001`.

## Local runnable artefact
`MatrixgameDefenseLab_Eclipse_v0.1.zip` is a standalone Eclipse project, Java 17+, Swing, no external dependencies. It compiles with `javac --release 17 -Xlint:all` and reports 29 deterministic self-test checks passed. Its scenario JSON also validates against its JSON Schema using Python jsonschema. It is not yet committed as source to the repository and does not replace Universal Grid Lab v0.12.0.

## Compiler boundary
The repository already has a tested LUMINI formula compiler 0.1 for a restricted scalar subset: lexer/parser, symbol resolution, SI dimensional checks, LUMINI Model IR 0.1 and the registered `formula.scalar` engine. It does not yet compile arbitrary agent worlds or grid games. The local `matrixgame.scenario/0.1` file is a separate declarative scenario contract with its own JSON Schema, not LUMINI Model IR. Future adapters must preserve this separation.

## Current browser evidence
- The readable Qwen page shows a sidebar entry named "KI-Spiel zur Pandemiebewältigung", but the selected conversation view did not expose that exact thread as a distinct, fully inspectable chat. Do not claim the entire game chat was reviewed.
- Historical Qwen/Matrixgame material includes an `AdaptiveGuardian` / `receptor_hash` fragment-shuffling analogy and an infection-cycle sandbox. Treat these as historical MODEL/FICTION code, not validated immunology. The new immune-memory document corrects the distinction between V(D)J recombination, antigen-driven selection and memory formation.
- Kurzgesagt video matches found: "Diese Zellen machen dich immun gegen ALLES" (12 Sep 2021) and "Das Immunsystem erklärt" (15 Aug 2021).

## Existing immune work — truth status
- Historical Swing snippets `MatrixgameImmuneSystemv50` and `MatrixgameImmuneEvolutionV51` exist in large historical copy/paste documents; they are rudimentary and not maintained modules.
- Typed immune-organism catalog, relation diagram and starter profile JSON exist on `feature/immune-patch-mvp-2026-11-12`.
- A Java 21 Tissue Patch MVP was described as locally tested in the November 12 notes, but source files were not in the repository branch at inspection time. Do not claim source is committed or runnable without receiving those files.

## Browser/model handoff
- Mistral browser tab was readable and included the two-worlds / Aethel-Lumini bridge story, multi-layer immune model, healthspan plugin concepts and six-layer didactics. Treat story material as FICTION and scientific claims as requiring independent sources.
- Qwen browser tab could not be read because the browser extension lacked permission for that host. Request a copy/paste or updated browser permission before relying on its contents.

## New future architecture note
- `docs/MULTISCALE_COLLECTIVE_COGNITION_AND_FORMAT_STACK_2026-12-06.md` records a future multiscale design: independently runnable individual, group, organisation, regional, planetary and interplanetary modules, with explicit optional coupling.
- The implementation target is measurable collective cognition and coordination, not a claim that groups or planets have a unified subjective consciousness.
- Recommended stack: Markdown for vision and Quest Briefs; YAML for human-authored declarations; JSON plus JSON Schema for validated contracts; LaTeX for mathematical notation; XML-like tags for clear prompt boundaries; Mermaid for diagrams; Python for research prototypes; Java for the runtime.
- This is a proposal only. The current smallest task remains Scenario IR import/export and the reviewed adapter to the canonical Universal Grid Lab resolver. A two-layer individual/group experiment belongs to a later phase.

## New immune-memory design
- Issue #197 tracks an evidence-calibrated educational memory catalog and a separate capability-level code safety registry.
- Draft schemas and examples are stored under `docs/schemas/` and `docs/examples/`; JSON syntax and structural constraints were checked against the examples.
- The IEDB/AIRR/OGRDB/VDJbase links are pointers to curated research resources, not authorization to mirror raw sequence-level records into Matrixgame.

## GitHub review status
- PR #196 is an open draft parent PR to main. Its Python application Actions run succeeded, but this does not verify Java compilation. At branch comparison time, its head was 4 commits ahead and 9 behind main; review ancestry before merge.
- PR #195 is an open draft documentation PR based on PR #196's branch. No Actions run was returned for its head.
- Do not merge either PR without human review and a clean dependency sequence.

## Exact verification for the local project

```powershell
javac --release 17 -encoding UTF-8 -Xlint:all -d bin src\rhgr\*.java test\rhgr\*.java
java -Djava.awt.headless=true -cp bin rhgr.MatrixgameDefenseSelfTest
```

Last observed output: `MatrixgameDefenseSelfTest: 29 checks passed.` Clean compile, no warnings. Interactive Swing rendering has not been manually smoke-tested in a desktop session.

## Next smallest task
Build a scenario/map editor and validate versioned Scenario IR import/export. After that, write an adapter that routes approved actions through the canonical Universal Grid Lab resolver. Keep immune-tissue modelling separate until its Java source is recovered or reimplemented and tested.

## Dataset package contract 0.1
- Added `docs/schemas/dataset-package-v0.1.schema.json` and `docs/examples/dataset-package-synthetic-v0.1.json`.
- The package separates a dataset manifest from individual observations and preserves units, time periods, geography/boundary metadata, source provenance, privacy class, explicit missingness states and the distinction between synthetic and source-backed data.
- The example is deliberately synthetic and must not be used as a real demographic observation.
- Performed 10 targeted structural/semantic checks against the fetched fixture (including identity bindings, missingness semantics and synthetic labels). This was not a full JSON Schema Draft 2020-12 validation.
- Proposed first external pilot: World Bank V2 population-total series for Germany (`SP.POP.TOTL`); request template and official API references are recorded in the data adapter note. The request has not yet been executed.

## Real-world data integration roadmap
- Added `docs/REAL_WORLD_DATA_ADAPTERS_AND_EVIDENCE_CONTRACT_2026-12-06.md`: a proposed dataset manifest, normalized observation record, transformation provenance, privacy classes, adapter lifecycle and forecast-validation plan.
- Initial public sources reviewed: World Bank API v2, Eurostat SDMX 3.0, Maddison Project Database 2023, GISCO, Copernicus STAC, WHO GHO, OECD SDMX and OpenNeuro/BIDS.
- Historical and spatial data need explicit versions, boundary vintages, units and retrieval snapshots; Eurostat warns that older observation values can be lost when a dataset is revised.
- First health path is aggregate WHO/OECD indicators. Psychology research and individual-level health records have stricter access, ethics and privacy gates. Gamification data starts synthetic; real telemetry must be opt-in and minimized.
- This is a proposal only. No live data adapter or clinical/psychological predictor is implemented. The current Scenario IR / action-resolver foundation remains first.

## Cross-model review follow-up (Mistral tab, 2026-12-06)
A review response surfaced in the connected Mistral conversation. Its useful suggestions were checked and incorporated into the multiscale architecture note:
- Reject coupling port type/dimension mismatches; require explicitly registered converters for unit conversion.
- Support legitimate many-to-many group membership while deduplicating repeated resource-flow contributions by a stable contribution key.
- Treat `lastReviewed` freshness separately from evidence status; FACT records can also become stale.
- Add semantic uniqueness validation for `policyId`; JSON Schema `uniqueItems` alone does not ensure uniqueness of one property.
- Keep the first immune-memory viewer read-only.
- Add deterministic replay, port-guard, capability, evidence-filter, privacy-preserving aggregation and read-only tests as future acceptance criteria.

The review was visible in the Mistral tab but its attempted GitHub comment did not complete because an additional confirmation was required. The findings are captured in the project document; they should not be described as a completed Mistral GitHub write or formal independent review.


## Current PR and issue dependency update (2026-12-06)
- PR #196 remains an open draft against `main`: Universal Grid Lab v0.12.0 baseline + isolated tower rules.
- PR #195 remains an open documentation draft based on PR #196's branch. It now includes the multiscale architecture and real-world data adapter/evidence contract notes.
- PR #202 is the current clean Q89 read-only viewer draft, based on the latest PR #195 docs branch and changing only `tools/memory_library_viewer.py`.
- PR #201 was closed as superseded after the documentation base advanced; PR #199 was previously closed as superseded for the same dependency-cleanup reason.
- Suggested dependency order is now PR #196 → PR #195 → PR #202.
- Issue #200 tracks the real-world data adapter/pipeline implementation; it explicitly depends on Issue #194.


## Multi-agent operating model
- Added `docs/MULTI_AGENT_COLLABORATION_PLAYBOOK_2026-12-06.md`: role separation for the project owner, ChatGPT, Mistral Vibe, Claude Code/VS Code, Colab and open-source reviewers.
- GitHub issues, feature branches, PRs, run manifests and this handoff are the persistent shared state. Parallel work must use separate branches/files; no automatic merge from model agreement.
- Mistral Vibe's official docs describe filesystem/shell coding and GitHub-backed PR workflows; VS Code documents multiple agent harnesses and diff review. Colab remains an exploratory notebook runtime, not durable storage.
- Current session verified GitHub and the Mistral tab as readable; Colab/Qwen/Marketplace pages were not readable through current browser access. No IDE or Colab execution is claimed.


## Colab notebook starter
- Added `notebooks/Matrixgame_Data_Contract_Lab_0_1.ipynb` (Notebook v4.5, 14 cells). It loads the dataset schema and synthetic fixture from this branch, validates with JSON Schema Draft 2020-12, checks cross-record bindings and missingness, plots only synthetic values, and prints a package fingerprint.
- The notebook does not fetch live data and does not connect to the Java simulator. This is a safe starter experiment, not a forecast.
- Open from the repository using Google Colab; preserve the notebook in GitHub as the durable experiment record. Colab VMs can be deleted after idle time and are subject to max runtime/usage limits.
- Google announced Colab Gemini Custom Instructions and Learn Mode on 2026-04-08; custom instructions can be saved at notebook level and Learn Mode can guide stepwise learning. This is useful for tutoring through the notebook, not a substitute for independent validation.


## Final Q89 viewer pointer — 2026-12-06
- The documentation branch now includes the dataset package schema/example and the Colab Data Contract Lab notebook.
- PR #199 and PR #201 are closed as superseded. PR #202 is also superseded because this base branch continued to advance while data and notebook artifacts were added.
- A final clean viewer PR is being recreated as PR #203 from the latest base. It must change only `tools/memory_library_viewer.py`.
- After PR #203 is created, avoid further commits to this docs branch until the viewer PR has been reviewed or its base is refreshed.
- Merge dependency order: PR #196 → PR #195 → PR #203. Issue #194 remains the runtime implementation priority; Issue #200 is downstream.
