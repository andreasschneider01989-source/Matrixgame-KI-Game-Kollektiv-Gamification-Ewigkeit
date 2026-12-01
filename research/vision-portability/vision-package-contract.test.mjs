import test from "node:test";
import assert from "node:assert/strict";
import { readFile } from "node:fs/promises";
import { validateVisionPackage } from "./vision-package-contract.mjs";

const fixture = JSON.parse(await readFile(new URL("../../examples/vision-package.matrixgame.v1.json", import.meta.url), "utf8"));

test("Matrixgame vision package fixture satisfies v1 contract", () => {
  assert.deepEqual(validateVisionPackage(fixture), { valid: true, errors: [] });
});

test("unknown fields are rejected instead of silently discarded", () => {
  const candidate = structuredClone(fixture);
  candidate.unmappedSecretField = "must not disappear";
  const result = validateVisionPackage(candidate);
  assert.equal(result.valid, false);
  assert.match(result.errors.join(" "), /unknown field/);
});

test("evidence labels and privacy classification are constrained", () => {
  const candidate = structuredClone(fixture);
  candidate.evidenceLabels = ["FACT_MEASUREMENT", "FACT_MEASUREMENT", "MAGIC_CERTAINTY"];
  candidate.privacy = "whatever";
  const result = validateVisionPackage(candidate);
  assert.equal(result.valid, false);
  assert.match(result.errors.join(" "), /evidenceLabels/);
  assert.match(result.errors.join(" "), /privacy/);
});

test("goals require explicit status and useful descriptions", () => {
  const candidate = structuredClone(fixture);
  candidate.goals[0].status = "done-trust-me";
  candidate.goals[0].description = "";
  const result = validateVisionPackage(candidate);
  assert.equal(result.valid, false);
  assert.match(result.errors.join(" "), /description/);
  assert.match(result.errors.join(" "), /status/);
});

test("round-trip JSON serialization preserves package semantics", () => {
  const before = JSON.stringify(fixture);
  const roundTrip = JSON.parse(JSON.stringify(fixture));
  assert.equal(JSON.stringify(roundTrip), before);
  assert.deepEqual(validateVisionPackage(roundTrip), { valid: true, errors: [] });
});

test("validation does not mutate package input", () => {
  const before = JSON.stringify(fixture);
  validateVisionPackage(fixture);
  assert.equal(JSON.stringify(fixture), before);
});
