import test from "node:test";
import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import { compareDimensions, validateFormulaRegistry, validateFormulaSpec } from "../src/formula-contract.js";

const force = {
  schemaVersion: "matrixgame.formula-spec.v1",
  formula: {
    id: "physics.newton.gravity.force",
    name: "Newtonian gravitational force",
    version: "0.1.0",
    domain: "classical-mechanics",
    epistemicStatus: "MODEL",
    expression: "F = G * m1 * m2 / r^2",
    description: "Magnitude of the attractive Newtonian force between two point masses."
  },
  variables: [
    { symbol: "F", name: "force", role: "output", unit: "N", dimension: { M: 1, L: 1, T: -2, I: 0, Theta: 0, N: 0, J: 0 } },
    { symbol: "G", name: "gravitational constant", role: "constant", unit: "m^3 kg^-1 s^-2", dimension: { M: -1, L: 3, T: -2, I: 0, Theta: 0, N: 0, J: 0 } },
    { symbol: "m1", name: "mass 1", role: "input", unit: "kg", dimension: { M: 1, L: 0, T: 0, I: 0, Theta: 0, N: 0, J: 0 } },
    { symbol: "m2", name: "mass 2", role: "input", unit: "kg", dimension: { M: 1, L: 0, T: 0, I: 0, Theta: 0, N: 0, J: 0 } },
    { symbol: "r", name: "distance", role: "input", unit: "m", dimension: { M: 0, L: 1, T: 0, I: 0, Theta: 0, N: 0, J: 0 } }
  ],
  dimensionCheck: {
    lhs: { M: 1, L: 1, T: -2, I: 0, Theta: 0, N: 0, J: 0 },
    rhs: { M: 1, L: 1, T: -2, I: 0, Theta: 0, N: 0, J: 0 },
    method: "SI_BASE_DIMENSION_VECTOR"
  },
  assumptions: ["Two point masses", "Newtonian weak-field, low-speed approximation"],
  validFor: ["Classical gravity at non-relativistic speeds"],
  limitations: ["Not a relativistic gravity model", "Point-mass singularity at r = 0"],
  derivation: [
    { step: 1, kind: "law", statement: "Newton's universal gravitation law supplies the inverse-square dependence." },
    { step: 2, kind: "interpretation", statement: "The vector form additionally supplies the direction toward the attracting mass." }
  ],
  validation: { status: "NOT_RUN", levels: [], referenceCases: ["earth-gravity-reference.v1"] },
  provenance: { sources: ["JPL Astrodynamic Parameters"], notes: "Prototype specification; numeric implementation tests are tracked separately." }
};

test("accepts a complete formula spec and reports its epistemic limits", () => {
  const result = validateFormulaSpec(force);
  assert.equal(result.valid, true);
  assert.equal(result.dimensional.consistent, true);
  assert.ok(result.warnings.some(item => item.includes("not proof")));
});

test("detects dimension mismatches", () => {
  const broken = structuredClone(force);
  broken.dimensionCheck.rhs.T = -1;
  const result = validateFormulaSpec(broken);
  assert.equal(result.valid, false);
  assert.equal(result.dimensional.consistent, false);
  assert.ok(result.errors.some(item => item.includes("Dimensional mismatch")));
});

test("rejects duplicate symbols and malformed identifiers", () => {
  const broken = structuredClone(force);
  broken.formula.id = "Newton Gravity";
  broken.variables.push(structuredClone(broken.variables[0]));
  const result = validateFormulaSpec(broken);
  assert.equal(result.valid, false);
  assert.ok(result.errors.some(item => item.includes("stable lowercase")));
  assert.ok(result.errors.some(item => item.includes("Duplicate variable symbol")));
});

test("rejects unsupported epistemic and validation statuses", () => {
  const broken = structuredClone(force);
  broken.formula.epistemicStatus = "PROVEN";
  broken.validation.status = "MAGIC";
  const result = validateFormulaSpec(broken);
  assert.equal(result.valid, false);
});

test("registry rejects duplicate formula ids and invalid members", () => {
  const registry = { schemaVersion: "matrixgame.formula-registry.v1", entries: [
    { id: force.formula.id, path: "./newtonian-gravity.formula.json" },
    { id: force.formula.id, path: "./duplicate.json" }
  ] };
  const result = validateFormulaRegistry(registry, [force]);
  assert.equal(result.valid, false);
  assert.ok(result.errors.some(item => item.includes("Duplicate formula id")));
});

test("dimensional comparison requires complete integer vectors", () => {
  assert.equal(compareDimensions(force.dimensionCheck.lhs, force.dimensionCheck.rhs).consistent, true);
  assert.equal(compareDimensions({ M: 1 }, force.dimensionCheck.rhs).comparable, false);
});

test("validation is pure and does not mutate formula records", () => {
  const before = structuredClone(force);
  validateFormulaSpec(force);
  validateFormulaRegistry({ schemaVersion: "matrixgame.formula-registry.v1", entries: [{ id: force.formula.id, path: "./newtonian-gravity.formula.json" }] }, [force]);
  assert.deepEqual(force, before);
});

test("canonical formula fixture resolves through the registry index", () => {
  const formulas = [
    "newtonian-gravity.formula.json",
    "gravitational-acceleration.formula.json",
    "kepler-period.formula.json"
  ].map(name => JSON.parse(readFileSync(new URL("../examples/formulas/" + name, import.meta.url), "utf8")));
  const registry = JSON.parse(readFileSync(new URL("../examples/formulas/registry.v1.json", import.meta.url), "utf8"));
  const result = validateFormulaRegistry(registry, formulas);
  assert.equal(result.valid, true);
  assert.equal(result.results.length, 3);
  assert.deepEqual(result.results.map(item => item.id).sort(), [
    "physics.newton.gravity.acceleration",
    "physics.newton.gravity.force",
    "physics.newton.kepler.period"
  ]);
});

test("published JSON schemas and example records are valid JSON documents", () => {
  const paths = [
    "../../../schemas/matrixgame.formula-spec.v1.schema.json",
    "../../../schemas/matrixgame.formula-registry.v1.schema.json",
    "../../../schemas/matrixgame.formula-validation.v1.schema.json"
  ];
  for (const relativePath of paths) {
    const parsed = JSON.parse(readFileSync(new URL(relativePath, import.meta.url), "utf8"));
    assert.equal(typeof parsed.$schema, "string");
    assert.equal(typeof parsed.title, "string");
  }
});
