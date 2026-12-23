# Matrixgame Infinite Explorer 0.5.0

Open `index.html` in a desktop browser or double-click `START_MATRIXGAME.bat`. The app is self-contained and needs no Java, Node or external dependencies.

The root application uses a 48×32 grid, four factions, local heuristic agents, a Unit Editor, 13 quests, resource gathering, production buildings, recipes, Metallurgy research, a Pulse Cutter, a Boulder pressure-plate puzzle and a Cave Guardian encounter.

Terminology: a triangle is a controllable Unit; a yellow circle is a movable Boulder / Felsblock, not a Unit; the Cave Guardian is an enemy.

See [the v0.5 architecture, recipes and quest rules](../docs/INFINITE_EXPLORER_V0.5.0.md). The editor-friendly source copy is `Matrixgame-Infinite-Explorer.html.txt`.

Standalone Java 17+ reference classes:
- `java/BoulderGridPhysics.java` — discrete gravity, rolling, pushing and mass-count tests.
- `java/MatrixgameCraftingEconomy.java` — transactional building/crafting, technologies, production ticks and event ledger.

Both Java classes compile with `javac --release 17 -Xlint:all -Werror` and run their self-tests with their `main` methods.

All resources, recipes, combat values and world data are synthetic game-model units, not real measurements. Agent policies are local heuristics, not remote LLMs. Live multiplayer and live snapshot integration with the existing Java RTS / BoulderDash runtimes remain future work.
