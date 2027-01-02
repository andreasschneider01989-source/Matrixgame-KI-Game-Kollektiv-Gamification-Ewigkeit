package matrixgame.infinitycanvas;

/** Selectable world variables that can be mapped to 2D screen axes or depth. */
public enum CanvasField {
    X("Position X"), Y("Position Y"), Z("Position Z / Tiefe"),
    VX("Geschwindigkeit X"), VY("Geschwindigkeit Y"), VZ("Geschwindigkeit Z"),
    RADIUS("Radius"), MASS("Masse"), ENERGY("Energie"), AGE_DAYS("Alter (Tage)"), GENERATION("Generation");
    public final String label;
    CanvasField(String label) { this.label = label; }
    @Override public String toString() { return label; }
}