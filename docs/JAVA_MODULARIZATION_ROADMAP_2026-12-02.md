# Matrixgame — Java Architecture and Modularization Roadmap

**Quest:** LIFE Quest 021 · **Date:** 2026-12-02  
**Status:** Repository audit plus proposed migration sequence. No package migration is claimed in this document.  
**Rule:** Reconcile existing code first; extract a vertical slice second; introduce modules only when boundaries and builds are stable.

## 1. Current repository facts

The current repository has useful Java work, but it does not yet have one unified Java build.

| Area | Verified repository fact | Status / caution |
|---|---|---|
| Root Maven project | Root `pom.xml`: `de.matrixgame:matrixgame-simulator:1.0.0`, JAR packaging, compiler source/target 11, no external dependencies declared, main class `de.matrixgame.core.MatrixGameCore`. | Existing legacy baseline. This Quest did not run the root build or prove the full root source tree is healthy. |
| Legacy Java simulator | The LUMINI architecture inventory records packages under `src/main/java/de/matrixgame/` (core, physics, api, collective and game). | Treat as existing legacy code; inspect exact source/tests before moving or replacing any class. |
| Matrix Core | Separate `matrixgame-core/matrixgame-core/` project; README documents Java 21 and no additional dependencies. `test.sh` calls `build.sh` and runs `matrixgame.SelfCheck`; `run.sh` runs the Arena. | Independently buildable project, not currently part of the root Maven reactor. |
| Personal Future Quest | Open PR #126 adds package-conventional sources, Eclipse `.project`/`.classpath`, JavaSE-17 metadata and focused CI. | PR is not merged. Its recorded CI passed; Windows Eclipse import/GUI check remains pending. |
| BoulderDash | Open PR #114 changes `MatrixgameBoulderDash.java`, regression tests and phase-specific GitHub Actions. Its PR description records Java 17 regression workflows as passed. | PR is not merged and is marked draft. Windows GUI verification remains pending. |
| Infinite Canvas bridge | PRs #138–#141 describe a read-only WorldSnapshot/export/import/render path, with canonical grid coordinates separate from Canvas layout coordinates. | Keep the Java GameModel authoritative; Canvas is not a second simulation engine. |
| Collaboration protocol | PR #163 / LIFE Quest 020 introduces a portable vision package and collaboration contracts. | Open PR; its own description says its five tests/CLI had not yet been executed at handoff. |

Sources of truth:
- Root `pom.xml`
- `matrixgame-core/matrixgame-core/README.md`, `test.sh`, `run.sh`
- [LUMINI compiler and simulation architecture](LUMINI_COMPILER_SIMULATION_AND_CAREER_ENGINE_2026-11-07.md)
- [BoulderDash Phase 3 PR #114](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/114)
- [Eclipse import / Java 17 PR #126](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/126)
- [WorldSnapshot renderer PR #141](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/141)
- [LIFE Quest 020 PR #163](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/163)

## 2. Why package restructuring has been difficult

Several different problems have been combined:

1. **Source-tree drift:** prototypes were created outside the existing repository or against a different revision.
2. **Build drift:** Java 11, 17 and 21 baselines coexist. A local JDK version alone does not establish a module's source/bytecode target.
3. **Boundary drift:** UI, editor, physics, agent planning and persistence have sometimes been placed together before their contracts were stable.
4. **Duplicate state:** a Canvas view or planner can accidentally reconstruct or mutate its own world rather than consume the authoritative GameModel.
5. **Over-generalization:** creating abstractions or generic frameworks before a second real use case adds complexity without reuse.
6. **Verification gaps:** compile, unit test, CI, user-side GUI and gameplay acceptance are different kinds of evidence.

These are process and architecture issues, not evidence that the project or the user lacks ability. The remedy is to make the current source, build command and test fixture visible before the next change.

## 3. Proposed package boundaries for a BoulderDash vertical slice

This is a target proposal, not a directory that exists yet. First create or confirm the boundaries in the existing source module; do not move all code at once.

```text
de.matrixgame.boulderdash
  domain/
    Cell, GridPosition, Tile, EntityId, WorldState
  engine/
    GameModel, TickEngine, GravityResolver, CollisionResolver
  agent/api/
    Observation, ActionProposal, Agent, AgentContext
  agent/planning/
    SafePathPlanner, PushPlanner, StrategyCouncil
  scenario/
    LevelDefinition, LevelValidator, LevelCodec
  editor/
    EditorCommand, BrushTool, Selection, UndoHistory
  ui/swing/
    GameWindow, GamePanel, EditorPanel
  adapter/canvas/
    WorldSnapshotExporter
```

### Dependency direction

```text
                 ui.swing
                 /      \
             editor    game application
                \       /
                 domain
                /   |   \
           engine  agent  scenario
              \     |     /
              WorldSnapshot
                    |
              adapter.canvas (read-only)
```

Rules:

- `domain` contains small value types and invariants; it does not depend on Swing, JSON libraries or model providers.
- `engine` owns authoritative state transitions, gravity, collision and tick ordering.
- `agent` receives observations and emits proposals. It does not write into the world directly.
- `scenario` validates and serializes definitions; it does not run physics.
- `editor` edits a level definition through commands and undo/redo; it does not duplicate runtime physics.
- `ui.swing` binds user actions to application commands and renders snapshots.
- `adapter.canvas` reads immutable snapshots. It must not move objects or advance simulation time.

Do not create empty packages in advance. Add a package when a concrete class and a stable responsibility require it.

## 4. Candidate typed contracts

The first interface set should stay small:

- `Observation`: immutable, versioned information visible to one agent at one tick.
- `ActionProposal`: intent plus explicit parameters; not yet applied.
- `DecisionTrace`: strategy, candidate actions, scores/reasons and selected proposal.
- `WorldCommand`: validated command submitted to the authoritative engine.
- `WorldSnapshot`: immutable read-only state for UI, Canvas, replay and tests.
- `LevelDefinition`: authorable map/object definition, separate from a running game.
- `RunManifest`: seed, scenario, software revision, parameters and test conditions.

Use one canonical definition and adapters at boundaries. Do not define another type if the current repository already has an equivalent schema or class: compare before adding.

## 5. Java generics: use them for type safety, not as a hidden performance switch

Java generics are part of the language and compiler type system; they are not a feature to unlock. They can prevent accidental type mismatches and reduce casts. They do not automatically make algorithms faster, and Java implements generic type information primarily through type erasure.

Good candidates when a concrete need exists:

- `Codec<T>` for a typed level/snapshot serializer.
- `Result<T, E>` if multiple APIs need a consistent success/error contract.
- `Event<TPayload>` where the payload type must stay linked to an event kind.
- `List<Gem>`, `Map<EntityId, EntityState>` and other typed collections.
- bounded type parameters only where an algorithm truly requires a shared capability.

Guidelines:

- Prefer concrete domain types in public methods when they communicate intent more clearly.
- Use `? extends T` for producers and `? super T` for consumers when variance is genuinely needed (PECS).
- Avoid raw types, unchecked casts and generic APIs that leak implementation details.
- Do not make a class generic simply because it has one field or one method.
- Use enums or sealed hierarchies for a small, closed set of variants when the module's Java baseline supports them.
- Keep type parameters meaningful and few. If a reader cannot explain what a type parameter guarantees, remove it.

## 6. Migration sequence — no big-bang refactor

### Phase A — reproducible project baseline

1. Record each active Java project, source root, declared language target, build command, tests and entry point.
2. Identify which branches/PRs contain the newest tested code. Do not assume open PR code exists on `main`.
3. Ensure each project can be built from a clean checkout using documented commands.
4. Separate generated outputs, local profiles, save files and credentials from tracked sources.
5. Choose the supported JDK/toolchain per module. Do not silently raise the root Java 11 baseline.

**Exit condition:** A contributor can clone the repository, select a project and reproduce its focused build/test result.

### Phase B — one vertical slice

Use BoulderDash after reviewing/merging its existing phase chain:
1. Lock down the current behaviour with fixed-seed tests.
2. Define or reuse `WorldSnapshot`, `Observation` and `ActionProposal` contracts.
3. Separate engine state transition from agent planning and rendering.
4. Extract one cohesive package at a time; keep public APIs compatible.
5. Rerun prior regression tests after every extraction.

**Exit condition:** Same scenario/seed produces the same result; editor, agent and Canvas consume the same canonical model without copying physics.

### Phase C — build and module alignment

1. Decide and document the intended Java baseline for each active module.
2. Use Maven's aggregator/reactor only after module dependencies are known.
3. Add a parent POM and child modules in dependency order; pin compiler, test and packaging plugins centrally.
4. Add a Maven Wrapper so IDEs and CI use the same Maven version.
5. Migrate one module at a time; keep legacy Java code buildable until its replacement is verified.

**Exit condition:** A clean checkout has one documented root command for the modules intentionally included in the reactor; focused modules can still be tested independently.

### Phase D — only then broaden the architecture

Add further engines (EvoGrid, matrix core, LUMINI adapters, ecological models) only when their shared interfaces are justified by at least two real implementations and contract tests.

## 7. Automated quality gates to introduce incrementally

The goal is automation of verification, not autonomous uncontrolled refactoring.

1. **Changed-module detection:** identify which project paths changed and run only relevant checks plus shared-contract tests.
2. **Compile gate:** compile against the module's declared Java release.
3. **Regression gate:** run focused deterministic tests and existing regression suites.
4. **Contract gate:** validate JSON schemas, snapshot compatibility and typed interface assumptions.
5. **Architecture gate:** detect forbidden dependencies (e.g. domain → Swing) after package boundaries exist.
6. **Diff gate:** reject accidental generated binaries, local state files, secrets, private chat exports or huge unrelated renames.
7. **Human gate:** review diffs; manual Windows GUI checks remain explicit for UI changes.
8. **AI review:** advisory only. It can identify risks but cannot replace CI or human approval.

## 8. Next quests

| Quest | Small deliverable | Acceptance |
|---|---|---|
| **021 — IDE-first workflow** | Repository instructions, IDE/provider setup and task loop. | One agent can inspect the real checkout and report build/test commands without editing. |
| **022 — Java workspace baseline** | Machine-readable inventory of projects, JDK targets, build commands and active PR dependencies. | Clean-checkout build/test for each selected project; unresolved legacy paths explicitly listed. |
| **023 — IDE pilot** | One small bug fix or test added inside the local IDE on a feature branch. | Build passes, regression test passes, diff reviewed, no detached replacement artifact. |
| **024 — BoulderDash vertical slice** | Isolate one engine/agent boundary while preserving current behavior. | Fixed-seed regression suite and same-state replay pass. |
| **025 — Canvas/editor contract** | Reuse the canonical WorldSnapshot and command boundary. | Canvas is read-only; editor updates definitions; engine remains authoritative. |
| **026 — Java type safety** | Apply generics only where a real unsafe cast or repeated contract exists. | No raw types or unchecked casts added; type-contract tests pass. |
| **027 — Maven reactor** | Consolidate selected verified modules under a parent build. | Reproducible clean build from wrapper and CI. |

## 9. Definition of done for any refactor

A refactor is not complete because classes look more neatly separated. It is complete only when:

- observable behaviour is preserved or intentionally changed with tests;
- dependencies point in the intended direction;
- the module has one documented build/test path;
- CI passes for the target branch;
- no duplicate simulation state or engine was introduced;
- generated/local/private data stays out of Git;
- a short handoff explains the structure to the next human or AI contributor.


## 10. External engineering references

- [Java Language Specification — Packages and Modules](https://docs.oracle.com/javase/specs/jls/se25/html/jls-7.html): package and module accessibility rules.
- [Java Language Specification — Types and Type Erasure](https://docs.oracle.com/javase/specs/jls/se25/html/jls-4.html): parameterized types, compile-time well-formedness and erasure.
- [Oracle Java Generics Tutorial — Type Erasure](https://docs.oracle.com/javase/tutorial/java/generics/erasure.html): why generics provide stronger compile-time checks and how type erasure is implemented.
- [Apache Maven — Guide to Working with Multiple Modules](https://maven.apache.org/guides/mini/guide-multiple-modules.html): reactor collection and dependency-aware build ordering.
