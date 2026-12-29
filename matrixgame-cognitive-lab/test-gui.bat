@echo off
setlocal
cd /d "%~dp0"
chcp 65001 >nul
if not exist out mkdir out
dir /s /b src\main\java\*.java src\test\java\*.java > sources.txt
javac --release 17 -encoding UTF-8 -Xlint:all -Werror -d out @sources.txt
if errorlevel 1 goto error
java -ea -Dfile.encoding=UTF-8 -cp out matrixgame.learning.quest.ConditionQuestSelfTest
if errorlevel 1 goto error
java -ea -Dfile.encoding=UTF-8 -cp out matrixgame.learning.math.MathTrainingSelfTest
if errorlevel 1 goto error
java -Djava.awt.headless=true -cp out matrixgame.learning.CognitiveLabSwingApp --smoke
if errorlevel 1 goto error
echo GUI-Smoke-Test erfolgreich.
endlocal
exit /b 0
:error
echo GUI-Smoke-Test fehlgeschlagen.
pause
exit /b 1
