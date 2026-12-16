@echo off
setlocal
cd /d %~dp0
if not exist out mkdir out
javac -encoding UTF-8 -d out ..\tictactoe\src\MatrixgameTicTacToe.java ..\equation-bridge\src\EquationTruthBridge.java
if errorlevel 1 (
  echo Compilation fehlgeschlagen.
  pause
  exit /b 1
)
java -cp out MatrixgameTicTacToe --self-test
if errorlevel 1 (
  pause
  exit /b 1
)
java -cp out EquationTruthBridge
pause
