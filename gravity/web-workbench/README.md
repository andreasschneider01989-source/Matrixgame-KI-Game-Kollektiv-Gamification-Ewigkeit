# Matrixgame Gravity & Decision Workbench (Web) — 0.1

A dependency-free browser companion for the existing Java Gravity Infinity Workbench.

## Start locally

Use Node.js 20+ for tests. A browser needs a local HTTP server because the app uses native ES modules.

On Windows, double-click Run-Workbench.bat. Or start it manually:

    cd gravity/web-workbench
    npm test
    python -m http.server 8000

Open http://localhost:8000 in a browser.

## Features

- Three deterministic starter scenarios: equal-mass binary, softened close encounter, and three-body figure-eight initial conditions.
- Newtonian N-body direct summation (O(N²)) with fixed-step velocity-Verlet integration.
- 2D x/y canvas projection; z position and velocity remain in the state and inspector.
- Start, pause, single-step, reset, render-rate control, zoom, trails, body selection, and editable initial conditions.
- Live kinetic/potential/total energy, relative energy drift, total momentum magnitude, and minimum pair separation.
- Transparent rule-based decision layer: continue, inspect numerical drift, or watch a close encounter. It never silently edits a running model.
- Versioned JSON snapshot import/export with units, parameters, state, metrics, and provenance.

## Relation to the Java engine

The browser reference implementation follows the algorithm in gravity/GravityEngine.java: direct pair-force summation, equal-and-opposite pair forces, acceleration by mass, position drift, and velocity kick. Its equations and integrator are intended to be comparable with the Java engine.

It is **not** a live Java binding. The companion Java CLI exporter at gravity/GravitySnapshotCli.java emits the same version-1 JSON handoff format from the production GravityEngine. The automated parity test runs the same binary initial state for 12,566 fixed steps in Java and JavaScript, then compares positions, velocities, kinetic/potential/total energy, momentum and minimum separation with a 2e-12 tolerance.

## Snapshot contract (version 1)

The JSON export declares:

- schemaVersion: 1
- engine: implementation identifier
- integrator: velocity-verlet
- model: newtonian-point-mass-direct-sum
- units: MODEL unless a future scenario supplies a documented physical calibration
- parameters: G, softening, and dt
- state: time and body array (id, mass, position, velocity)
- metrics: energy, drift, momentum and minimum separation
- provenance: implementation and Java reference path, plus current parity status

Do not treat model values as SI values by guessing a conversion factor. A future adapter must specify and test units explicitly.

## Decision rule contract

The decision module uses a relative energy-drift limit and a softening-aware close-distance threshold. It returns a status, a reason, and optional suggested action. These are engineering heuristics, not an empirically calibrated decision policy or a probability about real-world outcomes. A suggestion to halve dt remains user-controlled.

## Tests

Compile the Java exporter from the repository root, then run the checks from the web workbench directory:

    javac --release 11 -d gravity/build gravity/Vec3.java gravity/MassPoint.java gravity/GravityState.java gravity/GravityConfig.java gravity/GravityEngine.java gravity/GravitySnapshotCli.java
    cd gravity/web-workbench
    npm run check:syntax
    npm test
    npm run test:parity

The deterministic unit tests cover acceleration symmetry, energy drift and orbital separation, momentum conservation, singularity rejection, duplicate IDs, snapshot provenance, and decision behavior. The parity test compares Java and browser state after the same 12,566 steps.

## Planned integration increments

1. **Expand the Java exporter:** support the close-encounter and three-body presets, and allow explicit unit metadata.
2. **Generalize parity tests:** compare multiple scenarios and step counts; retain declared tolerances and numerical-drift reports.
3. **Matrixgame Decision API:** expose typed simulation observations and recommendation records through a versioned JSON interface.
4. **Infinity Canvas bridge:** add a read-only card or node that renders exported run summaries and links back to the full workbench.
5. **Python analysis:** parse snapshots for convergence studies, parameter sweeps, convergence plots, and machine-readable reports.

## Scope and safety

- No personal data, location, contacts, account information, or private plans are included.
- No network calls, telemetry, external package dependencies, or automatic uploads are performed.
- The workbench runs locally in the browser; exporting a file is an explicit user action.
