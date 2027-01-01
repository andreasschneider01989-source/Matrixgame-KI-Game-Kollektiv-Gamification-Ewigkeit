# Matrixgame Physics Foundations — Newton, Gravitation, Geometry, Waves and Medium Analogies

**Version:** 0.1.0  
**Date:** 2026-12-30  
**Status:** RESEARCH NOTE + DIDACTIC / QUEST SPECIFICATION  
**Scope:** Conceptual integration of the 30 Dec 2026 discussion. Documentation only; no new solver or experimental apparatus is implemented here.

## Executive summary

This note records a useful Matrixgame learning pivot: Newton's three laws of motion are not, by themselves, a complete inventory of all physical interactions. They describe how forces govern motion and how interaction forces relate. Newton's universal law of gravitation is a separate **force law** specifying one particular interaction.

The central correction is important:

> The inverse-square dependence and proportionality to both masses do not follow from the three motion axioms alone. They require additional empirical and geometric content. Once the gravitational force law is supplied, Newton's second and third laws let us derive the motion of both bodies consistently.

The same separation is needed in wave physics. Sound is a mechanical disturbance in matter; electromagnetic waves do not require a mechanical ether and can propagate through vacuum. A plasma is a real medium containing free charges and has its own dispersion relation, but it is not an established universal "electron ether." The labels **molecular ether** and **electron ether** may be retained as explicitly marked historical metaphors or hypotheses, never as established entities.

This note connects to existing work rather than creating duplicate infrastructure:
- [Physics A–Z Atlas](PHYSICS_AZ_ATLAS.md)
- [Proton–electron mass ratio and 2D core–satellite research](RESEARCH_PROTON_ELECTRON_RATIO_AND_2D_SHELL_EXCHANGE.md)
- [Issue #269 — Gravity Lab: Solar-System and Earth-drop scenes](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/269)
- [Issue #272 — Evidence-aware World-Model Bridge](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/272)

No second Newton solver, physics engine, evidence schema, quest engine or Canvas renderer should be introduced.

## 1. Epistemic and mathematical categories

Use these categories consistently in LUMINI, knowledge nodes, research signals and quests:

| Type | Meaning | Example |
|---|---|---|
| AXIOM / PRINCIPLE | Foundational rule adopted within a theory, with a stated domain | Newton's three laws of motion |
| DEFINITION | Meaning assigned to a quantity or operation | Acceleration \(a=dv/dt\) |
| FORCE_LAW | Specifies a particular force as a function of physical state | Newtonian universal gravitation |
| FIELD_MODEL | Describes a field and its source/response relation | Newtonian gravitational field \(\mathbf g\) |
| GEOMETRIC_DERIVATION | Mathematical consequence of explicit geometric and symmetry assumptions | \(1/r^2\) radial flux dilution in 3D |
| EMPIRICAL_CONSTANT | Parameter determined by measurement | \(G\) |
| CONSTITUTIVE_RELATION | Material/state relation needed to close a model | Ideal-gas equation; bulk modulus |
| MODEL_ASSUMPTION | Simplification declared for a calculation | Spherically symmetric, non-rotating Earth |
| HYPOTHESIS | Testable proposal not yet established | A new physical interpretation of a mass-ratio pattern |
| ANALOGY_ONLY | Teaching analogy, not a physical identity | Calling air a "molecular ether" |
| OPEN_QUESTION | Unresolved question with a possible test path | Whether a proposed extra interaction predicts independent observables |

A diagram or simulation may connect nodes with DERIVES_FROM, REQUIRES, SUPPORTS, TESTS, ANALOGY_ONLY, CHALLENGES or IMPLEMENTS. These relation types must not be conflated.

## 2. Newton's three motion laws and the separate gravity force law

### 2.1 Motion laws

For a body of constant inertial mass in an inertial frame, the familiar form of Newton's second law is:

\[
\sum \mathbf F = m_i \mathbf a.
\]

The more general Newtonian form is:

\[
\sum \mathbf F = \frac{d\mathbf p}{dt},
\qquad \mathbf p=m_i\mathbf v.
\]

Newton's third law for an isolated pairwise interaction is:

\[
\mathbf F_{1\to2}=-\mathbf F_{2\to1}.
\]

The first law identifies inertial motion when the net force is zero. The second relates net force to momentum change. The third constrains paired interaction forces. They do **not** specify which forces exist or the detailed dependence of every force on distance, mass, charge, velocity or material state.

### 2.2 Universal gravitation is a separate force law

For two point masses, or two spherically symmetric bodies treated as point masses outside them, Newtonian gravitation is:

\[
F_G=G\frac{m_{g1}m_{g2}}{r^2}.
\]

In vector form, with \(\mathbf r=\mathbf r_2-\mathbf r_1\):

\[
\mathbf F_{1\to2}
=
-Gm_{g1}m_{g2}\frac{\mathbf r}{|\mathbf r|^3},
\qquad
\mathbf F_{2\to1}=-\mathbf F_{1\to2}.
\]

Here \(m_g\) denotes gravitational mass. Newtonian dynamics also uses inertial mass \(m_i\). Their equivalence is an empirical fact supported to high precision; in the standard Newtonian model they are identified (or their ratio is absorbed into the gravitational-field calibration).

The gravity law is not conventionally called a fourth motion axiom because it is a **particular interaction law**, not a universal rule for the motion of every body under every possible force. A spring force, electric force, contact force or drag force can all be inserted into Newton's motion laws without changing their role.

### 2.3 What follows—and what does not

Given the gravity force law:
- Doubling either gravitational mass while holding the other mass and separation fixed doubles the pair force.
- Doubling both masses at fixed separation multiplies the pair force by four.
- Doubling separation at fixed masses reduces the force to one quarter.
- The paired forces are equal in magnitude and opposite in direction.
- Both bodies accelerate; the smaller mass has the larger acceleration magnitude.

For a test body near a much larger spherical source:

\[
F_G=G\frac{M_gm_g}{r^2},
\qquad
m_i a=F_G.
\]

If \(m_g/m_i\) is the same universal ratio for test bodies, it cancels into the calibrated field strength. With the usual identification \(m_g=m_i=m\):

\[
a=g(r)=\frac{GM}{r^2}.
\]

Thus doubling the test mass doubles its gravitational force but does **not** double its free-fall acceleration. The test mass cancels. Doubling the source mass at fixed radius doubles the idealized gravitational field and the test body's acceleration.

Newton's third law explains the equal-and-opposite force on the source. It does not by itself determine the inverse-square law or the dependence on either mass.

### 2.4 Why the three motion laws alone cannot derive gravity

The motion laws are compatible with many possible force laws. For example, each of these can be used with \(F=ma\):
- a spring law \(F=-kx\);
- Coulomb's inverse-square electric force;
- a constant applied force;
- a hypothetical central force proportional to \(1/r^3\).

The motion axioms do not choose between them. To identify gravity, one needs observations and a specific empirical force law. Newton's synthesis connected terrestrial falling motion, lunar motion and planetary astronomy; Kepler's laws and earlier observational work were important ingredients.

This is why the didactic sequence should show two complementary layers:

1. **Dynamics:** if a net force is known, what motion follows?
2. **Interaction model:** what force does this physical situation produce?

## 3. The inverse-square law and three-dimensional geometry

The geometric argument is valid when its assumptions are stated.

For a spherically symmetric source in three Euclidean spatial dimensions, a sphere of radius \(r\) has area:

\[
A(r)=4\pi r^2.
\]

If a radial field has a conserved, isotropic total flux through every such sphere, then its magnitude must scale as:

\[
|\mathbf g(r)|\propto\frac{1}{4\pi r^2}
\propto\frac{1}{r^2}.
\]

For Newtonian gravity the corresponding Gauss-law statement is:

\[
\oint \mathbf g\cdot d\mathbf A=-4\pi GM.
\]

Spherical symmetry then gives:

\[
\mathbf g(r)=-\frac{GM}{r^2}\hat{\mathbf r}.
\]

The geometry explains the radial dilution **once** isotropy and constant flux are assumed. It does not, by itself, prove that gravity is an inverse-square interaction; that physical field law is supported by observation and embedded in Newtonian theory.

In \(d\) Euclidean spatial dimensions, the area of a radius-\(r\) hypersphere scales as:

\[
A_{d-1}(r)=\Omega_{d-1}r^{d-1}.
\]

Under the same isotropic constant-flux assumption, radial field magnitude scales as:

\[
|\mathbf g_d(r)|\propto r^{-(d-1)}.
\]

For \(d=2,3,4\), the educational comparison is therefore \(1/r\), \(1/r^2\), and \(1/r^3\), respectively. The coupling constant and potential law must be dimensionally reformulated for each dimension. In particular, the 2D logarithmic potential is not the same as the 3D \(1/r\) potential.

**Boundary:** observing an inverse-square law is consistent with a 3D isotropic radial-flux model, but it is not a standalone proof that space has exactly three dimensions. This is already an explicit safeguard in issue #272; reuse its d-dimensional geometry and Gauss-law work.

## 4. Earth-surface gravity and mutual attraction

In the idealized model of a spherical, non-rotating Earth, the external gravitational field is equivalent to that of a point mass \(M_E\) at Earth's centre:

\[
g(r)=\frac{GM_E}{r^2}.
\]

Near the surface this is approximately constant over small height changes, giving the familiar local value near \(9.81\ \mathrm{m\,s^{-2}}\). The conventional standard acceleration is \(g_n=9.80665\ \mathrm{m\,s^{-2}}\); it is a defined conventional value, not a universal constant or the exact local acceleration everywhere.

A falling object and Earth attract one another. In a two-body model, the common centre of mass (barycentre) is inertial if the system is isolated, while each body accelerates in response to the same-magnitude pair force. Because Earth's mass is enormous compared with a dropped object's mass, Earth's acceleration is usually imperceptible.

Real local gravity is not exactly a radial field of a perfect sphere: Earth's rotation, oblateness, altitude, latitude and local mass distribution matter. For a first learning quest these effects can be intentionally switched off, then introduced as separate model layers.

## 5. Sound, electromagnetic waves and the "ether-level" analogy

### 5.1 Sound has a material propagation medium

Sound in air, helium, liquids or solids is a mechanical disturbance involving the medium's pressure, density, elastic response and particle motion. A common fluid expression is:

\[
v_s=\sqrt{\frac{B}{\rho}},
\]

where \(B\) is the appropriate bulk modulus and \(\rho\) is mass density.

For an ideal gas:

\[
v_s=\sqrt{\frac{\gamma RT}{M}},
\]

where \(T\) is absolute temperature, \(M\) molar mass and \(\gamma\) the heat-capacity ratio. At fixed temperature this ideal-gas expression is independent of ambient pressure/density because the corresponding factors cancel. Real-gas, high-pressure, non-equilibrium and strong-dispersion regimes require more complete models.

Helium changes the speed of sound mainly because its molar mass and thermodynamic properties differ from those of air. The familiar higher-sounding helium voice is not simply the vocal-fold fundamental frequency being multiplied by the gas-density ratio: the resonant frequencies (formants) of the vocal tract shift because the speed of sound changes. Sound speed and voice pitch/formants are different observables.

### 5.2 Electromagnetic waves do not need a mechanical ether

Electromagnetic fields propagate in vacuum. In modern classical electrodynamics, Maxwell's field equations determine their propagation; in quantum electrodynamics, photons are quanta/excitations of the electromagnetic field. A material gas, a sea of electrons, or a mechanical substrate is not required as a universal carrier.

Light entering a stationary, transparent material usually keeps its frequency at a stationary interface while its phase velocity and wavelength in the material change:

\[
v_{\mathrm{phase}}=\frac{c}{n},
\qquad
\lambda_{\mathrm{medium}}=\frac{\lambda_0}{n}
\]

for a simple transparent, non-magnetic, weakly dispersive material. Frequency conversion requires a time-dependent medium, motion, nonlinear interaction or another specified mechanism; a static index change alone does not imply a red/blue shift.

### 5.3 Plasma is a real medium, not an "electron ether"

A plasma contains free electrons and ions. Its free-charge response changes electromagnetic dispersion. In the ideal cold, homogeneous, unmagnetized, collisionless plasma model, transverse electromagnetic waves obey:

\[
\omega^2=\omega_p^2+c^2k^2,
\qquad
\omega_p^2=\frac{n_e e^2}{\varepsilon_0m_e}.
\]

For \(\omega>\omega_p\):

\[
v_p=\frac{\omega}{k}
=\frac{c}{\sqrt{1-\omega_p^2/\omega^2}}>c,
\]

\[
v_g=\frac{d\omega}{dk}
=c\sqrt{1-\omega_p^2/\omega^2}<c,
\]

and in this ideal model:

\[
v_pv_g=c^2.
\]

A superluminal phase velocity is not a faster-than-light photon or a faster-than-light information channel. It tracks the motion of a phase surface; a causal signal front is not transported at that phase velocity. As the plasma frequency approaches the wave frequency, group velocity approaches zero. Below the ideal cutoff there is no freely propagating transverse mode of that frequency in an infinite homogeneous plasma; the field is evanescent. Exactly at cutoff, k = 0. Above cutoff, a propagating transverse mode exists. Finite plasma layers can still show reflection and evanescent penetration at boundaries. Real plasmas may require thermal, collision, magnetic-field and boundary corrections.

Increasing voltage does **not** automatically increase bulk electron density in a transparent solid or gas by a simple universal rule. Voltage, electric-field strength, polarization of bound charges, conductivity, ionization and plasma density are different variables. Electro-optic Pockels/Kerr effects change material refractive index through electric fields; plasma dispersion depends on free-electron density. These are separate experiment classes.

### 5.4 Classification of the proposed "levels"

| Proposed phrase | Scientifically safe mapping | Project status |
|---|---|---|
| "Molecular ether" / "air ether" | Air or another material medium supporting mechanical sound waves | ANALOGY_ONLY; use "acoustic medium" in equations |
| "Electron ether" | No established universal entity; distinguish a plasma, a conductor, a dielectric and the electromagnetic field | HYPOTHESIS only if a precise, testable model is defined |
| Light as an electron–proton wave | Not the standard account; electromagnetic radiation is an electromagnetic field excitation, with photon description in quantum theory | NOT_ESTABLISHED; do not store as FACT |
| Vacuum as absence of ordinary material particles | Useful first approximation; quantum fields remain part of modern field theory | MODEL with stated scope, not "nothing exists" |
| Similarity between sound and light | Both can be described by waves and dispersion, but their physical carriers and governing equations differ | ANALOGY_ONLY + compare equations |

The historical luminiferous ether was a proposed mechanical medium for light. The classic Michelson–Morley experiment did not find the expected ether-wind effect of the then-standard stationary-ether models. Special relativity removes the need for such a preferred mechanical rest frame. This historical result should not be overstated as a single experiment disproving every imaginable theory that can be labelled "ether"; any modern alternative must make distinct, falsifiable predictions.

## 6. Relativity and the around-the-world clock experiment

The Hafele–Keating experiment took place in October 1971. Four caesium-beam atomic clocks were carried on regularly scheduled **commercial jet flights**, once eastward and once westward around the world; these were not described in the original papers as supersonic aircraft flights.

Relative to the U.S. Naval Observatory time scale, the paper's predicted differences were:
- eastward: \(-40\pm23\) ns;
- westward: \(+275\pm21\) ns.

The reported observations were:
- eastward: \(-59\pm10\) ns;
- westward: \(+273\pm7\) ns.

The calculation includes both kinematic time dilation associated with the aircraft's motion and gravitational time dilation associated with the clocks' differing gravitational potential. The agreement tests these relativistic clock-rate predictions. It is **not** an experiment that directly measures an ether wind; that is a different experimental question from Michelson–Morley.

For Matrixgame, treat this as a case study in prediction discipline:
1. record the model before looking at the result;
2. preserve sign convention, reference clock, route, altitude and uncertainty;
3. compare predicted and measured values;
4. do not claim a broader theory is proved by one experiment;
5. separate empirical support from philosophical interpretation.

## 7. Relationship to the proton/electron mass-ratio and 3D symmetry research

Cross-link, do not merge prematurely, with the existing proton–electron mass-ratio research note.

The existing arithmetic factorization based on a selected one-sixth-electron-mass unit is an exact property of the chosen arithmetic operation and CODATA input. It is not by itself evidence that a proton or electron contains physical substructures in ratios of \(2^3\), \(3^3\), or other partitions.

For any proposed link from mass ratios to gravitation or spatial symmetry, require:
- a dimensional and unit-consistent derivation;
- a declared physical mechanism or field equation;
- a prediction not used to select the original scaling or rounding rule;
- an independent observable and uncertainty budget;
- comparison against standard gravitational, electromagnetic and quantum models;
- preregistered alternatives/null models to control post-hoc pattern selection.

An appealing integer pattern is a HYPOTHESIS_GENERATOR, not a physical conclusion.

## 8. Knowledge graph nodes and cross-links

Suggested stable concept IDs:

| ID | Type | Title | Status / relation |
|---|---|---|---|
| PHY.NEWTON.MOTION_LAWS | LAW | Newton's three laws of motion | Established classical framework |
| PHY.GRAVITY.NEWTON_UNIVERSAL_LAW | FORCE_LAW | Newtonian universal gravitation | Established within Newtonian domain |
| PHY.GRAVITY.ACTION_REACTION_PAIR | LAW | Equal/opposite pair forces | Newton III application |
| PHY.GRAVITY.GAUSS_RADIAL_FLUX | GEOMETRIC_DERIVATION | Radial flux and inverse-square scaling | Conditional on symmetry and flux law |
| PHY.GRAVITY.EARTH_LOCAL_G | FIELD_MODEL | Local Earth gravitational field | Approximation with local corrections |
| PHY.WAVE.SOUND_MATERIAL_MEDIUM | CONCEPT | Mechanical sound propagation | Material medium required |
| PHY.WAVE.EM_FIELD_VACUUM | CONCEPT | Electromagnetic propagation in vacuum | No mechanical ether required |
| PHY.PLASMA.TRANSVERSE_DISPERSION | MODEL | Cold-plasma transverse EM dispersion | Explicit idealization |
| PHY.HISTORY.LUMINIFEROUS_ETHER | HISTORICAL_MODEL | 19th-century light-bearing ether | Historical; expected ether-wind signal not detected |
| PHY.MATRIX.ETHER_LEVEL_METAPHOR | ANALOGY_ONLY | "Molecular/electron ether" vocabulary | Must not be presented as standard ontology |
| PHY.RELATIVITY.HAFELE_KEATING_1971 | EXPERIMENT | Around-the-world atomic-clock experiment | Relativistic prediction/measurement comparison |
| PHY.MASS.PROTON_ELECTRON_RATIO | RESEARCH_LINK | Proton/electron mass-ratio exploration | Separate hypothesis track |

Recommended edges:
- NEWTON_MOTION_LAWS REQUIRES force specifications for a concrete trajectory.
- NEWTON_UNIVERSAL_LAW IMPLEMENTS a gravitational force specification.
- ACTION_REACTION_PAIR SUPPORTS momentum conservation in an isolated pair model.
- GAUSS_RADIAL_FLUX DERIVES_FROM spherical symmetry + constant radial flux assumptions.
- SOUND_MATERIAL_MEDIUM CONTRASTS_WITH EM_FIELD_VACUUM.
- TRANSVERSE_DISPERSION MODELS plasma response, not an ether substrate.
- ETHER_LEVEL_METAPHOR ANALOGY_ONLY acoustic / plasma descriptions.
- HAFELE_KEATING_1971 TESTS relativistic clock-rate predictions, not ether drift.

## 9. Didactic learning quests

All quests are retry-friendly. A wrong answer is diagnostic information, not a penalty. Each quest separates: prediction → assumptions → calculation → comparison → revision.

### DQ-001 — Motion axiom or force law?

**Prompt:** Could Newton's three motion laws alone tell us whether a force is proportional to \(1/r^2\), \(1/r^3\), or follows Hooke's law?

**Task:** Compare a spring-force model \(F=-kx\) with Newtonian gravity. Show that both can be inserted into \(F=ma\), while the motion axioms do not choose either force law.

**Acceptance:** learner labels motion law vs force law, states the missing empirical input, and gives one counterexample force law.

### DQ-002 — Double mass: force versus acceleration

**Prompt:** A source mass \(M\) attracts a test mass \(m\) at fixed separation. Predict what happens if (a) \(m\) doubles and (b) \(M\) doubles.

**Acceptance:** force doubles in either case; the test body's free-fall acceleration is independent of its own test mass in the ideal Newtonian model; the source body's acceleration depends on the other body's mass.

### DQ-003 — Where does the square come from?

**Prompt:** A radial flux crosses circles, spheres or 3-spheres in \(d=2,3,4\).

**Task:** Start from \(A_{d-1}(r)=\Omega_{d-1}r^{d-1}\), state the constant-flux assumption, and derive the field-magnitude scaling.

**Acceptance:** derives \(1/r\), \(1/r^2\), and \(1/r^3\); explains why this is conditional geometry, not a proof of physical dimension or the origin of gravity.

### DQ-004 — The Earth and its barycentre

**Prompt:** Why does a dropped object pull Earth upward even though Earth barely moves?

**Task:** Draw a two-body force pair and compare accelerations using the same force and different inertial masses.

**Acceptance:** equal/opposite forces act on different bodies; centre-of-mass motion is distinguished from either body's motion; ideal spherical Earth assumption is named.

### DQ-005 — Medium or field?

**Prompt:** Sound needs matter. Does light need an analogous mechanical medium?

**Task:** Compare the sound-wave equation with Maxwell's vacuum-wave picture; classify "air ether" as analogy and "electron ether" as an unestablished hypothesis unless a testable model is supplied.

**Acceptance:** explains that plasma is a real ionized medium, but is not a universal carrier for light; identifies photons/EM field without describing light as an electron–proton mechanical wave.

### DQ-006 — Phase, group and signal in a plasma

**Prompt:** In the ideal cold-plasma model, \(v_p>c\) but \(v_g<c\). Is that an information channel faster than light?

**Task:** Derive \(v_pv_g=c^2\) for the stated dispersion relation and explain why phase velocity is not signal-front velocity.

**Acceptance:** gives the model assumptions, cutoff condition \(\omega>\omega_p\) for propagation, and the causal-information distinction.

### DQ-007 — Evidence audit: clocks and ether

**Prompt:** What did Hafele–Keating measure, and what did Michelson–Morley test?

**Task:** Compare predictions and observations in the 1971 clock experiment; separately explain the 1887 ether-wind test.

**Acceptance:** correctly states commercial-jet flights (not supersonic), east/west values and uncertainty; distinguishes clock-rate tests from ether-drift tests; avoids claiming one experiment proves all of relativity or disproves every imaginable ether-labelled theory.

## 10. Research quests and implementation gates

### RQ-001 — Newton/Kepler source and derivation audit

Reconstruct the historical reasoning from terrestrial fall, lunar orbit, Kepler's laws and Newton's motion laws. Preserve a clear distinction between mathematical deduction, empirical generalization and historical interpretation.

**Deliverable:** claim ledger with source, date, exact claim, epistemic type, assumptions, and a note on what is not derived from the motion axioms alone.

### RQ-002 — D-dimensional radial field benchmark

Reuse issue #272's Gauss-law/d-dimensional geometry contract. Produce analytic fixtures for \(d=2,3,4\), unit tests for field scaling, and potential functions with the 2D logarithmic case handled explicitly.

**Gate:** no new gravity solver; reference calculations and tests only until the existing Gravity Lab integration path is reviewed.

### RQ-003 — Newtonian pair-force audit in the existing Gravity Lab

Use the engine and task order tracked in issue #269. Verify equal/opposite force vectors, total momentum behaviour, inverse-square scaling, source/test mass scaling, units and convergence.

**Gate:** no duplicate engine or new force implementation until the overlapping Gravity Lab PR paths in #269 are reconciled.

### RQ-004 — Wave-medium comparison model

Build a small, dimensionally checked comparison of:
- sound in ideal gases;
- light in a stationary dielectric;
- transverse EM waves in an ideal cold plasma.

Keep carrier, dispersion relation, frequency, wavelength, phase velocity, group velocity, signal causality, density and field strength as separate typed variables.

**Gate:** model and literature comparison first; no home-built high-voltage or plasma apparatus. Any physical plasma experiment belongs in a properly equipped, supervised laboratory.

### RQ-005 — "Ether-level" hypothesis operationalization

If the metaphor is intended to mean more than an analogy, define:
- physical state variables and degrees of freedom;
- coupling to matter and EM fields;
- preferred frame or Lorentz-invariant formulation;
- equations and units;
- a prediction that differs from Maxwell/relativity/plasma models;
- an experiment and uncertainty budget that could falsify the proposal.

**Gate:** until those items exist, store "molecular ether" and "electron ether" as ANALOGY_ONLY / OPEN, not as physical entities or accepted mechanisms.

### RQ-006 — Proton/electron mass-ratio bridge

Cross-reference the existing ratio/factorization document and test any proposed \(2^3\), \(3^3\), sixfold or 3D-symmetry relation against independent measurements. Keep arithmetic identity, physical interpretation and predictive success as separate records.

## 11. Integration with existing Matrixgame work

- **#269 Gravity Lab:** authoritative implementation planning for Earth-drop and Solar-System Newtonian simulation. Reuse its existing engine/PR stack; do not create a third solver.
- **#272 Master Quest:** authoritative evidence-aware bridge for typed claims, \(d\)-dimensional geometry, Gauss-law radial scaling, proof-to-simulation and learning quests.
- **Physics A–Z Atlas:** add this note as the navigation entry for Newtonian foundations and wave/medium distinctions.
- **Proton/electron ratio research:** link as a separate hypothesis strand, with explicit null models and independent-prediction requirements.
- **LUMINI / Knowledge Graph:** use the stable concept IDs and epistemic relation types above. Do not copy model outputs into FACT records.
- **Infinity Canvas:** display model assumptions, source, units, dimension, force law, integrator and epistemic status in the inspector. Canvas remains read-only with respect to the canonical simulation state.
- **Quest system:** use existing quest infrastructure; do not create a parallel quest engine.

## 12. Source register

1. R. Douglas Gregory, *Classical Mechanics*, chapter "Newton's laws of motion and the law of gravitation" (Cambridge University Press; chapter summary distinguishes motion laws from the universal force law): https://www.cambridge.org/core/books/abs/classical-mechanics/newtons-laws-of-motion-and-the-law-of-gravitation/B1C2DDD565465D56FA69872E9E482F83
2. Cambridge University Press, *Philosophical Concepts in Physics*, "Newton's law of universal gravitation" (historical account of lunar fall, inverse-square reasoning and gravitation by spheres): https://www.cambridge.org/core/books/abs/philosophical-concepts-in-physics/newtons-law-of-universal-gravitation/07F0F67F6EAADF3C069183A61B7C28F0
3. OpenStax, *University Physics Volume 1*, "17.2 Speed of Sound" (fluid and ideal-gas speed-of-sound equations): https://openstax.org/books/university-physics-volume-1/pages/17-2-speed-of-sound
4. University of Texas at Austin, *Electromagnetic Waves in Unmagnetized Plasmas* (cold-plasma dispersion, plasma frequency and refractive index): https://farside.ph.utexas.edu/teaching/315/Waveshtml/node75.html
5. American Physical Society, "November 1887: Michelson and Morley report their failure to detect the luminiferous ether" (history and interpretation of the ether-wind experiment): https://www.aps.org/apsnews/2007/11/november-1887-michelson-uminiferous-ether
6. Hafele & Keating, "Around-the-World Atomic Clocks: Predicted Relativistic Time Gains," *Science* 177 (1972), 166–168, DOI: https://doi.org/10.1126/science.177.4044.166
7. Hafele & Keating, "Around-the-World Atomic Clocks: Observed Relativistic Time Gains," *Science* 177 (1972), 168–170, DOI: https://doi.org/10.1126/science.177.4044.168

## 13. Research status and next action

**Completed in this documentation slice:** conceptual separation of motion axioms and force laws; explicit assumptions for inverse-square geometry; Earth-field and two-body distinctions; sound / EM / plasma vocabulary; historical-clock and ether-experiment distinction; reusable learning and research quests.

**Not claimed as completed:** new physical law, ether-like entity, unification of interactions, derivation of the proton/electron mass ratio, experimental verification, new simulation engine, or laboratory measurement.

**Next action:** review this note against the existing #269 / #272 acceptance criteria, then add only the smallest validated teaching or test increment to the existing Physics A–Z / Gravity Lab / LUMINI structures.


**Implementation backlog:** [Issue #352 — Turn the learning and research quests into typed Matrixgame learning nodes](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/352). This issue is intentionally BACKLOG and reuses the existing #269 / #272 architecture.
