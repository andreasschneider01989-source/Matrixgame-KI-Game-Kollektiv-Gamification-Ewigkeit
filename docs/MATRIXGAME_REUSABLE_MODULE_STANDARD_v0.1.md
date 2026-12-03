# Matrixgame Reusable Module Standard v0.1

**Status:** prototype contract; not yet a production plugin loader  
**Branch:** `feature/reusable-module-contract-2026-12-03`  
**Parent:** `feature/infinity-canvas-axis-mapping-2026-12-03`

## Goal

Every new Matrixgame capability should be reusable by different games, simulators and intelligent agents. A module is described independently from the game that first uses it. The same module may later be hosted by a browser canvas, a Java simulation, a research notebook or another compatible runtime.

## Architecture rule

Separate five responsibilities:

1. **Domain state:** authoritative world and entity data (for example WorldSnapshot).
2. **Module logic:** deterministic or explicitly stochastic computation.
3. **Host/runtime:** scheduling, permissions, lifecycle and resource limits.
4. **Adapters/views:** map domain data to Canvas, grid, charts or other interfaces.
5. **Game/quest policy:** goals, rewards, narrative and progression.

A view must not silently mutate authoritative simulation state. A game-specific rule must not become a hidden dependency of a general-purpose module.

## Portable module manifest

Each reusable module declares:

- stable ID and semantic version;
- supported core API and data schemas;
- entrypoint and named exports;
- inputs and outputs, including access mode;
- requested capabilities;
- reproducibility and random-seed behaviour;
- explicit permissions;
- test command and test status;
- dependencies and license.

The JSON Schema is at `schemas/matrixgame.module-manifest.v1.schema.json`. A concrete manifest for the current Axis Mapping module is at `apps/infinity-canvas-mvp/modules/axis-mapping.module.json`.

## Capability and permission model

Capabilities describe *what the module wants to do* (for example `snapshot.read`, `view.project`, `world.event.propose`). Permissions describe sensitive host resources (network, filesystem, canonical-state writes, dynamic code).

A manifest is declarative, not authorization. The host must compare requested capabilities against an explicit allowlist and enforce permissions at runtime. Never treat a manifest as permission to execute arbitrary code. This first increment does not implement a dynamic loader.

## Compatibility

- Module versions use MAJOR.MINOR.PATCH.
- The prototype core API range supports only `^MAJOR.MINOR.PATCH`.
- Caret compatibility follows SemVer: for a non-zero major, the host must remain on that major and meet the minimum version; for `^0.minor.patch`, the host must remain on that same zero-major minor line; for `^0.0.patch`, the host must remain on `0.0` and meet the patch baseline.
- Breaking schema changes require a new schema identifier or a versioned migration.
- Unknown extension fields should be namespaced (for example `x-matrixgame-...`) and preserved by adapters where feasible.

## Determinism and scientific traceability

A module must state whether results are reproducible and whether it uses a seed. Simulation modules should additionally record model version, configuration, seed, tick/time basis, units, provenance and epistemic status. FACT, MODEL, HYPOTHESIS, OPEN and FICTION labels must remain distinguishable.

A deterministic module should produce identical outputs for identical inputs and configuration. Stochastic modules must accept and record an explicit seed when reproducibility is claimed.

## Safety and multi-agent fairness

- Modules receive only the input data and capabilities approved by the host.
- Agents should have equivalent access to the same declared interface, while individual observations may differ according to game rules.
- Read-only observation is the default.
- Canonical state changes must be proposed as validated actions/events and resolved by the simulation host, not performed as hidden side effects.
- Human review is required before a simulated proposal is applied to real-world systems or interventions.
- Never put secrets, private user data or credentials in manifests, fixtures or logs.

## Reference implementation

`src/module-contract.js` validates manifest structure, checks core API compatibility and reports capabilities not explicitly approved by the host. It does not import, load or execute module code.

Run tests from the repository root:

```bash
node --test apps/infinity-canvas-mvp/tests/*.test.js
```

## Acceptance criteria

- [ ] Schema validates the example manifest.
- [ ] Runtime validator rejects malformed IDs, versions, duplicate capabilities and missing permissions.
- [ ] Compatibility checks are deterministic and reject unsupported core API versions.
- [ ] No module code is dynamically loaded by this contract.
- [ ] Existing Canvas and WorldSnapshot tests continue to pass.
- [ ] At least two independent modules adopt this manifest before the standard is considered stable.

## Next reusable modules

1. Causal Graph: typed causal edges, lag, confidence, provenance and contradiction links.
2. Time Series: timestamp/tick-indexed observations and snapshot interpolation policy.
3. Agent Contract: observation, legal actions, proposals, feedback and reward separation.
4. Resource Flow: typed stocks, flows, units and conservation checks.
5. Quest Engine: learning objectives and completion evidence independent from simulation physics.

The first cross-game pilot should be **Causal Graph**, shared by ASTERION and MYCELIUM. That validates the contract beyond a visualization-only module.

## Research basis

Bevy documents a modular, data-oriented ECS architecture in which only required modules are used. OpenSpiel offers common game and state abstractions for single-/multi-player, sequential/simultaneous, cooperative and general-sum settings. Matrixgame adopts these as design inspirations, not as dependencies or copied code.
