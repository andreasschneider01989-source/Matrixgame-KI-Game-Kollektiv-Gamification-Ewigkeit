# Matrixgame Interaction Layer — Voice, Chat and Quest Actions

**Version:** 0.1.0  
**Date:** 2027-01-01  
**Status:** PROPOSED DESIGN / ACCEPTANCE SPECIFICATION  
**Implementation status:** PLANNED. This document does not claim that a unified voice/chat runtime, speech interface, or action router is already implemented.

## 1. Purpose

Matrixgame should let a person learn, play, research and build through several accessible interaction surfaces without creating separate, contradictory versions of the project state.

The first target is a shared response model with two coordinated renderers:

1. **Read-aloud / voice surface:** calm, speakable language, paced in short segments, with explicit support for equations, code, sources and pause points.
2. **Chat / visual surface:** concise text, structured evidence, links, status, and clear next actions.

A third layer exposes optional, permission-aware actions: save a quest, inspect a source, run a test, update a project card, or propose a code change. The interface must distinguish a suggestion from an executed action.

The principle is:

> One shared state. Two readable surfaces. Explicit actions. Verifiable progress.

## 2. Design constraints

- **One source of truth:** voice and chat are generated from the same versioned response and project state.
- **No invented completion:** planned, prototyped, implemented, tested and verified are separate software states.
- **Evidence awareness:** FACT, MODEL, HYPOTHESIS, OPEN and FICTION describe claim type, not implementation progress.
- **Human control:** external writes, publication, invitations, sharing, purchases, and irreversible operations require explicit approval.
- **Privacy by default:** personal notes and personal learning signals stay private unless the user deliberately shares them.
- **Accessible pacing:** a user can choose short, standard or detailed output; pause, repeat, slow down, skip, or resume.
- **No coercive gamification:** no penalty for missed sessions, no reward for time spent online, and no score that purports to measure human worth.
- **Portable contracts:** stable IDs, JSON/JSONL events, documented schemas and links to source artifacts.

## 3. Shared response contract

A response should be represented once, then rendered for the selected surface.

~~~json
{
  "schema_version": "matrixgame.interaction-response/0.1.0",
  "response_id": "response.example.001",
  "session_id": "session.example",
  "language": "de",
  "mode": "learn",
  "title": "Die nächste überprüfbare Verbesserung",
  "claim_status": "MODEL",
  "implementation_status": "PLANNED",
  "summary": "Ein kurzer, verständlicher Einstieg.",
  "segments": [
    {
      "id": "seg.001",
      "kind": "speech",
      "text": "Wir beginnen mit einem kleinen, überprüfbaren Schritt.",
      "pause_after": true
    },
    {
      "id": "seg.002",
      "kind": "equation",
      "text": "rho equals mass divided by volume.",
      "display": "rho = m / V",
      "pronunciation": "Rho ist Masse geteilt durch Volumen."
    }
  ],
  "evidence": [],
  "source_refs": [],
  "quest_refs": [],
  "action_proposals": []
}
~~~

This is an illustrative contract, not a deployed schema. The formal JSON Schema and validation tests are a later implementation step.

### Required semantics

- \`claim_status\` uses FACT, MODEL, HYPOTHESIS, OPEN or FICTION.
- \`implementation_status\` uses PLANNED, PROTOTYPE, IMPLEMENTED, TESTED or VERIFIED.
- \`segments\` preserve the authored order and stable IDs.
- \`source_refs\` and \`evidence\` identify where claims came from.
- \`action_proposals\` describe possible work; they do not prove that the action occurred.

## 4. Read-aloud and voice surface

### 4.1 Narration behavior

The read-aloud renderer should:

- Prefer short sentences and one main idea per segment.
- Put the key point before technical detail.
- Explain symbols in words before or after showing the equation.
- Introduce abbreviations only after spelling them out once.
- Use explicit spoken descriptions for equations, units, code, tables and links.
- Read a concise explanation of code first; offer literal token-by-token reading only as a separate mode.
- Include natural pause points after a decision, question or completed step.
- Avoid reading raw Markdown syntax, hidden metadata, long URLs or decorative symbols aloud.

### 4.2 Playback controls

The minimum interaction set is:

- Play / pause / resume.
- Repeat this segment.
- Previous / next segment.
- Slower / normal / faster.
- Short / standard / detailed narration.
- Show the matching text while speaking.
- Stop playback without losing the current chat or quest state.

Playback position should be stored as a segment ID, not as a fragile character offset.

### 4.3 Equations and scientific notation

For every equation, provide both a visual and a spoken representation.

Example:

- Display: \`rho = m / V\`
- Speak: “Rho ist gleich Masse geteilt durch Volumen.”
- Units: “Kilogramm pro Kubikmeter.”
- Meaning: “Die Dichte beschreibt, wie viel Masse in einem bestimmten Volumen enthalten ist.”

The renderer must not silently omit an equation or its units. If a symbol cannot be pronounced reliably, the output should include a plain-language reading.

### 4.4 Code and technical logs

A code block should not be treated as ordinary prose. Provide three explicit choices:

1. **Explain:** describe what the code does and why it matters.
2. **Read literally:** speak identifiers, operators and punctuation in a predictable mode.
3. **Inspect visually:** show the original code with copy and source-location controls.

For a test log, speak the result first, then the failing test name and relevant diagnostic. Never claim that a test passed unless a recorded execution result supports it.

## 5. Chat surface

The chat renderer should be optimized for scanning and action.

A standard ChatCard contains:

- A short title.
- A one- or two-sentence summary.
- The most important current status.
- A small number of evidence/source references.
- One recommended next action.
- Optional expandable detail: explanation, assumptions, files, tests and history.

The chat surface may show compact action controls such as:

- Explain this.
- Read aloud.
- Open source.
- Save as quest.
- Add to project board.
- Run or inspect tests.
- Compare alternatives.

These controls are action proposals until accepted and successfully executed. The interface must then show the result, failure or remaining blocker.

## 6. Permission-aware action contract

An action proposal should make its side effects visible.

~~~json
{
  "action_id": "action.example.001",
  "kind": "create_project_item",
  "target": "monday:board:project-pipeline",
  "summary": "Create a project card for the verified workbench milestone.",
  "side_effect": "external_write",
  "requires_confirmation": true,
  "status": "PROPOSED",
  "idempotency_key": "project-card.example.001"
}
~~~

Suggested action states:

- PROPOSED
- AWAITING_APPROVAL
- APPROVED
- EXECUTING
- SUCCEEDED
- FAILED
- CANCELLED

The action router must:

- Show the target and proposed changes before an external write.
- Ask for approval when the operation changes an external system.
- Avoid duplicate items on retries by using an idempotency key where supported.
- Report partial success honestly.
- Never imply that a background action will complete later unless an actual scheduled automation was created and verified.
- Keep publication, public sharing, invitations and destructive actions behind stronger confirmation.

## 7. Quest and game loop

A quest is a small, voluntary unit of useful progress:

1. **Observe** — identify a question, bug, source or opportunity.
2. **Choose** — select one achievable next action.
3. **Build** — produce a small artifact, explanation or test.
4. **Verify** — compare the result with explicit acceptance criteria.
5. **Reflect** — record what changed and what remains uncertain.
6. **Continue or pause** — choose the next quest without penalty.

A portable quest record should include:

- Stable quest ID and title.
- Objective and prerequisites.
- Claim and implementation status.
- Source links and provenance.
- Steps and estimated effort range.
- Observable deliverable.
- Acceptance criteria and test evidence.
- Optional collaborators and roles.
- Reflection and next quest.

Learning points may reward reproducible work, explanations, useful reviews, teaching and verified improvements. They must not be awarded merely for message volume, agreement with an AI, or time spent online.

## 8. Shared state and event model

The interaction layer should reuse existing Matrixgame contracts rather than invent a parallel simulation engine.

- Read the current project/quest state from the authoritative source.
- Preserve stable project, item, concept, source and quest IDs.
- Record user-visible actions as append-only events where practical.
- Produce human-readable text and machine-readable JSONL from the same event.
- Keep the renderer read-only with respect to simulation state.
- Link every test result to the commit, version, environment and command that produced it.

A future simulation connection should use the existing WorldSnapshot and RunManifest direction. Voice, chat and canvas are views of one state; none may silently create a different physics or game state.

## 9. Modes and output profiles

The first interaction modes should be explicit and mutually understandable:

| Mode | Primary purpose | Default response |
|---|---|---|
| PLAY | Make a game decision | Scene, choices, result and next move |
| LEARN | Understand a concept | Plain explanation, example and one check |
| BUILD | Create or modify an artifact | Small plan, file/task output and acceptance criteria |
| RESEARCH | Inspect claims and sources | Evidence status, assumptions, gaps and links |
| REVIEW | Check a change | Diff, tests, risks and decision needed |

Each mode can render as voice or chat without changing the underlying claim or project status.

## 10. First MVP: one end-to-end vertical slice

Keep the first implementation deliberately narrow:

**MVP-0**
1. Define and validate the interaction response schema.
2. Create one sample response containing prose, an equation, a code explanation and a source link.
3. Render it as a clean chat card.
4. Render the same ordered segments as a plain-text read-aloud script.
5. Export the same response and action events as JSONL.
6. Test that both renderers preserve all segments and source references.
7. Demonstrate one permission-gated action in a non-destructive test environment.

Do not begin with live speech recognition, multiplayer voice, autonomous agents or a complex notification system. Those features should follow only after the shared response and action contracts are stable.

## 11. Acceptance criteria

The MVP is acceptable when:

- The same response ID and source data feed both chat and read-aloud.
- No authored prose, equation, unit or source reference disappears from either output.
- Code can be explained, read literally or inspected visually.
- A user can pause, repeat and resume at a stable segment.
- An external write cannot execute before required approval.
- Retries do not create duplicate project items in the tested integration.
- Every reported test result points to a recorded run.
- FACT, MODEL, HYPOTHESIS, OPEN and FICTION remain distinguishable.
- Personal data is not copied into public research artifacts by default.
- A user can stop, change mode or leave a quest without penalty.

## 12. Reuse map

This specification extends, rather than replaces:

- [Infinite Canvas, Dual Interface and Quality Model](INFINITE_CANVAS_DUAL_INTERFACE_AND_QUALITY_MODEL_2026-11-11.md)
- [Learning Quests and Responsible Gamification](LEARNING_QUESTS_AND_GAMIFICATION.md)
- [Universal Knowledge Engine](UNIVERSAL_KNOWLEDGE_ENGINE.md)
- [Knowledge Node and Evidence Schema](KNOWLEDGE_NODE_AND_EVIDENCE_SCHEMA.md)
- [Development Orchestration and Continuity](DEVELOPMENT_ORCHESTRATION_AND_CONTINUITY.md)
- [Matrixgame Infinity Simulation Lab staged roadmap](../modules/infinity-simulation-lab/0.1.0/ROADMAP.md)

The next engineering decision is to agree the minimal response schema and build a text-only reference renderer before connecting external speech or chat services.
