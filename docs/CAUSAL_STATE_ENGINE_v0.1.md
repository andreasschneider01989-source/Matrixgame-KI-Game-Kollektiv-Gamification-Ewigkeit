# Causal State Engine v0.1

**Status:** additive prototype; Node 22 CI PASS on 2026-12-03 (79/79 full-suite tests).  
**Module ID:** `org.matrixgame.simulation.causal-state-engine`  
**Entry point:** `apps/infinity-canvas-mvp/src/causal-state-engine.js`

## Purpose

The engine connects the Safe Math Expression Engine to time-stepped simulations. It applies explicit update rules to a state snapshot, advances simulation time, and emits inspectable causal events and graph edges. It is game-agnostic: physics, ecology, resource systems, agent worlds and fictional research universes can all use the same contract.

## Transition semantics

For state (S_t), transition model (M), and fixed step (Delta t):

[
S_{t+1}=F(S_t,M,Delta t)
]

Every rule reads the same immutable (S_t). All computed outputs are committed together to form (S_{t+1}). Rule order therefore cannot make one rule observe another rule's partial update. Each target may have at most one update rule per tick.

The engine is deterministic: the same state and model produce the same next state and trace. It does not choose actions, introduce randomness, access external services or write canonical host state.

## Data contracts

- State: `matrixgame.causal-state.v1`
- Transition model: `matrixgame.causal-model.v1`
- Event trace and causal edges: `matrixgame.causal-events.v1`
- Formula expressions: `matrixgame.expression-ast.v1`

A state stores a world ID, integer tick, simulation time, and an array of variables. Each variable has a finite numeric value and an SI base-dimension vector (M, L, T, I, Theta, N, J). The transition model declares a positive `dt` and rules with a unique ID, target variable and parsed expression AST.

The reserved symbol `dt` has the SI dimension of time. Every other symbol must refer to an existing state variable. Each rule expression must have the same dimensions as its target variable.

## Trace and causal interpretation

For each updated variable, the engine emits:
- deterministic event ID, model/rule identity, tick and simulation time;
- before, after and delta values;
- the values of the variables read from the previous state;
- causal edges from source variable values at tick (t) to the target value at tick (t+1).

These are **model-declared computational dependencies**, not proof of real-world causation. A causal edge means “this rule used this input to calculate this output.” Empirical causal claims require separate study design and evidence.

## Newtonian learning example

A one-dimensional constant-acceleration example uses semi-implicit Euler:

[
v_{t+1}=v_t+a_tDelta t
]
[
x_{t+1}=x_t+v_{t+1}Delta t
]

With (x_0=0,m), (v_0=0,m/s), (a=0.5,m/s^2), and (Delta t=1,s), the first step yields (v_1=0.5,m/s) and (x_1=0.5,m). This is a numerical integration example, not an exact continuous-time trajectory.

## Safety and limits

- No `eval`, `new Function`, generated code, network or filesystem access.
- Expressions must be AST data produced by the restricted expression parser.
- Positive resource limits cap variables, rules, AST nodes and AST depth.
- Non-finite values, invalid SI dimensions, unknown symbols, duplicate IDs/targets, invalid time steps, dimension mismatches and overflow are rejected.
- Failure is atomic: no next state or partial events are returned.
- Inputs are not mutated.
- No stochastic processes, event scheduler, branching timeline, collision handling or rollback is included in v0.1.

## Run tests

From repository root:

```bash
node --test apps/infinity-canvas-mvp/tests/causal-state-engine.test.js
```

The 12 dedicated tests cover time progression, semi-implicit Euler, simultaneous updates, deterministic replay, event IDs, causal edges, dimensional rejection, duplicate targets, invalid inputs, immutability, atomic overflow failure, getter-backed AST rejection, resource limits and schema JSON parsing. GitHub Actions run #21 passed the complete Infinity Canvas Node suite: 79 tests, 79 passed, 0 failed. Research artifact validation run #41 and Infinity Canvas MVP run #56 also passed. This validates the current test suite, not the scientific adequacy of every model using the engine.

## Reuse roadmap

1. **v0.1 — deterministic state transition:** current scope.
2. **v0.2 — event queue:** scheduled events with deterministic time/priority/ID ordering.
3. **v0.3 — scenario branching:** immutable checkpoints and replay from a selected tick.
4. **v0.4 — agent actions:** validated proposals, preconditions, conflicts and explicit arbitration.
5. **v0.5 — visualization adapter:** map variables, rules and causal edges to Infinity Canvas axes and graph layers.

Domain-specific meaning stays outside the core. MYCELIUM may define water and biodiversity variables; Second Earth may define energy and habitat variables; Boulder Dash may define position and velocity. The engine only enforces declared dimensions and transition semantics.

## Design inspirations

The implementation follows common, inspectable simulation principles without importing another engine:
- [ECS.js](https://github.com/PJensen/ecs-js) emphasizes deterministic, caller-driven stepping and composable state.
- [Sequent](https://github.com/kindredgroup/sequent) describes event timelines, replay and the need to invalidate later history when an earlier point is changed. Branch editing is intentionally deferred here.
- [Agent-driven simulation-engine](https://github.com/francochiaro/simulation-engine) uses semantic event traces as artifacts separate from the visual replay. This module likewise emits data traces rather than pixels.

These projects are design references, not dependencies and not evidence that Matrixgame's implementation is validated.
