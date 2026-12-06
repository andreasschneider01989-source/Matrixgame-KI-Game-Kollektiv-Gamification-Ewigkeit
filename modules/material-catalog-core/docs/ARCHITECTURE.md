# Material Catalog and Engine Adapter Architecture

## Material identity

A material has a stable, namespaced ID, family, phase, a map of typed properties, optional rendering appearance, optional composition, tags and description. An object or grid cell refers to the material ID; it does not duplicate a different material definition per renderer.

## Four independent layers

### A. Physical properties

Typed keys carry canonical units. Examples:

- density: kg/m³
- static/dynamic friction: dimensionless
- restitution: dimensionless, normally [0,1]
- Young's modulus / strength: Pa
- thermal conductivity: W/(m*K)
- specific heat: J/(kg*K)
- melting point: K
- electrical resistivity: ohm*m
- impact toughness: J/m²

A property also has uncertainty, evidence class, data origin, provenance, optional measurement conditions and a validity note. An absent value is unknown, not zero.

### B. Rendering appearance

`PbrAppearance` stores base colour RGBA, metallic factor, roughness, emission and texture references. It is intentionally not a physics model. This matches the role of glTF's metallic-roughness material fields and shader-graph standards such as MaterialX. If a target engine cannot represent this visual layer, `AdaptedMaterial.pbrOmitted` reports the loss instead of silently discarding it.

### C. Contact interaction

Two materials form a contact pair. `contactMaterialOf(MaterialDefinition)` extracts static friction, dynamic friction and restitution for the physics adapter. Missing coefficients raise an explicit error; the adapter never silently invents defaults. A caller explicitly chooses how friction and restitution are combined (average, geometric mean, minimum, maximum or multiply). We do not hard-code one engine's default as a universal physical law. Jolt, for example, exposes per-body friction/restitution and configurable pair-combination functions.

### D. Construction recipe

A recipe lists components, material IDs, shape, dimensions in metres, quantity and collider intent. `MaterialBuildProcessor` validates references and expands a recipe into inert placements. A separate adapter and permission gate must authorize any world mutation.

## Composition density

For volume fractions φᵢ with additive-volume assumptions:

`ρ_bulk = (1 - porosity) * Σ(φᵢ * ρᵢ)`

For mass fractions wᵢ with additive-specific-volume assumptions:

`ρ_bulk = (1 - porosity) / Σ(wᵢ / ρᵢ)`

These are deliberately labelled ideal mixture models. Real composites may have volume change, anisotropy, void geometry, interfaces, cure state and manufacturing defects. No universal mixing rule is claimed for Young's modulus, strength, friction or fracture.

## Bounded impact damage

The game mapping is:

`damage = susceptibility * maxDamage * E / (E + E_half)`

where `E` is impact energy in joules and `E_half` is the half-saturation energy. This keeps health damage bounded. It is an explicit game-balance rule, not a general material-failure equation. A later model can combine material-specific failure thresholds/toughness with calibrated gameplay response, still under a cap.

## Evidence discipline

`SYNTHETIC_TEST`, `MODEL_ASSUMPTION` and `FALLBACK` values cannot be marked FACT. A FACT requires `LIVE_MEASURED` plus provenance metadata (provider, source reference, retrieval time, dataset ID and SHA-256). This only checks metadata completeness; it cannot prove that the linked source is authentic or applicable. Software tests verify the implementation contract, not the truth of material measurements.

## Interoperability candidates

| Target | Role | What to map |
|---|---|---|
| Godot | Open-source game engine and editor | Material catalog → serializable Resource / custom material resource; keep physics resource separate from visual Material |
| Jolt Physics | Open-source rigid-body and collision library | friction, restitution, contact pair rules, body material and sub-shape metadata |
| glTF 2.0 | Portable asset interchange | PBR appearance only; physics properties stay in Matrixgame metadata/extensions or a companion manifest |
| MaterialX | Open node-network CG look standard | shader graph / rendering appearance, not mechanical or thermal values |
| Minecraft adapters | Voxel world bridge | approved namespaced block/material map and inert placement plan before any write operation |

## AI integration contract

Large language models and other agents may explain or compare materials, propose a material profile or declarative build recipe, suggest tests and adapter mappings, and generate candidate code in a branch or patch for review.

They must not directly mutate canonical simulation state or run arbitrary generated code. Their outputs first pass schema validation, unit/range validation, evidence checks, collision/build safety rules and an explicit authorization gate. GitHub PRs remain the reviewable source of truth.

## Next implementation slices

1. Integrate `MaterialDefinition` references into `WorldSnapshot` without changing the existing simulator.
2. Extend Q208's `UnitScaleProfile` and collision policy bridge with material-pair contact data and a bounded damage curve.
3. Add a read-only Material Inspector/menu to the existing Infinity Canvas; keep editor changes as commands against the authoritative engine, not direct snapshot mutation.
4. Add a preview-only construction editor and a recipe-to-voxel plan.
5. Implement a small Godot adapter first, then Jolt contact mapping, then glTF/MaterialX appearance export; evaluate other engines against the same adapter contract.
6. Add measured materials from traceable datasets only after condition, unit, uncertainty and provenance fields are populated.
