# Runnable Java Grid Games

These are small, dependency-free Swing examples in the existing Matrixgame repository. They are executable learning slices, not a claim that the full Matrixgame architecture is already integrated.

## Requirements
- JDK 11 or newer
- Desktop environment with Swing/AWT
- No external libraries and no Maven setup required

## BoulderDashQuest
A compact Boulder Dash baseline with a deterministic 20×13 level, dirt digging, gem collection, horizontal rock pushing, one-cell rock gravity, score, pause/restart and ten model self-tests.

Compile and run from the repository root:
    javac --release 11 -encoding UTF-8 examples/java/BoulderDashQuest.java
    java -cp examples/java BoulderDashQuest
    java -Djava.awt.headless=true -cp examples/java BoulderDashQuest --self-test

## MatrixgameGridLab
A 24×16 2D editor and strategy sandbox with wall/earth/empty/rock/gem/player/exit brushes, editor/play modes, zoom, camera pan, level save/load (.mgrid), quest/status inspector, adjustable gem target, basic rock gravity and a deterministic BFS agent. The model tests cover the editor, physics rules, save/load validation, BFS hazard handling and a complete successful agent run.

Compile and run:
    javac --release 11 -encoding UTF-8 -Xlint:all -Werror examples/java/MatrixgameGridLab.java
    java -cp examples/java MatrixgameGridLab
    java -Djava.awt.headless=true -cp examples/java MatrixgameGridLab --self-test

Expected final line: MatrixgameGridLab self-test: 22/22 passed.

See the Grid Lab quickstart (MATRIXGAME_GRID_LAB_QUICKSTART.md) and design/build report (../../research/MATRIXGAME_GRID_LAB_DESIGN_AND_BUILD_REPORT_2026-12-10.md).

## Run in Eclipse
Simplest route: create a normal Java Project, copy the desired .java file into the project's src folder (the examples use the default package for easy one-file import), then use Run As → Java Application.

Alternatively, add examples/java as a source folder through Project Properties → Java Build Path → Source → Add Folder, then run either class as a Java Application. Both classes use only Java 11 language/API features and standard Swing/AWT.

## MatrixgameGridLab controls
- Editor: choose a brush and click cells.
- Play: arrow keys or WASD to move.
- SPACE: wait one turn; rocks still update.
- E: switch Editor/Play; R: reset.
- P: start/pause BFS agent; ESC: stop agent.
- Mouse wheel: zoom; right mouse drag: pan; left mouse drag: paint. Ctrl+Z/Ctrl+Y: undo/redo.
- Save/Load: .mgrid level files.
