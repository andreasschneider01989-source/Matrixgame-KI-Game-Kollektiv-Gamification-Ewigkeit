package biodefense;

/** Rechteckiges Simulationsgitter: Pathogene treten links ein, Ziel ist der rechte Rand. */
public final class Grid {
    public final int width;
    public final int height;

    public Grid(int width, int height) {
        if (width < 1 || height < 1) {
            throw new IllegalArgumentException("grid dimensions must be >= 1");
        }
        this.width = width;
        this.height = height;
    }
}
