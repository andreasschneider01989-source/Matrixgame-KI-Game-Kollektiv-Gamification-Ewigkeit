#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
BUILD_DIR="$ROOT/build/gravity-lab"
MAIN_DIR="$BUILD_DIR/main"
TEST_DIR="$BUILD_DIR/test"
OUTPUT="$ROOT/web/data/gravity-demo.json"

rm -rf "$BUILD_DIR"
mkdir -p "$MAIN_DIR" "$TEST_DIR" "$(dirname "$OUTPUT")"

find "$ROOT/src/main/java/de/matrixgame/gravity" -name '*.java' -print0 \
  | xargs -0 javac --release 11 -Xlint:all -d "$MAIN_DIR"

find "$ROOT/src/test/java/de/matrixgame/gravity" -name '*.java' -print0 \
  | xargs -0 javac --release 11 -Xlint:all -cp "$MAIN_DIR" -d "$TEST_DIR"

java -cp "$MAIN_DIR:$TEST_DIR" de.matrixgame.gravity.GravitySelfTest
java -cp "$MAIN_DIR:$TEST_DIR" de.matrixgame.gravity.KeplerOrbitSelfTest
java -cp "$MAIN_DIR:$TEST_DIR" de.matrixgame.gravity.AdaptiveGravitySelfTest
java -cp "$MAIN_DIR" de.matrixgame.gravity.GravityDemo "$OUTPUT"
java -cp "$MAIN_DIR" de.matrixgame.gravity.KeplerOrbitDemo "$ROOT/web/data/kepler-ellipse.json"
java -cp "$MAIN_DIR" de.matrixgame.gravity.AdaptiveGravityDemo
