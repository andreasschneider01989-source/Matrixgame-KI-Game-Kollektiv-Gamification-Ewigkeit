package de.matrixgame.grid;

import java.util.ArrayList;
import java.util.List;

/**
 * Unveränderlicher Rasterpunkt (x, y) mit Nachbarschafts-Helfern.
 * Wertetyp – geeignet als Map-Key (equals/hashCode implementiert).
 */
public final class GridPos {
    public final int x;
    public final int y;

    public GridPos(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public GridPos neighbor(Direction d) {
        return new GridPos(x + d.dx, y + d.dy);
    }

    public List<GridPos> neighbors4(GridMap map) {
        List<GridPos> out = new ArrayList<>(4);
        for (Direction d : Direction.values()) {
            GridPos p = neighbor(d);
            if (map.inBounds(p)) out.add(p);
        }
        return out;
    }

    /** Manhattan-Distanz zu einem anderen Punkt. */
    public int distanceTo(GridPos o) {
        return Math.abs(x - o.x) + Math.abs(y - o.y);
    }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof GridPos)) return false;
        GridPos g = (GridPos) o;
        return g.x == x && g.y == y;
    }

    @Override public int hashCode() {
        return 31 * x + y;
    }

    @Override public String toString() {
        return "(" + x + "," + y + ")";
    }
}
