# Orbit Detective 0.1 — elliptic Kepler reference and scientific boundaries

**Date:** 17 December 2026  
**Module:** \`de.matrixgame.gravity\`  
**Status:** PROTOTYPE / Java 11  
**Epistemic status:** MODEL  
**Empirical solar-system validation:** OPEN

## 1. Goal

Add a reusable analytic reference for elliptic two-body motion. The numeric Java N-body engine is compared against a solution that does not use numerical time integration. This is a stronger test than checking only that a rendered orbit looks plausible.

The first benchmark is synthetic:
- \(G=1\), \(m_1=m_2=1\);
- semimajor axis \(a=1\);
- eccentricity \(e=0.6\);
- periapsis \(r_p=a(1-e)=0.4\);
- apoapsis \(r_a=a(1+e)=1.6\);
- centre-of-mass frame and planar prograde orbit.

These are model units, not SI units and not actual solar-system initial conditions.

## 2. Analytic reference

For two masses \(m_1,m_2\), define the standard gravitational parameter

\[
\mu=G(m_1+m_2)
\]

and mean motion

\[
n=\sqrt{\frac{\mu}{a^3}}.
\]

For elapsed time \(t\) from a chosen epoch, mean anomaly is

\[
M(t)=M_0+nt.
\]

The elliptic Kepler equation is

\[
M=E-e\sin E,
\]

where \(E\) is the eccentric anomaly. The module solves this equation with a safeguarded Newton iteration. It maintains a monotonic bracket and uses bisection whenever a Newton candidate would leave that bracket.

In the orbital plane, the relative position is

\[
x=a(\cos E-e),\qquad
y=a\sqrt{1-e^2}\sin E.
\]

With

\[
\dot E=\frac{n}{1-e\cos E},
\]

the relative velocity is

\[
v_x=-a\sin E\,\dot E,\qquad
v_y=a\sqrt{1-e^2}\cos E\,\dot E.
\]

The two component bodies are placed about the barycentre using their mass fractions, so the total centre of mass and linear momentum are zero for the ideal isolated initial state.

The reference accepts elliptic eccentricities only:

\[
0\le e<1.
\]

Parabolic and hyperbolic trajectories are deliberately rejected by this class. They require a separate universal-variable or conic-specific reference solver.

## 3. Numerical comparison

The demo integrates the same initial conditions with the Java velocity-Verlet engine and compares the numerical state with the analytic state after one orbital period. It reports both position and velocity error, plus maximum relative total-energy error.

The Canvas fixture stores every fourth integrator step from a 400-step orbit. The complete numerical state remains the Java result; the browser interpolates between stored frames for display.

Self-tests cover:
- circular limit \(e=0\);
- Kepler equation residuals for \(e=0\) through \(e=0.999\);
- periapsis and apoapsis distances;
- barycentric centre of mass and momentum;
- exact analytic period closure;
- decreasing numerical position and velocity error as the time step shrinks;
- rejection of \(e\ge1\).

Passing these tests verifies the software on these cases, not the empirical accuracy of a model of the real solar system.

## 4. Solar-system validation — next, not assumed

For planets, do not manually tune plausible-looking masses, distances and velocities. Use a documented reference state. JPL Horizons can return Cartesian VECTORS and uncertainties; the request must preserve the target, centre, reference frame, time scale, units, epoch and query settings.

A robust comparison protocol is:

1. choose a common epoch and a consistent Solar-System barycentric frame;
2. retrieve state vectors and physical parameters with provenance;
3. run a Newtonian N-body integration using Sun and planets, with clear choices about moons, asteroids and relativistic corrections;
4. compare propagated states with a Horizons reference at later epochs;
5. report position residuals, velocity residuals, energy/momentum diagnostics, numerical convergence and reference uncertainty separately;
6. add effects in controlled layers, such as post-Newtonian corrections, rather than silently tuning \(G\) or initial velocities to hide discrepancies.

The ephemeris is a fitted high-precision reference model assembled from observations and dynamical modelling, not a single raw observation. The comparison must also account for differences in force models and parameter estimates.

## 5. Three-body scattering — separate experiment

A classic non-hierarchical three-body encounter can pass through a chaotic interaction phase. A close triple encounter can transfer energy between the bodies. One common outcome is that the lightest body escapes while the remaining pair becomes a more tightly bound binary, often on an eccentric orbit. This is a known class of gravitational scattering outcome, not the guaranteed endpoint for every initial condition.

For an isolated Newtonian system, total energy and total angular momentum remain conserved by the continuous equations. If one body escapes with positive energy, the residual binary can become more tightly bound (more negative internal orbital energy), balancing the escaper's positive energy. The binary need not merge.

The planned scenario should record:
- masses and initial phase-space coordinates;
- total energy, angular momentum and centre-of-mass state;
- minimum pair separation;
- body identity and escape criterion;
- binary semimajor axis/eccentricity after scattering;
- timestep convergence and conservation residuals.

The Newtonian point-mass model has a singular force at exactly zero separation and contains no physical body radii, tides, material strength or collision prescription. It therefore cannot decide whether extended bodies collide, fragment, merge or radiate energy. Those are extra models.

## 6. Collision, merger and gamma rays are different physics layers

A gravitationally bound pair does not automatically become one mass point. Possible physical outcomes depend on what the bodies are:

- ordinary extended bodies: contact, deformation, heating, fragmentation and material ejecta;
- stars: hydrodynamics, shocks, radiation and possibly nuclear processes;
- neutron stars or black holes: strong-field general relativity, gravitational-wave emission, relativistic magnetohydrodynamics and radiation transport.

Gamma-ray bursts are not simply two masses turning into a beam of photons. In compact-object mergers, simulations and observations involve hot matter, magnetic fields, plasma, relativistic jets and high-energy radiation. The observed 2017 neutron-star merger linked gravitational waves, a gamma-ray burst and later electromagnetic emission. That provides a future cross-physics validation target; it does not follow from Newtonian gravity alone.

## 7. Four fundamental interactions

Do not make Newtonian gravity the explanation for every interaction. Modern particle physics distinguishes four known fundamental interactions:

- gravity;
- electromagnetism;
- the strong interaction;
- the weak interaction.

The Standard Model describes electromagnetic, strong and weak interactions. Gravity is not incorporated into the Standard Model in a comparable quantum framework. Particle accelerators constrain particle properties and the non-gravitational interactions; they do not establish that these interactions are hidden forms of Newtonian gravity.

The Matrixgame should represent these as separate model domains connected by carefully specified coupling interfaces. A future unified theory can be added as a hypothesis only if it reproduces the successful predictions of the existing theories and makes new testable predictions.

## 8. Signal speeds, neutrinos and the proposed “faster eta”

### Sound and light are not the same kind of wave

Sound in air is a mechanical pressure disturbance carried by the medium. Near ordinary room conditions its speed is roughly 343 m/s, but it depends on temperature and material properties. In an ideal vacuum there is no air pressure medium to carry ordinary sound.

Light is an electromagnetic field excitation and does not require air or an acoustic ether. Its vacuum speed \(c=299\,792\,458\ \mathrm{m/s}\) is exact in SI by definition. Light can show wave interference and particle-like detection; that does not imply it is a mechanical pressure wave in an unseen medium.

### Gravity is not instantaneous in general relativity

In General Relativity, gravitational-wave propagation is at \(c\). The joint observation of GW170817 and GRB 170817A found a 1.74-second arrival-time offset after a journey of over one hundred million light-years. Taking source-emission uncertainties into account, the event tightly constrained the difference between the speed of gravity and light. The arrival-time offset is not evidence that gravity propagated instantaneously.

### Neutrinos can arrive before visible light without being faster than light

The supernova SN 1987A provides a useful example. Neutrinos from the collapsing stellar core were detected hours before the first visible-light observation because neutrinos escaped the dense core early, while photons were delayed by the stellar material and the development of the visible explosion. The neutrinos did not need to outrun light in vacuum.

Muon observations are another important relativistic test. Cosmic-ray muons would decay quickly according to their proper lifetime, but their observed travel to lower atmosphere is explained by special-relativistic time dilation (equivalently, length contraction in the atmospheric frame). This is not a faster-than-light effect.

The Hafele–Keating clock experiment involved commercial aircraft carrying atomic clocks around Earth, not a supersonic aircraft test. The eastbound and westbound clock differences agreed with the combined predictions of special and general relativity within the experimental uncertainties.

### Tachyons and hypothetical faster layers

Tachyons and additional “eta” or ether-like layers can be represented in Matrixgame as **HYPOTHESIS**, but not as discovered particles or established signal channels. No validated faster-than-light information channel has been established.

A serious testable extension would need to specify:
1. the carrier or field and its measurable coupling to detectors;
2. a predicted propagation speed and dispersion relation;
3. energy and momentum accounting;
4. how it differs from neutrino, gravitational-wave and electromagnetic signals;
5. a predicted arrival-time offset after correcting for source-emission physics;
6. independent detection by multiple observatories;
7. a null-result threshold that could falsify the hypothesis.

The most promising real-world multi-messenger setup is a supernova or compact-object merger observed with neutrino detectors, gravitational-wave interferometers and electromagnetic telescopes. The known channels must be modelled first; any extra channel must improve the predictions rather than merely reinterpret the existing arrival times.

## 9. Evidence labels and implementation status

- **FACT:** Newtonian two-body Kepler motion, within its domain of validity, has an analytic elliptic solution; relativistic effects and the four fundamental interactions are separate established parts of physics.
- **TESTED:** numerical two-body integration is checked against the analytic elliptic solution in the synthetic benchmark.
- **MODEL:** the generated \(e=0.6\) orbit uses arbitrary dimensionless model units.
- **OPEN:** real Solar-System Horizons comparison; three-body scattering benchmark; close-encounter regularization; collision/merger physics; relativistic and multi-messenger extensions.
- **HYPOTHESIS:** additional ether/eta layers or tachyon-like channels, until independently measured and falsifiable.

## 10. Primary references

- [JPL Horizons API](https://ssd-api.jpl.nasa.gov/doc/horizons.html) — Cartesian VECTORS, elements and uncertainties.
- [JPL Horizons Manual](https://ssd.jpl.nasa.gov/horizons/manual.html) — target, centre, frame and time settings.
- [NASA Solar System Exploration: Planet Compare](https://solarsystem.nasa.gov/planet-compare/) — planetary masses, radii and approximate orbital distances.
- [Three-body scattering example: Brown Dwarf Binaries from Disintegrating Triple Systems](https://iopscience.iop.org/article/10.1088/0004-6256/149/4/145) — chaotic interplay, ejection and binary hardening.
- [CERN: The Standard Model](https://home.cern.ch/science/physics/standard-model/) — the four fundamental interactions and force carriers.
- [LIGO: GW170817 and GRB 170817A](https://ligo.org/science-summaries/gw170817grb/) — multi-messenger event and speed-of-gravity constraint.
- [NASA: Neutrinos from SN 1987A](https://science.nasa.gov/universe/stories/quick-reads/youre-always-surrounded-by-neutrinos/) — neutrinos arriving before visible light due to stellar escape physics.
- [CERN: Relativistic muon time dilation](https://cas.web.cern.ch/sites/default/files/lectures/-16%20May%202022/LecturesRelativity.pdf) — atmospheric muons and proper lifetime.
- [NIST: Hafele–Keating atomic-clock flights](https://www.nist.gov/blogs/taking-measure/putting-einstein-test-worlds-most-accurate-clocks) — commercial aircraft and relativistic clock shifts.
- [BIPM: SI defining constants](https://www.bipm.org/en/measurement-units/si-defining-constants/) — exact SI value of \(c\).
