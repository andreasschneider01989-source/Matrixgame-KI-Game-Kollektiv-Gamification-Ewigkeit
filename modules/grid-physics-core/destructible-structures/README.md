# Matrixgame Destructible Structures Reference Core

**Version:** 0.1.0 · **Date:** 21 December 2026  
**Java:** 17+ · **Dependencies:** none  
**Status:** isolated executable reference module; not yet wired into the live Infinity Canvas game.

## What this module establishes

Every structure has finite, positive maximum health and can be damaged. This includes HQs, barracks, towers, storage, farms, greenhouses, research labs, workshops, relays, outposts and wonders. A construction site is represented by the same typed structure object from the moment material has been deposited; it is targetable before it becomes operational.

Destruction does not delete matter. Active structure mass becomes rubble mass. Salvage moves a declared fraction of rubble into a recovered-material account. Construction progress changes structural support/health but creates no mass. The model uses explicit game parameters, not measured engineering strength values.

The API is immutable: each action returns a before/after report. A future adapter can therefore publish a new WorldSnapshot without letting the Canvas renderer change simulation state.

## Build and test

From this module directory:

\`\`\`bash
mkdir -p out
javac --release 17 -Xlint:all -Werror -d out $(find src tests -name '*.java')
java -cp out matrixgame.gridphysics.DestructibleStructureSelfTest
\`\`\`

Expected final line:

\`\`\`text
78 assertions passed across 11 destructive-structure test groups.
\`\`\`

## Model boundary

- Health is a transparent game-strength model scaled by structural mass, structure type and material class.
- applyImpactDamage converts already-accounted impact deformation energy into game health damage using an explicit coefficient and threshold. It must not account for the same dissipated impact energy a second time.
- There is no empirically calibrated concrete/steel/wood failure model here.
- This module does not yet patch the user's locally running Matrixgame 0.4.3 source. It is an isolated core for review and later adapter integration.
