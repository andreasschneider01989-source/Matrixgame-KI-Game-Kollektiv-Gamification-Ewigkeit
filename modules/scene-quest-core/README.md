# Matrixgame Scene Quest Core 0.1

A Java 17, dependency-free reference module for the shared, immutable Matrixgame WorldSnapshot.

## Included
- Canonical Snapshot, Node and Edge with stable IDs and reference validation.
- 2D Cartesian projection for the existing grid/canvas.
- Isometric projection of the same XYZ scene for a later 3D / Minecraft adapter.
- Variable-driven X/Y projection for the Infinity Canvas inspector/plots.
- Inert Minecraft voxel placement plan with explicit namespaced block mapping and collision checks.
- Declarative, voluntary, pausable Quest cards with evidence labels and finish conditions.
- Deterministic JSON output and self-tests.

## Build and test

```bash
javac --release 17 -Xlint:all -Werror -d out src/matrixgame/scenecore/MatrixgameSceneCore.java
java -cp out matrixgame.scenecore.MatrixgameSceneCore --test
java -cp out matrixgame.scenecore.MatrixgameSceneCore > world-snapshot.json
```

Expected self-test result: `20 assertions passed.`

## Architecture boundary

The existing Java GameWorld / GameModel remains authoritative. This module is a read-only contract/projection/export adapter; it does not replace the Universal Grid Lab or BoulderDash engine. Camera, axis and projection changes never mutate the canonical scene snapshot.

The Minecraft output is only an inert placement plan. No Minecraft server connection, block placement, Fabric mod or Paper plugin is included. Real-world server writes require a separately reviewed adapter and explicit permission.

Quest cards are static declarations, not personal health records. This module stores no check-ins, symptoms, biometric data, diagnosis, medication or private wellbeing history. The existing opt-in Healthspan plugin remains separate and local-first.

This is an implementation reference and teaching module, not a complete interactive browser Canvas or 3D renderer. Those should consume the same versioned snapshot contract.
