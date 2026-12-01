import test from "node:test";
import assert from "node:assert/strict";
import { readFile } from "node:fs/promises";
import {
  validateAlgorithmProposal, validateAlgorithmCritique,
} from "./proposal-contract.mjs";

const fixtureUrl = new URL("./scenarios/proposal-bundle-v1.json", import.meta.url);
const fixture = JSON.parse(await readFile(fixtureUrl, "utf8"));

test("fixture proposals and critiques satisfy their versioned contracts", () => {
  const ids = fixture.proposals.map(item => item.proposalId);
  assert.ok(fixture.proposals.every(item => validateAlgorithmProposal(item).valid));
  assert.ok(fixture.critiques.every(item => validateAlgorithmCritique(item, ids).valid));
});

test("unknown proposal fields are rejected", () => {
  const candidate = structuredClone(fixture.proposals[0]);
  candidate.unreviewedShortcut = true;
  const result = validateAlgorithmProposal(candidate);
  assert.equal(result.valid, false);
  assert.match(result.errors.join(" "), /unknown field/);
});

test("unsupported or duplicated perception channels are rejected", () => {
  const candidate = structuredClone(fixture.proposals[0]);
  candidate.requiredObservationChannels = ["LOCAL_RADIUS", "MAGIC_GLOBAL_VIEW", "LOCAL_RADIUS"];
  const result = validateAlgorithmProposal(candidate);
  assert.equal(result.valid, false);
  assert.match(result.errors.join(" "), /unsupported channel/);
  assert.match(result.errors.join(" "), /duplicate channel/);
});

test("missing hypothesis and malformed provenance are rejected", () => {
  const candidate = structuredClone(fixture.proposals[0]);
  delete candidate.hypothesis;
  candidate.provenance.seed = "42";
  const result = validateAlgorithmProposal(candidate);
  assert.equal(result.valid, false);
  assert.match(result.errors.join(" "), /hypothesis/);
  assert.match(result.errors.join(" "), /seed/);
});

test("critique must reference a proposal in the bundle", () => {
  const candidate = structuredClone(fixture.critiques[0]);
  candidate.targetProposalId = "proposal-missing";
  const result = validateAlgorithmCritique(candidate, fixture.proposals.map(item => item.proposalId));
  assert.equal(result.valid, false);
  assert.match(result.errors.join(" "), /does not exist/);
});

test("critique verdicts and evidence are constrained", () => {
  const candidate = structuredClone(fixture.critiques[0]);
  candidate.verdict = "AUTO_MERGE";
  candidate.evidence = [];
  const result = validateAlgorithmCritique(candidate);
  assert.equal(result.valid, false);
  assert.match(result.errors.join(" "), /unsupported critique verdict/);
  assert.match(result.errors.join(" "), /at least 1/);
});

test("validation does not mutate proposal input", () => {
  const candidate = structuredClone(fixture.proposals[0]);
  const before = JSON.stringify(candidate);
  validateAlgorithmProposal(candidate);
  assert.equal(JSON.stringify(candidate), before);
});
