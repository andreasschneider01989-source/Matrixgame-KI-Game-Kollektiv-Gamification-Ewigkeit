# Matrixgame Protocol 1.0

This folder contains portable interfaces and local reference prototypes for Matrixgame and Collective AI Games.

## Files

- `UNIVERSAL_COLLECTIVE_GAME_PROMPT.md` – reusable prompt for starting a new game session.
- `game-state.schema.json` – JSON Schema contract for shared game state.
- `communication-coordination.schema.json` and example – private-by-default, consent-based coordination preferences, requests, acknowledgements, explicit agreements, and revocable agent delegation.
- `choice-guard.schema.json` and example – subscription-offer disclosure and human-decision record.
- `motivation-quest.schema.json` and example – user-chosen learning quest with explicit pause and recovery safeguards.
- `contribution-karma-event.schema.json` and example – human-reviewed, evidence-linked GAME XP award; no social non-response score.
- `choice-guard.js` / `choice-guard.test.js` – deterministic local guard and reusable coordinator/quest/karma classes.
- `escalation-case.schema.json` / example, `agent-grant.schema.json` / example – redacted case routing and least-privilege agent permissions.
- `escalation-network.sql` – SQLite-compatible schema for cases, review events, agent grants, ideas, contributions and simulated reviews.
- `escalation_router.py` / `test_escalation_router.py` – Python routing reference and procedural tribunal simulation.
- `regenerative-state.schema.json` / `regenerative-state.example.json` – static model references plus dynamic event/snapshot contract.
- `regenerative-state.sql` – SQLite reference tables for model manifests, runtime aggregates/events, snapshots, validation runs and checkpoints.
- `regenerative_loop.py` / `test_regenerative_loop.py` – append-only in-memory event journal, deterministic replay, snapshots and pure checkpoint routing.
- `cross-scale-training-example.schema.json` / `cross-scale-training-examples.jsonl` – 17 source-labelled synthetic teaching fixtures across seven domains, including astrophysics/cosmology; no private chat data and not a validated fine-tuning corpus.
- `game-state.example.json`, `engine.js` – example state and deterministic local functions.
- Matrix Core Java 21 adds `matrixgame.escalation.EscalationRouter` with a dependency-free self-check.

## Quick local tests

Requires Python 3.10+ and Node.js 18+ for the existing JavaScript prototype. The Python event-journal module has no runtime third-party dependencies.

From this folder:

```bash
node --test choice-guard.test.js
python -m unittest -v test_escalation_router.py
python -m unittest -v test_regenerative_loop.py
```

Validate the synthetic JSONL teaching fixtures from this folder after installing `jsonschema`:

```bash
python - <<'PY'
import json
from pathlib import Path
from jsonschema import Draft202012Validator, FormatChecker

schema = json.loads(Path("cross-scale-training-example.schema.json").read_text())
Draft202012Validator.check_schema(schema)
validator = Draft202012Validator(schema, format_checker=FormatChecker())
rows = Path("cross-scale-training-examples.jsonl").read_text().splitlines()
for line_number, line in enumerate(rows, start=1):
    if line.strip():
        validator.validate(json.loads(line))
print(f"{len(rows)} synthetic learning examples validated")
PY
```

These fixtures are instructional examples, not a validated scientific corpus or an automatically suitable fine-tuning dataset. Preserve their source status and common-misconception fields when reusing them.

## Static versus dynamic state

Use Git for static definitions: code, schemas, docs, model manifests, migrations and deterministic synthetic fixtures. Do not commit each simulation tick, chat message or frame as a live database.

Use a runtime store for ordered events, versioned snapshots, validation runs and projections. The local SQLite file is a reference schema, not a deployed service. A shared concurrent runtime may later use PostgreSQL or another transactional database; large immutable artifacts may use object storage with content hashes. Add queues only after measured throughput justifies them.

Keep simulation time separate from wall-clock and human event time. Record code/schema versions, seeds, parameter sets, provenance and retention policies so that a result can be reproduced. Batch high-frequency states into meaningful events and periodic snapshots where frame-level history is not required.

## Design and safety boundaries

The protocol interprets and proposes; schemas define contracts; deterministic modules validate the specific rules they implement. This folder does not provide a public multiplayer service, universal knowledge graph, always-on agent network, clinical model or autonomous real-world action system.

Communication records do not enable messaging, monitoring or an always-on agent. No response deadline is imposed; silence is ambiguous and never changes participant status automatically.

Choice Guard can flag missing subscription information and wording that deserves review. It does not decide seller intent and cannot click, subscribe, pay, cancel, monitor a contact or send a message.

The regenerative event journal demonstrates append-only ordering, idempotency checks, replay and snapshots in memory. It does not persist to a production database. The checkpoint policy returns a routing recommendation only; it does not repair or resume a system.

Public fixtures must be synthetic. Never store credentials, private health records, intimate or relationship logs, private messages, third-party personal data or raw sensitive telemetry in a public repository. Agents default to least privilege. External messages, account changes, payments, publication and consequential acts require explicit scoped authorization and any required per-action human approval. Non-response, pause and rest never create penalties.

The progress indicators and simulated models are not validated measures of psychological health, consciousness, human worth or real-world outcomes. A passing software test does not empirically validate a scientific hypothesis.

## Before deployment

Before an internet-facing service is deployed, add and verify:
- authentication and per-user authorization;
- schema validation at API boundaries;
- persistent storage, backups and migrations;
- concurrency control and event ordering;
- rate limits, abuse prevention and audit logging;
- transport security and secret management;
- consent, moderation and retention rules.

Do not expose an unauthenticated write endpoint to the public internet.
