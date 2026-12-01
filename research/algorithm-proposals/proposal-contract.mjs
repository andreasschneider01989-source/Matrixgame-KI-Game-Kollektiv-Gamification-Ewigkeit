export const PROPOSAL_SCHEMA_VERSION = "algorithm-proposal.v1";
export const CRITIQUE_SCHEMA_VERSION = "algorithm-critique.v1";
export const OBSERVATION_CHANNELS = Object.freeze([
  "LOCAL_RADIUS", "MAP_KNOWLEDGE", "LIVE_WORLD", "COMMUNICATION",
]);
const PROPOSAL_KEYS = new Set([
  "schemaVersion", "proposalId", "version", "agentId", "createdAt",
  "parentProposalId", "objective", "hypothesis", "method",
  "requiredObservationChannels", "inputContract", "complexity",
  "failureModes", "candidatePatch", "provenance", "reproducibility",
]);
const CRITIQUE_KEYS = new Set([
  "schemaVersion", "critiqueId", "version", "agentId", "createdAt",
  "targetProposalId", "verdict", "rationale", "evidence", "reproducibility",
]);
const hasText = value => typeof value === "string" && value.trim().length > 0;
const isRecord = value => value !== null && typeof value === "object" && !Array.isArray(value);
const isIsoDate = value => hasText(value) && /^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}\.\d{3}Z$/.test(value) && Number.isFinite(Date.parse(value));
const unknownKeys = (value, allowed, prefix, errors) => {
  for (const key of Object.keys(value)) if (!allowed.has(key)) errors.push(`${prefix}: unknown field "${key}"`);
};
const requireText = (value, path, errors) => { if (!hasText(value)) errors.push(`${path}: expected non-empty string`); };
const requireStringArray = (value, path, errors, minimum = 1) => {
  if (!Array.isArray(value) || value.length < minimum || value.some(item => !hasText(item))) {
    errors.push(`${path}: expected array of at least ${minimum} non-empty strings`);
  }
};
const requireVersion = (value, path, errors) => {
  if (!Number.isInteger(value) || value < 1) errors.push(`${path}: expected positive integer`);
};
const requireTimestamp = (value, path, errors) => { if (!isIsoDate(value)) errors.push(`${path}: expected UTC ISO timestamp`); };

export function validateAlgorithmProposal(proposal) {
  const errors = [];
  if (!isRecord(proposal)) return { valid: false, errors: ["proposal: expected object"] };
  unknownKeys(proposal, PROPOSAL_KEYS, "proposal", errors);
  if (proposal.schemaVersion !== PROPOSAL_SCHEMA_VERSION) errors.push("schemaVersion: unsupported proposal schema");
  requireText(proposal.proposalId, "proposalId", errors);
  requireVersion(proposal.version, "version", errors);
  requireText(proposal.agentId, "agentId", errors);
  requireTimestamp(proposal.createdAt, "createdAt", errors);
  if (proposal.parentProposalId !== null && !hasText(proposal.parentProposalId)) errors.push("parentProposalId: expected string or null");
  requireText(proposal.objective, "objective", errors);
  requireText(proposal.hypothesis, "hypothesis", errors);

  if (!isRecord(proposal.method)) errors.push("method: expected object");
  else {
    unknownKeys(proposal.method, new Set(["summary", "pseudocode"]), "method", errors);
    requireText(proposal.method.summary, "method.summary", errors);
    requireStringArray(proposal.method.pseudocode, "method.pseudocode", errors);
  }

  requireStringArray(proposal.requiredObservationChannels, "requiredObservationChannels", errors);
  if (Array.isArray(proposal.requiredObservationChannels)) {
    const seen = new Set();
    for (const channel of proposal.requiredObservationChannels) {
      if (!OBSERVATION_CHANNELS.includes(channel)) errors.push(`requiredObservationChannels: unsupported channel "${channel}"`);
      if (seen.has(channel)) errors.push(`requiredObservationChannels: duplicate channel "${channel}"`);
      seen.add(channel);
    }
  }

  if (!isRecord(proposal.inputContract)) errors.push("inputContract: expected object");
  else {
    unknownKeys(proposal.inputContract, new Set(["description", "fields"]), "inputContract", errors);
    requireText(proposal.inputContract.description, "inputContract.description", errors);
    requireStringArray(proposal.inputContract.fields, "inputContract.fields", errors);
  }

  if (!isRecord(proposal.complexity)) errors.push("complexity: expected object");
  else {
    unknownKeys(proposal.complexity, new Set(["time", "space"]), "complexity", errors);
    requireText(proposal.complexity.time, "complexity.time", errors);
    requireText(proposal.complexity.space, "complexity.space", errors);
  }

  requireStringArray(proposal.failureModes, "failureModes", errors);
  requireText(proposal.candidatePatch, "candidatePatch", errors);

  if (!isRecord(proposal.provenance)) errors.push("provenance: expected object");
  else {
    unknownKeys(proposal.provenance, new Set(["source", "runId", "scenarioId", "seed"]), "provenance", errors);
    requireText(proposal.provenance.source, "provenance.source", errors);
    requireText(proposal.provenance.runId, "provenance.runId", errors);
    requireText(proposal.provenance.scenarioId, "provenance.scenarioId", errors);
    if (!Number.isInteger(proposal.provenance.seed)) errors.push("provenance.seed: expected integer");
  }

  if (!isRecord(proposal.reproducibility)) errors.push("reproducibility: expected object");
  else {
    unknownKeys(proposal.reproducibility, new Set(["commands", "testCases"]), "reproducibility", errors);
    requireStringArray(proposal.reproducibility.commands, "reproducibility.commands", errors);
    requireStringArray(proposal.reproducibility.testCases, "reproducibility.testCases", errors);
  }
  return { valid: errors.length === 0, errors };
}

export function validateAlgorithmCritique(critique, knownProposalIds = []) {
  const errors = [];
  if (!isRecord(critique)) return { valid: false, errors: ["critique: expected object"] };
  unknownKeys(critique, CRITIQUE_KEYS, "critique", errors);
  if (critique.schemaVersion !== CRITIQUE_SCHEMA_VERSION) errors.push("schemaVersion: unsupported critique schema");
  requireText(critique.critiqueId, "critiqueId", errors);
  requireVersion(critique.version, "version", errors);
  requireText(critique.agentId, "agentId", errors);
  requireTimestamp(critique.createdAt, "createdAt", errors);
  requireText(critique.targetProposalId, "targetProposalId", errors);
  if (Array.isArray(knownProposalIds) && knownProposalIds.length > 0 && !knownProposalIds.includes(critique.targetProposalId)) {
    errors.push("targetProposalId: referenced proposal does not exist in this bundle");
  }
  if (!["ACCEPT", "REVISE", "REJECT", "UNCERTAIN"].includes(critique.verdict)) errors.push("verdict: unsupported critique verdict");
  requireText(critique.rationale, "rationale", errors);
  requireStringArray(critique.evidence, "evidence", errors);
  if (!isRecord(critique.reproducibility)) errors.push("reproducibility: expected object");
  else {
    unknownKeys(critique.reproducibility, new Set(["status", "command", "resultRef"]), "reproducibility", errors);
    if (!["REPRODUCED", "NOT_REPRODUCED", "NOT_APPLICABLE"].includes(critique.reproducibility.status)) {
      errors.push("reproducibility.status: unsupported status");
    }
    requireText(critique.reproducibility.command, "reproducibility.command", errors);
    requireText(critique.reproducibility.resultRef, "reproducibility.resultRef", errors);
  }
  return { valid: errors.length === 0, errors };
}
