#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p out
find src/main/java -name '*.java' -print > sources.txt
javac --release 17 -encoding UTF-8 -Xlint:all -Werror -d out @sources.txt
java -Djava.awt.headless=true -cp out matrixgame.learning.CognitiveLabSwingApp --smoke
