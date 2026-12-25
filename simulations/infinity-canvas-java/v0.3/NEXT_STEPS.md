# Infinity Canvas — Roadmap beyond v0.3

## Engineering contract
Additive changes only; one tested vertical slice at a time. Preserve seeds, tick, parameters and model version. Label empirical data, sourced values, model parameters, hypotheses and game-fiction separately. Record every mass/energy source, sink and transfer. Keep human pause/control accessible and never punish an unfinished quest. Reuse shared Matrixgame modules through stable interfaces.

## v0.3.0 — Implemented: Economy & Technology
Six factions; typed renewable deposits; material inventories; farms, sawmills, smelters, workshops, recyclers; solar energy; research and six technologies; barracks, towers and expansion; war/peace/trade/alliance; nine autonomous strategies plus human-controlled agent; move/gather/attack/guard; player building; collisions and heat ledger; deterministic tournament; 5,000-tick long-run test.

## v0.4 — Tactical depth and supply networks
- Scarcity scenario presets and contested deposits with multi-seed conflict/trade statistics.
- Unit roles: worker, scout, guard, infantry, ranged unit, engineer, transport.
- Armory, walls/gates, depots, repair station, construction sites with build time and worker assignment.
- Supply routes, carriers, transport capacity and vulnerable logistics.
- Equipment durability, material costs, repair and replacement.
- Tactical controls: group selection, waypoints, attack-move, defensive stance and patrol.
- Acceptance: at least three deterministic map/economy scenarios; reproducible tests and visible causal event logs.

## v0.5 — Evidence-aware periodic table and material catalogue
- Import versioned CSV/JSON; require provenance, source version, license, unit, temperature/pressure/phase and uncertainty.
- Separate elements, compounds, alloys and engineered materials.
- Recipes specify inputs, outputs, by-products, process conditions, energy, duration, yields and mass-balance tests.
- Do not infer hardness, strength, conductivity or quantum behaviour from atomic number alone.
- Connect to LUMINI/unit checking only after data schema validation.

## v0.6 — Genuine 3D physics
- Add z/vz while retaining a 2D adapter; 3D camera and sphere/capsule collision primitives.
- Broad-phase spatial partitioning; explicit integrator (initially semi-implicit Euler; compare Verlet).
- Linear/angular momentum, restitution, impact energy and heat ledger.
- Mass, volume, density and material parameters with provenance and units.
- Convergence/analytic tests: free flight, elastic collision and gravitational two-body baseline.

## v0.7 — Playability and scenario editor
- Scenario editor, save/load snapshots, schema version, deterministic replay.
- Group selection, keyboard remapping, contextual help, undo for player orders where feasible.
- Tutorial: observe → explain → configure → run → compare → teach.
- Optional private-by-default progress; no streak punishment or score gates.

## v0.8 — Search and learning agents
- Stable state/action/reward contract; baselines: random, rule-based, greedy, minimax where applicable, MCTS.
- Self-play on fixed seeds and held-out scenarios.
- AlphaZero-inspired search/policy/value learning only after a stable discrete abstraction and evaluation harness.
- AlphaStar-inspired multi-agent curriculum/league and role-conditioned policies as a later research track, not a claim of reproducing DeepMind systems.
- Report win rate, territory, resource efficiency, survival, collaboration, robustness, compute cost and uncertainty.

## v0.9 — Biosphere and interplanetary scenarios
- Reuse the repository's biosphere/agriculture models after input and validation review.
- Track water, carbon, nitrogen, phosphorus, energy, ecological thresholds and recovery.
- Compare Earth-like farms, controlled habitats and off-world resource loops; keep planetary protection and uncertainty explicit.

## Open decisions
- Compact RTS sandbox vs adapter into a shared Matrixgame engine.
- Naval movement/siege warfare before or after 3D.
- Canonical element/material dataset and license.
- JSON snapshots first; SQLite only when structured query/history requirements justify it.

## v0.4 definition of done
Supply routes, unit roles and scarcity scenarios run; tests cover reproducibility and matter/energy; at least three scenarios are tested; limitations and assumptions are documented.
