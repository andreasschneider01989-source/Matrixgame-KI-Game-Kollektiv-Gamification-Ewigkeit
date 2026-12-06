# Matrixgame / Kollektive KI-Games — Architecture Checkpoint

**Checkpoint ID:** MG-2026-12-06-MATERIALS-ENGINE-FOUNDATION  
**Date:** 2026-12-06  
**Purpose:** durable hand-off and restart point across ChatGPT, Mistral, Claude, Gemini/Colab and GitHub.

## 1. Executive state

The project is moving from a collection of simulations toward a modular, engine-neutral simulator ecosystem. The stable direction is:

**one authoritative simulation state → immutable, versioned snapshots → multiple read-only views and engine adapters → validated commands/build plans → explicit authorization before mutation.**

Do not create a second game-world authority for each renderer or engine. Do not equate green software tests with scientific validation. Every numeric value carries units, origin, uncertainty/provenance where applicable, and a visible evidence label.

## 2. Current GitHub work at checkpoint

Repository: `andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit`

| Work item | State observed on 2026-12-06 | Purpose |
|---|---|---|
| PR #205 | Open draft; mergeable; CI previously passed | Immutable Scene Snapshot core: 2D, isometric 3D, variable axes, Quest payload and inert Minecraft plan |
| PR #206 | Open draft; mergeable | ModelVerifier / Claude rule: software conformance must not be presented as scientific proof |
| PR #207 | Open draft; mergeable; GitHub Actions passed | Grid Physics Core: quadtree/octree, mass/density, cursor zoom, AABB impact and Unit combat foundation |
| Issue #208 | Open | Bridge existing Java Units to grid physics with explicit unit scales and MERGE / BOUNCE / BOUNCE_WITH_DAMAGE policies |
| PR #210 | Open draft; mergeable; CI passed | Material Catalog Core v0.1 — 41 assertions across 16 groups, material schema and adapter contracts |
| Issue #209 (Q210) | Open | Material / WorldSnapshot / Engine Bridge |

Do not merge draft PRs automatically. Resolve cross-branch dependencies and review first.

### Verified CI evidence

- Scene Snapshot PR #205 had a successful Java 17 compile, 20 assertions and JSON Schema/semantic fixture validation in Actions run #47617470326.
- Grid Physics PR #207 had a successful Java 17 compile with `-Xlint:all -Werror` and deterministic self-tests in Actions run #47619040694.
- Grid Physics local harness passed 34 assertions across 10 test groups at creation time.
- Material Catalog local harness passed 41 assertions across 16 test groups; its JSON Schema and semantic fixture checks passed for four synthetic materials and one build recipe.
- Material Catalog GitHub Actions run #47621744688 on the updated contact/PBR adapter code passed Java 17 compile, all 41 deterministic assertions and JSON Schema/semantic checks.
- Verified CI run: https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/47621744688

These results confirm software behavior against its tests, not empirical validity of the underlying physical models.

## 3. Architecture decisions

### World and view architecture
- Existing `GameWorld` / `GameModel` remains authoritative.
- `WorldSnapshot` is immutable, versioned and the common data interface.
- Grid, projection, Canvas, console, JSON, 3D view and engine adapters consume the snapshot.
- Camera, pan, zoom, axis mapping and selection are view state only.
- Canvas initially remains read-only. Editing sends validated commands to the authoritative simulation, never mutates snapshot data.

### Spatial and physics architecture
- 2D hierarchy: Quadtree, four children per square subdivision.
- 3D hierarchy: Octree, eight children per cube subdivision.
- 2D areal density: kg/m²; 3D volumetric density: kg/m³.
- A 2D view of a 3D body needs an explicit represented depth.
- The current `PhysicsEngine` already has N-body gravity and a legacy collision routine that merges units. That rule must remain compatible unless a new policy is explicitly selected.
- New collision choices are `MERGE`, `BOUNCE`, and `BOUNCE_WITH_DAMAGE`.
- Collision v0 uses AABB and impulse; continuous collision detection, friction impulses, rotation, angular momentum and broad-phase acceleration remain follow-ups.
- Impact damage must use a bounded, configurable curve. Mistral's review noted that unbounded impact damage can create runaway effects. Keep energy in joules distinct from game health points.
- Unit fields for mass, radius, position and velocity do not currently declare a full machine-readable unit scale. Q208 therefore requires an explicit `UnitScaleProfile` before mapping to SI.

### Materials and build architecture
- Material ID is canonical; individual engines get aliases/adapters.
- Physical properties and visual PBR appearance are separate.
- All physical properties have canonical units; absent data remains unknown, not zero.
- Material properties retain uncertainty, evidence class, data origin, provenance and optional measurement conditions (temperature, pressure, moisture, sample condition, batch).
- Composites declare mass-fraction or volume-fraction assumptions plus porosity. Density estimates are explicit ideal-mixture calculations only. No universal mixing rule is claimed for strength or fracture.
- Build recipes are declarative and produce inert plans. They do not execute arbitrary scripts or mutate an external world.
- Engine adapter profiles report unsupported physics properties and expose a `pbrOmitted` flag when the target cannot represent visual PBR appearance.
- `contactMaterialOf(MaterialDefinition)` maps static friction, dynamic friction and restitution into a collision profile; missing coefficients are an explicit error, never a hidden default.

## 4. Material ecosystem strategy

| Layer | Canonical Matrixgame role | Candidate interoperability |
|---|---|---|
| Physical properties | `MaterialDefinition` + SI properties | Godot custom Resource; Jolt contact settings; future Bevy/other adapters |
| Visual appearance | PBR appearance profile | glTF 2.0 metallic-roughness; MaterialX node networks; Godot Material resource |
| Collision pair | Explicit friction/restitution combination rules | Jolt contact combination and each target engine's declared rule |
| Construction | `BuildRecipe` → validated inert `BuildPlan` | Godot editor, voxel preview, later Minecraft adapter |
| Simulation state | `WorldSnapshot` with stable material IDs | Infinity Canvas, 2D/3D renderers, data notebooks, engine bridges |

The interoperability standards are complementary. glTF and MaterialX concern visual appearance and shader networks. Jolt is a physics/collision library. Godot Resources are a serializable engine-side representation. None should become the sole canonical Matrixgame physics-material database.

## 5. Cross-model tab review — scope and confidence

### Mistral Vibe project tab
Read the current project chat and its handoff material. Relevant contributions:
- Independent confirmation of the immutable snapshot / many views architecture.
- A suggestion to put a soft cap on impact damage from the beginning.
- PR #206 ModelVerifier idea: preserve separate software-quality and model-evidence ledgers.
- Existing handoff repeats the implementation order: snapshot exporter → Infinity Canvas → 3D/Minecraft → real-data adapters and historical back-testing.

Critical review note already posted to PR #206: its demo currently labels a World Bank population value FACT even though the previous live pilot failed and the shown plot used fallback values. Its current test also lets a SPEC_CHECK count as MODEL evidence. Both should be corrected before the verifier is treated as canonical.

### Claude project tab
Read the current visible critique and synthesis. Key corrections:
- A software test verifies code against a specification, not the scientific model.
- A model result follows from its assumptions; it does not prove a real-world causal claim.
- Fictional story metaphors remain useful in the creative/game layer but must not be promoted into factual science.
- Explicit assumptions, parameter sensitivity and failure boundaries are more useful than unsupported certainty.

### Colab tab
The visible output shows schema/missing-value checks and a plot which Gemini itself describes as using a “robust fallback”. This does not confirm that the plot is based on a successfully fetched World Bank live series. Keep the data origin as `FALLBACK` / `SYNTHETIC_TEST` until raw source response, retrieval metadata, validation and hash are present. Do not label it FACT.

### Gemini tab
The currently opened tab was showing a shared/social wrapper rather than a directly readable full Gemini conversation. Previous visible story material about the two worlds / Aethel can be retained as creative project lore (`FICTION` / world-building), not as evidence for physical claims. Do not claim that all source videos/docs were newly read in this pass.

### Google Docs tabs
The `Fragment des Übergangs 6` tab exposed editor chrome but not a readable full document body in the current browser context. The quest-template document tab did not allow content access. Their contents remain pending for a later accessible export; no claims about unseen text are made.

### Other tabs
Qwen content could not be read because the connected browser extension lacked permission for that site. Unrelated or sensitive personal tabs were not copied into this technical checkpoint. The browser tab inventory is not equivalent to a verified review of every open page.

## 6. Open-source references reviewed

- Khronos glTF 2.0 specification: PBR appearance parameters include base colour, metallic and roughness; useful for visual interchange, not a full engineering-material record. https://registry.khronos.org/glTF/specs/2.0/glTF-2.0.html#materials
- Academy Software Foundation MaterialX: open standard for node-based CG object looks/shader networks. https://github.com/AcademySoftwareFoundation/MaterialX/blob/main/documents/Specification/MaterialX.Specification.md
- Godot Material / Resource: serializable engine resources, with custom material types possible. https://docs.godotengine.org/en/stable/classes/class_material.html and https://docs.godotengine.org/en/stable/classes/class_resource.html
- Jolt Physics: per-body friction/restitution and configurable pair-combination functions; documented defaults include geometric-mean friction and maximum restitution. https://github.com/jrouwe/JoltPhysics/blob/master/Docs/Architecture.md

These references guide adapter design; no actual engine integration has been completed yet.

## 7. Next quests

### Q209 — Material Catalog Core v0.1
- Versioned material identity and schema.
- SI-unit property model, uncertainty, origin, provenance and measurement context.
- PBR appearance separated from physical properties.
- Explicit composition and porosity models for density only.
- Contact pair coefficient-combination rules.
- Bounded impact damage curve.
- Declarative build recipes and inert build plans.
- Engine capability profile with visible unsupported properties.

### Q210 — Material / WorldSnapshot / Engine Bridge

Supporting specifications are recorded in [Material Editor and Build Recipe UX](MATERIAL_EDITOR_AND_BUILD_RECIPE_UX_2026-12-06.md) and [Multi-Model Proposal Gateway](MULTI_MODEL_PROPOSAL_GATEWAY_2026-12-06.md).
1. Add `materialId` to snapshot entities and grid cells, with geometry and unit descriptors.
2. Bridge material friction/restitution into Q208 collision policies.
3. Keep `UnitScaleProfile` required for legacy `Unit` conversion.
4. Add a read-only Material Inspector and filterable editor menu to Infinity Canvas; keep edits as commands against the authoritative engine, not direct snapshot mutation.
5. Add a preview-first construction editor and voxel plan export.
6. Implement a small Godot resource adapter first, then Jolt contact mapping; use glTF/MaterialX for visual appearance only.
7. Introduce an AI proposal gateway: schema-validated declarative commands, deterministic validators, reviewable patches and explicit authorization; no direct arbitrary execution or write access from an LLM.

### Q211 — Material data and model validation
- GitHub tracking issue: https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/211
- Select a small number of well-documented materials.
- Store source, sample condition, temperature, pressure, uncertainty and applicable ranges.
- Compare model outputs against independent references; maintain sensitivity and boundary tests.
- Mark synthetic, fallback, model and measured values distinctly.

## 8. Restart instructions

When continuing this project, read this checkpoint first, then inspect current PR/Issue status in GitHub. Start with draft PR #210 and Issues #208 (unit/collision bridge), #209 (Q210 material/WorldSnapshot/engine bridge), and #211 (sourced materials/physical validation). Re-run Java 17 CI. Do not merge drafts or change the authoritative simulator until snapshot and unit-compatibility tests pass.

**Project motto:** one world state, many ways to explore it; don't silently turn assumptions into facts; make the game better than we found it.
