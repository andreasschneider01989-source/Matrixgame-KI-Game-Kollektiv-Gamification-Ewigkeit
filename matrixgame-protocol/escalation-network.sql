-- Matrixgame Collective Escalation Network (SQLite-compatible DDL)
-- Store only redacted summaries and references. Keep private evidence in user-controlled storage.
PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS escalation_case (
  case_id TEXT PRIMARY KEY,
  domain TEXT NOT NULL CHECK (domain IN ('GENERAL','TECHNICAL','PLATFORM_ACCOUNT','EDUCATION','EMPLOYMENT','CONSUMER','LEGAL','HEALTH','SAFETY','RESEARCH')),
  title_redacted TEXT NOT NULL DEFAULT '',
  summary_redacted TEXT NOT NULL DEFAULT '',
  private_record_ref TEXT,
  impact_level INTEGER NOT NULL CHECK (impact_level BETWEEN 1 AND 5),
  complexity_level INTEGER NOT NULL CHECK (complexity_level BETWEEN 1 AND 5),
  uncertainty_level INTEGER NOT NULL CHECK (uncertainty_level BETWEEN 1 AND 5),
  safety_critical INTEGER NOT NULL DEFAULT 0 CHECK (safety_critical IN (0,1)),
  rights_impact INTEGER NOT NULL DEFAULT 0 CHECK (rights_impact IN (0,1)),
  conflict_of_interest INTEGER NOT NULL DEFAULT 0 CHECK (conflict_of_interest IN (0,1)),
  current_tier TEXT NOT NULL CHECK (current_tier IN ('PERSONAL_AGENT','FRONTLINE','SPECIALIST','TEAM_LEAD','EXECUTIVE_REVIEW','INDEPENDENT_REVIEW','EXTERNAL_REVIEW')),
  status TEXT NOT NULL CHECK (status IN ('OPEN','IN_REVIEW','PARTIALLY_RESOLVED','RESOLVED','APPEALED','WITHDRAWN','NO_FURTHER_INTERNAL_REVIEW')),
  visibility TEXT NOT NULL DEFAULT 'private' CHECK (visibility IN ('private','shared_opt_in')),
  human_decision_required INTEGER NOT NULL DEFAULT 1 CHECK (human_decision_required = 1),
  created_by_ref TEXT NOT NULL,
  created_at TEXT NOT NULL,
  updated_at TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS escalation_event (
  event_id TEXT PRIMARY KEY,
  case_id TEXT NOT NULL REFERENCES escalation_case(case_id) ON DELETE CASCADE,
  from_tier TEXT,
  to_tier TEXT NOT NULL,
  outcome TEXT NOT NULL CHECK (outcome IN ('UNRESOLVED','PARTIALLY_RESOLVED','RESOLVED','APPEAL_REQUESTED','CONFLICT_OF_INTEREST')),
  reasons_json TEXT NOT NULL,
  evidence_refs_json TEXT NOT NULL,
  reviewer_ref TEXT,
  human_reviewed INTEGER NOT NULL DEFAULT 0 CHECK (human_reviewed IN (0,1)),
  recorded_at TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS agent_grant (
  grant_id TEXT PRIMARY KEY,
  owner_ref TEXT NOT NULL,
  agent_id TEXT NOT NULL,
  resource_scope_json TEXT NOT NULL,
  capabilities_json TEXT NOT NULL,
  granted_at TEXT NOT NULL,
  expires_at TEXT NOT NULL,
  revoked_at TEXT,
  human_approval_required INTEGER NOT NULL DEFAULT 1 CHECK (human_approval_required = 1),
  rate_limit_per_hour INTEGER NOT NULL DEFAULT 30 CHECK (rate_limit_per_hour BETWEEN 1 AND 1000)
);

CREATE TABLE IF NOT EXISTS knowledge_idea (
  idea_id TEXT PRIMARY KEY,
  origin_case_id TEXT REFERENCES escalation_case(case_id) ON DELETE SET NULL,
  summary_public TEXT NOT NULL,
  domain TEXT NOT NULL,
  evidence_status TEXT NOT NULL CHECK (evidence_status IN ('FACT','MODEL','HYPOTHESIS','OPEN','FICTION')),
  review_status TEXT NOT NULL CHECK (review_status IN ('INTAKE','TRIAGE','REPRODUCING','MAINTAINER_REVIEW','PILOT','ACCEPTED','DECLINED','ARCHIVED')),
  created_at TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS contribution_record (
  contribution_id TEXT PRIMARY KEY,
  idea_id TEXT NOT NULL REFERENCES knowledge_idea(idea_id) ON DELETE CASCADE,
  contributor_ref TEXT NOT NULL,
  artifact_uri TEXT NOT NULL,
  evidence_status TEXT NOT NULL CHECK (evidence_status IN ('SUBMITTED','HUMAN_REVIEWED','REPRODUCED','REJECTED')),
  reward_kind TEXT NOT NULL CHECK (reward_kind IN ('GAME_XP','ATTRIBUTION','PAID_TASK_OFFER','EMPLOYMENT_REFERRAL')),
  reward_value INTEGER NOT NULL DEFAULT 0 CHECK (reward_value >= 0),
  reward_currency TEXT,
  human_approved INTEGER NOT NULL DEFAULT 0 CHECK (human_approved IN (0,1)),
  reviewed_at TEXT,
  created_at TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS simulated_review (
  simulation_id TEXT PRIMARY KEY,
  case_id TEXT REFERENCES escalation_case(case_id) ON DELETE SET NULL,
  ruleset_version TEXT NOT NULL,
  claimant_heard INTEGER NOT NULL CHECK (claimant_heard IN (0,1)),
  respondent_heard INTEGER NOT NULL CHECK (respondent_heard IN (0,1)),
  conflict_checked INTEGER NOT NULL CHECK (conflict_checked IN (0,1)),
  evidence_refs_json TEXT NOT NULL,
  finding TEXT NOT NULL CHECK (finding IN ('REMAND_TO_HUMAN_REVIEW','INSUFFICIENT_RECORD','RECUSAL_REQUIRED')),
  created_at TEXT NOT NULL,
  disclaimer TEXT NOT NULL DEFAULT 'Simulation only; not a legal decision or prediction.'
);

CREATE INDEX IF NOT EXISTS idx_case_status_tier ON escalation_case(status, current_tier);
CREATE INDEX IF NOT EXISTS idx_event_case_time ON escalation_event(case_id, recorded_at);
CREATE INDEX IF NOT EXISTS idx_idea_review_status ON knowledge_idea(review_status, evidence_status);
CREATE INDEX IF NOT EXISTS idx_agent_grant_owner ON agent_grant(owner_ref, expires_at, revoked_at);
