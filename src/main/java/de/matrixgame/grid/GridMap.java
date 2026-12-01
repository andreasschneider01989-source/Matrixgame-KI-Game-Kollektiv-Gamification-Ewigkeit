package de.matrixgame.grid;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 2D-Spielraster mit editierbaren Zellen.
 * Kernbaustein für Editoren, Simulation und Quests auf dem Grid.
 *
 * Design-Ziele:
 * - Reine Datenstruktur (kein UI), dadurch testbar und in Swing/Text/Web wiederverwendbar
 * - ASCII-Import/Export (.map Dateien) für Open-Source-Kollaboration
 * - deterministische Generatoren (Seed) für reproduzierbare Experimente
 */
public class GridMap {

    private final int width;
    private final int height;
    private final CellType[][] cells; // [y][x]

    public GridMap(int width, int height) {
        if (width <= 0 || height <= 0)
            throw new IllegalArgumentException("Gridmaße müssen > 0 sein: " + width + "x" + height);
        this.width = width;
        this.height = height;
        this.cells = new CellType[height][width];
        for (int y = 0; y < height; y++)
            for (int x = 0; x < width; x++)
                cells[y][x] = CellType.EMPTY;
    }

    // ========== ZUGRIFF ==========

    public int getWidth()  { return width; }
    public int getHeight() { return height; }

    public boolean inBounds(GridPos p) {
        return inBounds(p.x, p.y);
    }

    public boolean inBounds(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    public CellType get(GridPos p) {
        return get(p.x, p.y);
    }

    public CellType get(int x, int y) {
        if (!inBounds(x, y)) return CellType.WALL; // außerhalb = Mauer (sicher für Pfadfindung)
        return cells[y][x];
    }

    public void set(int x, int y, CellType type) {
        if (inBounds(x, y)) cells[y][x] = type;
    }

    public void set(GridPos p, CellType type) {
        set(p.x, p.y, type);
    }

    public boolean isPassable(GridPos p) {
        return get(p).passable();
    }

    /** Bewegt "Pac-Man"-artig: Ränder wrappen nicht, sind aber via inBounds prüfbar. */
    public List<GridPos> passableNeighbors(GridPos p) {
        List<GridPos> out = new ArrayList<>(4);
        for (GridPos n : p.neighbors4(this)) {
            if (isPassable(n)) out.add(n);
        }
        return out;
    }

    // ========== EDITOR-HILFSFUNKTIONEN ==========

    /** Rechteck füllen (Rahmen-Werkzeuge im Editor). */
    public void fillRect(int x0, int y0, int x1, int y1, CellType type) {
        for (int y = Math.min(y0, y1); y <= Math.max(y0, y1); y++)
            for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++)
                set(x, y, type);
    }

    /** Linie (Bresenham) – Linienwerkzeug im Editor (z.B. Mauern, Brücken). */
    public void line(int x0, int y0, int x1, int y1, CellType type) {
        int dx = Math.abs(x1 - x0), dy = -Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1, sy = y0 < y1 ? 1 : -1;
        int err = dx + dy;
        while (true) {
            set(x0, y0, type);
            if (x0 == x1 && y0 == y1) break;
            int e2 = 2 * err;
            if (e2 >= dy) { err += dy; x0 += sx; }
            if (e2 <= dx) { err += dx; y0 += sy; }
        }
    }

    /** Alle Zellen eines Typs finden (z.B. alle FOOD-Felder für Quests). */
    public List<GridPos> findAll(CellType type) {
        List<GridPos> out = new ArrayList<>();
        for (int y = 0; y < height; y++)
            for (int x = 0; x < width; x++)
                if (cells[y][x] == type) out.add(new GridPos(x, y));
        return out;
    }

    public int count(CellType type) {
        return findAll(type).size();
    }

    // ========== GENERIERUNG (deterministisch per Seed) ==========

    /**
     * Erzeugt eine zusammenhängende Spielwelt:
     * Rand = WALL, innen leer, See mit Brücke, Waldinseln, Food, Spawn.
     */
    public static GridMap generate(int width, int height, long seed) {
        Random rnd = new Random(seed);
        GridMap m = new GridMap(width, height);

        // Rand
        m.line(0, 0, width - 1, 0, CellType.WALL);
        m.line(0, height - 1, width - 1, height - 1, CellType.WALL);
        m.line(0, 0, 0, height - 1, CellType.WALL);
        m.line(width - 1, 0, width - 1, height - 1, CellType.WALL);

        if (width < 8 || height < 8) { placeFoodAndSpawn(m, rnd); return m; }

        // See mit Brücke (nur wenn genug Platz)
        int lakeX = 2 + rnd.nextInt(Math.max(1, width / 3));
        int lakeY = 2 + rnd.nextInt(Math.max(1, height / 3));
        int lakeW = Math.min(3 + rnd.nextInt(3), width - lakeX - 3);
        int lakeH = Math.min(3 + rnd.nextInt(3), height - lakeY - 3);
        if (lakeW > 1 && lakeH > 1) {
            m.fillRect(lakeX, lakeY, lakeX + lakeW - 1, lakeY + lakeH - 1, CellType.WATER);
            int bridgeY = lakeY + lakeH / 2;
            m.line(lakeX - 1, bridgeY, lakeX + lakeW, bridgeY, CellType.BRIDGE);
        }

        // Waldinseln
        int forestClusters = 2 + rnd.nextInt(3);
        for (int i = 0; i < forestClusters; i++) {
            int fx = 2 + rnd.nextInt(width - 4);
            int fy = 2 + rnd.nextInt(height - 4);
            int r = 1 + rnd.nextInt(2);
            for (int y = fy - r; y <= fy + r; y++)
                for (int x = fx - r; x <= fx + r; x++)
                    if (m.inBounds(x, y) && m.get(x, y) == CellType.EMPTY && rnd.nextDouble() < 0.7)
                        m.set(x, y, CellType.FOREST);
        }

        placeFoodAndSpawn(m, rnd);
        return m;
    }

    private static void placeFoodAndSpawn(GridMap m, Random rnd) {
        // Spawn oben links im Innenbereich
        GridPos spawn = findFirstPassable(m, 1, 1);
        if (spawn != null) m.set(spawn, CellType.SPAWN);

        // Nahrung auf leeren Feldern verteilen
        int foodTarget = Math.max(3, (m.width * m.height) / 40);
        int placed = 0, guard = 0;
        while (placed < foodTarget && guard++ < 5000) {
            int x = 1 + rnd.nextInt(Math.max(1, m.width - 2));
            int y = 1 + rnd.nextInt(Math.max(1, m.height - 2));
            if (m.get(x, y) == CellType.EMPTY) { m.set(x, y, CellType.FOOD); placed++; }
        }
    }

    private static GridPos findFirstPassable(GridMap m, int fromX, int fromY) {
        for (int y = fromY; y < m.height - 1; y++)
            for (int x = fromX; x < m.width - 1; x++)
                if (m.get(x, y).passable() && m.get(x, y) != CellType.SPAWN) return new GridPos(x, y);
        return null;
    }

    // ========== ASCII-DATEIFORMAT (.map) ==========

    /** Speichert als ASCII-Datei: erste Zeile "width height", dann eine Zeile pro Reihe. */
    public void saveTo(Path path) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append(width).append(' ').append(height).append('\n');
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) sb.append(cells[y][x].ascii());
            sb.append('\n');
        }
        Files.write(path, sb.toString().getBytes(StandardCharsets.UTF_8));
    }

    /** Lädt aus einem .map-ASCII-Format (Editor- roundtrip-fähig). */
    public static GridMap loadFrom(Path path) throws IOException {
        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        String[] hdr = lines.get(0).trim().split("\\s+");
        int w = Integer.parseInt(hdr[0]), h = Integer.parseInt(hdr[1]);
        GridMap m = new GridMap(w, h);
        for (int y = 0; y < h && y + 1 < lines.size(); y++) {
            String row = lines.get(y + 1);
            for (int x = 0; x < w && x < row.length(); x++)
                m.set(x, y, CellType.fromAscii(row.charAt(x)));
        }
        return m;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) sb.append(cells[y][x].ascii());
            sb.append('\n');
        }
        return sb.toString();
    }
}
