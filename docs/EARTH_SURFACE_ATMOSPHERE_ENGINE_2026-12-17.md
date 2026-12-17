# Earth Systems Lab — Moist Air and Surface Energy Engine

**Module:** \`de.matrixgame.environment\`  
**Version:** 0.1.0  
**Date:** 17 December 2026  
**Implementation status:** PROTOTYPE; Java 11 source, 13 self-tests and synthetic demo  
**Epistemic status:** MODEL  
**Empirical / field validation:** NOT PERFORMED

## Purpose

This is the first local atmospheric and surface-physics slice for Matrixgame. It complements, rather than replaces, the existing Gaia Commons 2D water/carbon model and the Java Living Biosphere simulator.

It contains two separable pieces:

1. **Psychrometrics:** how temperature, water-vapour partial pressure, relative humidity, absolute humidity, dew point, mixing ratio and moist-air density relate.
2. **Local surface energy:** how shortwave and longwave radiation, sensible heat, latent heat / evaporation and heat flow into the substrate affect a surface tile over one explicit time step.

Simulation state and visualization remain separate. The module does not draw the tile or mutate a Gaia world.

## 1. Moist air

### Saturation vapour pressure

The WMO Guide to Instruments and Methods of Observation, Annex 4.B, gives empirical expressions over pure water and pure ice.

For liquid water, with temperature \(T\) in °C and vapour pressure \(e_s\) in hPa:

\[
e_{s,w}(T)=6.112\exp\left(\frac{17.62T}{243.12+T}\right)
\]

Validity in this implementation: −45 °C to +60 °C.

For ice:

\[
e_{s,i}(T)=6.112\exp\left(\frac{22.46T}{272.62+T}\right)
\]

Validity: −65 °C to 0 °C. The caller chooses the phase explicitly; this avoids silently treating ice and supercooled liquid water as identical.

The Java API converts hPa to Pa. It uses the simple pure-phase equations and does not apply the WMO moist-air enhancement factor.

### Relative humidity and actual vapour pressure

\[
RH=100\frac{e}{e_s(T)}, \qquad e=\frac{RH}{100}e_s(T)
\]

Relative humidity is temperature-dependent. It is not a direct measure of the total mass of water in a fixed air volume.

**Important distinction:** air is not a sponge with one fixed water capacity. At a given pressure and temperature, saturation vapour pressure defines the equilibrium limit. If air warms without adding or removing water vapour, its relative humidity usually falls. If saturated air cools, the excess vapour can condense.

Illustrative values from the WMO water equation:
- At 20 °C, saturation vapour pressure is about 2.33 kPa.
- At 20 °C and 50% RH, absolute humidity is about 8.6 g/m³.
- Saturated absolute humidity is about 17.3 g/m³ at 20 °C and about 30 g/m³ at 30 °C.

These are calculations from the stated equation, not local weather observations.

### Absolute humidity and mixing ratio

Water-vapour density (absolute humidity) is:

\[
\rho_v=\frac{e}{R_vT_K}
\]

where \(R_v=461.5\;\mathrm{J\,kg^{-1}\,K^{-1}}\) and \(T_K=T_{^\circ C}+273.15\).

For total pressure \(p\), the mixing ratio and specific humidity are:

\[
w=0.622\frac{e}{p-e},\qquad q=\frac{w}{1+w}
\]

The moist-air density is calculated as the sum of ideal-gas partial densities:

\[
\rho=\frac{p-e}{R_dT_K}+\frac{e}{R_vT_K}
\]

At the same temperature and total pressure, moist air is less dense than dry air because water vapour has a lower molecular mass than the mean dry-air mixture.

### Dew point and condensation helper

The dew-point method inverts the liquid-water saturation expression. A separate small helper estimates condensate after cooling a closed, fixed-volume parcel. It preserves initial vapour mass per volume and reports the amount above final liquid-water saturation.

That helper is intentionally simplified: it does not solve the latent-heat feedback during condensation, ice-phase transitions, droplet fall-out, pressure readjustment, cloud nucleation or parcel motion.

## 2. Local surface energy balance

For a uniform tile, the model uses:

\[
C_A\frac{\Delta T_s}{\Delta t}=
(1-\alpha)S_\downarrow
-\epsilon(\sigma T_s^4-L_\downarrow)
-H-LE-G
\]

where:
- \(C_A\): areal heat capacity [J m⁻² K⁻¹];
- \(\alpha\): shortwave albedo [0..1];
- \(S_\downarrow\): downward shortwave solar flux [W m⁻²];
- \(\epsilon\): thermal infrared emissivity [0..1];
- \(\sigma\): Stefan–Boltzmann constant [W m⁻² K⁻⁴];
- \(L_\downarrow\): downward longwave radiation [W m⁻²];
- \(H\): sensible heat flux [W m⁻²];
- \(LE\): latent heat flux [W m⁻²];
- \(G\): conductive heat flux into the substrate [W m⁻²].

The first prototype closes the step energy ledger by construction and exposes the numerical residual.

### Sensible heat and ground heat

The deliberately simple exchange closures are:

\[
H=h(T_s-T_a), \qquad G=k_g(T_s-T_{sub})
\]

The heat-transfer coefficients \(h\) and \(k_g\) are explicit model inputs. They require calibration or replacement by a more physically detailed boundary-layer / soil conduction model before realistic site predictions.

### Evaporation

The prototype uses a bulk-aerodynamic moisture-transfer approximation:

\[
\dot E_p=\rho_a C_E U\max(q_s(T_s,p)-q_a,0)
\]

where \(C_E\) is a dimensionless transfer coefficient and \(U\) is wind speed [m/s]. Actual evaporation is capped by the available surface liquid water:

\[
\dot E=\min(\dot E_p,W_s/\Delta t),\qquad LE=L_v\dot E
\]

with \(L_v=2.45\times10^6\;\mathrm{J/kg}\) as a fixed illustrative value. Evaporated water is returned as kg/m²; numerically, 1 kg/m² of liquid water corresponds to 1 mm water-equivalent depth.

This local step reports water leaving the surface. It does not yet add that water to an atmospheric column or transport it to another tile. The full coupled water budget must include atmospheric storage/advection, condensation, precipitation, infiltration, runoff and drainage.

### Material properties: albedo is not RGB colour

The input is **shortwave albedo**, not a rendered pixel colour. Albedo is the fraction of incoming shortwave radiation reflected by the material/surface. Thermal emissivity is a separate longwave property. Surface heat capacity and ground conductance are separate too.

RGB colour can be a visual proxy for a material category, but it does not uniquely determine broadband solar albedo. A future material registry should store measured or sourced spectral/broadband reflectance, emissivity, heat capacity and thermal conductivity, each with provenance and conditions.

### Numerical scope

- Explicit Euler time update.
- Maximum time step: one hour; shorter steps may be needed for low heat capacity or strong fluxes.
- Homogeneous single tile; no horizontal advection, wind-field solution, vertical convection, boundary-layer dynamics, clouds or topography.
- Surface and air temperatures are restricted to the psychrometric expression range for this prototype.
- The forcing exchange coefficients are model parameters, not universal constants.
- The step is deterministic for fixed state and forcing.

This is not a numerical weather prediction (NWP) model. It is a testable local component from which a richer model may later be built.

## 3. Example result

The runnable synthetic demo uses the same initial state and meteorological forcing for two surfaces:
- dark surface: albedo 0.12;
- bright surface: albedo 0.62.

With downward shortwave radiation of 720 W/m², the absorbed shortwave terms are respectively 633.6 W/m² and 273.6 W/m². In the 30-minute demonstration, the computed next surface temperatures are about 32.204 °C and 31.742 °C. Other heat fluxes are also included; this is not a claim that colour alone determines real-world temperatures.

## 4. Validation

Run:

\`\`\`bash
./scripts/build-earth-systems.sh
\`\`\`

The script compiles using \`javac --release 11 -Xlint:all\`, runs 13 deterministic self-tests, then prints the synthetic demo.

Tests cover:
- reference saturation vapour pressure and the water/ice phase boundary;
- relative-humidity / dew-point round trip;
- absolute humidity, specific humidity and moist-air density;
- condensation after cooling below dew point;
- reduced shortwave absorption at higher albedo;
- surface energy residual and water-availability cap;
- zero-wind evaporation, deterministic repeat and invalid-input rejection.

Passing software tests does not establish empirical accuracy. No measured weather forcing has been calibrated in this first slice.

## 5. Data and integration path

The later data adapter should use a documented, source-linked dataset rather than synthetic weather forcing. ERA5 / ERA5-Land expose suitable variables such as 2 m temperature, 2 m dew-point temperature, surface pressure, downward solar and thermal radiation, precipitation, soil temperature, soil moisture and wind. ERA5 is a reanalysis product, not a pure direct-observation dataset; timestamps, units, accumulation semantics, grid resolution, dataset version, retrieval date and licence must remain in the run manifest.

Suggested references:
- WMO, *Guide to Instruments and Methods of Observation*, humidity equations, Annex 4.B: https://www.weather.gov/media/epz/mesonet/CWOP-WMO8.pdf
- FAO-56, Penman–Monteith reference evapotranspiration: https://www.fao.org/4/X0490E/x0490e06.htm
- Copernicus / ECMWF, ERA5-Land hourly time-series variables and units: https://confluence.ecmwf.int/pages/viewpage.action?pageId=576394633
- NASA, Earth energy budget and surface energy flows: https://science.nasa.gov/earth/earth-observatory/climate-and-earths-energy-budget/
- NOAA, hydrologic cycle: https://www.noaa.gov/jetstream/atmosphere/hydro

The FAO Penman–Monteith reference ET method is a later reference benchmark for daily evapotranspiration. It is not the same thing as this local one-step evaporation closure.

## 6. Next integration steps

1. Export a versioned per-tile snapshot containing temperature, humidity, pressure, albedo, emissivity, water storage, energy fluxes, coordinates, tick and provenance.
2. Connect the evaporation output to an atmospheric moisture store and horizontal transport in the existing Gaia Commons spatial grid.
3. Add parcel buoyancy, dry- and moist-adiabatic cooling, a simplified vertical column and cloud/precipitation parameterizations.
4. Add a hydrological closure that links precipitation, interception, infiltration, soil/root-zone storage, runoff and drainage.
5. Compare model forcing and output against ERA5-Land / DWD records with explicit spatial and time alignment.
6. Couple to the existing Gaia Commons and Living Biosphere vegetation / carbon / nutrient processes.
7. Add photosynthesis, respiration, cyanobacteria and broader microbial/ecological processes as separate, independently testable modules.
8. Only after validated small slices, create a 3D planetary scene and connect it through the existing WorldSnapshot → LUMINI → Infinity Canvas bridge.

A visually convincing scene is not evidence that a forecast is correct. The renderer must display model status, units, data coverage and uncertainty separately from artistic rendering.
