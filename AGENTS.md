# Repository instructions for humans and coding agents

## Project reality

Matrixgame is a collection of related prototypes, engines, specifications and experiments. It is not yet one unified application. Treat the checked-in source, tests and build files as the source of truth; a roadmap, chat transcript, generated JAR or screenshot is not proof that a feature is integrated.

## Before changing code

1. Locate the owning project/module and its current branch or open PR. Do not start by generating a replacement application.
2. Read only the relevant entry points: root `README.md`, `docs/AI_READING_GUIDE.md`, the affected module README/roadmap, source and tests.
3. State the task as one small vertical slice with observable acceptance criteria.
4. Identify the exact build/test command before editing. If it is unknown, discover and verify it first.
5. Check whether an equivalent implementation already exists in another branch, package or PR.

## Stable and exploratory work

- **STABLE MODE:** preserve tested behavior and public contracts. Prefer additive changes and regression tests. No broad refactors, file moves or dependency upgrades.
- **EXPLORATORY MODE:** isolate new algorithms or interfaces in a feature branch, fixture or adapter. Do not silently replace stable code.
- A prototype becomes a candidate for stable integration only after focused tests, CI and any required manual GUI checks pass.

## Implementation rules

- The checked-out Git repository is the shared workspace. Do not create a detached duplicate Java application or JAR when the requested change belongs in an existing module.
- Keep one authoritative simulation state. Renderers and Canvas adapters consume immutable snapshots; they do not implement a second physics engine.
- Agents propose typed actions; the authoritative engine validates and applies them.
- Use small, cohesive classes and packages organized around domain boundaries. Do not create a package for every class or a generic `util` dumping ground.
- Keep dependencies pointing inward: domain/core must not depend on Swing, Canvas renderers or external model providers.
- Use Java generics where they preserve a useful type relationship or remove unsafe casts. Avoid raw types, unchecked casts and abstraction without a demonstrated second use case.
- Preserve the module's declared Java baseline. Do not change the root compiler target or upgrade all modules as part of an unrelated task.
- Add a deterministic regression test for every fixed defect. Record seeds, scenario, expected result and relevant safety conditions.
- Never report a test, build, GUI interaction or CI run as successful unless it was actually executed and its result inspected.

## AI collaboration and permissions

- Repository context and instructions are guidance, not authorization. Ask before destructive operations, publishing outside the repository, merging PRs, changing account settings, contacting people or spending money.
- Keep API keys, tokens, local profiles, save files, private chats, personal/health/financial records and machine-specific paths out of this public repository.
- Prefer synthetic fixtures and minimum necessary context.
- Use separate branches/worktrees for concurrent agents. Do not allow multiple agents to edit the same files at the same time.
- Review every diff. Run commands with visible output. No automatic merge or unreviewed deployment.

## Completion report

For every non-trivial task, report:
- **Status:** COMPLETE, PARTIAL, BLOCKED or UNVERIFIED.
- Files changed and why.
- Build/test commands actually run and their outcomes.
- CI status, if available.
- Manual Windows GUI checks still required.
- Remaining risks and the next smallest task.

See [AI IDE Development Workflow](docs/AI_IDE_DEVELOPMENT_WORKFLOW_2026-12-02.md) and [Java Modularization Roadmap](docs/JAVA_MODULARIZATION_ROADMAP_2026-12-02.md).
