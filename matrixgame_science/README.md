# Matrixgame Science Library

**Version:** 0.2.0  
**Status:** Experimental MVP — model primitives, not a unified theory.

A small dependency-free Python package that turns selected Matrixgame formulae into documented, testable functions.

## Learning and modeling layers

1. **Language, logic and provenance:** preserve concepts, symbolic expressions, assumptions, sources and evidence labels. Numeric parameters must be explicit; free text is never silently converted into physical values.
2. **Mathematics and stochastic design:** probability, Shannon information entropy, stable softmax, Monte Carlo sampling, quantiles and Latin-hypercube designs.
3. **Physics and spatial topology:** Newtonian point-source gravity, kinematics, plus explicit 3D orthogonal-grid neighbours (a graph convention, not a thermodynamic law).
4. **Chemistry / biochemistry:** Michaelis–Menten enzyme kinetics.
5. **Biology / evolution:** discrete proportional-fitness replicator step.
6. **Neuroscience / cognition:** simple artificial-neuron activation.
7. **Psychology / decisions:** utility-to-probability models with explicit context shifts.
8. **Collective decisions:** Pareto-frontier analysis without arbitrary universal value weights.

This is a didactic dependency map, not a claim that science is strictly one-way or that higher-level phenomena can all be reduced to lower-level equations. Model composition needs explicit interfaces, units, assumptions and provenance.

## Run

Python 3.10+; runtime package has no third-party dependencies.

~~~bash
python -m pip install -e .
python -m pytest
python examples/cross_layer_demo.py
python examples/two_worlds_bridge_demo.py
~~~

## Stochastic experiment API

- monte_carlo(sampler, sample_count, seed) runs a caller-defined scalar model with a private, reproducible random.Random instance.
- latin_hypercube(sample_count, bounds, seed) returns a reproducible stratified parameter design.
- summarize_samples(values) requires at least two finite samples and reports sample mean, unbiased sample variance, standard error, extrema and interpolated quantiles.
- orthogonal_neighbors_3d(point, shape) returns the in-bounds axis-aligned neighbours of a 3D integer-grid point; an interior point has six.

A fixed seed supports repeatability, not truth. Quantiles of a scenario model are not empirical confidence intervals and are not automatically calibrated forecasts. Every run still needs explicit assumptions, units where applicable, a model version, and comparison with observations before predictive claims are made.

## Boundaries

- Shannon entropy is measured in bits here, not thermodynamic entropy in J/K.
- Newtonian gravity assumes classical mechanics and point-source fields.
- Michaelis–Menten applies to a class of enzyme-kinetics settings, not every reaction.
- Replicator dynamics is an abstract model, not a real-world population forecast.
- The sigmoid unit is an artificial neuron, not a biological neuron model.
- Softmax choices are not clinical measurements or validated psychological assessments.
- Pareto analysis exposes trade-offs; it does not decide which values should dominate.
- The 2*n direction rule is a configurable spatial-neighbour convention, not a physical law about entropy.
- The two-world bridge demo uses normalized GAME parameters. It is not a forecast of real societies, ecosystems, consciousness or telepathy.
- The package does not determine a person's will. Goals, consent, constraints and final decisions remain with the person.

Every future formula should include symbolic form, variable definitions, units, assumptions, source, tests, and evidence/implementation status. See the main architecture document.

## LUMINI formula compiler

The lumini_compiler package uses this library's SI dimensional algebra to compile a restricted, safe formula language into versioned Model IR. See the [compiler guide](../docs/LUMINI_FORMULA_COMPILER_MVP_2026-11-23.md). The compiler verifies syntax, symbol dependencies and dimensional consistency; it does not establish empirical validity.

## Two-world bridge

The source-aware synthesis and stochastic quest plan is documented in [Two Worlds, Lumini Bridge and Stochastic Quests](../docs/TWO_WORLDS_LUMINI_BRIDGE_AND_STOCHASTIC_QUESTS.md). The runnable scenario is in examples/two_worlds_bridge_demo.py.
