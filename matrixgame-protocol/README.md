# Matrixgame Protocol 1.0

This folder contains the first portable interface for Matrixgame and Collective AI Games.

## Files

- `UNIVERSAL_COLLECTIVE_GAME_PROMPT.md` – reusable prompt for starting a new game session.
- `game-state.schema.json` – JSON Schema contract for shared game state.
- `communication-coordination.schema.json` and `communication-coordination.example.json` – private-by-default, consent-based coordination preferences, requests, acknowledgements, explicit agreements, and revocable agent delegation.
- `choice-guard.schema.json` and `choice-guard.example.json` – subscription-offer disclosure and human-decision record.
- `motivation-quest.schema.json` and `motivation-quest.example.json` – user-chosen learning quest with explicit pause and recovery safeguards.
- `contribution-karma-event.schema.json` and `contribution-karma-event.example.json` – human-reviewed, evidence-linked GAME XP award; no social non-response score.
- `choice-guard.js` / `choice-guard.test.js` – deterministic local guard for trial disclosures, pressure cues, contact-state transitions, motivation safeguards, and evidence-based contribution XP. Exports `ChoiceGuardEngine`, `CommunicationCoordinator`, `MotivationProtocol`, and `ContributionKarmaLedger`.
- `escalation-case.schema.json` / `escalation-case.example.json` – redacted case routing record.
- `agent-grant.schema.json` / `agent-grant.example.json` – least-privilege, expiring, revocable agent permissions.
- `escalation-network.sql` – SQLite-compatible schema for cases, review events, agent grants, ideas, contributions and simulated reviews.
- `escalation_router.py` / `test_escalation_router.py` – Python reference routing model and procedural tribunal simulation.
- `game-state.example.json` – example state that clients and AI agents can load.
- `engine.js` – deterministic JavaScript functions for validating state, calculating a transparent game indicator, and applying basic state changes.
- Matrix Core Java 21 adds `matrixgame.escalation.EscalationRouter` with a dependency-free self-check.

## Quick local test

Requires Node.js 18 or newer for `structuredClone`.

From this folder:

```bash
node -e "const fs=require('fs'); const e=require('./engine'); const s=JSON.parse(fs.readFileSync('game-state.example.json','utf8')); console.log(e.validateState(s)); console.log(e.calculateProgress(s));"
```

## Design boundary

The prompt interprets and proposes. The JSON stores shared state. The deterministic engine validates and calculates. An HTTP service can later expose these functions to multiple clients.

Communication-coordination records are data contracts only; they do not enable messaging, monitoring, automated reminders to contacts, or an always-on agent. No response deadline is imposed by the schema. Silence remains ambiguous and never changes a participant's status automatically.

Choice Guard is a local deterministic prototype. It can flag missing subscription information and wording that deserves review. It does not decide whether a seller is manipulative, and it cannot click, subscribe, pay, cancel, monitor a contact, or send a message. The human makes every consequential decision.

Run the prototype tests from this folder with `node --test choice-guard.test.js` (Node.js 18+).

The current engine is a local prototype. It is not yet a public multiplayer service. Before internet deployment, add:
- authentication and per-user authorization;
- schema validation at the API boundary;
- persistent storage and backups;
- concurrency control and event ordering;
- rate limits, abuse prevention and audit logging;
- transport security (HTTPS) and secret management;
- consent, moderation and data-retention rules.

Do not expose an unauthenticated write endpoint to the public internet.

## Scoring

The progress indicator is a transparent game heuristic. It is not a validated psychological, medical, consciousness or human-worth measure. The safety gate is shown separately so that other high scores cannot compensate for an unsafe state.

## Next milestone

Build a small HTTP API around the deterministic engine, then connect:
1. a mobile-friendly web client;
2. Java simulator agents;
3. language-model adapters;
4. a shared event log with human-confirmed consequential actions.

The protocol should remain versioned and backward-compatible where practical.
