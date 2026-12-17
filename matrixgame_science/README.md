# Matrixgame Science Library

**Version:** 0.3.0  
**Status:** Experimental MVP — model primitives, not a unified theory.

A small dependency-free Python package that turns selected Matrixgame formulae into documented, testable functions.

## Learning and modeling layers

1. **Language, logic and provenance:** preserve concepts, symbolic expressions, assumptions, sources and evidence labels.
2. **Mathematics:** probability, Shannon information entropy, stable softmax and SI dimensional algebra.
3. **Physics:** Newtonian point-source gravity, kinematics, plus a bounded D-dimensional inverse-power model and 4D visualization helpers.
4. **Chemistry:** Michaelis–Menten kinetics, Arrhenius temperature dependence, reaction enthalpy, neutral formula parsing and exact stoichiometric balancing.
5. **Atomic/nuclear structure:** charge-aware electron counts, subshell capacities and a traditional nuclear magic-number lookup.
6. **Biology, cognition and decisions:** small abstract model primitives and Pareto-frontier analysis.

These are reusable model components, not a unified physical theory. Model composition needs explicit interfaces, units, assumptions and provenance.

## Chemistry stoichiometry

The `matrixgame_science.stoichiometry` module parses neutral formulae with nested round parentheses and balances supplied equations with exact rational linear algebra. It reports atom-count residuals and rejects ambiguous or unsupported notation rather than guessing. It does not predict products, feasibility, kinetics, equilibrium, or safety. See [the Chemistry Lab guide](../docs/CHEMISTRY_STOICHIOMETRY_ENGINE_2026-12-17.md).

## Run

Python 3.10+; runtime package has no third-party dependencies.

~~~bash
python -m pip install -e .
python -m pytest
python examples/cross_layer_demo.py
python examples/science_bridge_demo.py
python examples/stoichiometry_demo.py
~~~

## Boundaries

- Newtonian gravity assumes classical mechanics and its stated domain.
- D-dimensional inverse-power fields are Gauss-law-inspired mathematical models, not evidence for extra dimensions.
- 4D rotations/projection are geometry and visualization helpers.
- The weak-field clock-rate helper is first-order only, not a full GR solver.
- Subshell capacities are quantum-state counts; neutral atoms add one electron per increase in atomic number.
- Nuclear magic numbers refer to proton or neutron counts, not arbitrary divisibility of mass number.
- Arrhenius and enthalpy helpers do not infer reaction mechanisms or guarantee a reaction rate.
- Stoichiometric balancing enforces atom conservation for supplied species; it does not predict products, feasibility, kinetics, equilibrium, molecular geometry, or safety.
- Evidence levels are attached to sources/claims; code execution alone is not empirical validation.

Every formula should include symbolic form, variable definitions, units, assumptions, source, tests, and evidence/implementation status.
