@echo off
setlocal
cd /d "%~dp0"
chcp 65001 >nul
if not exist out mkdir out
dir /s /b src\main\java\*.java src\test\java\*.java > sources.txt
javac --release 17 -encoding UTF-8 -d out @sources.txt
if errorlevel 1 goto error
java -ea -Dfile.encoding=UTF-8 -cp out matrixgame.learning.SelfTest
if errorlevel 1 goto error
java -ea -Dfile.encoding=UTF-8 -cp out matrixgame.learning.math.MathTrainingSelfTest
if errorlevel 1 goto error
endlocal
exit /b 0
:error
echo Tests fehlgeschlagen.
pause
exit /b 1
