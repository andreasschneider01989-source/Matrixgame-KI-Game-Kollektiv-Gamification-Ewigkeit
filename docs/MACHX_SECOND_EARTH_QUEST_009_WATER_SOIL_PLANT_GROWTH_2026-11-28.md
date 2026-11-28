# MACHX SECOND EARTH — QUEST 009: WATER, SOIL & PLANT GROWTH

**Status:** first deterministic reference increment; pending CI and review.

## Architecture inventory

The repository's earlier Earth Simulator 0.1 archive contains a normalized soil-moisture state, a simple evaporation term and vegetation growth/cooling proxies. Its own model specification explicitly lists groundwater, runoff, infiltration physics and a full water balance among its omissions. It is useful historical design material, but it is not a reusable executable hydrology module.

The current Second Earth material module defines nominal reference densities and SI mass/force helpers. It includes a rounded water density reference, but it is not a hydrology model.

Quest 009 therefore adds a separate, deliberately small water-budget reference module rather than duplicating a complete existing water-cycle engine.

## Implemented model

- `second-earth/ecology/water_cycle.py`: immutable state, explicit parameters and forcing, deterministic one-step transition, water budget, and a four-step reference experiment.
- `second-earth/ecology/agent_gate.py`: proposal-only boundary; a candidate state is returned only after explicit approval.
- `second-earth/ecology/test_ecosystem.py`: conservation, deterministic replay, dry/wet growth, non-negative stores and proposal rejection tests.

## Water accounting

Water is measured in cubic metres per synthetic model cell.

`initial soil + surface storage + rainfall = final soil + surface storage + runoff + drainage + evapotranspiration`

Infiltration is an internal transfer between surface and soil stores and therefore cancels from the total balance. The residual is checked against `1e-12 m^3`.

Plant biomass is measured in kilograms. Growth is a bounded toy response to soil-moisture fraction and a dimensionless light fraction:

`growth = maximum growth per step × soil moisture fraction × light fraction`

This simple relationship is an illustrative MODEL, not plant physiology. Evapotranspiration is an explicit water output. The model does not claim that biomass growth consumes water stoichiometrically.

## Safety and integration boundary

Agent proposals are immutable candidate values. Rejected proposals return the original state unchanged. This module does not give LLMs direct write access to Quest 006's persistent `WorldState`; a future adapter must preserve the same explicit review/commit boundary.

## Validation gate

- Deterministic reference run with fixed parameters and no random seed.
- Water budget residual within declared tolerance.
- No negative water stores or biomass.
- Zero growth in a dry fixture; positive growth in a wet, illuminated fixture.
- Rejected proposals leave committed state unchanged.
- Existing Second Earth unit tests and the 30-paired-seed pilot remain green.

## Limitations

This is not a calibrated hydrology model, plant growth model, climate forecast or ecological digital twin. It omits spatial flow, groundwater, water-table dynamics, capillary rise, detailed soil texture/porosity, nutrient cycles, species traits, root depth, radiation balance, weather forcing uncertainty and validation against field data.
