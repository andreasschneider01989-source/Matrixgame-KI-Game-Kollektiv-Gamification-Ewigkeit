# Matrixgame Combat & Research Reference Core

Standalone Java 17 reference module for the late-game tower stalemate and the next combined-arms research increment.

## Build and test

Windows: run Build.bat.

Cross-platform:

    javac --release 17 -Xlint:all -Werror -d out $(find src tests -name '*.java')
    java -cp out matrixgame.combat.BattleDoctrineSelfTest

Expected result: PASS: 30 assertions in 6 test groups.

## Scope

This package is not the complete Matrixgame game and is not yet wired into MatrixgameInfinityCanvas2 0.4.5. It supplies testable reference calculations for:

- current tower range and damage, and a movement-based melee-survival estimate;
- an explainable front-line and siege doctrine selector;
- forward-outpost geometry;
- five finite-flight siege research tiers;
- projectile kinetic energy and straight-line finite flight;
- ammunition mass partition between storage, flight, debris and recovery;
- finite-energy laser interception estimates.

All values are game-model parameters in the current Matrixgame coordinate, mass, HP and tick conventions. They are not empirically calibrated physical or weapons data. The conversion from kinetic energy to HP damage is explicitly a game-balance rule.

See docs/LATE_GAME_COMBAT_AND_RESEARCH_MODEL_2026-12-21.md for the integration plan and model limitations.
