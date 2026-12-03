# Matrixgame — IDE-first AI Pair Programming Workflow

**Quest:** LIFE Quest 021 · **Date:** 2026-12-02  
**Status:** Proposed workflow; setup must still be verified on the user's Windows machine.  
**Principle:** One Git checkout, one authoritative codebase, the IDE and its terminal, tests on every small change.

## 1. The problem this workflow fixes

Repeated browser-chat code generation created detached source files and JARs. Those artifacts were useful experiments, but they were not automatically connected to the repository's existing classes, open PR branches, test suites or Canvas integration. That allowed versions to drift and made the user manually compare, copy, import, launch and retest files.

The better loop is:

```text
spoken idea / short prompt
        ↓
IDE agent reads the actual repository
        ↓
small plan + affected files + acceptance test
        ↓
human checks the plan
        ↓
agent edits the current feature branch
        ↓
IDE terminal builds and tests the same checkout
        ↓
diff + test report + human review
        ↓
commit → GitHub PR → CI → review / merge
```

The IDE, local filesystem and Git branch are the working environment. Browser chat remains useful for research, design, explanations and cross-source synthesis, but should not be the default place to generate replacement copies of code already in the repository.

## 2. Distinguish the IDE products

These names are easy to confuse:

- **Visual Studio** is Microsoft's full IDE.
- **Visual Studio Code (VS Code)** is a separate, lighter editor with a strong Java extension ecosystem.
- **Eclipse** is the existing Java IDE path already represented by project metadata in the open Personal Future Quest PR #126.

The current official Mistral Vibe setup documentation describes a **VS Code extension**. Do not assume that the same extension runs inside classic Visual Studio. Mistral Code Enterprise is listed as deprecated in favour of Vibe.

### Practical options

| Option | What it provides | Important limit |
|---|---|---|
| **Mistral Vibe for VS Code** | Coding agent in the same workspace; active-file and selection context; file edits and review controls; local agent workflow. | Current installation guide is for VS Code. Authentication and API access depend on Mistral account/configuration. |
| **Continue for VS Code / JetBrains** | Open-source IDE assistant; supports multiple model providers including Mistral; configurable rules and model roles. | Mistral API access/key may be separately billable. A Codestral key and general Mistral API key are not interchangeable. |
| **OpenAI Codex IDE extension** | IDE-side context, edits and review in supported editors such as VS Code-compatible editors; selected IDE integrations are also documented. | Check current account/IDE eligibility before relying on it; it is not a universal plugin for every IDE. |
| **Aider CLI** | Git-aware terminal pair programming; repository map; multiple model providers; testing/linting loop. | More terminal-oriented; a secondary option, not required for the first IDE pilot. |
| **Eclipse** | Existing Java project workflow; the repository already contains an Eclipse import/JAR PR. | AI-agent integrations vary by provider; confirm the chosen extension before changing IDEs. |

### Recommended low-friction path

1. **Do not uninstall or abandon Eclipse.** PR #126 already contains an Eclipse project setup and a Java 17 build workflow. Its Windows GUI/import check is still recorded as pending.
2. If the Mistral installation the user already has is in **VS Code**, pilot Mistral Vibe in a separate clone/worktree of this repository. Install the Java Extension Pack so the IDE can import Maven/Java projects, run tests and debug.
3. If the current Mistral installation is inside **classic Visual Studio**, treat it as a different integration. For the documented Mistral Vibe path, install VS Code separately rather than assuming compatibility.
4. Keep one primary checkout per active task. Do not let Eclipse and VS Code silently edit the same working directory at the same time.
5. Only after a short pilot succeeds should the repository add workspace-specific launch/build settings.

## 3. Setup checklist for a VS Code pilot on Windows

1. Install a supported JDK required by the target module and verify `java -version`.
2. Install VS Code.
3. Install **Extension Pack for Java** (Java language support, project manager, debugger and test runner).
4. Open the repository folder that contains the relevant `pom.xml` or module build script. Let the Java project import finish.
5. Switch Java support to **Standard** mode when full dependency resolution, build, test and debug support is needed. Lightweight mode is useful for browsing but does not provide the full build/debug experience.
6. Install **Mistral Vibe** from the official VS Code extension publisher, authenticate using the current official instructions, and open the project workspace.
7. Trust the repository only after reviewing its `AGENTS.md`. A project-level instruction file can affect agent behaviour.
8. Keep credentials in the operating-system credential store or the provider's supported secret mechanism. Never paste API keys into a source file, prompt saved in Git, `.env` committed to the repo, issue or PR.
9. Verify the setup with a read-only task first: ask the agent to identify the active module, its Java baseline, build command and one test. Confirm the answer against the files.
10. Then make one tiny test-backed edit on a feature branch.

Official setup references are listed in [References](#9-references).

## 4. The speak → build loop

Use a compact prompt; the user should not need to dictate Java code.

### Prompt A — inspect only

```text
Read AGENTS.md and the relevant module instructions.
Do not edit files yet.
Find the existing implementation for: <feature>.
Report:
1. source-of-truth files,
2. existing tests,
3. exact build command,
4. smallest safe implementation plan,
5. risks and anything uncertain.
```

### Prompt B — implement one slice

```text
Implement only the approved plan.
Preserve existing public behaviour.
Add a deterministic regression test for: <observable behaviour>.
Do not create a replacement application or move packages.
Run the module's build and relevant tests.
Show the diff and report any test you could not run.
```

### Prompt C — independent review

```text
Review the current diff as a separate reviewer.
Do not edit files.
Look for broken invariants, duplicated logic, unsafe state changes,
missing tests, dependency direction violations and regressions.
Return findings ordered by severity with file and line references.
```

### Suggested voice workflow

Speak the goal and expected result, not a long speculative implementation. For example:

> "When the agent sees a boulder above a gem, it should test whether it can dig both side corridors, move around the boulder, push it safely, collect the gem and continue. Add a regression test using a fixed level and seed. Do not change the editor."

This is enough to start codebase inspection. The coding agent should ask only for a genuinely necessary missing decision.

## 5. Multi-agent collaboration without conflicting edits

Use roles, not several agents editing the same files concurrently:

- **Planner (read-only):** locates existing code, drafts plan and acceptance tests.
- **Implementer (write):** edits one branch/worktree and runs the tests.
- **Reviewer (read-only):** challenges the implementation and checks the diff independently.
- **Verifier (tool-driven):** reruns build, unit/regression tests and reports artifacts/CI.

If agents work in parallel, assign separate issues, branches or worktrees. Integrate their proposals through a reviewed change; never merge overlapping unreviewed edits automatically.

## 6. Build and verification contract

Every task must name a build path before coding. The project currently contains multiple build baselines; see [Java Modularization Roadmap](JAVA_MODULARIZATION_ROADMAP_2026-12-02.md).

For each change, preserve evidence:

- branch and base commit;
- module and Java target;
- scenario/fixture and random seed, if applicable;
- exact build and test commands;
- pass/fail counts and full failing test names;
- CI run URL and status, if available;
- manual Windows GUI verification as **PENDING** until the user actually performs it.

Compilation is not GUI verification. A synthetic self-test is not a user acceptance test. A successful PR workflow on one branch is not proof that another branch contains the same changes.

## 7. Reduce friction deliberately

- One task per branch; aim for a small, reviewable diff.
- Reuse existing classes, snapshots, interfaces, schemas and tests before adding new ones.
- Prefer one command to run the focused module's tests; add convenience scripts only after the actual module path is stable.
- Keep a short hand-off note in the PR: what changed, how to run it, what remains.
- Do not require the user to repeatedly download and import new JARs for routine code iteration.
- Produce a runnable JAR only when packaging itself is part of the task.
- Give the user a meaningful play/demo checkpoint after a verified increment, not a long chain of speculative refactors.

Track whether the workflow improves by measuring time from request to first passing test, repeated manual file transfers, duplicate implementations, reopened regressions and missing GUI verifications. Do not turn these metrics into pressure or a judgement of the user's productivity.

## 8. Provider and privacy boundaries

- Model provider choice is replaceable; project instructions and build contracts should remain provider-neutral.
- An IDE agent may have access to the local workspace and shell. Review proposed commands and file edits.
- Do not expose personal material from historical transcripts, local game profiles, health/administrative records, credentials or other private files.
- Keep API-key material out of Git. Public repository status does not make private information safe to publish.
- The user reviews diffs and approves commits/PRs. No agent merges to `main` or publishes external messages by default.

## 9. References

- [Mistral Vibe — install and authenticate in VS Code](https://docs.mistral.ai/vibe/code/vs-code-extension/install-authenticate)
- [Mistral Vibe — use editor context and review actions](https://docs.mistral.ai/vibe/code/vs-code-extension/work-with-extension)
- [Mistral Vibe — overview and available surfaces](https://docs.mistral.ai/vibe/code)
- [Continue — Mistral model provider](https://docs.continue.dev/customize/model-providers/more/mistral)
- [Continue — project rules](https://docs.continue.dev/customize/deep-dives/rules)
- [OpenAI Codex — IDE extension](https://learn.chatgpt.com/docs/ide)
- [Aider — documentation and IDE/Git workflows](https://aider.chat/docs/)
- [VS Code — Java project management](https://code.visualstudio.com/docs/java/java-project)
- [VS Code — testing Java](https://code.visualstudio.com/docs/java/java-testing)
- [VS Code — Java extensions](https://code.visualstudio.com/docs/java/extensions)
