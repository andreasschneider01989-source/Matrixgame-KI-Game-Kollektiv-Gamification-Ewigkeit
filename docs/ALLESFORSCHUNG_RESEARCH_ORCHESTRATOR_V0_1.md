# Matrixgame Allesforschung — Research Orchestrator v0.1.0

**Status:** additive prototype adapter for the existing Universal Knowledge Engine (UKE). It does not create a second knowledge graph, canonical world state, universal theory, or truth machine.

## Shared research lifecycle

Observe → Describe → Classify → Connect → Test → Review → Teach → Improve.

Keep four dimensions separate:
1. Epistemic kind: FACT / MODEL / HYPOTHESIS / OPEN / FICTION.
2. Evidence support: E0 unassessed / E1 source-linked / E2 corroborated / E3 reproduced / E4 reviewed or formalized. These categories are not a universal ladder; record method and scope.
3. Software status: PLANNED / PROTOTYPE / IMPLEMENTED / TESTED / VERIFIED.
4. Safety gate: clear / review / blocked.

Agreement among AI agents does not constitute independent evidence. A link in the knowledge graph is a relationship to inspect, not proof of causal connection.

## Prioritization

Six user-visible 0–5 dimensions: knowledge gain, cross-domain reuse, relevance, feasibility, motivation and evidence readiness. Current balanced weights: 0.24 / 0.22 / 0.18 / 0.16 / 0.10 / 0.10. Cost and risk reduce the index. The safety gate is separate: blocked work receives zero priority; review requires human review.

Pareto comparison maximizes knowledge gain, reuse, relevance and feasibility while minimizing cost and risk. It exposes non-dominated options; it does not select someone's values or decide the truth of a claim. Weights can be changed in the client.

The priority index is a planning heuristic only. It is not a truth score, health score, attention score, diagnosis, intelligence measure or human-worth score.

## Cross-domain map

- Numeria: statistics, probability, rates, survival curves, effect sizes and sensitivity analysis.
- Lumen: information flow, code, provenance, schemas and stable concept IDs.
- Gaia: cells, molecular biology, evolution, aging and repair.
- Gravitas: dynamics, feedback, time scales, constraints and resource budgets.
- Noema: learning, memory, retrieval and feedback design.
- Harmonia: cooperation, tissue ecology, microbial communities and collective systems.
- Astra: evidence, uncertainty, source review, consent, privacy and governance.

Chemistry and biochemistry connect molecular mechanisms; computing makes the models executable. No domain is silently reduced to another: all cross-domain interfaces need explicit variables, units, assumptions and evidence.

## OMNI aging as a worked case

OMNI's *Why Does Life Have to Age?* was published 7 December 2026. The user-provided page snapshot on 1 January 2027 displayed 9,886 views, 129 likes and 33,100 channel subscribers. These are platform metadata, not scientific evidence. The full transcript had already been supplied; the new excerpt adds page metadata and channel framing.

The case links cultured-cell replicative limits, telomere attrition, telomerase, senescence, DNA-damage responses, SASP, immune clearance, stem cells, tissue repair, evolution and resource trade-offs. Every mechanism must retain its cell type, context, timescale and endpoint.

### Evidence updates
- Telomere attrition can limit abnormal proliferation and act as a tumour-suppressive barrier; generalized telomerase activation is not a safe universal rejuvenation strategy. [Nature Reviews Genetics, 2026](https://www.nature.com/articles/s41576-026-01001-w)
- Senescence is context-dependent: it can contribute to tumour suppression, repair and tissue homeostasis, while persistent senescent cells can contribute to chronic pathology. [EMBO Journal, 2026](https://link.springer.com/article/10.1038/s44318-026-00922-w)
- Six completed human clinical studies and one additional ongoing study of senolytic/senomorphic interventions were included in a 2026 systematic review; samples and follow-up were limited and efficacy/long-term safety remain unestablished. These interventions remain investigational, not self-treatment. [British Journal of Clinical Pharmacology, 2026](https://onlinelibrary.wiley.com/doi/full/10.1002/bcp.70871)
- The 2023 Hallmarks of Aging framework describes twelve interconnected areas, not one fully quantified causal model. [Cell / PubMed](https://pubmed.ncbi.nlm.nih.gov/36599349/)

## Research candidates
1. RQ-AGING-NET — Which causal edges among aging hallmarks have intervention or longitudinal support in a defined cell/tissue context?
2. RQ-SEN-CTX — When does senescence protect, repair or harm, stratified by cell type, trigger, duration and tissue context?
3. RQ-REPAIR-BUDGET — How sensitive are repair/defence/growth toy models to assumptions and parameter ranges?
4. RQ-GEN-CODE — How robust is the genetic code under explicit mutation and error-cost models?
5. RQ-CELL-GROUP — How does group context alter developmental potential, keeping human in-vitro evidence separate from animal models?
6. RQ-COMPLEXITY — Which mechanisms and historical evidence explain endosymbiosis, cooperation and complex-life transitions? Next OMNI transcripts are still needed.
7. RQ-LEARNING-LOOP — Which sequence of short input, retrieval, feedback and spaced review is practical for Matrixgame learning quests?
8. RQ-HEALTH-ROUTINE — Which voluntary low-risk daily actions are supported by public-health evidence, without diagnostic or medical scoring?

## Learning and wellbeing boundary

A low-friction learning loop is: one question → one source segment → closed-book recall → source comparison and correction → revisit later. A 2026 meta-analysis of 53 classroom studies / 7,303 learners reported average effects for retrieval (g=0.37), spacing (g=0.20) and interleaving (g=0.40), with important moderators. These are group-level learning findings, not an individual treatment for attention problems. [Educational Psychology Review, 2026](https://link.springer.com/article/10.1007/s10648-026-10225-5)

WHO's 4 November 2026 fact sheet links regular physical activity with physical and mental health, sleep and brain health. It is general population guidance, not an individualized plan. [WHO](https://www.who.int/news-room/fact-sheets/detail/physical-activity)

The Matrixgame can provide structure, accessible learning, voluntary habit prompts and a bridge to human support. It cannot restore mental health by itself, diagnose conditions, recommend medication or replace clinical care. Private questions and wellbeing notes remain local/private and are excluded from public artifacts.

## Implementation and tests

- Research Orchestrator v0.1.0 is a dependency-free JavaScript adapter in `web/research-orchestrator-v0.1.js`.
- Node test: 17 assertions.
- v0.4.1 UI integration: 23 static integration assertions plus 16/16 embedded runtime checks.
- Current UI snapshot: 37 sources, 22 ResearchSignals, 9 Life Lab missions, 8 research candidates and 15 total quest candidates.
- Windows/Chrome visual smoke test remains manual. Offline HTML generates connector handoffs; it cannot directly call authenticated ChatGPT connectors.

## Privacy and governance

Research cards default to `LOCAL_ONLY_UNTIL_EXPLICITLY_SHARED`. A question is not automatically a GitHub issue, public note or task. Personal wellbeing notes are not written to the public repository. Human review remains required for consequential external writes, merges and publication.
