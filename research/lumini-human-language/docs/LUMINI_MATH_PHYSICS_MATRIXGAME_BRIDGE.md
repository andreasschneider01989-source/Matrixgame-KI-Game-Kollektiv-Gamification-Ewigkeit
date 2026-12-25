# LUMINI × Mathematics × Physics × Matrixgame — bridge proposal

**Status:** architecture proposal; not a claim that every described simulator is already implemented.

## 1. The shared representation chain

Concept → LexicalSense → sentence/grammar → ConceptFrame → typed mathematical expression → existing LUMINI formula DSL → AST / Model IR → registered simulation engine → rendered view / event log.

Language records describe intent and meaning. The existing formula/model compiler handles supported equations and SI dimensional analysis. The engine executes a validated model. The display is a client of the run result. Keep these responsibilities separate.

## 2. Existence axiom: project ontology versus empirical physics

The Matrixgame journal starts from an existence axiom: “without existence, nothing can exist.” This may remain a PROJECT_DEFINITION / PHILOSOPHICAL_HYPOTHESIS for the game's world model. It is not an empirically established derivation of mass or a replacement for cosmology.

For implementation, define a state model that can be tested:

1. declared world and state space;
2. entities and state variables;
3. initial conditions and constraints;
4. stochastic events with a recorded pseudo-random seed;
5. agent policies and explicit actions;
6. physical interactions and forces;
7. numerical time evolution;
8. conservation/error accounting and validation.

Mass does not follow logically from the bare statement “existence exists”; it is introduced as a physical state variable in a chosen model. Keep metaphysical axiom, mathematical assumptions, empirical laws and fictional game rules separately tagged.

## 3. Vector and quantity model

A body can be represented as:

    Body {
      id: EntityID
      mass: Quantity<kg>
      position: Vector<Length, dimension>
      velocity: Vector<Length/Time, dimension>
      acceleration: Vector<Length/Time^2, dimension>
      force: Vector<Force, dimension>
      internal_energy: Quantity<J>
      fuel_mass: Quantity<kg>
      material_id: ConceptID
      colour_id: ConceptID
      shape_id: ConceptID
    }

Use SI quantities and typed vectors. A direction is not a colour; a position is not a distance; a value without its unit and coordinate frame is incomplete. In 2D the cardinal axes give four axial directions; in 3D they give six. Realistic motion is continuous in direction, not restricted to those axes.

## 4. Newtonian mechanics as a first model

- Inertia: absent a net external force, momentum/velocity continues uniformly in an inertial frame.
- Momentum form of the second law: F_net = dp/dt; for constant mass, F_net = m a.
- Third law: interaction forces occur in equal-and-opposite pairs on different bodies.
- Gravitation for point masses: F = G m1 m2 / r^2, directed along the separation vector.

Prefer the momentum formulation when mass changes. Do not silently use F=ma for a rocket whose mass changes. Newtonian laws are an effective classical model; relativity, quantum effects and non-inertial frames remain out of the first playable slice.

## 5. Conservation and collisions

For a closed system, total momentum is conserved. Total energy must be accounted for. Kinetic energy alone is **not** conserved in inelastic collisions: some becomes deformation, heat, sound or other internal energy. Mass accounting for a rocket must include expelled propellant in the wider system.

Validation should track:
- system mass, including fuel, cargo and ejected material;
- momentum vector in each dimension;
- kinetic and internal energy, plus any modeled radiation/work input;
- numerical residual/drift and integration method;
- collision impulses, restitution and contact constraints.

A useful invariant is a balance equation with explicit sources/sinks, not a claim that every subsystem's mass, kinetic energy or speed remains constant.

## 6. Propulsion as a resource and momentum budget

A rocket-like drive accelerates the ship by expelling propellant. In an idealized model:

- thrust magnitude is approximately exhaust velocity times mass-flow rate: T ≈ v_e · ṁ;
- ideal rocket equation: Δv = v_e ln(m_0 / m_f).

Thus acceleration depends on thrust and changing vehicle mass. Every burn reduces fuel and ship mass; expelled mass appears in the exhaust stream so total-system mass/momentum accounting remains consistent.

Different game devices belong to different models:
- **Reaction-mass thruster:** consumes propellant and energy; produces thrust and exhaust.
- **Laser/beam:** transfers energy and momentum through emitted radiation; ideal photon momentum is p=E/c; it does not need to eject ship propellant, but draws stored energy and creates recoil.
- **Electromagnetic projectile launcher:** launches a projectile with mass and momentum; account for electrical energy, projectile kinetic energy and recoil.
- **Guided rocket game object:** abstract propelled body; track its fuel, mass, acceleration and collision/explosion energy as game variables.

These are abstract simulation mechanics, not real-world construction designs. Do not mix energy cost, ammunition mass, exhaust and momentum into one arbitrary “weapon power” number.

## 7. Deterministic simulation contract

Use fixed simulation steps and replayable inputs. A run manifest should include:

    model_version: 0.1
    engine_id: registered-engine-id
    engine_version: semver-or-commit
    integrator: declared-integrator
    time_step_s: 0.01
    seed: 42
    unit_system: SI
    initial_state_hash: sha256:...
    input_event_log_hash: sha256:...

Candidate numerical methods: semi-implicit Euler for a simple arcade physics prototype; velocity Verlet or another symplectic method for suitable N-body experiments. Compare integrators against analytical or higher-accuracy reference cases. Do not claim conservation simply because the animation looks plausible.

## 8. Game vertical slices

### A. 2D top-down spaceship

First prototype:
- one ship with dry mass, fuel tank, thrust vector, maximum thrust and energy store;
- four-key control (up/down/left/right) mapped to a continuous 2D acceleration vector;
- inertial drift when thrust is off;
- one planet or gravity source;
- one or two obstacles with collision and restitution;
- one propellant engine plus an energy-only beam used as a visualised energy/momentum experiment;
- fuel, energy, velocity, momentum and energy-balance overlays;
- pause, reset, deterministic seed and event replay.

The player should see why a ship keeps drifting, why reversing thrust consumes fuel, and why turning a thrust vector changes velocity direction rather than instantly setting it.

### B. 3D extension

Retain the same typed state and action contract while adding z position/velocity/force, orientation, angular velocity and 3D collision shapes. Six axial thrust controls can be an introductory mode; a full 3D controller should expose rotation and vector thrust.

### C. Boulder Dash / grid strategy

Keep a separate discrete grid model with deterministic level seeds, cell occupancy, gravity/rock timing, hazards and clear action cost. For a single-player puzzle, BFS/A*/Dijkstra or time-expanded planning is often a more appropriate baseline than minimax. Minimax + alpha-beta applies when there is an adversarial opposing player/agent and a suitable evaluation function. MCTS is useful for stochastic/high-branching search, with a fixed seed and rollout budget for reproducibility.

## 9. Reuse before adding engines

The repository already has a LUMINI formula compiler/Model IR track, a Java simulation lineage, a Matrixgame protocol, an Infinity Canvas lineage and issues #279/#283 for a first playable shared world and declarative mini-game packages. The first implementation should reuse and connect those pieces. Do not add a second game-state schema, second compiler or second engine before an explicit gap is demonstrated.

Possible external tools, only after an adapter spike and a gap analysis:
- **Godot** is a complete 2D/3D game engine under the MIT licence. It may provide a unified editor, input/display layer and export pipeline. Keep our typed WorldSnapshot/action interfaces authoritative; Godot must not silently become a second source of simulation truth.
- **Rapier** provides 2D and 3D real-time rigid-body physics, collisions, forces, constraints, contact events and snapshots. Its documentation describes optional cross-platform determinism, Rust core and JavaScript/C/Python bindings; it is Apache-2.0 licensed. Test replay determinism with our exact version, platform and timestep rather than assuming it.
- **Box2D** is a 2D rigid-body engine written in C17 and distributed under the MIT licence. It is a candidate for a small 2D collision adapter, not for the 3D or semantic layers.
- Select none until a reproducible benchmark compares the existing Matrixgame collision/grid core against the candidate on API fit, deterministic replay, collision correctness, numerical drift, runtime cost, bindings, licence obligations and maintainability. Keep dependency and attribution manifests in each portable package.

The first deliverable should be a vertical slice and benchmark, not an engine shopping list.

## 10. AI decision layers

Separate simulation mechanics from agent choice:
- deterministic rule/policy baseline;
- human input and replay;
- minimax + alpha-beta for adversarial discrete turns;
- MCTS for stochastic, larger decision spaces;
- pathfinding/planning (BFS, Dijkstra, A*) for navigation and single-agent grid puzzles;
- evolutionary or reinforcement-learning agents only after the environment has stable observations, action legality, rewards, reset and evaluation protocols.

Log the selected action, policy version, seed, search budget and evaluation. An intelligent agent must not bypass action validation or physical state transitions.

## 11. Minimum test suite

1. no-force inertial motion;
2. constant-force acceleration with analytical reference;
3. equal/opposite interaction forces;
4. two-body momentum balance;
5. elastic and inelastic collision tests;
6. fuel depletion and exhaust mass balance;
7. deterministic replay with same seed and event log;
8. energy/momentum drift under timestep refinement;
9. dimensional analysis for every physical formula;
10. explicit failure when units, coordinate frames or mass accounting are missing.

## Sources

- NASA, Newton's Laws of Motion: https://www1.grc.nasa.gov/beginners-guide-to-aeronautics/newtons-laws-of-motion/
- NASA, Conservation of Momentum: https://www.nasa.gov/aeronautics/aeronautics-stem/bga/conservation-of-momentum/
- NASA, Gravity & Mechanics / Rocket Equation: https://science.nasa.gov/learn/basics-of-space-flight/chapter3-2/
- BIPM, SI Brochure: https://www.bipm.org/en/publications/si-brochure
- Godot official documentation and MIT licence: https://docs.godotengine.org/en/stable/about/introduction.html and https://godotengine.org/license/
- Rapier documentation and Apache 2.0 licence: https://www.rapier.rs/docs/
- Box2D documentation and MIT licence: https://box2d.org/documentation/md_faq.html
