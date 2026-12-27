# Savepoint manifest — Neuroplasticity & Decision Lab

- Date: 2026-12-27
- Baseline: v0.1 Neuroplasticity & Decision Model, draft PR #316 (open, not merged).
- Preserved baseline branch: `savepoint/neurobiology-decision-lab-v0-1-2026-12-27`.
- Development branch: `feature/neurobiology-engine-v0-2-2026-12-27`.
- v0.2 scope: typed neuron/synapse representation, transmitter release and clearance, receptor-context current, illustrative STDP, eligibility traces, three-factor updates, TD error and decision-value learner.
- Verification: local 11/11 Node tests pass; source and inline-script syntax checks pass; JSON Schema validation passes. Headless Chromium did not complete in this container, so browser interaction is not claimed as verified.
- Exclusions: realistic biophysical brain simulation, diagnosis, prescribing, dosing, pharmacokinetic prediction and individualized neurotransmitter estimates.
- No changes to main are part of this savepoint.