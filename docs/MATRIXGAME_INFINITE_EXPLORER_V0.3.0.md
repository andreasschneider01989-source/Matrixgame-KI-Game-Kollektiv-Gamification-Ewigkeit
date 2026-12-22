# Matrixgame Infinite Explorer 0.3.0 — Build & Acceptance

## Purpose
A standalone, dependency-free browser Canvas sandbox for navigating a small synthetic world, issuing unit commands, managing resources, constructing buildings and completing quests. This is a local prototype; it does not replace the canonical simulation engines.

## Start on Windows
1. Extract the ZIP archive to a normal folder.
2. Double-click `START_MATRIXGAME.bat`.
3. The launcher opens `web/index.html` in the default browser. Java, Maven and Node are not required to play.
4. If the launcher is blocked, open `web/index.html` directly in Chrome, Edge or Firefox.

## Main controls
- Drag the map: pan the camera.
- Mouse wheel and +/-: zoom.
- Click a unit or object: select it.
- Right-click a destination: issue a move command to the selected unit.
- W/A/S/D or arrow keys: issue a short move command.
- Pause / resume, single tick and x1/x2/x4: control simulation time.
- Layer buttons: switch between terrain, resources and factions.
- Unit actions: gather resources and construct available buildings.
- Questbook: inspect objectives, progress and point rewards.
- Save / load: use browser-local save where supported; JSON export/import is available as a portable fallback.
- GitHub Hub: opens the repository and related pull requests. It does not silently upload local data or contain a GitHub access token.

## Implemented systems
- 48 × 32 deterministic seeded tile map.
- Terrain and biome types, finite resource nodes and biomass regrowth.
- Three starting units across three example factions.
- Camera pan/zoom, unit selection, pathfinding and movement commands.
- Pause, single-step and simulation speed controls.
- Resource bank, unit energy, harvesting and construction.
- Five introductory quests with explicit completion conditions and score rewards.
- Resource ledger, research/model facts panel, JSON save/import/export and JSONL event export.
- GitHub navigation links to the repository, Infinite Explorer, Gravity/Orbit and Condition Quest PRs.

## Verification performed in the build environment
- `node tests/check-source.mjs`: PASS (UI references, duplicate IDs, inline JavaScript syntax and key feature markers).
- Headless Chromium browser smoke test: PASS. Canvas rendered; pause/single-step, gathering, construction (Grove and Solar Beacon), quest completion, ledger, research panel, GitHub panel, layer switching, movement commands and import control were exercised. No JavaScript console or page errors were observed.
- `preview.png` is a screenshot of the rendered prototype.

## Still requires acceptance on the user's computer
- Double-click `START_MATRIXGAME.bat` and confirm that the browser opens.
- Test wheel zoom, drag pan and right-click movement with the actual mouse.
- Close and reopen the page to check browser-local save persistence; use JSON export if local storage is restricted by the browser's `file://` policy.
- Test at the user's normal screen resolution and report any layout/launcher issue.

## Model boundaries
All world entities, faction values, resources, quests and ecological dynamics are synthetic game data. They are not real-world measurements or validated ecological predictions. Physics/Kepler work remains in its separate Java reference and snapshot branches; this v0.3 Canvas does not yet load live snapshots from those engines. GitHub buttons are navigation links, not an authenticated API integration.
