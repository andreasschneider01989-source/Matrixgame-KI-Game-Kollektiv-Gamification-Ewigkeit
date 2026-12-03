# Newtonian Gravity Validation v0.1

## Purpose
Extend the reusable Newtonian dynamics core with a game-agnostic pairwise gravity model and independently testable reference calculations.

## Equations
For bodies A and B, displacement from A to B is r = x_B - x_A:
- F_(A on B) = -G m_A m_B r / |r|^3
- F_(B on A) = -F_(A on B)
- g = mu / R^2, where mu = GM\n- T = 2 pi sqrt(a^3 / (mu_1 + mu_2)) for the ideal relative two-body Kepler period

The pair is evaluated once per unordered pair. Forces are accumulated, not integrated here. The host then passes the force-bearing bodies to stepNewtonianWorld.

## Units
- mass: kg
- position: m
- force: N
- G: m^3 kg^-1 s^-2
- mu: m^3 s^-2
- acceleration: m s^-2

## Earth reference
JPL DE440 gives Earth's GM as 398600.435507 km^3/s^2, converted to 3.98600435507e14 m^3/s^2. Using Earth's mean radius 6,371,000 m gives a point-mass estimate near 9.82025 m/s^2. This is not identical to standard gravity 9.80665 m/s^2, which is an exact conventional definition. Actual surface gravity varies with latitude, altitude, Earth's shape and rotation, and local mass distribution.

Sources:
- https://ssd.jpl.nasa.gov/astro_par.html
- https://nssdc.gsfc.nasa.gov/planetary/factsheet/earthfact.html

## Numerical scope and limitations
- Point masses only; no oblateness (J2), tides, atmosphere, terrain, or general relativity.
- Coincident positions are rejected because the point-mass force is singular. No arbitrary softening is silently applied.
- Static bodies remain sources; the host integrator pins their positions. For a fully closed momentum-conserving system, use dynamic bodies for all interacting masses.
- This module computes forces only. It does not own simulation time, mutate canonical state, or decide collisions.
- Pairwise evaluation is O(N^2). Larger systems may later use a Barnes-Hut tree or an established N-body library.

## Orbital reference calculations\nThe fixture solar-system-orbit-reference.v1.json stores ideal two-body estimates for Earth-Sun and Earth-Moon using JPL gravitational parameters. The Earth-Sun result is close to the sidereal year. The Earth-Moon result is intentionally compared with the sidereal month using a tolerance: the real lunar orbit is perturbed by the Sun and other bodies, and a rounded mean distance is not a full osculating orbit solution. These checks validate dimensional consistency and the ideal two-body baseline; they are not ephemeris-grade predictions.\n\n## Verification
Run: node --test apps/infinity-canvas-mvp/tests/newtonian-gravity.test.js

Tests cover direction, inverse-square magnitude, pair symmetry, total force balance, input immutability, Earth reference estimate, invalid inputs, and empty/single-body systems.

## Next validation ladder
1. Earth surface point-mass estimate.
2. Circular two-body orbit with analytic period.
3. Earth-Moon two-body approximation.
4. Sun-Earth two-body approximation.
5. Three-body sensitivity and energy/angular-momentum drift.
6. Compare long integrations against REBOUND (WHFast/IAS15) and JPL ephemeris data.

## Reuse
The module has no game-specific dependencies. ASTERION, MYCELIUM, Second Earth, Boulder Dash, and other hosts may reuse it by providing bodies with SI mass and position fields. Grid-based games may use a documented scale adapter rather than pretending tile units are meters.
