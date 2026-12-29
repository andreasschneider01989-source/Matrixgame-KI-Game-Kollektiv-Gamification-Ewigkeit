# Neurotransmission, Plasticity & Decision Model v0.1

**Maturity:** research-backed teaching architecture; not a quantitative brain model.

## 1. Three separate layers

1. Evidence/provenance graph: what a source states, where it states it, and whether it has been independently reviewed.
2. Mechanistic biology model: typed representation of neurons, transmitters, receptors, transporters, enzymes, channels, glia, and plasticity events.
3. Decision/behaviour model: learning, value estimation, action selection, habit formation, safety learning, and outcome evaluation.

A valid derivation inside a model does not itself prove a real-world claim.

## 2. Source-video boundary

The supplied transcript for “Neurotransmitter WIRKLICH verstehen” introduces seven central examples: glutamate, GABA, glycine, acetylcholine, noradrenaline, dopamine, and serotonin. It explains chemical synapses, ionotropic and metabotropic receptors, excitatory/inhibitory integration, AMPA/NMDA receptors, neuromodulation, and signal termination by diffusion, acetylcholinesterase, transporters, and astrocytes.

Nuance: the video's dopamine/serotonin contrast (wanting/attaining versus sustained contentment) is explicitly a teaching simplification, not a complete biological law. Its statement that each neuron uses only one classical transmitter is too absolute as a general rule: co-transmission and context-dependent co-release occur. Preserve the wording as a source assertion; use a nuanced biology model. “Seven most important” is a teaching selection, not an exhaustive taxonomy.

## 3. Chemical groups

- Amino-acid transmitters: glutamate, GABA, glycine.
- Biogenic amines / monoamines: dopamine, noradrenaline, adrenaline, serotonin, histamine.
- Acetylcholine: nicotinic ionotropic and muscarinic metabotropic receptor families.
- Neuropeptides: endorphins, enkephalins, substance P, oxytocin, vasopressin and others.
- Purines: ATP and adenosine.
- Gaseous messengers: nitric oxide and others.
- Endocannabinoids: lipid-derived retrograde messengers such as anandamide and 2-AG.

These are chemical groupings, not one-to-one emotional functions. Effects depend on receptor subtype, cell, location, concentration, timing, activity pattern, and circuit state.

## 4. Typed chemical-synapse event cycle

1. Action-potential arrival at the presynaptic terminal.
2. Calcium entry through voltage-gated calcium channels.
3. Vesicle fusion and transmitter release.
4. Diffusion through the cleft and receptor binding.
5. Receptor response: ionotropic conductance and/or metabotropic intracellular signalling.
6. Postsynaptic integration: spatial and temporal summation of EPSPs and IPSPs, including dendritic processing.
7. Signal termination: transporter-mediated uptake, enzymatic breakdown, glial uptake/recycling, diffusion, or peptide degradation, depending on transmitter.
8. Recovery: vesicle recycling and transmitter resynthesis/refill.

Encode the response on the specific receptor/synapse as EXCITATORY, INHIBITORY, MODULATORY, or CONTEXT_DEPENDENT. Do not assign a universal electrical sign to a transmitter molecule.

## 5. Plasticity and learning

AMPA-mediated currents support fast glutamatergic transmission. NMDA receptors are coincidence-sensitive and can permit calcium-dependent signalling under appropriate ligand and membrane conditions. Long-term potentiation (LTP) can increase synaptic efficacy; AMPA-receptor recruitment is one important expression mechanism. Long-term depression (LTD) can decrease efficacy. Neither LTP nor LTD alone explains all memory or learning.

Teaching abstraction (not a universal biological law):

    eligibility_trace = f(pre_activity, post_activity, timing, local_calcium)
    weight_change = learning_rate × eligibility_trace × teaching_signal

The teaching signal may stand for reward-prediction error, novelty, salience, or another modulator in a defined model. It must not be hard-coded as “dopamine = pleasure” or “dopamine = reward only.” Dopamine signalling is heterogeneous and participates in learning, movement, action selection, and threat/safety processing.

Keep separate: outcome value; prediction error (observed minus expected outcome); threat/safety learning; action policy; and habit. Punishment is not simply “negative dopamine.” Avoidance, fear conditioning, omission, and punishment are related but distinct paradigms.

## 6. Biological networks and AI

- Biological networks: spikes, graded dendritic potentials, chemical/electrical synapses, local biochemical state, and diverse plasticity mechanisms.
- Conventional ANNs: usually numeric activations and trainable weights, often updated by gradient descent/backpropagation.
- Spiking neural networks: discrete spikes over time, sometimes with local plasticity or hybrid gradient methods.

Shared abstraction: state → event → eligibility → teaching signal → parameter update → evaluation. This is a useful bridge, not an identity claim: an ANN is not a literal neuron or a faithful brain replica. Temporal-difference learning and dopamine prediction-error theories are related, but current evidence does not reduce all dopamine activity to a single scalar reward error.

## 7. Pharmacology and toxicology layer

Represent each agent by molecular target/action, affected cell/circuit, time course, evidence, approved indication (if applicable), and known risks. Upper/Downer/Hallucinogen are informal experience groupings, not precise mechanism classes.

- Methylphenidate: blocks DAT and NET, reducing reuptake of dopamine and noradrenaline in relevant circuits. A prescribed ADHD medicine used within an individualized clinical plan; it is not mechanistically identical to amphetamine or illicit stimulant use.
- Amphetamine-class stimulants: have transporter-substrate and vesicular effects that differ from methylphenidate. Mechanisms and risks are not interchangeable. No recreational-use instructions or dose conversion.
- Antipsychotics: heterogeneous. Risperidone has high affinity at D2 and 5-HT2 receptors, among others; clinical effects and risks cannot be reduced to simply “blocking dopamine.” Its therapeutic mechanism is not fully settled.
- Neurotoxins: may disrupt receptors, transporters, channels, vesicle release, enzymes, or cellular energy. Record target and hazard separately; do not turn this model into a toxin-use guide.
- Senolytics target senescent cells and are not neurotransmitter agents. Human evidence remains early/investigational; biomarker changes are not established clinical benefit or lifespan extension.
- Oxygen and glucose belong to cellular bioenergetics, not to the neurotransmitter catalogue. They support ATP production but are not a complete list of cellular requirements or a “euphoria recipe.” Oxygen is a medical therapy for defined indications; hyperoxia can be harmful depending on pressure and duration.

No medication selection, dosing, discontinuation, stimulant sourcing, or self-experimentation is within project scope.

## 8. Personal well-being interface

A Matrixgame tool may log context, sleep, stress, craving, attention, task completion, setback recovery, and chosen coping actions. It must not infer a diagnosis from a score or claim to measure neurotransmitter levels from mood.

For intrusive thoughts, distinguish thought occurrence, belief, distress, urge/compulsion, and chosen behaviour. An unwanted thought is not evidence that it is true, intentional, or predictive. Avoid thought-suppression mechanics; a safer design pattern is notice → label as a mental event → allow uncertainty → choose a value-aligned next action. Persistent or impairing symptoms belong in discussion with a qualified clinician; software is not therapy.

Claims about direct remote influence remain UNVERIFIED unless reliable independent evidence is supplied. The simulator must not treat them as real causal edges or use them to generate personalized threat predictions.

## 9. Next research quests

- NPD-01: validate catalogue entries, receptor families, transporter names, and citations.
- NPD-02: event-level synapse engine: calcium, vesicle release, receptor kinetics, clearance, and glial recycling.
- NPD-03: LTP/LTD and eligibility traces with timing-dependent plasticity.
- NPD-04: separate reward, omission, punishment, threat, safety, and novelty learning tasks.
- NPD-05: compare biological abstraction, conventional ANN, and spiking network on a shared task.
- NPD-06: pharmacology mechanism cards with evidence and risk provenance only; no prescribing.
- NPD-07: accessibility and playtest; verify all visual values are labelled as dimensionless toy values.

## 10. References

- NCBI Bookshelf, Neuroscience, Chapter 6: https://www.ncbi.nlm.nih.gov/books/NBK10795/
- NCBI Bookshelf, Physiology, Synapse: https://www.ncbi.nlm.nih.gov/books/NBK526047/
- NCBI Bookshelf, NMDA receptor activation: https://www.ncbi.nlm.nih.gov/books/NBK5274/
- Nature Neuroscience (2024), dopamine prediction errors and beyond: https://www.nature.com/articles/s41593-024-01705-4
- Nature Reviews Neuroscience (2025), dopaminergic prediction errors beyond value: https://www.nature.com/articles/s41583-024-00898-8
- Eligibility traces and three-factor plasticity: https://pubmed.ncbi.nlm.nih.gov/30108488/
- Medsafe (2025), ADHD stimulants and transporter mechanisms: https://www.medsafe.govt.nz/committees/marc/reports/201-3.2.3-StimulantMedicinesADHDandParkinsons.pdf
- EMA, methylphenidate referral and monitoring: https://www.ema.europa.eu/en/medicines/human/referrals/methylphenidate
- DailyMed, risperidone clinical pharmacology: https://dailymed.nlm.nih.gov/dailymed/drugInfo.cfm?setid=43aa2a4f-1123-4f86-800b-9218882f7bcd
- NCBI Bookshelf, oxygen toxicity: https://www.ncbi.nlm.nih.gov/books/NBK430743/
- NIA (2025), senolytic bone-health study: https://www.nia.nih.gov/news/senolytic-therapy-shows-subtle-impact-age-related-bone-health-women
- NHS Inform, intrusive thoughts: https://www.nhsinform.scot/illnesses-and-conditions/mental-health/mental-health-self-help-guides/obsessive-compulsive-disorder-ocd-self-help-guide