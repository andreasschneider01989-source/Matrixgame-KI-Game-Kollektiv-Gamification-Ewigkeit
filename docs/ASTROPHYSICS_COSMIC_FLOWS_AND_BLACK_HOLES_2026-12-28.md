# Matrixgame Astrophysics — Black Holes, Cosmic Flows & Our Moving Solar System

**Date:** 2026-12-28  
**Status:** evidence-aware research synthesis and proposed learning/simulation work  
**Source basis:** user-supplied German YouTube transcript, selected current scientific literature and official observatory/space-agency sources  
**Implementation status:** research and design specification only. No new black-hole solver, cosmological simulator, astronomical data pipeline or telescope interface is claimed as implemented.

## 1. Executive synthesis

The supplied transcript brings together three distinct research subjects:

1. stellar black-hole formation, accretion, mergers, supermassive black-hole seeds and primordial-black-hole hypotheses;
2. the Great Attractor, peculiar velocities, the Zone of Avoidance, Laniakea, Shapley and the cosmic web;
3. Earth's orbital motion, the Sun's galactic orbit and the motion of the Local Group relative to the cosmic microwave background (CMB).

These subjects connect naturally through gravitation, dynamical systems, observational inference, scale-dependent modeling and reference frames. They must not be collapsed into one mechanism or a single unqualified "cosmic speed".

The transcript is a popular-science narrative, not a research paper. Its caption text includes transcription errors, repeated segments and statements phrased more confidently than the cited science supports. Repeated copies of the same narration are not independent evidence. The present report preserves the source's sequence while separating source statements, independently checked facts, model interpretations, hypotheses and open questions.

**Main Matrixgame design principle:** turn each scientific story into a chain of observable quantities → explicit reference frame → model assumptions → predictions → data comparison → uncertainty → reproducible experiment → learning quest.

## 2. Evidence and maturity labels

Use two independent axes.

### Epistemic status

- FACT: supported by repeated observations or a well-established physical framework within its stated domain.
- SOURCE_REPORT: a source says this, but the statement has not been independently checked.
- MODEL: a mathematical or computational representation with stated assumptions.
- HYPOTHESIS: a proposed explanation with at least one potential discriminating test.
- OPEN: unresolved, competing or insufficiently constrained.
- FICTION_GAME: a deliberately fictional game rule or scenario.

### Implementation status

- PLANNED, PROTOTYPE, IMPLEMENTED, TESTED, VERIFIED.

A successful software test establishes that the tested implementation behaves as specified. It does not establish that the astronomical model is true. Agreement between multiple language models that repeat the same paper or press release is not independent scientific corroboration.

## 3. Black holes: formation, geometry and observational access

### 3.1 Stellar collapse and compact-object outcomes

A massive star is supported against gravity by pressure generated in its hot interior. When nuclear fuel is exhausted, the core may become unstable and collapse. Depending on core mass, composition, mass loss, rotation, metallicity and the detailed stellar-evolution pathway, the remnant may be a neutron star or a black hole. Not every massive-star death is a simple, identical Type-II-supernova-to-black-hole sequence.

The transcript mentions the Tolman–Oppenheimer–Volkoff (TOV) limit. The TOV limit is the maximum mass of a cold, non-rotating neutron star supported by a chosen dense-matter equation of state. It is not a universal exact value fixed at 2.5–3 solar masses. Rotation can increase the supportable mass, and the high-density equation of state remains uncertain.

A 2025 paper published on 31 December 2025 reports a mass of 2.35 ± 0.11 solar masses for PSR J0952−0607 and derives a lower bound on the non-rotating TOV mass of >2.27 solar masses at 1σ (and >2.12 at 3σ). This is a lower bound on the maximum allowed neutron-star mass, not a direct measurement of the exact TOV maximum.

### 3.2 Event horizon, singularity and what is actually observed

A black hole is characterized observationally by a compact gravitating object whose exterior geometry is consistent with a black hole and whose event horizon is a causal boundary: signals emitted from inside that boundary cannot reach distant observers.

The popular description that matter "collapses to a point of infinite density" should be labelled as a classical general-relativity extrapolation. A mathematical singularity indicates that the classical description becomes incomplete; it is not an experimentally observed material point. A complete quantum-gravity description of the interior is not yet established.

We do not directly view the black-hole interior. We infer black holes from their gravitational effects on nearby stars and gas, gravitational lensing, accretion emission, the black-hole shadow and gravitational waves. The Event Horizon Telescope reconstructs images from sparse interferometric measurements; a reconstructed image of the surrounding emission and shadow is not a photograph of the interior.

Sagittarius A* is the Milky Way's central supermassive black-hole candidate, with a mass of approximately 4.3 million solar masses. It is not evidence that every galaxy, regardless of type or history, necessarily contains an identical central object. The safer statement is that supermassive black holes are found in the centres of most massive galaxies and that their co-evolution with host galaxies remains an active research area.

### 3.3 Accretion and merger growth

Matter falling toward a black hole generally carries angular momentum. It may form an accretion disk rather than falling radially inward. Viscous and magnetic stresses transport angular momentum; some material moves inward while energy is released into the surrounding gas and radiation. Depending on the system, the emission can include optical, ultraviolet, X-ray and gamma-ray components. Relativistic jets are possible in some systems but are not universal.

Binary black holes lose orbital energy through gravitational-wave emission, spiral together and merge. The gravitational-wave signal measures a changing spacetime geometry and allows estimates of component masses, spins, distance and other parameters. LIGO–Virgo–KAGRA observations have directly detected many binary-black-hole mergers.

### 3.4 The early supermassive-black-hole problem

The transcript lists three broad pathways:

1. light seeds from the remnants of early massive stars;
2. heavy seeds from direct collapse of large gas clouds or related dense environments;
3. subsequent growth through gas accretion and mergers.

These are not mutually exclusive. Different channels may dominate in different environments and epochs.

The James Webb Space Telescope has opened a new observational window on active black holes during the first billion years of cosmic history. A 2026 review discusses early black holes whose properties and relation to their host galaxies challenge simple growth scenarios. An ESA report dated 27 May 2026 describes a roughly 50-million-solar-mass black hole in a system more than 13 billion light-years away; the analysis suggests that the black hole may predate the mature host galaxy. This is a strong constraint on formation models, not proof of one unique seed channel.

The December 2026 GWTC-6.0 release added 100 O4c gravitational-wave candidates; 67 of these were classified as confident signals consistent with merging black holes. The full catalog includes 490 candidates across the observing history. These are catalogued detections/candidates, not 490 independent observations of supermassive black holes.

### 3.5 Primordial black holes and dark matter

Primordial black holes (PBHs) are hypothetical black holes that could have formed from sufficiently large density fluctuations in the early Universe, rather than from stellar evolution. Their possible mass distribution spans a wide range in theoretical models.

PBHs have been considered as:
- a possible fraction of dark matter;
- contributors to some gravitational-wave merger populations;
- possible seeds for later massive black holes;
- probes of early-universe density fluctuations and phase transitions.

None of these possibilities should be promoted to an established detection. Many mass ranges are constrained by evaporation, microlensing, CMB effects, stellar dynamics and gravitational-wave observations. A 2026 review compiles the bounds and candidate claims. A July 2026 microlensing study emphasizes that inferred limits depend on Galactic mass models, lens kinematics and the assumed PBH mass distribution; its result does not robustly exclude all non-PBH explanations.

Hawking radiation is a theoretical prediction of quantum field theory in curved spacetime. It has not been directly detected from an astrophysical black hole. For stellar and supermassive black holes, the expected temperature is extremely low and the evaporation timescale vastly exceeds the present age of the Universe. It is therefore inaccurate to imply that observed astrophysical black holes are currently evaporating at an astrophysically measurable rate.

## 4. The Great Attractor and cosmic flows

### 4.1 The Great Attractor is a gravitationally inferred region, not a single cosmic object

The Great Attractor is shorthand for an overdense region and associated velocity-flow pattern in the nearby Universe, historically associated with the Hydra–Centaurus–Norma region. Its location lies partly behind the Milky Way's dusty, star-crowded Galactic plane.

The Zone of Avoidance is therefore an observational selection problem, not an absolute invisible wall. Optical observations suffer from extinction and source confusion; radio observations (including neutral hydrogen), infrared surveys and X-ray cluster surveys reveal different populations through or around the obscured region. Different wavelengths have different selection functions and limitations.

### 4.2 Hubble expansion versus peculiar velocity

The observed radial motion of a galaxy is not simply its motion toward an attractor. At low redshift, a useful first approximation is:

v_obs ≈ H₀ d + v_pec

where:
- H₀ d is the recession associated with the smooth Hubble expansion;
- v_pec is the peculiar-velocity component caused by gravitational departures from the smooth expansion;
- d is the distance, which itself must be measured with uncertainty.

A flow map is reconstructed by combining galaxy redshifts with independent distance indicators. The result depends on distance calibration, sample selection, corrections for extinction, the assumed cosmology and the smoothing/reconstruction method. A "flow toward" an overdensity describes a velocity field relative to the Hubble flow; it does not mean every galaxy follows one simple radial path toward a point.

### 4.3 Important 2026 result: renewed evidence for a Great Attractor flow

Dressler and Monson's paper, published 22 September 2026 in The Astrophysical Journal, uses near-infrared imaging and surface-brightness-fluctuation distances for galaxies in the Great Attractor region. Their distance estimates are approximately 5% accurate for the sample.

The authors report:
- a Local Group peculiar motion of about 600 km/s in the CMB frame;
- a flow rising to more than about 1,000 km/s for galaxies partway toward the Great Attractor;
- a decline in peculiar velocity toward approximately zero at about 70 Mpc from the Local Group;
- a coherent flow across more than one steradian of sky.

They interpret this as strong support for a local Great Attractor contribution to the CMB dipole. Importantly, the paper also acknowledges a long history of competing interpretations and calls for further surface-brightness-fluctuation measurements. Record this as a significant new 2026 result, not a universally settled final map.

### 4.4 Laniakea, Shapley and the Dipole Repeller: boundaries are probabilistic

The 2014 Laniakea paper defined a supercluster using a watershed-like boundary in the reconstructed peculiar-velocity field. This is a useful way to map flow basins, but a basin of attraction is not automatically a gravitationally bound object that will remain intact forever.

A 2024 Nature Astronomy reconstruction using Cosmicflows-4 data, comprising 38,000 galaxy groups, finds a slight probabilistic preference for the Milky Way's flow basin to belong to the much larger Shapley basin rather than a separate Laniakea basin. This is a probabilistic reconstruction under ΛCDM, not a statement that Laniakea "does not exist" in every descriptive sense.

Earlier work also identified the Dipole Repeller: an underdense region whose gravitational environment contributes to the observed velocity field. "Repeller" is an effective description of the flow away from a low-density region relative to surrounding overdensities. It is not antigravity or a new repulsive force. Overdensities attract matter gravitationally; underdensities contribute to a velocity field that points away from their basin.

**Research opportunity:** compare (a) the 2026 Great Attractor infall/convergence measurements, (b) the 2024 Cosmicflows-4 probabilistic watershed map, and (c) reconstructions including the Shapley concentration and Dipole Repeller. The correct result may be a multi-basin flow field whose description depends on survey volume, distance estimator and reconstruction method—not one exclusive cosmic "destination".

## 5. Dark matter, dark energy and the large-scale Universe

The transcript's statement that about 85% of the Universe's "mass" is dark matter needs a careful denominator.

A standard approximate accounting is:
- dark matter: about 85% of all matter, or roughly 27% of total cosmic mass-energy;
- ordinary matter: about 5% of total mass-energy;
- dark energy: roughly 68% of total mass-energy.

Dark matter is not simply "matter that has no interaction of any kind". It does not appear to couple appreciably to electromagnetic radiation in the way ordinary charged matter does, but its gravitational effects are observed through galaxy dynamics, gravitational lensing and the growth of structure. Its microscopic identity is still unknown.

Dark energy is the name for the cause or description of the Universe's accelerated expansion. It should not be treated as a conventional force that pushes every local object apart. Gravitationally bound systems such as the Solar System, the Milky Way and the Local Group remain bound under the standard cosmological model. Large, weakly bound supercluster-scale structures can evolve differently from compact bound systems; it is too simple to say that dark energy will inevitably tear every cluster apart.

## 6. The Earth's motion: one object, several reference frames

The transcript correctly motivates the idea that we are not at rest. But every speed must specify what it is measured relative to.

### 6.1 Earth's orbit around the Sun

NASA's Earth Fact Sheet gives:
- mean orbital distance (semi-major axis): 149.598 million km;
- perihelion: 147.095 million km;
- aphelion: 152.100 million km;
- mean orbital speed: 29.78 km/s;
- minimum/maximum orbital speeds: 29.29 / 30.29 km/s;
- orbital eccentricity: 0.0167;
- axial tilt: 23.44°.

The transcript's "about 107,000 km/h" is a reasonable rounded conversion of 29.78 km/s. The caption phrase "107 and 1,000 km/h" is a transcription error.

Perihelion and aphelion occur once per year, near early January and early July respectively. On the date of this report, 28 December 2026, Earth is close to perihelion, not aphelion. A generic video line saying "right now we are at 152 million km" is not date-independent.

The eccentricity is small. Earth's seasons are driven primarily by axial tilt, not by the small annual change in Sun–Earth distance. In fact, perihelion occurs during Northern Hemisphere winter.

### 6.2 Earth's rotation

At the equator, Earth's rotational speed is approximately 1,670–1,700 km/h relative to Earth's rotation axis. The speed decreases with latitude and reaches zero at the poles. This is why the transcript's 1,670 km/h is a valid equatorial figure, not the speed of every person on Earth.

### 6.3 The Sun's orbit in the Milky Way

The Sun orbits the Galactic centre at roughly 228–240 km/s, depending on the adopted solar Galactocentric radius, rotation-curve model and solar-motion correction. A November 2026 Gaia DR3 analysis reports a local average rotation speed of 228 ± 4 km/s and a circular velocity of 234 ± 4 km/s at the solar radius. This is broadly consistent with the video's rounded 828,000 km/h (about 230 km/s), but the value must retain its reference frame and uncertainty.

### 6.4 Solar System and Local Group relative to the CMB

The CMB dipole gives a further reference frame:
- Solar System barycentre relative to the CMB: 369.82 ± 0.11 km/s;
- Local Group relative to the CMB: approximately 620 ± 15 km/s.

These are vector velocities in different frames, not additional scalar speeds that can simply be added to Earth's orbital speed or the Sun's galactic rotation speed. Their directions matter. The Great Attractor paper's approximately 600 km/s Local Group value is related to the CMB-dipole / peculiar-motion discussion and must not be confused with the Sun's 230 km/s galactic orbital speed.

## 7. A common mathematical spine for Matrixgame

The same numerical infrastructure can support both local orbital mechanics and large-scale flow analysis, provided that each physical regime and approximation remains explicit.

### 7.1 Keplerian two-body model

For two masses M and m separated by distance r, the Newtonian circular-orbit speed of the smaller body in the test-particle approximation is:

v_c = sqrt(G M / r)

For an elliptical orbit with semi-major axis a:

T² = 4 π² a³ / (G (M + m))

For eccentricity:

e = (r_a - r_p) / (r_a + r_p)

where r_a and r_p are aphelion and perihelion distances. These are Newtonian approximations; relativistic corrections become important in strong gravitational fields or when the required precision demands them.

### 7.2 Schwarzschild radius and black-hole scale

For a non-rotating, uncharged black hole:

r_s = 2 G M / c²

This relation gives the Schwarzschild radius for the idealized case. Astrophysical black holes may rotate, and the Kerr metric is the relevant classical stationary solution for an uncharged rotating black hole. The Schwarzschild formula is still a useful first learning model if its assumptions remain visible.

### 7.3 N-body gravity and cosmic velocity fields

An existing N-body implementation can test gravitational interactions between particles or idealized galaxy tracers:

a_i = G Σ_{j ≠ i} m_j (r_j - r_i) / |r_j - r_i|³

This equation is not by itself a complete cosmological simulation. Large-scale simulations must also define coordinates, expansion, scale factor, initial conditions, dark-matter treatment, boundary conditions and the numerical scheme. A peculiar-velocity field is a reconstructed observable/model product, not the same thing as a direct Newtonian force vector measured in a laboratory.

### 7.4 Reference-frame contract

Every velocity record should contain:
- vector components and unit;
- origin and reference frame;
- coordinate convention and epoch;
- whether it is an observed velocity, model-derived peculiar velocity or simulated state;
- uncertainty/covariance and source;
- whether Hubble-flow contribution has been subtracted;
- transformation used when moving between frames.

Do not store only a scalar speed with a vague label such as "speed through the Universe".

## 8. Cross-project links and Matrixgame implementation route

This report extends the existing Regenerative Systems & Cross-Scale Learning work; it does not introduce another simulator or knowledge graph.

| Existing anchor | Astro/cosmology reuse |
|---|---|
| Issue #22 — LUMINI compiler and Model IR | Typed quantities, SI dimensions, equations, assumptions and model manifests |
| PR #248 — Run Manifest adapter | Run ID, code/model version, units, seed, input hashes and validation state |
| PR #252 — spatial, atomic, reaction and clock primitives | Scientific variable and coordinate contracts |
| PR #255 / #260 — Java Gravity Lab and N-body Canvas | Newtonian reference experiments and read-only views |
| PR #261 — Kepler elliptic orbit | Solar-system two-body benchmark and orbital element exercise |
| PR #266 — adaptive step-doubling | Numerical precision controls for orbital integration |
| PR #311 — Matrixgame Simulation Bridge | Engine-neutral simulation execution and result exchange |
| Q279 — first playable shared Matrixgame world | Human and AI use the same validated actions and replayable world state |
| PR #323 — Regenerative Systems & Cross-Scale Learning | Shared evidence, checkpoint and cross-scale-learning protocol |

Before starting a new physics branch, inspect actual PR ancestry, current test state and reuse opportunities. The present PR remains Draft and is not merged into main.

## 9. New Matrixgame quests

### Quest A — Black-Hole Anatomy

**Goal:** distinguish the star-collapse sequence, neutron-star support, event horizon, accretion disk, shadow and gravitational-wave signal.

**Tasks:** classify 8 statements as FACT / MODEL / HYPOTHESIS / OPEN; correct the "infinite density is experimentally measured" misconception; calculate a Schwarzschild radius for a given mass; compare the result to the Solar System scale.

### Quest B — Supermassive Seeds

**Goal:** compare light-seed and heavy-seed growth pathways.

**Tasks:** build a model with seed mass, accretion rate, radiative efficiency, duty cycle and merger events; reproduce a synthetic growth trajectory; ask which parameters permit the observed early black-hole masses without silently assuming unlimited accretion.

### Quest C — Dark-Matter Candidate Test

**Goal:** treat primordial black holes as a serious hypothesis while applying observational constraints.

**Tasks:** map a proposed mass function to microlensing, evaporation, CMB and gravitational-wave constraints; record what each constraint assumes; distinguish "not excluded in a window" from "detected" and from "explains all dark matter".

### Quest D — Great Attractor Model Tribunal

**Goal:** compare competing reconstructions of the local cosmic flow.

**Tasks:** separate Hubble expansion from peculiar velocities; compare the 2026 SBF-based Great Attractor result with the 2024 Cosmicflows-4 Shapley/Laniakea basin analysis; list data that could discriminate between them; design a follow-up distance-measurement sample.

### Quest E — Cosmic Motion and Reference Frames

**Goal:** reconstruct a motion hierarchy without adding incompatible scalar speeds.

**Tasks:** represent Earth's spin, heliocentric orbital velocity, solar galactic velocity, Solar System CMB dipole and Local Group CMB velocity as vectors with explicit frames; transform between frames; explain why the Great Attractor flow is not an extra speed to add blindly.

### Quest F — Cosmic Web to Playable World

**Goal:** display a toy gravitational network in Infinity Canvas.

**Tasks:** create synthetic galaxy nodes, mass distributions, voids, flow vectors and a read-only velocity-field overlay; use explicit units and boundary conditions; compare Newtonian toy output to an independently sourced reconstruction without claiming the toy is a cosmological prediction.

## 10. Scientific exploration, including fringe ideas

Matrixgame should not reject a question just because it is unusual, unpopular or initially speculative. It should also not turn plausibility, mathematical elegance, multiple LLM endorsements or a visually compelling simulation into evidence.

A safe open-science intake sequence is:

1. Record the idea without silently changing its wording.
2. Assign HYPOTHESIS or OPEN unless the supporting evidence warrants a stronger label.
3. Identify existing results that would be surprising if the idea were true.
4. Derive a quantitative, falsifiable prediction and a competing null/standard-model prediction.
5. Specify data, calibration, uncertainty, sample selection and confounders.
6. Test against public data or a reproducible simulation with disclosed assumptions.
7. Seek independent review and preserve negative results.
8. Promote the claim only when the evidence and domain-appropriate review justify it.

This permits exploration of fringe or non-mainstream hypotheses without creating false equivalence between a speculative proposal and an established theory. It is a method for turning curiosity into testable science, not a mechanism for certifying every claim as science.

## 11. Next research and engineering steps

- [ ] Add astrophysics/cosmology as a domain in the existing cross-scale training-example schema; keep all existing records valid.
- [ ] Add synthetic learning fixtures for black-hole formation, neutron-star mass limits, primordial black-hole evidence boundaries, cosmic-flow inference and reference-frame accounting.
- [ ] Add a typed reference-frame and vector-velocity contract to the relevant scientific model work only after checking existing schema coverage.
- [ ] Reproduce the Earth–Sun Kepler baseline and compare it with the NASA Fact Sheet values.
- [ ] Reproduce the Great Attractor paper's reported flow profile using its published sample/method or a clearly labelled synthetic dataset; do not pretend a synthetic run reproduces the observation.
- [ ] Compare the 2024 Cosmicflows-4 basin reconstruction with the September 2026 Great Attractor SBF study in a source-aware model notebook.
- [ ] Build a black-hole growth toy model with Eddington-limited accretion as an explicit assumption, then compare alternative seeds and merger histories.
- [ ] Route only the stable, tested pieces through the existing LUMINI Model IR and Run Manifest contracts.
- [ ] Add delayed recall, explanation and transfer tests to the Knowledge Forge quests.

## 12. Sources and current literature

### Black holes and compact objects
- NASA, The Impact of Webb on Our Understanding of Black Holes: https://science.nasa.gov/mission/webb/science-overview/science-explainers/the-impact-of-webb-on-our-understanding-of-black-holes/
- Übler (2026), Massive black holes in the first billion years with JWST, Nature Astronomy: https://www.nature.com/articles/s41550-026-02966-8
- ESA/Webb (27 May 2026), Webb reveals black hole that formed before its galaxy: https://esawebb.org/news/weic2609/
- LIGO-Virgo-KAGRA (December 2026), GWTC-6.0 update: https://ligo.org/science-summaries/O4c_catalog_omnibus/
- Romani et al. (2025, published 31 December 2025), PSR J0952−0607 and the TOV lower bound: https://iopscience.iop.org/article/10.3847/1538-4357/ae28c5/meta
- Primordial black holes: constraints, potential evidence and prospects (2026 review): https://link.springer.com/article/10.1007/s40766-026-00080-z
- Perkins et al. (17 July 2026), microlensing constraints toward the Galactic bulge: https://iopscience.iop.org/article/10.3847/1538-4357/ae66f6

### Cosmic flows and large-scale structure
- Dressler & Monson (22 September 2026), Return to the Great Attractor: https://iopscience.iop.org/article/10.3847/1538-4357/ae677f
- Valade et al. (27 September 2024), Identification of basins of attraction in the local Universe: https://www.nature.com/articles/s41550-024-02370-0
- Tully et al. (2014), The Laniakea supercluster of galaxies: https://www.nature.com/articles/nature13674
- Hoffman et al. (2017), The dipole repeller: https://www.nature.com/articles/s41550-016-0036
- Swinburne COSMOS, Zone of Avoidance: https://astronomy.swin.edu.au/cosmos/Z/Zone%2BOf%2BAvoidance

### Solar-system, Galactic and cosmological reference frames
- NASA NSSDC, Earth Fact Sheet: https://nssdc.gsfc.nasa.gov/planetary/factsheet/earthfact.html
- NASA/JPL, The Earth — Movement through Space: https://sealevel.jpl.nasa.gov/ocean-observation/understanding-climate/the-earth/
- Zavada & Píška (13 November 2026), Gaia DR3 Milky Way kinematics: https://www.mdpi.com/2075-4434/14/6/101
- Particle Data Group, Cosmic Microwave Background (2024): https://pdg.lbl.gov/2024/reviews/rpp2024-rev-cosmic-microwave-background.pdf

## 13. Exit criterion

A contributor should be able to take one claim from the supplied video, identify its precise scientific meaning, find the relevant primary/official sources, record uncertainty, compare a competing interpretation, implement a bounded model, reproduce a result and build an understandable learning quest—without mixing reference frames, confusing an analogy with causation, or claiming that a model output is an astronomical observation.

**Matrixgame research loop:** observe → define → derive → model → predict → compare → revise → explain → share → repeat.
