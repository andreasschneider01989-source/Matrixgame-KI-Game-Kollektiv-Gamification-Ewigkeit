package matrixgame.boulderdash;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Portable, versioned level definition. Rows use:
 * # wall, . empty, d dirt, R rock, G gem, P player, E exit.
 *
 * The format deliberately contains no rendering or Swing state.
 */
public final class LevelDefinition {
    public static final int CURRENT_SCHEMA_VERSION = 1;
    private static final Pattern FIELD = Pattern.compile("\"([A-Za-z][A-Za-z0-9]*)\"\\s*:\\s*(-?\\d+|true|false|\"(?:\\\\.|[^\"\\\\])*\"|\\[[^\\]]*\\])");
    private final int schemaVersion;
    private final int width;
    private final int height;
    private final long seed;
    private final int requiredGems;
    private final List<String> rows;

    public LevelDefinition(int schemaVersion, int width, int height, long seed,
                           int requiredGems, List<String> rows) {
        this.schemaVersion = schemaVersion;
        this.width = width;
        this.height = height;
        this.seed = seed;
        this.requiredGems = requiredGems;
        this.rows = List.copyOf(Objects.requireNonNull(rows, "rows"));
        validate();
    }

    public int schemaVersion() { return schemaVersion; }
    public int width() { return width; }
    public int height() { return height; }
    public long seed() { return seed; }
    public int requiredGems() { return requiredGems; }
    public List<String> rows() { return rows; }

    public void validate() {
        if (schemaVersion != CURRENT_SCHEMA_VERSION)
            throw new IllegalArgumentException("Unbekannte Level-Schema-Version: " + schemaVersion);
        if (width < 8 || height < 8 || rows.size() != height)
            throw new IllegalArgumentException("Level-Abmessungen oder Zeilenanzahl sind ungültig.");
        int players = 0, exits = 0, gems = 0;
        int playerX = -1, playerY = -1, exitX = -1, exitY = -1;
        for (int y = 0; y < height; y++) {
            String row = rows.get(y);
            if (row == null || row.length() != width)
                throw new IllegalArgumentException("Zeile " + y + " hat nicht die Breite " + width + ".");
            for (int x = 0; x < width; x++) {
                char c = row.charAt(x);
                if ("#.dRGPE".indexOf(c) < 0)
                    throw new IllegalArgumentException("Unbekanntes Level-Zeichen: " + c);
                if ((x == 0 || y == 0 || x == width - 1 || y == height - 1) && c != '#')
                    throw new IllegalArgumentException("Der Spielfeldrand muss geschlossen sein (#).");
                if (c == 'P') { players++; playerX = x; playerY = y; }
                if (c == 'E') { exits++; exitX = x; exitY = y; }
                if (c == 'G') gems++;
            }
        }
        if (players != 1 || exits != 1)
            throw new IllegalArgumentException("Ein Level benötigt genau einen Spielerstart (P) und einen Ausgang (E).");
        if (requiredGems < 0 || requiredGems > gems)
            throw new IllegalArgumentException("Das Edelsteinziel ist größer als die vorhandene Anzahl.");
        boolean[][] reachable = floodFill(playerX, playerY);
        if (!reachable[exitY][exitX])
            throw new IllegalArgumentException("Der Ausgang ist vom Spielerstart aus nicht erreichbar.");
        int reachableGems = 0;
        for (int y = 0; y < height; y++)
            for (int x = 0; x < width; x++)
                if (rows.get(y).charAt(x) == 'G' && reachable[y][x]) reachableGems++;
        if (reachableGems < requiredGems)
            throw new IllegalArgumentException("Nicht genügend Edelsteine sind vom Start aus erreichbar.");
    }

    private boolean[][] floodFill(int sx, int sy) {
        boolean[][] seen = new boolean[height][width];
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        queue.add(new int[]{sx, sy}); seen[sy][sx] = true;
        int[][] directions = {{1,0},{-1,0},{0,1},{0,-1}};
        while (!queue.isEmpty()) {
            int[] p = queue.removeFirst();
            for (int[] d : directions) {
                int x = p[0] + d[0], y = p[1] + d[1];
                if (x < 0 || y < 0 || x >= width || y >= height || seen[y][x]) continue;
                char tile = rows.get(y).charAt(x);
                if (tile == '#' || tile == 'R') continue;
                seen[y][x] = true; queue.addLast(new int[]{x,y});
            }
        }
        return seen;
    }

    public String toJson() {
        StringBuilder out = new StringBuilder();
        out.append("{\n  \"schemaVersion\": ").append(schemaVersion)
           .append(",\n  \"width\": ").append(width)
           .append(",\n  \"height\": ").append(height)
           .append(",\n  \"seed\": ").append(seed)
           .append(",\n  \"requiredGems\": ").append(requiredGems)
           .append(",\n  \"rows\": [");
        for (int i = 0; i < rows.size(); i++) {
            out.append(i == 0 ? "\n    " : ",\n    ")
               .append('"').append(rows.get(i)).append('"');
        }
        return out.append("\n  ]\n}\n").toString();
    }

    public static LevelDefinition fromJson(String json) {
        Objects.requireNonNull(json, "json");
        Map<String, String> fields = new LinkedHashMap<>();
        Matcher matcher = FIELD.matcher(json);
        while (matcher.find()) {
            String key = matcher.group(1);
            if (fields.putIfAbsent(key, matcher.group(2)) != null)
                throw new IllegalArgumentException("Doppeltes JSON-Feld: " + key);
        }
        Set<String> expected = Set.of("schemaVersion", "width", "height", "seed", "requiredGems", "rows");
        if (!fields.keySet().equals(expected))
            throw new IllegalArgumentException("JSON muss genau diese Felder enthalten: " + expected);
        int version = Integer.parseInt(fields.get("schemaVersion"));
        int width = Integer.parseInt(fields.get("width"));
        int height = Integer.parseInt(fields.get("height"));
        long seed = Long.parseLong(fields.get("seed"));
        int required = Integer.parseInt(fields.get("requiredGems"));
        String rawRows = fields.get("rows");
        if (!rawRows.startsWith("[") || !rawRows.endsWith("]"))
            throw new IllegalArgumentException("rows muss ein JSON-Array sein.");
        List<String> rows = new ArrayList<>();
        Matcher strings = Pattern.compile("\"((?:\\\\.|[^\"\\\\])*)\"").matcher(rawRows.substring(1, rawRows.length()-1));
        while (strings.find()) rows.add(strings.group(1));
        String residue = strings.replaceAll("").replace(",", "").trim();
        if (!residue.isEmpty()) throw new IllegalArgumentException("Ungültiges rows-Array.");
        return new LevelDefinition(version, width, height, seed, required, rows);
    }
}
