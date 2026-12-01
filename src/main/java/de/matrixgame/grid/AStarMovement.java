package de.matrixgame.grid;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * A* mit Manhattan-Heuristik und gewichteten Zellkosten (CellType.moveCost()).
 * Wald kostet mehr als leerer Boden – taktische Tiefe für Kämpfe/Quests.
 */
public class AStarMovement implements MovementModel {

    @Override
    public List<GridPos> findPath(GridMap map, GridPos start, GridPos goal) {
        List<GridPos> empty = new ArrayList<>();
        if (!map.inBounds(start) || !map.inBounds(goal)) return empty;
        if (!map.isPassable(start) || !map.isPassable(goal)) return empty;

        Map<GridPos, Double> gScore = new HashMap<>();
        Map<GridPos, GridPos> cameFrom = new HashMap<>();
        PriorityQueue<GridPos> open = new PriorityQueue<>(
            Comparator.comparingDouble(p -> gScore.getOrDefault(p, Double.POSITIVE_INFINITY)
                                         + p.distanceTo(goal)));
        gScore.put(start, 0.0);
        open.add(start);

        while (!open.isEmpty()) {
            GridPos cur = open.poll();
            if (cur.equals(goal)) return BfsMovement.reconstruct(cameFrom, goal);
            double curG = gScore.get(cur);
            for (GridPos n : cur.neighbors4(map)) {
                CellType t = map.get(n);
                if (!t.passable()) continue;
                double step = Math.max(1, t.moveCost());
                double ng = curG + step;
                if (ng < gScore.getOrDefault(n, Double.POSITIVE_INFINITY)) {
                    gScore.put(n, ng);
                    cameFrom.put(n, cur);
                    open.add(n);
                }
            }
        }
        return empty;
    }
}
