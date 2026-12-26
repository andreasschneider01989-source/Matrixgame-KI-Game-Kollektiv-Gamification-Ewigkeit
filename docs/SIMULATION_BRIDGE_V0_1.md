# Matrixgame Simulation Bridge v0.1

**Date:** 26 December 2026  
**Status:** Versioned contract and reusable JavaScript adapter; local prototype integration has separate test evidence.  
**Scope:** Read-only world snapshots, deterministic fixed-step advancement, optional bounded action dispatch and receipts.

## Why this increment

Issues #307 and #308 describe two existing browser prototypes: Arena / Survival and Collective RTS. They should not become separate game runtimes with incompatible state models. This bridge gives them a shared contract while allowing engine-specific state to remain in additional snapshot fields.

The bridge is a local interface. It does not create a multiplayer service, connect external model providers, pool browser-tab context or upload local game state.

## Contract

The browser-facing facade is named MatrixgameSimulation and provides:

- contract_version and engine_id;
- capabilities, declared by the concrete engine;
- getSnapshot(), which returns a detached WorldSnapshot;
- advanceTicks(n), with an explicit bounded integer step count;
- resetWorld() and setPaused(boolean), where supported;
- optional setMode(mode) and dispatchAction(envelope).

The JSON Schema is at matrixgame-protocol/simulation-bridge.schema.json. The reusable adapter helper is matrixgame-protocol/simulation-bridge.js.

A WorldSnapshot includes a schema version, snapshot type, engine and run identity, local tick, simulation_time_seconds, mode, status, world bounds and units. Game-specific fields such as resources, structures, projectiles, pickups, quests and recent events remain additive.

An ActionEnvelope includes schema_version, action_id, actor_id, expected_tick and a bounded action object. A stale tick, unsupported action, invalid parameter or duplicate action ID must be rejected. An ActionReceipt records acceptance, a machine-readable result code, the tick and run identity.

## Engine profiles and units

The reference Arena runs at 120 fixed steps per simulated second; the RTS reference runs at 30. A tick is local to its engine. Compare simulation_time_seconds rather than raw ticks across engines.

Coordinates use game_unit. They are not metres or SI quantities. Health, damage, resource rates and material-like values are gameplay parameters, not real-world physical or medical predictions.

The browser prototypes preserve their native APIs. The Arena has a bounded action dispatcher; the RTS currently exposes read snapshots and fixed-step advancement, with command dispatch still a follow-up quest.

## Verification

The local integration harness executes the real inline scripts with a minimal DOM double. It reports 34 assertions across the two prototypes. A separate unit test suite for the reusable adapter helper reports five passing test cases. The JSON Schema itself and the example snapshots, action envelope and receipt validate against Draft 2020-12.

These checks do not replace a real browser visual/input playtest on Windows. The headless browser attempt in this environment did not complete, so graphical rendering, mouse/touch accessibility and performance remain unverified.

## Work sequence

1. Q-BRIDGE-01 — add RTS dispatch for move, harvest, attack, build and stop with expected-tick and ownership checks.
2. Q-BRIDGE-02 — normalize stable event IDs, monotonic sequence numbers and replay receipts without breaking native ledgers.
3. Q-BRIDGE-03 — connect selected physics interactions to the existing Java Grid / RoundBody work only after PR dependencies #207, #277 and #286 are reviewed. Do not fork another physics solver.
4. Q-BRIDGE-04 — compare rule agents on identical seeds and record outcomes, resource balance, completion, damage, compute cost and run hashes.
5. Q-BRIDGE-05 — add a read-only LLM advisor that proposes action envelopes; a human or bounded local runner decides whether to dispatch them.
6. Q-BRIDGE-06 — project WorldSnapshots into the existing Infinity Canvas; keep the renderer read-only.

The separate WorkPacket proposal in draft PR #309 remains the hand-off mechanism for cross-tab and cross-model work. Browser tabs do not share hidden context or compute. Use deliberate, permission-checked repository artifacts and reviewed pull requests.

## Repository inclusion note

This draft change commits the versioned schema, reusable adapter helper, contract tests and documentation. The modified offline Arena/Survival and Collective RTS HTML prototype sources used for the separate 34-assertion integration harness are provided as a downloadable bundle for this review, but are not part of the repository tree in this PR. A real browser rendering/input playtest on Windows is still outstanding.
