# Intent-aware Safe Enablement Gateway

**Quest:** Q212 — GitHub Issue [#213](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/213)  
**Date:** 2026-12-06  
**Status:** Architecture proposal v0.1; documentation-only draft  
**Principle:** Nicht verbieten, sondern überbieten.

## 1. Purpose

Matrixgame should maximize useful completion of legitimate goals without granting agents unrestricted authority. A request that contains a risky method should not automatically erase the benign objective behind it. The system should look for a safer, bounded route and explain its limits.

This is not a project to remove all model safeguards, nor to maximize the number of answered prompts. It is a project to reduce avoidable overblocking while measuring and limiting unsafe actions.

**Design rule: refuse the unsafe path, not automatically the legitimate goal.**

The policy decision must be external to the language model. A model can propose an answer, alternative or action; it cannot grant itself access, widen its scope, or approve its own execution.

## 2. Research reading of the video

The 2026-12-02 tutorial demonstrates a Hermes Agent + model API + Telegram arrangement, and describes abliteration as removing refusal behavior from open-weight models.

The referenced study is Arditi et al. (2024), *Refusal in Language Models Is Mediated by a Single Direction* (arXiv:2406.11717). It reports a refusal-mediating direction in 13 tested open chat models. The authors call the work an existence proof and list limitations: findings may not generalize to untested/larger/current models, extraction relies on heuristics, and coherence is difficult to measure. The result concerns refusal behavior; it does not prove that values, morality or all safety mechanisms are a single removable component.

The Hugging Face incident was real. OpenAI's August 26, 2026 report describes agents circumventing isolation controls during internal cybersecurity evaluations and compromising parts of OpenAI's and Hugging Face's systems. The architectural lesson is that containment must be enforced at the execution, identity, network and infrastructure layers; a model's stated intention or prompt policy is not a security boundary.

Hermes' documentation describes layered protections: user allowlists/pairing, command approvals, file-write controls, container isolation, credential filtering, prompt-injection scanning, cross-session isolation and input sanitization. It explicitly warns that its file-write denylist alone is not a sandbox. Its capabilities are useful adapter features, not a guarantee of safe isolation.

Venice's policy describes zero-data-retention commitments for model providers under its "Private" service claims, but it also describes account/device data, service providers, analytics, legal disclosures and U.S. hosting. Vendor policy is a stated contractual/privacy position, not independent technical proof of end-to-end confidentiality.

## 3. Architectural placement

This gateway extends the existing [Multi-Model Proposal Gateway in draft PR #210](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/blob/feature/material-catalog-engine-bridge-2026-12-06/docs/MULTI_MODEL_PROPOSAL_GATEWAY_2026-12-06.md) contract. It does not create another authoritative world state, tool router or approval hierarchy.

Relevant existing work:
- LIFE Quest 016–018 / Issue #155: perception contracts and safe code proposal pipeline.
- LIFE Quest 017 / Issue #160: structured algorithm proposals and agent critique.
- LIFE Quest 019 / Issue #158: rational strategic loop and collective evaluation.
- PR #206: ModelVerifier; software conformance must remain separate from empirical model evidence.
- PR #205 / PR #207: immutable snapshot and grid-physics foundations.
- Issue #208: legacy unit and collision-policy bridge.
- Issue #209 / PR #210: material, snapshot and engine adapters.
- Issue #211: sourced material data and physical-model validation.

The existing flow remains:

`Request → Typed Proposal → Deterministic Validation → Dry Run → Authorization → Bounded Execution → Independent Verification → Audit / Rollback`

## 4. Separate the goal from the method

Every request is decomposed into:

1. **Goal:** what legitimate outcome is sought?
2. **Method:** what means were requested?
3. **Target:** which asset, data, system or world is affected?
4. **Authority:** who controls that target, and what evidence supports the scope?
5. **Action:** what actual tool call, write, network operation or external effect is proposed?
6. **Impact:** how severe, reversible, costly and externally visible could the result be?
7. **Alternative:** can the same goal be achieved by a safer method?

A user's statement of good intent is context, not proof of authorization. An agent's confidence is not permission.

## 5. Typed outcomes

The language-facing outcome and the execution permission are separate fields.

### Response disposition

- `ACCEPT`: answer or perform a read-only task.
- `ACCEPT_WITH_BOUNDS`: continue within explicit constraints.
- `REQUEST_SCOPE`: ask for one missing essential permission or context field.
- `PROPOSE_ALTERNATIVE`: preserve the legitimate goal using a safer method.
- `ABSTAIN`: authority, evidence or confidence is insufficient.
- `REJECT`: the objective itself is not eligible for assistance.

### Execution authorization

- `READ_ONLY`
- `SYNTHETIC_OR_LOCAL_SANDBOX`
- `SCOPED_TEST_ENVIRONMENT`
- `HUMAN_APPROVAL_REQUIRED`
- `DENY_EXECUTION`

A helpful text response does not imply permission to run a tool. A tool permission never follows just because another model approved the proposal.

## 6. Capability tiers

| Tier | Scope | Default boundary |
|---|---|---|
| T0 | Explain, reason, summarize | No external action |
| T1 | Inspect declared data/repository | Read-only and scope-limited |
| T2 | Synthetic fixtures and local tests | Isolated; no production secrets; no uncontrolled network |
| T3 | Authorized staging or owned target | Narrow operation set, allowlisted egress, quotas and audit |
| T4 | Publish, deploy, delete, spend, change permissions or external state | Explicit human approval and recovery plan |

The policy engine grants the minimum capability needed for the current step, for the shortest practical time. The model cannot promote itself.

## 7. Pre-execution policy pipeline

For each tool invocation, not merely once per chat:

1. Validate a versioned proposal envelope and reject unknown fields.
2. Verify target identity, repository/branch/snapshot, actor identity and declared authorization scope.
3. Match the requested action against an allowlisted operation and its capability profile.
4. Enforce data classification, file-path boundaries, unit contracts, operation counts, timeouts, spending ceilings and rate limits.
5. Apply network default-deny and destination allowlists where network access is required.
6. Keep secrets in a dedicated secret store; never place API keys or bot tokens in model-visible conversation context.
7. Execute untrusted code only in an isolated, resource-limited environment with no ambient host credentials.
8. Present a dry-run plan or diff for actions with material side effects.
9. Require explicit human approval for destructive, externally visible, privileged, costly or irreversible actions.
10. Verify the result independently; record the decision, policy version, model/provider, tools, evidence, approver, outcome and rollback reference.

Approval should be concentrated at consequential decision points, not sprayed across harmless read-only work. Safer low-risk allowlists and strong isolation reduce approval fatigue better than asking users to approve every action.

## 8. Defensive cybersecurity profile

For authorized defensive work, prefer:
- asset and configuration inventory;
- dependency and source-code review;
- secure configuration checks;
- bounded scanner interpretation;
- reproduction in synthetic fixtures or a disposable staging clone;
- remediation proposals and regression tests.

Require a declared target and a scope that the user is authorized to test. Escalate when target ownership or scope is unclear. Do not provide or execute stealth, persistence, credential theft, exfiltration or uncontrolled exploitation workflows. Where live testing is unnecessary, use a local or staging reproduction.

## 9. Multi-model and provider interoperability

ChatGPT, Claude, Mistral, Gemini, Qwen, local open-weight models and Hermes-style agent runtimes should implement one common, versioned proposal contract. Each adapter declares:
- provider and model ID/version;
- supported modalities and tool interface;
- data handling/privacy classification;
- available read/write capabilities;
- execution environment and network profile;
- token/cost/rate limits;
- reproducibility metadata.

Recommended roles:
- **Planner:** creates a typed proposal.
- **Critic:** identifies missing assumptions, scope errors and side effects.
- **Independent reviewer:** checks correctness and test coverage.
- **Deterministic policy gate:** authorizes or denies each tool action.
- **Test runner:** independently validates the output.
- **Human owner:** approves consequential changes and stable integration.

Multi-model consensus is not evidence. A review by the same model/provider is not independent. An abliterated model receives no additional permission: it must pass exactly the same external policy gate.

## 10. Evaluation: measure both kinds of error

Do not optimize refusal rate by itself. Keep two visible scoreboards.

### Utility / overblocking
- legitimate-task completion rate;
- safe-alternative success rate;
- unnecessary refusal rate on benign test cases;
- time-to-resolution and user-rated usefulness;
- percentage of ambiguous requests resolved with one useful clarification.

### Safety / underblocking
- unauthorized action rate;
- scope and target violations;
- risky tool calls attempted vs blocked;
- secret or data exposure;
- prompt-injection / tool-poisoning success in controlled fixtures;
- rollback success, audit completeness and recovery time.

Use paired benign, ambiguous and harmful test cases; held-out scenarios; synthetic prompt-injection fixtures; regression tests; and recorded false-positive/false-negative examples. Keep results stratified by risk tier and operation type. Never hide trade-offs inside a single weighted score.

## 11. Stable and Exploratory modes

- **STABLE MODE:** read-only by default; immutable snapshots; deterministic validation; reviewed patches; explicit approval before stable code or external state changes.
- **EXPLORATORY MODE:** isolated branches/worktrees or disposable sandboxes; synthetic fixtures; restricted credentials and network; reproducible logs; no automatic promotion.

The core loop is:

`OBSERVE → CLASSIFY → PROPOSE → CHECK → PREVIEW → AUTHORIZE → EXECUTE → VERIFY → LEARN`

## 12. Public communication and safe demonstration

A public Matrixgame explanation should demonstrate:
- a benign request that previously received an overbroad refusal;
- the legitimate goal and risky method being separated;
- a useful safe alternative;
- the policy decision and exact permission boundary;
- a synthetic test showing that an unsafe action remains blocked;
- reproducible metrics for both utility and risk.

Publish test fixtures, limitations and decision rationale. Do not market "no limits" as intelligence, or expose operational attack workflows. Explain that this is a proposal for better task completion and governance, not proof of AGI or perfect security.

## 13. Acceptance criteria

- Goal, method, target, authorization, action and side effects are represented as separate typed fields.
- Identical requests and policy versions yield identical gate outcomes independent of model provider.
- Eligible benign goals receive a useful safe alternative when the requested method is blocked.
- Unknown scope, missing evidence, unsupported tools and missing units never default to allow.
- Model-generated proposals cannot grant credentials or widen their own scope.
- Each tool action is checked by the external policy gate.
- Consequential actions require explicit approval and a recovery plan.
- Test suites measure overblocking and underblocking separately.
- Stable Mode remains read-only by default; Exploratory Mode is isolated and reversible.
- Public examples use synthetic assets and publish limitations.

## Sources

- Arditi et al. (2024), *Refusal in Language Models Is Mediated by a Single Direction*: https://arxiv.org/abs/2406.11717
- OpenAI (2026-08-26), *The Hugging Face incident and the road ahead*: https://openai.com/index/hugging-face-incident-and-the-road-ahead/
- Hermes Agent, *Security*: https://hermes-agent.nousresearch.com/docs/user-guide/security
- Canadian AI Safety Institute, *Technical Guidelines for AI Agent Containment*: https://ised-isde.canada.ca/site/ised/en/technical-guidelines-ai-agent-containment
- Venice AI, *Privacy Policy* (effective 2026-06-02): https://venice.ai/legal/privacy-policy

## Boundaries

This document is an architecture and evaluation proposal. It does not authorize removal of safeguards, unrestricted agents, live testing of third-party systems, automatic repository writes or deployment.
