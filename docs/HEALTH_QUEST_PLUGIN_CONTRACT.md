# Health Quest Plugin Contract v1

**Status:** small educational MVP, local process only  
**Version:** 0.1.0  
**Purpose:** voluntary learning quests, not a medical product

## 1. Scope

The first Healthspan plugin is intentionally small. It lets a person voluntarily select one of a few fixed educational quests about movement, sleep, recovery, prevention literacy, or source literacy.

It is not a health tracker, clinical decision-support system, diagnosis engine, medication manager, vaccination recommender, wearable integration, or pathogen simulator.

## 2. Data minimization

The v1 selection record contains exactly three fields:

- \`quest_id\`
- \`selected_at\`
- \`completed_at\`

It does not accept or store free text, symptoms, biometric measurements, laboratory results, diagnoses, prescriptions, or patient records. The catalogue itself contains static educational descriptions and explicit evidence labels.

The current Python implementation keeps selections in memory only. A JSON export is generated locally when explicitly requested. There is no network client, external service, database, or automatic transmission.

## 3. Consent lifecycle

1. **Default:** opted out; selection and reminders are disabled.
2. **Grant:** the user explicitly opts in. Reminders remain disabled unless requested separately.
3. **Pause:** reminders are disabled and new selections/completion events are blocked. Existing local selections remain available for review or deletion.
4. **Resume:** only available while consent has not been revoked.
5. **Revoke:** consent and reminders are disabled. New quest records are blocked.
6. **Delete:** a selection can be deleted individually; \`delete_all()\` clears every local selection and revokes consent.

Pause and revocation are not penalties. There are no streaks, rankings, coercive nudges, or negative scores for inactivity.

## 4. Capability allowlist

Permitted capabilities:

- education;
- voluntary quest selection;
- local JSON export initiated by the user;
- pause, resume, revoke, and delete.

Explicitly unsupported:

- external health-data access;
- diagnosis or clinical risk prediction;
- prescription, treatment, or vaccination decisions;
- modifying medications or therapy;
- pathogen optimization, toxin production, or dissemination.

The Python manifest validator rejects unknown capabilities and manifests that attempt to enable blocked capabilities. The JSON Schema in \`schemas/health-quest-plugin.v1.schema.json\` expresses the same v1 contract.

## 5. Python API

Import the MVP directly:

~~~python
from matrixgame_science.health_quest import HealthQuestPlugin

plugin = HealthQuestPlugin()                 # opted out
plugin.grant_consent()                       # explicit opt-in
plugin.select_quest("source_literacy")
snapshot = plugin.export_json()              # local only
plugin.pause()                               # stops reminders and new records
plugin.delete_all()                          # clears local selections and revokes
~~~

\`HealthQuestPlugin\` is separate from any clinical system. The API intentionally has no method that sends data to a provider, changes treatment, or makes a diagnosis.

## 6. Validation

Run:

~~~bash
python -m pytest tests/test_health_quest.py
python examples/health_quest_demo.py
~~~

Tests cover:

- default opt-out;
- manifest allowlist and blocked capabilities;
- consent-required selection;
- deterministic timestamps;
- pause, resume, revoke, reminders, and deletion;
- local export shape and minimal record fields;
- refusal of external health data, clinical actions, and pathogen optimization.

## 7. Limitations and future work

This MVP is not persistent storage. A later persistence adapter would require a separate threat model, local encryption decision, retention policy, export/delete tests, and explicit review before any data sync is considered.

A future connector must not be added by simply expanding \`permitted_fields\`. It needs a new schema version, narrowly scoped permissions, a separate consent step, auditable data flows, and a privacy review.

**Success criterion:** the user gains understandable choices and learning support while retaining complete control over participation and data.
