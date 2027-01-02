# Infinity Canvas v0.6.0 — Chemistry teaching vertical

This is an additive extension of the v0.5.0 3D-world / 2D-orthographic-viewport foundation.

## Domain model
- Atoms and ions are canonical XYZ entities; chemistry coordinates are in picometres (pm).
- Bonds and ionic-neighbour contacts are semantic graph relations, not gravity edges.
- Teaching molecule geometries include H2O, CH4, CO2, NH3, H2, O2 and N2; a finite 3×3×3 NaCl lattice excerpt is included.
- Formula parsing supports nested groups. Reaction checks compare element counts without mutating formula subscripts.
- The existing `matrixgame.world-snapshot/0.5.0` interchange contract is preserved.

## Browser client
The standalone browser client adds a Chemistry Lab mode, object inspector, editable XYZ coordinates, atom-balance checks, JSON export and a chapter-based German speech reader for the 15 complete chapters supplied in the source transcript.

## Java core
`java/src/matrixgame/infinitycanvas/chemistry/ChemistryTeachingWorld.java` is a renderer-independent Java teaching model. Build and run its self-test with `java/build-chemistry-selftest.bat` on Windows with a JDK/JAR toolchain.

## Scientific boundaries
Molecular coordinates are schematic teaching geometries, not quantum-chemically optimized structures. The optional Coulomb routine is an ideal point-charge estimate in vacuum, not a bond-energy or molecular-dynamics model. The NaCl lattice is a finite visualization excerpt, not a periodic crystal solver. The chemistry Swing GUI and Matrix Core Agent-policy adapter are not yet implemented.

The default view remains a flat 2D orthographic Infinity Canvas; no perspective/orbit camera is introduced.