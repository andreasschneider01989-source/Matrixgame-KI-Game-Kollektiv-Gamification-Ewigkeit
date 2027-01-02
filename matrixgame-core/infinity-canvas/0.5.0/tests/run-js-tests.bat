@echo off
setlocal
cd /d "%~dp0.."
node tests\infinity-zoom-camera-2d.test.cjs
if errorlevel 1 exit /b 1
node tests\life-flow-engine.test.cjs
if errorlevel 1 exit /b 1
echo JavaScript tests PASS
