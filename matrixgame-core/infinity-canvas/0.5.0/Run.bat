@echo off
setlocal
cd /d "%~dp0"
if not exist build mkdir build
javac -encoding UTF-8 -d build MatrixgameInfinityCanvas.java ResearchWorkspace.java CosmicReferenceFrameModel.java GravityLab3DApp.java src\de\matrixgame\gravity\*.java
if errorlevel 1 exit /b 1
java -cp build ordner1.MatrixgameInfinityCanvas %*
