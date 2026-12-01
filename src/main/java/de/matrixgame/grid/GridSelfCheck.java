package de.matrixgame.grid;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Eigenständiger Selbsttest ohne externe Test-Frameworks (läuft überall, auch in CI).
 * Aufruf:  java -cp build de.matrixgame.grid.GridSelfCheck
 */
public class GridSelfCheck {

    private static int passed = 0, failed = 0;

    static void check(boolean cond, String name) {
        if (cond) { passed++; System.out.println("PASS | " + name); }
        else      { failed++; System.out.println("FAIL | " + name); }
    }

    public static void main(String[] args) throws IOException {
        // 1. GridMap Grundfunktionen
        GridMap m = new GridMap(10, 8);
        check(m.getWidth() == 10 && m.getHeight() == 8, "GridMap Maße");
        m.set(3, 4, CellType.WALL);
        check(m.get(3, 4) == CellType.WALL, "Zelle setzen/lesen");
        check(!m.isPassable(new GridPos(3, 4)), "Mauer unpassierbar");
        check(m.get(-1, 0) == CellType.WALL, "Out-of-bounds = Wand");

        // 2. Editor-Werkzeuge
        m.line(0, 0, 5, 5, CellType.BRIDGE);
        check(m.get(2, 2) == CellType.BRIDGE, "Bresenham-Linie");
        m.fillRect(6, 6, 8, 7, CellType.FOOD);
        check(m.count(CellType.FOOD) == 6, "Rechteck füllen");

        // 3. Deterministische Generierung
        GridMap g1 = GridMap.generate(24, 14, 42);
        GridMap g2 = GridMap.generate(24, 14, 42);
        check(g1.toString().equals(g2.toString()), "Generierung deterministisch (Seed)");
        check(g1.count(CellType.SPAWN) == 1, "Genau ein Spawn");
        check(g1.count(CellType.FOOD) >= 3, "Nahrung vorhanden");

        // 4. Pfadfindung
        MovementModel bfs = MovementModel.bfs(), astar = MovementModel.astar();
        GridMap open = new GridMap(6, 3);
        List<GridPos> pBfs = bfs.findPath(open, new GridPos(0, 1), new GridPos(5, 1));
        List<GridPos> pAst = astar.findPath(open, new GridPos(0, 1), new GridPos(5, 1));
        check(pBfs.size() == 6 && pAst.size() == 6, "BFS/A* finden offenen Weg (6 Zellen)");

        GridMap blocked = new GridMap(4, 4);
        for (int y = 0; y < 4; y++) blocked.set(2, y, CellType.WALL);
        check(bfs.findPath(blocked, new GridPos(0, 0), new GridPos(3, 3)).isEmpty(),
            "Blockade erkannt (kein Pfad)");

        // A* wählt bei Kosten den billigeren Weg: Waldstreifen vs. Umweg
        GridMap cost = new GridMap(5, 3);
        for (int x = 0; x < 5; x++) cost.set(x, 1, CellType.FOREST);
        List<GridPos> cheap = astar.findPath(cost, new GridPos(0, 1), new GridPos(4, 1));
        check(!cheap.isEmpty() && !cheap.contains(new GridPos(2, 1)),
            "A* meidet teuren Wald (Umweg über Reihe 0/2)");

        // 5. Map-Dateiformat Roundtrip
        Path tmp = Files.createTempFile("grid", ".map");
        g1.saveTo(tmp);
        GridMap loaded = GridMap.loadFrom(tmp);
        check(g1.toString().equals(loaded.toString()), ".map Save/Load Roundtrip");
        Files.deleteIfExists(tmp);

        // 6. Simulation läuft und ist reproduzierbar
        GridGameSim s1 = new GridGameSim(GridMap.generate(20, 12, 7), 7);
        s1.spawnAgent(0); s1.spawnAgent(1); s1.setupDefaultQuests();
        StringBuilder o1 = new StringBuilder();
        for (int i = 0; i < 50; i++) o1.append(s1.step()).append('|').append(s1.render());

        GridGameSim s2 = new GridGameSim(GridMap.generate(20, 12, 7), 7);
        s2.spawnAgent(0); s2.spawnAgent(1); s2.setupDefaultQuests();
        StringBuilder o2 = new StringBuilder();
        for (int i = 0; i < 50; i++) o2.append(s2.step()).append('|').append(s2.render());
        check(o1.toString().equals(o2.toString()), "Simulation deterministisch (50 Ticks)");
        check(s1.getTick() == 50, "Tick-Zähler");

        // 7. Gamification-Kopplung: XP -> Level, Quest-Belohnung -> Bewusstsein
        GridAgent a = new GridAgent(new GridPos(1, 1), 0, 1);
        double cBefore = a.getConsciousnessLevel();
        a.addExperience(5000);
        check(a.getLevel() >= 2, "XP führt zu Level-Up");
        GridQuest q = GridQuest.collect(1);
        q.addProgress(1);
        q.check(a, m, 1);
        check(q.isCompleted(), "Quest-Erfüllung (Collect)");
        q.applyReward(a);
        check(a.getConsciousnessLevel() > cBefore, "Quest-Belohnung erhöht Bewusstsein");

        System.out.printf("%nSelbsttest: %d PASS / %d FAIL%n", passed, failed);
        System.exit(failed == 0 ? 0 : 1);
    }
}
