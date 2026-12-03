# Matrixgame Infinity Canvas — MVP 0

A dependency-free, local-first browser prototype for the existing Matrixgame research document model.

## Run

From this directory, start any static HTTP server (the browser fetches the JSON fixture):

```bash
python -m http.server 8000
```

Open http://localhost:8000/apps/infinity-canvas-mvp/ when serving from the repository root, or http://localhost:8000/ when serving this directory. Use **Import WorldSnapshot** and select `data/asterion-axis-demo.v1.json` to try the X/Y variable selectors. Use **Import Causal Trace** and select `data/causal-newtonian-demo.v1.json` to inspect a two-tick causal graph. The view supports tick filtering, mouse selection, keyboard-accessible node/dependency lists and a provenance inspector.

## Test

Requires Node.js 20 or newer:

```bash
node --test apps/infinity-canvas-mvp/tests/*.test.js
```

## MVP 0 features

- Loads a versioned JSON fixture with Mission, Quest, KnowledgeNode, Evidence, SimulationRun, and Agent objects.
- Draws relations, supports pan, object dragging, cursor-centred zoom, selection, inspector, and search.
- Imports and exports JSON while preserving unknown document/object properties.
- Imports read-only WorldSnapshots and displays their 2D grid.
- Projects numeric entity variables onto selectable X/Y axes with deterministic linear scaling; missing values are counted.
- Converts Causal State Engine traces into time-indexed causal graph data and an Axis Mapping-compatible read-only snapshot.
- Imports validated causal traces into a separate read-only graph overlay with tick filtering, node inspection and axis projection.
- Includes a fictional ASTERION WorldSnapshot fixture to try the variable projection.
- Defines a reusable module manifest contract, compatibility checker and explicit capability allowlist helper.
- Includes a keyboard-accessible object list and non-colour type labels.
- Uses no runtime dependency and makes no network requests except loading its local fixture.

## Causal graph adapter

The renderer-neutral causal trace adapter is documented in `../../docs/CAUSAL_GRAPH_ADAPTER_v0.1.md`. Its ESM API is `src/causal-graph-adapter.js`; it validates event/edge consistency and produces a time-indexed graph plus an Axis Mapping-compatible read-only snapshot. The Canvas UI imports local JSON traces, filters by tick, renders nodes and declared dependencies, and exposes node provenance in the inspector. See `../../docs/CAUSAL_GRAPH_VIEW_v0.1.md`.

## Newtonian dynamics core

The reusable, game-agnostic mechanics prototype is documented in `../../docs/MATRIXGAME_NEWTONIAN_DYNAMICS_CORE_v0.1.md`. Its ESM API is `src/newtonian-dynamics.js`; the manifest is `modules/newtonian-dynamics.module.json`; tests are in `tests/newtonian-dynamics.test.js`. It uses SI units and semi-implicit Euler integration. It does not yet include gravity, collision detection or relativistic physics.

## Reusable modules

See `../../docs/MATRIXGAME_REUSABLE_MODULE_STANDARD_v0.1.md` for the cross-game module contract. The Axis Mapping example manifest is `modules/axis-mapping.module.json`; its schema is `../../schemas/matrixgame.module-manifest.v1.schema.json`. The contract validator checks declarations only and never loads module code.

## Boundaries

This is a canvas-document editor and read-only snapshot visualizer, not the simulation engine. Moving an object changes only its local canvas coordinates. It cannot alter canonical simulation state. No accounts, multiplayer, CRDT, external LLM, live WorldSnapshot adapter, or arbitrary code execution are included. Those require separate reviewed stages.

Canvas coordinates are layout coordinates, not physical units. The fixture's SimulationRun is explicitly illustrative, not an empirical result.
