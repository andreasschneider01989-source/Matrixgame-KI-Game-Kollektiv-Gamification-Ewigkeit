@echo off
setlocal
set "ROOT=%~dp0..\.."
cd /d "%ROOT%" || exit /b 1
if not exist build mkdir build
javac --release 21 -encoding UTF-8 -Xlint:all -d build src\matrixgame\strategy\GameDefinition.java src\matrixgame\gridtactics\GridTacticsGame.java src\matrixgame\gridtactics\GridTacticsSearch.java src\matrixgame\gridtactics\GridTacticsTournament.java src\matrixgame\gridtactics\GridTacticsEditor.java
if errorlevel 1 (
  echo Compilation failed. Please check that JDK 21+ is installed and on PATH.
  pause
  exit /b 1
)
java -cp build matrixgame.gridtactics.GridTacticsEditor
