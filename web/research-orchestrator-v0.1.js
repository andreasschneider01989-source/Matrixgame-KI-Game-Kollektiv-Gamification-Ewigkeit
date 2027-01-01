'use strict';

/*
 * Matrixgame Allesforschung / Research Orchestrator v0.1.0
 * Additive routing adapter for the existing Universal Knowledge Engine.
 * It does NOT create a second knowledge graph, scientific truth score,
 * medical score, or universal objective function.
 */
(function (root, factory) {
  const api = factory();
  if (typeof module !== 'undefined' && module.exports) module.exports = api;
  if (root) root.MatrixgameResearchOrchestrator = api;
})(typeof globalThis !== 'undefined' ? globalThis : this, function () {
  const clamp = (n, min = 0, max = 5) => Math.max(min, Math.min(max, Number.isFinite(n) ? n : min));
  const round = n => Math.round(n * 100) / 100;
  const METRICS = Object.freeze([
    'knowledgeGain', 'crossDomainReuse', 'relevance', 'feasibility', 'motivation', 'evidenceReadiness'
  ]);
  const DEFAULT_WEIGHTS = Object.freeze({
    knowledgeGain: 0.24,
    crossDomainReuse: 0.22,
    relevance: 0.18,
    feasibility: 0.16,
    motivation: 0.10,
    evidenceReadiness: 0.10
  });
  function normalizeWeights(input = {}) {
    const values = {};
    for (const key of METRICS) values[key] = Math.max(0, Number.isFinite(Number(input[key])) ? Number(input[key]) : DEFAULT_WEIGHTS[key]);
    const total = Object.values(values).reduce((a, b) => a + b, 0);
    if (total <= 0) throw new Error('Research weights must have a positive sum.');
    for (const key of METRICS) values[key] = values[key] / total;
    return values;
  }
  function normalizeCandidate(raw) {
    if (!raw || typeof raw !== 'object') throw new Error('Research candidate must be an object.');
    if (!raw.id || !raw.title || !Array.isArray(raw.domains) || raw.domains.length < 1) throw new Error('Research candidate requires id, title and domains.');
    if (!Array.isArray(raw.sourceRefs)) throw new Error('sourceRefs must be an array.');
    const c = { ...raw };
    for (const key of METRICS) c[key] = clamp(Number(raw[key]));
    c.cost = clamp(Number(raw.cost));
    c.risk = clamp(Number(raw.risk));
    c.timeboxMinutes = Number.isInteger(raw.timeboxMinutes) && raw.timeboxMinutes > 0 ? raw.timeboxMinutes : null;
    c.safetyGate = ['clear', 'review', 'blocked'].includes(raw.safetyGate) ? raw.safetyGate : 'review';
    c.evidenceStatus = raw.evidenceStatus || 'E0_UNASSESSED';
    c.nextAction = String(raw.nextAction || 'Clarify the question and identify a source.');
    return c;
  }
  function scoreCandidate(raw, weights = DEFAULT_WEIGHTS) {
    const c = normalizeCandidate(raw);
    const w = normalizeWeights(weights);
    const weightedBenefit = METRICS.reduce((sum, key) => sum + c[key] * w[key], 0);
    const costFactor = 1 - 0.22 * (c.cost / 5);
    const riskFactor = 1 - 0.28 * (c.risk / 5);
    const gateFactor = c.safetyGate === 'clear' ? 1 : c.safetyGate === 'review' ? 0.35 : 0;
    const priorityIndex = round((weightedBenefit / 5) * costFactor * riskFactor * gateFactor * 100);
    return {
      candidate: c, weightedBenefit: round(weightedBenefit), costFactor: round(costFactor),
      riskFactor: round(riskFactor), safetyGate: c.safetyGate, priorityIndex,
      actionStatus: c.safetyGate === 'clear' ? 'READY_FOR_REVIEW' : c.safetyGate === 'review' ? 'REQUIRES_HUMAN_REVIEW' : 'BLOCKED'
    };
  }
  function dominates(a, b) {
    const maximize = ['knowledgeGain', 'crossDomainReuse', 'relevance', 'feasibility'];
    const minimize = ['cost', 'risk'];
    let strictlyBetter = false;
    for (const key of maximize) {
      if (a[key] < b[key]) return false;
      if (a[key] > b[key]) strictlyBetter = true;
    }
    for (const key of minimize) {
      if (a[key] > b[key]) return false;
      if (a[key] < b[key]) strictlyBetter = true;
    }
    return strictlyBetter;
  }
  function paretoFrontier(candidates) {
    const normalized = candidates.map(normalizeCandidate).filter(c => c.safetyGate !== 'blocked');
    return normalized.filter(candidate => !normalized.some(other => other.id !== candidate.id && dominates(other, candidate))).map(c => c.id);
  }
  function rankCandidates(candidates, weights = DEFAULT_WEIGHTS) {
    if (!Array.isArray(candidates)) throw new Error('Candidates must be an array.');
    const frontier = new Set(paretoFrontier(candidates));
    return candidates.map(c => scoreCandidate(c, weights))
      .map(row => ({ ...row, paretoOptimal: frontier.has(row.candidate.id) }))
      .sort((a, b) => b.priorityIndex - a.priorityIndex || a.candidate.id.localeCompare(b.candidate.id));
  }
  function buildResearchCard(input = {}) {
    const question = String(input.question || '').trim();
    if (question.length < 12) throw new Error('Research question must contain at least 12 characters.');
    const domains = Array.isArray(input.domains) ? [...new Set(input.domains.filter(Boolean))] : [];
    if (!domains.length) throw new Error('Select at least one research domain.');
    return {
      schemaVersion: 'matrixgame-research-candidate-0.1.0',
      id: String(input.id || 'RQ-LOCAL-' + Date.now()),
      title: question, question, domains,
      sourceRefs: Array.isArray(input.sourceRefs) ? input.sourceRefs : [],
      epistemicStatus: 'OPEN', evidenceStatus: 'E0_UNASSESSED',
      nextAction: String(input.nextAction || 'Find one primary source; define one observable result and one counterexample.'),
      safetyGate: 'clear', sharing: 'LOCAL_ONLY_UNTIL_EXPLICITLY_SHARED'
    };
  }
  return Object.freeze({
    version: '0.1.0', METRICS, DEFAULT_WEIGHTS,
    normalizeWeights, normalizeCandidate, scoreCandidate, dominates,
    paretoFrontier, rankCandidates, buildResearchCard
  });
});
