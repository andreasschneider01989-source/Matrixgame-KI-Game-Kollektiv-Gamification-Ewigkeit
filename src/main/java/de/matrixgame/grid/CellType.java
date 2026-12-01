package de.matrixgame.grid;

/**
 * Zelltypen für das 2D-Spielraster (Matrixgame-Basis).
 * Jeder Typ hat Kosten/Bewertungen, die von MovementModel und QuestSystem genutzt werden.
 */
public enum CellType {
    EMPTY(0, true, false),          // leerer, begehbarer Boden
    WALL(-1, false, false),         // unüberwindbare Mauer
    FOREST(2, true, false),         // Wald: teuer zu begehen (Didaktik: Regenwald)
    WATER(-1, false, false),        // Wasser: nicht begehbar ohne Brücke
    BRIDGE(1, true, false),         // Brücke: begehbar über Wasser
    FOOD(1, true, true),            // Nahrung / Ressource (Allmende-Prinzip)
    SPAWN(0, true, false);          // Startpunkt

    private final int moveCost;     // -1 = unpassierbar
    private final boolean passable;
    private final boolean resource;

    CellType(int moveCost, boolean passable, boolean resource) {
        this.moveCost = moveCost;
        this.passable = passable;
        this.resource = resource;
    }

    public int moveCost()       { return moveCost; }
    public boolean passable()   { return passable; }
    public boolean isResource() { return resource; }

    /** ASCII-Darstellung für Textmodus / Editoren / Export. */
    public char ascii() {
        switch (this) {
            case WALL:   return '#';
            case FOREST: return 'T';
            case WATER:  return '~';
            case BRIDGE: return '=';
            case FOOD:   return '*';
            case SPAWN:  return 'S';
            default:     return '.';
        }
    }

    public static CellType fromAscii(char c) {
        for (CellType t : values()) if (t.ascii() == c) return t;
        return EMPTY;
    }
}
