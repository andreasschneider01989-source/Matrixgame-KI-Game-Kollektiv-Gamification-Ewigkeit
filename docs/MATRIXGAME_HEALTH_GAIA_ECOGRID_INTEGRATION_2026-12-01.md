# Matrixgame Integration: Health, Recovery, Gaia and Grid Simulation

**Date:** 2026-12-01  
**Status:** Research/design specification; not a clinical tool, ecological forecast, or implemented feature.  
**Branch:** `docs/health-gaia-ecogrid-integration-2026-12-01`

## Mission

Connect personal health and recovery, collective human flourishing, planetary health, deterministic grid simulation, and the Infinity Canvas without turning people or ecosystems into simplistic scores.

Guiding principle: **Nicht verbieten, sondern überbieten.** Create attractive, safe, meaningful alternatives and supportive environments rather than relying on shame, coercion, or punitive mechanics.

## 1. Evidence labels

- **FACT:** supported by an identified source within its stated scope.
- **MODEL:** an explicit simplification used for simulation or product design.
- **HYPOTHESIS:** a plausible proposition requiring testing.
- **OPEN:** unresolved or insufficiently evidenced.
- **FICTION:** narrative/game-world content only; never presented as real-world evidence.

Agent agreement does not upgrade a claim to FACT. Human review remains the publication and implementation gate.

## 2. Health and human flourishing

### 2.1 WHO reference

The WHO Constitution defines health as physical, mental and social well-being, not merely the absence of disease or infirmity. The WHO's health-promotion glossary also describes health as a resource for everyday life and connects health with peace, housing, food, education, social justice, a stable ecosystem and sustainable resource use.

For Matrixgame, use these as connected domains:
- **Physical:** sleep, movement, nutrition, preventive and appropriate medical care, safety.
- **Mental:** emotional wellbeing, attention, learning, psychological safety, recovery and access to professional care.
- **Social:** trusted relationships, belonging, communication, meaningful participation and material security.
- **Agency and meaning:** autonomy, informed choice, competence, purpose and the ability to ask for help.
- **Planetary conditions:** clean air and water, safe housing, stable climate, biodiversity and healthy environments.

This is a product framework, not a new WHO diagnostic definition. Do not calculate a single "health", "happiness", intelligence or human-worth score.

### 2.2 Measure process and outcomes separately

- Activity/output: a quest was started or completed.
- Subjective experience: optional self-report of usefulness, energy, stress or autonomy.
- Objective outcome: a defined measure with unit, baseline, observation window and provenance.
- Side effects: increased stress, compulsive use, exclusion, privacy cost or ecological burden.
- Uncertainty: missing data, confounders and alternative explanations.

One person's short observation cannot establish causality or clinical efficacy. Self-ratings are not validated clinical instruments unless a validated instrument is explicitly used as such.

## 3. Recovery and substance-use safety

### 3.1 Product principle

Recovery is not a willpower contest and not a leaderboard. Offer voluntary, evidence-aware supports and meaningful alternatives:
- immediate, achievable activities that produce mastery or enjoyment;
- physical activity appropriate to the person's condition;
- regular sleep and daily structure;
- social connection, peer support and professional treatment access;
- learning, creative projects, nature and purposeful contribution;
- practical friction reduction around high-risk situations;
- a non-punitive route back after a lapse.

These are supportive options, not a substitute for clinical care or a guarantee against relapse.

### 3.2 Evidence-aware care

WHO/UNODC standards call for accessible, ethical, evidence-based treatment for drug-use disorders. For stimulant-use disorders, the ASAM/AAAP guideline identifies contingency management as a primary evidence-supported component, alongside approaches such as CBT, community reinforcement and the Matrix Model. The appropriate care plan is individual and clinician-led.

The game must not:
- diagnose substance-use disorder or infer it from behaviour;
- recommend starting, stopping or changing medication;
- promise that one medication "detoxes" or reverses stimulant exposure;
- encourage obtaining unknown substances or products from illicit markets;
- substitute a game, chatbot, peer group or self-help routine for emergency or professional care;
- shame a person for cravings, lapses, treatment choices or asking for help.

### 3.3 Unknown substances, toxins and oxidative stress

Unknown or illicit-market substances can have uncertain identity, dose, potency and adulterants. The safest option is not to consume unknown substances. If poisoning or an acute medical emergency is suspected, contact emergency medical services.

"Free radicals" and reactive oxygen species are not synonymous with a mysterious external toxin burden: they also arise in normal metabolism and participate in signalling. Oxidative stress is a specific imbalance studied in defined biological contexts. Do not infer it from mood, fatigue, a game score or a generic symptom list.

The liver, kidneys, lungs and other systems perform normal metabolism and elimination. Avoid detox claims, extreme cleanses or unverified supplements. The project may teach basic physiology but must not prescribe detox protocols.

## 4. Motivation: "Nicht verbieten, sondern überbieten"

Use reinforcement and choice architecture ethically:
1. Ask what the player wants to move toward; do not assume.
2. Offer at most a few clear, reversible options.
3. Make the smallest useful action visible and easy to start.
4. Give feedback about the action or skill, not the person's worth.
5. Support competence, autonomy and social connection.
6. Make pause, skip, abstain and regeneration normal actions.
7. Avoid streak-loss, countdown pressure, manipulative variable rewards, shame, FOMO and compulsive engagement.
8. Let the player choose intensity; do not claim to control dopamine, serotonin or other neurotransmitters.

A successful session may be a completed task, a useful insight, asking for support, or choosing to rest.

## 5. Planetary health and Gaia

Use the planetary-health perspective: human health depends on functioning natural systems. For ecological projects:
- protect native biodiversity and existing ecosystems;
- restore degraded land with local participation and ecological expertise;
- distinguish natural deserts, savannas and grasslands from degraded land;
- require site-specific water budgets before planting or irrigation;
- evaluate soil, water, carbon, biodiversity, land rights, maintenance and lifecycle costs;
- treat cyanobacteria/biocrusts, mycorrhiza and native vegetation as research modules with context-specific evidence, not universal fixes;
- never equate greener map pixels with ecological success.

The simulation is an educational toy model until calibrated and validated against real observations.

## 6. Grid simulation architecture

### 6.1 Preserve existing authority

Reuse the existing work rather than create parallel engines:
- BoulderDash Phase 1/2/3: deterministic GameConfig, validated JSON levels, GameModel authority, editor isolation, and entity synchronization.
- MACHX Second Earth Quest 009 / issue #94: water, soil and plant growth; inspect the existing Gaia hydrology module before implementing another.
- Issue #97: Java simulation snapshot → LUMINI → Infinity Canvas.
- Issue #69 / PR #70: local-first typed Canvas MVP.
- Issue #72 / #73: opt-in Better Life Loop and first playable mission card.
- Issue #18 and #24: mental safety, ADHD/SUD evidence, Positive Change Lab.

### 6.2 Proposed ecological state layer

Keep ecological variables in an isolated module/sidecar. Do not alter the stable BoulderDash tile alphabet or physics until a separate reviewed change is approved.

Candidate cell state:
- `soilWater` (mm equivalent or explicitly declared toy unit)
- `surfaceWater` (mm equivalent or toy unit)
- `soilQuality` (dimensionless 0..1)
- `vegetationCover` (0..1)
- `biocrustCover` (0..1)
- `biomass` (declared mass unit or normalized toy unit)
- `surfaceTemperature` (°C only when driven by a defined model; otherwise normalized toy value)
- `erosionRisk` (0..1)
- `biodiversityIndicator` (explicitly defined proxy, not species richness unless measured)

Do not include all variables in the first implementation. Start with a tiny water-budget fixture and one plant agent as specified in issue #94.

### 6.3 First deterministic model

For a single cell and one fixed timestep:

`water_next = water_current + precipitation + inflow - infiltration - evapotranspiration - runoff`

The terms must use consistent units and a declared time interval. The balance residual must be within a documented tolerance. No water or biomass may become negative. Growth must be bounded by water, light/energy and a declared growth-rate parameter.

This is a teaching model, not a regional weather, climate, plant-physiology or carbon-cycle forecast.

### 6.4 Reproducibility and validation

Every run records:
- schema and engine version;
- scenario ID and seed;
- timestep and units;
- input parameters and data provenance;
- assumptions and epistemic labels;
- initial and final state hashes;
- water/mass-balance residuals;
- test results and known limitations.

Identical inputs and version must produce identical outputs within declared numeric tolerances. Include dry-limit, non-limiting growth, non-negative state, conservation, serialization round-trip and rejected-agent-proposal tests.

## 7. WorldSnapshot and Infinity Canvas

One authoritative simulation engine; multiple read-only views:
- Java GameModel / Second Earth engine computes the state.
- A versioned WorldSnapshot exports entities, variables, relations, events, provenance and units.
- LUMINI validates and routes the snapshot.
- Infinity Canvas renders and inspects it.
- The Canvas may change only view/layout state, never canonical simulation state.
- AI agents may propose changes, but typed validation and explicit human approval are required before any canonical world mutation.

Do not create a second renderer or duplicate physics. Reconcile PR #70 and PR #85 before extending Canvas functionality.

## 8. Bounded delivery sequence

1. **Audit:** inspect the actual repository code and existing Gaia hydrology implementation; map issues #15, #18, #24, #69, #72, #73, #94 and #97.
2. **Fixture:** define one tiny deterministic soil-water/plant fixture; no broad climate claims.
3. **Core:** implement water accounting and growth only in an isolated module; preserve stable BoulderDash.
4. **Tests:** conservation, non-negativity, dry limit, bounded growth, deterministic replay and invalid-input rejection.
5. **Snapshot:** export one read-only WorldSnapshot with units, provenance and epistemic status.
6. **Canvas:** load and inspect the snapshot through the existing adapter; no physics in the renderer.
7. **Review:** report measured results, missing data, trade-offs and limitations; human approval before merge.

## 9. Privacy and autonomy

Public repository content must contain generic architecture, public references and synthetic examples only. Do not commit personal health data, diagnoses, substance-use history, medication details, diary entries, account identifiers or personal check-ins. Private reflection remains local and opt-in. Export is explicit, sanitized and revocable.

No autonomous treatment action, medication change, public post, purchase, message, or real-world ecological intervention. Human consent, professional expertise and applicable permissions remain required.

## 10. References

- WHO Constitution: https://www.who.int/about/governance/constitution/
- WHO Health Promotion Glossary 2021: https://iris.who.int/handle/10665/350161
- WHO/UNODC, International Standards for the Treatment of Drug Use Disorders (2020): https://www.who.int/publications/i/item/international-standards-for-the-treatment-of-drug-use-disorders
- ASAM/AAAP Clinical Practice Guideline on Stimulant Use Disorder: https://pmc.ncbi.nlm.nih.gov/articles/PMC11105801/
- NCBI/SAMHSA, Treatment for Stimulant Use Disorders — Approaches to Treatment: https://www.ncbi.nlm.nih.gov/books/NBK576540/
- NIH NCCIH, Detoxes and Cleanses: https://www.nccih.nih.gov/health/detoxes-and-cleanses-what-you-need-to-know

## Definition of done

A small, tested ecological state fixture can be reproduced, serialized, inspected in the existing Canvas path, and explained without claiming real-world climate prediction. The health/recovery design is privacy-preserving, non-coercive, clinically bounded and does not gamify human worth.
