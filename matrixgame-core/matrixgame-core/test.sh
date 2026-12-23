#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
bash build.sh
java -ea -cp out matrixgame.SelfCheck
java -ea -cp out matrixgame.planning.ProjectPlannerSelfCheck
java -ea -cp out matrixgame.planning.GentleRoutineSelfCheck
java -ea -cp out matrixgame.physics.GravityLawSelfCheck
