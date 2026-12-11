# Cross-engine interoperability notes

These are research-backed interface choices, not completed engine integrations.

## glTF 2.0
The Khronos glTF 2.0 material model uses PBR metallic-roughness fields such as base colour, metallic and roughness. This is a useful portable visual layer. It does not represent the complete Matrixgame physics material record. Keep physical data in the Matrixgame catalog / companion manifest and map only the appearance subset to glTF.

Reference: https://registry.khronos.org/glTF/specs/2.0/glTF-2.0.html#materials

## MaterialX
MaterialX describes node-based CG object looks and shader networks for sharing visual appearance across DCC and rendering tools. It is a useful candidate for a shader-graph export adapter; it is not the canonical container for density, strength or collision semantics.

Reference: https://github.com/AcademySoftwareFoundation/MaterialX/blob/main/documents/Specification/MaterialX.Specification.md

## Godot
Godot's `Material` is a serializable `Resource` for visual/shading properties, and custom material resource types can be created through script or GDExtension. This supports a catalog-to-resource adapter while keeping the physical record distinct from its render resource.

References:
- https://docs.godotengine.org/en/stable/classes/class_material.html
- https://docs.godotengine.org/en/stable/classes/class_resource.html

## Jolt Physics
Jolt exposes friction and restitution on bodies and supports contact-pair combination functions. Its documented default combination is geometric mean for friction and maximum for restitution. Matrixgame keeps the combination rule explicit per adapter/profile because other engines and projects may choose different policies.

References:
- https://github.com/jrouwe/JoltPhysics/blob/master/Docs/Architecture.md
- https://github.com/jrouwe/JoltPhysics

## Minecraft
The first interface should be a namespaced block/material ID map plus a validated, inert voxel placement plan. Writing to a world should require a separately installed adapter, user authorization, a bounded operation count, backup/undo strategy and a preview. This module does not write to Minecraft.
