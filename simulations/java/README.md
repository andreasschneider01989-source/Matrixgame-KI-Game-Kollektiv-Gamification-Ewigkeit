# Matrixgame Universal Grid Lab — Java baseline

## Archived source
- Class: `rhgr.MatrixgameUniversalGridLab_v12_0`
- Version: `v0.12.0`
- Source file: [MatrixgameUniversalGridLab_v12_0.java](rhgr/MatrixgameUniversalGridLab_v12_0.java)
- Origin: source pasted by the project owner into ChatGPT on 2026-11-28.
- This archive preserves the supplied source; it is not a redesign or feature rewrite.

## Reproducible local build and self-test

Requires Java 17 or newer. From this directory:

```powershell
javac -encoding UTF-8 -d out rhgr/MatrixgameUniversalGridLab_v12_0.java
java -Djava.awt.headless=true -cp out rhgr.MatrixgameUniversalGridLab_v12_0 --self-test
```

Baseline verification performed during archival:
- Compiler/runtime: OpenJDK 21.0.12.1
- Result: 112 self-test checks passed
- The 306-tick regression reported population 115, births 86, deaths 5, food 702, buildings 7, all 6 teams with a citadel, and 10 level-2 units produced.
- These results are software-test evidence for this code version, not external scientific validation.

## Change policy
- Treat this file as the preserved v0.12.0 baseline.
- Do not overwrite this baseline when adding features.
- Develop future work on separate branches and preferably in new classes/modules.
- Preserve the existing camera, zoom/pan, infinite-frontier behavior, simulation tick semantics, and regression tests.
- Clearly separate REAL measurements, ESTIMATES, and GAME values in future resource/AI-economy features.
- Keep 2D simulation state canonical; future 2.5D/3D renderers should be alternate views over versioned snapshots, not duplicate simulation engines.

## Next planned work
1. Inspect and document the current architecture and controls.
2. Add a read-only, versioned WorldSnapshot export.
3. Prototype a separate statistics/AI-economy view without changing the simulation core.
4. Evaluate the next simulation scenario before implementing it.
