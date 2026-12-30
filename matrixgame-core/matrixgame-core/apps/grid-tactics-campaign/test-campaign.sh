#!/usr/bin/env bash
set -euo pipefail
APP_DIR="$(cd "$(dirname "$0")" && pwd)"
OUT="$APP_DIR/build/test-classes"
rm -rf "$OUT"
mkdir -p "$OUT"
cd "$APP_DIR"
javac --release 21 -encoding UTF-8 -Xlint:all -d "$OUT" \
  src/matrixgame/strategy/GameDefinition.java \
  src/matrixgame/gridtactics/GridTacticsGame.java \
  src/matrixgame/gridtactics/GridTacticsSearch.java \
  src/matrixgame/gridtactics/GridTacticsCampaign.java \
  test/matrixgame/gridtactics/GridTacticsCampaignSelfCheck.java
java -cp "$OUT" matrixgame.gridtactics.GridTacticsCampaignSelfCheck
