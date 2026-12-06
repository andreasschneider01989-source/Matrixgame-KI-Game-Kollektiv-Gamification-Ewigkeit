# Cross-model handoff — Matrixgame development, 2026-12-06

## Current objective
Advance Matrixgame from isolated grid and defense rules toward a validated, importable strategy/learning sandbox. Keep the next step small and reproducible.

## Repository
`andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit`

## Current GitHub work
- Parent draft PR #196: Universal Grid Lab v0.12.0 baseline + isolated tower rules.
- Stacked documentation draft PR #195: Plague Cure response-game design + Compiler Level 2 production loop + QUEST-001 + docs index.
- Issue #194: Q-DEF-02 integration of Resilience Grid and Immune Learning into the canonical Universal Grid Lab.
- Relevant branch for the new docs: `docs/resilience-defense-compiler-loop-2026-12-06`.
- Base branch for the parent Java baseline: `feature/defense-tower-prototype-001`.

## Local runnable artefact
`MatrixgameDefenseLab_Eclipse_v0.1.zip` is a standalone Eclipse project, Java 17+, Swing, no external dependencies. It compiles and reports 29 passing deterministic self-test checks with OpenJDK 21. It is not yet committed as source to the repository and does not replace Universal Grid Lab v0.12.0.

## Existing immune work — truth status
- Historical Swing snippets `MatrixgameImmuneSystemv50` and `MatrixgameImmuneEvolutionV51` exist in large historical copy/paste documents; they are rudimentary and not maintained modules.
- Typed immune-organism catalog, relation diagram and starter profile JSON exist on `feature/immune-patch-mvp-2026-11-12`.
- A Java 21 Tissue Patch MVP was described as locally tested in the November 12 notes, but source files were not in the repository branch at inspection time. Do not claim source is committed or runnable without receiving those files.

## Browser/model handoff
- Mistral browser tab was readable and included the two-worlds / Aethel-Lumini bridge story, multi-layer immune model, healthspan plugin concepts and six-layer didactics. Treat story material as FICTION and scientific claims as requiring independent sources.
- Qwen browser tab could not be read because the browser extension lacked permission for that host. Request a copy/paste or updated browser permission before relying on its contents.

## Exact verification for the local project

```powershell
javac -encoding UTF-8 -Xlint:all -d bin src\rhgr\*.java test\rhgr\*.java
java -Djava.awt.headless=true -cp bin rhgr.MatrixgameDefenseSelfTest
```

Last observed output: `MatrixgameDefenseSelfTest: 29 checks passed.` Clean compile, no warnings. Interactive Swing rendering has not been manually smoke-tested in a desktop session.

## Next smallest task
Build a scenario/map editor and validate versioned Model IR JSON. After that, write an adapter that routes approved actions through the canonical Universal Grid Lab resolver. Keep immune-tissue modelling as a separate typed model until its Java source is recovered or reimplemented and tested.
