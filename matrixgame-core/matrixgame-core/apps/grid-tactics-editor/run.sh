#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
cd "$ROOT"
mkdir -p build
javac --release 21 -encoding UTF-8 -Xlint:all -d build \
  src/matrixgame/strategy/GameDefinition.java \
  src/matrixgame/gridtactics/GridTacticsGame.java \
  src/matrixgame/gridtactics/GridTacticsSearch.java \
  src/matrixgame/gridtactics/GridTacticsTournament.java \
  src/matrixgame/gridtactics/GridTacticsEditor.java
java -cp build matrixgame.gridtactics.GridTacticsEditor
