package de.matrixgame.grid;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Spielbare Basissimulation auf dem 2D-Grid.
 *
 * Regeln pro Tick:
 *  1. Jeder lebende Agent handelt: Food aufnehmen, Quests prüfen,
 *     ggf. Gegner angreifen oder sich bewegen (Bewusstseinslevel steuert Kooperation).
 *  2. Energieverbrauch & Regeneration (Allmende-Hunger).
 *  3. Quest-Belohnungen (XP, Score, Bewusstsein) – Gamification.
 *  4. Nahrung respawnt periodisch (nachwachsende Allmende).
 *
 * deterministisch: gleicher Seed + gleiche Aktionen => gleiches Ergebnis.
 */
public class GridGameSim {

    public static final int FOOD_ENERGY = 25;
    public static final double MOVE_COST = 1.0;
    public static final int FOOD_RESPAWN_TICKS = 40;

    private final GridMap map;
    private final List<GridAgent> agents = new ArrayList<>();
    private final List<GridQuest> quests = new ArrayList<>();
    private final MovementModel movement;
    private final Random rnd;
    private long tick = 0;
    private boolean gameOver = false;

    public GridGameSim(GridMap map, long seed) {
        this(map, seed, MovementModel.astar());
    }

    public GridGameSim(GridMap map, long seed, MovementModel movement) {
        this.map = map;
        this.rnd = new Random(seed);
        this.movement = movement;
    }

    // ========== AUFBAU ==========

    public GridAgent spawnAgent(int team) {
        List<GridPos> spawns = map.findAll(CellType.SPAWN);
        GridPos p = spawns.isEmpty() ? new GridPos(1, 1) : spawns.get(rnd.nextInt(spawns.size()));
        GridAgent a = new GridAgent(p, team, rnd.nextLong());
        agents.add(a);
        return a;
    }

    public void addQuest(GridQuest q) { if (q != null) quests.add(q); }

    /** Standard-Questset des Basisspiels. */
    public void setupDefaultQuests() {
        addQuest(GridQuest.reachSpawnToFood(map, rnd));
        addQuest(GridQuest.collect(3));
        addQuest(GridQuest.crossBridge(map, rnd));
        addQuest(GridQuest.survive(60));
    }

    // ========== HAUPTLOOP ==========

    /** Ein Simulationsschritt für alle Agenten. Liefert Ereignisse als Text (für UI/Log). */
    public List<String> step() {
        List<String> events = new ArrayList<>();
        if (gameOver) return events;
        tick++;

        for (GridAgent a : agents) {
            if (!a.isAlive()) continue;

            // 1. Auf der Stelle: Nahrung aufnehmen?
            if (map.get(a.getPos()) == CellType.FOOD) {
                map.set(a.getPos(), CellType.EMPTY);
                a.addEnergy(FOOD_ENERGY);
                a.addScore(5);
                a.addExperience(50);
                events.add(a.getName() + " isst Nahrung bei " + a.getPos());
                for (GridQuest q : quests)
                    if (q.getKind() == GridQuest.Kind.COLLECT_FOOD && !q.isCompleted()) q.addProgress(1);
            }

            // 2. Interaktion mit Nachbarn: Kampf oder Teilen (Hawkins-Logik)
            for (GridAgent other : agents) {
                if (other == a || !other.isAlive()) continue;
                if (other.getPos().distanceTo(a.getPos()) != 1) continue;
                if (other.getTeam() != a.getTeam()) {
                    a.attack(other);
                    events.add(a.getName() + " greift " + other.getName() + " an!");
                } else if (a.getConsciousnessLevel() >= 500 && a.getEnergy() > 30 && other.getEnergy() < 20) {
                    other.addEnergy(10); a.addEnergy(-10);
                    a.evolveConsciousness(2);
                    events.add(a.getName() + " teilt Energie mit " + other.getName() + " (Kollektiv!)");
                }
            }

            // 3. Bewegung: nächstes Quest-Ziel oder zufälliger Schritt Richtung Food
            GridPos goal = nextGoalFor(a);
            if (goal != null) {
                List<GridPos> path = movement.findPath(map, a.getPos(), goal);
                if (path.size() >= 2) {
                    a.setPos(path.get(1));
                    a.addEnergy(-MOVE_COST);
                }
            }

            // 4. Quests prüfen & Belohnungen geben
            for (GridQuest q : quests) {
                if (!q.isCompleted() && q.check(a, map, tick)) {
                    q.applyReward(a);
                    events.add("QUEST ABGESCHLOSSEN: " + q.getTitle()
                        + " -> +" + q.getId() + " XP/Bewusstsein für " + a.getName());
                }
            }

            // 5. Hunger-Tod
            if (a.getEnergy() <= 0) {
                a.setHealth(0);
                events.add(a.getName() + " ist verhungert.");
            }
        }

        // 6. Nahrung respawnt (nachwachsende Allmende)
        if (tick % FOOD_RESPAWN_TICKS == 0 && map.count(CellType.FOOD) < 3) {
            List<GridPos> empties = map.findAll(CellType.EMPTY);
            if (!empties.isEmpty()) {
                GridPos p = empties.get(rnd.nextInt(empties.size()));
                map.set(p, CellType.FOOD);
                events.add("Nahrung wächst nach bei " + p);
            }
        }

        // 7. Ende: nur noch eine Fraktion lebendig oder alle tot
        long teams = agents.stream().filter(GridAgent::isAlive).map(GridAgent::getTeam).distinct().count();
        long alive = agents.stream().filter(GridAgent::isAlive).count();
        if (alive == 0 || (teams <= 1 && agents.size() > 1 && tick > 10)) gameOver = true;

        return events;
    }

    private GridPos nextGoalFor(GridAgent a) {
        // Quest-Ziele zuerst
        for (GridQuest q : quests) {
            if (!q.isCompleted() && q.getTarget() != null && map.isPassable(q.getTarget()))
                return q.getTarget();
        }
        // sonst nächste Nahrung
        GridPos best = null; int bestD = Integer.MAX_VALUE;
        for (GridPos f : map.findAll(CellType.FOOD)) {
            int d = a.getPos().distanceTo(f);
            if (d < bestD) { bestD = d; best = f; }
        }
        if (best != null) return best;
        // sonst Leerfeld in der Nähe
        List<GridPos> ns = map.passableNeighbors(a.getPos());
        return ns.isEmpty() ? null : ns.get(a.random().nextInt(ns.size()));
    }

    // ========== RENDERING (Textmodus) ==========

    public String render() {
        StringBuilder sb = new StringBuilder();
        for (int y = 0; y < map.getHeight(); y++) {
            for (int x = 0; x < map.getWidth(); x++) {
                GridPos p = new GridPos(x, y);
                GridAgent here = agentAt(p);
                if (here != null) sb.append(teamChar(here.getTeam()));
                else sb.append(map.get(p).ascii());
            }
            sb.append('\n');
        }
        sb.append("Tick ").append(tick).append(gameOver ? " | GAME OVER" : "").append('\n');
        for (GridAgent a : agents) sb.append("  ").append(a).append('\n');
        for (GridQuest q : quests) sb.append("  ").append(q).append('\n');
        return sb.toString();
    }

    public GridAgent agentAt(GridPos p) {
        for (GridAgent a : agents) if (a.isAlive() && a.getPos().equals(p)) return a;
        return null;
    }

    private static char teamChar(int team) {
        return (char) ('A' + (team % 26));
    }

    // ========== GETTER ==========
    public GridMap getMap()            { return map; }
    public List<GridAgent> getAgents() { return agents; }
    public List<GridQuest> getQuests() { return quests; }
    public long getTick()              { return tick; }
    public boolean isGameOver()        { return gameOver; }

    /** Sieger nach Score unter den Lebenden (null wenn unentschieden/keine). */
    public GridAgent winner() {
        GridAgent best = null;
        for (GridAgent a : agents)
            if (a.isAlive() && (best == null || a.getScore() > best.getScore())) best = a;
        return best;
    }
}
