# Round-body collisions in 2D and 3D — Matrixgame specification v0.2

**Date:** 20 December 2026  
**Status:** executable Java reference prototype on a feature branch stacked on PR #207  
**Epistemic class:** MODEL / SOFTWARE CONTRACT  
**Empirical material validation:** NOT PERFORMED

## 1. Why this is an extension, not a second engine

The existing `modules/grid-physics-core` already contains recursive spatial grids, explicit density semantics, 2D zoom, AABB impact response, and separate Unit-Fight mechanics. The round-body work adds the collision geometry the existing first milestone does not contain. It does not replace `PhysicsEngine`, `GameWorld`, Gravity Lab, the Unit-Fight runtime, or Infinity Canvas.

The next eventual integration should be an explicit policy adapter, for example `AABB`, `ROUND_BODY`, `MERGE`, `BOUNCE`, or `BOUNCE_WITH_DAMAGE`, with immutable before/after snapshots. No legacy default should change silently.

## 2. Geometry and density

A homogeneous planar disk has area

\[
A=\pi r^2,\qquad m=\sigma A,
\]

where \(\sigma\) is areal density in kg/m². A homogeneous sphere has volume

\[
V=\frac{4}{3}\pi r^3,\qquad m=\rho V,
\]

where \(\rho\) is volumetric density in kg/m³.

The constructor stores mass and density but rejects inconsistent combinations. This prevents a unit from silently having one mass in Newton's equations and another implied by its geometry. A planar circle is not automatically a top-down projection of a 3D sphere. A projection requires a specified physical thickness and a declared mapping.

## 3. Contact detection

Let the center displacement be \(\mathbf d=\mathbf x_B-\mathbf x_A\), distance \(d=\|\mathbf d\|\), and radii \(r_A,r_B\). A contact exists when

\[
d\le r_A+r_B,
\qquad \delta=r_A+r_B-d.
\]

For non-coincident centers the contact normal is \(\mathbf n=\mathbf d/d\). If centers coincide, the prototype chooses a deterministic fallback normal opposite the relative velocity, or +X if relative velocity is also zero. This removes a numerical singularity but does not claim a unique physical contact normal for coincident centers.

## 4. Normal impulse

For \(\mathbf v_{rel}=\mathbf v_B-\mathbf v_A\), the normal approach speed is

\[
u=\max(0,-\mathbf v_{rel}\cdot\mathbf n).
\]

With inverse masses \(w_i=1/m_i\) for movable bodies and \(w_i=0\) for immovable bodies, the frictionless normal impulse magnitude is

\[
J=\frac{(1+e)u}{w_A+w_B}.
\]

The velocities update as

\[
\mathbf v_A'=\mathbf v_A-Jw_A\mathbf n,
\qquad
\mathbf v_B'=\mathbf v_B+Jw_B\mathbf n.
\]

Tangential velocity is unchanged. The model uses the smaller of the two material restitution coefficients as a conservative first pair rule. A measured pair-specific restitution or a calibrated contact model can replace this later.

## 5. Energy and thermal accounting

The effective reduced mass of the movable pair is

\[
\mu_{eff}=\frac{1}{w_A+w_B}.
\]

For an approaching pair, the incoming normal kinetic-energy budget is

\[
E_{n,in}=\frac12\mu_{eff}u^2.
\]

With restitution \(0\le e\le1\), the remaining normal energy is \(E_{n,out}=e^2E_{n,in}\), so the dissipated normal translational energy is

\[
E_{diss}=E_{n,in}(1-e^2).
\]

The code partitions this amount using explicit material/game parameters:

\[
E_{heat}=\eta_h E_{diss},\quad
E_{def}=\eta_d E_{diss},\quad
E_{unallocated}=E_{diss}-E_{heat}-E_{def}.
\]

The parameter constraint \(\eta_h+\eta_d\le1\) ensures that the ledger cannot allocate more energy than was dissipated. A simple lumped equilibrium temperature estimate is

\[
\Delta T=\frac{E_{heat}}{m_Ac_A+m_Bc_B}.
\]

This estimate assumes the generated heat equilibrates across the two bodies and ignores transient conduction, contact resistance, spatial gradients and environmental heat loss. It is an educational energy-ledger approximation, not a temperature predictor for real impacts.

A restitution coefficient below one is an empirical summary of normal rebound behaviour; the missing normal translational kinetic energy can be transferred into deformation, heat, waves, sound and other internal modes. It is not correct to say all lost translational energy becomes heat. See [LibreTexts — Impulse and Momentum: Collisions](https://eng.libretexts.org/Bookshelves/Mechanical_Engineering/Introductory_Dynamics%3A_2D_Kinematics_and_Kinetics_of_Point_Masses_and_Rigid_Bodies_%28Steeneken%29/02%3A_Dynamics_of_Point_Masses/08%3A_Impulse_and_Momentum/8.05%3A_Collisions).

## 6. Unit-Fight damage is a separate model

The prototype allocates half of the modeled deformation-energy budget to each body, subtracts its material/game threshold, and converts the remainder with an explicit `damagePerJoule` coefficient:

\[
D_i=\max\left(0,\frac{E_{def}}{2}-E_{threshold,i}\right)k_i.
\]

The resulting health change is bounded by the current health. This is a transparent game mechanic, not a universal law of impact damage. Real damage requires geometry, material constitutive law, contact area, stress and strain, strain rate, fracture toughness, temperature, defects and validation against measurements. The coefficient must be calibrated for the game balance, not presented as material science.

## 7. Executable status and tests

The Java reference adds:
- `RoundBodyCollisionCore.java` — disks, spheres, material properties, contact detection, normal impulse and energy ledger;
- `RoundBodyCollisionSelfTest.java` — geometry/density, dimension checks, elastic and inelastic response, energy closure, static boundary, separating overlap, coincident centers and invalid material checks;
- `RoundBodyCollisionDemo.java` — deterministic Java-to-JSON fixture;
- `examples/round-collision-viewer/index.html` — read-only 2D/3D-projection viewer.

Local validation on 20 December 2026:

```text
javac --release 17 -Xlint:all -Werror  PASS
34 assertions passed across 11 round-body test groups.
JSON parse of generated demo fixture  PASS
HTML static checks: 9 unique IDs  PASS
JavaScript syntax check  PASS
```

The demo is synthetic. No external material table, measured collision trace, experimental impact curve or Infinity Canvas bridge has been added.

## 8. Next technical increments

1. Add momentum and kinetic-energy invariant tests across multiple mass ratios and off-axis impacts.
2. Add tangential friction impulse and rotation only after a clear angular-momentum contract is specified.
3. Add a compliant/Hertz contact experiment and compare its force-time curve with the instantaneous impulse approximation.
4. Add temperature-dependent material response only with sourced material data and a heat-transfer boundary model.
5. Add continuous collision detection for fast bodies and a broad phase for larger populations.
6. Add a read-only `WorldSnapshot` adapter and then embed the renderer into the existing Infinity Canvas without duplicating physics in JavaScript.
7. Consider LUMINI formulas for mass/volume/density and energy-ledger equations; keep time-stepping/contact dynamics in Java until LUMINI's model IR supports the required dynamic semantics.

## 9. Priority and integration gate

This feature branch is stacked on draft PR #207. The repository's existing P0/P1 chain #168 → #174 → #175 → #177 and Issue #272 reproducible-slice gate remain unchanged. This extension is an isolated reviewable prototype; it must not be merged or wired into the live simulator ahead of its prerequisites and human review.


**GitHub Actions:** Run [#50676437623](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/50676437623) for head `a436865231db047147b79b6aecf6f8852ad22c6d` completed successfully: Java 17 compilation, existing GridPhysicsCore tests, round-body tests, and byte-identical regenerated fixture comparison all passed.
