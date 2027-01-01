# Matrixgame Matrix Control Deck v0.3.0

**Status:** local offline browser prototype + public reference adapter; not a deployed multi-user service.

## Purpose

Create a central navigation/control surface over existing Matrixgame work without replacing its engines or introducing a second canonical state model. The seven-horizon map links the existing Atlas learning quests to selected public browser sources, monday.com project snapshots, and open GitHub draft PRs.

## Reused contracts and modules

- Shared Game State 1.0.0, including `events[]` as the event journal.
- ResearchSignal 1.0.0.
- Quest Candidate contract.
- Existing Codon table / Atlas v0.2.0 quest flow.
- Existing project work referenced by draft PRs #360, #361, #363 and #364.

The UI stores a versioned `matrix_control_state` sidecar for its local illustrative graph. It is not a canonical world model, not a physical simulator, and not a personal/community score. ConceptFrame and RunManifest remain open until canonical schemas are found.

## Connected point-in-time sources

- Browser: read-only tab list and visible page context; no click/type/navigation or arbitrary desktop-window control.
- monday.com: Matrixgame board and IT pipeline board read. The private Module Workshop board is detected but individual content is not mirrored.
- GitHub: repository read and feature-branch writes.
- Notion: project-context and page reads.
- Other available tools are presented as potential connectors; they have not been independently queried in this snapshot.

Private social, messaging, health, contact and personal journal contents are excluded from public artifacts. monday and GitHub references in the HTML are point-in-time snapshots, not live sync.

## Boundaries

The standalone HTML companion is distributed as a separate review/build artifact; this source PR contains the reusable state adapter, its tests and the integration contract. The offline HTML has no credentials and cannot directly call authenticated ChatGPT connectors. Its handoff generator creates a structured task for the active ChatGPT conversation. External writes still require user approval. Video links and the embedded player require internet access; the core UI, local state and exports work offline.

The Matrix Control graph is a deterministic toy model for learning how connected node values respond to coupling, rho and a resource budget. It is not a scientific forecast or an implementation of the physical/collective Matrix.

## Validation

The local Control Deck test passes 12/12 embedded contract checks and the dynamic integration harness. The standalone state adapter has its own Node test for determinism, bounds, immutability and normalization. A full visual Windows/Chrome smoke test remains manual.
