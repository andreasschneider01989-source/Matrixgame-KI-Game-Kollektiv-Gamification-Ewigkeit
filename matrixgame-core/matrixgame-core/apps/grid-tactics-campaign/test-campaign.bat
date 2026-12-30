@echo off
setlocal
set "APP_DIR=%~dp0"
set "OUT=%APP_DIR%build\test-classes"
if exist "%OUT%" rmdir /s /q "%OUT%"
mkdir "%OUT%"
pushd "%APP_DIR%" || exit /b 1
javac --release 21 -encoding UTF-8 -Xlint:all -d "%OUT%" ^
  src\matrixgame\strategy\GameDefinition.java ^
  src\matrixgame\gridtactics\GridTacticsGame.java ^
  src\matrixgame\gridtactics\GridTacticsSearch.java ^
  src\matrixgame\gridtactics\GridTacticsCampaign.java ^
  test\matrixgame\gridtactics\GridTacticsCampaignSelfCheck.java
if errorlevel 1 (
  popd
  pause
  exit /b 1
)
java -cp "%OUT%" matrixgame.gridtactics.GridTacticsCampaignSelfCheck
set "RESULT=%ERRORLEVEL%"
popd
if not "%RESULT%"=="0" pause
exit /b %RESULT%
