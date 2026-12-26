# Matrixgame Collective RTS Lab — Savepoint v0.8.0

**Savepoint date:** 2026-12-26  
**Savepoint ID:** matrixgame-collective-rts-v0.8  
**Status:** user-playtested baseline; preserved on a dedicated Git branch.  
**Repository:** [Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit)

## 1. Why this is a savepoint

The project owner completed several manual playthroughs and reported that v0.8's group control, combat and RTS behavior worked well. The prototype now forms a small playable minigame with two complementary control styles:

- Direct combat: select a pilot, aim and fire, move with WASD, and use Space for a manual melee strike.
- RTS command: select one or several Units and send move, attack or harvest orders with right-click.

The owner explicitly identified this working combination as a useful baseline before experimenting with Infinity Canvas and further game modes. Future changes should branch from this savepoint and must not silently overwrite it.

## 2. Canonical artifacts

- Playable build: [games/collective-rts/matrixgame_collective_rts_lab_v0_8.html](../../games/collective-rts/matrixgame_collective_rts_lab_v0_8.html)
- Plain-text source companion: [games/collective-rts/source/matrixgame_collective_rts_lab_v0_8.html.txt](../../games/collective-rts/source/matrixgame_collective_rts_lab_v0_8.html.txt)
- Folder entry point: [games/collective-rts/README.md](../../games/collective-rts/README.md)
- Machine-readable manifest: [games/collective-rts/savepoints/v0.8/manifest.json](../../games/collective-rts/savepoints/v0.8/manifest.json)
- Reproducible adapter harness: [games/collective-rts/tests/adapter-v0.8.cjs](../../games/collective-rts/tests/adapter-v0.8.cjs)
- Reusable selection helpers: [matrixgame-core/collective-rts/selection/](../../matrixgame-core/collective-rts/selection/README.md)

The .html file is ordinary UTF-8 source text. Windows commonly opens it in a browser because of file association. The companion .html.txt is intended for a text editor, source reading and copy/paste into other chats. It is a source copy, not a second implementation.

## 3. Stable control contract

| Input | Contract |
|---|---|
| Left-click own Unit | Select it and make it the active pilot |
| Left-click own HQ/building | Select the building; release the prior pilot |
| Click enemy / open ground | Never selects an enemy or clears the current selection |
| Left-click / hold on aim point with combat group selected | All selected, ready combat Units fire toward the pointer |
| Short left click | Release-triggered volley, so a quick click still produces shots |
| Hold left button | Repeated fire, respecting each Unit's own cooldown |
| WASD | Move the entire selected friendly group together |
| Right-click ground | Group move order |
| Right-click enemy Unit/building | Group attack order |
| Right-click resource field | Collector harvest order |
| Space | Manual melee by the active pilot only |
| Escape | Explicit deselection |
| RTS drag / modified drag | Rectangle selection, depending on active pilot context |
| Double-click friendly Unit | Select all friendly living Units of the same role/type |

The normal aim/fire gesture must not deselect the pilot or retarget selection on pointer release. Manual control cancels stale autonomous movement intent and stays active until an explicit handoff. Each Unit preserves its own combat cooldown.

## 4. Implemented capabilities

- Seeded 2D RTS simulation with economy, resources, production, construction, research and enemy opposition.
- Collectors / Builders / Guardians / Rangers / Scouts / Engineers.
- Hybrid, manual and AI controller profiles.
- Rectangle selection and additive group selection.
- Double-click selection by exact friendly Unit role.
- Coordinated group ranged fire, with each selected combat Unit aiming from its own position toward one shared pointer target.
- Group WASD movement with a shared speed derived from the slowest selected Unit to reduce formation stretching.
- Group right-click commands for movement, attacking enemy Units/buildings and harvesting resources.
- Autonomous attacks and Guard close-range melee.
- Visible sword-swing animation for manual and autonomous melee.
- Victory/defeat overlay, event ledger, and WorldSnapshot export.

## 5. Verification evidence and limitations

- The v0.8 HTML-adapter test was recorded in PR #313 as **17/17 checks passed**.
- Covered cases include single-pilot continuity, firing without accidental retargeting, coordinated short-click group volley, held group fire at per-Unit cooldowns, group WASD, group right-click move / attack-Unit / attack-building, single-pilot Space melee and swing state, Escape, rectangle and double-click selection, and API/snapshot version coherence.
- JavaScript syntax validation passed.
- The owner manually played the delivered v0.8 and reported that the steering and minigame worked very well.
- A full visual desktop-browser test was not completed in the development environment. Future changes should add real browser smoke tests at least for the input/viewport contract.

Do not upgrade the verification claim to "fully browser-tested" without actual browser evidence.

## 6. Repository and review state

- Implementation and tests are tracked in [PR #313](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/313).
- Human/AI control architecture is tracked in [Issue #310](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/310).
- Next viewport integration is tracked separately in [Issue #314](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/314).
- Savepoint branch: savepoint/matrixgame-collective-rts-v0.8-2026-12-26.
- The baseline remains an unmerged feature branch until PR review and explicit merge. Do not describe it as already integrated into main.

## 7. HTML source, copy and reuse

HTML is text-based markup, not a binary or compiled executable. Its extension usually makes Windows open the file in a browser. Use the companion .html.txt file to read the entire source as text and copy it into other chats or editors.

For reuse:
1. Read the folder README and the savepoint manifest.
2. Copy the full source from the .html.txt companion or inspect the .html source in GitHub.
3. Preserve the v0.8 file as a baseline; create a new feature branch for experiments.
4. Re-run the adapter harness and selection tests after input changes.
5. Update the manifest, README, test evidence and quest link after any accepted improvement.

## 8. Architecture direction

Keep the HTML build as a stable delivery format, not necessarily as the only editable source. Extract one behavior at a time into tested, renderer-independent modules:

- world/: canonical state, deterministic simulation ticks and snapshots.
- units/: role definitions, capabilities and lifecycle.
- orders/: move, attack, harvest, build and stop actions.
- combat/: aim, weapon cooldowns, projectile actions and melee animation.
- selection/: single, rectangle, additive and type-based group selection.
- ui/: contextual actions derived from selected object capabilities.
- render/: Canvas view and later Infinity Canvas viewport layers.

Use versioned, language-neutral data contracts such as WorldSnapshot, ActionProposal and ActionReceipt. Java/JavaFX can later implement a second adapter against the same contracts and conformance tests; a full rewrite is not justified yet. Multiplayer should use an authoritative world engine behind the same validated action pipeline. It remains a future extension.

## 9. Next quests

1. **Infinity Canvas zoom and camera:** mouse-wheel zoom anchored to the cursor; evaluate a pan gesture that does not collide with aim/fire, group selection, right-click commands or WASD. [Issue #314](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/314)
2. **Viewport overlays and metrics:** read-only selection/orders/health/resource/quest/event layers; time, resources, unit counts, APM-like input measures and combat statistics.
3. **Contextual production UI:** show only actions supported by the selected HQ, Barracks, Builder, Lab or other object.
4. **AI difficulty and training:** reproducible seeds, policy profiles, match logs, evaluation metrics and opt-in training quests.
5. **Human vs Human:** first local hot-seat or shared-screen mode; only later consider network multiplayer and server authority.
6. **Cross-game adapters:** reusable selection, action, replay and metric contracts for Infinity Canvas, board games, simulations and other Matrixgame worlds.

These are planned quests, not implemented features.
