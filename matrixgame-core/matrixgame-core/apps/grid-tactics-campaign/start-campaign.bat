@echo off
setlocal
set "APP_DIR=%~dp0"
set "JAR=%APP_DIR%Matrixgame-Grid-Tactics-Campaign-v0.2.jar"
if not exist "%JAR%" (
  call "%APP_DIR%build-campaign.bat"
  if errorlevel 1 exit /b 1
)
java -jar "%JAR%"
if errorlevel 1 pause
