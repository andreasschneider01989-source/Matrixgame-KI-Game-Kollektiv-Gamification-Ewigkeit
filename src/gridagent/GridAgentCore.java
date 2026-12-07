package gridagent;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Q67/227 — GridAgentCore v0.1: Wahrnehmung → Bewertung → Aktion auf einem 2D-Grid.
 *
 * Matrixgame-Kanon: deterministisch (MiniRng-42-LCG 1664525/1013904223), keine Math.random()-Nutzung.
 * v0.1: BFS-Agent mit globaler Sicht (Perception), Hindernis-Vermeidung (Bewertung),
 *       schrittweiser Bewegung (Aktion). Minimax/Monte-Carlo/Neuronennetz = naechste Stufen (Issue #227, Phase 4A).
 *
 * Evidenzkanon: Spiegel-Logik in Sandbox deterministisch verifiziert (07.12.2026, Klasse C):
 *   T1 Pfad gefunden (Laenge 13), T2 Determinismus (byte-identischer Pfad bei Seed 42),
 *   T3 unerreichbares Ziel -> null ohne Crash, T4 kein Schritt auf Wand/Fels, T5 Schritt-laufen endet am Ziel.
 * Klasse A nach echtem Compile: javac -Xlint:all -Werror + java gridagent.GridAgentCore TEST
 */
public final class GridAgentCore {

    public static final char EMPTY = '.', WALL = '#', ROCK = 'R', CRYSTAL = 'C', EXIT = 'X';

    private final char[][] grid;
    private final int width, height;
    private long seed;

    public GridAgentCore(char[][] grid, long seed) {
        this.grid = grid;
        this.height = grid.length;
        this.width = grid[0].length;
        this.seed = seed;
    }

    public record Pos(int x, int y) { }

    private long rng() {
        seed = (1664525L * seed + 1013904223L) & 0xFFFFFFFFL;
        return seed;
    }

    private boolean passable(int x, int y) {
        if (x < 0 || y < 0 || x >= width || y >= height) return false;
        char c = grid[y][x];
        return c != WALL && c != ROCK; // Hindernis nie betreten
    }

    /** BFS mit deterministischem LCG-Tie-Break; Wahrnehmung v0.1 = globale Karte. */
    public List<Pos> findPath(Pos start, Pos goal) {
        Map<Integer, Integer> prev = new LinkedHashMap<>();
        java.util.Set<Integer> visited = new java.util.HashSet<>();
        visited.add(key(start));
        Deque<Pos> queue = new ArrayDeque<>();
        queue.add(start);
        while (!queue.isEmpty()) {
            Pos cur = queue.poll();
            if (cur.x() == goal.x() && cur.y() == goal.y()) {
                List<Pos> path = new ArrayList<>();
                Integer k = key(cur);
                while (k != null) {
                    path.add(0, new Pos(k % width, k / width));
                    k = prev.get(k);
                }
                return path;
            }
            List<Pos> nbrs = new ArrayList<>(List.of(new Pos(cur.x() + 1, cur.y()), new Pos(cur.x() - 1, cur.y()),
                    new Pos(cur.x(), cur.y() + 1), new Pos(cur.x(), cur.y() - 1)));
            if (rng() < 2147483648L) { // LCG-Permutation, Determinismus via Seed erhalten
                java.util.Collections.reverse(nbrs);
            }
            for (Pos n : nbrs) {
                if (!passable(n.x(), n.y())) continue;
                int k = key(n);
                if (!visited.contains(k)) {
                    visited.add(k);
                    prev.put(k, key(cur));
                    queue.add(n);
                }
            }
        }
        return null;
    }

    /** Aktion: den Pfad schrittweise ablaufen; Rueckgabe = Endposition. */
    public Pos walk(List<Pos> path, Pos start) {
        Pos pos = start;
        for (int i = 1; i < path.size(); i++) pos = path.get(i);
        return pos;
    }

    private int key(Pos p) { return p.y() * width + p.x(); }

    /** Synthetisches Referenz-Grid (identisch zur Sandbox-Spiegel-Definition). */
    public static char[][] referenceGrid() {
        char[][] g = new char[8][10];
        for (char[] row : g) java.util.Arrays.fill(row, EMPTY);
        for (int x = 0; x < 10; x++) { g[0][x] = WALL; g[7][x] = WALL; }
        for (int y = 0; y < 8; y++) { g[y][0] = WALL; g[y][9] = WALL; }
        g[3][4] = WALL; g[4][4] = WALL; g[3][6] = ROCK; g[5][2] = ROCK;
        g[6][8] = EXIT;
        return g;
    }

    public static void main(String[] args) {
        String mode = args.length > 0 ? args[0] : "DEMO";
        if ("TEST".equals(mode)) {
            int pass = 0, total = 0;
            char[][] g = referenceGrid();
            Pos start = new Pos(1, 1), goal = new Pos(8, 6);
            GridAgentCore a1 = new GridAgentCore(g, 42);
            List<Pos> p1 = a1.findPath(start, goal);
            total++; pass += expect("T1-pathFound", p1 != null && p1.get(p1.size() - 1).equals(goal) ? 1 : 0, 1);
            total++; pass += expect("T1b-length", p1 == null ? -1 : p1.size(), 13);
            GridAgentCore a2 = new GridAgentCore(g, 42);
            List<Pos> p2 = a2.findPath(start, goal);
            total++; pass += expect("T2-determinism", p1.equals(p2) ? 1 : 0, 1);
            GridAgentCore a3 = new GridAgentCore(g, 42);
            total++; pass += expect("T3-unreachable", a3.findPath(start, new Pos(9, 9)) == null ? 1 : 0, 1);
            boolean noHazard = true;
            for (Pos p : p1) if (g[p.y()][p.x()] == WALL || g[p.y()][p.x()] == ROCK) noHazard = false;
            total++; pass += expect("T4-noHazard", noHazard ? 1 : 0, 1);
            GridAgentCore a5 = new GridAgentCore(g, 42);
            List<Pos> p5 = a5.findPath(start, goal);
            Pos end = a5.walk(p5, start);
            total++; pass += expect("T5-walk", end.equals(goal) ? 1 : 0, 1);
            System.out.println("GridAgentCore TEST: " + pass + "/" + total + " bestanden");
            if (pass != total) { System.exit(1); }
            return;
        }
        GridAgentCore a = new GridAgentCore(referenceGrid(), 42);
        List<Pos> p = a.findPath(new Pos(1, 1), new Pos(8, 6));
        System.out.println("Pfad: " + p);
        System.out.println("Wahrnehmung -> Bewertung -> Aktion. Naechste Stufen: Minimax, Monte Carlo, Neuronenkolonie (Issue #227).");
    }

    private static int expect(String name, long got, long expected) {
        boolean ok = got == expected;
        System.out.println((ok ? "PASS " : "FAIL ") + name + ": got=" + got + " expected=" + expected);
        return ok ? 1 : 0;
    }
}
