#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p out
find src/main/java -name '*.java' -print > sources.txt
javac --release 17 -encoding UTF-8 -d out @sources.txt
java -Dfile.encoding=UTF-8 -cp out matrixgame.learning.MatrixgameCognitiveLab
