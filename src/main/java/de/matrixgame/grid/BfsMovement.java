package de.matrixgame.grid;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Breitensuche – kürzester Pfad in Schritten (ignoriert Zellkosten). */
public class BfsMovement implements MovementModel {

    @Override
    public List<GridPos> findPath(GridMap map, GridPos start, GridPos goal) {
        List<GridPos> empty = new ArrayList<>();
        if (!map.inBounds(start) || !map.inBounds(goal)) return empty;
        if (!map.isPassable(goal) || !map.isPassable(start)) return empty;
        if (start.equals(goal)) { List<GridPos> one = new ArrayList<>(); one.add(start); return one; }

        Map<GridPos, GridPos> cameFrom = new HashMap<>();
        ArrayDeque<GridPos> frontier = new ArrayDeque<>();
        frontier.add(start);
        cameFrom.put(start, null);

        while (!frontier.isEmpty()) {
            GridPos cur = frontier.poll();
            for (GridPos next : map.passableNeighbors(cur)) {
                if (cameFrom.containsKey(next)) continue;
                cameFrom.put(next, cur);
                if (next.equals(goal)) return reconstruct(cameFrom, goal);
                frontier.add(next);
            }
        }
        return empty;
    }

    static List<GridPos> reconstruct(Map<GridPos, GridPos> cameFrom, GridPos goal) {
        List<GridPos> path = new ArrayList<>();
        GridPos c = goal;
        while (c != null) { path.add(0, c); c = cameFrom.get(c); }
        return path;
    }
}
