@echo off
setlocal
where node >nul 2>nul
if errorlevel 1 (
  echo Node.js wurde nicht gefunden. Bitte Node.js 22 oder neuer installieren.
  echo Alternativ kann die Viewer-Seite ueber einen lokalen HTTP-Server gestartet werden.
  pause
  exit /b 1
)
node "%~dp0scripts\start-round-collision-viewer.mjs"
if errorlevel 1 pause
