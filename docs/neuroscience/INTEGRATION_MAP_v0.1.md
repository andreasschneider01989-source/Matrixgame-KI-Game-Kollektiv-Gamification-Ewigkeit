# Neurobiology Lab – Integration Map v0.1

**Status: PROPOSED.** This file records integration targets; it does not claim that the modules are already wired together.

## Existing Matrixgame bridges

| Existing area | Proposed contribution | Boundary |
|---|---|---|
| Claim Graph / Transcript IR | Preserve transcript utterances, source offsets, claim candidates, evidence states, and independent corroboration. | Transcript statements do not become verified biology automatically. |
| Causal State Engine / Causal Graph Adapter (`feature/causal-state-engine-2026-12-03`, `feature/causal-graph-adapter-2026-12-03`) | Reuse typed state transitions and provenance-aware causal edges for reviewed mechanisms. | A `CAUSES` edge requires a scoped causal model, evidence references, and human review. Otherwise use a proposal edge. |
| Existence Loop Decision Core (`feature/existence-loop-decision-core-2026-12-22`) | Map perception/state → candidate action → outcome → prediction error → updated policy. | Do not reduce a biological decision to a single transmitter level or a single reward scalar. |
| Cognitive Lab Constraint Engine (`feature/cognitive-lab-constraint-engine-2026-12-22`) | Express safety limits, uncertainty gates, test requirements, and reversible action constraints. | Never use a toy model to diagnose or prescribe. |
| Human Flourishing Seven Domains (`feature/human-flourishing-seven-domains-2026-11-27`) | Connect learning outcomes to human-centred measures such as functioning, recovery, relationships, and quality of life. | A wellbeing score is not a neurotransmitter measurement or clinical endpoint. |
| Synapse Signal Lab v0.1 | Keep molecular target/mechanism teaching for selected medicines as a separate layer. | Do not mix a medication mechanism card with individualized treatment advice. |

## Shared event contract

Suggested shared objects:

- `NeuronState`: membrane potential abstraction, firing event history, cell type, location, state provenance.
- `SynapseState`: pre/post neuron IDs, transmitter(s), receptor(s), release/clearance mechanisms, efficacy, eligibility trace.
- `SynapticEvent`: action-potential arrival, calcium entry, vesicle fusion, release, receptor response, integration, clearance.
- `PlasticityEvent`: pre/post timing, local calcium abstraction, eligibility trace, teaching signal, weight delta, evidence/model status.
- `DecisionEvent`: context snapshot, candidate actions, constraints, selected action, predicted outcome, observed outcome, prediction error, user-confirmed interpretation.

Keep the event chain interoperable with `WorkPacket`, `UnitState`, `Action`, `Event`, and `WorldSnapshot`, but do not collapse the biology-specific objects into generic game units.

## Epistemic and safety gates

1. Source transcript → `SOURCE_ASSERTION` / E0 until reviewed.
2. Independently supported mechanism → reviewed fact with scoped sources.
3. Numerical simulation → `MODEL` with explicit units and assumptions; toy values remain dimensionless.
4. Uncertain biological interpretation → `HYPOTHESIS` or `OPEN`.
5. Clinical statement → separate clinical evidence and treatment-scope review.
6. Direct remote-influence claim → remains unverified without reliable independent evidence; never creates a causal edge or personalized threat/action prediction.

## Proposed next adapter

Build a `NeurobiologyToCausalStateAdapter` that emits typed events and state deltas but does not infer a real causal relation from mere co-occurrence. Then build a `PlasticityLearningAdapter` for a small controlled task and compare biological abstraction, conventional ANN, and spiking network side by side.