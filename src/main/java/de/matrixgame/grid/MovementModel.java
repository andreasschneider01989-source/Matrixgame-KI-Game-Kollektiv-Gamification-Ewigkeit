package de.matrixgame.grid;

import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * Bewegung/Pfadfindung auf dem Grid.
 * - BFS: kürzeste Schrittfolge (alle Kosten 1)
 * - A*: gewichtete Kosten über CellType.moveCost()
 * Einheitlich über Interface MovementModel, damit neue Algorithmen
 * (z.B. Dijkstra mit Einheiten-Dynamik, Schwarm-PFADE) später andockbar sind.
 */
public interface MovementModel {

    /** Pfad von start nach ziel inkl. Endpunkte; leere Liste wenn unerreichbar. */
    java.util.List<GridPos> findPath(GridMap map, GridPos start, GridPos goal);

    /** Bequemlichkeit: BFS als Standardimplementierung. */
    static MovementModel bfs() { return new BfsMovement(); }

    /** Bequemlichkeit: gewichteter A*. */
    static MovementModel astar() { return new AStarMovement(); }
}
