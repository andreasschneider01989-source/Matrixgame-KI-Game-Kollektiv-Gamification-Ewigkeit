#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p out dist
find src/main/java -name '*.java' -print > sources.txt
javac --release 17 -encoding UTF-8 -d out @sources.txt
printf 'Main-Class: matrixgame.learning.CognitiveLabSwingApp\n' > manifest.txt
jar cfm dist/matrixgame-cognitive-lab-gui-0.1.1.jar manifest.txt -C out .
echo "Created: dist/matrixgame-cognitive-lab-gui-0.1.1.jar"
