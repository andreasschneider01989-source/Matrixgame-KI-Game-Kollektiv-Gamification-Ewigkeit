# Matrixgame integration contract — Neurobiology v0.2

**Status: PROPOSED.** v0.2 adds a standalone engine and teaching lab. The adapters below are specifications, not claims that every bridge is already wired.

| Matrixgame object | Neurobiology specialization | Rule |
|---|---|---|
| WorkPacket | NeuroExperimentSpec | Task, hypothesis, model version, assumptions, sources, random seed, tests |
| UnitState | NeuronState or SynapseState | Neuron and synapse remain distinct typed entities |
| Action | SpikeAction, ReleaseAction, ApplyModulatorAction, decision action | Actor, target, time index and model status |
| Event | SynapticEvent, PlasticityEvent, DecisionEvent, OutcomeEvent | Timestamp and source/model provenance |
| WorldSnapshot | NeuroNetworkSnapshot | Membrane abstractions, synapse weights/traces, events, assumptions and units |

Suggested flow:

`Input → NeuronState → SynapticEvent → NetworkIntegration → DecisionState → Action → OutcomeEvent → PredictionError → PlasticityUpdate → WorldSnapshot`

A neuroscience event should preserve `epistemicStatus`, `modelRef`, `timeIndex`, `unitSystem` and optional `sourceRefs`. It must not infer causation from co-occurrence alone.

## Adapter sequence

1. ClaimGraphToNeuroExperimentAdapter: selects reviewed claims and retains transcript offsets/evidence.
2. NeurobiologyToCausalStateAdapter: emits typed events and state deltas; no automatic causal edges.
3. PlasticityToDecisionAdapter: exposes eligibility/weight changes to a defined learning task.
4. DecisionToHumanFlourishingAdapter: maps outcomes only to explicitly chosen, observable functioning measures.
5. ClinicalMechanismCardAdapter: displays mechanisms, sources, uncertainty and risks; has no dose or individualized medication-ranking output.

## Existing module targets

- Claim Graph / Transcript IR: provenance and review status.
- Causal State Engine / Graph Adapter: only scoped, reviewed mechanisms.
- Existence Loop Decision Core: state, options, constraints, action, result, update.
- Cognitive Lab Constraint Engine: safety boundaries and uncertainty gates.
- Human Flourishing: functioning, relationships, sleep, stability and recovery.

These are proposed links, not completed integration claims. Keep v0.1 branch preserved; keep v0.2 changes separate; no main-branch merge without source review, code review, accessibility/browser testing and explicit release approval.
