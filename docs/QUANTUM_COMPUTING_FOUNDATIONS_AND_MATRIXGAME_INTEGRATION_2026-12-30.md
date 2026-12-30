# Quantum Computing Foundations and Matrixgame Integration

**Snapshot date:** 2026-12-30  
**Status:** Research brief and proposed learning/implementation slice; no quantum simulator code or hardware execution is claimed here.  
**Primary route:** existing Learning Quest #7, Science Bridge #251, evidence-aware world-model #272, and research intake #273.  
**Design rule:** reuse the existing Matrixgame science, evidence, quest and visualization infrastructure; do not create a parallel engine.

## Executive synthesis

Quantum computers are not ordinary computers whose bits can take arbitrary decimal values. A pure qubit is a normalized vector in a two-dimensional complex vector space. Its amplitudes vary continuously, but a measurement in the computational basis returns a classical 0 or 1. The squared magnitudes of the amplitudes determine the outcome probabilities; relative phase is also physically meaningful because it changes how later gates interfere.

The 2022 Weitz / HAW Hamburg video gives a mathematically oriented introduction to single-qubit states, the Born rule, the Bloch sphere, measurement, unitary gates, the Hadamard transform and a quantum random-number generator. It explicitly postpones multi-qubit registers, entanglement and algorithms to later videos. Its first circle-area visualization is a teaching simplification, not a complete representation of a qubit.

The major engineering story in 2026 is not a switch to an exotic analog voltage computer. It is the effort to construct well-controlled quantum two-level systems, perform gates, measure them, detect errors, encode logical qubits and decode error syndromes fast enough to make long computations reliable. Classical CPUs and GPUs remain essential partners.

## 1. Source intake: video and historical project signals

### 1.1 Main video

- **Title:** “Wie funktioniert ein Quantencomputer?”
- **Publisher/channel:** Weitz / HAW Hamburg
- **Video:** https://www.youtube.com/watch?v=JWf_g_ForGk
- **Snapshot shown in the supplied transcript:** about 111,840 views; video age shown as about four years.
- **Transcript scope supplied in this conversation:** 45:45, chapters 1–10.

The supplied transcript covers:
1. CPU versus QPU as specialized accelerator analogy.
2. Classical bit and the 0/1 computational basis.
3. Qubit and superposition.
4. Born rule: probabilities are squared amplitude magnitudes.
5. Complex amplitudes and normalized state vectors.
6. Bloch sphere and relative phase.
7. Measurement and state change.
8. Unitary transformations and reversible quantum gates.
9. Hadamard transformation.
10. A simple quantum random-number generator.

The video explicitly says it is not describing the physical implementation. It also indicates that the following episodes will introduce multi-qubit registers, entanglement, measurement of registers and quantum algorithms. Do not silently attribute those later topics to this first transcript.

### 1.2 Instagram browser snapshot

A connected Instagram profile tab was visible on 2026-12-30. Its relevant historical posts include:

- A May 2023 reel titled “Quantum Mechanics by Gravity”: an invitation to collaborate on a 3D Java gravity simulator, with the idea of exploring a possible relationship to quantum mechanics.  
  https://www.instagram.com/xxandreas_schneiderx89/reel/CsJ9tCbMLEg/
- A May 2023 companion reel about a supernova / gravity simulator and open collaboration.  
  https://www.instagram.com/xxandreas_schneiderx89/reel/CsMc5K7vfZG/
- Earlier posts repeatedly invite other programmers and physics enthusiasts to improve the Java gravity-point simulator together. One visible example:  
  https://www.instagram.com/xxandreas_schneiderx89/reel/Cc51TgUMrXP/
- A June 2022 post raises a question about integer division, type semantics and whether algorithmic choices constrained language design.  
  https://www.instagram.com/xxandreas_schneiderx89/reel/CeYuaIxLdDj/
- A 2023 post advances a personal hypothesis about cosmic acceleration and dark energy. It is a historical hypothesis, not established cosmology.  
  https://www.instagram.com/xxandreas_schneiderx89/reel/Cq56FEvpfCn/

**Evidence classification:** these posts prove that the collaboration invitations and hypotheses were published; they do not prove that the scientific hypotheses are correct or that a community collaboration actually occurred. Preserve the wording and provenance when archiving; do not rewrite a historical hypothesis as a result.

The integer-division post is a useful programming-semantics learning signal. In Java, integer division of integer operands intentionally returns an integer quotient truncated toward zero; floating-point operands select floating-point division. This is language-defined behaviour, not evidence that the underlying division algorithm is mathematically defective. The old linked document/video was not inspected in this intake, so its internal claims remain unreviewed.

**Privacy gate:** the profile snapshot contained personal contact/location details, and an open Google Docs tab showed broad link-based access. Do not copy personal details or private journal material into this public repository. Review profile visibility and the sharing settings of each linked document before promoting old links. Public technical artefacts should contain only the minimum source links and no private identifiers.

## 2. The mathematical model: what a qubit is

A pure one-qubit state is

\[
|\psi\rangle = \alpha |0\rangle + \beta |1\rangle,
\qquad \alpha,\beta\in\mathbb C,
\qquad |\alpha|^2+|\beta|^2=1.
\]

- \(\alpha\) and \(\beta\) are **complex probability amplitudes**, not probabilities.
- Measuring in the computational basis returns 0 with probability \(|\alpha|^2\), or 1 with probability \(|\beta|^2\).
- The outcome of one such measurement is a classical bit. It is not a decimal value between 0 and 1.
- The amplitudes have a continuous range of possible values. A pure qubit therefore has a continuum of possible states, but this does not mean that a measurement reveals a continuum of classical values.
- The **relative phase** between \(\alpha\) and \(\beta\) changes the result of later gate sequences. It is not generally safe to replace a qubit by a classical probability pair.

A standard parameterization, up to an irrelevant global phase, is

\[
|\psi\rangle =
\cos(\theta/2)|0\rangle + e^{i\varphi}\sin(\theta/2)|1\rangle.
\]

Here \(\theta\) and \(\varphi\) locate a pure state on the Bloch sphere. Mixed states require a density matrix and occupy the interior of the Bloch ball; the supplied video focuses on pure states.

### 2.1 Example: 75% / 25%

A state with 75% probability of measuring 0 and 25% probability of measuring 1 is

\[
|\psi\rangle=\sqrt{0.75}|0\rangle+\sqrt{0.25}|1\rangle.
\]

The amplitudes are the square roots of the probabilities (up to phase), not 0.75 and 0.25 themselves.

### 2.2 Superposition is not an ordinary random mixture

The states

\[
|+\rangle=(|0\rangle+|1\rangle)/\sqrt{2},
\qquad
|-\rangle=(|0\rangle-|1\rangle)/\sqrt{2}
\]

both give a 50:50 result if measured immediately in the 0/1 basis. Yet they are distinguishable by later operations: applying a Hadamard gate returns \(|+\rangle\) to \(|0\rangle\), and \(|-\rangle\) to \(|1\rangle\). The relative minus sign matters through interference.

### 2.3 Measurement is not conscious observation

“Looking” is not a requirement. A measurement is a physical interaction with an apparatus/environment that correlates the system with a recorded outcome. In the ideal computational-basis measurement, the result is 0 or 1 with Born-rule probabilities. Repeating the same preparation and measurement many times estimates those probabilities; one measurement does not disclose the full amplitude vector. Interpretations of quantum mechanics differ, but conscious awareness is not part of the operational model used to program a quantum processor.

### 2.4 Gates and hardware

Ideal closed-system quantum gates are unitary transformations. A unitary matrix preserves state-vector norm and is reversible. Real devices are noisy open systems, so noise, leakage, decoherence and readout errors must be modelled separately.

A qubit is encoded in a controllable physical two-level quantum system. Platforms include superconducting circuits, trapped ions, neutral atoms, photons and spin-based devices. Control pulses may involve electromagnetic fields, but a qubit is not merely an analog voltage/current percentage. For example, superconducting platforms use quantized circuit energy levels controlled by microwave signals; trapped-ion platforms manipulate internal ion states with electromagnetic/optical control. Hardware architectures have different strengths and engineering costs.

## 3. A minimal interactive circuit sequence

The first Matrixgame slice should teach state, phase and measurement without requiring quantum hardware.

### Circuit A — Hadamard random bit

\[
|0\rangle \xrightarrow{H} (|0\rangle+|1\rangle)/\sqrt{2}
\xrightarrow{\text{measure}} 0\text{ or }1.
\]

An ideal run gives 50:50 probabilities. A classical simulator can reproduce the distribution, but its local pseudo-random generator must not be presented as a physical quantum random source.

### Circuit B — Phase makes a difference

\[
|0\rangle \xrightarrow{H} |+\rangle
\xrightarrow{Z} |-\rangle
\xrightarrow{H} |1\rangle.
\]

The first and second intermediate states both give 50:50 computational-basis measurement probabilities. The final Hadamard converts their different relative phases into different observable outcomes. This is the most important interactive counterexample to the “qubit = percentage bit” mental model.

### Circuit C — Two-qubit entanglement (next milestone)

\[
|00\rangle \xrightarrow{H\otimes I}
(|00\rangle+|10\rangle)/\sqrt{2}
\xrightarrow{\mathrm{CNOT}}
(|00\rangle+|11\rangle)/\sqrt{2}.
\]

Ideal joint measurements yield correlated pairs 00 or 11. Neither bit alone gives the full two-qubit state. The state is not a pair of independent 50:50 random variables.

## 4. Current research snapshot — 30 December 2026

### 4.1 Google Willow: error correction below threshold

Google’s Willow result in *Nature* is a major error-correction milestone:

- A distance-7 surface-code memory used 101 physical qubits.
- The larger logical memory reached 0.143% ± 0.003% error per error-correction cycle.
- Increasing code distance by two suppressed logical error by a factor of 2.14 ± 0.02.
- The logical memory lifetime exceeded that of its best physical qubit by a factor of 2.4 ± 0.3.
- Real-time decoding was integrated.

This is evidence that the surface-code logical error rate can fall as protection is increased — provided the physical error rates are below the code threshold. It is not yet a large, general-purpose fault-tolerant quantum computer.

Source: [Nature — Quantum error correction below the surface code threshold](https://www.nature.com/articles/s41586-024-08449-y) (published online 9 Dec 2024; Nature 638, 920–926, 2025; author correction 28 Apr 2026).

### 4.2 Willow’s “10 septillion years” benchmark

Google reported that Willow performed a random-circuit-sampling benchmark in under five minutes, while estimating that a leading classical supercomputer would require around 10^25 years for that benchmark.

Interpretation boundary: random circuit sampling is a deliberately difficult benchmark, not a typical chemistry, finance, AI, web or office workload. The comparison demonstrates a separation on that benchmark; it does not mean Willow is 10^25 times faster at arbitrary useful computation, nor that ordinary computers have become obsolete.

Source: [Google — Meet Willow, our state-of-the-art quantum chip](https://blog.google/innovation-and-ai/technology/research/google-willow-quantum-chip/) (9 Dec 2024).

### 4.3 Google’s 2026 magic-state cultivation milestone

On 15 Oct 2026 Google Quantum AI reported a hardware demonstration of **magic-state cultivation** on Willow:

- About 40-fold error reduction compared with uncultivated states.
- State fidelity reported as 0.9999(1), i.e. 99.99% at the quoted precision.
- The protocol retained about 8% of attempts in the reported experiment.
- The work demonstrated transfer from a distance-3 colour code into a distance-5 surface code.

Why it matters: universal fault-tolerant computation needs non-Clifford resources such as T states. Producing them can be a major resource bottleneck. Cultivation is a promising alternative to more resource-intensive distillation methods.

Boundary: Google explicitly says larger-scale demonstrations and further engineering remain necessary before this becomes a practical full-scale system. A high fidelity for selected retained states is not the same as a fully fault-tolerant general-purpose computer.

Sources: [Google Research — Magic state cultivation on a superconducting quantum processor](https://research.google/pubs/magic-state-cultivation-on-a-superconducting-quantum-processor/); [Science paper DOI 10.1126/science.aee7961](https://www.science.org/doi/10.1126/science.aee7961); [Google Quantum AI explainer](https://blog.google/innovation-and-ai/models-and-research/quantum-computing/magic-state-cultivation-quantum-computing/).

### 4.4 Quantinuum Helios: real-time decoding and logical computation

A 1 Dec 2026 arXiv preprint and 2 Dec company announcement describe a small-scale architecture combining:

- Helios, a 98-qubit trapped-ion processor.
- Bring’s high-rate qLDPC code, encoding eight logical data qubits in a 30-data-qubit block (code distance 3).
- A real-time GPU decoder on NVIDIA Grace Hopper, connected through NVQLink.
- Logical Clifford and non-Clifford operations, including an addressable logical Toffoli operation.

The paper itself gives an important caveat: this demonstration targets integration of logical gates, resource-state teleportation and real-time decoding; it is **not** a demonstration of high-fidelity logical operations or break-even performance over unencoded physical qubits. Keep the company’s “first fault-tolerant computation” language distinct from this more precise experimental scope.

Sources: [arXiv:2612.02257](https://arxiv.org/abs/2612.02257) (1 Dec 2026); [Quantinuum announcement](https://www.quantinuum.com/press-releases/quantinuum-demonstrates-first-fault-tolerant-quantum-computation-enabled-by-real-time-gpu-decoding) (2 Dec 2026).

### 4.5 IBM Nighthawk roadmap and hardware

IBM’s 11 Nov 2026 announcement describes Nighthawk r2 operating with 120 programmable qubits and circuits exceeding 7,500 quantum operations, with high-speed sample throughput. IBM announced Nighthawk r3 as a future processor designed for 520 programmable qubits and 10,000 operations. It plans to connect two such r3 processors into a system with 1,040 programmable qubits in 2027.

IBM’s roadmap targets Starling, a fault-tolerant system with 200 logical qubits and 100 million gates in 2029, followed by larger systems. These are vendor roadmaps and targets, not already delivered results.

Sources: [IBM Newsroom, 11 Nov 2026](https://newsroom.ibm.com/2026-11-11-ibm-quantum-nighthawk-demonstrates-new-levels-of-speed-and-quality%2C-with-plans-to-scale-beyond-1%2C000-qubits-in-2027); [IBM Quantum Roadmap](https://www.ibm.com/roadmaps/quantum/).

## 5. Classical chip scaling: likely “Moore’s law”

The reference is probably **Moore’s law**, not a universal four-month doubling rule. Moore’s law was an empirical trend/industry planning rule about transistor density, often summarized as a doubling roughly every 18–24 months. It is not a physical law requiring every CPU to become twice as fast on that schedule.

As of this snapshot:
- TSMC reports 2 nm technology entered high-volume manufacturing in Q4 2025; A16 volume production is scheduled for the second half of 2026; A14 is planned for 2028.
- Intel reports 18A high-volume production and uses RibbonFET gate-all-around transistors and backside power delivery.
- Progress increasingly comes from a mix of transistor structures, power delivery, chiplets, 3D stacking, memory bandwidth, packaging, architecture and specialized accelerators — not only shrinking a single transistor dimension.

So the industry is still progressing quickly, but there is no universal four-month cadence in which all processors double. Product launches and performance improvements can happen much more frequently than a full process-node density doubling.

Sources: [TSMC 2025 Annual Report](https://investor.tsmc.com/static/annualReports/2025/english/index.html); [TSMC advanced HPC technologies](https://www.tsmc.com/english/dedicatedFoundry/technology/platform_HPC_tech_advancedTech); [Intel Foundry, 3 Dec 2026](https://www.intel.com/content/www/us/en/newsroom/opinion/inventing-next-semiconductors-america.html).

## 6. Forecast — scenarios, not promises

### 2027–2028: likely engineering acceleration
Expect further increases in physical qubit counts, circuit depth, logical-memory lifetime, real-time decoding and hybrid CPU/GPU/QPU workflows. The most meaningful milestones will be repeatable logical operations and error rates that improve with code distance, not just headline physical-qubit counts.

### 2029–2033: vendor targets for larger fault-tolerant machines
IBM’s Starling and Quantinuum’s Apollo roadmaps make 2029 a useful milestone to watch. These schedules are ambitions, not guarantees. Success depends on several coupled constraints: physical gate and readout error, leakage, connectivity, cryogenic/control complexity, decoding latency, logical-gate overhead, yield and total system cost.

### Applications
The best long-term candidates are quantum simulation of molecules/materials, selected chemistry and physics problems, and eventually cryptographic algorithms such as Shor’s factoring algorithm when sufficiently large fault-tolerant devices exist. Grover’s search offers a quadratic, not exponential, generic search improvement. There is no established reason to expect quantum processors to replace CPUs/GPUs for ordinary software, games, websites or all AI training.

**Central forecast:** the next stage is likely to be a hybrid computing stack. The quantum processor is a highly specialized accelerator; classical processors orchestrate it, compile circuits, decode errors, handle data and verify results.

## 7. Matrixgame integration plan

### 7.1 Concept IDs and evidence types

Initial stable concepts:
- QM.QUBIT.PURE_STATE
- QM.AMPLITUDE.COMPLEX
- QM.BORN_RULE
- QM.GLOBAL_PHASE
- QM.RELATIVE_PHASE
- QM.BLOCH_SPHERE
- QM.UNITARY_GATE
- QM.MEASUREMENT
- QM.ENTANGLEMENT
- QM.QUANTUM_ERROR_CORRECTION
- QM.LOGICAL_QUBIT
- QM.FAULT_TOLERANCE
- QM.MAGIC_STATE_CULTIVATION

Every research signal should separate: PEER_REVIEWED_RESULT, PREPRINT, VENDOR_ANNOUNCEMENT, ROADMAP_TARGET, VIDEO_EXPLANATION, HISTORICAL_USER_HYPOTHESIS, MODEL_ASSUMPTION and OPEN_QUESTION.

### 7.2 Questline: Qubit Forge

1. **Bit or Qubit?** Distinguish the classical binary outcome from the quantum state vector.
2. **Born Challenge.** Normalize a two-amplitude vector and calculate measurement probabilities.
3. **Phase Mirage.** Compare |+> and |->; discover why identical immediate probabilities do not imply identical states.
4. **Gate Workshop.** Apply H, X and Z matrices; verify norm preservation and inverse operations.
5. **Bell Pair.** Build a two-qubit entangled state and examine joint measurement correlations.
6. **Error-Correction Shield.** Introduce bit-flip noise, syndromes, code distance and logical versus physical error rates.
7. **Willow Evidence Audit.** Distinguish logical memory improvement, random-circuit-sampling benchmark and useful application advantage.
8. **Fault-Tolerance Systems Quest.** Compare Willow, Helios and Nighthawk by qubit modality, logical encoding, decoder, error metric, demonstrated operation and roadmap status.

Gamification should reward correct reasoning, reproducibility, source quality and useful counterexamples. No penalty for pauses, failed attempts or unfinished work.

### 7.3 Technical implementation slice

**Implemented in this draft branch:** the first educational vertical slice is now present in the existing dependency-free `matrixgame_science` package:

- `matrixgame_science/quantum.py` — pure-state complex state vectors, normalization, computational-basis preparation, validated 2×2 unitary gates, H/X/Z, CNOT, Born probabilities and seeded shot-count sampling.
- `tests/test_quantum.py` — 11 focused tests covering normalization, basis validation, Born probabilities, equal superposition, relative-phase interference, H-Z-H, Bell-pair correlations, inverse gates, unitary norm preservation, invalid gates and reproducible sampling.
- `matrixgame_science/__init__.py` and the package README expose and document the educational API.

Scope limits: the simulator supports ideal pure states and basis measurement statistics only. It is not a physical QPU, does not simulate noise/decoherence, density matrices, persistent post-measurement state, quantum error correction or fault tolerance. Seeded sampling is a classical pseudorandom educational simulation, not physical quantum randomness. The package-wide test suite has not been run as part of this documentation intake.

Next steps:

- Keep examples small (initial target: one to three qubits); a state vector requires `2^n` complex amplitudes.
- Add a typed run manifest: initial state, gate sequence, simulator version, seed, shot count, histogram, invariants and test results.
- Connect the data read-only to the existing Infinity Canvas/learning UI. Do not couple quantum state to the Newtonian gravity solver or create a third physics engine.
- Add noisy channels, QEC and hardware-provider adapters only as separately scoped and independently tested future layers.

### 7.4 Open-source toolchain

- [Qiskit](https://github.com/Qiskit/qiskit): open-source Python/C SDK for quantum circuits, operators, primitives and transpilation.
- [Cirq](https://quantumai.google/cirq): Google’s open-source Python framework for circuits, simulation and hardware-aware workflows.
- [OpenQASM 3.1](https://github.com/openqasm/openqasm): textual circuit / intermediate representation with classical control-flow support.
- [Stim](https://github.com/quantumlib/Stim): fast stabilizer-circuit simulator, especially useful for quantum error-correction experiments.
- [NVIDIA CUDA-Q](https://github.com/NVIDIA/cuda-quantum): open-source C++/Python hybrid workflows for CPU, GPU and quantum processor backends.

Start with local simulation and open examples. Actual QPU execution should be a separate, optional adapter requiring an explicit provider account, cost/availability review and user authorization.

## 8. Collaboration and review path

- Extend Learning issue #7 with the Qubit Forge vertical slice rather than opening a duplicate learning-engine issue.
- Link the evidence and model-separation rules in #272; link geometry and simulation work to #251 only where a precise mathematical dependency exists.
- Use #273 Research Intake for future episode transcripts and new Instagram/video signals.
- Invite outside contributors to one bounded task at a time: verify a derivation, add a reference test, review a source claim, or implement one gate. State the expected artifact and test command.
- Public contributions should be welcomed without assuming agreement, identity or scientific endorsement. Cross-model consensus is not evidence; tests, peer review and independent reproduction remain the standard.

## 9. Open questions for the next learning session

1. Can the learner explain why 0.75 / 0.25 are measurement probabilities but not the qubit amplitudes?
2. Can a circuit show two states with identical immediate measurement statistics but different future outcomes?
3. Can the local simulator reproduce H-Z-H and Bell-pair results with tests?
4. Which QEC figures are directly measured, which are benchmarked, and which are roadmap targets?
5. What useful application, if any, beats a strong classical baseline at comparable cost and accuracy?

## References

- Weitz / HAW Hamburg, “Wie funktioniert ein Quantencomputer?” https://www.youtube.com/watch?v=JWf_g_ForGk
- Google Quantum AI and collaborators, *Nature* (2025), “Quantum error correction below the surface code threshold”: https://www.nature.com/articles/s41586-024-08449-y
- Google Quantum AI, Willow announcement (9 Dec 2024): https://blog.google/innovation-and-ai/technology/research/google-willow-quantum-chip/
- Rosenfeld et al., “Magic state cultivation on a superconducting quantum processor,” *Science* (15 Oct 2026): https://www.science.org/doi/10.1126/science.aee7961
- Brown et al., “Real-time decoding of quantum kirigami for fast computation with a high-rate code,” arXiv:2612.02257 (1 Dec 2026): https://arxiv.org/abs/2612.02257
- Quantinuum announcement (2 Dec 2026): https://www.quantinuum.com/press-releases/quantinuum-demonstrates-first-fault-tolerant-quantum-computation-enabled-by-real-time-gpu-decoding
- IBM Nighthawk r3 announcement (11 Nov 2026): https://newsroom.ibm.com/2026-11-11-ibm-quantum-nighthawk-demonstrates-new-levels-of-speed-and-quality%2C-with-plans-to-scale-beyond-1%2C000-qubits-in-2027
- IBM Quantum Roadmap: https://www.ibm.com/roadmaps/quantum/
- TSMC 2025 Annual Report: https://investor.tsmc.com/static/annualReports/2025/english/index.html
- Intel Foundry update (3 Dec 2026): https://www.intel.com/content/www/us/en/newsroom/opinion/inventing-next-semiconductors-america.html


## Evidence refresh — 30 December 2026

This section supplements the dated snapshot above. It does not silently replace earlier claims or turn company announcements and preprints into established hardware results.

### A. Willow: three distinct milestones, not one generic “quantum breakthrough”

1. **Below-threshold logical memory (published 2025; Willow announcement 9 Dec 2024).** The 105-physical-qubit Willow processor demonstrated distance-5 and distance-7 surface-code memories below threshold. Increasing code distance reduced the logical error rate; the distance-7 memory exceeded the lifetime of its best constituent physical qubit by a reported factor of 2.4. This is a memory/error-correction result, not a fully fault-tolerant general-purpose computer.
2. **Magic-state cultivation (15 Oct 2026; peer-reviewed in Science).** On Willow, the team reported a 40-fold error reduction for cultivated magic states and a lower-bound fidelity of 0.9999(1), retaining 8% of attempts. This addresses an important resource cost for universal fault-tolerant gate sets. Scaling the method and its total resource overhead remain open engineering work.
3. **Passive 3D quantum memory proof (Google blog 15 Dec 2026; preprint ahead of peer review).** Stanford physicist Patrick Hayden reports an explicit family of 3D local quantum models with passive-memory stability properties; the proof was formally checked in Lean 4 with assistance from Gemini in Antigravity. This is a mathematical result about an idealized model, not an experimental memory device or an upgrade to Willow. Peer review remains pending.

Sources:
- Google Research, Willow error correction: https://research.google/blog/making-quantum-error-correction-work/
- Rosenfeld et al., *Science*, 15 Oct 2026: https://www.science.org/doi/10.1126/science.aee7961
- Google, 15 Dec 2026: https://blog.google/innovation-and-ai/models-and-research/google-deepmind/gemini-4-accelerating-science/
- Reported formalization / preprint pointer: https://arxiv.org/abs/2611.21749

### B. “10 septillion years” and other quantum-advantage numbers require workload labels

Google’s 2024 Willow figure (under five minutes versus an estimated 10^25 years on a classical supercomputer) concerns random-circuit sampling, a deliberately difficult benchmark. It is not a claim that Willow solved a practical chemistry, optimization or everyday computing problem.

A more application-oriented 2025 Google result, Quantum Echoes / OTOC measurement, reported a Willow experiment of about two hours and a classical-simulation estimate 13,000 times longer after the team tested nine classical simulation approaches. The same Google report explicitly says the initial molecular-geometry demonstration was not yet beyond classical computation. Hamiltonian learning is a proposed route toward useful physical-system characterization, not yet a general commercial application.

In July 2026, IBM and the University of Chicago reported a verifiable logical-circuit benchmark using 70 logical qubits, 2,415 logical two-qubit operations and 468 logical T gates. The encoded computation took about 15 minutes; the team reported effective logical error rates ten times below the physical error rates. This is an important logical-computation and verification milestone, but its benchmark workload should not be generalized to all problems.

Sources:
- Google Willow / random-circuit sampling: https://blog.google/innovation-and-ai/technology/research/google-willow-quantum-chip/
- Google Quantum Echoes: https://www.research.google/blog/a-verifiable-quantum-advantage/
- IBM / University of Chicago, 30 Jul 2026: https://newsroom.ibm.com/2026-07-30-ibm-and-the-university-of-chicago-demonstrate-quantum-advantage,-establishing-trusted-quantum-computation-on-logical-circuits

### C. Classical semiconductor scaling — beyond a single transistor-number clock

TSMC reported on 15 Dec 2026 that its 2 nm process had entered volume production. Its current roadmap describes further nanosheet-node refinements, advanced packaging, stacked integration, high-bandwidth memory and optical interconnects; some of the larger package formats are future production plans for 2028–2029. Those are company-reported manufacturing updates and targets, not a universal four-month doubling of processor speed.

The Moore’s-law question should therefore be tracked across multiple metrics: transistor density, performance at fixed power, energy per operation, memory bandwidth, interconnect bandwidth, packaging yield, cost and workload-level throughput. Node names such as “2 nm” are process-generation labels, not literal transistor dimensions.

Source: TSMC, 15 Dec 2026: https://www.tsmc.com/english/intelligence-revolution-leadership-silicon

### D. Reproducibility / CI evidence for Qubit Forge

For PR #355, commit `56777b3e75fa311660fd3a09edade6ad370648a7`, GitHub Actions run `52832989920` completed successfully on 30 Dec 2026:
- `python -m pytest`: 56 passed.
- The workflow's flake8 fatal-error checks passed; its advisory lint report still lists existing complexity / style warnings in other modules.
- The cross-layer demo and LUMINI example checks completed successfully.

This supersedes the earlier snapshot sentence that the full Python suite had not yet been run. It does not certify physical quantum hardware, a noisy-channel model or fault-tolerant computation. PR #355 remains open, draft and unmerged pending human review.

Workflow: https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/52832989920
Pull request: https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/355

### E. Collaboration-sized next steps

- Extend the existing Qubit Forge with a run manifest and noisy one-qubit channels only after preserving the current ideal-state tests.
- Add a small surface-code syndrome / decoder teaching model as a separate layer; do not call it fault-tolerant hardware.
- Make the 15 Dec passive-memory proof a formal-methods reading quest: identify definitions, assumptions, theorem statement, Lean declarations and what the proof does not establish physically.
- Invite external review through one bounded artifact (one derivation, test, source audit or issue comment). Do not broadcast private social messages or personal journal content to the public repository.


### F. Quantinuum Helios: live GPU decoding during logical computation (2 Dec 2026)

A further architecture milestone after the earlier report snapshot:

- Helios is a 98-physical-qubit trapped-ion processor with all-to-all connectivity; the hardware platform itself is described in a June 2026 *Nature* paper.
- In a 1 Dec 2026 arXiv preprint / 2 Dec announcement, the team reports an end-to-end logical computation using Bring's high-rate qLDPC code, encoding 8 logical qubits in a 30-physical-qubit block.
- The demonstrated circuit includes universal logical operations and an encoded Toffoli. A GPU decoder returned syndrome-decoding decisions quickly enough to guide seven live measurement-dependent branches (128 possible paths) during execution.
- A separate logical benchmark in the announcement reports a change from 10.79% to 0.719% effective logical error per operation layer with the GPU decoding framework. Treat this as a vendor-reported benchmark attached to the preprint, not as a general application speedup.
- Scientific significance: fault-tolerant computation is a full-stack problem. The quantum device, code, fast classical decoder, control link and compiler must work together. This reinforces the hybrid CPU/GPU/QPU direction; it does not mean the quantum processor is self-correcting or ready to replace classical computing.

Evidence status: the 98-qubit processor paper is peer-reviewed; the live-decoding computation is an arXiv preprint and company announcement. The claimed “first” should be attributed to Quantinuum rather than stated as an independently settled industry ranking.

Sources:
- Brown et al., arXiv:2612.02257 (1 Dec 2026): https://arxiv.org/abs/2612.02257
- Quantinuum announcement (2 Dec 2026): https://www.quantinuum.com/press-releases/quantinuum-demonstrates-first-fault-tolerant-quantum-computation-enabled-by-real-time-gpu-decoding
- *Nature*, “A 98-qubit trapped-ion quantum computer with all-to-all connectivity” (17 Jun 2026): https://www.nature.com/articles/s41586-026-10676-4
