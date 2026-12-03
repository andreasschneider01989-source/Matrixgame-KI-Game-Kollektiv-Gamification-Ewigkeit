import test from "node:test";
import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import {
  evaluateMathAst,
  inferExpressionDimensions,
  parseMathExpression
} from "../src/math-expression.js";

const dimensions = {
  F: { M: 1, L: 1, T: -2, I: 0, Theta: 0, N: 0, J: 0 },
  G: { M: -1, L: 3, T: -2, I: 0, Theta: 0, N: 0, J: 0 },
  m1: { M: 1, L: 0, T: 0, I: 0, Theta: 0, N: 0, J: 0 },
  m2: { M: 1, L: 0, T: 0, I: 0, Theta: 0, N: 0, J: 0 },
  r: { M: 0, L: 1, T: 0, I: 0, Theta: 0, N: 0, J: 0 },
  v: { M: 0, L: 1, T: -1, I: 0, Theta: 0, N: 0, J: 0 },
  t: { M: 0, L: 0, T: 1, I: 0, Theta: 0, N: 0, J: 0 }
};

function parse(source) {
  const result = parseMathExpression(source);
  assert.equal(result.valid, true, result.errors.join("; "));
  return result.ast;
}

test("parses a Newtonian force equation into a JSON-compatible AST", () => {
  const ast = parse("F = G * m1 * m2 / r^2");
  assert.equal(ast.type, "equation");
  assert.equal(ast.left.name, "F");
  assert.equal(ast.right.type, "binary");
  assert.doesNotThrow(() => JSON.stringify(ast));
});

test("infers matching SI dimensions for the Newtonian force equation", () => {
  const result = inferExpressionDimensions(parse("F = G * m1 * m2 / r^2"), dimensions);
  assert.equal(result.valid, true, result.errors.join("; "));
  assert.deepEqual(result.dimension, dimensions.F);
});

test("rejects addition and equation sides with incompatible physical dimensions", () => {
  const result = inferExpressionDimensions(parse("r + t"), dimensions);
  assert.equal(result.valid, false);
  assert.ok(result.errors.some(error => error.includes("matching dimensions")));
  const equation = inferExpressionDimensions(parse("r = t"), dimensions);
  assert.equal(equation.valid, false);
  assert.ok(equation.errors.some(error => error.includes("incompatible dimensions")));
});

test("derives dimensions through multiplication, division and integer powers", () => {
  const result = inferExpressionDimensions(parse("r / t"), dimensions);
  assert.equal(result.valid, true);
  assert.deepEqual(result.dimension, dimensions.v);
});

test("rejects unknown symbols and non-integer dimensional exponents", () => {
  assert.equal(inferExpressionDimensions(parse("unknown + 1"), dimensions).valid, false);
  assert.equal(inferExpressionDimensions(parse("r ^ 0.5"), dimensions).valid, false);
});

test("dimension inference enforces resource limits and does not invoke getters", () => {
  const deepAst = { type: "number", value: 1 };
  let nested = deepAst;
  for (let index = 0; index < 40; index += 1) nested = { type: "unary", operator: "-", argument: nested };
  assert.equal(inferExpressionDimensions(nested, {}, { maxDepth: 8 }).valid, false);
  let getterCalled = false;
  const symbols = Object.defineProperty({}, "r", { get() { getterCalled = true; return dimensions.r; } });
  assert.equal(inferExpressionDimensions(parse("r"), symbols).valid, false);
  assert.equal(getterCalled, false);
});

test("evaluates numeric expressions without JavaScript eval", () => {
  const ast = parse("G * m1 * m2 / r^2");
  const result = evaluateMathAst(ast, { G: 1, m1: 2, m2: 3, r: 2 });
  assert.equal(result.valid, true);
  assert.equal(result.value, 1.5);
});

test("evaluates equation nodes and reports numeric residual", () => {
  const result = evaluateMathAst(parse("2 + 3 = 5"));
  assert.equal(result.valid, true);
  assert.deepEqual(result.value, { left: 5, right: 5, residual: 0, matches: true });
  const floating = evaluateMathAst(parse("0.1 + 0.2 = 0.3"));
  assert.equal(floating.value.matches, true);
});

test("rejects JavaScript, function calls, assignments and property access", () => {
  for (const source of ["process.exit()", "x := 2", "x.constructor", "2; 3", "Math.sqrt(4)"]) {
    assert.equal(parseMathExpression(source).valid, false, source);
  }
});

test("enforces source, node and nesting limits", () => {
  assert.equal(parseMathExpression("1 + 2", { maxLength: 2 }).valid, false);
  assert.equal(parseMathExpression("1 + 2 + 3", { maxNodes: 2 }).valid, false);
  assert.equal(parseMathExpression("((((1))))", { maxDepth: 2 }).valid, false);
});

test("rejects division by zero and non-finite results", () => {
  const zero = evaluateMathAst(parse("1 / 0"));
  assert.equal(zero.valid, false);
  const overflow = evaluateMathAst(parse("999999999999999999999999 ^ 999999999999999999999999"));
  assert.equal(overflow.valid, false);
});

test("evaluation rejects malformed AST nodes, missing values and getter-backed scopes", () => {
  assert.equal(evaluateMathAst({ type: "call", name: "evil", args: [] }).valid, false);
  assert.equal(evaluateMathAst(parse("x + 1"), {}).valid, false);
  assert.equal(evaluateMathAst(parse("globalThis"), {}).valid, false);
  let getterCalled = false;
  const scope = Object.defineProperty({}, "x", { get() { getterCalled = true; return 3; } });
  assert.equal(evaluateMathAst(parse("x + 1"), scope).valid, false);
  assert.equal(getterCalled, false);
});

test("expression AST schema is valid JSON and declares the supported node union", () => {
  const schema = JSON.parse(readFileSync(new URL("../../../schemas/matrixgame.expression-ast.v1.schema.json", import.meta.url), "utf8"));
  assert.equal(schema.title, "Matrixgame Safe Math Expression AST v1");
  assert.equal(schema.oneOf.length, 5);
});
