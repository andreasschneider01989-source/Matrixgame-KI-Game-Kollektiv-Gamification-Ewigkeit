import { compareDimensions } from "./formula-contract.js";

const DIMENSION_KEYS = ["M", "L", "T", "I", "Theta", "N", "J"];
const DEFAULT_LIMITS = Object.freeze({ maxLength: 512, maxNodes: 128, maxDepth: 32 });

function fail(message) {
  const error = new Error(message);
  error.name = "ExpressionError";
  throw error;
}

function isRecord(value) {
  return value !== null && typeof value === "object" && !Array.isArray(value);
}

function isDimension(value) {
  if (!isRecord(value) || !Object.keys(value).every(key => DIMENSION_KEYS.includes(key))) return false;
  return DIMENSION_KEYS.every(key => {
    const descriptor = Object.getOwnPropertyDescriptor(value, key);
    return descriptor && Object.hasOwn(descriptor, "value") && Number.isInteger(descriptor.value);
  });
}

function dimension(values = {}) {
  return Object.fromEntries(DIMENSION_KEYS.map(key => [key, values[key] ?? 0]));
}

function addDimensions(a, b, sign = 1) {
  return dimension(Object.fromEntries(DIMENSION_KEYS.map(key => [key, a[key] + sign * b[key]])));
}

/**
 * Parse a deliberately small arithmetic language into plain JSON-compatible AST data.
 * Supported: numbers, identifiers, parentheses, unary +/- and + - * / ^.
 * A single top-level equality is supported for formula checks. No calls, assignments,
 * property access, arrays, strings, JavaScript syntax, or arbitrary functions are accepted.
 */
export function parseMathExpression(source, limits = {}) {
  const config = { ...DEFAULT_LIMITS, ...limits };
  if (typeof source !== "string") return { valid: false, ast: null, errors: ["Expression must be a string."] };
  if (!Number.isInteger(config.maxLength) || !Number.isInteger(config.maxNodes) || !Number.isInteger(config.maxDepth)
      || config.maxLength < 1 || config.maxNodes < 1 || config.maxDepth < 1) {
    return { valid: false, ast: null, errors: ["Parser limits must be positive integers."] };
  }
  if (source.length > config.maxLength) return { valid: false, ast: null, errors: ["Expression exceeds maxLength."] };

  const tokens = [];
  let index = 0;
  while (index < source.length) {
    const rest = source.slice(index);
    const whitespace = /^\s+/.exec(rest);
    if (whitespace) { index += whitespace[0].length; continue; }
    const number = /^(?:\d+(?:\.\d*)?|\.\d+)(?:[eE][+-]?\d+)?/.exec(rest);
    if (number) {
      const value = Number(number[0]);
      if (!Number.isFinite(value)) return { valid: false, ast: null, errors: ["Numeric literal must be finite."] };
      tokens.push({ type: "number", value });
      index += number[0].length;
      continue;
    }
    const identifier = /^[A-Za-z_][A-Za-z0-9_]*/.exec(rest);
    if (identifier) {
      tokens.push({ type: "identifier", value: identifier[0] });
      index += identifier[0].length;
      continue;
    }
    const operator = /^[+\-*\/^()=]/.exec(rest);
    if (operator) {
      tokens.push({ type: operator[0], value: operator[0] });
      index += 1;
      continue;
    }
    return { valid: false, ast: null, errors: ["Unsupported character at offset " + index + "."] };
  }
  tokens.push({ type: "eof", value: "" });

  let cursor = 0;
  let nodeCount = 0;
  const peek = () => tokens[cursor];
  const consume = type => {
    if (peek().type !== type) fail("Expected " + type + " but found " + (peek().value || "end of input") + ".");
    return tokens[cursor++];
  };
  const make = (type, fields, depth) => {
    nodeCount += 1;
    if (nodeCount > config.maxNodes) fail("Expression exceeds maxNodes.");
    if (depth > config.maxDepth) fail("Expression exceeds maxDepth.");
    return { type, ...fields };
  };

  function parsePrimary(depth) {
    const token = peek();
    if (token.type === "number") {
      cursor += 1;
      return make("number", { value: token.value }, depth);
    }
    if (token.type === "identifier") {
      cursor += 1;
      return make("symbol", { name: token.value }, depth);
    }
    if (token.type === "(") {
      cursor += 1;
      const value = parseAdditive(depth + 1);
      consume(")");
      return value;
    }
    fail("Expected a number, variable, or parenthesized expression.");
  }

  function parsePower(depth) {
    let left = parsePrimary(depth + 1);
    if (peek().type === "^") {
      cursor += 1;
      const right = parseUnary(depth + 1);
      left = make("binary", { operator: "^", left, right }, depth);
    }
    return left;
  }

  function parseUnary(depth) {
    if (peek().type === "+" || peek().type === "-") {
      const operator = peek().type;
      cursor += 1;
      return make("unary", { operator, argument: parseUnary(depth + 1) }, depth);
    }
    return parsePower(depth);
  }

  function parseMultiplicative(depth) {
    let left = parseUnary(depth + 1);
    while (peek().type === "*" || peek().type === "/") {
      const operator = peek().type;
      cursor += 1;
      left = make("binary", { operator, left, right: parseUnary(depth + 1) }, depth);
    }
    return left;
  }

  function parseAdditive(depth) {
    let left = parseMultiplicative(depth + 1);
    while (peek().type === "+" || peek().type === "-") {
      const operator = peek().type;
      cursor += 1;
      left = make("binary", { operator, left, right: parseMultiplicative(depth + 1) }, depth);
    }
    return left;
  }

  try {
    let ast = parseAdditive(0);
    if (peek().type === "=") {
      cursor += 1;
      const right = parseAdditive(0);
      ast = make("equation", { left: ast, right }, 1);
    }
    if (peek().type !== "eof") fail("Unexpected token: " + peek().value + ".");
    return { valid: true, ast, errors: [], nodeCount };
  } catch (error) {
    return { valid: false, ast: null, errors: [error.message] };
  }
}

function lookupDimension(symbolDimensions, name) {
  if (symbolDimensions instanceof Map) return symbolDimensions.get(name);
  if (isRecord(symbolDimensions)) {
    const descriptor = Object.getOwnPropertyDescriptor(symbolDimensions, name);
    return descriptor && Object.hasOwn(descriptor, "value") ? descriptor.value : undefined;
  }
  return undefined;
}

function constantValue(ast) {
  if (!isRecord(ast)) return null;
  if (ast.type === "number" && Number.isFinite(ast.value)) return ast.value;
  if (ast.type === "unary" && (ast.operator === "+" || ast.operator === "-")) {
    const value = constantValue(ast.argument);
    return value === null ? null : ast.operator === "-" ? -value : value;
  }
  if (ast.type === "binary" && ["+", "-", "*", "/", "^"].includes(ast.operator)) {
    const left = constantValue(ast.left);
    const right = constantValue(ast.right);
    if (left === null || right === null) return null;
    if (ast.operator === "+") return left + right;
    if (ast.operator === "-") return left - right;
    if (ast.operator === "*") return left * right;
    if (ast.operator === "/") return right === 0 ? null : left / right;
    return left ** right;
  }
  return null;
}

/** Infer SI base dimensions without evaluating or executing expression text. */
export function inferExpressionDimensions(ast, symbolDimensions, limits = {}) {
  const errors = [];
  const maxNodes = limits.maxNodes ?? DEFAULT_LIMITS.maxNodes;
  const maxDepth = limits.maxDepth ?? DEFAULT_LIMITS.maxDepth;
  if (!Number.isInteger(maxNodes) || !Number.isInteger(maxDepth) || maxNodes < 1 || maxDepth < 1) {
    return { valid: false, dimension: null, errors: ["Inference limits must be positive integers."] };
  }
  let nodeCount = 0;
  const visit = (node, depth = 0) => {
    nodeCount += 1;
    if (nodeCount > maxNodes || depth > maxDepth) { errors.push("Inference resource limit exceeded."); return null; }
    if (!isRecord(node)) { errors.push("Malformed AST node."); return null; }
    if (node.type === "number") return Number.isFinite(node.value) ? dimension() : (errors.push("Invalid numeric AST node."), null);
    if (node.type === "symbol") {
      const value = lookupDimension(symbolDimensions, node.name);
      if (!isDimension(value)) { errors.push("Missing or invalid dimension for symbol: " + node.name); return null; }
      return dimension(value);
    }
    if (node.type === "unary" && ["+", "-"].includes(node.operator)) return visit(node.argument, depth + 1);
    if (node.type === "equation") {
      const lhs = visit(node.left, depth + 1);
      const rhs = visit(node.right, depth + 1);
      if (!lhs || !rhs) return null;
      const comparison = compareDimensions(lhs, rhs);
      if (!comparison.consistent) errors.push("Equation sides have incompatible dimensions.");
      return comparison.consistent ? lhs : null;
    }
    if (node.type === "binary" && ["+", "-", "*", "/", "^"].includes(node.operator)) {
      const left = visit(node.left, depth + 1);
      const right = visit(node.right, depth + 1);
      if (!left || !right) return null;
      if (node.operator === "+" || node.operator === "-") {
        const comparison = compareDimensions(left, right);
        if (!comparison.consistent) { errors.push("Addition and subtraction require matching dimensions."); return null; }
        return left;
      }
      if (node.operator === "*") return addDimensions(left, right);
      if (node.operator === "/") return addDimensions(left, right, -1);
      if (Object.values(right).some(value => value !== 0)) {
        errors.push("Exponent must be dimensionless.");
        return null;
      }
      const exponent = constantValue(node.right);
      if (!Number.isInteger(exponent)) {
        errors.push("Dimensional inference currently requires an integer constant exponent.");
        return null;
      }
      return dimension(Object.fromEntries(DIMENSION_KEYS.map(key => [key, left[key] * exponent])));
    }
    errors.push("Unsupported or malformed AST node type: " + String(node.type));
    return null;
  };
  const result = visit(ast);
  return { valid: errors.length === 0 && result !== null, dimension: result, errors, nodeCount };
}

function evaluateNode(node, scope, depth, budget) {
  budget.count += 1;
  if (budget.count > budget.maxNodes || depth > budget.maxDepth) fail("Evaluation resource limit exceeded.");
  if (!isRecord(node)) fail("Malformed AST node.");
  if (node.type === "number" && Number.isFinite(node.value)) return node.value;
  if (node.type === "symbol") {
    let value;
    if (scope instanceof Map) {
      value = scope.get(node.name);
    } else if (isRecord(scope)) {
      const descriptor = Object.getOwnPropertyDescriptor(scope, node.name);
      value = descriptor && Object.hasOwn(descriptor, "value") ? descriptor.value : undefined;
    }
    if (typeof value !== "number" || !Number.isFinite(value)) fail("Missing or non-finite numeric value for symbol: " + node.name);
    return value;
  }
  if (node.type === "unary" && ["+", "-"].includes(node.operator)) {
    const value = evaluateNode(node.argument, scope, depth + 1, budget);
    return node.operator === "-" ? -value : value;
  }
  if (node.type === "binary" && ["+", "-", "*", "/", "^"].includes(node.operator)) {
    const left = evaluateNode(node.left, scope, depth + 1, budget);
    const right = evaluateNode(node.right, scope, depth + 1, budget);
    let result;
    if (node.operator === "+") result = left + right;
    else if (node.operator === "-") result = left - right;
    else if (node.operator === "*") result = left * right;
    else if (node.operator === "/") {
      if (right === 0) fail("Division by zero.");
      result = left / right;
    } else result = left ** right;
    if (!Number.isFinite(result)) fail("Expression result is not finite.");
    return result;
  }
  if (node.type === "equation") {
    const left = evaluateNode(node.left, scope, depth + 1, budget);
    const right = evaluateNode(node.right, scope, depth + 1, budget);
    const residual = left - right;
    const tolerance = budget.tolerance;
    return { left, right, residual, matches: Math.abs(residual) <= tolerance * Math.max(1, Math.abs(left), Math.abs(right)) };
  }
  fail("Unsupported or malformed AST node type.");
}

/** Evaluate only validated AST node types; never evaluates JavaScript or generated code. */
export function evaluateMathAst(ast, scope = {}, limits = {}) {
  const maxNodes = limits.maxNodes ?? DEFAULT_LIMITS.maxNodes;
  const maxDepth = limits.maxDepth ?? DEFAULT_LIMITS.maxDepth;
  const tolerance = limits.tolerance ?? 1e-12;
  if (!Number.isInteger(maxNodes) || !Number.isInteger(maxDepth) || maxNodes < 1 || maxDepth < 1
      || typeof tolerance !== "number" || !Number.isFinite(tolerance) || tolerance < 0) {
    return { valid: false, value: null, errors: ["Evaluation limits and tolerance must be valid non-negative values."] };
  }
  try {
    const value = evaluateNode(ast, scope, 0, { count: 0, maxNodes, maxDepth, tolerance });
    return { valid: true, value, errors: [] };
  } catch (error) {
    return { valid: false, value: null, errors: [error.message] };
  }
}
