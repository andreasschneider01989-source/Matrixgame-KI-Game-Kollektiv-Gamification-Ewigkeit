-- Matrixgame relational knowledge projection v0.1
-- SQLite dialect. PROPOSED: review and back up before use.
-- This is a queryable projection of existing versioned JSON contracts, not a new canonical source of truth.
PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS schema_meta (
    meta_key TEXT PRIMARY KEY,
    meta_value TEXT NOT NULL
);
INSERT OR IGNORE INTO schema_meta(meta_key, meta_value)
VALUES ('matrixgame.knowledge_projection.schema_version', '0.1.0-proposal');

CREATE TABLE IF NOT EXISTS source_record (
    source_id TEXT PRIMARY KEY,
    uri TEXT NOT NULL,
    title TEXT,
    source_kind TEXT NOT NULL CHECK (source_kind IN ('document','conversation','code','dataset','web','measurement','other')),
    content_status TEXT NOT NULL CHECK (content_status IN ('FULL','PARTIAL','METADATA_ONLY','UNAVAILABLE')),
    data_classification TEXT NOT NULL CHECK (data_classification IN ('PUBLIC','INTERNAL','PRIVATE','SENSITIVE')),
    redistribution_status TEXT NOT NULL CHECK (redistribution_status IN ('NOT_ASSESSED','LICENSED','PERMISSION_REQUIRED','PROHIBITED')),
    retrieved_at TEXT,
    content_sha256 TEXT,
    source_version TEXT
);

CREATE TABLE IF NOT EXISTS activity (
    activity_id TEXT PRIMARY KEY,
    activity_type TEXT NOT NULL,
    started_at TEXT NOT NULL,
    ended_at TEXT,
    agent_ref TEXT,
    status TEXT NOT NULL CHECK (status IN ('STARTED','COMPLETED','FAILED','PARTIAL','CANCELLED')),
    input_ref TEXT,
    output_ref TEXT
);

CREATE TABLE IF NOT EXISTS concept (
    concept_id TEXT PRIMARY KEY,
    preferred_label TEXT NOT NULL,
    concept_type TEXT NOT NULL,
    definition TEXT NOT NULL,
    epistemic_status TEXT NOT NULL CHECK (epistemic_status IN ('OBSERVATION','DEFINITION','MODEL','HYPOTHESIS','OPEN','FICTION_GAME','SUBJECTIVE_REPORT')),
    maturity TEXT NOT NULL CHECK (maturity IN ('PROPOSED','EXPERIMENTAL','REVIEWED','CANONICAL','DEPRECATED')),
    source_id TEXT REFERENCES source_record(source_id),
    schema_version TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS lexical_entry (
    lexical_entry_id TEXT PRIMARY KEY,
    language_tag TEXT NOT NULL,
    lemma TEXT NOT NULL,
    part_of_speech TEXT NOT NULL,
    grammatical_gender TEXT,
    script_tag TEXT,
    source_id TEXT REFERENCES source_record(source_id),
    review_status TEXT NOT NULL CHECK (review_status IN ('PROPOSED','REVIEW_REQUIRED','REVIEWED','CANONICAL','DEPRECATED'))
);

CREATE TABLE IF NOT EXISTS lexical_sense (
    sense_id TEXT PRIMARY KEY,
    lexical_entry_id TEXT NOT NULL REFERENCES lexical_entry(lexical_entry_id),
    concept_id TEXT NOT NULL REFERENCES concept(concept_id),
    definition TEXT NOT NULL,
    usage_note TEXT,
    review_status TEXT NOT NULL CHECK (review_status IN ('PROPOSED','REVIEW_REQUIRED','REVIEWED','CANONICAL','DEPRECATED')),
    UNIQUE (lexical_entry_id, concept_id)
);

CREATE TABLE IF NOT EXISTS translation_candidate (
    translation_id TEXT PRIMARY KEY,
    source_sense_id TEXT NOT NULL REFERENCES lexical_sense(sense_id),
    target_sense_id TEXT NOT NULL REFERENCES lexical_sense(sense_id),
    translation_relation TEXT NOT NULL CHECK (translation_relation IN ('EQUIVALENT','NEAR_EQUIVALENT','CONTEXTUAL','CONTRASTIVE')),
    review_status TEXT NOT NULL CHECK (review_status IN ('PROPOSED','REVIEW_REQUIRED','REVIEWED','REJECTED')),
    evidence_source_id TEXT REFERENCES source_record(source_id),
    reviewer_note TEXT,
    CHECK (source_sense_id <> target_sense_id)
);

CREATE TABLE IF NOT EXISTS grammar_rule (
    grammar_rule_id TEXT PRIMARY KEY,
    language_tag TEXT NOT NULL,
    layer TEXT NOT NULL CHECK (layer IN ('ORTHOGRAPHY','PHONOLOGY','MORPHOLOGY','SYNTAX','SEMANTICS','PRAGMATICS')),
    rule_text TEXT NOT NULL,
    maturity TEXT NOT NULL CHECK (maturity IN ('PROPOSED','EXPERIMENTAL','REVIEWED','CANONICAL','DEPRECATED')),
    source_id TEXT REFERENCES source_record(source_id),
    version TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS relation_edge (
    relation_id TEXT PRIMARY KEY,
    source_concept_id TEXT NOT NULL REFERENCES concept(concept_id),
    predicate TEXT NOT NULL,
    target_concept_id TEXT NOT NULL REFERENCES concept(concept_id),
    epistemic_status TEXT NOT NULL CHECK (epistemic_status IN ('OBSERVATION','MODEL','HYPOTHESIS','OPEN','FICTION_GAME','PROJECT_DEFINITION')),
    source_id TEXT REFERENCES source_record(source_id),
    valid_from TEXT,
    valid_to TEXT,
    CHECK (source_concept_id <> target_concept_id OR predicate IN ('SELF_REFERENCE','HAS_PROPERTY'))
);

CREATE TABLE IF NOT EXISTS signal_frame (
    signal_frame_id TEXT PRIMARY KEY,
    source_id TEXT NOT NULL REFERENCES source_record(source_id),
    captured_at TEXT NOT NULL,
    modalities TEXT NOT NULL,
    content_status TEXT NOT NULL CHECK (content_status IN ('FULL','PARTIAL','METADATA_ONLY','UNAVAILABLE')),
    data_classification TEXT NOT NULL CHECK (data_classification IN ('PUBLIC','INTERNAL','PRIVATE','SENSITIVE')),
    consent_status TEXT NOT NULL CHECK (consent_status IN ('CONFIRMED','NOT_REQUIRED','NOT_CONFIRMED','REVOKED','UNKNOWN')),
    provenance_json TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS signal_segment (
    segment_id TEXT PRIMARY KEY,
    signal_frame_id TEXT NOT NULL REFERENCES signal_frame(signal_frame_id),
    segment_kind TEXT NOT NULL CHECK (segment_kind IN ('TRANSCRIPT','PROSODY_OBSERVATION','GESTURE_OBSERVATION','OTHER_OBSERVATION')),
    start_ms INTEGER NOT NULL CHECK (start_ms >= 0),
    end_ms INTEGER NOT NULL CHECK (end_ms >= start_ms),
    speaker_ref TEXT,
    speaker_attribution TEXT NOT NULL CHECK (speaker_attribution IN ('UNATTRIBUTED','PROVIDER_ASSIGNED','HUMAN_CONFIRMED','ANONYMIZED','UNKNOWN')),
    transcript_text TEXT,
    observation_text TEXT
);

CREATE TABLE IF NOT EXISTS feature_measurement (
    measurement_id TEXT PRIMARY KEY,
    segment_id TEXT NOT NULL REFERENCES signal_segment(segment_id),
    feature_name TEXT NOT NULL,
    numeric_value REAL,
    unit TEXT NOT NULL,
    method TEXT NOT NULL,
    calibration_status TEXT NOT NULL CHECK (calibration_status IN ('CALIBRATED','RELATIVE','NOT_CALIBRATED','UNKNOWN')),
    measurement_status TEXT NOT NULL CHECK (measurement_status IN ('MEASURED','ESTIMATED','MISSING','INVALID')),
    uncertainty_json TEXT
);

CREATE TABLE IF NOT EXISTS interpretation (
    interpretation_id TEXT PRIMARY KEY,
    signal_frame_id TEXT NOT NULL REFERENCES signal_frame(signal_frame_id),
    label TEXT NOT NULL,
    epistemic_status TEXT NOT NULL CHECK (epistemic_status IN ('INTERPRETATION','HYPOTHESIS','OPEN')),
    method TEXT NOT NULL,
    model_version TEXT,
    confidence REAL CHECK (confidence IS NULL OR (confidence >= 0.0 AND confidence <= 1.0)),
    limitations TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS quest (
    quest_id TEXT PRIMARY KEY,
    objective TEXT NOT NULL,
    domain TEXT NOT NULL,
    difficulty INTEGER NOT NULL CHECK (difficulty >= 0),
    language_tag TEXT NOT NULL,
    xp_correct INTEGER NOT NULL DEFAULT 0 CHECK (xp_correct >= 0),
    xp_explanation INTEGER NOT NULL DEFAULT 0 CHECK (xp_explanation >= 0),
    xp_transfer INTEGER NOT NULL DEFAULT 0 CHECK (xp_transfer >= 0),
    penalty_incorrect INTEGER NOT NULL DEFAULT 0 CHECK (penalty_incorrect = 0),
    status TEXT NOT NULL CHECK (status IN ('PROPOSED','EXPERIMENTAL','REVIEWED','CANONICAL','DEPRECATED')),
    version TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS quest_run (
    quest_run_id TEXT PRIMARY KEY,
    quest_id TEXT NOT NULL REFERENCES quest(quest_id),
    started_at TEXT NOT NULL,
    ended_at TEXT,
    agent_ref TEXT,
    seed INTEGER,
    build_ref TEXT,
    status TEXT NOT NULL CHECK (status IN ('STARTED','COMPLETED','ABANDONED','FAILED'))
);

CREATE TABLE IF NOT EXISTS quest_event (
    event_id TEXT PRIMARY KEY,
    quest_run_id TEXT NOT NULL REFERENCES quest_run(quest_run_id),
    sequence_no INTEGER NOT NULL CHECK (sequence_no >= 0),
    occurred_at TEXT NOT NULL,
    event_type TEXT NOT NULL,
    payload_json TEXT NOT NULL,
    previous_event_id TEXT REFERENCES quest_event(event_id),
    UNIQUE (quest_run_id, sequence_no)
);

CREATE TABLE IF NOT EXISTS evaluation_receipt (
    receipt_id TEXT PRIMARY KEY,
    quest_run_id TEXT NOT NULL REFERENCES quest_run(quest_run_id),
    score_value REAL,
    scoring_rubric TEXT NOT NULL,
    evaluator_ref TEXT NOT NULL,
    evidence_ref TEXT,
    review_status TEXT NOT NULL CHECK (review_status IN ('UNVERIFIED','REVIEWED','REJECTED')),
    evaluated_at TEXT NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_lexical_entry_language_lemma ON lexical_entry(language_tag, lemma);
CREATE INDEX IF NOT EXISTS idx_lexical_sense_concept ON lexical_sense(concept_id);
CREATE INDEX IF NOT EXISTS idx_translation_source_status ON translation_candidate(source_sense_id, review_status);
CREATE INDEX IF NOT EXISTS idx_relation_source_predicate ON relation_edge(source_concept_id, predicate);
CREATE INDEX IF NOT EXISTS idx_signal_segment_frame_time ON signal_segment(signal_frame_id, start_ms, end_ms);
CREATE INDEX IF NOT EXISTS idx_feature_segment_name ON feature_measurement(segment_id, feature_name);
CREATE INDEX IF NOT EXISTS idx_quest_run_agent_date ON quest_run(agent_ref, started_at);
CREATE INDEX IF NOT EXISTS idx_quest_event_run_sequence ON quest_event(quest_run_id, sequence_no);

-- Append-only history: corrections are new events, never silent edits.
CREATE TRIGGER IF NOT EXISTS quest_event_no_update
BEFORE UPDATE ON quest_event
BEGIN
    SELECT RAISE(ABORT, 'quest_event is append-only; record a correction event');
END;

CREATE TRIGGER IF NOT EXISTS quest_event_no_delete
BEFORE DELETE ON quest_event
BEGIN
    SELECT RAISE(ABORT, 'quest_event is append-only; follow the private retention policy');
END;

-- Deliberately no user table or personal identifier schema is provided.
-- Keep participant identity and sensitive data in a separate private, permission-controlled store.
