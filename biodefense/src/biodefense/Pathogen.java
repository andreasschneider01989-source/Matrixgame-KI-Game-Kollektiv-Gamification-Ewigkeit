package biodefense;

/** Modell-Erreger (fiktive Simulationstypen, keine realen Optimierungsziele). */
public final class Pathogen {
    public final int id;
    public final String kind;
    public int hp;
    public final int speed; // Ticks pro Schritt
    public int x;
    public final int y;
    private int tickCounter;

    public Pathogen(int id, String kind, int hp, int speed, int x, int y) {
        if (hp < 1 || speed < 1) {
            throw new IllegalArgumentException("hp and speed must be >= 1");
        }
        this.id = id;
        this.kind = kind;
        this.hp = hp;
        this.speed = speed;
        this.x = x;
        this.y = y;
    }

    public void moveStep() {
        tickCounter++;
        if (tickCounter % speed == 0) {
            x++;
        }
    }

    public boolean reachedExit(int gridWidth) {
        return x >= gridWidth - 1;
    }
}
