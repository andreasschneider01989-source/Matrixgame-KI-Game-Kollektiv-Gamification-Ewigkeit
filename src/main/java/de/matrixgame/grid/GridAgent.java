package de.matrixgame.grid;

import java.util.Random;

/**
 * Grid-Agent: eine Figur auf dem Raster mit Leben, Energie und Verhalten.
 * Bewusstseinslevel (Hawkins-Skala 0-1000) steuert die Strategie –
 * hohe Level bevorzugen Kooperation/Teilen, niedrige gieriges Greifen.
 */
public class GridAgent {

    private static long nextId = 1;

    private final long id;
    private String name;
    private int team;
    private GridPos pos;
    private double health = 100;
    private double maxHealth = 100;
    private double energy = 50;
    private double consciousnessLevel; // 0..1000
    private int level = 1;
    private double experience;
    private double score;               // gesammelte Punkte (Food, Quests)
    private boolean alive = true;
    private final Random rnd;

    public GridAgent(GridPos pos, int team, long seed) {
        this.id = nextId++;
        this.name = "Agent-" + id;
        this.pos = pos;
        this.team = team;
        this.consciousnessLevel = 200 + new Random(seed ^ id).nextInt(600);
        this.rnd = new Random(seed * 31 + id);
    }

    // ========== GETTER/SETTER ==========
    public long getId()                { return id; }
    public String getName()            { return name; }
    public void setName(String n)      { this.name = n; }
    public int getTeam()               { return team; }
    public GridPos getPos()            { return pos; }
    public void setPos(GridPos p)      { this.pos = p; }
    public double getHealth()          { return health; }
    public void setHealth(double h)    { this.health = Math.max(0, Math.min(maxHealth, h)); if (health <= 0) alive = false; }
    public double getMaxHealth()       { return maxHealth; }
    public double getEnergy()          { return energy; }
    public void addEnergy(double e)    { this.energy = Math.max(0, energy + e); }
    public double getConsciousnessLevel() { return consciousnessLevel; }
    public void evolveConsciousness(double d) {
        consciousnessLevel = Math.max(0, Math.min(1000, consciousnessLevel + d));
    }
    public int getLevel()              { return level; }
    public double getExperience()      { return experience; }
    public double getScore()           { return score; }
    public boolean isAlive()           { return alive; }
    public Random random()             { return rnd; }

    /** XP-Vergabe mit Levelkurve (1000 * level^1.5 wie im MatrixGame-Konzept). */
    public void addExperience(double xp) {
        experience += xp;
        while (experience >= xpForNext()) {
            experience -= xpForNext();
            level++;
        }
    }

    public double xpForNext() {
        return 1000.0 * Math.pow(level, 1.5);
    }

    public void addScore(double s) { score += s; }

    /** Kämpft gegen Nachbarn – cooperativer High-Consciousness-Agent verletzt weniger. */
    public void attack(GridAgent other) {
        double base = 5 + level;
        double restraint = consciousnessLevel / 1000.0; // erleuchtete Einheiten schlagen milder
        double dmg = base * (1.0 - 0.6 * restraint);
        other.setHealth(other.getHealth() - dmg);
        addExperience(dmg * 2);
    }

    @Override
    public String toString() {
        return name + " T" + team + " " + pos + " HP:" + (int) health +
               " Lvl:" + level + " C:" + (int) consciousnessLevel;
    }
}
