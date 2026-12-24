# Qwen Coder and Multi-Agent Workspace Handoff

**Status:** setup protocol / not yet verified against the open Qwen Coder tab  
**Related quest:** #145  
**Repository:** Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit

## 1. What is known

The browser tab inventory showed:
- Qwen Coder: `https://coder.qwen.ai/`
- Qwen chat: `https://chat.qwen.ai/`
- A Colab notebook titled `Qwen Code 01.12.2026.ipynb`

The connected browser service returned the tab titles and URLs, but failed when reading the page contents. Therefore, no claim is made that Qwen has opened this repository, created a workspace, authenticated to GitHub, or committed code.

## 2. Workspace is not the same as repository access

A workspace/project view can organize prompts, files or sessions without necessarily providing:
- a persistent filesystem,
- a terminal with Git,
- a clone of this GitHub repository,
- write permissions to the remote,
- a durable branch/commit workflow.

Before asking an agent to edit code, verify all five capabilities in the actual workspace UI. If one is missing, use the workspace for analysis/review and keep Git operations in a verified local or connected development environment.

## 3. Safe connection checklist

1. Open the Qwen Coder workspace and identify the visible project/repository name.
2. Verify the exact remote URL is this repository; do not infer it from a prompt.
3. Verify the checked-out branch and working directory.
4. Verify the file tree contains the expected project files.
5. Verify Git status before editing; preserve pre-existing uncommitted changes.
6. Create a dedicated branch for the Qwen task.
7. Make one small change, inspect the diff, run the relevant tests, commit and push.
8. Verify the commit and branch on GitHub before asking another agent to continue.
9. Open a pull request; do not write directly to `main`.

Do not paste personal access tokens, browser cookies, session URLs, SSH private keys or passwords into chat prompts or notebooks. Use the platform's official authorization flow when available.

## 4. Multi-agent contract

| Role | Responsibility |
|---|---|
| User | Chooses goals, approves integration and resolves design trade-offs |
| ChatGPT | Architecture, bounded implementation, tests, documentation and review |
| Qwen Coder | Independent implementation/review on a separate branch |
| GitHub | Shared source of truth for branches, commits, issues and PRs |

Rules:
- One agent owns a branch at a time.
- Do not edit the same file concurrently.
- Every handoff names the branch, commit SHA, changed files, tests and open risks.
- A reviewer does not overwrite the author's branch.
- Merge only after review and required tests.

## 5. Matrixgame-specific boundaries

- Java BoulderDash `GameModel` remains the simulation authority.
- WorldSnapshot is a versioned, read-only exchange contract.
- Infinity Canvas may inspect, select, annotate and plan against snapshots; it must not silently mutate canonical simulation coordinates.
- Strategic route previews are explicitly heuristic until validated against actual game rules.
- Existing zoom/pan, import/export and tested simulation behavior are protected.
- New structures are additive. Do not delete existing project data or rewrite Git history as part of this workflow.

## 6. Handoff template

```text
Agent:
Task / issue:
Repository:
Branch:
Base branch:
Starting commit:
Changed files:
Commit SHA:
Tests run and results:
Manual checks:
Known limitations:
Next safe action:
```

## 7. First verification task

Use a harmless documentation-only test branch. Add one short line to a new scratch document, run no source-code changes, push and verify the exact commit in GitHub. Then open a draft PR and confirm the workspace can reopen the same branch. Remove nothing; the scratch artifact can remain until reviewed.

**Current state:** protocol documented; Qwen workspace access and GitHub write capability remain unverified.
