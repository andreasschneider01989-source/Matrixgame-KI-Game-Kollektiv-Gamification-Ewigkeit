# Tactical roadmap after 0.9.0

## 0.9.1 — command depth
- Waypoint queues with append / replace / cancel semantics.
- Unit stances: hold, defensive, aggressive and escort. Stances modify target acquisition, not alliance rules.
- Attack-Move group preview and a visible command queue panel.
- Hotkey remapping and an on-screen keyboard reference.
- Tests: waypoint determinism, command ownership, cancel behavior, hostile-only acquisition and role-specific stance limits.

## 0.9.2 — scenario editor
- Grid/region overlay with brush tools for terrain, resources, spawn points and neutral objectives.
- Versioned JSON scenarios containing seed, player slots, diplomacy matrix, victory conditions and model parameters.
- Import/export and preview thumbnail. Editing creates a named scenario copy and never overwrites the original generated world.
- Tests: round-trip serialization, invalid maps rejected, same seed + same scenario gives the same initial state hash.

## 0.10 — perception
- Team-specific fog-of-war and sensor ranges.
- Scout, relay and weather visibility modifiers as overlays.
- Explicit observed / remembered / unknown states.
- Tests: no enemy data leaks into an unobserved team's UI or strategy input.

## 0.11 — replay and continuity
- Deterministic save/load checkpoints with schema versions.
- Event replay, pause-at-event, compare two seeds, export minimal reproduction bundles.
- Tests: save → load → continue produces the same event/state hash as uninterrupted simulation.

## 0.12 — collective agent arena
- Stable AgentPolicy interface separating observations, proposals, safety validation and action application.
- Tournament harness for rule-based, search-based and evolutionary agents across matched seeds.
- Metrics: objective completion, losses, resource efficiency, decision cost, ecological impact, fairness and run-to-run variance.
- Report distributions and confidence intervals rather than a single “best AI” claim.

## Physics extensions
- Add an optional integrator selector (semi-implicit Euler, velocity Verlet) only after convergence tests against fixed scenarios.
- Add terrain friction, slope cost and obstacle collision as separately switchable model terms.
- Add energy-limited sensors and projectile flight only with a full mass/energy ledger, finite-flight state and event accounting.
- Label every physical analogy MODEL until calibrated against measured data. Current values remain dimensionless game parameters.

## Definition of done
- Clean Java 17 compile with -Xlint:all -Werror.
- Deterministic edge-case and invalid-input tests.
- Integrated seeded scenario tests.
- Matter/energy ledger checks where state changes consume or transfer either quantity.
- User-facing control description, model limitations and a short change log.
