@echo off
setlocal
set "APP_DIR=%~dp0"
set "JAR=%APP_DIR%Matrixgame-Grid-Tactics-AI-Lab-v0.5.jar"

if not exist "%JAR%" (
  echo Executable JAR not found. Building it with build-jar.bat ...
  call "%APP_DIR%build-jar.bat"
  if errorlevel 1 exit /b 1
)

where java >nul 2>nul
if errorlevel 1 (
  echo ERROR: Java 21 or newer was not found on PATH.
  echo Install a Java runtime and reopen this window.
  pause
  exit /b 1
)

java -jar "%JAR%"
if errorlevel 1 (
  echo.
  echo The game closed with an error. The message above may help diagnose it.
  pause
)
