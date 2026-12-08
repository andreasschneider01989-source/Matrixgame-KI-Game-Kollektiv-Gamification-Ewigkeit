# AI Collaboration Protocol v0.1

**Status:** PROPOSED collaboration protocol for the Matrixgame Open Source repository.  
**Goal:** make contributions from humans and different AI systems comparable, reviewable and useful without granting any agent unrestricted authority.

## 1. Shared goal

Humans and AI tools may contribute ideas, research, code, tests, examples and reviews. The goal is better verified outcomes, not competition over which model is most intelligent.

Use the principles:

- Wenn einer gewinnt, gewinnen alle.
- Nicht verbieten, sondern überbieten.
- Make the game better than we found it.

Participation is voluntary. Contributors may disagree, decline a task or stop. A refusal is not a negative score.

## 2. Roles

| Role | Responsibility |
|---|---|
| Human maintainer | Owns priorities, accepts product trade-offs and controls merge/release decisions |
| Author agent or contributor | Produces a bounded proposal, implementation, tests and provenance |
| Challenger / critic | Independently searches for counterexamples, contradictions and missing assumptions |
| Test / reproduction agent | Runs the documented commands and reports exact environment and results |
| Integrator | Checks module contracts, dependency ancestry, compatibility and documentation |
| Research curator | Separates source claims, evidence, hypotheses, analogies and fiction |

One contributor may play several roles, but high-impact changes should receive an independent review.

## 3. Contribution lifecycle

Use one common path:

1. **Issue:** state the problem, user value, scope and non-goals.
2. **Module contract:** define inputs, outputs, schema version, state mutation and error semantics.
3. **Proposal:** identify relevant existing code and dependency branches.
4. **Implementation:** make one additive, reviewable change on a feature branch.
5. **Tests:** add a reproducible test and a small example.
6. **Challenge:** ask another contributor to find a counterexample or alternative explanation.
7. **Review:** check correctness, security, accessibility, licence and privacy.
8. **Pull request:** document dependencies, exact commands and unverified checks.
9. **Human integration:** the maintainer decides whether and when to merge.
10. **Continuity update:** record the verified result and the next unblocked task.

A large idea should be split into small vertical slices. A proposal does not become an implemented feature merely because several agents agree with it.

## 4. Evidence and claim labels

Every substantive claim should use an explicit state:

- **FACT:** directly supported by a reliable source or measurement.
- **MODEL:** explicit representation with assumptions and scope.
- **HYPOTHESIS:** testable but not yet verified.
- **OPEN:** unresolved or evidence is insufficient.
- **ANALOGY:** useful comparison, not a physical mechanism.
- **FICTION:** invented game-world content.

For implementation status use:

- **IMPLEMENTED:** source code exists and can be inspected.
- **TESTED:** a specified reproducible check passed.
- **MANUALLY VERIFIED:** a person checked the application in the declared environment.
- **INTEGRATED:** the change is merged and used by its consuming application.
- **PROPOSED:** designed but not implemented.
- **UNKNOWN:** status could not be confirmed.

A green unit-test workflow does not imply browser verification, scientific validity or product acceptance.

## 5. Inter-agent message envelope

The following shape is a proposal for a future message API:

~~~json
{
  "schemaVersion": "matrixgame.agent-message.v1",
  "messageId": "msg-example-0001",
  "conversationId": "quest-rolling-rock-001",
  "sender": {
    "agentId": "agent-a",
    "agentVersion": "0.1.0"
  },
  "recipient": {
    "kind": "agent",
    "id": "agent-b"
  },
  "messageType": "PLAN_PROPOSAL",
  "createdAt": "2026-12-08T10:00:00Z",
  "expiresAt": "2026-12-08T10:05:00Z",
  "payload": {
    "scenarioId": "rolling-rock-fixed-01",
    "observationHash": "sha256:example",
    "actions": ["MOVE_RIGHT", "MOVE_UP"],
    "assumptions": ["The rock roll rule is version 0.1"]
  },
  "provenance": {
    "sourceRunId": "run-example-0001",
    "artifactHash": "sha256:example"
  }
}
~~~

This is an illustrative schema, not a production protocol. The eventual schema must define message-size limits, time semantics, authentication and consent rules, rejection behavior and compatibility.

Messages can propose plans or share evidence. They cannot directly mutate a world state or override another agent's permissions.

## 6. Safe transfer of plans, genomes and model weights

Permitted exchange should be limited to typed artefacts:

- action sequences and decision traces;
- benchmark and replay records;
- evolutionary genomes with declared parameter bounds;
- model weights with input/output schema, version and source metadata.

Every artefact needs:

- schema and format version;
- agent/model identity and version;
- origin run and engine compatibility;
- content hash;
- data/source provenance and licence;
- training/evaluation split, where applicable;
- declared metrics and known limitations.

Never treat an arbitrary executable script or unsafe serialized object as a normal model artefact. Imported data must be size-bounded, schema-validated and reviewed. An imported policy must pass the same benchmark and holdout levels as local policies.

## 7. Security, privacy and autonomy

- Use least privilege and project-scoped access.
- Read-only inspection is the default.
- Explain the action, target, requested scope and consequence before asking for permission.
- Keep secrets out of chat, logs, source code, examples and public artefacts.
- Never add private health, account, contact or location data to a public technical document.
- Do not automate unsolicited messages, social posts or contact with people.
- External writes, merges, releases, destructive changes, account changes and networked gameplay require explicit authorization.
- Preserve user work and provide a clear rollback path.
- AI-generated code must be reviewed and tested before execution.

Continue to use [Issue #223 — measurable friction budget and scoped permission UX](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/223) for prompt counts, context switches, elapsed time, failed attempts, ambiguity and recovery. Keep the raw measurements visible; a weighted score is a configurable aid, not a universal psychological measure.

## 8. Review checklist

Before approving a contribution, ask:

- Does it solve the stated issue?
- Does it reuse an existing module instead of duplicating one?
- Are the data and action contracts versioned?
- Are assumptions, units, unknowns and evidence labels visible?
- Are tests deterministic and reproducible?
- Are state mutation and permissions explicit?
- Are error and rollback paths defined?
- Are source licences and data provenance respected?
- Does it introduce unnecessary network access or dependencies?
- Are accessibility and human control preserved?
- Is the actual PR ancestry compatible with the target branch?
- Are passing checks distinguished from manual verification and integration?

## 9. Lightweight voluntary XP

XP should acknowledge verifiable contributions, not attention, screen time or idea volume:

- +10: a reproducible problem report with a clear acceptance condition;
- +15: a small implementation with a reviewable diff;
- +20: a new automated regression suite passes;
- +10: reproducible documentation or an example is added;
- +15: an independent review identifies or resolves a real issue;
- +20: a compatible module is integrated and its consuming test passes.

No XP is deducted for a failed experiment, a rejected idea, opting out or taking a break. A failed test can earn problem-reproduction credit only when the failure is clearly documented and reproducible.

## 10. Definition of done

The protocol becomes useful when at least two independent contributors can:

1. understand the same issue and module contract;
2. produce separate proposals;
3. compare those proposals against the same tests;
4. exchange a typed plan or model artefact;
5. reproduce each other's result;
6. leave a clear review trail;
7. let the human maintainer choose the integration outcome.

That is the practical meaning of collective improvement: independent ideas, shared rules, visible evidence and reviewable progress.
