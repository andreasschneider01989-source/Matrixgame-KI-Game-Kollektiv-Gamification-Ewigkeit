# Research → Quest → Agent Governance v0.1

**Status:** PROPOSED WORKFLOW SPECIFICATION  
**Goal:** reduce repetitive manual coordination while keeping source quality, privacy, user control and reproducibility.

## 1. End-to-end funnel

```text
Capture
  -> ResearchSignal
  -> Evidence / Claim Triage
  -> Existing Project / Concept / Quest Routing
  -> Bounded WorkPacket
  -> Specialist Research or Implementation Branch
  -> CI / Reproducibility Checks
  -> Human Review and Approval
  -> Merge / Publish / Release
  -> LearningEvidence and Session Handoff
```

A new source does not automatically create a project. The default route is WATCHLIST or BACKLOG until it has a clear connection and an actionable question.

## 2. WorkPacket contract

Each delegated task should include:

- stable `work_packet_id` and schema version;
- goal and explicit non-goals;
- source refs and required context pack;
- permitted repository paths and forbidden paths;
- dependencies and target branch;
- acceptance criteria and exact test commands;
- compute/time/token budget, clearly marked advisory unless enforced by the runner;
- output artifacts and evidence expected;
- status: PROPOSED / READY / RUNNING / BLOCKED / REVIEW / ACCEPTED / REJECTED;
- idempotency key and retry policy;
- owner/reviewer and provenance.

Do not assume that different AI providers share memory, credentials, GPU capacity, quotas or a common workspace. Pass only the smallest sufficient context pack: stable links, schemas, issues, commits, tests and selected evidence.

## 3. Agent roles

| Role | Allowed work | Boundary |
|---|---|---|
| Intake curator | Parse source metadata, create ResearchSignal drafts and identify duplicates | Cannot promote claims to fact from titles alone |
| Evidence auditor | Check provenance, transcript status, independent sources and uncertainty | Cannot silently rewrite source meaning |
| Architect | Map to existing contracts and identify reuse / duplication | Cannot create another engine without an explicit decision record |
| Implementer | Work on a bounded feature branch and permitted paths | No direct main writes; no secrets or private-data export |
| Test agent | Run deterministic tests, schema checks and benchmarks | Reports exact command, commit and result |
| Reviewer | Inspect code, evidence, safety and scope | Human review required for public merge and external effects |

## 4. Safe background automation

### GitHub Actions

Use for deterministic repository work:
- lint, build, unit and integration tests;
- JSON/JSONL schema checks;
- reproducibility fixtures;
- package validation and documentation link checks;
- scheduled reports after the workflow is merged into the default branch.

Important: GitHub's scheduled workflow event runs against the latest commit on the default branch, not a feature branch. Therefore a schedule placed only in a draft PR will not create the expected recurring background agent. Keep scheduled tasks read-only by default.

Security:
- use least-privilege workflow permissions;
- avoid `pull_request_target` unless its privileged context is genuinely required;
- never execute untrusted PR code with privileged secrets;
- pin third-party Actions to reviewed full commit SHAs or use the repository's dependency lockfile;
- keep secrets out of logs and artifacts;
- use CODEOWNERS/review for workflow changes.

### OpenAI Agents SDK

Use narrow specialist agents with tools, handoffs, guardrails, sessions and tracing. A manager agent can retain ownership while calling specialists as bounded tools; handoffs are appropriate when a specialist should own the next branch of work.

The agent's output remains a proposal. Guardrails and a deterministic validator should reject malformed or unauthorized actions. Human-in-the-loop approval is required for public writes, account actions, external messaging, data export or merges.

### Cloudflare Workflows and Durable Objects

- Workflows are a possible runtime for long-running multi-step jobs that need persisted progress, retries, waiting for events and approval pauses.
- Durable Objects are a possible coordination layer for live collaborative or multiplayer state, where several clients need one strongly consistent shared object.
- Neither should replace the domain simulation engine or the repository's canonical WorldSnapshot and event journal.

Do not adopt a new hosting stack until an actual requirement (multi-user realtime, durable asynchronous job, or public service) exists and the cost/security trade-off is documented.

## 5. PostQueue: draft-only community workflow

The PostQueue is an editorial queue, not an auto-publisher.

1. Research agent proposes one useful technical question or reproducible artifact.
2. It includes sources, context, code/test evidence and a disclosure that AI helped draft it when applicable.
3. Human contributor edits it in their own voice.
4. Human decides whether and where to post.
5. A response or contribution is linked back to a GitHub issue/PR only when relevant.

Do not automate posting, spam, unsolicited direct messages, account activity or reputation-building. The OpenAI Developer Community guidelines explicitly prohibit automated posting and spammy promotion. Prefer one concrete engineering question over repeated project pitches.

## 6. Privacy and data minimization

- No automatic mirroring of all chats, email, messaging, health, dating, contacts or personal journal content into a public repository.
- Keep private browser sources in private systems; public ResearchSignals should contain only authorized, sanitized, non-sensitive summaries.
- Record access status: public / private_authorized / unavailable / unknown.
- Record content status: full_transcript / partial_transcript / description_only / metadata_only / parsed_text / not_accessible / not_checked.
- A page being open is not proof it was read or watched.
- Do not include API keys, login codes, personal addresses, account identifiers or third-party contact data in public files.
- User permission for assistance does not grant this sandbox unrestricted access to the user's PC, devices or every connected account.

## 7. Idempotency, retries and audit

Every external or state-changing action must have:
- an idempotency key;
- explicit target and payload;
- validation before execution;
- a receipt or error;
- a retry policy that cannot duplicate a post, issue or state transition;
- a cancellation path;
- an append-only audit event.

A failed step should resume from the last verified boundary, not repeat all previous work blindly.

## 8. Forecast and calibration loop

A forecast report should not be implemented as an empty scheduled echo. Before automation, define:
- the forecast question and target variable;
- probability meaning and time horizon;
- data source, timestamp, missing-data behavior and version;
- scoring rule (e.g. Brier score for binary events);
- baseline and comparison;
- calibration sample size and uncertainty;
- human review and correction process.

Only then schedule a report. A forecast is a probabilistic statement, not a guarantee or a motivational score.

## 9. Definition of done

A research-to-quest automation slice is complete only when:
- one public or authorized source becomes a valid ResearchSignal;
- its access and transcript status are explicit;
- a claim is linked to independent evidence or remains OPEN;
- it routes to an existing project or is explicitly archived;
- a bounded WorkPacket is produced;
- tests validate the contract;
- no external action occurs without approval;
- the result and unresolved questions are saved in the handoff.

This is a proposal for a controlled automation system. It does not claim that background agents, a social publisher or a multi-provider runtime are already deployed.
