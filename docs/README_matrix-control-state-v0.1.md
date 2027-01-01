# Matrix Control state adapter v0.1.0

A small deterministic **UI-side toy graph** used by the Matrixgame Control Deck. It is not a new game engine or canonical Matrixgame world model.

## API

- `normalizeMatrixControl(raw)` — migrate/clamp incoming UI-side values into the v0.1.0 shape.
- `validateMatrixControl(state)` — validate ranges and seven known node IDs.
- `simulateMatrixStep(state)` — calculate one deterministic, synchronous graph step.
- `matrixMean(state)` — return the arithmetic mean of the seven illustrative node values.

`rho`, `coupling`, `resourceBudget` and node values are local model parameters. They do not measure a person, a community, an ecosystem or a physical system. The links are didactic design relationships, not empirical causal laws.

Run the test with Node.js 18 or newer:

```bash
node tests/test_matrix_control_state_v0.1.cjs
```

The standalone offline HTML companion is distributed as a separate review/build artifact. This repository PR tracks the reusable adapter and its Node test; the HTML mirrors the adapter inline so it can be opened locally without a build step.
