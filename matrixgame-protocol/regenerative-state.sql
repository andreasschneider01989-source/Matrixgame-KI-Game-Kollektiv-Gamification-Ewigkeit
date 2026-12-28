-- SQLite-compatible reference schema for static model manifests and dynamic state.
-- Runtime events are append-only. Prototype schema only; no deployed service is implied.
PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS model_manifest (
    model_id TEXT NOT NULL,
    model_version TEXT NOT NULL,
    domain TEXT NOT NULL,
    model_status TEXT NOT NULL CHECK (model_status IN ('PLANNED','PROTOTYPE','IMPLEMENTED','TESTED','VERIFIED')),
    artifact_ref TEXT NOT NULL,
    assumptions_json TEXT NOT NULL DEFAULT '[]',
    source_refs_json TEXT NOT NULL DEFAULT '[]',
    created_at TEXT NOT NULL,
    visibility TEXT NOT NULL CHECK (visibility IN ('PUBLIC','PRIVATE','RESTRICTED')),
    PRIMARY KEY (model_id, model_version)
);

CREATE TABLE IF NOT EXISTS runtime_aggregate (
    aggregate_id TEXT PRIMARY KEY,
    model_id TEXT NOT NULL,
    model_version TEXT NOT NULL,
    scale TEXT NOT NULL,
    data_classification TEXT NOT NULL CHECK (data_classification IN ('PUBLIC_SYNTHETIC','PRIVATE_NON_SENSITIVE','RESTRICTED')),
    created_at TEXT NOT NULL,
    FOREIGN KEY (model_id, model_version) REFERENCES model_manifest(model_id, model_version)
);

CREATE TABLE IF NOT EXISTS runtime_event (
    event_id TEXT PRIMARY KEY,
    aggregate_id TEXT NOT NULL,
    sequence_number INTEGER NOT NULL CHECK (sequence_number >= 1),
    event_type TEXT NOT NULL,
    occurred_at TEXT NOT NULL,
    recorded_at TEXT NOT NULL,
    payload_json TEXT NOT NULL,
    schema_version TEXT NOT NULL,
    source_ref TEXT,
    actor_ref TEXT,
    idempotency_key TEXT,
    visibility TEXT NOT NULL CHECK (visibility IN ('PUBLIC','PRIVATE','RESTRICTED')),
    FOREIGN KEY (aggregate_id) REFERENCES runtime_aggregate(aggregate_id),
    UNIQUE (aggregate_id, sequence_number)
);
CREATE UNIQUE INDEX IF NOT EXISTS ux_runtime_event_idempotency ON runtime_event(idempotency_key) WHERE idempotency_key IS NOT NULL;
CREATE INDEX IF NOT EXISTS ix_runtime_event_aggregate_time ON runtime_event(aggregate_id, occurred_at);

CREATE TABLE IF NOT EXISTS state_snapshot (
    snapshot_id TEXT PRIMARY KEY,
    aggregate_id TEXT NOT NULL,
    sequence_number INTEGER NOT NULL CHECK (sequence_number >= 0),
    state_json TEXT NOT NULL,
    schema_version TEXT NOT NULL,
    code_version TEXT NOT NULL,
    created_at TEXT NOT NULL,
    checksum_sha256 TEXT,
    visibility TEXT NOT NULL CHECK (visibility IN ('PUBLIC','PRIVATE','RESTRICTED')),
    FOREIGN KEY (aggregate_id) REFERENCES runtime_aggregate(aggregate_id),
    UNIQUE (aggregate_id, sequence_number)
);

CREATE TABLE IF NOT EXISTS validation_run (
    run_id TEXT PRIMARY KEY,
    model_id TEXT NOT NULL,
    model_version TEXT NOT NULL,
    code_version TEXT NOT NULL,
    input_manifest_json TEXT NOT NULL,
    seed TEXT,
    result_status TEXT NOT NULL CHECK (result_status IN ('PASS','FAIL','INCONCLUSIVE','NOT_RUN')),
    result_manifest_json TEXT NOT NULL,
    executed_at TEXT NOT NULL,
    FOREIGN KEY (model_id, model_version) REFERENCES model_manifest(model_id, model_version)
);

CREATE TABLE IF NOT EXISTS checkpoint_result (
    checkpoint_id TEXT PRIMARY KEY,
    aggregate_id TEXT NOT NULL,
    sequence_number INTEGER NOT NULL,
    checkpoint_name TEXT NOT NULL,
    passed INTEGER NOT NULL CHECK (passed IN (0,1)),
    recoverable INTEGER NOT NULL CHECK (recoverable IN (0,1)),
    safety_critical INTEGER NOT NULL CHECK (safety_critical IN (0,1)),
    conflict_of_interest INTEGER NOT NULL CHECK (conflict_of_interest IN (0,1)),
    note TEXT NOT NULL DEFAULT '',
    evidence_refs_json TEXT NOT NULL DEFAULT '[]',
    FOREIGN KEY (aggregate_id) REFERENCES runtime_aggregate(aggregate_id)
);
