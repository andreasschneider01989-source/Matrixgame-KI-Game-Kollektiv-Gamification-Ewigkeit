# QUEST-001 — Resilience Grid vertical slice

**Status:** local prototype implemented and tested; not yet integrated with the canonical Universal Grid Lab resolver.

## Goal

Test resource allocation, regional prevention, care capacity, public trust, research and social support in a small Eclipse-importable strategy game.

## Acceptance criteria

- [x] 20 × 12 regional grid.
- [x] Seeded initial state and deterministic turn replay.
- [x] Seven validated actions with budget constraints.
- [x] Research lock before protective-programme distribution.
- [x] Event log and immutable controller snapshots.
- [x] Dependency-free regression self-tests.
- [x] Eclipse project metadata and exact build instructions.
- [ ] Adapter to the Universal Grid Lab canonical resolver.
- [ ] Scenario editor and JSON schema validation.
- [ ] CI workflow on the feature branch.

## Non-goals

No epidemiological prediction, pathogen genetics, pathogen evolution, transmission optimization, immune evasion, medical advice or individual health scoring.

## Next smallest task

Add a map/scenario editor and import/export for versioned Model IR JSON, keeping the simulation engine independent from the renderer.
