# Neurons, Synapses, Plasticity & Decision Learning — Matrixgame v0.2

**Status:** research-informed teaching model, not a validated physiological simulator or clinical decision-support system. All simulator values are dimensionless.

## Executive model

Keep five layers separate:

1. Cell and synapse: neuron, axon, dendrite, receptors, transporters, enzymes and glia.
2. Signal dynamics: spikes, transmitter release, receptor response, membrane integration and clearance.
3. Plasticity: coincidence, spike timing, eligibility traces and modulatory signals.
4. Decision and behaviour: expectation, action selection, prediction error, habit, threat and safety learning.
5. Clinical/social context: health, substance-use patterns, treatment, relationships and functioning. These are never inferred from simulator values.

## 1. Neuron versus synapse

A **neuron** is a cell specialized for receiving, integrating and transmitting signals. A typical neuron has dendrites, a cell body (soma), an axon and axon terminals. A **synapse is not a second neuron**: it is a specialized communication junction between a sending element and a receiving element. Many synapses connect an axon terminal to a dendrite or soma, but other arrangements exist. Neurons also form synapses with muscle fibres and gland cells. A neuron may be presynaptic at one synapse and postsynaptic at another. Neurons exist in the brain, spinal cord and peripheral nervous system.

At a chemical synapse, the presynaptic side usually contains vesicles and release machinery. The postsynaptic side contains receptor proteins. The synaptic cleft is the extracellular gap between them. Electrical synapses differ: gap junctions allow ionic current to pass directly between cells.

## 2. What pre- and postsynaptic activity mean

- **Presynaptic activity:** activity in the sending neuron, especially whether an action potential reaches its terminal and transmitter is released.
- **Postsynaptic activity:** the receiving cell's response—receptor activation, postsynaptic current/potential, dendritic integration and possibly a postsynaptic spike.

Example: A fires → transmitter is released → B's receptors respond → B's membrane state changes → B may fire. If pre- and postsynaptic activity occur in a relevant relation in time, that particular connection may become eligible for plasticity.

The simple product `x_pre × x_post` is a compact co-activity approximation. It is not a universal biological law. Real plasticity depends on timing, dendritic voltage, calcium, receptor subtype, inhibition, neuromodulation, cell type, location and history.

### Worked arithmetic

For teaching values pre = 0.80, post = 0.75, expected result = 0.50, observed result = 0.90 and learning rate = 0.15:

`eligibility ≈ 0.80 × 0.75 = 0.60`

`teaching signal = 0.90 − 0.50 = +0.40`

`Δw = 0.15 × 0.60 × 0.40 = +0.036`

A model weight of 0.700 would become 0.736 before clipping. These are invented dimensionless values, not brain measurements.

## 3. The gravity-formula analogy

Newton's gravitational formula includes the product of two masses because the interaction depends on both masses:

`F = G × m1 × m2 / r²`

A simple Hebbian teaching formula uses the product of two activity values because joint occurrence matters:

`coactivity = activity_pre × activity_post`

The analogy is structural: multiplication expresses joint dependence. It does **not** mean synaptic plasticity is gravitational attraction, that the equations share a physical derivation, or that neurotransmitter concentration can be substituted for mass. Units, variables and mechanisms differ.

## 4. Chemical synaptic event chain

1. An action potential reaches the presynaptic terminal.
2. Voltage-gated calcium channels open.
3. Calcium-dependent machinery triggers vesicle fusion.
4. Neurotransmitter enters the synaptic cleft.
5. Molecules diffuse and bind to appropriate receptors.
6. Ionotropic receptors affect ion conductance; metabotropic receptors activate intracellular signalling.
7. Excitatory and inhibitory inputs integrate in space and time.
8. The signal ends through reuptake, enzymatic breakdown, glial uptake, diffusion or peptide degradation, depending on the transmitter.
9. Vesicles and transmitter stores are recycled or replenished.

The prototype models a subset of this chain. It does not simulate molecular binding kinetics, realistic ion concentrations, detailed calcium dynamics, vesicle pools or full membrane biophysics.

## 5. Excitation and inhibition are receptor-context dependent

Glutamate is the main fast excitatory transmitter in much of the CNS. GABA is a major fast inhibitory transmitter in much of the mature brain; glycine is particularly important in spinal cord and brainstem. But the electrical effect cannot be assigned from the transmitter's name alone. Receptor subtype, ion gradients, cell type, developmental state and synapse location matter. GABA-A signalling is often inhibitory in mature circuits but can be depolarizing in other contexts; depolarization itself does not always mean increased firing probability.

Therefore the simulator stores receptor sign and gain on each synapse. It does not hard-code a universal chemical sign for every transmitter.

## 6. Hebbian learning and STDP

A rate-based teaching abstraction is:

`Δw ∝ x_pre × x_post`

Used alone, this can make weights grow without bound. Biological networks also use homeostatic plasticity, synaptic scaling, inhibition and other stabilizing mechanisms.

Some synapses show **spike-timing-dependent plasticity (STDP)**. Define `Δt = t_post − t_pre`. In one common illustrative Hebbian rule, pre-before-post (`Δt > 0`) potentiates, while post-before-pre (`Δt < 0`) depresses. An example curve is:

`Δw = A_plus × exp(−Δt / τ_plus), Δt > 0`

`Δw = −A_minus × exp(Δt / τ_minus), Δt < 0`

This is one model family, not a universal rule. STDP varies by synapse, cell type, developmental stage, brain area and modulatory state. A 2023 review discusses its role in memory and the challenge of linking millisecond spike timing to slower behavioural learning.

## 7. Eligibility traces and three-factor learning

An eligibility trace is a temporary local record that a synapse recently experienced relevant activity. It can bridge the gap between neural activity and a later outcome.

`e(t) = decay × e(t−1) + local_pairing_event(t)`

`Δw = learning_rate × e × teaching_signal`

The first two factors encode local synaptic activity. The third may represent reward-prediction error, novelty, salience or another defined modulator. Dopamine participates in several learning and action systems, but the third factor is not identical to “dopamine concentration,” and dopamine is not simply pleasure.

The engine separates local pre/post timing from `applyModulator()`. Its modulator is a dimensionless model input, not a measurement of dopamine or a prediction of medication effects.

## 8. Expected and observed outcomes

A basic prediction error is:

`prediction_error = observed_outcome − expected_outcome`

A temporal-difference form is:

`δ = reward + γ × V(next_state) − V(current_state)`

where `γ ∈ [0,1]` discounts future value. Positive error means better than expected in the task definition; negative error means worse. It is not a direct measurement of human happiness.

Keep reward, prediction error, omission, punishment, threat learning, safety learning and habit distinct. They interact, but should not be collapsed into a single positive/negative neurotransmitter meter.

## 9. Addiction, maladaptive learning and recovery

Addiction is not adequately explained by “too much dopamine.” Research describes interacting reward, motivation, memory, stress, glutamate, executive-control, habit and social/environmental systems. Repeated substance exposure can strengthen associations between a substance, cues, contexts and actions. Withdrawal or prolonged stress can make use function as an attempt to escape discomfort (negative reinforcement). These are population-level research frameworks, not explanations of one person's history.

Recovery also involves new learning. Useful, non-shaming targets include recognising triggers, rehearsing alternative actions, strengthening routines and social support, tolerating temporary urges, recording lapses as information, and rebuilding non-drug sources of reward, connection and competence. The game must reward recovery skills and support-seeking rather than shame or punishment.

## 10. Biological networks, ANNs and SNNs

- **Biological networks:** membrane dynamics, spikes, dendritic computation, chemical/electrical synapses, glia, receptors and diverse plasticity.
- **Conventional ANNs:** numeric activations and parameterized weights, often trained with gradient descent/backpropagation.
- **Spiking neural networks:** time-dependent spike events; some use local timing rules, eligibility traces or hybrid training.

A shared benchmark can compare learning speed, generalization, noise robustness, stability, recovery after a changed task and measured resource use. This is a useful abstraction bridge, not an identity claim. An ANN is not a literal neuron or a faithful brain replica.

## 11. Pharmacology: mechanisms, not miracle labels

| Agent/class | High-level mechanism | Boundary |
|---|---|---|
| Methylphenidate | Inhibits DAT and NET, altering dopamine/noradrenaline reuptake. | Prescription ADHD treatment requires assessment, individual risk-benefit review and monitoring; not a self-directed substitute for illicit stimulants. |
| Amphetamine class | Transporter-substrate actions and vesicular effects differ from methylphenidate. | Compounds and risks are not interchangeable; no dose conversion or use instruction. |
| Atomoxetine | Noradrenaline transporter inhibition. | Non-stimulant ADHD medicine; not a universal replacement. |
| Risperidone | Antagonist actions at D2 and several serotonin receptors, including 5-HT2A. | Not reducible to “dopamine blocker”; risks and benefits require clinical assessment. |
| Senolytics | Research approaches targeting senescent cells. | Cellular-aging field, not neurotransmitter agents; human benefit is not established by biomarker changes alone. |

Upper/downer/hallucinogen are informal experience groupings, not precise mechanism classes. Mechanism cards are not dose-response models. We deliberately avoid sliders that pretend to translate a medication dose into neurotransmitter concentrations, emotional state or productivity.

### ADHD and substance use: clinical boundary

The goal of appropriate ADHD treatment is legitimate, but a simulation cannot make a prescription medically warranted or guarantee methylphenidate. The clinician needs an honest history of childhood symptoms, current functioning, substance-use pattern, medical/psychiatric history, interactions, risks of misuse/diversion, alternatives and monitoring needs. Do not conceal stimulant use or use someone else's medicine. Do not substitute, combine or stop substances or prescriptions based on this model.

As of 27 December 2026, the DGPPN still describes the German ADHS S3 guideline version 2.0 as in preparation; the available 2026 material is a consultation draft, not a final guideline. The draft emphasises functioning, coexisting conditions, patient preferences, multimodal care and a chapter on coexisting substance-related disorders. Older German guidance for methamphetamine-related disorders cautions against simply transferring routine adult-ADHD methylphenidate recommendations to that population. An evidence review of ADHD with co-occurring substance-use disorder identifies important evidence gaps and supports individualized risk-benefit decisions, not a blanket rule.

For stimulant use disorder, evidence-supported care includes structured psychosocial approaches such as contingency management, CBT/relapse prevention, motivational interviewing and community reinforcement, depending on availability and individual need. This is a separate clinical plan from deciding whether ADHD medication is appropriate.

## 12. Matrixgame contract

Suggested entity types:

- `NeuronState`: cell type, region label, membrane abstraction, spike history, provenance.
- `SynapseState`: pre/post IDs, transmitter, receptor, release/clearance settings, weight and traces.
- `SynapticEvent`: spike arrival, release, receptor response, integration and clearance.
- `PlasticityEvent`: spike timing, eligibility trace, modulator, weight delta and assumptions.
- `DecisionState`: task context, candidate actions, predicted outcomes, constraints and policy values.
- `OutcomeEvent`: observation, prediction error, safety/threat evidence and user interpretation.
- `InterventionMechanismCard`: target, mechanism, evidence, uncertainty and risk boundary; no dose field.

Shared flow:

`Input → NeuronState → SynapticEvent → NetworkIntegration → DecisionState → Action → OutcomeEvent → PredictionError → PlasticityUpdate → WorldSnapshot`

This can adapt to `WorkPacket`, `UnitState`, `Action`, `Event` and `WorldSnapshot`. These are proposed adapters, not claims that all bridges are already implemented.

## 13. Epistemic rules

Use distinct labels: `FACT_REVIEWED`, `SOURCE_ASSERTION`, `MODEL`, `HYPOTHESIS`, `OPEN`, `FICTION`. Also distinguish `IMPLEMENTED`, `TESTED`, `PROPOSED`, and `UNKNOWN`. A passing test confirms code behaviour against the test, not the completeness of a biological theory.

Unverified remote-influence claims must not become causal edges, threats or personal predictions. A thought is not evidence that an external agent caused it. Clinical questions belong in careful assessment with qualified professionals and independent evidence.

## 14. Testable quests

- **NPD-02A:** pre-spike creates a release event; concentration decays; receptor context changes postsynaptic-current sign.
- **NPD-02B:** pre-before-post and post-before-pre produce different eligibility signs under the chosen rule; simultaneous discrete-bin spikes have no arbitrary order.
- **NPD-02C:** no modulator means no weight change; positive/negative signals act on the same eligibility trace with opposite signs; weight is bounded.
- **NPD-03:** delayed outcomes act on a retained eligibility trace; trace decays.
- **NPD-04:** reward, omission, punishment and safety tasks remain separately represented.
- **NPD-05:** ANN/SNN/bio-inspired learners receive identical task data and metrics.
- **NPD-06:** mechanism cards have evidence and risks, but no dose or personal prescription outputs.

## References

1. Caire et al., *Physiology, Synapse*, NCBI: https://www.ncbi.nlm.nih.gov/books/NBK526047/
2. OpenStax, *Neural Communication*: https://openstax.org/books/introduction-behavioral-neuroscience/pages/2-1-neural-communication
3. Debanne & Inglebert (2023), *Spike timing-dependent plasticity and memory*: https://pubmed.ncbi.nlm.nih.gov/36924615/
4. Gerstner et al. (2018), three-factor learning and eligibility traces: https://pmc.ncbi.nlm.nih.gov/articles/PMC4717313/
5. Frontiers (2023), learning in SNNs with plasticity: https://www.frontiersin.org/journals/neuroscience/articles/10.3389/fnins.2023.1183321/full
6. Volkow et al., *The Neuroscience of Drug Reward and Addiction*: https://pmc.ncbi.nlm.nih.gov/articles/PMC6890985/
7. AWMF register 028-045 and DGPPN guideline status: https://register.awmf.org/de/leitlinien/detail/028-045 and https://www.dgppn.de/publikationen/leitlinien.html
8. DGPPN (October 2026), ADHS guideline status: https://www.dgppn.de/_Resources/Persistent/dc0e1e41c7cebb2f6123c3318dfc07e97fb361f2/2026-10-13_PIF_02_2026.pdf
9. NCBI evidence review, ADHD with co-occurring SUD: https://www.ncbi.nlm.nih.gov/books/NBK616466/
10. NCBI Bookshelf, treatment approaches for stimulant use disorders: https://www.ncbi.nlm.nih.gov/sites/books/NBK576540/?report=reader

Educational report only; not medical advice. Confirm current guideline and product information with the treating clinician.
