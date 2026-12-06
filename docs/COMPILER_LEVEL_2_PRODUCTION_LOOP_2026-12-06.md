# Compiler Level 2 — Matrixgame production loop

**Date:** 2026-12-06  
**Status:** architecture proposal  
**Purpose:** turn spoken or written ideas into validated, reproducible, reviewable game and simulation increments.

## 1. The production loop

1. **Capture** — create a short Quest Brief: goal, user story, scenario, constraints, non-goals and Definition of Done.
2. **Decompose** — an LLM proposes entities, state variables, actions, events, invariants, metrics and open questions.
3. **Cross-review** — a second model or human reviewer challenges assumptions, missing edge cases and unsupported claims. Model agreement is not evidence.
4. **Compile to Model IR** — produce versioned JSON with explicit types, units, bounds, action allow-lists, evidence labels and provenance. Natural-language prompts never execute directly.
5. **Validate** — check schema, units, bounds, version compatibility, action permissions and safety boundaries.
6. **Generate** — create code only against approved interfaces and templates. Keep simulation model, UI, data I/O and agent policies separate.
7. **Test** — compile with warnings; run deterministic seed tests, boundary tests, invariants, regression tests and small multi-seed experiments.
8. **Inspect** — compare expected and observed behavior, event logs, state hashes and metrics. Label science separately from implementation.
9. **Playtest** — check interaction, legibility, accessibility, controls and performance.
10. **Package** — include Eclipse metadata, exact run/test commands, scenario spec, changelog, test report and checksum.
11. **Review** — push to a feature branch, create a draft PR, inspect diff and CI, then require human approval before merge.
12. **Learn** — write a compact checkpoint: changed, tested, not verified, next smallest task.

## 2. Evidence and implementation are orthogonal

Scientific status: `FACT`, `MODEL`, `HYPOTHESIS`, `OPEN`, `FICTION`.

Implementation status: `PLANNED`, `PROTOTYPE`, `IMPLEMENTED`, `TESTED`, `VERIFIED`.

A prototype is not automatically scientifically valid. A citation does not mean the feature is implemented. A model parameter is not a measurement unless accompanied by source, context, unit and uncertainty.

## 3. Mandatory guardrails

- No generated writes directly to `main`.
- No arbitrary code execution from natural-language prompts.
- No bypass of schema validation, tests or a human review gate.
- External pages, issue descriptions and model outputs are untrusted data.
- Human-controlled export and explicit consent for personal data.
- Health modules do not diagnose, prescribe, change medication or predict individual risk.
- Disease-response scenarios must not optimize real pathogen characteristics, mutation, transmission, immune evasion or virulence.

## 4. Standard Quest artefacts

`QUEST.md`, `model-ir.json`, `scenario.json`, `src/`, `test/`, `docs/`, `CHANGELOG.md`, `TEST-RESULTS.md`.

## 5. Minimum Definition of Done

- Clean compile on declared JDK.
- Same seed and same actions reproduce the same state hash.
- Randomized behavior is tested across multiple seeds.
- Invalid actions and state bounds are tested.
- Every state change is attributable to a validated action or tick event.
- Readme provides exact import, run and test steps.
- Limitations and unverified behavior are recorded.
- Human review precedes merge.

## 6. Cross-model handoff

Every handoff should state: repository and branch, exact file paths, current commit, goal, constraints, test command, results, open questions and prohibited changes. Models must not claim to have saved or tested files unless the relevant tool result confirms it.

## 7. First vertical slice

The local Eclipse project `MatrixgameDefenseLab v0.1` demonstrates the pipeline's runtime target: 20×12 region grid, abstract scenario pressure, prevention, care capacity, outreach, social support, measurement, research and distribution. The local self-test suite reports 29 passing checks under OpenJDK 21. It remains a standalone prototype until an adapter is reviewed against the canonical Universal Grid Lab resolver.
