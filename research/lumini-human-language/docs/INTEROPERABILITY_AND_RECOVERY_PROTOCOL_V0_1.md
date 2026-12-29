# LUMINI × Matrixgame — Interoperability, Signals and Recovery v0.1

**Date:** 2026-12-25  
**Status:** PROPOSED / EXPERIMENTAL  
**Placement:** additive proposal in the LUMINI human-language branch; no canonical protocol or engine changed.

## 1. Purpose

Connect Notion, GitHub, Google Docs/Drive, Google Meet, Calendar, browser tabs, local files and language-model providers without forcing them into one application or granting them equal authority.

**Design rule: one shared vocabulary, several bounded adapters, one traceable event format, and explicit permission checks.**

This proposal reuses existing repository contracts:

- matrixgame-protocol/research-signal.schema.json for newly discovered sources;
- the Knowledge Node / Evidence Schema and Universal Knowledge Engine for claims, concepts, evidence and typed links;
- LUMINI ConceptFrame for interpreted meaning;
- LUMINI IntentFrame for a user's intended operation;
- existing Action, Model IR, RunManifest and Event Log contracts for validated execution and reproducibility.

It does not add a second knowledge engine, compiler, game-state schema, quest engine or simulator.

## 2. Source-of-record map

| System | Best role | Do not treat it as |
|---|---|---|
| GitHub | Canonical versioned code, schemas, tests, issues, review decisions and release history | An automatically shared memory of every LLM |
| Notion | Human-readable project cockpit, synthesis, navigation, decisions and working notes | Canonical executable code or a substitute for tests |
| Google Docs / Drive | Historical source documents, original transcripts and working papers | A stable machine interface when only a partially rendered browser page is available |
| Google Meet | Meeting speech transcript and meeting context, subject to feature availability and consent | A verified record of every gesture, emotion, speaker identity or chat message |
| Google Calendar | Event time, participants and links; read access is sufficient for most indexing | Permission to edit, invite or cancel events |
| Browser tabs | Temporary discovery and user-controlled working surface | Durable storage or proof that all page content was retrieved |
| LLM providers | Candidate summaries, extraction, translation, critique and proposals | Independent evidence merely because several models agree |
| Local files / offline workbench | Private drafts, raw logs, tests and resilient offline work | A public dataset unless deliberately reviewed and exported |

A public GitHub artifact must contain only material authorized for redistribution, with provenance, license and privacy review. Keep personal notes, raw private transcripts, health information, contact details, account identifiers and credentials outside public repositories.

## 3. Adapter lifecycle

Every external source is handled in a bounded pipeline:

1. **Discover** — capture only the explicitly selected tab, document, event or source.
2. **Read** — record whether content is full, partial, metadata-only or unavailable.
3. **Normalize** — convert to a versioned ResearchSignal or SignalFrame without deleting the original.
4. **Validate** — check schema, source access, dates, duplicates, privacy class and provenance.
5. **Interpret** — extract claims and candidate concepts with explicit epistemic labels.
6. **Route** — link to an existing quest or backlog item; do not create a new project automatically.
7. **Approve** — require explicit human approval for consequential writes, publication, meeting actions or game-state mutations.
8. **Store and synchronize** — commit versioned public-safe assets to GitHub; keep private source material in its permitted location.
9. **Recover** — retry only idempotent operations, preserve checkpoints, report partial completion and resume from the last verified step.

The existing ResearchSignal v1.0 remains the source-discovery envelope. SignalFrame v0.1 is an optional detailed representation for multimodal or timestamped observations, not a replacement for ResearchSignal.

## 4. SignalFrame: observed signal is not interpreted meaning

A SignalFrame describes what a source actually yielded before semantic interpretation.

- **Text:** exact words, source language, transcript confidence if provided, timestamp and correction history.
- **Speaker attribution:** an opaque local speaker reference, attribution status and source. A displayed speaker label is not automatically a verified identity.
- **Audio/prosody:** only measured or provider-supplied features such as pitch range, speaking rate, pause duration or overlap, with units and extraction method.
- **Visual/gesture cues:** optional, only when purpose, access and consent justify processing. Prefer a neutral observable description; do not identify people or infer sensitive traits.
- **Affect interpretation:** a separate, optional hypothesis tied to source segments and a model/version. It must remain HYPOTHESIS, OPEN or INTERPRETATION, never a fact, diagnosis or stable personality attribute.
- **Human correction:** preserve original output, corrected value, who confirmed it (role rather than public identity where possible), timestamp and reason.

A useful speech notation therefore has separate layers:

~~~text
[signal.audio.transcript] speaker_ref=spk_02 time=00:04.120..00:06.800
surface="Let's compare both models."

[signal.audio.prosody] speaker_ref=spk_02
speech_rate=... unit=word/min method=provider_or_measurement

[interpretation.affect] target=segment_17
label=possible_uncertainty status=HYPOTHESIS model=... confidence=UNKNOWN

[meaning.concept-frame] status=UNRESOLVED
[request.intent-frame] operation=learning.compare approval=NOT_REQUIRED
~~~

These are illustrative layer labels, not canonical LUMINI grammar. ConceptFrame records meaning; IntentFrame records intended operation. Neither is executable code.

## 5. Google Meet and Calendar: current integration boundary

Google's built-in Meet Transcripts feature is available only in supported Workspace editions and environments. The documented workflow is Meeting tools → Transcribe → Start transcription. Google states that the transcript contains spoken words only; meeting chat is not included. It is saved in the organizer's Google Drive under the **Google Meet** folder and is attached to the Calendar event. Google also documents participant-visible capture indicators and consent controls that administrators may require.

Therefore:

- Do not install an unidentified browser extension merely to obtain a basic Meet transcript.
- Check the exact extension name, publisher, requested permissions, privacy policy and data-retention terms before any optional installation.
- Do not assume speaker attribution, emotion recognition or full audiovisual understanding from the existence of a transcript.
- Obtain appropriate participant consent and respect workspace controls before capturing or redistributing meeting material.
- Prefer the native transcript export and source link; store only a selected, minimized digest in the public research archive.
- Calendar read-only access is the preferred starting point. Do not request event-write or full-calendar permissions unless a specific approved workflow requires them.

Official references:
- Google Meet transcripts: https://support.google.com/meet/answer/12849897
- Google Drive export: https://developers.google.com/workspace/drive/api/reference/rest/v3/files/export
- Google OAuth scopes: https://developers.google.com/identity/protocols/oauth2/scopes

Account-specific feature availability and permissions must be checked in the actual account; this proposal does not assert that a particular Meet edition or extension is enabled.

## 6. Adapter registry

The registry records each adapter's purpose, current evidence-based availability, data types, permitted direction, authentication scope, data classification and failure behavior.

Recommended principles:

- Read-only by default.
- Narrowest available OAuth/API scope.
- Separate read, draft, write and publish permissions.
- No credential or token storage in repository examples.
- Human approval for destructive, public or consequential actions.
- Idempotency key and source version for retried writes.
- Bounded retries; a timeout must not trigger duplicate calendar events, comments or issues.
- Offline queue for safe local work; explicit conflict review on synchronization.
- The adapter reports UNAVAILABLE, PARTIAL or NOT_RUN instead of fabricating success.

Machine-readable registry schema and sample entries are in schemas/adapter-capability-registry-v0.1.schema.json and examples/adapter-capability-registry.v0.1.json.

## 7. Reducing flow resistance without turning people into metrics

In Matrixgame, rho should first describe **task/process friction**, not a person's worth, intelligence, health or emotional state.

Prefer a vector of observable friction signals:

- context switches required to finish one task;
- failed or partial source retrievals;
- clarification loops caused by ambiguous instructions;
- retries and duplicate writes avoided by idempotency;
- unresolved dependencies and blocked handoffs;
- time to recover from a failed browser or tool operation.

Any composite score must publish its formula, weights, sample size, uncertainty and domain. Do not infer mental state from browser activity, typing speed, voice pitch or a single facial expression. Personal cognitive or health information remains private and opt-in.

Recovery design:
- checkpoint long tasks by source group and completed stage;
- avoid opening or parsing dozens of large tabs in one unbounded request;
- cap per-source payload and summarize with source references;
- never close or refresh a document with unsaved edits;
- on a darkened page, first test whether a modal/overlay is open; preserve the tab and unsaved content before restarting;
- record last successful source, last successful commit and next safe action;
- on failure, return a compact handoff instead of repeating all prior output.

## 8. Proposed adapter map for the current tool landscape

These are design classifications, not claims that all adapters are currently connected to this session.

| Adapter | Default operation | Data produced | Failure/recovery rule |
|---|---|---|---|
| GitHub | Read; create feature-branch draft after review | Code, schema, tests, PR, CI result | Preserve branch and PR; never merge automatically |
| Notion | Read current page; append reviewed synthesis | Human-readable context and navigation | Append targeted section; preserve unrelated blocks |
| Google Docs/Drive | Read/export selected user-authorized documents | Source text plus title, revision/date and access state | Mark browser-only/partial retrieval; use authorized Drive export where available |
| Google Meet | Native transcript only when enabled and consented | Timestamped speech text | No extension by default; do not infer missing modalities |
| Google Calendar | Read-only event metadata | Event time, source link and attachment reference | No event edits without explicit approval |
| Browser | Read selected tabs in bounded batches | Ephemeral source snapshot | Keep user tabs intact; checkpoint and resume |
| LLM provider | Candidate extraction / comparison / critique | Attributed proposal with model and source coverage | Compare against primary sources; do not treat consensus as truth |
| Local/offline | Save drafts and event records | Private JSON/JSONL and tests | Queue safe changes; sync after validation |

## 9. Small quests for implementation

| Quest | Task | Acceptance criterion |
|---|---|---|
| Q1 — Adapter map | Validate the registry and identify read/write boundaries | Every adapter has status, scope, data class and failure plan |
| Q2 — Source continuity | Turn one selected Google Doc into a ResearchSignal | Preserve source URL, title, access/content status and provenance |
| Q3 — Transcript precision | Convert a synthetic meeting transcript to SignalFrame | Speaker labels stay unverified until human confirmation; no affect fact is emitted |
| Q4 — Meaning bridge | Map a corrected utterance to ConceptFrame then IntentFrame | Meaning and intent remain separate; no execution path is added |
| Q5 — Recovery drill | Simulate partial retrieval, timeout and duplicate retry | Checkpoint resumes; an idempotency key prevents duplicate writes |
| Q6 — Flow audit | Count task friction signals for one opt-in workflow | Metrics describe the process, not the person; formula and limits are visible |

Suggested gamification: +10 for a correct extraction, +5 for a clear explanation, +15 for a successful transfer, +10 for a sourced correction, +15 for a reproducible regression fix. Hints and incorrect attempts receive no penalty. XP is feedback on learning actions, not a measure of truth or human value.

## 10. Scientific and standards boundary

- JSON Schema validates record shape; it does not prove a statement true.
- W3C PROV-O is a suitable provenance vocabulary for entities, activities and agents: https://www.w3.org/TR/prov-o/
- Google Docs export is an authorized API pathway where appropriate; a browser-rendered page may expose only partial text.
- An LLM's interpretation is a generated claim, not an independent measurement.
- Prosody features are measurable signals; emotion labels are interpretations and may be unreliable across speakers, contexts and cultures.
- Mimik and gestures are context-sensitive. Preserve an observation and alternative interpretations instead of forcing a single meaning.
- A successful transcription is not a complete record of a meeting and does not itself verify speaker identity, intent, consent beyond the applicable UI/workspace process, or factual correctness.

## 11. Current implementation state

**This document and its examples are proposals.** They specify contracts and review quests; they do not install browser extensions, connect a Calendar, enable Meet transcription, read all Google Docs, or create a live multimodal service.

First implementation target: validate the registry and one synthetic SignalFrame, then add a small adapter that imports one explicitly selected source into the existing Research Inbox. Keep all personal meeting data private and out of the public example set.
