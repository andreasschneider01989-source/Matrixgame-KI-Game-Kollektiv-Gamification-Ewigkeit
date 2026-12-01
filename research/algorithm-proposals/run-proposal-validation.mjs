import { readFile } from "node:fs/promises";
import {
  validateAlgorithmProposal, validateAlgorithmCritique,
} from "./proposal-contract.mjs";

const fixtureUrl = new URL("./scenarios/proposal-bundle-v1.json", import.meta.url);
const bundle = JSON.parse(await readFile(fixtureUrl, "utf8"));
const proposalResults = bundle.proposals.map(proposal => ({
  id: proposal.proposalId,
  ...validateAlgorithmProposal(proposal),
}));
const proposalIds = bundle.proposals.map(proposal => proposal.proposalId);
const critiqueResults = bundle.critiques.map(critique => ({
  id: critique.critiqueId,
  ...validateAlgorithmCritique(critique, proposalIds),
}));
const output = {
  schemaVersion: "proposal-validation-result.v1",
  fixtureId: bundle.fixtureId,
  proposals: proposalResults,
  critiques: critiqueResults,
  totals: {
    proposals: proposalResults.length,
    validProposals: proposalResults.filter(item => item.valid).length,
    critiques: critiqueResults.length,
    validCritiques: critiqueResults.filter(item => item.valid).length,
  },
  executionBoundary: "inert-data-only; candidatePatch is never evaluated or executed",
};
process.stdout.write(JSON.stringify(output, null, 2) + "\n");
if (proposalResults.some(item => !item.valid) || critiqueResults.some(item => !item.valid)) {
  process.exitCode = 1;
}
