@echo off
setlocal
cd /d "%~dp0"
chcp 65001 >nul
if not exist out mkdir out
if not exist dist mkdir dist
dir /s /b src\main\java\*.java > sources.txt
javac --release 17 -encoding UTF-8 -d out @sources.txt
if errorlevel 1 goto error
echo Main-Class: matrixgame.learning.CognitiveLabSwingApp> manifest.txt
jar cfm dist\matrixgame-cognitive-lab-gui-0.1.1.jar manifest.txt -C out .
if errorlevel 1 goto error
echo Created: dist\matrixgame-cognitive-lab-gui-0.1.1.jar
endlocal
exit /b 0
:error
echo Build der GUI-JAR fehlgeschlagen.
pause
exit /b 1
