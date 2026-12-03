# Newtonian Dynamics Core v0.1

**Status:** additive prototype; tests authored but not executed here  
**Branch:** `feature/newtonian-dynamics-core-2026-12-03`

## Purpose

Provide one reusable mechanical foundation for Matrixgame simulations. The implementation uses Newton's three laws in a classical, non-relativistic, inertial-frame model. It is suitable for ordinary game-scale motion and many engineering-style prototypes, not a universal model of all physics.

## Three laws as simulation rules

1. **Inertia:** if the net force is zero, velocity remains constant. Position changes uniformly over time.
2. **Dynamics:** force changes momentum. For constant mass, `F = m*a`, so `a = F/m`.
3. **Interaction pairs:** for a pairwise interaction, the force on A due to B is equal and opposite to the force on B due to A.

The implementation stores force as a vector and accumulates all forces before advancing the world. `applyPairForce(A, B, forceOnB)` applies the equal/opposite pair exactly once.

## Body data contract

Each body declares:

- `id`: stable unique identifier;
- `massKg`: positive mass in kilograms;
- `positionM`: x/y/z position in metres;
- `velocityMps`: x/y/z velocity in metres per second;
- `forceN`: accumulated force in newtons;
- optional `isStatic`: fixed world object.

After a step, the body also exposes `accelerationMps2` and `lastNetForceN`. The per-step `forceN` accumulator is reset for the next iteration.

## Time integration

`stepNewtonianWorld(bodies, dtSeconds)` uses semi-implicit Euler:

```text
a(t) = F_net(t) / m
v(t + dt) = v(t) + a(t) * dt
x(t + dt) = x(t) + v(t + dt) * dt
```

The host controls the time step. Prefer a fixed time step for reproducibility. Smaller steps generally improve stability at additional computational cost. This integrator is simple and suitable for a first prototype; later modules may add Verlet, Runge–Kutta or adaptive integration behind the same contract.

## Important physical boundaries

- A Newtonian inertial reference frame is assumed.
- Classical mechanics is an approximation at speeds much smaller than the speed of light and outside regimes where quantum effects dominate.
- Newton's third law is implemented for explicit pairwise mechanical interactions. In electromagnetism, fields can carry momentum, so a simple equal/opposite particle-force pair is not universally sufficient.
- For angular-momentum conservation, central forces or explicit torque/field accounting may be required.
- This module does not yet implement gravity, collision detection, friction, rigid-body rotation, fluid dynamics, thermodynamics, relativistic effects or quantum mechanics.
- A game-specific variable such as motivation, trust or biodiversity is not a physical mass or force. Such variables need their own domain model and may only be coupled through explicitly declared conversion/rule modules.

## Design rules for reusable simulations

- The physics module is game-agnostic; no ASTERION, MYCELIUM or Boulder Dash assumptions are embedded.
- The module returns new body records and does not mutate its inputs.
- The module does not write canonical world state; the host decides whether to commit returned state.
- SI units are explicit in field names.
- One iteration is one call to `stepNewtonianWorld`; the host owns tick numbering and simulation clock.
- Apply each interaction pair once, not once per participant.

## Example interaction

A 2 kg body receives a net force of 10 N along +x:

`a = 10 / 2 = 5 m/s²`.

With `dt = 0.5 s` and initial velocity zero, semi-implicit Euler gives:

`v_next = 2.5 m/s`, `x_next = 1.25 m`.

## Next extensions

1. Newtonian gravity with pairwise equal/opposite forces.
2. Collision broad-phase and contact constraints.
3. Friction, restitution and rigid-body rotation.
4. Force/energy/momentum diagnostics.
5. Causal Graph events for force provenance and delayed effects.
6. Java adapter for the existing Matrixgame simulation classes.

## Scientific references

- NASA, *Chapter 3: Gravity & Mechanics*: Newton's three laws and SI force units.
- MIT OpenCourseWare, *Newton's Laws of Motion*: interaction pairs and limits of classical mechanics.
- University of Texas at Austin, *Introduction to Celestial Mechanics*: Newtonian mechanics as an approximation outside relativistic/high-curvature regimes.
