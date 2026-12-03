import { evaluateMathAst, inferExpressionDimensions } from "./math-expression.js";

const DIMENSION_KEYS = ["M", "L", "T", "I", "Theta", "N", "J"];
const ID_PATTERN = /^[A-Za-z_][A-Za-z0-9_]*$/;
const DEFAULT_LIMITS = Object.freeze({ maxVariables: 256, maxRules: 128, maxAstNodes: 128, maxAstDepth: 32 });

function ownValue(record, key) {
  if (record === null || typeof record !== "object" || Array.isArray(record)) return undefined;
  const descriptor = Object.getOwnPropertyDescriptor(record, key);
  return descriptor && Object.hasOwn(descriptor, "value") ? descriptor.value : undefined;
}

function isRecord(value) {
  return value !== null && typeof value === "object" && !Array.isArray(value);
}

function validDimension(value) {
  if (!isRecord(value) || Object.keys(value).length !== DIMENSION_KEYS.length) return false;
  return DIMENSION_KEYS.every(key => {
    const descriptor = Object.getOwnPropertyDescriptor(value, key);
    return descriptor && Object.hasOwn(descriptor, "value") && Number.isInteger(descriptor.value);
  });
}

function collectSymbols(ast, limits) {
  const found = new Set();
  let count = 0;
  function visit(node, depth) {
    count += 1;
    if (count > limits.maxAstNodes || depth > limits.maxAstDepth) throw new Error("AST traversal resource limit exceeded.");
    if (!isRecord(node)) throw new Error("Malformed expression AST.");
    const type = ownValue(node, "type");
    if (type === "number") {
      const value = ownValue(node, "value");
      if (typeof value !== "number" || !Number.isFinite(value)) throw new Error("Invalid numeric AST node.");
      return;
    }
    if (type === "symbol") {
      const name = ownValue(node, "name");
      if (typeof name !== "string" || !ID_PATTERN.test(name)) throw new Error("Invalid symbol AST node.");
      found.add(name);
      return;
    }
    if (type === "unary") {
      const operator = ownValue(node, "operator");
      if (operator !== "+" && operator !== "-") throw new Error("Unsupported unary AST operator.");
      visit(ownValue(node, "argument"), depth + 1);
      return;
    }
    if (type === "binary") {
      const operator = ownValue(node, "operator");
      if (!["+", "-", "*", "/", "^"].includes(operator)) throw new Error("Unsupported binary AST operator.");
      visit(ownValue(node, "left"), depth + 1);
      visit(ownValue(node, "right"), depth + 1);
      return;
    }
    throw new Error("Equation nodes are not valid state-update expressions.");
  }
  visit(ast, 0);
  return [...found].sort();
}

function fail(errors) {
  return { valid: false, nextState: null, events: [], causalEdges: [], errors };
}

/**
 * Apply one deterministic, simultaneous state transition.
 * All rules read the same previous snapshot; no rule can observe another rule's
 * partially updated output in the same tick.
 */
export function stepCausalState(state, model, options = {}) {
  const limits = { ...DEFAULT_LIMITS, ...options };
  const errors = [];
  if (!Number.isInteger(limits.maxVariables) || !Number.isInteger(limits.maxRules)
      || !Number.isInteger(limits.maxAstNodes) || !Number.isInteger(limits.maxAstDepth)
      || Object.values(limits).some(value => !Number.isInteger(value) || value < 1)) {
    return fail(["Engine limits must be positive integers."]);
  }
  if (!isRecord(state) || !isRecord(model)) return fail(["State and model must be plain record objects."]);

  const schemaVersion = ownValue(state, "schemaVersion");
  const worldId = ownValue(state, "worldId");
  const tick = ownValue(state, "tick");
  const time = ownValue(state, "time");
  const variables = ownValue(state, "variables");
  const modelId = ownValue(model, "id");
  const dt = ownValue(model, "dt");
  const rules = ownValue(model, "rules");

  if (schemaVersion !== "matrixgame.causal-state.v1") errors.push("Unsupported state schemaVersion.");
  if (typeof worldId !== "string" || !ID_PATTERN.test(worldId)) errors.push("worldId must be a valid identifier.");
  if (!Number.isSafeInteger(tick) || tick < 0) errors.push("tick must be a non-negative safe integer.");
  if (typeof time !== "number" || !Number.isFinite(time)) errors.push("time must be finite.");
  if (typeof modelId !== "string" || !ID_PATTERN.test(modelId)) errors.push("model.id must be a valid identifier.");
  if (typeof dt !== "number" || !Number.isFinite(dt) || dt <= 0) errors.push("model.dt must be finite and greater than zero.");
  if (!Array.isArray(variables) || variables.length > limits.maxVariables) errors.push("variables must be an array within maxVariables.");
  if (!Array.isArray(rules) || rules.length === 0 || rules.length > limits.maxRules) errors.push("rules must be a non-empty array within maxRules.");
  if (errors.length) return fail(errors);

  const variableMap = new Map();
  for (const variable of variables) {
    if (!isRecord(variable)) { errors.push("Each variable must be a record."); continue; }
    const id = ownValue(variable, "id");
    const value = ownValue(variable, "value");
    const dimension = ownValue(variable, "dimension");
    if (typeof id !== "string" || !ID_PATTERN.test(id) || id === "dt") { errors.push("Variable IDs must be valid and 'dt' is reserved."); continue; }
    if (variableMap.has(id)) { errors.push("Duplicate variable ID: " + id); continue; }
    if (typeof value !== "number" || !Number.isFinite(value)) { errors.push("Variable value must be finite: " + id); continue; }
    if (!validDimension(dimension)) { errors.push("Invalid SI dimension vector: " + id); continue; }
    variableMap.set(id, { id, value, dimension: Object.fromEntries(DIMENSION_KEYS.map(key => [key, dimension[key]])) });
  }
  if (variableMap.size !== variables.length) errors.push("One or more state variables are invalid.");

  const ruleIds = new Set();
  const targets = new Set();
  const prepared = [];
  for (const rule of rules) {
    if (!isRecord(rule)) { errors.push("Each rule must be a record."); continue; }
    const id = ownValue(rule, "id");
    const target = ownValue(rule, "target");
    const expressionAst = ownValue(rule, "expressionAst");
    if (typeof id !== "string" || !ID_PATTERN.test(id) || ruleIds.has(id)) { errors.push("Rule IDs must be valid and unique."); continue; }
    ruleIds.add(id);
    if (typeof target !== "string" || !variableMap.has(target)) { errors.push("Rule target must reference an existing variable: " + String(target)); continue; }
    if (targets.has(target)) { errors.push("Only one rule may update each target per tick: " + target); continue; }
    targets.add(target);
    let reads;
    try {
      reads = collectSymbols(expressionAst, limits);
    } catch (error) {
      errors.push("Rule " + id + ": " + error.message);
      continue;
    }
    if (reads.some(name => name !== "dt" && !variableMap.has(name))) {
      errors.push("Rule " + id + " references an unknown state variable.");
      continue;
    }
    const dimensions = new Map([...variableMap].map(([name, item]) => [name, item.dimension]));
    dimensions.set("dt", { M: 0, L: 0, T: 1, I: 0, Theta: 0, N: 0, J: 0 });
    const inferred = inferExpressionDimensions(expressionAst, dimensions, {
      maxNodes: limits.maxAstNodes,
      maxDepth: limits.maxAstDepth
    });
    if (!inferred.valid) {
      errors.push("Rule " + id + " has invalid dimensions: " + inferred.errors.join("; "));
      continue;
    }
    const targetDimension = variableMap.get(target).dimension;
    if (DIMENSION_KEYS.some(key => inferred.dimension[key] !== targetDimension[key])) {
      errors.push("Rule " + id + " output dimensions do not match target " + target + ".");
      continue;
    }
    prepared.push({ id, target, expressionAst, reads });
  }
  if (errors.length) return fail(errors);

  const scope = new Map([...variableMap].map(([name, item]) => [name, item.value]));
  scope.set("dt", dt);
  const updates = [];
  for (const rule of prepared) {
    const result = evaluateMathAst(rule.expressionAst, scope, {
      maxNodes: limits.maxAstNodes,
      maxDepth: limits.maxAstDepth
    });
    if (!result.valid || typeof result.value !== "number" || !Number.isFinite(result.value)) {
      errors.push("Rule " + rule.id + " evaluation failed: " + result.errors.join("; "));
      continue;
    }
    updates.push({ ...rule, before: variableMap.get(rule.target).value, after: result.value });
  }
  const nextTime = time + dt;
  const nextTick = tick + 1;
  if (!Number.isFinite(nextTime) || !Number.isSafeInteger(nextTick)) errors.push("Next simulation clock is outside supported numeric range.");
  if (errors.length) return fail(errors);

  const nextValues = new Map(updates.map(update => [update.target, update.after]));
  const nextState = {
    schemaVersion,
    worldId,
    tick: nextTick,
    time: nextTime,
    variables: variables.map(variable => ({
      id: variable.id,
      value: nextValues.has(variable.id) ? nextValues.get(variable.id) : variable.value,
      dimension: Object.fromEntries(DIMENSION_KEYS.map(key => [key, variable.dimension[key]]))
    }))
  };

  const events = updates.map(update => ({
    eventId: worldId + ":" + nextTick + ":" + update.id,
    tick: nextTick,
    time: nextTime,
    modelId,
    ruleId: update.id,
    target: update.target,
    before: update.before,
    after: update.after,
    delta: update.after - update.before,
    causes: update.reads.filter(name => name !== "dt").map(variableId => ({
      variableId,
      sourceTick: tick,
      value: variableMap.get(variableId).value
    })),
    dt
  }));
  const causalEdges = events.flatMap(event => event.causes.map(cause => ({
    from: { variableId: cause.variableId, tick: cause.sourceTick },
    to: { variableId: event.target, tick: event.tick },
    ruleId: event.ruleId,
    eventId: event.eventId
  })));

  return { valid: true, nextState, events, causalEdges, errors: [] };
}
