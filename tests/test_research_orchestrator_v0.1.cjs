'use strict';
const assert = require('node:assert/strict');
const R = require('../web/research-orchestrator-v0.1.js');
const base = {
  id:'RQ-A', title:'Map interactions among aging hallmarks',
  domains:['biology','systems biology','statistics'], sourceRefs:['https://pubmed.ncbi.nlm.nih.gov/36599349/'],
  knowledgeGain:5,crossDomainReuse:5,relevance:4,feasibility:4,motivation:4,evidenceReadiness:4,cost:2,risk:1,safetyGate:'clear',timeboxMinutes:20
};
const cheaper = {...base,id:'RQ-B',title:'Check one primary source',knowledgeGain:3,crossDomainReuse:3,relevance:3,feasibility:5,motivation:3,evidenceReadiness:5,cost:1,risk:0};
const blocked = {...base,id:'RQ-C',safetyGate:'blocked'};
const review = {...base,id:'RQ-D',safetyGate:'review'};
const weights = R.normalizeWeights(R.DEFAULT_WEIGHTS);
assert.ok(Math.abs(Object.values(weights).reduce((a,b)=>a+b,0)-1)<1e-12);
assert.equal(R.scoreCandidate(base).actionStatus,'READY_FOR_REVIEW');
assert.equal(R.scoreCandidate(blocked).priorityIndex,0);
assert.equal(R.scoreCandidate(blocked).actionStatus,'BLOCKED');
assert.equal(R.scoreCandidate(review).actionStatus,'REQUIRES_HUMAN_REVIEW');
assert.ok(R.scoreCandidate(base).priorityIndex>0);
assert.ok(R.scoreCandidate(base).priorityIndex<=100);
assert.equal(R.paretoFrontier([base,cheaper,blocked]).includes('RQ-C'),false);
assert.equal(R.dominates(base, {...base,id:'RQ-WORSE',knowledgeGain:4,cost:3}),true);
assert.equal(R.dominates({...base,id:'RQ-BETTER-OR-EQUAL'},base),false);
const ranked=R.rankCandidates([base,cheaper,blocked]);
assert.equal(ranked.length,3);
assert.equal(ranked.find(x=>x.candidate.id==='RQ-C').priorityIndex,0);
assert.deepEqual(R.normalizeCandidate({...base,cost:99,risk:-1}).cost,5);
assert.deepEqual(R.normalizeCandidate({...base,cost:99,risk:-1}).risk,0);
assert.throws(()=>R.normalizeWeights({knowledgeGain:0,crossDomainReuse:0,relevance:0,feasibility:0,motivation:0,evidenceReadiness:0}));
assert.throws(()=>R.buildResearchCard({question:'too short',domains:['biology']}));
assert.throws(()=>R.buildResearchCard({question:'A sufficient research question',domains:[]}));
const card=R.buildResearchCard({question:'How does cellular maintenance interact with immune surveillance?',domains:['biology','systems biology']});
assert.equal(card.epistemicStatus,'OPEN');
assert.equal(card.evidenceStatus,'E0_UNASSESSED');
assert.equal(card.sharing,'LOCAL_ONLY_UNTIL_EXPLICITLY_SHARED');
console.log('PASS Matrixgame Research Orchestrator v0.1.0 — 17 assertions');
