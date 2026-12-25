@echo off
setlocal
cd /d "%~dp0"
chcp 65001 >nul
if not exist out mkdir out
dir /s /b src\main\java\*.java > sources.txt
javac --release 17 -encoding UTF-8 -d out @sources.txt
if errorlevel 1 goto error
java -Dfile.encoding=UTF-8 -cp out matrixgame.learning.CognitiveLabSwingApp
if errorlevel 1 goto error
endlocal
exit /b 0
:error
echo Build oder GUI-Start fehlgeschlagen. Pruefe Java 17+ und eine grafische Windows-Sitzung.
pause
exit /b 1
