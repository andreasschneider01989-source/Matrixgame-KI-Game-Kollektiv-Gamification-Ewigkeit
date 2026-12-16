#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p out
javac -encoding UTF-8 -d out ../tictactoe/src/MatrixgameTicTacToe.java ../equation-bridge/src/EquationTruthBridge.java
java -cp out MatrixgameTicTacToe --self-test
java -cp out EquationTruthBridge
