# Matrixgame Collective RTS Lab

A directly playable, single-file browser RTS prototype with hybrid Human/AI control. This folder contains the playable build, a plain-text source companion, reproducible adapter tests and durable savepoint notes.

## Stable playable baseline — v0.8.0

**Status:** manually playtested by the project owner; the owner reported that group control and combat worked well and identified this as a useful minigame/savepoint baseline.

- [Launch the playable HTML build](matrixgame_collective_rts_lab_v0_8.html)
- [Open the HTML source as plain text](source/matrixgame_collective_rts_lab_v0_8.html.txt) — the .txt ending makes editors show the markup instead of opening it as a rendered browser page.
- [Savepoint documentation](../../docs/savepoints/MATRIXGAME_COLLECTIVE_RTS_V0_8.md)
- [Machine-readable savepoint manifest](savepoints/v0.8/manifest.json)
- [Reproducible interaction harness](tests/adapter-v0.8.cjs)
- [GitHub savepoint branch](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/tree/savepoint/matrixgame-collective-rts-v0.8-2026-12-26)
- [Implementation / review PR #313](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/313)
- [Control architecture issue #310](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/310)

## Controls

| Input | Behavior |
|---|---|
| Left-click own Unit | Select Unit and assign it as the active pilot |
| Left-click own building / HQ | Select building; release previous pilot |
| Left-click / hold on enemy or open aim point | Aim and fire with active combat group |
| Short left-click with multiple combat Units selected | Coordinated volley from every ready selected combat Unit |
| Hold left mouse | Repeat fire using each Unit's own cooldown |
| WASD | Move the active selected group together |
| Shift/Ctrl/Meta + drag (active combat pilot) | Additive group rectangle selection |
| RTS drag (without active combat pilot) | Rectangle-select friendly Units |
| Double-click own Unit | Select all own living Units of the same role/type |
| Right-click ground | Move selected Units |
| Right-click enemy Unit/building | Attack selected combat Units |
| Right-click resource field | Send selected Collectors to harvest |
| Space | Manual sword attack by the active pilot only |
| Escape | Explicitly clear selection / pilot |

The simulation retains autonomous combat orders and close-range Guard melee. Manual direct input claims the pilot/group and clears stale autonomous movement intent until an explicit RTS order, pilot switch or AI profile hands control back.

## What is actually implemented

- Economy, production, construction, research, units, buildings and autonomous opposition.
- Hybrid/manual/AI control profiles.
- Friendly single and group selection, rectangle selection and double-click role selection.
- Coordinated group ranged fire with per-Unit cooldowns.
- Group WASD movement and group right-click move / attack / harvest routing.
- Visible manual and autonomous melee sword-swing effects.
- Victory/defeat overlay and WorldSnapshot export.
- Standalone canvas renderer and a versioned window.MatrixgameRTS test/adapter API.

## Verification and limits

The v0.8 adapter was reported as **17/17 automated interaction checks passing** in PR #313, covering group fire, group movement, right-click orders, single-pilot melee, selection and API/snapshot version coherence. JavaScript syntax validation passed.

A complete visual desktop-browser test was not performed in the development environment. The project owner's manual playtest supplies the practical confirmation that v0.8 is a playable baseline; it does not replace future cross-browser regression tests.

## Architecture notes

Keep the single-file HTML as the portable browser-playtest artifact. Its inline JavaScript adapter is convenient for sharing and running, but it is not the ideal long-term source structure. Incrementally extract renderer-independent contracts and logic into ES modules, with tests for the same behavior; then bundle the modules into a single distributable HTML file.

The next extraction boundaries are World / Unit / Orders / Combat / Production / UI / Renderer. Keep authoritative state separate from views. Use versioned WorldSnapshot, ActionProposal and ActionReceipt contracts so a later Java/JavaFX client, Infinity Canvas view or multiplayer adapter can reuse the same semantics rather than reimplement game rules.

## Next quest

[Issue #314 — Infinity Canvas zoom, camera and world viewport](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/314). Preserve v0.8 unchanged; explore cursor-anchored mouse-wheel zoom and a conflict-free camera-pan gesture on a new branch. Human-vs-Human, stronger AI difficulty profiles, mission variety and cross-game metrics remain later, separate quests.
