package de.matrixgame.grid;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Quest-Definition auf dem 2D-Grid.
 * Erfüllt, wenn der Agent das Ziel erreicht (reach) bzw. die Bedingung prüfbar ist.
 * Belohnung: XP, Score und Bewusstseins-Evolution (gamifiziertes Lernen).
 */
public class GridQuest {

    public enum Kind { REACH_CELL, COLLECT_FOOD, CROSS_BRIDGE, SURVIVE_TICKS, MEET_ALLY }

    private final String id;
    private final String title;
    private final String description;
    private final Kind kind;
    private final int rewardXp;
    private final double rewardScore;
    private final double rewardConsciousness;
    private final GridPos target;   // für REACH_CELL / CROSS_BRIDGE
    private final int amount;       // für COLLECT_FOOD
    private final int ticks;        // für SURVIVE_TICKS

    private boolean completed = false;
    private int progress = 0;
    private long startedAtTick = -1;

    public GridQuest(String id, String title, String description, Kind kind,
                     int rewardXp, double rewardScore, double rewardConsciousness,
                     GridPos target, int amount, int ticks) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.kind = kind;
        this.rewardXp = rewardXp;
        this.rewardScore = rewardScore;
        this.rewardConsciousness = rewardConsciousness;
        this.target = target;
        this.amount = amount;
        this.ticks = ticks;
    }

    // ========== FABRIKEN (Standard-Quests des Basisspiels) ==========

    public static GridQuest reachSpawnToFood(GridMap map, Random rnd) {
        List<GridPos> foods = map.findAll(CellType.FOOD);
        GridPos t = foods.isEmpty() ? new GridPos(1, 1) : foods.get(rnd.nextInt(foods.size()));
        return new GridQuest("Q_FOOD", "Nahrung finden",
            "Erreiche das Feld '*' bei " + t, Kind.REACH_CELL, 200, 10, 5, t, 1, 0);
    }

    public static GridQuest collect(int n) {
        return new GridQuest("Q_COLLECT", "Sammler der Allmende",
            "Sammle " + n + " Nahrungsfelder ein", Kind.COLLECT_FOOD, 300, 20, 8, null, n, 0);
    }

    public static GridQuest crossBridge(GridMap map, Random rnd) {
        List<GridPos> bridges = map.findAll(CellType.BRIDGE);
        if (bridges.isEmpty()) return null;
        GridPos t = bridges.get(rnd.nextInt(bridges.size()));
        return new GridQuest("Q_BRIDGE", "Über den See",
            "Überquere die Brücke bei " + t, Kind.CROSS_BRIDGE, 250, 15, 6, t, 1, 0);
    }

    public static GridQuest survive(int ticks) {
        return new GridQuest("Q_SURVIVE", "Überleben",
            "Überlebe " + ticks + " Ticks", Kind.SURVIVE_TICKS, 150, 8, 4, null, 0, ticks);
    }

    // ========== PRÜFUNG ==========

    /** Called by GridGameSim nach jedem Schritt/Ereignis. */
    public boolean check(GridAgent agent, GridMap map, long currentTick) {
        if (completed) return true;
        if (startedAtTick < 0) startedAtTick = currentTick;
        switch (kind) {
            case REACH_CELL:
            case CROSS_BRIDGE:
                if (target != null && agent.getPos().equals(target)) completed = true;
                break;
            case COLLECT_FOOD:
                progress = Math.min(progress, amount); // progress wird extern via addProgress erhöht
                if (progress >= amount) completed = true;
                break;
            case SURVIVE_TICKS:
                progress = (int) Math.min(ticks, currentTick - startedAtTick);
                if (agent.isAlive() && progress >= ticks) completed = true;
                break;
            case MEET_ALLY:
                break; //platzhalter: spaeter ueber Sim-Callback
        }
        return completed;
    }

    public void addProgress(int p) { progress += p; }

    /** Wendet die Belohnung auf den Agenten an (Gamification-Kopplung). */
    public void applyReward(GridAgent agent) {
        agent.addExperience(rewardXp);
        agent.addScore(rewardScore);
        agent.evolveConsciousness(rewardConsciousness);
    }

    // ========== GETTER ==========
    public String getId()          { return id; }
    public String getTitle()       { return title; }
    public String getDescription() { return description; }
    public Kind getKind()          { return kind; }
    public boolean isCompleted()   { return completed; }
    public int getProgress()       { return progress; }
    public GridPos getTarget()     { return target; }

    @Override
    public String toString() {
        return "[" + (completed ? "x" : " ") + "] " + title + " – " + description;
    }
}
