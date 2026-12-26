# Matrixgame Material Catalog Core v0.1

Engine-neutral Java 17 module for reusable material definitions, SI-unit properties, composition and density estimates, contact-property combination and direct material-to-contact mapping, explicit adapter loss reporting, bounded impact-damage curves, declarative build recipes, and engine capability adapters.

## Design principles

1. **One material identity, many engine representations.** Stable IDs and a versioned catalog are canonical. Godot Resources, Jolt contact settings, glTF PBR appearance, MaterialX shader graphs, and Minecraft voxel IDs are adapters.
2. **Physics and appearance are separate.** Density, friction, restitution, strength, thermal properties and electrical properties are not the same thing as base colour, metallic, roughness or textures.
3. **Units are explicit.** The core uses canonical units such as kg/m³, Pa, W/(m*K), J/(kg*K), K, 1/K, ohm*m, J/m² and dimensionless coefficients. Conversion belongs in adapters.
4. **Missing is not zero.** A property can be absent, measured with uncertainty, synthetic, model-assumed or fallback. No silent defaults are inserted.
5. **Evidence and origin are distinct.** Synthetic tests and fallback data cannot be marked FACT. FACT requires a provenance record; metadata validation does not independently authenticate a source.
6. **Composites state their model.** Mass fractions and volume fractions are different. The current density estimator assumes ideal additive volumes and applies an explicit porosity factor; it does not pretend to predict every real composite.
7. **Build plans are inert.** The processor expands recipes into validated placement plans. It does not execute scripts, write Minecraft worlds, or mutate an engine.
8. **Impact damage is bounded.** A configurable soft-cap curve prevents unbounded game-health damage. The energy-to-health mapping is a gameplay model, not a physical law.

## Included property keys

Density; static/dynamic friction; restitution; Young's modulus; Poisson ratio; tensile and compressive strength; thermal conductivity; specific heat; melting point; thermal expansion; electrical resistivity; refractive index; Mohs hardness; and impact toughness.

Optional measurement context can retain temperature, pressure, moisture, sample condition and batch ID.

## Compile and test

Requires JDK 17+ and no third-party dependencies:

```bash
mkdir -p out
javac --release 17 -Xlint:all -Werror -d out $(find src tests -name '*.java')
java -cp out matrixgame.materials.MaterialCatalogSelfTest
```

Expected output: `41 assertions passed across 16 test groups.`

## Import into Eclipse

Use `File → Import → General → Existing Projects into Workspace`, then choose this folder. The `.project` and `.classpath` files target Java 17.

## Current limitations

No automated material-property database downloads, no environmental interpolation, no universal composite laws for strength/conductivity/fracture, no runtime engine plug-ins yet, and no arbitrary LLM code execution. LLM outputs must pass schemas, units, evidence gates, deterministic validators and authorization.

## Related project continuity and integration work

- [Material/WorldSnapshot/Engine Quest Q210 — Issue #209](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/209)
- [Legacy Unit and collision-policy bridge — Issue #208](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/208)
- [Material Inspector and construction editor UX](../../blob/feature/material-catalog-engine-bridge-2026-12-06/docs/MATERIAL_EDITOR_AND_BUILD_RECIPE_UX_2026-12-06.md)
- [Multi-model proposal gateway](../../blob/feature/material-catalog-engine-bridge-2026-12-06/docs/MULTI_MODEL_PROPOSAL_GATEWAY_2026-12-06.md)
- [Architecture checkpoint 2026-12-06](../../blob/feature/material-catalog-engine-bridge-2026-12-06/docs/MATRIXGAME_ARCHITECTURE_CHECKPOINT_2026-12-06.md)

## Related quests

- [Q208 — Legacy Unit / collision-policy bridge](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/208)
- [Q210 — Material / WorldSnapshot / Engine Bridge](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/209)
- [Q211 — Sourced material dataset and physical-model validation](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/211)
