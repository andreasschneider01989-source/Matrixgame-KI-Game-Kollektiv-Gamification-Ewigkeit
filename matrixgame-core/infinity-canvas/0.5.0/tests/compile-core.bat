@echo off
setlocal
cd /d "%~dp0.."
if not exist build mkdir build
javac -encoding UTF-8 -d build ^
 java\src\matrixgame\infinitycanvas\CanvasField.java ^
 java\src\matrixgame\infinitycanvas\ScreenProjection.java ^
 java\src\matrixgame\infinitycanvas\Vec3.java ^
 java\src\matrixgame\infinitycanvas\WorldEntity3D.java ^
 java\src\matrixgame\infinitycanvas\WorldSnapshot.java ^
 java\src\matrixgame\infinitycanvas\InfinityZoomCamera2D.java ^
 java\src\matrixgame\infinitycanvas\InfinityCanvas2DRenderer.java ^
 tests\CoreSelfTest.java
if errorlevel 1 exit /b 1
java -cp build matrixgame.infinitycanvas.CoreSelfTest
if errorlevel 1 exit /b 1
echo Core compile and self-test PASS
