# Matrixgame — Multi-agent collaboration playbook

**Date:** 2026-12-06  
**Status:** PROPOSED WORKFLOW  
**Purpose:** coordinate human review, ChatGPT, Mistral Vibe, Claude Code, Google Colab and future tools without losing provenance or control.

## 1. One shared project, separate responsibilities

The repository is the durable shared workspace. Model chats and IDE sessions are temporary workspaces that contribute proposals, patches, tests or reviews.

| Participant / tool | Best role | Expected artifact |
|---|---|---|
| Project owner (human) | Vision, priorities, product decisions, consent/data permissions, final acceptance and merge | Approved Quest, acceptance decision, merge |
| ChatGPT | Research synthesis, architecture, source comparison, contracts, test design, integration review and cross-model handoff | Architecture notes, issue/PR reviews, source register, acceptance tests |
| Mistral Vibe | Coding-agent implementation, repository exploration, bounded refactors, tests and PR preparation | Feature branch, changed files, commands/results, PR |
| Claude Code / VS Code agent | Independent implementation or critical review in the IDE, debugging, test expansion and diff review | Separate branch or review findings |
| Google Colab | Python experiments, data inspection, visual analysis, reproducible notebooks and exploratory statistical tests | Versioned `.ipynb`, pinned environment, inputs/outputs and run notes |
| Open-source contributors | Independent source checks, domain expertise, bug reports, reproducibility and documentation | Small issues, tests, review comments and PRs |

The roles are recommendations, not assumptions that each tool has identical permissions or access. Confirm the active account, repository, branch, runtime and permissions before asking an agent to make changes.

## 2. Shared truth and handoff

The GitHub repository is the persistent coordination point:

- **Issue:** one bounded goal, scope, non-goals, dependencies and Definition of Done.
- **Branch:** one isolated contribution, preferably one agent or human owner at a time.
- **Pull request:** reviewable change, tests, limitations and dependencies.
- **Source files and schemas:** canonical project contracts.
- **Run manifest:** exact model/data/code versions, parameters, seed policy, input hashes and outputs.
- **Cross-model handoff:** current state, paths, branch, commit, test command, results, unknowns and next smallest task.

Do not rely on chat history as the only project memory. Update the handoff document when branches, dependencies, tests or implementation status change.

## 3. Safe parallelism

Parallelize independent work, not edits to the same files.

Good parallel tasks:
- Agent A researches and records dataset sources and licences.
- Agent B reviews the data schema for missing units, time fields and privacy boundaries.
- Agent C implements a small adapter on a separate branch after the contract is agreed.
- A different model reviews the adapter and proposes adversarial tests.
- The human chooses which proposals to accept.

Avoid:
- Multiple agents pushing to the same branch or editing the same canonical schema simultaneously.
- Automatic merges based on model agreement.
- Sharing API keys, passwords, private health records or confidential material in prompts, issues or notebook output.
- Treating model output, generated citations or test claims as verified until checked.

Every change should have a named owner, source branch, clear diff, test result and rollback path.

## 4. Recommended tool routing

### GitHub — persistent source of truth
Use issues for tasks, feature branches for implementation and draft PRs for review. Keep PRs small and stacked only when the dependency is real and explicit. Merge order must follow the dependency graph. A PR that requires files from another unmerged PR must either be based on that branch or be self-contained with an approved fixture; do not silently depend on files absent from its base branch.

### Mistral Vibe
Vibe Code supports repository exploration, file edits, shell commands, tests and pull-request preparation under the configured permissions. It can work through the VS Code extension/CLI or a managed GitHub sandbox. Use one bounded task per session and check the resulting diff, commands, tests and GitHub attribution before accepting it.

### VS Code and Claude Code
Use the IDE for direct source navigation, build/test/debug cycles and diff inspection. VS Code supports multiple agent harnesses and lets the user compare changes and review agent edits. The agent should first inspect an unfamiliar codebase without editing; use a plan or approval mode for high-impact tasks; review every modified file before commit.

### Google Colab
Use Colab for exploratory Python work, dataset profiling, statistical tests and visualizations. A notebook is an experiment record, not the permanent runtime. Colab runtimes can time out and may be terminated; persist notebooks, requirements, data references, source snapshots and final outputs in the repository or another approved durable store. Never store secrets or private health data in notebook outputs.

### ChatGPT and other review models
Use ChatGPT for research and integration design, another model for independent critique, and a human for prioritization and acceptance. A reviewer should inspect source files and test results rather than merely endorse the author's summary.

## 5. Standard cross-model task prompt

Every task sent to a coding agent should include:

1. Repository and target branch.
2. Issue/PR and exact file paths.
3. Goal, user story and non-goals.
4. Existing contracts that must not be changed.
5. Allowed capabilities (read, edit, shell, network, dependencies).
6. Test commands and acceptance criteria.
7. Required outputs: commit/PR, changed-file list, test logs, limitations and handoff.
8. Explicit instruction not to claim tests or actions that were not run.

A reviewer prompt should ask for:
- correctness and contradictions;
- interface and schema compatibility;
- data provenance, licence and privacy;
- edge cases and negative tests;
- reproducibility and test coverage;
- implementation/evidence status;
- smallest corrective patch.

## 6. Review gates

Before a change can be merged:

- The branch targets the intended base and includes no unrelated files.
- Source code and schemas are inspected, not only the PR description.
- Build, unit tests, integration tests and relevant manual checks are reported separately.
- A generated or changed dataset has provenance, licence, source date, units, scope and hash.
- Sensitive data is excluded or appropriately restricted.
- Model facts, model assumptions, hypotheses and fiction are kept distinct.
- A second reviewer has checked material changes.
- The project owner approves the merge.

A passing test proves that tested behavior matches the tested contract; it does not prove that a scientific model describes the world. Agreement among multiple models is not independent empirical evidence.

## 7. Immediate routing for the current Matrixgame queue

1. **Runtime foundation:** continue Issue #194 — Scenario IR import/export, editor and validated adapter to the canonical Universal Grid Lab action resolver.
2. **Documentation and contracts:** review PR #195, including multiscale cognition and real-world data contracts.
3. **Read-only catalog viewer:** review PR #201, stacked on #195.
4. **Real-world data pipeline:** use Issue #200 only after the runtime contract is stable; begin with one low-risk public time-series source.
5. **Colab notebook:** create a reproducible exploratory notebook from the approved data contract, then promote tested logic into a reusable Python package.
6. **IDE implementation:** use one agent for the focused code task and another for review; do not let both independently rewrite the same files.

## 8. Current access and verification boundary

A browser tab being visible does not automatically mean it can be read or controlled by every connected tool. In the 2026-12-06 session, GitHub and the Mistral conversation were readable; the open Colab, Qwen and VS Code Marketplace tabs were not readable through the available browser access. Do not claim that those pages, runtime sessions or local IDE projects were inspected or executed.

**Principle:** many models may contribute; one versioned repository, explicit contracts, reproducible tests and human review keep the work coherent.


### Google Colab + Gemini
- Colab is well suited to exploratory Python, data profiling, reproducible notebooks and visual checks. Its notebooks are `.ipynb`; notebook files can be stored in GitHub, while the VM execution environment is temporary.
- Google's Colab FAQ states that VMs can be deleted after idle periods and that free runtimes may run for at most 12 hours depending on availability and usage. Runtime availability and limits vary; do not treat a running kernel as durable storage.
- Google announced notebook-level Gemini Custom Instructions and Learn Mode in Colab on 2026-04-08. Use Learn Mode for step-by-step explanation and Custom Instructions to keep the Matrixgame conventions visible in the notebook.
- Save source URLs, schema versions, package hashes, environment details and results back to GitHub. Never store API keys or private/restricted health records in notebooks or outputs.



## 9. Current product documentation links and caveats

- **Mistral Vibe Code:** official docs describe read/write filesystem access, shell and configurable tools; it can work through the VS Code extension, local CLI or a managed GitHub sandbox and can prepare pull requests. Approval policies and permissions remain important: https://docs.mistral.ai/vibe/code
- **Mistral Vibe in VS Code:** the extension uses the Vibe agent and adds editor context such as active file, selection, diffs and source control: https://docs.mistral.ai/vibe/code/vs-code-extension
- **VS Code agent harnesses:** VS Code currently documents the Copilot, Claude and Codex harness workflows and built-in Ask / Plan / Agent roles where available. Which agents appear depends on harness and setup: https://code.visualstudio.com/docs/agents/run/agent-harnesses
- **VS Code mixed-harness sessions:** using related Copilot and Claude sessions together is documented as experimental and may change or be removed. Do not make the project workflow depend on it: https://code.visualstudio.com/docs/agents/run/sessions/manage-sessions
- **VS Code diff review:** review all saved and unsaved agent edits, including terminal/script changes; do not rely only on the list shown by a particular agent: https://code.visualstudio.com/docs/agents/run/review-code-edits
- **Colab runtime:** Google says VMs may be deleted after idle time and are subject to max lifetime and changing resource limits; free runtimes may run for up to 12 hours depending on availability and usage. Notebooks are downloadable as `.ipynb`: https://research.google.com/colaboratory/faq.html
- **Gemini in Colab:** Google's 2026-04-08 announcement describes notebook-level Custom Instructions and Learn Mode for step-by-step coding guidance: https://blog.google/innovation-and-ai/technology/developers-tools/colab-updates/

These capabilities and availability can change. Verify the actual installed harness, account permissions and connection state in the user's environment before assigning work. The project docs describe the intended workflow, not a claim that all tools are connected to one another.
