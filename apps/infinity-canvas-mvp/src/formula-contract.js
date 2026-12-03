const ID_PATTERN = /^[a-z0-9]+(?:[.-][a-z0-9]+)*$/;
const VERSION_PATTERN = /^\\d+\\.\\d+\\.\\d+$/;
const DIMENSION_KEYS = ["M", "L", "T", "I", "Theta", "N", "J"];
const EPISTEMIC_STATUSES = new Set(["FACT", "MODEL", "HYPOTHESIS", "OPEN", "FICTION"]);
const VALIDATION_LEVELS = new Set([
  "STRUCTURAL", "DIMENSIONAL", "REFERENCE_NUMERIC",
  "PROPERTY_BASED", "SYMBOLIC_EQUIVALENCE", "FORMAL_PROOF"
]);

function isRecord(value) {
  return value !== null && typeof value === "object" && !Array.isArray(value);
}

function isDimension(value) {
  return isRecord(value)
    && DIMENSION_KEYS.every(key => Number.isInteger(value[key]))
    && Object.keys(value).every(key => DIMENSION_KEYS.includes(key));
}

/** Compare SI base-dimension exponent vectors. This checks units, not algebraic truth. */
export function compareDimensions(lhs, rhs) {
  if (!isDimension(lhs) || !isDimension(rhs)) {
    return { comparable: false, consistent: false, errors: ["Both dimensions must declare integer M,L,T,I,Theta,N,J exponents."] };
  }
  const mismatches = DIMENSION_KEYS.filter(key => lhs[key] !== rhs[key]);
  return {
    comparable: true,
    consistent: mismatches.length === 0,
    mismatches,
    errors: mismatches.length ? ["Dimensional mismatch in: " + mismatches.join(", ")] : []
  };
}

/**
 * Validate a portable formula record. Structural and dimensional checks do not
 * prove the equation, its assumptions, or its empirical applicability.
 */
export function validateFormulaSpec(spec) {
  const errors = [];
  const warnings = [];
  if (!isRecord(spec)) return { valid: false, errors: ["Formula spec must be an object."], warnings, dimensional: null };
  if (spec.schemaVersion !== "matrixgame.formula-spec.v1") errors.push("Unsupported formula schemaVersion.");

  const formula = spec.formula;
  if (!isRecord(formula)) {
    errors.push("formula metadata is required.");
  } else {
    if (typeof formula.id !== "string" || !ID_PATTERN.test(formula.id)) errors.push("formula.id must be a stable lowercase identifier.");
    if (typeof formula.name !== "string" || !formula.name.trim()) errors.push("formula.name is required.");
    if (typeof formula.version !== "string" || !VERSION_PATTERN.test(formula.version)) errors.push("formula.version must use MAJOR.MINOR.PATCH.");
    if (typeof formula.domain !== "string" || !formula.domain.trim()) errors.push("formula.domain is required.");
    if (!EPISTEMIC_STATUSES.has(formula.epistemicStatus)) errors.push("formula.epistemicStatus must be FACT, MODEL, HYPOTHESIS, OPEN or FICTION.");
    if (typeof formula.expression !== "string" || !formula.expression.trim()) errors.push("formula.expression is required.");
    if (typeof formula.description !== "string" || !formula.description.trim()) errors.push("formula.description is required.");
  }

  if (!Array.isArray(spec.variables) || spec.variables.length === 0) {
    errors.push("variables must be a non-empty array.");
  } else {
    const symbols = new Set();
    for (const variable of spec.variables) {
      if (!isRecord(variable) || typeof variable.symbol !== "string" || !variable.symbol.trim()
          || typeof variable.name !== "string" || !variable.name.trim()
          || !["input", "output", "constant", "parameter"].includes(variable.role)
          || typeof variable.unit !== "string" || !variable.unit.trim()
          || !isDimension(variable.dimension)) {
        errors.push("Each variable needs symbol, name, role, unit and a complete integer dimension vector.");
        continue;
      }
      if (symbols.has(variable.symbol)) errors.push("Duplicate variable symbol: " + variable.symbol);
      symbols.add(variable.symbol);
    }
  }

  const dimensional = isRecord(spec.dimensionCheck)
    ? compareDimensions(spec.dimensionCheck.lhs, spec.dimensionCheck.rhs)
    : { comparable: false, consistent: false, errors: ["dimensionCheck is required."] };
  if (!isRecord(spec.dimensionCheck) || spec.dimensionCheck.method !== "SI_BASE_DIMENSION_VECTOR") {
    errors.push("dimensionCheck.method must be SI_BASE_DIMENSION_VECTOR.");
  }
  errors.push(...dimensional.errors);

  for (const key of ["assumptions", "validFor", "limitations", "derivation"]) {
    if (!Array.isArray(spec[key])) errors.push(key + " must be an array.");
  }
  if (Array.isArray(spec.derivation)) {
    const steps = new Set();
    for (const step of spec.derivation) {
      if (!isRecord(step) || !Number.isInteger(step.step) || step.step < 1
          || !["definition", "law", "algebra", "approximation", "assumption", "interpretation"].includes(step.kind)
          || typeof step.statement !== "string" || !step.statement.trim()) {
        errors.push("Each derivation entry needs a positive step, supported kind and statement.");
        continue;
      }
      if (steps.has(step.step)) errors.push("Duplicate derivation step: " + step.step);
      steps.add(step.step);
    }
  }

  const validation = spec.validation;
  if (!isRecord(validation) || !["NOT_RUN", "PARTIAL", "PASSED", "FAILED"].includes(validation.status)
      || !Array.isArray(validation.levels) || validation.levels.some(level => !VALIDATION_LEVELS.has(level))
      || !Array.isArray(validation.referenceCases)) {
    errors.push("validation must declare status, supported levels and referenceCases.");
  } else {
    if (validation.status === "PASSED" && validation.levels.length === 0) errors.push("PASSED requires at least one completed validation level.");
    if (validation.status === "NOT_RUN" && validation.levels.length > 0) warnings.push("Validation levels are declared despite status NOT_RUN; clarify whether they are planned or completed.");
  }

  if (!isRecord(spec.provenance) || !Array.isArray(spec.provenance.sources)
      || typeof spec.provenance.notes !== "string") {
    errors.push("provenance must declare sources and notes.");
  }

  if (formula?.epistemicStatus === "MODEL" && Array.isArray(spec.assumptions) && spec.assumptions.length === 0) {
    warnings.push("Model has no explicit assumptions.");
  }
  if (validation?.status !== "PASSED") warnings.push("Formula is not fully validated; do not describe it as proven.");
  warnings.push("Dimensional consistency is a necessary check, not proof of algebraic correctness or empirical truth.");
  return { valid: errors.length === 0, errors, warnings, dimensional };
}

/** Validate a registry index against formula specs already resolved by the caller. No file or network access occurs. */
export function validateFormulaRegistry(registry, resolvedFormulaSpecs = []) {
  if (!isRecord(registry) || registry.schemaVersion !== "matrixgame.formula-registry.v1" || !Array.isArray(registry.entries)) {
    return { valid: false, errors: ["Registry must use matrixgame.formula-registry.v1 and contain an entries array."], results: [] };
  }
  if (!Array.isArray(resolvedFormulaSpecs)) {
    return { valid: false, errors: ["resolvedFormulaSpecs must be an array supplied by the caller."], results: [] };
  }
  const errors = [];
  const entries = new Map();
  for (const entry of registry.entries) {
    if (!isRecord(entry) || typeof entry.id !== "string" || !ID_PATTERN.test(entry.id)
        || typeof entry.path !== "string" || !entry.path.trim()) {
      errors.push("Each registry entry needs a stable id and a non-empty path.");
      continue;
    }
    if (entries.has(entry.id)) errors.push("Duplicate formula id: " + entry.id);
    entries.set(entry.id, entry.path);
  }
  const specsById = new Map();
  for (const spec of resolvedFormulaSpecs) {
    const id = spec?.formula?.id;
    if (typeof id !== "string") {
      errors.push("Resolved formula spec is missing formula.id.");
      continue;
    }
    if (specsById.has(id)) errors.push("Duplicate resolved formula spec: " + id);
    specsById.set(id, spec);
  }
  const results = [];
  for (const [id] of entries) {
    const spec = specsById.get(id);
    if (!spec) {
      errors.push("Registry entry has no resolved formula spec: " + id);
      continue;
    }
    const result = validateFormulaSpec(spec);
    results.push({ id, ...result });
    if (!result.valid) errors.push(...result.errors.map(error => id + ": " + error));
  }
  for (const id of specsById.keys()) {
    if (!entries.has(id)) errors.push("Resolved formula spec is not listed in registry: " + id);
  }
  return { valid: errors.length === 0, errors, results };
}
