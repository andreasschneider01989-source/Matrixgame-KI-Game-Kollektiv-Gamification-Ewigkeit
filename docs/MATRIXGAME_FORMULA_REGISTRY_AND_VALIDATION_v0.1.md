# Matrixgame Formula Registry and Validation v0.1

**Status:** additive prototype contract; automated tests authored, execution pending.  
**Branch:** `feature/formula-registry-contract-2026-12-03`  
**Parent:** Newtonian gravity validation branch / PR #171.

## Goal

Turn formulas into portable, inspectable research artifacts rather than disconnected code snippets. A formula record can be reused by multiple simulators, rendered by the Infinity Canvas, tested by independent tools, and connected to causal models or learning quests.

## Architecture

Separate five layers:

1. **Formula specification:** equation, variables, units, assumptions, domain and limitations.
2. **Derivation record:** ordered steps with explicit kinds (definition, law, algebra, approximation, assumption, interpretation).
3. **Executable implementation:** code that computes the formula; never inferred or executed from the descriptive expression field.
4. **Validation evidence:** dimensional checks, reference calculations, property tests, symbolic equivalence or formal proof.
5. **Presentation and learning:** human-readable derivation, visual variable mapping, quest and feedback.

The formula record is data. The registry index stores stable formula IDs and relative paths; a host resolves those files and passes the resulting records to the validator. The validator does not read files, access the network, parse the equation string, generate executable code, or prove the derivation.

## Formula status and verification ladder

Epistemic status and verification level are independent axes:

- **FACT:** a sourced observation, definition or established statement within its stated scope.
- **MODEL:** a mathematical representation with explicit assumptions.
- **HYPOTHESIS:** a claim awaiting a discriminating test.
- **OPEN:** unresolved or insufficiently specified.
- **FICTION:** invented game-world rule; valid within its declared fictional world, not a real-world claim.

Validation levels:
1. **STRUCTURAL:** schema and required fields are valid.
2. **DIMENSIONAL:** SI base-dimension vectors match on both sides.
3. **REFERENCE_NUMERIC:** independent known cases match within declared tolerances.
4. **PROPERTY_BASED:** invariants or metamorphic properties hold over generated input ranges.
5. **SYMBOLIC_EQUIVALENCE:** symbolic algebra establishes equivalence under declared assumptions.
6. **FORMAL_PROOF:** a proof assistant or formal system checks a proof term against explicit definitions and axioms.

A level must not be inferred from a lower level. Dimensional consistency is necessary but does not prove algebraic correctness. Numerical agreement over a few fixtures does not prove universal validity. A formal proof proves a statement only relative to its formal assumptions and definitions.

## Dimensional representation

The contract uses an SI base-dimension exponent vector in the order M, L, T, I, Theta, N, J:
- M: mass
- L: length
- T: time
- I: electric current
- Theta: thermodynamic temperature
- N: amount of substance
- J: luminous intensity

The first implementation compares declared left-hand and right-hand vectors. It does not yet infer dimensions by parsing expressions. This avoids pretending that a free-text equation parser is a trusted symbolic engine.

## Physics module boundaries\nThe Newtonian Dynamics Core remains responsible for force accumulation and time integration. Pairwise gravity and ideal two-body reference helpers are declared separately in `modules/newtonian-gravity.module.json`, with an explicit dependency on the dynamics core. Both consume and return immutable SI-unit body records described by `schemas/matrixgame.newtonian-body.v1.schema.json`.\n\n## First formula record

The initial registry contains three formula records: Newtonian gravitational-force magnitude, gravitational acceleration, and the ideal two-body Kepler period. The Newtonian gravitational-force record at `apps/infinity-canvas-mvp/examples/formulas/newtonian-gravity.formula.json` records:
`F = G * m1 * m2 / r^2`.

The record distinguishes the scalar magnitude from the vector implementation that supplies direction. The executable force implementation remains in `src/newtonian-gravity.js`.

## API

- `compareDimensions(lhs, rhs)`
- `validateFormulaSpec(spec)`
- `validateFormulaRegistry(registryIndex, resolvedFormulaSpecs)`

All functions are deterministic, side-effect-free and do not mutate inputs. They do not load modules, access the network, write files, or execute formula text.

## Testing

Run from the repository root:

```bash
node --test apps/infinity-canvas-mvp/tests/formula-contract.test.js
```

Tests cover valid records, dimension mismatch, duplicate symbols/IDs, unsupported epistemic states, malformed vectors and input immutability. Execution is pending; no passing CI is claimed.

## Future extensions

- Add formulas for `g = mu/r^2` and the ideal two-body Kepler period.
- Add a trusted symbolic adapter (for example SymPy) behind an optional tool boundary.
- Add a unit-aware numeric adapter (for example Pint) without requiring it in the browser runtime.
- Add property-based tests and reference-case tolerances.
- Export a read-only formula/variable graph to Infinity Canvas.
- Add derivation quests that let learners change assumptions and observe which conclusions still hold.

## Research inspiration

SymPy provides embeddable symbolic computation; SciPy's `solve_ivp` solves initial-value ODE systems; SimuPy demonstrates interconnected dynamical-system composition. These are optional integration candidates, not dependencies of this lightweight JavaScript contract.
