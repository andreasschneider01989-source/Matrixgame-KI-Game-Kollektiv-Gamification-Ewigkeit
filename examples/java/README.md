# BoulderDashQuest — Java single-file starter

A small, deterministic, dependency-free Swing grid game. It lives in the existing Matrixgame repository as an executable example, not as a second game project.

## Requirements

- JDK 11 or newer
- Desktop environment with Swing
- No external libraries and no Maven setup required

## Run from the repository root

```bash
javac --release 11 -encoding UTF-8 examples/java/BoulderDashQuest.java
java -cp examples/java BoulderDashQuest
```

Run the headless model checks:

```bash
java -cp examples/java BoulderDashQuest --self-test
```

Expected final line: `BoulderDashQuest self-test: 10/10 passed.`

## Run in Eclipse

**Simplest route:** create a normal Java Project, copy `BoulderDashQuest.java` into the project's `src` folder (the default package is intentional for easy one-file import), then use **Run As → Java Application**.

Alternatively, in the existing Matrixgame Eclipse project, add `examples/java` as a source folder through **Project Properties → Java Build Path → Source → Add Folder**, then run `BoulderDashQuest.java` as a Java Application.

The source uses only Java 11 language/API features and standard Swing/AWT. It does not depend on the Matrixgame Maven artifact or any third-party library.

## Controls and rules

- Arrow keys or WASD: move one grid cell
- Space: wait one turn; rocks still fall
- P: pause input
- R: restart the same level
- Dig dirt, collect at least 6 of 8 gems, push rocks horizontally into empty cells, and reach the green exit.
- Rocks fall at most one cell per turn. A falling rock that hits the player ends the run.

## Current scope

This first slice is deliberately small: one fixed reproducible level, one player, basic gravity, pushing, scoring, restart, and ten model self-tests. Level editing, save/load, AI agents, rolling rocks, multiple levels and the Infinity Canvas adapter are future increments; they are not claimed as implemented.
