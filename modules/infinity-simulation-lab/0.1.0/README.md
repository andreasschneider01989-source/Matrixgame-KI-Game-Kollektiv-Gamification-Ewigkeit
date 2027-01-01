# Matrixgame Infinity Simulation Lab 0.1.0

A runnable browser prototype for 3D-coordinate Newton-style simulation, unit strategy and Matrixgame experimentation.

## Contents
The complete source archive is stored alongside this README as six Base64 parts:
`source-bundle.zip.b64.part-01` through `source-bundle.zip.b64.part-06`.

To reconstruct the ZIP on Windows PowerShell:
```powershell
$parts = 1..6 | ForEach-Object {
  Get-Content ("source-bundle.zip.b64.part-{0:D2}" -f $_) -Raw
}
[IO.File]::WriteAllText("source-bundle.zip.b64", ($parts -join ""))
certutil -decode source-bundle.zip.b64 matrixgame-infinity-simulation-lab-0.1.0.zip
Expand-Archive matrixgame-infinity-simulation-lab-0.1.0.zip -DestinationPath .
```

The reconstructed project folder contains `index.html`, `styles.css`, `src/engine.mjs`, `src/app.mjs`, `tests/engine.test.mjs` and this README.

## Start and test
Open `index.html` in a modern browser. If local ES modules are blocked, run `python -m http.server 8000` from the extracted project folder and visit `http://localhost:8000`.

With Node.js 20+:
```bash
node --check src/engine.mjs
node --check src/app.mjs
node --test tests/engine.test.mjs
```

Expected local test result: 11 passing tests.

## Included vertical slice
- Canonical 3D position `(x,y,z)` and velocity `(vx,vy,vz)`; 2D and isometric presentation views.
- Seeded world generation and reproducible random stream.
- Pairwise Newtonian N-body force model with fixed-step velocity-Verlet and explicit softening.
- Sphere-contact impulses, restitution and separately reported dissipated energy.
- Strategy roles: soldier, ranger, medic, engineer; health, armor, dodge, movement speed, melee/ranged damage, range, attacks/sec, vision, healing and construction.
- Rule-based action choice: attack, approach, retreat, heal, patrol, manual movement and attack.
- Tower construction transfers mass from team stores into a building; destroyed entity mass moves into an environment reservoir.
- Diagnostics: mass ledger, mechanical energy, external work, contact dissipation, normalized spatial occupancy entropy, velocity alignment, XP and event log.
- Mouse/keyboard interactions and scenario seed control.

## Scientific boundaries
All physics parameters in this browser prototype are game units (GU/MU/TU), not SI. Fixed time steps are finite; “infinitely small” numerical time steps are not implementable. Precision must be studied through convergence tests and error budgets. The current direct gravity solver is O(N^2), suitable for small reference scenes, not Minecraft-scale worlds. Mechanical energy changes under player steering, combat and dissipative contact. Occupancy entropy is a spatial Shannon metric, not thermodynamic entropy. Game damage/health are not physical material damage.

Ether levels, collective-consciousness scenarios and faster-than-light travel may be added as clearly tagged FICTION or testable HYPOTHESIS content, never silently conflated with the Newtonian baseline.

## Relationship to existing Matrixgame work
This is additive and does not replace Infinity Canvas 0.4.9, `gravity/GravityEngine.java`, Gravity Infinity Workbench, the LUMINI scalar formula compiler or Matrix Core. Existing unmerged work PR #207 (grid/collision/combat) and PR #205 (immutable scene snapshot), plus issue #208 (legacy Unit bridge), are relevant integration predecessors.

## Next steps
1. Add versioned WorldSnapshot JSON import/export and stable IDs.
2. Add explicit game-unit↔SI scale profile and a read-only adapter for legacy Java Units.
3. Add quadtree/octree broad phase, adaptive-step and timestep convergence studies, and continuous collision detection.
4. Add reusable scenario editor, Tower Defense, labyrinth and space-combat modes, replay and strategy benchmark arena.
5. Add WebGL instancing, worker simulation and level-of-detail for larger populations.
6. Connect LUMINI formulas, claims, experiments, forecasts and research quests.

Status: runnable prototype + deterministic tests. It is not yet a live Java-to-Canvas adapter or empirically validated physical model.
