---
name: Matrixgame engineering rules
---

Use the repository-root `AGENTS.md` as the shared project contract. For IDE tasks, also consult `docs/AI_IDE_DEVELOPMENT_WORKFLOW_2026-12-02.md`; for package or build changes, consult `docs/JAVA_MODULARIZATION_ROADMAP_2026-12-02.md`.

- Work in the current Git checkout and branch. Never make a detached replacement for code that already exists.
- Inspect existing source, tests, build files and open PR context before proposing a new class or package.
- Start with a read-only plan. Change only the approved scope.
- Keep stable code and exploratory experiments separate. Avoid mass renames, broad module moves or version upgrades without a dedicated quest.
- Run the exact module build and regression tests; report commands and real results. Never claim GUI verification unless it was performed.
- Keep the GameModel/engine authoritative. Agents propose actions; Canvas adapters read snapshots.
- Use Java generics only when they provide a meaningful type-safety contract. Avoid raw types and unchecked casts.
- Do not add credentials, personal records, private chats, local profiles or machine-specific files to this public repository.
- Show a focused diff and request human review. Do not merge or publish elsewhere without approval.
