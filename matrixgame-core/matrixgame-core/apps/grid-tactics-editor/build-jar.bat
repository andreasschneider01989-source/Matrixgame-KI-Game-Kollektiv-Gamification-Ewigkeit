@echo off
setlocal
set "APP_DIR=%~dp0"
set "ROOT=%APP_DIR%..\.."
set "OUT=%ROOT%\build\grid-tactics-classes"
set "JAR=%APP_DIR%Matrixgame-Grid-Tactics-AI-Lab-v0.5.jar"

where javac >nul 2>nul
if errorlevel 1 (
  echo ERROR: JDK 21 or newer is required. javac was not found on PATH.
  echo Install a JDK, then reopen this window and try again.
  pause
  exit /b 1
)

if exist "%OUT%" rmdir /s /q "%OUT%"
mkdir "%OUT%"
pushd "%ROOT%" || goto :fail
javac --release 21 -encoding UTF-8 -Xlint:all -d "%OUT%" ^
  src\matrixgame\strategy\GameDefinition.java ^
  src\matrixgame\gridtactics\GridTacticsGame.java ^
  src\matrixgame\gridtactics\GridTacticsSearch.java ^
  src\matrixgame\gridtactics\GridTacticsTournament.java ^
  src\matrixgame\gridtactics\GridTacticsEditor.java ^
  src\matrixgame\gridtactics\GridTacticsPhysics.java
if errorlevel 1 (
  popd
  goto :fail
)
popd

where jar >nul 2>nul
if errorlevel 1 (
  echo ERROR: The JDK jar tool was not found.
  pause
  exit /b 1
)
if exist "%JAR%" del "%JAR%"
jar --create --file "%JAR%" --main-class matrixgame.gridtactics.GridTacticsEditor -C "%OUT%" .
if errorlevel 1 goto :fail

echo.
echo Build successful:
echo %JAR%
exit /b 0

:fail
echo.
echo BUILD FAILED. The details are shown above.
pause
exit /b 1
