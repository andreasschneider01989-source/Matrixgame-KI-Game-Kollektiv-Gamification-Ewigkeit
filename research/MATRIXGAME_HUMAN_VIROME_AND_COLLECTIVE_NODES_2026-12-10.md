# Matrixgame Research Note: Human Virome, Phage Ecology & CollectiveNode Roles

**Date:** 2026-12-10  
**Source report:** “Das menschliche Virom im Matrixgame”, supplied report dated 2026-09-03  
**Media source:** Kurzgesagt, “Diese neuen Viren verändern alles!”, published 2025-12-18  
**Status:** SOURCE-LINKED RESEARCH NOTE + PROPOSED MODEL  
**Implementation status:** DOCUMENTED; no virome simulator is implemented by this note

## 1. Executive synthesis

The source report contains a useful Matrixgame idea: biological systems are not explained by dividing every entity into “friend” and “enemy”. Bacteriophages can suppress bacterial populations, coexist with bacterial hosts, or alter host traits through lysogeny. Their effects depend on the host, phage lifecycle, ecological setting and measured outcome.

The strongest reusable idea is therefore **context-dependent interaction**, not a universal “good virus / bad virus” classification. In Matrixgame terms, store entities once and represent their roles and interactions as typed, evidence-linked relationships.

The original report labels its proposal “WISSENSCHAFTLICH VALIDIERT”. That label is not adopted here. The cited biology has literature support at the level described below; the report’s equations, Java snippets, XP values and Matrixgame analogies have not thereby been scientifically or technically validated.

## 2. Evidence audit and corrections

### 2.1 Human virome size

**FACT — source-linked estimate:** A 2021 review describes the human virome as highly diverse and gives an approximate estimate of 10^13 viral particles per person. The same review emphasizes heterogeneity across people and body sites. This is an estimate, not a direct count that applies identically to every individual.

**Correction:** Do not encode “97% of all human viruses are bacteriophages” as a universal fact. The sources checked for this integration support that bacteriophages are a major component of the human gut virome, but they do not establish that precise percentage as a universal body-wide constant.

### 2.2 Phage host range and ecological effects

**FACT:** Bacteriophages infect bacteria. Their host ranges can be narrow and strain-dependent. Phage–bacteria relationships include predation, bacterial resistance, lysogeny and context-dependent effects that can be mutualistic or antagonistic.

**Correction:** Host specificity does not mean “the phage recognizes harmful bacteria”. A phage targets compatible bacterial hosts through biological recognition mechanisms; whether a host strain is beneficial, harmful or neutral to a wider ecosystem is a separate property. A model must therefore store host range and host effects separately.

### 2.3 Lysogenic conversion and the cholera example

**FACT:** CTXφ is a filamentous, lysogenic bacteriophage whose genome carries the genes for cholera toxin. Its role is a documented example of phage-associated transfer of a virulence trait in *Vibrio cholerae*.

**Terminology correction:** The relevant entity is **CTXφ, a bacteriophage**, not a generic “cholera virus”. The Matrixgame role should be named something like **LYSOGENIC_CONVERSION** or **VIRULENCE_GENE_CARGO**, not a moralized “evil virus”.

### 2.4 MRSA is a separate mechanism, not a shorthand for viral corruption

Methicillin resistance in MRSA is associated with the SCCmec mobile genetic element and mec genes such as mecA or mecC. Phage-mediated transduction of SCCmec material has been demonstrated in specific experimental settings, but that is a distinct, qualified horizontal-transfer mechanism. It should not be collapsed into the same simple example as CTXφ or treated as a generic “MRSA modifier virus”.

### 2.5 Oncolytic viruses

**FACT:** Oncolytic virotherapy uses selected naturally occurring or engineered viruses as a cancer-treatment strategy. Mechanisms described in the literature include direct tumour-cell lysis, immune activation and changes to the tumour microenvironment.

**Model boundary:** This is a therapeutic application, not evidence that oncolytic viruses are ordinary beneficial members of the native human virome. Keep it as a related but separate interaction domain. Do not reduce the mechanism to “cancer cells have weak virus defence”; that is not a sufficient general description of the therapeutic field.

## 3. Matrixgame mapping: one entity model, contextual roles

The repository already has a documented cross-disciplinary architecture and a small tested Python science library. The current **matrixgame_science** package includes a population-level **replicator_step** in **biology.py** and multi-objective **pareto_frontier** analysis in **collective.py**. It does **not** currently expose a virome simulator or a **CollectiveNode** class. **CollectiveNode** should therefore be treated as a proposed shared contract / architecture concept, not as an implemented class.

| Biological concept | Proposed Matrixgame role | Modeling boundary |
|---|---|---|
| Bacteriophage | **PHAGE_PREDATOR** capability on a shared node | Explicit host-range edges; not “pathogen-only” targeting |
| Mutualistic phage–bacteria interaction | **CONTEXTUAL_MUTUALISM** relationship | Positive effect belongs to a scoped interaction, not permanently to the virus identity |
| Lysogenic phage / CTXφ | **LYSOGENIC_CONVERSION** or **GENE_CARGO** capability | Record the affected host trait, context and evidence |
| Oncolytic virus | **THERAPEUTIC_INTERVENTION** role in a separate cancer-therapy model | Do not merge this with normal gut-phage ecology |
| Bacteria, host cells, immune cells | Distinct entity kinds in the same graph | Do not equate bacterial phages with human NK cells; their hosts and biological functions differ |

### Proposed minimal data contract

The first version should use a shared node record and typed interaction edges, rather than four unrelated subclasses.

~~~yaml
model_id: "matrixgame.bio.virome.balance.v0.1"
status: "PLANNED"
claim_status: "MODEL"
nodes:
  - id: "phage.example"
    entity_kind: "BACTERIOPHAGE"
    roles: ["PHAGE_PREDATOR"]
    evidence_refs: ["source.phage-review"]
    state: {}
  - id: "bacteria.example"
    entity_kind: "BACTERIAL_STRAIN"
    roles: ["BACTERIAL_HOST"]
    evidence_refs: []
    state: {}
edges:
  - id: "interaction.example"
    source: "phage.example"
    target: "bacteria.example"
    interaction_mode: "LYTIC"
    host_range: "EXPLICIT_EDGE"
    effect_scope: "BACTERIAL_POPULATION"
    effect_direction: "CONTEXT_DEPENDENT"
    provenance: []
~~~

The example is a schema sketch, not a validated schema. Before executable use, each state variable and parameter needs a definition, unit or explicit dimensionless interpretation, valid range, evidence status and provenance. Missing values must remain unknown rather than being silently replaced with zero.

**Design rule:** put effects on relationships and in context. Do not assign each virus a single universal **symbiosisFactor** or **isHarmful** boolean. One host interaction can be harmful to a bacterial strain while indirectly changing another population or the wider ecosystem in a different way.

## 4. Formula and code audit

The source report’s proposed formulae are retained as historical ideas, not adopted as canonical Matrixgame mathematics:

- **Φ_Virom** has no complete variable, unit, normalization or aggregation contract. Its result cannot currently be interpreted as a validated health or ecosystem measure.
- **S_total** can have a zero denominator and combines quantities whose scales and units are not defined.
- **P_corrupt** uses “voluntariness” as a biological input without an appropriate operational definition for bacterial hosts.
- **E_onko** does not define measurable scales for detection, immune activation or cancer defence. It is not yet a reproducible efficiency metric.
- The proposed XP amounts are game-design placeholders, not scientific measurements or evidence of therapeutic benefit.

The Java fragments are illustrative sketches, not verified implementations. They use unseeded **Math.random()**, mutate shared node state directly, repeatedly scan all nodes, and do not define a deterministic tick contract, parameter validation, event provenance or tests. They should not be copied directly into the simulation engine. A future stochastic model must use an explicit seed and record it; a deterministic baseline is preferable for the first testable slice.

## 5. Next Matrixgame quest

### Quest 7 — “Das Virom verstehen: Host Range, Wechselwirkungen und Kontext”

**Stable ID:** quest.bio.virome.collective-node.001  
**Status:** PLANNED  
**Research type:** evidence-aware biology model + learning quest  
**Implementation issue:** [#233 — Evidence-aware human-virome model](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/233)

**Objective:** build a small, reproducible educational model that distinguishes phage host range, lytic and lysogenic interaction modes, contextual ecological effects, and the separate therapeutic use of oncolytic viruses.

**Steps:**

1. **RECOGNIZE:** describe the human virome and distinguish bacteriophages from viruses that infect human cells.
2. **EXPLAIN:** compare lytic and lysogenic interactions; explain why host specificity is not the same as pathogen specificity.
3. **CONNECT:** map phages, bacterial strains and interaction edges onto the shared Matrixgame node-and-relationship contract.
4. **INVESTIGATE:** document CTXφ as a specific lysogenic-conversion example; keep MRSA/SCCmec as a separate transfer example.
5. **MODEL:** define bounded state variables and a deterministic baseline for no phage, a host-specific lytic phage, and a separately parameterized lysogenic interaction.
6. **VERIFY:** test repeatability, host-range constraints, input bounds, immutability and limiting cases; compare assumptions with the cited literature.
7. **TRANSFER:** explain why oncolytic therapy belongs in a separate therapeutic model rather than being merged into gut-phage ecology.

**Acceptance criteria:**

- No unsupported universal “97% phages” assertion.
- Host range is explicit and distinct from an organism’s effect on the wider ecosystem.
- Lytic and lysogenic modes are not conflated.
- Every modeled parameter has a definition, range, units or dimensionless meaning, and provenance.
- Identical versioned inputs produce identical outputs.
- Tests and limitations are published beside the example.
- The result is clearly labeled as an educational model, not clinical advice or a validated biological prediction.

**Reward rule:** optional learning points may be assigned for a sourced explanation, reproducible test and useful correction. Do not award the source report’s fixed XP amounts before an artifact meets the acceptance criteria. No points are attached to a person’s worth, health or intelligence.

## 6. Integration path in the existing repository

- Extend the existing biology layer only after the current foundation and Infinity Canvas dependency chain is reviewed. Do not start a parallel “Virom project”.
- Reuse the evidence/provenance conventions in **matrixgame_science/language.py**.
- Keep multi-objective trade-offs explicit; **matrixgame_science/collective.py** does not impose universal value weights.
- Connect the implementation to the existing Learning Quests catalogue and this research note.
- Once the core model is tested, expose it to other Matrixgame worlds through an adapter rather than copying the biology logic into each game.

**Current status:** this PR stores the research synthesis and registers the quest. It does not modify simulation code, claim a biological simulator is implemented, or run biology tests.

## 7. Sources

1. Kurzgesagt, [“Diese neuen Viren verändern alles!”](https://www.youtube.com/watch?v=Q6p4kz35g4Q), published 2025-12-18. Educational media source for the initial question.
2. Liang & Bushman, [“The human virome: assembly, composition and host interactions”](https://www.nature.com/articles/s41579-021-00536-5), *Nature Reviews Microbiology* (2021). Human virome overview and approximate particle estimate.
3. Shkoporov et al., [“Mutualistic interplay between bacteriophages and bacteria in the human gut”](https://www.nature.com/articles/s41579-022-00755-4), *Nature Reviews Microbiology* (2022). Context-dependent phage–bacteria interactions.
4. Godsil et al., [“Gut phages and their interactions with bacterial and mammalian hosts”](https://journals.asm.org/doi/full/10.1128/jb.00428-24), *Journal of Bacteriology* (2025). Gut phage ecology and host interactions.
5. Davis et al., [“The Vibrio cholerae O139 Calcutta Bacteriophage CTXφ Is Infectious and Encodes a Novel Repressor”](https://journals.asm.org/doi/10.1128/jb.181.21.6779-6787.1999), *Journal of Bacteriology* (1999). CTXφ and cholera-toxin genes.
6. [“Molecular Determinants of β-Lactam Resistance in Methicillin-Resistant Staphylococcus aureus (MRSA): An Updated Review”](https://pmc.ncbi.nlm.nih.gov/articles/PMC10525618/) (2023). SCCmec and mecA/mecC context.
7. [“Oncolytic viruses as cancer therapeutics: From mechanistic insights to clinical translation”](https://pmc.ncbi.nlm.nih.gov/articles/PMC12126799/) (2025). Direct oncolysis, immune activation and translational limitations.

**Repository connections:** docs/MATRIXGAME_CROSS_DISCIPLINARY_MODEL_ARCHITECTURE.md, matrixgame_science/biology.py, matrixgame_science/collective.py, and docs/LEARNING_QUESTS_AND_GAMIFICATION.md.
