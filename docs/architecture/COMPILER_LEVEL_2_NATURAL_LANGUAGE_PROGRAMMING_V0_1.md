# Compiler Level 2 — Natural-Language Programming v0.1

Status: design proposal
Date: 2026-12-09

## Vision
Make complex programs describable in ordinary language while preserving determinism, inspectability, testability, and user control.

## Key distinction
Natural language expresses intent; it does not directly define machine-safe execution semantics. The compiler translates intent into typed intermediate representation (IR), which can be inspected, tested, revised, and executed by approved runtimes.

## Compilation stages
1. Parse intent: extract goal, actors, objects, constraints, context, desired output.
2. Resolve references: bind names to known entities, variables, APIs, documents; ask when ambiguous.
3. Build intent graph: dependencies, sequence, alternatives, conditions.
4. Generate typed IR: explicit actions, data types, preconditions, effects, exceptions, permissions.
5. Static checks: types, missing fields, impossible constraints, schema compatibility.
6. Policy checks: safety, privacy, authorization, consent, scope.
7. Plan permitted execution strategy and dependencies.
8. Dry run: estimate changes and show side effects.
9. Human approval for consequential external actions.
10. Execute and verify through constrained runtime; capture actual outputs.
11. Explain expected versus actual effects; update tests and documentation.

## Example
Natural language: "Create a simulation with three cooperative agents. Each agent can exchange verified observations. Stop if confidence falls below 0.6."
Illustrative IR:
- CreateSimulation(agentCount=3, mode=cooperative)
- DefineMessage(type=Observation, requiresEvidence=true)
- SetGuard(condition=confidence >= 0.6)
- SetStopCondition(condition=confidence < 0.6)
This is illustrative, not an executable API. A concrete runtime must validate every operation against registered schemas.

## Modes
Stable: deterministic rules, fixed schemas, regression tests, reproducible seeds.
Exploratory: propose alternatives, generate hypotheses, prototype; no automatic production side effects.
Review: compare proposals, inspect evidence, run tests and security checks.

## Safeguards
Facts, assumptions, hypotheses, and unknowns remain distinct. Ambiguous or untyped operations do not execute. Use least privilege, consent for people-related data, dry-run and rollback where feasible, event sourcing and provenance. Require human confirmation for publishing, sending, deleting, spending, or modifying external systems.

## MVP
Implement a small grammar for Create, Set, Connect, Simulate, Assert, Export; compile into JSON IR; validate with JSON Schema; run only in a local sandbox against a deterministic toy world.

## Success measures
Intent-to-IR accuracy; invalid plans blocked; stable-mode reproducibility; human correction effort; trace completeness; zero unauthorized side effects.
