#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p out
find src/main/java src/test/java -name '*.java' -print > sources.txt
javac --release 17 -encoding UTF-8 -d out @sources.txt
java -ea -Dfile.encoding=UTF-8 -cp out matrixgame.learning.SelfTest
java -ea -Dfile.encoding=UTF-8 -cp out matrixgame.learning.math.MathTrainingSelfTest
