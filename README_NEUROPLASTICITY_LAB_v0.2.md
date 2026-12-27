# Matrixgame Neuroplasticity & Decision Lab v0.2

The lab connects neural signalling, synaptic plasticity, learning signals and simple decision-value updates.

- Research report: `docs/neuroscience/NEUROSCIENCE_AND_DECISION_LEARNING_REPORT_v0.2.md`
- Clinical boundary: `docs/neuroscience/CLINICAL_HANDOFF_AND_HARM_REDUCTION.md`
- Matrixgame adapter contract: `docs/neuroscience/MATRIXGAME_INTEGRATION_CONTRACT_v0.2.md`
- Core engine: `src/neuro-model.js`
- Interactive teaching lab: `apps/neuroplasticity-decision-lab/index.html`
- Tests: `tests/neuro-model.test.cjs`

Run tests from repository root with Node's built-in test runner: `node --test tests/neuro-model.test.cjs`.

All values are dimensionless model values. The package is not a physiological brain simulator, diagnosis, medication-effect predictor, prescription decision tool or treatment plan. No doses, sourcing or self-experimentation guidance is provided.

The prior v0.1 state is preserved in `savepoint/neurobiology-decision-lab-v0-1-2026-12-27`. v0.2 remains in its own feature branch and is not merged to main.