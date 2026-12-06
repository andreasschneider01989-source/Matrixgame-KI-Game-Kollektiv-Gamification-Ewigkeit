# LUMINI Model IR vs. Matrixgame Scenario IR — contract boundary

**Date:** 2026-12-06  
**Status:** architecture clarification

## Existing compiler: what it does

The repository already contains an implemented, tested LUMINI Formula Compiler MVP (Python 0.1). It tokenizes and parses a restricted scalar formula language, resolves symbols, checks SI dimensions, emits the versioned LUMINI Model IR 0.1 and executes only the registered `formula.scalar` engine.

Reference:
- `docs/LUMINI_FORMULA_COMPILER_MVP_2026-11-23.md`
- `matrixgame-protocol/lumini-model-ir.schema.json`

It does **not** yet compile arbitrary natural language into a complete agent-based world, grid, biological tissue, experiment or Tower Defense game. Those are documented future directions, not current compiler features.

## Why the resilience scenario has a separate schema

The Eclipse prototype contains `community-resilience-v0.1.json` using `schemaVersion: matrixgame.scenario/0.1`. This is a separate, declarative scenario contract. It describes a grid, abstract state variables, resource envelope and an allow-list of game actions. It is not LUMINI Model IR and is not executable by the formula compiler.

This separation is intentional:

- **LUMINI Model IR 0.1:** scalar mathematical definitions, expressions, SI dimensions, provenance and formula outputs.
- **Matrixgame Scenario IR 0.1:** grid/region setup, game parameters, allowed actions, constraints and scenario metadata.
- **Game State:** the live mutable or snapshot state of a running game.
- **Run Manifest / Result:** seed, engine version, scenario hash, action trace and measured run outputs.

Do not merge these into one generic JSON object. Connect them using stable IDs and versioned adapters.

## Planned translation path

1. A human describes a scenario.
2. An LLM drafts a Quest Brief and suggests typed fields.
3. The scenario editor creates `matrixgame.scenario/0.1`.
4. The JSON Schema validates structure, types, enum values and safety constants.
5. Where scalar equations are needed, they can be authored in the existing LUMINI formula language and compiled to LUMINI Model IR 0.1.
6. A registered Matrixgame adapter receives only validated data and translates approved actions through the canonical world-action resolver.
7. Deterministic runs record seed, version, action log, state hash and metrics.
8. Human review approves code, scenario and merge.

No natural-language prompt, JSON field or LLM output may execute Java, shell commands or arbitrary code directly.

## Versioning rule

Do not change the LUMINI 0.1 schema to accommodate grid or agent features in place. A future extension must declare its own schema version, migration policy, capability allow-list, compatibility tests and implementation status. Preserve existing scalar compiler fixtures as regression tests.

## Validation status

- LUMINI formula compiler 0.1: repository documents it as implemented/tested for a restricted scalar subset.
- Matrixgame scenario JSON: local example and JSON Schema validate successfully.
- Scenario loading into the Swing prototype: not implemented.
- Scenario-to-Universal-Grid adapter: planned.
- Scientific validation of game parameters: not performed.
