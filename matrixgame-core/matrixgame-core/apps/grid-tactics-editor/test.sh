#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
cd "$ROOT"
mkdir -p build
javac --release 21 -encoding UTF-8 -Xlint:all -d build \
  src/matrixgame/strategy/GameDefinition.java \
  src/matrixgame/strategy/SearchAlgorithms.java \
  src/matrixgame/gridtactics/GridTacticsGame.java \
  src/matrixgame/gridtactics/GridTacticsSearch.java \
  src/matrixgame/gridtactics/GridTacticsTournament.java \
  test/matrixgame/gridtactics/GridTacticsSelfCheck.java \
  test/matrixgame/gridtactics/GridTacticsAdvancedSelfCheck.java
java -cp build matrixgame.gridtactics.GridTacticsSelfCheck
java -cp build matrixgame.gridtactics.GridTacticsAdvancedSelfCheck
