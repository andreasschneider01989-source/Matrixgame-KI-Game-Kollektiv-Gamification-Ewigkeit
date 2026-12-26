# Multi-Model Proposal Gateway — Architecture v0.1

## Goal

Allow ChatGPT, Mistral, Claude, Gemini, Qwen and future agents to collaborate on simulators, editors and engine adapters without sharing unrestricted write access.

## Role separation

- **Human project owner:** priorities, acceptance criteria, permissions and final approval for consequential changes.
- **Planner / analyst model:** decomposes goals, proposes typed material profiles, recipes, experiments and tests.
- **Implementation agent:** prepares code or data changes in an isolated branch.
- **Independent reviewer:** checks correctness, edge cases, units, evidence and regressions.
- **Test runner:** compiles, validates schemas, runs deterministic tests and reports reproducible logs.
- **Simulation engine:** the only authority for current world state and applied actions.
- **GitHub:** durable review surface and source of truth for versions, branches, issues and evidence.

One model's self-review is not an independent review. Majority agreement between language models is not scientific evidence.

## Proposal envelope

Future proposal messages should be versioned and contain:
- proposal ID and schema version;
- agent/provider/model identity;
- target repository/module/world ID and target snapshot hash/version;
- requested action type and typed operation list;
- units and parameter values;
- assumptions, evidence classes, provenance references and uncertainty;
- required capabilities and expected side effects;
- resource/time/count bounds;
- expiry or cancellation condition;
- test plan and rollback plan.

Allowed operation families should begin narrowly: CREATE_MATERIAL_DRAFT, UPDATE_MATERIAL_DRAFT, BUILD_PREVIEW, ASSIGN_MATERIAL_PROPOSAL, ADD_TEST_CASE, and CREATE_CODE_PATCH. Avoid arbitrary shell commands or arbitrary code payloads as an initial action format.

## Deterministic gate pipeline

1. **Parse:** accept only known proposal schemas and bounded payload sizes.
2. **Identity:** verify target module, branch and snapshot version/hash.
3. **Schema:** reject unknown fields, wrong types and unsupported operations.
4. **Units:** validate canonical dimensions and conversions; no silent kg/m or pixel/metre assumptions.
5. **Evidence:** preserve FACT / MODEL / HYPOTHESIS / OPEN / FICTION and LIVE_MEASURED / SYNTHETIC_TEST / MODEL_ASSUMPTION / FALLBACK. Synthetic and fallback data cannot become FACT.
6. **Capabilities:** check the target engine's declared adapter profile; surface unsupported fields.
7. **Dry run:** build an immutable proposed state/BuildPlan and report expected changes.
8. **Safety bounds:** enforce operation count, resource ceilings, geometry bounds, collision limits and allowed file paths.
9. **Human review:** show a diff, assumptions, evidence gaps, affected entities and rollback plan. External/world writes require explicit approval.
10. **Apply:** submit a validated command to the authoritative simulation or commit a reviewed patch to a branch.
11. **Audit:** record proposal ID, model/provider, version, validations, approver, applied commit/tick and outcome.
12. **Rollback:** revert an engine command or repository patch where supported.

## Prohibited shortcuts

- No raw prompt directly mutates GameWorld or WorldSnapshot.
- No arbitrary generated code is run in the main simulator process.
- No secrets, API keys or personal data are copied into public game snapshots or agent prompts by default.
- No model consensus upgrades a hypothesis to FACT.
- No missing value is silently replaced with zero or a plausible-looking estimate.
- No external engine world is modified without a separate adapter and explicit authorization.

## Interoperability contract

An engine adapter declares:
- engine ID and supported version range;
- material schema versions supported;
- unit scale and coordinate convention;
- supported physics property keys and collision semantics;
- rendering capability set (PBR, shader graph, texture channels);
- geometry/build operations supported;
- fields that are dropped, approximated or unsupported;
- preview and rollback capabilities.

## First implementation sequence

1. Keep this as a contract document and use GitHub PRs as the review surface.
2. Add a small typed proposal-envelope Java module once the snapshot and material schemas settle.
3. Implement a read-only proposal preview first.
4. Add human-approved commands to the simulator.
5. Add external engine adapters only after their capability maps and rollback semantics are tested.
