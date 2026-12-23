# Matrixgame Infinite Explorer v0.4.0

## What changed
- 48 × 32 navigable Canvas grid with explicit resource markers: green B = biomass, orange Fe = ore, purple diamond = crystal, amber circle = Boulder, cyan ring = selected unit.
- Four color-coded factions and four local rule-based agent roles: Scout, Harvester, Engineer and Guardian.
- Unit Editor for name, faction, role, behavior, movement speed, energy and per-unit AI enablement.
- Autonomous exploring, gathering, building and neutral-control-point capture, plus faction encounters and faction scoring.
- Seven quests with explicit conditions and one-time XP rewards.
- Grid Boulder physics: gravity, resting, diagonal roll, manual push, collision/energy effects and rock mass invariant.
- Independent synthetic Newton two-body lab using velocity-Verlet, model-time and energy-drift display.
- Pause, single-step, x1/x2/x4, JSON save/import/export, JSONL event export and GitHub navigation hub.

## Local verification performed
- Source check: passed.
- Browser interaction check: passed in headless Chromium; includes real right-click path command, editor updates, Grove construction, 40 AI ticks, biomass harvest/regrowth, cave navigation, Boulder push, physics view, Model Lab, seven quest cards, JSON export/import; no page/console errors observed.
- Java BoulderGridPhysics: Java 17 compile with -Xlint:all -Werror passed; three self-test groups passed.

## Run locally
Open `web/index.html` in a current desktop browser. On Windows, run `web/START_MATRIXGAME.bat`. The app has no external runtime dependencies.

## Eclipse copy/paste module
`java/BoulderGridPhysics.java` is standalone and has no package declaration or external libraries. Create a Java class named `BoulderGridPhysics`, paste the complete file, then run its `main` method. Requires Java 17+ (user environment has Java 22).

## Boundaries
The four agent policies are local deterministic/heuristic game logic, not remote LLM agents. There is no network multiplayer, no automatic GitHub write access and no live snapshot bridge to the other Java simulations yet. The Newton and Boulder models are separate reference layers. All world values are synthetic game data, not real measurements or validated environmental/scientific predictions.

## Next integration candidates
1. Add a BoulderDash-compatible cave scenario adapter and tile-state import/export.
2. Connect Java WorldSnapshot files through a versioned JSON bridge (read-only first).
3. Add combat/defence and diplomacy as explicit strategy modules.
4. Add a shared Condition Quest adapter so the generic scoring engine can score grid actions without duplicating core rule code.
5. Introduce multi-player only after deterministic turn ownership, save migration and conflict resolution are defined.
