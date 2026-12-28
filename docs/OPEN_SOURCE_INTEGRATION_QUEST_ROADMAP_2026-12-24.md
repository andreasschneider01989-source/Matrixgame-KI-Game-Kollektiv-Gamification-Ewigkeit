# Matrixgame — Open-Source Integration Quest Roadmap

**Version:** 0.1 · **Snapshot:** 24 December 2026  
**Status:** Portfolio and planning map. It records existing work and proposed integrations; it does not claim that future tools are installed or that planned features are implemented.

## Purpose

Turn the open-source opportunities discussed on 24 December into small, reusable quests that can be found and resumed in the existing Matrixgame repository.

**North star:** a human-led development environment in which a spoken idea can become a sourced requirement, a typed plan, a reviewable code change, a tested simulation, and a useful learning experience.

We will extend existing projects rather than create a second platform. GitHub Issues remain the task ledger; pull requests contain reviewable changes; this document is the portfolio map. The living `DEVELOPMENT_ORCHESTRATION_AND_CONTINUITY.md` remains the source of truth for the current implementation order.

## 1. Working rules

- **One main quest at a time**, with at most one optional small side quest.
- Keep each work session to one visible next action and one reviewable result.
- Prefer an existing issue or pull request. Create a new issue only when a genuinely new deliverable has no existing home.
- Keep the main branch stable; use a separate branch per task or agent.
- No automatic merge, publishing, outreach, destructive action, or external resource commitment.
- Personal health, legal, appointment, and private social information stays in private tools—not this public repository.
- A paused quest has no penalty. No streaks, leaderboards, or pressure mechanics.

## 2. Quest portfolio

The order below is a **portfolio sequence**, not permission to interrupt the currently documented P0/P1 engineering stack.

| ID | Quest | Status / existing home | Outcome |
|---|---|---|---|
| Q00 | Quest Hub and contributor rules | In review in this branch | One discoverable roadmap, common instructions, and lightweight XP rules |
| Q01 | Stabilize Infinity Canvas integration | Existing PRs #168, #174, #175, #177; next issues #178, #179 | Tested snapshot/causal-graph flow and reusable controls/help |
| Q02 | IDE-first AI pair programming | Existing issue #164; Java client PR #243; Qwen handoff #145 / PR #146 | Reliable speak → plan → edit → test → diff → PR workflow |
| Q03 | Portable project knowledge and research intake | Existing issue #162 / PR #163 and issue #273 | Source-to-quest workflow with provenance and no duplicate project sprawl |
| Q04 | Model adapters and a first read-only MCP bridge | Backlog proposal; extend existing adapter design | Connect one model/tool without changing domain schemas or granting broad access |
| Q05 | Local and hosted model comparison | Under issue #164; existing Java client PR #243; Ollama experiment checkpoint there | Reproducible, bounded model comparison with measured quality, time, cost, and limitations |
| Q06 | Multi-agent game standards | Backlog proposal | Compare Matrixgame agents using PettingZoo/OpenSpiel-compatible adapters |
| Q07 | Proof-to-simulation bridge | Existing issue #271 | Link formal assumptions, Lean proofs, independent numerical tests, and Canvas evidence |
| Q08 | Research, speech, and media intake | Extend issue #273 and Research Inbox | Convert selected sources/audio into traceable learning signals |
| Q09 | 3D worlds and agent observability | Later backlog | Add 3D or tracing only when the current 2D/snapshot workflow needs it |
| Q10 | Responsible collaboration and learning quests | Extend issue #162 and existing Learning Quests | Voluntary contributions, accessible onboarding, fair attribution, and useful feedback |

### Q01 — Stabilize Infinity Canvas integration

**User story:** As a Matrixgame contributor, I want one reliable, read-only view of versioned world snapshots and causal traces, so that simulations can be inspected without the renderer silently changing physical state.

**Existing work:** [PR #168](../pull/168), [PR #174](../pull/174), [PR #175](../pull/175), [PR #177](../pull/177), [Issue #178](../issues/178), [Issue #179](../issues/179).

**Next actions:** verify live branch ancestry and CI; complete the documented browser smoke test for #177; integrate only in dependency order; then continue with #178 and #179.

**Done when:** snapshot and causal-trace fixtures load; existing Canvas controls still work; tests pass; the browser smoke test is separately recorded; imported simulation state remains read-only.

**Reward:** 20 XP for a reproducible integration slice; 5 XP for a verified review/learning note.

### Q02 — IDE-first AI pair programming

**User story:** As a developer, I want to describe a bounded change in ordinary language and review it in my actual IDE, so that I can build without repeatedly copying whole files between tools.

**Existing work:** [Issue #164](../issues/164) is the home for IDE workflow, provider-neutral agent instructions, and Java build compatibility. [PR #243](../pull/243) is an isolated Java 21 OpenAI-compatible client MVP; its GitHub Actions run reports 7/7 tests passing, while manual Eclipse import and live local-model validation remain pending. [Issue #145](../issues/145) and [PR #146](../pull/146) cover Qwen workspace handoff.

**Tool candidates:** VS Code + Cline or another verified IDE agent; Eclipse + Peon AI as an IDE-native alternative; OpenHands for isolated longer tasks; Goose/OpenCode/Aider as model-agnostic alternatives. Do not install several agents at once. Check the actual IDE/JDK compatibility and permissions first.

**Next actions:** review #243 and its existing test logs; run only the smallest pending manual check in a copied workspace/branch; compare one IDE workflow at a time. Do not repeat the paused Ollama diagnostics until a bounded test can distinguish endpoint reachability from model generation.

**Done when:** one agent reads the correct repository, proposes a plan, makes one reversible edit on its own branch, runs the relevant test, and shows a diff without storing secrets or making an automatic merge.

**Reward:** 10 XP for a verified setup check; 20 XP for a completed, tested IDE-to-PR slice.

### Q03 — Portable knowledge and research intake

**User story:** As a researcher, I want every useful article, video, or idea to be captured with source, date, evidence status, and a link to an existing quest, so that useful curiosity is preserved without opening a new project for every topic.

**Existing work:** [Issue #162](../issues/162) / [PR #163](../pull/163) define portable VisionPackages and collaboration; [Issue #273](../issues/273), [Research Inbox specification](RESEARCH_INBOX_AND_QUEST_ROUTER.md), and [Research Signal schema](../matrixgame-protocol/research-signal.schema.json) define source intake and routing.

**Tool candidates:** Firecrawl for selected web capture; GitHub for durable records; Notion as an optional view, not the canonical source of truth.

**Done when:** one real, non-sensitive source record validates; its claims have dates/statuses; it is linked to an existing quest or explicitly parked in WATCHLIST/BACKLOG; no duplicate project is created.

**Reward:** 10 XP per validated source-to-quest record; 20 XP for an end-to-end reusable intake fixture.

### Q04 — Model adapters and a first read-only MCP bridge

**User story:** As a Matrixgame user, I want to switch between hosted and local models and let them access only approved tools, so that model choice does not rewrite the simulation or weaken control.

**Design to reuse:** [Universal Canvas Interface](architecture/INFINITY_CANVAS_UNIVERSAL_INTERFACE_V0_1.md) and its capability-reporting adapter contract; LUMINI typed IR; the existing ResearchSignal and module-manifest schemas.

**Tool candidates:** MCP first; A2A only when separate agent services actually need to delegate tasks; Ollama/llama.cpp for local inference; LiteLLM only if a multi-provider gateway becomes useful.

**First slice:** one read-only capability (for example, list approved module manifests or validate a ResearchSignal fixture). No arbitrary file writes, shell access, browser sessions, or model-generated code execution.

**Done when:** the tool has a versioned schema, a narrow allowlist, deterministic validation, clear errors, audit/provenance, and tests for denied access. A human must approve any later state-changing command.

**Reward:** 20 XP for a tested read-only connector; 5 XP for a threat-model/review note.

### Q05 — Local and hosted model comparison

**User story:** As a developer, I want the same small task tested with one local and one hosted model, so that I can choose tools based on measured usefulness rather than brand or hype.

**Existing work:** issue #164 and PR #243. The repository checkpoint reports that local Ollama CLI inference with `gemma3:4b` worked, but the Java-to-Ollama call timed out and the PowerShell request was inconclusive. The standalone v0.2.0 mock client passed its tests; v0.3.0 remains unverified.

**Done when:** one bounded benchmark records model/version, prompt, hardware, latency, success criteria, exact test output, approximate cost where available, data handling, and known uncertainty. Stop if resource use makes the PC unusable.

**Reward:** 20 XP for a reproducible comparison—not for token volume or model self-ratings.

### Q06 — Multi-agent game standards

**User story:** As a game designer, I want Matrixgame agents to participate in standard multi-agent environments, so that cooperation and competition can be compared with reusable benchmarks.

**Tool candidates:** PettingZoo for multi-agent environment interfaces; OpenSpiel for game theory and strategic algorithms; BenchMARL later for reproducible MARL evaluation.

**First slice:** map one tiny turn-based or simultaneous Matrixgame scenario to an adapter and compare two simple agents. Keep Java as the authoritative game model; do not port the entire simulator to Python.

**Done when:** the adapter preserves action/observation semantics; the same seed reproduces the baseline; rewards and evaluation metrics are documented; no learning result is claimed from a single run.

**Reward:** 20 XP for a reproducible adapter and baseline comparison.

### Q07 — Proof-to-simulation bridge

**User story:** As a scientific contributor, I want a theorem's exact assumptions and formal status linked to an independent numerical experiment, so that proof, model, simulation, and empirical evidence are not confused.

**Existing work:** [Issue #271](../issues/271) and the Geodesic Observer collaboration notes.

**Tool candidate:** Lean 4 for kernel-checked formalization; Java/Python for an independent implementation; RunManifest and Knowledge Node/Evidence records for provenance.

**Done when:** one theorem is pinned to a commit and toolchain; hypotheses and axioms are recorded; a small independent numerical check is reproducible; physical interpretation remains a separate review field.

**Reward:** 20 XP for a complete proof-to-simulation evidence record.

### Q08 — Research, speech, and media intake

**User story:** As a learner, I want selected articles, videos, and spoken notes converted into concise, source-linked learning signals, so that I can learn without losing the provenance of the material.

**Tool candidates:** Firecrawl for permitted web capture; whisper.cpp for local speech-to-text; VLC for media playback. Check source and media licensing before redistribution. A transcript is a source aid, not proof.

**Done when:** one permitted audio/video source produces a timestamped transcript excerpt, claim list, source record, and link to an existing quest; inaccessible content is clearly marked rather than guessed.

**Reward:** 10 XP for a well-sourced signal; 20 XP for a reusable tested intake path.

### Q09 — 3D worlds and observability

**User story:** As a player/researcher, I want a simulation to become more explorable when 2D views stop being sufficient, so that visual complexity adds understanding rather than maintenance burden.

**Tool candidates:** Three.js for focused 3D views; Phaser for small 2D browser games; Godot only for a genuinely separate full game experience; Langfuse for agent/model traces if debugging several models becomes difficult.

**Gate:** do not add a framework just because it is available. First show which acceptance criterion the current Canvas cannot satisfy.

**Done when:** one specific user need is demonstrated in a small prototype, performance and accessibility are checked, and the canonical WorldSnapshot remains engine-neutral.

**Reward:** 20 XP for a demonstrably useful, reusable visual/observability slice.

### Q10 — Responsible collaboration and learning quests

**User story:** As a participant, I want small, voluntary quests with fair credit and clear outcomes, so that people and agents can contribute without coercion or unmanageable workload.

**Existing work:** issue #162, Learning Quests and Responsible Gamification, and the Collective Improvement Network.

**Done when:** a newcomer can select one small task, understand the expected result, contribute without sharing private data, and receive attribution; external contact and real-world commitments still require human approval.

**Reward:** 10 XP for an accepted newcomer-friendly contribution; 5 XP for a useful retrospective.

## 3. User-story and task template

Use this template when a new quest is truly needed:

```markdown
## User story
As a [person/role], I want [capability], so that [observable benefit].

## Scope / non-goals
- Included:
- Excluded:

## Acceptance criteria
- [ ] Observable result
- [ ] Test or evidence
- [ ] Privacy / permission boundary
- [ ] Documentation and reproducible example

## Dependencies
- Existing issues / PRs:
- Required tool / model / version:

## Effort
XS (10–20 min) | S (under 1 session) | M (several slices) | L (split before work)

## XP
5–20 XP according to the reward rules below.
```

## 4. Kanban and daily quest loop

**Board columns:** Inbox → Ready → Doing → Review → Done, with Paused/Blocked as explicit states. GitHub Issues are task cards; PRs are the review artifact. A native GitHub Project board can be added later if it reduces friction—this plan does not claim that a board has already been created.

**Daily loop:**
1. Pick one main quest and define a 10–25 minute next step.
2. Do one visible action; stop at a reviewable checkpoint.
3. Record what changed, tests, blockers, and the next step.
4. Optionally add one small bonus quest only when energy and time allow.

**XP rules (opt-in):**
- 5 XP — useful source captured and classified.
- 10 XP — small, accepted task or verified setup step.
- 20 XP — reproducible vertical slice with passing relevant tests.
- 5 XP — concise retrospective or correction that prevents repeat work.

XP rewards useful, verified progress—not message length, code volume, a model's confidence, or a person's worth. No streaks, penalties, debt, or loss of points. A pause is a valid outcome. Never award "verified" XP when only a proposal or generated artifact exists.

## 5. Today's project checkpoint — 24 December 2026

- [x] Review the existing quest portfolio and avoid duplicating issues #145, #162, #164, #271, and #273.
- [x] Record the existing Infinity Canvas PR chain and the Java LLM-client checkpoint.
- [x] Draft this roadmap and repository-level contributor instructions.
- [ ] Review the draft PR and merge only after human review and relevant checks.

**Quest Q00 status:** documentation slice prepared; review pending. Award 10 XP for the prepared, traceable portfolio; award the remaining 10 XP only after the PR is reviewed and accepted.

## 6. Important project boundaries

- This roadmap is an index and sequence proposal; it does not make all listed tools dependencies.
- Existing issue descriptions and PRs may be stale. Always verify their live state before implementation.
- Do not place personal medical/legal correspondence, appointment notes, or private social messages in the public repository.
- Keep facts, source reports, models, hypotheses, and fiction distinct.
- Prefer a small working system that improves the user's actual workflow over a large autonomous system that creates more work.
