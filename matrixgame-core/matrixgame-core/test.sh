#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
bash build.sh
java -Xms16m -Xmx128m -XX:+UseSerialGC -ea -cp out matrixgame.SelfCheck
java -Xms16m -Xmx128m -XX:+UseSerialGC -ea -cp out matrixgame.planning.ProjectPlannerSelfCheck
java -Xms16m -Xmx128m -XX:+UseSerialGC -ea -cp out matrixgame.planning.GentleRoutineSelfCheck
java -Xms16m -Xmx128m -XX:+UseSerialGC -ea -cp out matrixgame.physics.GravityLawSelfCheck
java -Xms16m -Xmx128m -XX:+UseSerialGC -ea -cp out matrixgame.strategy.StrategyAndGoSelfCheck
java -Xms16m -Xmx128m -XX:+UseSerialGC -ea -cp out matrixgame.cognition.MemoryTrainingSelfCheck

java -Xms16m -Xmx128m -XX:+UseSerialGC -ea -cp out matrixgame.gridtactics.GridTacticsSelfCheck
java -Xms16m -Xmx128m -XX:+UseSerialGC -ea -cp out matrixgame.gridtactics.GridTacticsAdvancedSelfCheck
