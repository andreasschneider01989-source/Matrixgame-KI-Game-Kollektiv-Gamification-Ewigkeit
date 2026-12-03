# Matrixgame Safe Math Expression Engine v0.1

**Status:** additive prototype; CI validation pending.  
**Module:** `org.matrixgame.research.safe-expression-engine`  
**Dependency:** Formula Contract v0.1.

## Purpose

Convert a deliberately restricted mathematical expression language into a portable JSON-compatible abstract syntax tree (AST). The AST can be inspected, stored, mapped to physical dimensions, evaluated numerically and later connected to causal graphs or Infinity Canvas views. The module is reusable across physics, ecology, economy, agent simulations and fictional research worlds.

## Supported grammar

Numeric literals; variable identifiers; parentheses; unary plus/minus; binary addition, subtraction, multiplication, division and exponentiation; and one top-level equality. Function calls, strings, arrays, object/property access, assignments, imports, JavaScript expressions and arbitrary code are rejected.

Functions such as `sqrt`, `sin` and `cos` are deferred until typed signatures and explicit dimension rules exist.

## Public API

- `parseMathExpression(source, limits?)` creates a JSON-compatible AST.
- `inferExpressionDimensions(ast, symbolDimensions)` derives SI base-dimension exponent vectors.
- `evaluateMathAst(ast, scope, limits?)` evaluates only allowlisted AST node types.

No JavaScript `eval`, `new Function`, generated source code, filesystem or network access is used.

## Dimensional rules

- Numeric literals are dimensionless.
- Addition and subtraction require matching dimensions.
- Multiplication adds exponent vectors; division subtracts them.
- Exponents must be dimensionless constant integers.
- Equation sides must have matching dimensions.

Fractional powers need rational exponents and a versioned dimension representation before they can be supported without losing information.

## Safety limits

Defaults: 512 source characters, 128 AST nodes and nesting depth 32. Evaluation has independent node and depth budgets. Numeric inputs and outputs must be finite; division by zero is rejected. The evaluator accepts only known AST node types and reads values from a caller-supplied scope.

This is a small allowlisted language, not a general-purpose sandbox. Every future grammar extension must add type/dimension rules, resource limits and negative tests together.

## Security research

Math.js demonstrates the value of expression trees and documents risks from user-supplied expressions, expensive calculations and parser vulnerabilities. A high-severity advisory published in April 2026 affected versions before 15.2.0. Matrixgame does not depend on Math.js; this prototype uses a small hand-written parser. Any future adapter must pin patched versions, disable unnecessary parser capabilities, set resource limits and be independently reviewed.

References: [Math.js security documentation](https://mathjs.org/docs/expressions/security.html), [GHSA-29qv-4j9f-fjw5](https://github.com/josdejong/mathjs/security/advisories/GHSA-29qv-4j9f-fjw5).

## Validation

Tests cover grammar acceptance/rejection, AST serialization, dimensional inference, numeric evaluation, equation residuals, resource limits, division by zero, non-finite results and malformed ASTs. CI must pass before this module is described as validated. Parser tests do not prove physical models or empirical claims.

## Reuse pattern

1. A domain module declares variables and SI dimensions.
2. The expression engine parses a formula into an AST.
3. The dimensional engine infers and compares dimensions.
4. A simulation adapter evaluates the AST with a controlled numeric scope.
5. A causal adapter connects variables to time-stamped state transitions.
6. The Infinity Canvas renders variables, formula nodes and dependencies.

The parser knows mathematics, not domain meaning. Domain modules own assumptions, interpretation, constraints and learning quests.
