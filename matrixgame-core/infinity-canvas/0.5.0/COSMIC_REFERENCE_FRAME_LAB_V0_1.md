# COSMIC REFERENCE FRAME LAB — Research note

Date: 2026-12-28  
Project: Matrixgame Infinity Canvas 0.5.0  
Status: source-linked baseline + modelled local example; ephemeris-grade integration planned.

## 1. Purpose

Represent the observer's motion through nested, operationally defined frames. The aim is not to invent an absolute cosmic coordinate system. It is to preserve origin, axes, epoch, units, source, uncertainty, and transformation method for every value.

## 2. Reference-frame chain

| Level | Frame | Origin | Axes / convention | Relation |
|---|---|---|---|---|
| 1 | Local topocentric ENU | observer on Earth's surface | East, North, Up tangent frame | rotates with Earth |
| 2 | ITRS / ITRF | Earth centre of mass | terrestrial axes, Earth-fixed | ITRF realises ITRS |
| 3 | GCRS | Earth centre of mass | celestial, kinematically non-rotating relative to BCRS | time-dependent IERS transform |
| 4 | BCRS / SSB | Solar System barycentre | ICRS-aligned celestial axes | JPL ephemeris state vectors |
| 5 | Galactocentric | Milky Way centre | adopted Galactic Cartesian convention | Solar-system motion around Galaxy |
| 6 | CMB dipole-isotropy frame | operational CMB frame | dipole direction in Galactic coordinates | cosmological comparison |

The IERS relation for ITRS to GCRS is `[GCRS] = Q(t) R(t) W(t) [ITRS]`: celestial-pole motion, Earth rotation, and polar motion are time-dependent. GCRS and the terrestrial rotating frame must not be conflated.

The BCRS origin is the Solar System barycentre, not the Sun's centre. JPL Horizons distinguishes Solar System barycentre (SSB), Sun centre, Earth centre, and Earth-Moon barycentre. This matters for accurate state vectors.

## 3. Source-linked numeric anchors

### Earth rotation and Darmstadt city example

WGS84 angular rotation rate: `ω = 7.2921150 × 10⁻⁵ rad/s`.  
WGS84 ellipsoid: semi-major axis `a = 6,378,137 m`; eccentricity squared `e² = 0.0066943799901413165`.

For geodetic latitude `φ` and ellipsoidal height `h`:

`N(φ) = a / sqrt(1 − e² sin²φ)`

`v_rot = ω (N(φ) + h) cosφ`

Using the public UNGEGN Darmstadt city-reference latitude `φ = 49.87055556°`, longitude `8.649444444°`, and explicit assumed height `h = 0 m`, the model gives about `0.300 km/s` eastward. This is a city-reference calculation, not a personal GPS location or direct measurement. Equatorial rotational speed is about `0.4651 km/s`.

### Earth orbit

NASA's Earth Fact Sheet gives mean orbital velocity `29.78 km/s`, maximum `30.29 km/s`, and minimum `29.29 km/s`. These are heliocentric orbital summary values. For a state vector at a particular date, the model must request Earth and SSB ephemerides from JPL Horizons; it must not treat the mean scalar as an exact barycentric vector.

### Milky Way

The 2026 Gaia DR3 kinematics study (Zavada & Píška, *Galaxies* 14(6), 101; published 13 November 2026) analyses 27,485,720 stars and reports:
- mean local rotation `V₀ = 228 ± 4 km/s`;
- circular speed `V_c = 234 ± 4 km/s` at the Solar radius;
- local solar velocity components `(U☉, V☉, W☉) = (10.5 ± 0.7, 14.5 ± 0.9, 7.33 ± 0.1) km/s`.

These values describe different terms in a kinematic decomposition. They must not be substituted for one another or added without adopting the paper's sign conventions and a common frame.

### CMB dipole

The Particle Data Group 2024 astrophysical-constants compilation gives Solar-System velocity relative to the CMB `369.82 ± 0.11 km/s`, toward Galactic longitude `l = 264.021°` and latitude `b = 48.253°`. The direction can be represented as a Cartesian vector in Galactic axes. The numerical vector remains tagged with its stated coordinate frame and Planck-era convention.

The CMB frame is operationally useful because the large-scale CMB dipole is removed there. It is not described as an absolute rest frame of spacetime.

## 4. Vector and transformation discipline

A velocity record must carry at least:
- object and origin;
- coordinate-system / axis identifier;
- epoch and time scale;
- vector components and unit;
- uncertainty and source;
- whether the value is measured, derived, modelled, or only an approximation.

Only vectors expressed in a common origin, axes, and epoch may be combined directly. The first Java helper enforces frame-identifier and epoch equality before vector addition. A future transformation service must explicitly apply coordinate rotations, origin translations, Earth-orientation parameters, ephemeris state vectors, and—where required—relativistic coordinate transformations.

## 5. Implementation status

Implemented in 0.5.0:
- six-frame catalog and labelled hierarchy;
- frame cards on the existing zoomable Research Canvas;
- one-click camera focus action;
- WGS84 latitude-dependent surface-rotation calculation;
- Galactic spherical-to-Cartesian vector conversion;
- frame/epoch-safe vector addition;
- self-tests and source-linked JSON dataset.

Still planned:
- IERS EOP ingestion and full ITRS↔GCRS matrices;
- JPL Horizons epoch-dependent Earth / SSB / Sun state vectors;
- explicit ICRS↔Galactic rotation implementation;
- full six-frame velocity composition;
- 3D orbit paths, axes, arrows, uncertainty cones, and a time slider.

## 6. Sources

1. IERS, International Terrestrial Reference System: https://www.iers.org/iers/en/dataproducts/itrs/itrs
2. IERS Glossary, Geocentric Celestial Reference System: https://www.iers.org/iers/en/service/glossary/functions/glossary/G
3. IERS Conventions, ITRS-to-GCRS transformation: https://iers-conventions.obspm.fr/content/chapter5/icc5.pdf
4. NASA JPL, Horizons System Manual: https://ssd.jpl.nasa.gov/horizons/manual.html
5. NASA NSSDC, Earth Fact Sheet: https://nssdc.gsfc.nasa.gov/planetary/factsheet/earthfact.html
6. UNGEGN, Darmstadt public city coordinates: https://ungegn.un.org/dashboard/cities/details?id=729
7. Zavada & Píška (2026), The Velocity Curves and Three-Dimensional Kinematics of the Milky Way from Gaia DR3, *Galaxies* 14(6), 101: https://doi.org/10.3390/galaxies14060101
8. Particle Data Group (2024), Astrophysical Constants and Parameters: https://pdg.lbl.gov/2024/reviews/rpp2024-rev-astrophysical-constants.pdf
