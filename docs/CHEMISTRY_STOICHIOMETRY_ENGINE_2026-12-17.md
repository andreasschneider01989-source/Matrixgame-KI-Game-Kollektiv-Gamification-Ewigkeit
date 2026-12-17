# Chemistry Lab — Formula Parser and Exact Stoichiometry Engine

**Module:** \`matrixgame_science.stoichiometry\`  
**Version:** 0.1.0  
**Date:** 17 December 2026  
**Implementation status:** PROTOTYPE; automated tests and example included  
**Scientific status:** MODEL / educational calculation

## Purpose

This module provides the first executable chemistry-learning slice for Matrixgame. It parses simple neutral chemical formulae and balances a supplied reaction by enforcing conservation of each element's atom count.

It is deliberately a calculator for a reaction whose species have already been supplied. It does **not** discover reaction products, predict reaction feasibility, estimate reaction rates, determine equilibrium, infer reaction mechanisms, or assess laboratory safety.

## Algorithm

### 1. Formula parser

A recursive-descent parser converts a formula into a map from element symbols to positive integer atom counts.

Supported examples:

- \`H2O\` → H:2, O:1
- \`Al2(SO4)3\` → Al:2, S:3, O:12
- \`Mg(OH)2\` → Mg:1, O:2, H:2
- Nested round parentheses, such as \`Ca3(PO4)2\`

The parser's 118 element symbols are a syntax vocabulary only. This is not a property dataset for all elements.

### 2. Exact reaction balancing

For the selected reactants and products, the engine creates a stoichiometric matrix \(A\). Each row represents one element; each column represents one chemical species. Reactant columns are negative and product columns positive.

It seeks a coefficient vector \(c\) satisfying:

\[
A c = 0
\]

The matrix is reduced using exact rational arithmetic (\`fractions.Fraction\`), not floating-point approximations. The resulting rational null-space vector is scaled to the smallest positive integer coefficients using least common multiples and greatest common divisors.

If the listed species permit no strictly positive balance, or the null space is multidimensional and therefore ambiguous for this MVP, the engine rejects the request rather than guessing.

### 3. Reproducibility and diagnostics

The returned immutable \`BalancedReaction\` contains:
- original reactant and product formulae;
- positive integer coefficients;
- a formatted equation;
- atom totals on both sides;
- per-element conservation residuals, which must all be zero.

## Current grammar and boundaries

Supported: neutral formulae, element symbols H–Og, integer subscripts, and round parentheses (including nesting). Equations use \`->\` or \`→\`, with species separated by plus signs.

Not yet supported and intentionally rejected:
- ionic charges and half-reaction / electron notation;
- isotope-prefix notation;
- hydrate separators and dot adducts;
- square brackets and coordination-complex notation;
- variable oxidation states, molecular structure, stereochemistry, or structural isomers.

A chemical formula specifies composition, not molecular geometry. For example, formula parsing alone cannot distinguish structural isomers. Bond type, three-dimensional geometry, and molecular polarity require separate models.

## Relationship to existing Matrixgame modules

This module extends the existing \`matrixgame_science\` package and is designed to compose with:
- \`atomic_structure.py\` for electron-count and subshell helpers;
- \`reaction_thermodynamics.py\` for Arrhenius and reaction-enthalpy calculations;
- \`chemistry.py\` for a Michaelis–Menten enzyme-kinetics primitive;
- \`units.py\` for SI dimensional algebra;
- LUMINI and the evidence-aware knowledge-node model for future sourced chemical properties and reproducible model records.

These are separate layers. Atom balancing does not imply a reaction is exothermic, kinetically accessible, spontaneous, or enzyme-catalysed.

## Learning quest: Atom Conservation I

**Objective:** balance four supplied neutral reactions and explain why each element must have the same total atom count on both sides.

1. Parse the formulae and inspect the element counts.
2. Balance water formation: \`H2 + O2 -> H2O\`.
3. Balance iron(III) oxide formation: \`Fe + O2 -> Fe2O3\`.
4. Balance ammonia synthesis: \`N2 + H2 -> NH3\`.
5. Balance ethane combustion: \`C2H6 + O2 -> CO2 + H2O\`.
6. Inspect the conservation residuals and confirm that every value is zero.

**Success artifact:** the formatted equations plus their atom-count residuals. The quest is optional; no streak, penalty, or reward is attached to speed or repeated use.

## Local validation

From the repository root:

\`\`\`bash
python -m pytest -q
python examples/stoichiometry_demo.py
\`\`\`

The focused tests cover formula parsing, nested groups, all 118 symbols as parser vocabulary, exact coefficients for four reactions, conservation residuals, invalid notation, ambiguous systems, and impossible species lists.

Software tests verify the implementation under these cases. They do not constitute experimental validation of chemistry or a safety assessment.

## Next stages

1. Extend the curated element reference dataset to all 118 elements with source provenance and property-specific conditions/uncertainties. Do not treat unknown or inapplicable values as zero.
2. Add explicit charge and isotope representations, then a charge-and-mass-conserving redox balancer.
3. Build molecule and bond models that distinguish composition, connectivity, geometry, and polarity.
4. Add material and recipe graphs. A resource-planning search can then discover a feasible production path to a target compound, given declared recipes and available inputs.
5. Connect read-only inspection to a 2D/3D editor or Infinity Canvas snapshot.

## Safety boundary

This is a desktop/code learning tool. It does not instruct users to perform chemical reactions. In particular, reactive alkali metals, halogens, mercury compounds, strong oxidizers, and other hazardous substances must never be treated as casual crafting ingredients or hands-on experiments.
