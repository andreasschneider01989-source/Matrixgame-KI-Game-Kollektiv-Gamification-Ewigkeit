# Causal Graph View v0.1

**Status:** additive Canvas integration prototype; Node 22 CI PASS on 2026-12-03: 94/94 full-suite tests, browser entrypoint syntax check and Infinity Canvas MVP workflow passed.  
**Module ID:** `org.matrixgame.visualization.causal-graph-view`

## Purpose

Render a validated causal graph as a separate read-only layer in Infinity Canvas. The module creates a deterministic view-space layout and supports tick-range filtering. It does not own simulation state or modify the imported trace.

## Data flow

`local JSON import → buildCausalGraph validation → buildCausalGraphRenderPlan → Canvas overlay`

The overlay uses the existing Canvas camera transform, so pan and zoom apply consistently. The causal graph remains separate from the editable knowledge-document objects and WorldSnapshot grid.

## User interaction

- Use **Import Causal Trace** to load a local `matrixgame.causal-events.v1` JSON document.
- A valid import replaces only the causal overlay; invalid JSON or invalid trace leaves the previous overlay and Canvas document intact.
- Use the **Visible through tick** slider to reveal the graph incrementally.
- Select a node with the mouse or the keyboard-accessible node list to inspect its variable, tick, time, value, event provenance and adjacent declared dependencies.
- Select a dependency from the keyboard-accessible edge list to inspect its rule and event provenance.
- Search the accessible lists to find nodes and dependencies in larger traces; the list renders at most 100 matches at a time.
- A two-tick Newtonian trace is provided at `apps/infinity-canvas-mvp/data/causal-newtonian-demo.v1.json`.
- Axis Mapping receives a read-only projection of graph nodes with `time`, `value`, and `tick`.

## Boundaries

- The imported graph is a visualization, not an execution environment.
- Canvas coordinates are view coordinates, not physical coordinates.
- Edges represent declared computational inputs, not empirical proof of real-world causation.
- No network, filesystem writes, arbitrary code execution, multiplayer, or canonical simulation-state mutation.
- The graph view is additive; existing freeform objects, WorldSnapshot rendering, route previews, search and inspector remain in place.

## Tests

`node --test apps/infinity-canvas-mvp/tests/causal-graph-view.test.js`

Tests cover deterministic positions, tick filtering, edge visibility, configurable spacing, input immutability and invalid options. The adapter test suite also validates the Newtonian demo fixture and its axis projection.
