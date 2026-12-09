# Infinity Canvas as Universal AI Interface — v0.1

Status: proposal / architecture baseline
Date: 2026-12-09

## Purpose
Treat Infinity Canvas as a visual and interactive workspace for humans and AI systems—not as a replacement for the Internet, but as an interoperable layer connecting tools, models, documents, simulations, and people through explicit adapters and permissions.

## Layers
1. World / Domain: typed entities, variables, relations, events, resources, constraints.
2. Canvas: infinite workspace, zoom/pan, views, selection, timeline, inspectors.
3. Semantic Command: natural-language intents mapped to typed commands and plans.
4. Compiler Level 2: intent parsing, intermediate representation, validation, planning, execution, explanation.
5. Model Adapters: provider-neutral capabilities, context limits, tool calling, streaming, structured output.
6. Tools / Connectors: GitHub, files, browser, calendar, simulation engines; explicit scopes and approval.
7. Governance: identity, permissions, consent, provenance, audit log, safety, rollback.
8. Persistence / Interop: versioned schemas, JSON/JSONL, documented APIs, import/export.

## Core principle
Natural language is the human-friendly authoring and negotiation surface. It is not itself a safe executable format. Every executable action must compile into typed, inspectable intermediate representation and pass validation, permission checks, and—where relevant—human confirmation.

## Compiler pipeline
Natural Language -> Intent Graph -> Typed IR -> Static Validation -> Policy & Permission Gate -> Plan -> Dry Run -> Approval -> Execution -> Event Log -> Explanation.

Typed IR concepts: EntityRef, VariableRef, RelationRef, Action, Precondition, Effect, Constraint, EvidenceRef, Permission, RollbackPlan.

## Model adapter contract
Common operations: capabilities(), generate(), stream(), structuredOutput(schema), toolCall(request), cancel(). Each adapter reports provider/model/version, modalities, limits, data handling constraints, and tool permissions. Never assume all models share context or tools.

## First vertical slice
Load a versioned WorldSnapshot; render entities and relations; inspect typed properties; accept a natural-language request; compile to typed IR; display a dry-run plan; validate schema, policy, permissions, and preconditions; execute only an explicitly approved safe action; record provenance, result, and rollback metadata.

## Acceptance criteria
Reproducible deterministic portions; invalid schema or missing permission blocks execution; every action has provenance and explanation; adapters do not change domain schemas; no silent external side effects.
