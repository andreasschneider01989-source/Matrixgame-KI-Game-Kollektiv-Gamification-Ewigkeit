# Material Inspector, Menu and Construction Editor — v0.1 UX Contract

## Intent

Give users an intuitive, searchable menu for material and construction choices at runtime, while the simulator remains authoritative and snapshots remain immutable.

## Material menu

### Library view
- Search by stable ID, display name, family, phase, tags and supported engine target.
- Filter by use-case tags such as construction, elastic, transparent, conductor, insulator, liquid, gas or custom.
- Show a compact summary: name, family/phase, known physical values, evidence origin, and whether the selected engine can represent the profile.
- Never hide missing values or substitute zero.

### Inspector tabs
1. **Overview:** ID, description, family, phase, tags, catalog version.
2. **Physics:** density, static/dynamic friction, restitution, Young's modulus, Poisson ratio, tensile/compressive strength, impact toughness.
3. **Thermal / electrical / optical:** conductivity, specific heat, melting point, thermal expansion, resistivity, refractive index.
4. **Appearance:** PBR base color, metallic, roughness, emission, texture references.
5. **Composition:** mass/volume fractions, constituent materials, porosity, density-estimation rule.
6. **Evidence:** uncertainty, origin, provider/source, retrieval date, dataset ID, content hash, measurement conditions and validity notes.
7. **Compatibility:** engine ID, mapped properties, missing/unsupported properties, alias/material ID.

### Editing rules
- Editing creates a new catalog version or draft, not an in-place mutation of a published profile.
- Values are always shown with units.
- Unknown values stay blank/unknown. A default is only allowed when clearly named as a game preset and marked MODEL_ASSUMPTION or SYNTHETIC_TEST.
- A measured value cannot become FACT merely because it was typed into a menu. FACT requires provenance and later source review.
- A clone/variant retains its parent ID and documents which properties were changed.
- A composition must identify whether fractions are mass or volume fractions. Porosity is separate.

## Assignment to objects and recursive grids

- Each object, grid cell or sub-cell stores a stable material ID.
- 2D Quadtree refinement creates four child cells; 3D Octree refinement creates eight child cells.
- Child cells inherit the parent material unless a deliberate override command is selected.
- If mass is subdivided uniformly with volume/area, the density invariant is tested and shown.
- A top-down 2D view of 3D bodies does not erase physical depth.
- The material inspector reads the same WorldSnapshot as the renderer and never alters simulation values on its own.

## Construction editor

A user selects a shape, dimensions in metres, material ID, quantity and collider intent. The editor creates a declarative BuildRecipe.

Pipeline:
1. Validate schema and all referenced material IDs.
2. Validate dimensions, quantity caps, units and material availability.
3. Compile a deterministic, inert BuildPlan.
4. Preview placements and collision geometry.
5. Show cost / mass / volume estimates when inputs are known; label estimates and unknowns.
6. Require explicit permission before an engine adapter executes changes.
7. Record the command, source recipe version, author/agent, target-world version and result.
8. Offer undo/rollback when supported by the target engine.

## Preview and interaction

- 2D grid, isometric 3D and Infinity Canvas share canonical world coordinates.
- Zoom/pan/axis projection remain view state only.
- Preview mode is non-destructive; applying a plan is a separate action.
- Engine capability gaps are visible before application.
- Large or expensive recipes require bounded counts and resource estimates.

## AI assistance

An LLM can suggest material values, variants, build recipes and test cases. The UI displays the agent's assumptions and evidence. Suggestions enter the same validation, preview and authorization pipeline as human-authored changes. There is no direct “LLM writes to world” control.
