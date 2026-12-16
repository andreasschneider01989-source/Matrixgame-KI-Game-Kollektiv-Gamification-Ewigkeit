@echo off
setlocal
if not exist bin mkdir bin
javac -encoding UTF-8 -d bin src\MatrixgameGo.java
if errorlevel 1 exit /b 1
jar --create --file MatrixgameGo.jar --main-class MatrixgameGo -C bin .
if errorlevel 1 exit /b 1
echo Build erfolgreich: MatrixgameGo.jar
