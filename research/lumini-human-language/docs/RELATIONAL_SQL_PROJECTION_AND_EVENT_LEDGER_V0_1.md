# Relational SQL Projection and Event Ledger v0.1

**Status:** PROPOSED / EXPERIMENTAL  
**Storage target:** SQLite-compatible read/write projection for local Matrixgame experiments.  
**Authority:** existing JSON Schemas, ResearchSignal, Knowledge Node / Evidence, ConceptFrame, IntentFrame, Quest/Learning Record, Event Log, RunManifest and Model IR remain canonical. SQL is an indexable storage projection, not a replacement contract.

## 1. Historical SQL material found

The existing repository already contains several historical SQL proposals, including `MatrixgameKollektivKIGameChatGPTAndreasSQLUnitInfinity`, `GuteMatrixgameEveOnlinekombination...`, and other Matrixgame/Infinity Canvas fragments. They show recurring patterns worth retaining:

- entities with stable IDs and typed attributes;
- parent/child or composite relationships;
- spatial position and mass/physical state;
- evolutionary milestones and relation tables;
- aggregate queries by type and simulation domain;
- event-oriented records for reproducible changes.

These proposals are heterogeneous and use mixed SQL dialects, naming styles and assumptions. They are historical designs, not one verified, normalized production database. Several wide "universal" tables can mix measured, fictional, estimated and inferred quantities; the new projection keeps those fields typed and provenance-linked.

## 2. Design rule

**Canonical typed contracts first; SQL projection second.**

Store identity and links relationally. Keep variable or modality-specific payloads in versioned JSON where appropriate. Preserve original source pointers and content hashes; do not duplicate whole private Google Docs, provider conversations, voice recordings or health records into the public database.

The schema in `sql/matrixgame_knowledge_projection.v0.1.sql` separates:

- source and provenance;
- concepts, lexical entries, lexical senses and translations;
- grammar rules and semantic relations;
- signal frames, time segments, numeric feature measurements and interpretations;
- quests, runs, event records and evaluation receipts.

## 3. Why relational plus graph-style relations?

A relational schema supplies constraints, foreign keys, uniqueness, transactions and efficient filtering. A graph-shaped `relation_edge` table supports recursive relationships without requiring a second graph engine. Indexes should be added for actual query patterns, not speculatively on every column. If graph traversal later becomes a bottleneck, benchmark before adding another storage engine.

## 4. Event and provenance contract

Every reusable source or learning outcome should retain:

- stable ID and schema version;
- source URI or permitted local reference;
- source access level: FULL / PARTIAL / METADATA_ONLY / UNAVAILABLE;
- original and derived artifact distinction;
- timestamps and responsible process/agent reference;
- hash where permitted;
- epistemic status (OBSERVATION, DEFINITION, MODEL, HYPOTHESIS, OPEN, FICTION_GAME, SUBJECTIVE_REPORT);
- maturity status (PROPOSED, EXPERIMENTAL, REVIEWED, CANONICAL, DEPRECATED);
- licensing, consent and redistribution status.

This maps conceptually to W3C PROV: entities, activities, agents and derivation relationships. Keep raw source identity private when sharing rights or privacy require it.

## 5. Transaction and safety rules

- Enable SQLite foreign-key enforcement on every connection.
- Use prepared statements and bound parameters.
- Apply multi-row changes in an explicit transaction; rollback on any error.
- Keep event history append-only. Corrections are new events that point to the earlier event.
- Do not put personal, health, contact, account, credential, voice or neural data in public event payloads.
- Never execute SQL generated directly from a natural-language prompt. Convert requests to reviewed, parameterized query templates.
- Read-only queries are the default for external adapters. Schema migrations require review, backups and a rollback plan.
- For data erasure or privacy correction, use a separate controlled local/private retention policy; do not rely on public append-only logs for sensitive content.

## 6. Example queries

```sql
-- Reviewed lexical candidates for one concept:
SELECT le.language_tag, le.lemma, ls.definition, tc.review_status
FROM lexical_sense AS ls
JOIN lexical_entry AS le ON le.lexical_entry_id = ls.lexical_entry_id
LEFT JOIN translation_candidate AS tc ON tc.target_sense_id = ls.sense_id
WHERE ls.concept_id = :concept_id
  AND ls.review_status = 'REVIEWED'
ORDER BY le.language_tag, le.lemma;

-- Quest history with evidence receipts:
SELECT qr.quest_run_id, q.quest_id, qr.started_at, qr.status,
       er.score_value, er.review_status
FROM quest_run AS qr
JOIN quest AS q ON q.quest_id = qr.quest_id
LEFT JOIN evaluation_receipt AS er ON er.quest_run_id = qr.quest_run_id
WHERE qr.agent_ref = :pseudonymous_agent_ref
ORDER BY qr.started_at DESC;

-- Only measured acoustic features, never emotion interpretations:
SELECT sf.signal_frame_id, ss.start_ms, ss.end_ms,
       fm.feature_name, fm.numeric_value, fm.unit, fm.method
FROM signal_frame AS sf
JOIN signal_segment AS ss ON ss.signal_frame_id = sf.signal_frame_id
JOIN feature_measurement AS fm ON fm.segment_id = ss.segment_id
WHERE sf.signal_frame_id = :frame_id
  AND fm.measurement_status = 'MEASURED';
```

## 7. Acceptance criteria

- All foreign keys resolve.
- Translation records are keyed by sense, not word-form similarity alone.
- Evidence status, maturity, source access and privacy classification remain explicit.
- Event records are append-only and corrections are additive.
- Same input and schema version produce the same projection rows, excluding generated timestamps/IDs.
- A complete export can be checked against the canonical JSON records.
- No private or sensitive historical material is included in public example data.
