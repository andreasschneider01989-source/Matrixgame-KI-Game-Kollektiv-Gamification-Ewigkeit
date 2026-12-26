# Matrixgame Synapse Signal Lab v0.1

A small, dependency-free browser learning prototype connecting three existing Matrixgame workstreams:

- `docs/NEUROTRANSMITTER_ADHD_SUBSTANCE_AND_RECOVERY_QUEST_2026-12-25.md` — evidence-aware didactics for neurotransmitters, ADHD, substance-use care and recovery.
- `docs/RITALIN_QUEST_CARE_ACCESS_AND_EVIDENCE_MODEL_2026-12-12.md` (maintained on its own draft branch) — clinician-led care-access state machine.
- `docs/KNOWLEDGE_NODE_AND_EVIDENCE_SCHEMA.md` — evidence-aware knowledge nodes and provenance.

## Run

Open `synapse_signal_lab_v0_1.html` in a current desktop browser. It has no build step, external packages, server dependency or network calls. The `.html.txt` file is an exact text companion for reading/copying source in editors that otherwise open HTML files in a browser.

## What is implemented

1. **Signalwege:** schematic pathways for baseline synaptic transmission, methylphenidate, amphetamine, bupropion and risperidone.
2. **Molecule cards:** neutral parent-compound formulas, salt-form caveats, selected mechanism notes and non-exhaustive safety/interactions.
3. **Learning quest NQ-01:** four fixed knowledge-check questions with explanations and voluntary scoring.
4. **Transcript → Model IR:** local text segmentation, source URL and per-segment timestamp fields, heuristic node-type suggestions, separate claim-verification and rendering-approval flags, and JSON export.

## Scientific and safety boundary

- This is educational software, not a medical record, diagnostic tool, treatment recommender, dose calculator or clinical predictor.
- It does not evaluate whether a medication is suitable for a person and does not recommend combinations.
- Do not use the visualizer to start, combine, stop or alter medication. Clinical questions belong with a qualified prescriber/pharmacist.
- Risperidone is not an antidote for stimulant intoxication or overdose.
- Neurons do not consciously decide whether to accept a transmitter. Receptor binding, membrane potentials and intracellular signalling are biological processes; synaptic plasticity is not reducible to transmitter dwell time alone.
- Game points never reward medication use, dose, abstinence, relapse-free streaks or inferred neurotransmitter levels.
- The transcript tool is a heuristic segmentation aid. It does not fact-check text and never emits executable code. Every node starts `UNREVIEWED`; facts, models, hypotheses and fiction must remain distinct.
- User-pasted transcript text stays in the current browser page. The export is initiated locally by the user. Do not put private health details or private third-party content into public repository artifacts.

## Transcript IR contract

`transcript-ir.schema.json` describes the exported `matrixgame.transcript-ir/0.1` object. The critical invariants are:

- `reviewRequired: true`
- `executable: false`
- `claimsVerified: false`
- `approvedForRendering: false` until manually checked
- `sourceUrl` plus optional per-segment `sourceTimestamp` preserve traceability
- `claimsVerified` is a separate manual review state; changing `evidenceStatus` alone does not verify a claim

Future adapters may compile reviewed nodes to a read-only knowledge graph, quest, diagram or simulation input. The renderer must remain separate from the canonical model and must not perform clinical or external actions.

## Sources used for the educational content

- PubChem compound records for methylphenidate, bupropion and risperidone (parent-compound formulae).
- Ritalin Adult Fachinformation (methylphenidate indication, monitoring and psychiatric warnings).
- Zyban / Elontril product information (bupropion pharmacology, dose-dependent seizure risk, CYP2D6 inhibition and interactions), plus 2026 German sources on current market availability and off-label smoking-cessation use.
- Risperdal Fachinformation (receptor pharmacology and safety information).
- NICE ADHD guideline NG87, recommendation 1.7.19 (acute psychotic/manic episode and ADHD medication review).

See the source links in the HTML footer and the linked Matrixgame research note for context and limitations.

## Verification

Run:

```bash
node tests/synapse-signal-lab-v0.1.test.cjs
```

The current test checks inline JavaScript syntax, expected molecule/pathway and safety markers, source links, and the absence of dose input controls. It is a static test, not a clinical validation or full browser interaction test.

## Status

`v0.1` is an initial interactive learning slice. It has not been merged to `main`. No clinical functionality, user-specific health record or automated prescribing logic is implemented.