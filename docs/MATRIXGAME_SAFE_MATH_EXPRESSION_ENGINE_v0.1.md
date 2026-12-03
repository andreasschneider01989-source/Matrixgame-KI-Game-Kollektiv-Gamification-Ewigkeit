# Matrixgame Safe Math Expression Engine v0.1

**Status:** additive prototype; CI validation pending.  
**Module:** `org.matrixgame.research.safe-expression-engine`  
**Depends on:** Formula Contract v0.1.

## Purpose

Convert a deliberately restricted mathematical expression language into a portable JSON-compatible abstract syntax tree (AST). The AST can be inspected, stored, mapped to dimensions, evaluated numerically and later connected to causal graphs or Infinity Canvas views.

This module is independent of any particular game. Physics, ecology, economy, agent simulations and fictional research worlds can reuse the same parser and AST contract.

## Supported grammar

- Numeric literals, including decimal and scientific notation.
- Variable identifiers: `[A-Za-z_][A-Za-z0-9_]*`.
- Parentheses.
- Unary plus and minus.
- Binary addition, subtraction, multiplication, division and exponentiation.
- One top-level equality for equation checks.

Not supported: function calls, strings, arrays, object/property access, assignments, imports, JavaScript expressions or arbitrary code. Functions such as `sqrt`, `sin` and `cos` are intentionally deferred until they have typed signatures and explicit dimension rules.

## Public API

- `parseMathExpression(source, limits?)` returns a JSON-compatible AST.
- `inferExpressionDimensions(ast, symbolDimensions)` derives SI base-dimension exponent vectors.
- `evaluateMathAst(ast, scope, limits?)` evaluates only the supported AST node types.

No JavaScript `eval`, `new Function`, generated source code, filesystem or network access is used.

## Dimensional rules

- A numeric literal is dimensionless.
- Addition and subtraction require equal dimension vectors.
- Multiplication adds exponent vectors.
- Division subtracts exponent vectors.
- An exponent must be dimensionless and a constant integer for dimensional inference.
- An equation is dimensionally valid only when both sides have equal dimensions.

This initial implementation deliberately restricts powers to integer constants. Fractional powers and roots need rational exponents and a versioned dimension representation before they can be supported without losing information.

## Safety and resource limits

Default parser limits: 512 source characters, 128 AST nodes and nesting depth 32. Evaluation has independent node and depth budgets. Numeric inputs and outputs must be finite; division by zero is rejected. The AST evaluator accepts only known node types and reads variables from a caller-supplied scope.

This is a small allowlisted language, not a general-purpose sandbox. Any future extension must add grammar, type/dimension rules, limits and negative tests together.

## Security research note

Math.js demonstrates the value of expression trees and also documents risks from user-supplied expressions, expensive calculations and parser vulnerabilities. A high-severity Math.js advisory published in April 2026 affected versions before 15.2.0. Matrixgame does not depend on Math.js; the current parser is intentionally small and hand-written. Any future adapter must pin patched versions, disable unnecessary parser capabilities, set resource limits and be independently reviewed. See the [Math.js security documentation](https://mathjs.org/docs/expressions/security.html) and [GHSA-29qv-4j9f-fjw5](https://github.com/josdejong/mathjs/security/advisories/GHSA-29qv-4j9f-fjw5).

## Validation plan

- Parser grammar positive and negative tests.
- AST JSON serialization.
- Dimensional inference against Newtonian force and velocity examples.
- Numeric evaluation and equation residual checks.
- Resource limit, division-by-zero and non-finite result tests.
- Full Infinity Canvas Node test suite in GitHub Actions.

A successful parser test does not prove a physical model. Formula correctness, dimensional consistency, numeric reference validation and empirical validity remain separate claims.

## Reuse pattern

1. A domain module declares variables and their SI dimensions.
2. The expression engine parses a formula into an AST.
3. The dimensional engine infers and compares dimensions.
4. A simulation adapter evaluates the AST with a controlled numeric scope.
5. A causal adapter connects input/output variables to time-stamped state transitions.
6. The Infinity Canvas renders variables, formula nodes and dependencies.

The parser knows mathematics, not domain meaning. Domain modules own assumptions, interpretation, constraints and learning quests.
