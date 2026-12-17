# Multiscale precision, adaptive simulation time and atomic clocks

**Date:** 2026-12-17  
**Implementation status:** Java precision primitives and adaptive step-doubling are implemented and pass the dedicated Java 11 workflow. Physical calibration and visual Canvas integration remain future work.

## 1. The central design principle

A simulation should not use one global floating-point number for every scale and every role. Separate:

1. physical state and model equations;
2. numerical integration and its error estimate;
3. simulation-time representation;
4. coordinate representation and local reference frames;
5. rendering and interpolation;
6. observation data, units and provenance.

This lets the model retain local detail without pretending that finite hardware computes an infinitesimal.

## 2. What a Java double can and cannot do

Java `double` follows IEEE-754 binary64 and carries 53 bits of significand precision (including the implicit leading bit). That is roughly 15–16 significant decimal digits, but the absolute spacing between representable values grows with their magnitude.

For example, near 9 × 10^15 seconds, adjacent representable doubles are about one second apart. Adding a microsecond to that one large absolute timestamp can therefore produce the same stored double. This is a representation problem, not an error in Newton's law.

The same issue appears in coordinates: adding a small local displacement to a huge world coordinate can round the displacement away before the physics engine ever sees it.

No data type creates information that was already rounded away at input. Keep large origins and small offsets separate from the beginning.

## 3. Implemented precision primitives

### SimulationTime

`SimulationTime` stores elapsed time as:
- a signed 64-bit whole-second component;
- a high and low double component for fractional seconds.

Its `plusSeconds` method accumulates small durations without repeatedly adding them to one huge absolute double. It is an immutable timestamp. Use `getSimulationTime()` for scheduling and comparisons; `getTimeSeconds()` is a convenient lossy display conversion.

This improves numerical bookkeeping. It does not mean that a physical time interval becomes infinitely divisible or experimentally observable at arbitrary resolution.

### SplitVector3D

Each coordinate is stored as a high and low double. A local displacement can therefore be retained next to a much larger origin. For example, construct a world coordinate as:

```java
SplitVector3D localPoint = SplitVector3D.of(1.0e16, -1.0e16, 1.0e16)
    .add(new Vector3D(1.0, -2.0, 4.0));
Vector3D localOffset = localPoint.subtract(
    SplitVector3D.of(1.0e16, -1.0e16, 1.0e16)
);
```

The subtraction is performed before the two components are collapsed to a single local vector. The gravity integrator now retains split positions during drift and uses split subtraction for relative separation. The split vector also uses fused multiply-add residuals in scaling and cross products.

This is a compensated two-component representation for selected operations, not a fully general 106-bit arithmetic package. Velocity, acceleration, force, norms and several diagnostics still use ordinary doubles. Numerical analysis is required before claiming a given number of reliable digits for a complete trajectory.

### AdaptiveStepController and step-doubling

The reference integrator remains velocity-Verlet. The new `advanceAdaptive` method compares:
- one trial step of size h;
- two trial steps of size h/2.

For a second-order method, the difference estimates local truncation error; the fine two-half-step state is accepted when the normalized error ratio is at most 1. Otherwise the trial is rejected and h is reduced. Accepted steps can grow again, within configured safety limits.

Adaptive step-doubling currently requires deterministic `ALL_PAIRS` mode and no contact mergers. Random-pair sampling adds stochastic force noise that would contaminate the truncation-error estimate. A collision or merger is an event discontinuity and requires a separate event-aware policy.

Variable time steps also do not inherit the same long-term symplectic guarantee as fixed-step velocity-Verlet. Use adaptive stepping for controlled error and transient resolution; retain fixed-step ALL_PAIRS and specialized fixed-step celestial integrators as long-term orbital reference models. Always compare h, h/2 and h/4 over the same physical time horizon.

## 4. Numerical architecture for future multiscale work

The next precision improvements should be layered, not folded into one giant number type:

1. **Nondimensionalization:** solve in characteristic units (for example AU, solar masses and a chosen time unit), while preserving SI values at data boundaries.
2. **Local origins / rebasing:** maintain coordinates relative to a barycentre or local region, with a separate global origin.
3. **Error-controlled integration:** compare predicted local error against absolute and relative tolerances, and record accepted/rejected steps.
4. **Event resolution:** locate close approaches, collisions, threshold crossings and phase transitions between coarse and fine stepping.
5. **Dense output:** use a documented interpolation polynomial between accepted physics states to render smooth frames without changing the physical integrator. A first cubic Hermite interpolator is now implemented; Canvas integration, interpolation error bounds and snapshot hand-off remain next steps.
6. **Observation adapters:** retain measured timestamps, frame, time scale, units, uncertainties, instrument and provenance. Never silently mix an observation with a model state.
7. **Reproducibility:** record integrator, force mode, timestep policy, random seed, initial state and version in every run manifest.

For Solar System trajectories, the first calibrated goal remains a common-epoch, common-frame JPL Horizons fixture and residual comparison. Rendering should consume immutable snapshots; it must not calculate a second, visually convenient physics model.

## 5. Atomic clocks: what actually oscillates?

A common verbal shorthand says that atoms "vibrate". That is not a literal mechanical vibration of the atom. An atomic clock uses a highly reproducible quantum transition frequency between two internal energy states.

The current SI second is defined by fixing the unperturbed ground-state hyperfine transition frequency of caesium-133 at exactly 9,192,631,770 Hz. Equivalently, one second is the duration of 9,192,631,770 periods of the radiation corresponding to that transition. The operational clock states are the F=3, m_F=0 and F=4, m_F=0 hyperfine levels of the caesium ground state. They arise from coupling nuclear and electron angular momenta. The BIPM identifies the second as the unit of proper time in general relativity. [BIPM: SI second](https://www.bipm.org/en/si-base-units/second), [NIST: caesium hyperfine levels](https://tf.nist.gov/general/pdf/1914.pdf).

"Hyperfine transition" is the precise term. It is not a thermodynamic phase transition. The tiny energy splitting arises from interactions involving the angular momenta and magnetic moments of the atomic nucleus and electrons. The two clock states have slightly different energies:

[
\Delta E = h\nu.
]

For caesium-133, the resonant microwave frequency is 9.192631770 GHz. A microwave oscillator is tuned to this resonance. The atoms are prepared in a known state, interrogated by microwave pulses, and measured afterwards. The fraction of atoms transferred to the other state depends sharply on how closely the microwave frequency matches the atomic resonance. A feedback loop steers the oscillator to the centre of the resonance; electronics then count its cycles.

### Caesium fountain sequence

1. Caesium atoms are captured and laser-cooled. Lower thermal speeds reduce Doppler-related broadening and permit a longer observation.
2. A short laser pulse launches the cold cloud upwards in a vacuum chamber.
3. The atoms pass through a microwave cavity on the way up and again on the way down. The separated interactions form a Ramsey interrogation.
4. A state-sensitive laser readout measures fluorescence. The measured transition probability indicates the microwave detuning.
5. A feedback system corrects the oscillator frequency. The clock output is derived by counting cycles of the stabilized signal.

NIST-F2 uses this fountain approach. NIST describes cooling to near absolute zero, the upward-and-downward passage through the microwave cavity, and the 9,192,631,770 Hz resonance. Longer interrogation makes the resonance narrower and helps resolve frequency more precisely. See [NIST: How NIST-F2 works](https://www.nist.gov/pml/time-and-frequency-division/background-how-nist-f2-works) and [NIST: fountains of atoms](https://www.nist.gov/atomic-clocks/how-atomic-clocks-work/fountains-atoms-exquisite-timekeepers).

### Why atomic clocks outperform ordinary clocks

Pendulum and quartz clocks depend on macroscopic materials and mechanisms. Their rates can shift with temperature, friction, ageing, mechanical stress, vibration and manufacturing differences. Atoms of the same isotope and state, by contrast, have the same underlying transition frequency.

Atomic clocks are not perfect. Magnetic and electric fields, black-body radiation, collisions, motion, trapping light and oscillator noise can shift or broaden the observed resonance. High accuracy requires measuring and correcting these systematic effects.

Two different performance terms matter:
- **Stability:** how much the measured frequency fluctuates over time; averaging can reduce statistical noise.
- **Accuracy:** how close the corrected result is to the ideal unperturbed atomic transition; this is limited by systematic uncertainty.

### Optical clocks

Optical clocks use much higher-frequency transitions, typically hundreds of terahertz, in atoms or ions such as strontium, ytterbium or aluminium ions. Their ticks are far faster than the 9.2 GHz caesium microwave transition. The optical transition is interrogated by an ultra-stable laser; an optical frequency comb acts like a frequency ruler that connects the optical light to countable microwave/electronic signals.

Optical clocks now reach fractional uncertainties below 10^-18 in leading systems. A 2026 direct comparison of two lutetium-ion optical references reported evaluated fractional uncertainties near 10^-19 and agreement at the 10^-19 comparison level. This is a reported laboratory result, not a universal performance specification for every optical clock. [NIST: optical frequency combs](https://www.nist.gov/topics/physics/optical-frequency-combs), [Nature 2026: lutetium-ion references](https://www.nature.com/articles/s41586-026-11072-8).

The caesium definition remains the current SI definition as of 17 December 2026. At its October 2026 meeting, the CGPM adopted Resolution 4, requesting continued work toward a proposal for a new definition to be presented at CGPM 2030; consensus on the preferred single species or ensemble has not yet been reached and some mandatory criteria remain unmet. A notable operational milestone is that optical frequency standards supplied more than 50% of the total weighting used to steer International Atomic Time for three consecutive months beginning in September 2026. This is progress toward a future definition, not a change already in force. [BIPM CGPM Resolution 4 (2026)](https://www.bipm.org/en/cgpm-2026/resolution-4), [BIPM update, 14 December 2026](https://www.bipm.org/en/-/2026-12-14-optical-frequency-standards-take-an-increasing-role-in-international-timekeeping-1).

## 6. Atomic clocks and relativity

An atomic clock measures the proper time accumulated along its own path through spacetime. It is therefore a local physical clock, not a universal master clock that all observers must read identically.

For weak gravitational fields and low speeds, a useful first-order comparison is:

[
\frac{d\tau}{dt} \approx 1 + \frac{\Phi}{c^2} - \frac{v^2}{2c^2},
]

where the gravitational potential is defined with the chosen reference convention. A clock at higher gravitational potential runs faster relative to a lower one; a clock moving faster runs slower relative to the chosen reference frame. Precise comparisons must specify the frame, potential and coordinate-time convention.

This is not merely philosophical. A 2023 Nature Communications experiment compared five strontium ensembles across a height of 1 cm and measured a gravitational frequency gradient consistent with general relativity. A JILA/NIST experiment had already resolved gravitational time dilation across roughly a millimetre. [Nature Communications 2023](https://www.nature.com/articles/s41467-023-40629-8), [NIST/JILA 2022](https://www.nist.gov/news-events/news/2022/02/jila-atomic-clocks-measure-einsteins-general-relativity-millimeter-scale).

These clock comparisons are stringent tests of relativistic redshift predictions. The broader evidence for relativity comes from many independent experiments, not from one clock technology alone. When laboratories combine their clocks into TAI and UTC, differences in gravitational potential and motion must be modelled and corrected. [BIPM SI Brochure](https://www.bipm.org/en/si-base-units/second).

## 7. Matrixgame connection and validation status

The implementation now provides:
- `SimulationTime`: long whole seconds plus a compensated fractional component;
- `SplitVector3D`: high/low coordinate storage and compensated local differences;
- `AdaptiveStepController`: absolute/relative error-based step-size control;
- `GravityLaboratory.advanceAdaptive`: deterministic step-doubling for ALL_PAIRS runs without mergers;
- `OrbitHermiteInterpolator`: cubic Hermite dense output from endpoint position and velocity states, evaluated in a local displacement form.

The dedicated Java 11 workflow compiles these classes with the repository's `Vector3D`, runs eight deterministic tests, and executes the Sun–Earth smoke test. This is software validation, not yet empirical validation against JPL Horizons and not a full relativistic N-body engine.

No new fundamental physical law, unification of general relativity and quantum mechanics, or fractal 8/27 mass law is established by these numerical improvements.
