@echo off
setlocal
set "JAR=%~dp0Matrixgame-Grid-Tactics-AI-Lab-v0.3.jar"

if not exist "%JAR%" (
  echo The executable JAR is missing:
  echo %JAR%
  echo.
  echo Download the complete Windows ZIP package, or run build-jar.bat in the source app folder.
  pause
  exit /b 1
)

where java >nul 2>nul
if errorlevel 1 (
  echo Java 21 or newer was not found.
  echo Install a Java runtime, then double-click this file again.
  pause
  exit /b 1
)

java -jar "%JAR%"
if errorlevel 1 (
  echo.
  echo The game closed with an error. The message above may help diagnose it.
  pause
)
