# Physics quests: dimension, inverse-square falloff, and mass hypotheses

Keep the status of each statement visible: **derived under assumptions**, **implemented baseline**, **open hypothesis**, or **empirically tested**. Passing Java or Lean checks verifies the stated mathematics or code. It does not by itself establish that the assumptions describe nature.

## Quest 1 — compare radial falloff across dimensions

For a radial, spherically symmetric field with conserved flux through concentric hyperspheres in Euclidean dimension `d`, the area of a radius-`r` surface scales as `r^(d-1)`. Therefore the flux density scales as `I(r) ∝ r^(1-d)`. At `d=3`, doubling distance gives a ratio of `1/4`, the inverse-square baseline. At `d=2` and `d=4`, the same conditional calculation gives `1/2` and `1/8`.

`matrixgame.physics.GravityLawBaseline` computes these dimensionless ratios. Its checks establish the implementation against the formula. They do not measure spacetime dimension or validate a force law in the real world. The assumptions and result are described in [Wolfram MathWorld's inverse-square law](https://mathworld.wolfram.com/InverseSquareLaw.html) and the [OpenStax Gauss's law chapter](https://openstax.org/books/university-physics-volume-2/pages/6-3-applying-gausss-law).

**Next experimental step:** specify the Java Gravity Simulator's exact field law, boundary conditions, units, and source geometry; compare its output at multiple radii and, if it supports them, across 2D/3D/4D test geometries. Keep numerical discretization error separate from the theoretical prediction. A good test should recover the expected slope from generated data and then report the error under coarser grids and near-boundary conditions.

## Quest 2 — keep cube counts separate from physics

Splitting each axis of a cube into two equal parts gives `2^3 = 8` cells; splitting each axis into three gives `3^3 = 27`. The Java helper checks these counts. They are combinatorial identities. A physical connection needs a model that derives a measurable quantity from the cell construction and makes a prediction distinct from a baseline.

## Quest 3 — define the one-sixth electron-mass proposal

The proposal stays **OPEN** until its exact equation names the quantity being divided, the units, assumptions, and an independent observable. If it predicts the electron mass, compare that prediction with the NIST [2022 CODATA electron-mass value](https://physics.nist.gov/cgi-bin/cuu/Value?me%7Csearch_for=mass+of+electron): `9.1093837139(28) × 10^-31 kg`. A numerical fraction or a match in rounded digits is not evidence without a derivation and a test that could fail.

Aron's [Geodesic Observer](https://gitlab.hefdi.de/aron.spang_stud.tu-darmstadt.de/geodesic_observer) can be linked as a separate formalization. Lean establishes theorems from the project's definitions and axioms; independent physical interpretation and empirical validation remain separate research tasks.
