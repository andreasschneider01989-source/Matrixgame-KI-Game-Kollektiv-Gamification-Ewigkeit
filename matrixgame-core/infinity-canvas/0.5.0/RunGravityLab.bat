@echo off
setlocal
cd /d "%~dp0"
if not exist build mkdir build
javac -encoding UTF-8 -Xlint:all -d build src\de\matrixgame\gravity\*.java GravityLab3DApp.java src\test\de\matrixgame\gravity\GravityLab51SelfTest.java
if errorlevel 1 exit /b 1
java -cp build de.matrixgame.gravity.GravityLab51SelfTest
if errorlevel 1 exit /b 1
java -cp build ordner1.GravityLab3DApp
