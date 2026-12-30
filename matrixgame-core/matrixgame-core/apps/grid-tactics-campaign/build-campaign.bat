@echo off
setlocal
set "APP_DIR=%~dp0"
set "OUT=%APP_DIR%build\classes"
set "JAR=%APP_DIR%Matrixgame-Grid-Tactics-Campaign-v0.1.jar"

where javac >nul 2>nul
if errorlevel 1 (
  echo ERROR: JDK 21 or newer is required. javac was not found on PATH.
  pause
  exit /b 1
)

if exist "%OUT%" rmdir /s /q "%OUT%"
mkdir "%OUT%"
pushd "%APP_DIR%" || goto :fail

javac --release 21 -encoding UTF-8 -Xlint:all -d "%OUT%" ^
  src\matrixgame\strategy\GameDefinition.java ^
  src\matrixgame\gridtactics\GridTacticsGame.java ^
  src\matrixgame\gridtactics\GridTacticsSearch.java ^
  src\matrixgame\gridtactics\GridTacticsCampaign.java
if errorlevel 1 (
  popd
  goto :fail
)
popd

where jar >nul 2>nul
if errorlevel 1 goto :fail
if exist "%JAR%" del "%JAR%"
jar --create --file "%JAR%" --main-class matrixgame.gridtactics.GridTacticsCampaign -C "%OUT%" .
if errorlevel 1 goto :fail

echo.
echo Build successful:
echo %JAR%
exit /b 0

:fail
echo.
echo BUILD FAILED. Details are shown above.
pause
exit /b 1
