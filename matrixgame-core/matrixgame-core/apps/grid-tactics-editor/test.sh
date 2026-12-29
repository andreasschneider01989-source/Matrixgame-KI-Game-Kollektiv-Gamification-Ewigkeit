#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
cd "$ROOT"
mkdir -p build
javac --release 21 -encoding UTF-8 -Xlint:all -d build \
  src/matrixgame/strategy/GameDefinition.java \
  src/matrixgame/strategy/SearchAlgorithms.java \
  src/matrixgame/strategy/DecisionTrace.java \
  src/matrixgame/gridtactics/GridTacticsGame.java \
  test/matrixgame/gridtactics/GridTacticsSelfCheck.java
java -cp build matrixgame.gridtactics.GridTacticsSelfCheck
