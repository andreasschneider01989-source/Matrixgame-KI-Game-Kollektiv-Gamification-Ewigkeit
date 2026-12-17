#!/usr/bin/env sh
set -eu
ROOT="$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)"
BUILD="$ROOT/build/earth-systems"
rm -rf "$BUILD"
mkdir -p "$BUILD/classes"
find "$ROOT/src/main/java" "$ROOT/src/test/java" -name '*.java' -print > "$BUILD/sources.txt"
javac --release 11 -Xlint:all -d "$BUILD/classes" @"$BUILD/sources.txt"
java -cp "$BUILD/classes" de.matrixgame.environment.EarthSystemsSelfTest
java -cp "$BUILD/classes" de.matrixgame.environment.EarthSystemsDemo
