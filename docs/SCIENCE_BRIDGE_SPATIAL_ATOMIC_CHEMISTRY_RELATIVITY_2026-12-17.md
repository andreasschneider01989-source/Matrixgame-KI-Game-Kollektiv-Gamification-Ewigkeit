# Matrixgame Science Bridge — Spatial Models, Matter, Chemistry and Clocks

**Version:** 0.1.0  
**Date:** 17 December 2026  
**Status:** Implemented prototype primitives + research roadmap  
**Related:** Issue #251; Cosmic Civilization Issue #249.

This document joins several research directions without asserting that they form a single physical theory. Each formula has a defined domain; numerical patterns are treated as testable questions, not evidence by themselves.

## 1. Reuse-first architecture

The existing matrixgame_science package already contains SI dimensions, 3D Newtonian point-source gravity, kinematics and Michaelis–Menten enzyme kinetics. This bridge adds bounded modules for:

- dimension-dependent radial power-law fields and 4D visualization;
- weak-field clock-rate comparison and proper-time decay;
- atomic electron counts, subshell degeneracy and traditional nuclear shell closures;
- Arrhenius temperature dependence and reaction enthalpy.

The modules are pure Python and use no new runtime dependency. A model output is not an empirical measurement or a scientific validation.

## 2. N-dimensional radial fields

Under an isotropic Gauss-law model in D spatial dimensions, the flux spreads over a (D−1)-dimensional spherical surface whose area scales as r^(D−1). If the total flux is conserved, the radial field magnitude therefore scales as:

| Spatial dimensions D | Radial magnitude |
|---:|---:|
| 2 | r^(-1) |
| 3 | r^(-2) |
| 4 | r^(-3) |

The code uses a reference acceleration at a reference distance rather than reusing the 3D gravitational constant in other dimensions. In 3D, the physical point-source Newtonian model is:

    g_vector(r) = - G M r_vector / |r_vector|^3

This extension is a mathematical simulation experiment. It does not show that physical space has two or four large spatial dimensions. If extra dimensions exist but are compactified, long-range gravity could still appear three-dimensional. It also does not unify gravity with electromagnetism or the strong/weak nuclear interactions.

For a potential whose gradient produces this field, the radial dependence is proportional to r^(2-D) for D other than 2; in D=2 it is logarithmic in r. The implemented helper computes the field/acceleration, not this potential. The 1/r result in 2D refers to field magnitude, not to the potential.

## 3. 4D rotations and 3D projection

A four-dimensional point has coordinates (x, y, z, w). Rotations can occur in any coordinate plane, such as x–w or y–z. A 4D rotation preserves the Euclidean norm, just as a 3D rotation does.

To visualize a 4D object on a 3D screen, the prototype uses a perspective projection:

    (x', y', z') = f / (d - w) * (x, y, z)

Here d is camera distance and f is focal scale. This is a visualization mapping, not a claim that a 2D or 3D display contains the full four-dimensional geometry. The projection is singular at w=d; the code rejects points on or behind that plane.

A useful Matrixgame experiment is to rotate a 4D hypercube, project its vertices and edges, then compare projections from different camera distances while keeping the original 4D coordinates immutable.

## 4. Atomic subshells, six electrons and nuclear magic numbers

For orbital angular-momentum quantum number l, a subshell has 2l+1 magnetic states. Each orbital state admits two electron spin states:

    N_capacity = 2 * (2*l + 1)

Thus s, p, d, f subshells hold 2, 6, 10 and 14 electrons respectively. A p subshell contains three orbital states and two spin states per orbital. The three p-orbital basis functions are commonly represented as orientations associated with x, y and z.

This is a real quantum-state degeneracy, but it does not mean that neutral atoms gain six electrons as atomic number increases. A neutral atom's electron count equals its atomic number Z; increasing Z by one increases electron count by one. The six-electron p-block width is a subshell capacity, not a classical picture of six satellites being added to each element.

Traditional nuclear magic numbers include proton closures Z = 2, 8, 20, 28, 50, 82 and neutron closures N = 2, 8, 20, 28, 50, 82, 126. Thus 126 belongs to the conventional neutron list, not the established proton list. These are proton or neutron counts, not generally mass number A. Shell structure can evolve in exotic nuclei, so even these traditional lists are not immutable rules for every isotope.

The proton/electron mass ratio is a measured physical constant, approximately 1836.152673426 in the 2022 CODATA adjustment. This measured ratio does not by itself imply an integer shell-exchange mechanism or a six-electron mass increment.

The prototype therefore offers:
- electron-count calculation from atomic number and ion charge;
- subshell capacities from 2(2l+1);
- a registry of traditional magic numbers for Z or N only.

A future Nuclide Atlas should store Z, N and A separately, along with isotope mass, binding energy per nucleon, stability, half-life, decay modes and source. Tests of divisibility by 8 or 27 should predefine which integer field is tested, include all known nuclides, account for selection/multiple-testing effects and compare against an explicit null model. A selected set of striking examples is not sufficient evidence for a physical law. 27 is not a conventional magic number in the standard nuclear-shell list.

## 5. Periodic data and the opened element tabs

The curated seed data file contains selected elements viewed in the browser: fluorine, chlorine, sodium, potassium, rubidium, caesium, aluminium, rhenium, osmium, iridium, platinum and gold.

It stores:
- atomic number and symbol;
- CIAAW 2024 standard atomic-weight value as a string, preserving uncertainty notation or an interval;
- PubChem density value;
- source and qualification notes.

A standard atomic weight is not the same quantity as an isotope mass number. A density value is meaningful only with physical state, temperature, pressure, purity and measurement method. The PubChem summary listing does not expose all such conditions uniformly; the seed dataset is therefore a source-linked start, not a precision metrology database.

Osmium and iridium illustrate why measurement conditions matter. PubChem's table lists about 22.57 g/cm³ for osmium and 22.42 g/cm³ for iridium. A specialist review concludes that osmium is denser at room temperature and ambient pressure, but iridium becomes denser above about 2.98 GPa. Historical discrepancies also arose from crystallographic and atomic-weight updates. Store the pressure, temperature and calculation/measurement method with each value rather than treating density as a context-free constant.

## 6. Alkali-metal water reactions

The Royal Society of Chemistry's educational comparison records an increasing intensity down Group 1: lithium fizzes, sodium reacts vigorously, potassium may produce a lilac flame, rubidium reacts violently and caesium can explode on contact with water.

The common equation is:

    2 M + 2 H2O -> 2 MOH + H2

The products are an alkaline metal hydroxide and hydrogen gas; the reaction releases heat. The user's opened videos of caesium and rubidium are demonstrations of this well-known trend, not safe experiments to reproduce. No hands-on testing is proposed.

The opened caesium slow-motion video is from the University of Nottingham's Periodic Videos channel (2013). Its description identifies Professor Martyn Poliakoff; a separate RSC teaching resource shows the rubidium/caesium comparison. The caesium-video note also points out that hydrogen produced by the reaction can ignite in air, so not every visible explosion is the metal-water reaction alone.

A useful data-model distinction is between a qualitative observation ("vigorous", "flame", "explosive") and a measured reaction rate, temperature rise, released energy or gas volume. Qualitative video labels cannot be treated as calibrated numerical measurements.

## 7. Halogens and the fluorine hypothesis

Oxidizing power increases up Group 17; fluorine is the strongest common elemental oxidizer, followed by chlorine, bromine and iodine. The trend is associated with the ability of a halogen molecule to accept electrons, not simply the corrosiveness of its gas.

Fluorine gas is toxic and corrosive, reacts violently with water, can form hydrofluoric acid and oxygen, and can ignite many materials. It does not behave as a benign, oxygen-like gas. Chlorine is also toxic and corrosive, but the chemical reactivity profiles are not interchangeable.

A precise wording correction: F2 is a powerful oxidizer, not a fuel that simply burns like a combustible gas. The hazard is that it can cause other materials to ignite and reacts violently with water; NOAA/CAMEO classifies fluorine as poisonous, corrosive and oxidizing, with a flammability rating of zero under typical fire conditions.

There is a real biological discovery: the bacterium Streptomyces cattleya has a fluorinase enzyme that uses fluoride to make a carbon–fluorine bond in an organofluorine compound. That is not production of elemental F2 gas. The speculative scenario of microbes evolving to release fluorine gas should remain FICTION / OPEN HYPOTHESIS, not a forecast or an established evolutionary pathway.

## 8. Reaction energetics: activation energy is not reaction enthalpy

The Arrhenius relation is:

    k = A * exp(-Ea / (R*T))

It describes temperature dependence of a rate constant in a suitable kinetic regime. The activation energy Ea is not the reaction enthalpy.

Reaction enthalpy from standard formation enthalpies is:

    ΔrH° = sum_i (nu_i * ΔfH_i°)

with products given positive stoichiometric coefficients and reactants negative coefficients. ΔrH < 0 is exothermic; ΔrH > 0 is endothermic. An exothermic reaction can still have a significant activation barrier. A reaction can be thermodynamically favorable but kinetically slow.

The code's generic helper expects all formation enthalpies to use the same units, phase convention and reference conditions. It does not determine mechanism, reaction pathway, catalyst effect or rate law.

## 9. Exoplanet tables: from relational algebra to atmospheric evidence

NASA's Exoplanet Archive provides a Table Access Protocol (TAP) service with ADQL queries. A useful example is to select confirmed transiting planets with near-Earth radii:

~~~sql
SELECT pl_name, hostname, discoverymethod,
       pl_rade, pl_radeerr1, pl_radeerr2,
       pl_orbper, tran_flag
FROM ps
WHERE tran_flag = 1
  AND default_flag = 1
  AND pl_rade BETWEEN 0.8 AND 1.2
ORDER BY pl_rade;
~~~

This is directly compatible with relational-algebra operations:
- projection: choose the relevant columns;
- selection: filter radius, transit flag and default solution;
- ordering: sort by radius for human inspection.

A transit detection and a radius estimate do not establish an atmosphere. Transmission spectroscopy compares transit depth as a function of wavelength. Molecular absorption can change the wavelength-dependent apparent planetary radius, but retrieval depends on stellar activity, instrument response, clouds/hazes, temperature assumptions and model degeneracies.

Represent these as separate evidence fields:
1. transit observed;
2. radius estimate and uncertainty;
3. spectrum collected (instrument, wavelength range, time, pipeline);
4. spectral feature reported;
5. atmospheric retrieval model and alternatives;
6. independent confirmation / unresolved ambiguity.

For small rocky planets, definitive atmospheric detections remain particularly difficult; stellar contamination can mimic or dominate the signal. "Earth-sized" does not mean "Earth-like", habitable or known to have an atmosphere.

## 10. Newtonian gravity, clocks and the relativistic transition

For two weak-field clocks with speeds v and gravitational potentials Φ, measured in the same chosen coordinate frame, a first-order comparison is:

    dτ/dt ≈ 1 + Φ/c² - v²/(2c²)

The implementation compares target and reference clocks using the difference in Φ and v². Higher potential (less negative) makes the clock run faster; greater speed makes it run slower, all else equal.

This is a weak-field, low-velocity approximation. It is not a full general-relativistic solution and cannot be used in strong gravity or near light speed. In a realistic problem the coordinate system, reference frame, gravitational sources and trajectory matter.

Clock types:
- atomic clocks compare specific atomic transitions;
- optical clocks can resolve extremely small gravitational potential differences;
- pendula depend on local g, length, amplitude, temperature and mechanical losses;
- radioactive decay follows an exponential law in the decaying system's proper time, N(τ)=N0 exp(-λτ).

A useful remembered term may be the CMB rest frame: the frame in which the cosmic microwave background is nearly isotropic. It is a useful cosmological reference frame, not a violation of the local principle of relativity or a universal preferred frame for local physical laws.

This is a plausible match for the three-letter abbreviation you were recalling, but I cannot be certain without another clue. As a laboratory example, a 2023 Nature Communications experiment compared five strontium atomic ensembles across a 1 cm vertical span and measured a gravitational-redshift gradient consistent with general relativity; NIST also documents millimetre-scale clock tests. These are direct measurements of clock-rate differences, not merely theoretical corrections.

## 11. Solar System 3D foundations

JPL Horizons provides Cartesian state vectors and orbital elements for Solar System bodies. A simulation must preserve epoch, time scale, reference center, reference frame (for example ICRF), units and light-time/aberration settings. Raw vectors from different frames or epochs must not be mixed.

Recommended path:
1. Import a small set of Horizons vectors at a common epoch and frame.
2. Store masses/radii from a separate source table with uncertainty and source date.
3. Build a deterministic 3D Newtonian N-body fixture.
4. Compare the simulated trajectory against subsequent Horizons ephemerides over a short horizon.
5. Add perturbation/error analysis before extending time horizons.
6. Visualize the canonical snapshot without duplicating physics in the renderer.

## 12. Next collective research quests

- NQ-01 Periodic Table Data Stewardship: sources, conditions, uncertainties and table normalization.
- NQ-02 Nuclide Atlas: Z/N/A, binding energies, half-lives, decay modes, shell-closure hypotheses and false-pattern controls.
- NQ-03 Exoplanet Relational Observatory: SQL/ADQL filtering, provenance and separate transit/spectrum/retrieval evidence.
- NQ-04 Dimensional Space Lab: 2D/3D/4D radial fields, rotations, projections, convergence and invariants.
- NQ-05 Clock Comparison Lab: gravitational/kinematic effects, atomic clock observations, pendulum calibration and proper-time decay.
- NQ-06 Reaction Energy Lab: stoichiometric balance, formation enthalpy, Arrhenius kinetics and reaction mechanism.
- NQ-07 3D Solar System: JPL Horizons reference states, source-linked masses and bounded N-body integration.

The highest-value first milestone is not a grand unified theory. It is a set of small, correct, cross-linked datasets and executable tests that make wrong assumptions easier to find and good discoveries easier to reproduce.

## 13. Sources

- CIAAW, Standard Atomic Weights 2024: https://ciaaw.org/atomic-weights.htm
- PubChem, Periodic Table — Density: https://pubchem.ncbi.nlm.nih.gov/ptable/density/
- Arblaster (2014), Is Osmium Always the Densest Metal?, Johnson Matthey Technology Review: https://doi.org/10.1595/147106714X682337
- Royal Society of Chemistry, Group 1 reaction observations: https://edu.rsc.org/download?ac=538306
- Royal Society of Chemistry, halogen oxidizing power: https://edu.rsc.org/experiments/reactions-of-chlorine-with-water-or-halide-ions/530.article
- NOAA CAMEO, Fluorine chemical datasheet: https://cameochemicals.noaa.gov/chemical/764
- O'Hagan et al. (2002), Biosynthesis of an organofluorine molecule, Nature: https://doi.org/10.1038/416279a
- IUPAC Gold Book, Arrhenius equation: https://goldbook.iupac.org/terms/view/A00446
- National Academies, Nuclear Physics: Exploring the Heart of Matter: https://www.nationalacademies.org/read/13438/chapter/4
- NIST CODATA 2022, proton/electron mass ratio: https://physics.nist.gov/cgi-bin/cuu/Value?mpsme
- NIST, Relativity and Optical Clocks: https://www.nist.gov/publications/relativity-and-optical-clocks
- NASA Exoplanet Archive TAP guide: https://exoplanetarchive.ipac.caltech.edu/docs/TAP/usingTAP.html
- NASA Exoplanet Archive Atmospheric Spectra: https://exoplanetarchive.ipac.caltech.edu/cgi-bin/atmospheres/nph-firefly?atmospheres=
- JPL Horizons Manual: https://ssd.jpl.nasa.gov/horizons/manual.html
- Periodic Videos / University of Nottingham, Caesium in Water (slow motion): https://www.youtube.com/watch?v=D4pQz3TC0Jo
- RSC Education, How do alkali metals react with water?: https://edu.rsc.org/lesson-plans/how-do-alkali-metals-react-with-water-14-16-years/89.article
- Nature Communications (2023), miniature clock network gravitational redshift experiment: https://www.nature.com/articles/s41467-023-40629-8
- PDG Review, Cosmic Microwave Background dipole and rest frame: https://pdg.lbl.gov/2018/reviews/rpp2018-rev-cosmic-microwave-background.pdf
