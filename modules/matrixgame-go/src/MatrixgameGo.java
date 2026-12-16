import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Properties;
import java.util.Random;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.concurrent.TimeUnit;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JTextField;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * Matrixgame Go: configurable rectangular Go board, two-player GUI and bounded
 * Minimax/Alpha-Beta agent. Java 17+, standard library only.
 *
 * This is an educational Go variant using positional superko and simplified
 * area scoring (stones + exclusively bordered empty regions).
 */
public final class MatrixgameGo extends JFrame {
    private static final long serialVersionUID = 1L;
    public static final int EMPTY = 0, BLACK = 1, WHITE = 2;

    public enum Mode {
        HUMAN_BLACK("Mensch Schwarz gegen KI Weiß"),
        HUMAN_WHITE("Mensch Weiß gegen KI Schwarz"),
        HUMAN_VS_HUMAN("Zwei Menschen"),
        AI_VS_AI("KI gegen KI");
        private final String label;
        Mode(String label) { this.label = label; }
        @Override public String toString() { return label; }
    }

    public record Move(int row, int col, boolean pass) {
        public static Move passMove() { return new Move(-1, -1, true); }
        @Override public String toString() { return pass ? "Passen" : "(" + (row + 1) + "," + (col + 1) + ")"; }
    }

    public record MoveResult(boolean legal, String message, int captured) {}

    public record Score(int blackPoints, int whitePoints, double komi,
                        int blackStones, int whiteStones,
                        int blackTerritory, int whiteTerritory, int neutral) {
        public double blackTotal() { return blackPoints; }
        public double whiteTotal() { return whitePoints + komi; }
        public String winner() {
            return blackTotal() > whiteTotal() ? "Schwarz" :
                   blackTotal() < whiteTotal() ? "Weiß" : "Remis";
        }
        public double marginFor(int color) {
            double blackMinusWhite = blackTotal() - whiteTotal();
            return color == BLACK ? blackMinusWhite : -blackMinusWhite;
        }
    }

    /** Mutable game state. Copying includes positional-superko history. */
    public static final class Engine {
        public record OpeningStone(int color, int row, int col) {}
        private final int rows, cols;
        private final int[][] board;
        private final double komi;
        private int toMove = BLACK;
        private int consecutivePasses;
        private int moveCount;
        private int blackCaptures, whiteCaptures;
        private boolean finished;
        private final Set<String> seen = new HashSet<>();
        private final List<OpeningStone> openingStones = new ArrayList<>();

        public Engine(int rows, int cols, double komi) {
            if (rows < 2 || rows > 19 || cols < 2 || cols > 19)
                throw new IllegalArgumentException("Zeilen und Spalten müssen zwischen 2 und 19 liegen.");
            if (!Double.isFinite(komi) || komi < 0 || komi > 1000)
                throw new IllegalArgumentException("Komi muss zwischen 0 und 1000 liegen.");
            this.rows = rows; this.cols = cols; this.komi = komi;
            this.board = new int[rows][cols];
            seen.add(positionKey(board));
        }

        private Engine(Engine other) {
            rows = other.rows; cols = other.cols; komi = other.komi;
            board = other.copyBoard(); toMove = other.toMove;
            consecutivePasses = other.consecutivePasses; moveCount = other.moveCount;
            blackCaptures = other.blackCaptures; whiteCaptures = other.whiteCaptures;
            finished = other.finished; seen.addAll(other.seen); openingStones.addAll(other.openingStones);
        }

        public Engine copy() { return new Engine(this); }
        public int rows() { return rows; }
        public int cols() { return cols; }
        public int at(int r, int c) { return board[r][c]; }
        public int toMove() { return toMove; }
        public int consecutivePasses() { return consecutivePasses; }
        public int moveCount() { return moveCount; }
        public int stoneCount() { int count = 0; for (int[] row : board) for (int v : row) if (v != EMPTY) count++; return count; }
        public boolean isFinished() { return finished; }
        public double komi() { return komi; }
        public int capturesBy(int color) { return color == BLACK ? blackCaptures : whiteCaptures; }
        public List<OpeningStone> openingStones() { return List.copyOf(openingStones); }
        public int[][] snapshot() { return copyBoard(); }

        public List<Move> legalMoves() {
            List<Move> moves = new ArrayList<>();
            if (finished) return moves;
            for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++)
                if (isLegal(r, c)) moves.add(new Move(r, c, false));
            moves.add(Move.passMove());
            return moves;
        }

        public boolean isLegal(int r, int c) {
            return !finished && inside(r, c) && board[r][c] == EMPTY && preview(r, c).legal();
        }

        public MoveResult play(int r, int c) {
            if (finished) return new MoveResult(false, "Das Spiel ist bereits beendet.", 0);
            if (!inside(r, c)) return new MoveResult(false, "Feld liegt außerhalb des Brettes.", 0);
            if (board[r][c] != EMPTY) return new MoveResult(false, "Dieses Feld ist bereits besetzt.", 0);
            MoveResult check = preview(r, c);
            if (!check.legal()) return check;
            if (openingStones.size() < 2) openingStones.add(new OpeningStone(toMove, r, c));
            board[r][c] = toMove;
            int captured = removeDeadAdjacent(board, r, c, 3 - toMove);
            if (toMove == BLACK) blackCaptures += captured; else whiteCaptures += captured;
            consecutivePasses = 0;
            moveCount++;
            toMove = 3 - toMove;
            seen.add(positionKey(board));
            return new MoveResult(true, captured == 0 ? "Zug ausgeführt." : captured + " gegnerische Steine gefangen.", captured);
        }

        public MoveResult pass() {
            if (finished) return new MoveResult(false, "Das Spiel ist bereits beendet.", 0);
            consecutivePasses++;
            moveCount++;
            toMove = 3 - toMove;
            if (consecutivePasses >= 2) finished = true;
            return new MoveResult(true, finished ? "Zwei Pässe in Folge: Spiel beendet." : "Pass. Gegner ist am Zug.", 0);
        }

        private MoveResult preview(int r, int c) {
            int color = toMove, opponent = 3 - color;
            int[][] copy = copyBoard(); copy[r][c] = color;
            int captured = removeDeadAdjacent(copy, r, c, opponent);
            if (groupLiberties(copy, r, c).isEmpty())
                return new MoveResult(false, "Illegal: Selbstmordzug (eigene Gruppe hätte keine Freiheit).", 0);
            if (seen.contains(positionKey(copy)))
                return new MoveResult(false, "Illegal: Wiederholung einer bereits erreichten Brettposition (Superko).", 0);
            return new MoveResult(true, captured == 0 ? "Legal." : "Legal; würde " + captured + " Stein(e) fangen.", captured);
        }

        public Score score() {
            boolean[][] visited = new boolean[rows][cols];
            int blackStones = 0, whiteStones = 0, blackTerritory = 0, whiteTerritory = 0, neutral = 0;
            for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) {
                if (board[r][c] == BLACK) blackStones++;
                else if (board[r][c] == WHITE) whiteStones++;
                else if (!visited[r][c]) {
                    Region region = region(r, c, visited);
                    if (region.borderColors().size() == 1) {
                        if (region.borderColors().contains(BLACK)) blackTerritory += region.points();
                        else whiteTerritory += region.points();
                    } else neutral += region.points();
                }
            }
            return new Score(blackStones + blackTerritory, whiteStones + whiteTerritory, komi,
                    blackStones, whiteStones, blackTerritory, whiteTerritory, neutral);
        }

        private record Region(int points, Set<Integer> borderColors) {}
        private Region region(int sr, int sc, boolean[][] visited) {
            Deque<int[]> q = new ArrayDeque<>(); q.add(new int[]{sr, sc}); visited[sr][sc] = true;
            int points = 0; Set<Integer> borders = new HashSet<>();
            while (!q.isEmpty()) {
                int[] p = q.removeFirst(); points++;
                for (int[] n : neighbors(p[0], p[1])) {
                    int v = board[n[0]][n[1]];
                    if (v == EMPTY && !visited[n[0]][n[1]]) { visited[n[0]][n[1]] = true; q.addLast(n); }
                    else if (v != EMPTY) borders.add(v);
                }
            }
            return new Region(points, borders);
        }

        private int removeDeadAdjacent(int[][] b, int r, int c, int color) {
            int total = 0; boolean[][] checked = new boolean[rows][cols];
            for (int[] n : neighbors(r, c)) if (b[n[0]][n[1]] == color && !checked[n[0]][n[1]]) {
                List<int[]> g = group(n[0], n[1], b, checked);
                if (liberties(g, b).isEmpty()) {
                    for (int[] p : g) b[p[0]][p[1]] = EMPTY;
                    total += g.size();
                }
            }
            return total;
        }

        private Set<String> groupLiberties(int[][] b, int r, int c) {
            return liberties(group(r, c, b, new boolean[rows][cols]), b);
        }
        private List<int[]> group(int r, int c, int[][] b, boolean[][] visited) {
            int color = b[r][c]; List<int[]> out = new ArrayList<>();
            Deque<int[]> q = new ArrayDeque<>(); q.add(new int[]{r, c}); visited[r][c] = true;
            while (!q.isEmpty()) {
                int[] p = q.removeFirst(); out.add(p);
                for (int[] n : neighbors(p[0], p[1]))
                    if (!visited[n[0]][n[1]] && b[n[0]][n[1]] == color) { visited[n[0]][n[1]] = true; q.addLast(n); }
            }
            return out;
        }
        private Set<String> liberties(List<int[]> g, int[][] b) {
            Set<String> out = new HashSet<>();
            for (int[] p : g) for (int[] n : neighbors(p[0], p[1]))
                if (b[n[0]][n[1]] == EMPTY) out.add(n[0] + "," + n[1]);
            return out;
        }
        private List<int[]> neighbors(int r, int c) {
            List<int[]> a = new ArrayList<>(4);
            if (r > 0) a.add(new int[]{r - 1, c}); if (r + 1 < rows) a.add(new int[]{r + 1, c});
            if (c > 0) a.add(new int[]{r, c - 1}); if (c + 1 < cols) a.add(new int[]{r, c + 1});
            return a;
        }
        private boolean inside(int r, int c) { return r >= 0 && r < rows && c >= 0 && c < cols; }
        private int[][] copyBoard() { int[][] b = new int[rows][cols]; for (int i = 0; i < rows; i++) b[i] = board[i].clone(); return b; }
        private String positionKey(int[][] b) { StringBuilder s = new StringBuilder(rows * cols); for (int[] row : b) for (int v : row) s.append(v); return s.toString(); }

        public static Set<String> libertiesFor(int[][] b, int r, int c) {
            int rows = b.length, cols = b[0].length;
            if (b[r][c] == EMPTY) return Set.of();
            Set<String> visited = new HashSet<>(), liberties = new HashSet<>();
            Deque<int[]> q = new ArrayDeque<>(); q.add(new int[]{r, c}); visited.add(r + "," + c); int color = b[r][c];
            while (!q.isEmpty()) {
                int[] p = q.removeFirst(); int[][] ns = {{p[0]-1,p[1]},{p[0]+1,p[1]},{p[0],p[1]-1},{p[0],p[1]+1}};
                for (int[] n : ns) if (n[0] >= 0 && n[0] < rows && n[1] >= 0 && n[1] < cols) {
                    String key = n[0] + "," + n[1];
                    if (b[n[0]][n[1]] == EMPTY) liberties.add(key);
                    else if (b[n[0]][n[1]] == color && visited.add(key)) q.add(n);
                }
            }
            return liberties;
        }
    }

    /** Named, persistable coefficients of the educational evaluation function. */
    public record EvaluationWeights(double area, double liberties, double captures,
                                    double centrality, double connectivity,
                                    double atariRisk, double isolationRisk,
                                    double openingCenter, double diagonalSpacing,
                                    boolean centralOpeningPolicy, boolean diagonalSpacingPolicy) {
        public EvaluationWeights {
            double[] values = {area, liberties, captures, centrality, connectivity, atariRisk, isolationRisk,
                    openingCenter, diagonalSpacing};
            for (double value : values)
                if (!Double.isFinite(value) || value < 0.0 || value > 10_000.0)
                    throw new IllegalArgumentException("Gewichte müssen endlich und zwischen 0 und 10000 liegen.");
        }
        public static EvaluationWeights defaults() {
            return new EvaluationWeights(100.0, 2.5, 1.5, 1.25, 0.45, 2.8, 1.0, 35.0, 45.0, true, true);
        }
        public EvaluationWeights randomized(long seed) {
            Random random = new Random(seed);
            // Keep area dominant while exploring the tactical/positional coefficients more broadly.
            return new EvaluationWeights(
                    area * (0.90 + random.nextDouble() * 0.20),
                    liberties * (0.25 + random.nextDouble() * 1.75),
                    captures * (0.25 + random.nextDouble() * 1.75),
                    centrality * (0.25 + random.nextDouble() * 1.75),
                    connectivity * (0.25 + random.nextDouble() * 1.75),
                    atariRisk * (0.25 + random.nextDouble() * 1.75),
                    isolationRisk * (0.25 + random.nextDouble() * 1.75),
                    openingCenter * (0.25 + random.nextDouble() * 1.75),
                    diagonalSpacing * (0.25 + random.nextDouble() * 1.75),
                    centralOpeningPolicy, diagonalSpacingPolicy);
        }
        public void save(Path path) throws IOException {
            Properties properties = new Properties();
            properties.setProperty("area", Double.toString(area));
            properties.setProperty("liberties", Double.toString(liberties));
            properties.setProperty("captures", Double.toString(captures));
            properties.setProperty("centrality", Double.toString(centrality));
            properties.setProperty("connectivity", Double.toString(connectivity));
            properties.setProperty("atariRisk", Double.toString(atariRisk));
            properties.setProperty("isolationRisk", Double.toString(isolationRisk));
            properties.setProperty("openingCenter", Double.toString(openingCenter));
            properties.setProperty("diagonalSpacing", Double.toString(diagonalSpacing));
            properties.setProperty("centralOpeningPolicy", Boolean.toString(centralOpeningPolicy));
            properties.setProperty("diagonalSpacingPolicy", Boolean.toString(diagonalSpacingPolicy));
            Path absolute = path.toAbsolutePath();
            if (absolute.getParent() != null) Files.createDirectories(absolute.getParent());
            try (var writer = Files.newBufferedWriter(absolute, java.nio.charset.StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE)) {
                properties.store(writer, "Matrixgame Go evaluation weights");
            }
        }
        public static EvaluationWeights load(Path path) throws IOException {
            Properties properties = new Properties();
            try (var reader = Files.newBufferedReader(path, java.nio.charset.StandardCharsets.UTF_8)) {
                properties.load(reader);
            }
            EvaluationWeights defaults = defaults();
            return new EvaluationWeights(
                    parse(properties, "area", defaults.area()),
                    parse(properties, "liberties", defaults.liberties()),
                    parse(properties, "captures", defaults.captures()),
                    parse(properties, "centrality", defaults.centrality()),
                    parse(properties, "connectivity", defaults.connectivity()),
                    parse(properties, "atariRisk", defaults.atariRisk()),
                    parse(properties, "isolationRisk", defaults.isolationRisk()),
                    parse(properties, "openingCenter", defaults.openingCenter()),
                    parse(properties, "diagonalSpacing", defaults.diagonalSpacing()),
                    parseBoolean(properties, "centralOpeningPolicy", defaults.centralOpeningPolicy()),
                    parseBoolean(properties, "diagonalSpacingPolicy", defaults.diagonalSpacingPolicy()));
        }
        private static double parse(Properties p, String key, double fallback) {
            String raw = p.getProperty(key);
            return raw == null ? fallback : Double.parseDouble(raw.trim());
        }
        private static boolean parseBoolean(Properties p, String key, boolean fallback) {
            String raw = p.getProperty(key);
            return raw == null ? fallback : Boolean.parseBoolean(raw.trim());
        }
    }

    public record EvaluationBreakdown(double area, double liberties, double captures,
                                      double centrality, double connectivity,
                                      double atariRisk, double isolationRisk,
                                      double openingCenter, double diagonalSpacing) {
        public double total() {
            return area + liberties + captures + centrality + connectivity + atariRisk + isolationRisk
                    + openingCenter + diagonalSpacing;
        }
    }

    public record SearchConfig(int maxDepth, long timeLimitMillis, boolean alphaBetaPruning,
                               EvaluationWeights weights) {
        public SearchConfig(int maxDepth, long timeLimitMillis, boolean alphaBetaPruning) {
            this(maxDepth, timeLimitMillis, alphaBetaPruning, EvaluationWeights.defaults());
        }
        public SearchConfig {
            if (maxDepth < 1 || maxDepth > 200) throw new IllegalArgumentException("Suchtiefe 1–200.");
            if (timeLimitMillis < 50 || timeLimitMillis > 60_000) throw new IllegalArgumentException("Zeitlimit 50–60000 ms.");
            if (weights == null) throw new IllegalArgumentException("Evaluierungsgewichte fehlen.");
        }
    }
    public record MoveEvaluation(Move move, double scoreForRoot, EvaluationBreakdown onePlyHeuristic) {}
    public record SearchResult(Move bestMove, double scoreForRoot, int perspective, long nodes, int completedDepth,
                               long elapsedMillis, boolean timedOut, boolean alphaBetaPruning,
                               long terminalLeaves, long horizonLeaves,
                               List<MoveEvaluation> rootMoves, List<Move> principalVariation,
                               EvaluationWeights weights) {
        public boolean fullySolvedAtCompletedDepth() { return completedDepth > 0 && horizonLeaves == 0; }
    }

    /** Strategy-specific opening candidate filter. It never changes Engine legality. */
    private static List<Move> policyCandidateMoves(Engine state, EvaluationWeights profile) {
        List<Move> legal = state.legalMoves();
        if (legal.isEmpty()) return legal;
        List<Engine.OpeningStone> opening = state.openingStones();
        List<Move> preferred = new ArrayList<>();
        if (opening.isEmpty() && profile.centralOpeningPolicy()) {
            for (Move move : legal) if (!move.pass()
                    && inCentralBand(move.row(), state.rows()) && inCentralBand(move.col(), state.cols())) preferred.add(move);
        } else if (opening.size() == 1 && profile.diagonalSpacingPolicy()) {
            Engine.OpeningStone first = opening.get(0);
            for (Move move : legal) if (!move.pass()) {
                int dr = Math.abs(move.row() - first.row()), dc = Math.abs(move.col() - first.col());
                int edgeDistance = Math.min(Math.min(move.row() + 1, state.rows() - move.row()),
                        Math.min(move.col() + 1, state.cols() - move.col()));
                if (dr == 1 && dc == 1 && edgeDistance >= 2) preferred.add(move);
            }
        }
        return preferred.isEmpty() ? legal : List.copyOf(preferred);
    }

    private static boolean inCentralBand(int index, int size) {
        return index >= (size - 1) / 2 && index <= size / 2;
    }

    public record UtilityVector(double black, double white) {
        public double forPlayer(int color) { return color == BLACK ? black : white; }
    }
    public record MaxNMoveEvaluation(Move move, UtilityVector utility,
                                     EvaluationBreakdown onePlyHeuristic) {}
    public record MaxNSearchConfig(int maxDepth, long timeLimitMillis,
                                   EvaluationWeights blackWeights, EvaluationWeights whiteWeights) {
        public MaxNSearchConfig {
            if (maxDepth < 1 || maxDepth > 200) throw new IllegalArgumentException("Suchtiefe 1–200.");
            if (timeLimitMillis < 50 || timeLimitMillis > 60_000) throw new IllegalArgumentException("Zeitlimit 50–60000 ms.");
            if (blackWeights == null || whiteWeights == null) throw new IllegalArgumentException("Beide Profile sind erforderlich.");
        }
    }
    public record MaxNSearchResult(Move bestMove, UtilityVector utility, int perspective,
                                   long nodes, int completedDepth, long elapsedMillis,
                                   boolean timedOut, long terminalLeaves, long horizonLeaves,
                                   List<MaxNMoveEvaluation> rootMoves,
                                   EvaluationWeights blackWeights, EvaluationWeights whiteWeights) {}

    /**
     * MaxN for two agents with distinct utility functions. At each node the side
     * to move selects the child maximizing its own utility component. This models
     * the opponent's distinct profile instead of pretending both agents share one
     * scalar zero-sum evaluation. Standard alpha-beta pruning is not generally
     * valid for this vector-utility search, so it uses iterative deepening + timeout.
     */
    public static final class MaxNBot {
        private static final double TERMINAL = 1_000_000.0;
        private static final class Timeout extends RuntimeException { private static final long serialVersionUID = 1L; }
        private long deadline, nodes, terminalLeaves, horizonLeaves;
        private EvaluationWeights blackWeights, whiteWeights;

        public MaxNSearchResult choose(Engine position, MaxNSearchConfig config) {
            if (position.isFinished()) throw new IllegalArgumentException("Partie ist beendet.");
            long start = System.nanoTime(); deadline = start + TimeUnit.MILLISECONDS.toNanos(config.timeLimitMillis());
            nodes = 0; terminalLeaves = 0; horizonLeaves = 0;
            blackWeights = config.blackWeights(); whiteWeights = config.whiteWeights();
            int rootPlayer = position.toMove();
            List<Move> legal = position.legalMoves();
            if (legal.isEmpty()) throw new IllegalStateException("Kein legaler Zug vorhanden.");
            List<Move> policyLegal = policyCandidateMoves(position, weightsFor(rootPlayer));
            Move bestMove = policyLegal.isEmpty() ? legal.get(0) : policyLegal.get(0);
            UtilityVector bestUtility = evaluateVector(position);
            List<MaxNMoveEvaluation> rootMoves = List.of();
            int completedDepth = 0; boolean timedOut = false;
            long completedTerminal = 0, completedHorizon = 0;
            for (int depth = 1; depth <= config.maxDepth(); depth++) {
                try {
                    terminalLeaves = 0; horizonLeaves = 0;
                    List<MaxNMoveEvaluation> scored = new ArrayList<>();
                    for (Move move : orderedMoves(position, rootPlayer)) {
                        checkTime(); Engine next = apply(position, move);
                        UtilityVector utility = search(next, depth - 1);
                        scored.add(new MaxNMoveEvaluation(move, utility,
                                AlphaBetaBot.evaluateBreakdown(next, rootPlayer, weightsFor(rootPlayer))));
                    }
                    scored.sort(Comparator.comparingDouble((MaxNMoveEvaluation e) -> e.utility().forPlayer(rootPlayer)).reversed());
                    if (!scored.isEmpty()) {
                        rootMoves = List.copyOf(scored); bestMove = scored.get(0).move(); bestUtility = scored.get(0).utility();
                    }
                    completedDepth = depth; completedTerminal = terminalLeaves; completedHorizon = horizonLeaves;
                } catch (Timeout ex) { timedOut = true; break; }
            }
            long elapsed = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
            return new MaxNSearchResult(bestMove, bestUtility, rootPlayer, nodes, completedDepth, elapsed,
                    timedOut, completedTerminal, completedHorizon, rootMoves, blackWeights, whiteWeights);
        }

        private UtilityVector search(Engine state, int depth) {
            checkTime(); nodes++;
            if (state.isFinished()) { terminalLeaves++; return terminalVector(state); }
            if (depth <= 0) { horizonLeaves++; return evaluateVector(state); }
            int actor = state.toMove();
            UtilityVector best = null; double bestActorValue = -Double.MAX_VALUE;
            for (Move move : orderedMoves(state, actor)) {
                checkTime(); UtilityVector candidate = search(apply(state, move), depth - 1);
                double actorValue = candidate.forPlayer(actor);
                if (best == null || actorValue > bestActorValue) { best = candidate; bestActorValue = actorValue; }
            }
            return best == null ? evaluateVector(state) : best;
        }

        private record OrderedMove(Move move, double score) {}
        private List<Move> orderedMoves(Engine state, int actor) {
            List<OrderedMove> ordered = new ArrayList<>();
            for (Move move : policyCandidateMoves(state, weightsFor(actor))) {
                checkTime();
                Engine next = apply(state, move);
                ordered.add(new OrderedMove(move, AlphaBetaBot.evaluate(next, actor, weightsFor(actor))));
            }
            ordered.sort(Comparator.comparingDouble(OrderedMove::score).reversed());
            return ordered.stream().map(OrderedMove::move).toList();
        }
        private Engine apply(Engine state, Move move) {
            Engine next = state.copy();
            if (move.pass()) next.pass(); else next.play(move.row(), move.col());
            return next;
        }
        private UtilityVector evaluateVector(Engine state) {
            return new UtilityVector(AlphaBetaBot.evaluate(state, BLACK, blackWeights),
                    AlphaBetaBot.evaluate(state, WHITE, whiteWeights));
        }
        private UtilityVector terminalVector(Engine state) {
            double blackMargin = state.score().marginFor(BLACK);
            double blackValue = Math.signum(blackMargin) * TERMINAL + blackMargin * 1000.0;
            double whiteMargin = -blackMargin;
            double whiteValue = Math.signum(whiteMargin) * TERMINAL + whiteMargin * 1000.0;
            return new UtilityVector(blackValue, whiteValue);
        }
        private EvaluationWeights weightsFor(int color) { return color == BLACK ? blackWeights : whiteWeights; }
        private void checkTime() {
            if (Thread.currentThread().isInterrupted() || System.nanoTime() >= deadline) throw new Timeout();
        }
    }

    /** Iterative-deepening Minimax with alpha-beta pruning and a hard time budget. */
    public static final class AlphaBetaBot {
        private static final double INF = 1.0e12;
        private static final class Timeout extends RuntimeException { private static final long serialVersionUID = 1L; }
        private long deadline, nodes;
        private int rootPlayer;
        private boolean useAlphaBeta;
        private EvaluationWeights weights = EvaluationWeights.defaults();
        private long terminalLeaves, horizonLeaves;

        public SearchResult choose(Engine position, SearchConfig config) {
            if (position.isFinished()) throw new IllegalArgumentException("Partie ist beendet.");
            long start = System.nanoTime(); deadline = start + TimeUnit.MILLISECONDS.toNanos(config.timeLimitMillis());
            nodes = 0; rootPlayer = position.toMove(); useAlphaBeta = config.alphaBetaPruning(); weights = config.weights();
            List<Move> legal = position.legalMoves();
            if (legal.isEmpty()) throw new IllegalStateException("Kein legaler Zug vorhanden.");
            List<Move> policyLegal = policyCandidateMoves(position, weights);
            Move fallback = policyLegal.isEmpty() ? legal.get(0) : policyLegal.get(0); // keep opening policy even on timeout
            double fallbackScore = evaluate(position, rootPlayer, weights);
            int completedDepth = 0; boolean timedOut = false;
            long completedTerminalLeaves = 0, completedHorizonLeaves = 0;
            List<MoveEvaluation> completedRoot = List.of(new MoveEvaluation(fallback, fallbackScore,
                    evaluateBreakdown(position, rootPlayer, weights)));
            List<Move> completedPv = List.of(fallback);

            for (int depth = 1; depth <= config.maxDepth(); depth++) {
                try {
                    terminalLeaves = 0; horizonLeaves = 0;
                    RootResult result = searchRoot(position, depth);
                    completedDepth = depth; completedRoot = result.evaluations();
                    completedTerminalLeaves = terminalLeaves; completedHorizonLeaves = horizonLeaves;
                    if (!completedRoot.isEmpty()) {
                        MoveEvaluation best = completedRoot.get(0);
                        fallback = best.move(); fallbackScore = best.scoreForRoot();
                        completedPv = result.pv();
                    }
                } catch (Timeout ex) { timedOut = true; break; }
            }
            long elapsed = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
            return new SearchResult(fallback, fallbackScore, rootPlayer, nodes, completedDepth, elapsed, timedOut,
                    config.alphaBetaPruning(), completedTerminalLeaves, completedHorizonLeaves, completedRoot, completedPv, weights);
        }

        private record Successor(Move move, Engine state, double orderScore) {}
        private record RootResult(List<MoveEvaluation> evaluations, List<Move> pv) {}

        private RootResult searchRoot(Engine state, int depth) {
            List<Successor> successors = orderedSuccessors(state, rootPlayer);
            List<MoveEvaluation> scored = new ArrayList<>();
            double alpha = -INF, beta = INF;
            for (Successor successor : successors) {
                checkTime();
                double value = minimax(successor.state(), depth - 1, alpha, beta);
                scored.add(new MoveEvaluation(successor.move(), value,
                        evaluateBreakdown(successor.state(), rootPlayer, weights)));
                if (value > alpha) alpha = value;
            }
            scored.sort(Comparator.comparingDouble(MoveEvaluation::scoreForRoot).reversed());
            List<Move> line = new ArrayList<>();
            if (!scored.isEmpty()) line.add(scored.get(0).move());
            return new RootResult(List.copyOf(scored), List.copyOf(line));
        }

        private double minimax(Engine state, int depth, double alpha, double beta) {
            checkTime(); nodes++;
            if (state.isFinished()) { terminalLeaves++; return terminalValue(state, rootPlayer); }
            if (depth <= 0) { horizonLeaves++; return evaluate(state, rootPlayer, weights); }
            boolean maximizing = state.toMove() == rootPlayer;
            List<Successor> successors = orderedSuccessors(state, rootPlayer);
            if (successors.isEmpty()) return evaluate(state, rootPlayer, weights);
            double best = maximizing ? -INF : INF;
            for (Successor successor : successors) {
                double value = minimax(successor.state(), depth - 1, alpha, beta);
                if (maximizing) { best = Math.max(best, value); alpha = Math.max(alpha, best); }
                else { best = Math.min(best, value); beta = Math.min(beta, best); }
                if (useAlphaBeta && beta <= alpha) break;
            }
            return best;
        }

        private List<Successor> orderedSuccessors(Engine state, int perspective) {
            List<Successor> out = new ArrayList<>();
            for (Move move : policyCandidateMoves(state, weights)) {
                checkTime(); Engine next = state.copy();
                if (move.pass()) next.pass(); else next.play(move.row(), move.col());
                out.add(new Successor(move, next, evaluate(next, perspective, weights)));
            }
            boolean maximizing = state.toMove() == perspective;
            out.sort((a, b) -> maximizing
                    ? Double.compare(b.orderScore(), a.orderScore())
                    : Double.compare(a.orderScore(), b.orderScore()));
            return out;
        }

        private double terminalValue(Engine state, int perspective) {
            double margin = state.score().marginFor(perspective);
            return Math.signum(margin) * 1_000_000.0 + margin * 1_000.0;
        }

        /**
         * Transparent educational heuristic. In addition to area, captures and
         * liberties it includes centre/safe-layer preference, connected formations,
         * atari exposure and isolated-stone danger. Coefficients are user-tunable.
         * These are Matrixgame Go assumptions, not universal Go strategy laws.
         */
        public static double evaluate(Engine state, int perspective) {
            return evaluate(state, perspective, EvaluationWeights.defaults());
        }

        public static double evaluate(Engine state, int perspective, EvaluationWeights weights) {
            return evaluateBreakdown(state, perspective, weights).total();
        }

        public static EvaluationBreakdown evaluateBreakdown(Engine state, int perspective, EvaluationWeights w) {
            int enemy = 3 - perspective;
            // Skip disabled features entirely; some require board-wide traversals.
            double area = w.area() == 0.0 ? 0.0 : state.score().marginFor(perspective) * w.area();
            double captures = w.captures() == 0.0 ? 0.0
                    : (state.capturesBy(perspective) - state.capturesBy(enemy)) * w.captures();
            double centrality = w.centrality() == 0.0 ? 0.0
                    : (centralitySignal(state, perspective) - centralitySignal(state, enemy)) * w.centrality();
            double connectivity = w.connectivity() == 0.0 ? 0.0
                    : (connectivitySignal(state, perspective) - connectivitySignal(state, enemy)) * w.connectivity();
            GroupSignals ownGroups = null, enemyGroups = null;
            if (w.liberties() != 0.0 || w.atariRisk() != 0.0 || w.isolationRisk() != 0.0) {
                ownGroups = groupSignals(state, perspective);
                enemyGroups = groupSignals(state, enemy);
            }
            double liberties = w.liberties() == 0.0 ? 0.0
                    : (ownGroups.libertySignal() - enemyGroups.libertySignal()) * w.liberties();
            double atariRisk = w.atariRisk() == 0.0 ? 0.0
                    : (enemyGroups.atariRisk() - ownGroups.atariRisk()) * w.atariRisk();
            double isolationRisk = w.isolationRisk() == 0.0 ? 0.0
                    : (enemyGroups.isolationRisk() - ownGroups.isolationRisk()) * w.isolationRisk();
            double openingCenter = w.openingCenter() == 0.0 ? 0.0
                    : (openingCenterSignal(state, perspective) - openingCenterSignal(state, enemy)) * w.openingCenter();
            double diagonalSpacing = w.diagonalSpacing() == 0.0 ? 0.0
                    : (diagonalSpacingSignal(state, perspective) - diagonalSpacingSignal(state, enemy)) * w.diagonalSpacing();
            return new EvaluationBreakdown(area, liberties, captures, centrality, connectivity, atariRisk, isolationRisk,
                    openingCenter, diagonalSpacing);
        }

        /**
         * Early-game Matrixgame opening preference. On an empty/near-empty board,
         * reward stones in the central band. For even dimensions this is the central
         * 2x2 (or central rectangle); for odd dimensions it includes the middle line.
         * This is a tunable variant preference, not a universal Go rule.
         */
        public static int openingCenterSignal(Engine state, int color) {
            int signal = 0;
            for (Engine.OpeningStone opening : state.openingStones()) {
                if (opening.color() == color && state.at(opening.row(), opening.col()) == color
                        && inCentralBand(opening.row(), state.rows()) && inCentralBand(opening.col(), state.cols())) signal++;
            }
            return signal;
        }

        private static boolean inCentralBand(int index, int size) {
            int low = (size - 1) / 2;
            int high = size / 2;
            return index >= low && index <= high;
        }

        /**
         * During the first two placements, prefer a diagonal gap to orthogonal
         * enemy contact for an unconnected singleton. A diagonal neighbour has
         * Chebyshev distance 1 and Manhattan distance 2. This only influences
         * evaluation; it never forbids a legal move.
         */
        public static int diagonalSpacingSignal(Engine state, int color) {
            List<Engine.OpeningStone> opening = state.openingStones();
            if (opening.size() < 2) return 0;
            Engine.OpeningStone first = opening.get(0), second = opening.get(1);
            // The score belongs to the player who made the second opening placement.
            if (color != second.color()) return 0;
            if (state.at(first.row(), first.col()) != first.color()
                    || state.at(second.row(), second.col()) != second.color()) return 0;
            int dr = Math.abs(first.row() - second.row()), dc = Math.abs(first.col() - second.col());
            if (dr == 1 && dc == 1) return 1;
            if ((dr == 1 && dc == 0) || (dr == 0 && dc == 1)) return -1;
            return 0;
        }

        /** Number of safe inward layers occupied by this color (capped at two). */
        public static int centralitySignal(Engine state, int color) {
            int signal = 0;
            for (int r = 0; r < state.rows(); r++) for (int c = 0; c < state.cols(); c++) {
                if (state.at(r, c) != color) continue;
                int distanceFromEdge = Math.min(Math.min(r + 1, state.rows() - r), Math.min(c + 1, state.cols() - c));
                signal += Math.min(2, Math.max(0, distanceFromEdge - 1));
            }
            return signal;
        }

        /** stones minus groups: fewer disconnected groups means a connected formation. */
        public static int connectivitySignal(Engine state, int color) {
            int[][] board = state.snapshot(); boolean[][] visited = new boolean[state.rows()][state.cols()];
            int stones = 0, groups = 0;
            for (int r = 0; r < state.rows(); r++) for (int c = 0; c < state.cols(); c++) {
                if (board[r][c] != color) continue;
                stones++;
                if (visited[r][c]) continue;
                groups++;
                Deque<int[]> q = new ArrayDeque<>(); q.add(new int[]{r, c}); visited[r][c] = true;
                while (!q.isEmpty()) {
                    int[] p = q.removeFirst();
                    int[][] ns = {{p[0]-1,p[1]},{p[0]+1,p[1]},{p[0],p[1]-1},{p[0],p[1]+1}};
                    for (int[] n : ns) if (n[0]>=0 && n[0]<state.rows() && n[1]>=0 && n[1]<state.cols()
                            && !visited[n[0]][n[1]] && board[n[0]][n[1]] == color) {
                        visited[n[0]][n[1]] = true; q.addLast(n);
                    }
                }
            }
            return stones - groups;
        }

        /** Risk estimate for groups with one/two liberties and enemy contact. */
        public static double atariRiskSignal(Engine state, int color) { return groupSignals(state, color).atariRisk(); }

        /** Additional penalty for a single-stone group already under enemy contact. */
        public static double isolationRiskSignal(Engine state, int color) { return groupSignals(state, color).isolationRisk(); }

        private record GroupSignals(int libertySignal, double atariRisk, double isolationRisk) {}
        private static GroupSignals groupSignals(Engine state, int color) {
            int libertySignal = 0; double atariRisk = 0.0, isolationRisk = 0.0;
            for (GroupInfo group : groups(state, color)) {
                int libs = group.liberties(), contacts = group.enemyContacts();
                libertySignal += Math.min(4, libs);
                if (libs <= 1) atariRisk += 4.0 + contacts * 1.25 + Math.max(0, group.size() - 1) * 0.5;
                else if (libs == 2) atariRisk += 1.35 + contacts * 0.4;
                else if (libs == 3) atariRisk += contacts * 0.10;
                if (group.size() == 1 && contacts > 0) {
                    isolationRisk += 0.75 + contacts * 0.35;
                    if (libs <= 2) isolationRisk += 0.75;
                }
            }
            return new GroupSignals(libertySignal, atariRisk, isolationRisk);
        }

        private record GroupInfo(int size, int liberties, int enemyContacts) {}

        private static List<GroupInfo> groups(Engine state, int color) {
            int[][] board = state.snapshot(); boolean[][] visited = new boolean[state.rows()][state.cols()];
            List<GroupInfo> result = new ArrayList<>();
            for (int r = 0; r < state.rows(); r++) for (int c = 0; c < state.cols(); c++) {
                if (board[r][c] != color || visited[r][c]) continue;
                Deque<int[]> q = new ArrayDeque<>(); q.add(new int[]{r, c}); visited[r][c] = true;
                Set<String> liberties = new HashSet<>(); int size = 0, enemyContacts = 0;
                while (!q.isEmpty()) {
                    int[] p = q.removeFirst(); size++;
                    int[][] ns = {{p[0]-1,p[1]},{p[0]+1,p[1]},{p[0],p[1]-1},{p[0],p[1]+1}};
                    for (int[] n : ns) if (n[0]>=0 && n[0]<state.rows() && n[1]>=0 && n[1]<state.cols()) {
                        int value = board[n[0]][n[1]];
                        if (value == EMPTY) liberties.add(n[0] + "," + n[1]);
                        else if (value == 3 - color) enemyContacts++;
                        else if (!visited[n[0]][n[1]]) { visited[n[0]][n[1]] = true; q.addLast(n); }
                    }
                }
                result.add(new GroupInfo(size, liberties.size(), enemyContacts));
            }
            return result;
        }

        private static int groupLibertySignal(Engine state, int color) {
            return groupSignals(state, color).libertySignal();
        }

        private void checkTime() { if (Thread.currentThread().isInterrupted() || System.nanoTime() >= deadline) throw new Timeout(); }
    }

    public record TournamentConfig(int rows, int cols, double komi, int pairs, int maxDepth,
                                    long timeLimitMillis, boolean alphaBeta, boolean maxN,
                                    EvaluationWeights profileA, EvaluationWeights profileB) {
        public TournamentConfig {
            if (pairs < 1 || pairs > 25) throw new IllegalArgumentException("Turnierpaare müssen zwischen 1 und 25 liegen.");
            if (profileA == null || profileB == null) throw new IllegalArgumentException("Beide Strategieprofile werden benötigt.");
            new Engine(rows, cols, komi);
            new SearchConfig(maxDepth, timeLimitMillis, alphaBeta, profileA);
        }
    }
    public record TournamentGame(int number, boolean profileAIsBlack, String winner,
                                 String boardWinner, double blackPoints, double whitePoints,
                                 int plies, long nodesA, long nodesB, long millisA, long millisB,
                                 boolean endedByTwoPasses) {}
    public record TournamentResult(TournamentConfig config, List<TournamentGame> games,
                                   int profileAWins, int profileBWins, int draws,
                                   double profileAMarginTotal, long nodesA, long nodesB,
                                   long millisA, long millisB) {}

    /**
     * Paired evaluation tournament: A has Black in the first leg and White in
     * the return leg. Every side searches with its own weight profile on its own
     * turn. Each individual move uses adversarial Minimax/Alpha-Beta from that
     * acting agent's evaluation perspective; this is a practical independent-agent
     * comparison, not a single zero-sum equilibrium proof for different utilities.
     */
    private static MaxNSearchConfig maxNConfigForLeg(TournamentConfig config, boolean aIsBlack) {
        EvaluationWeights black = aIsBlack ? config.profileA() : config.profileB();
        EvaluationWeights white = aIsBlack ? config.profileB() : config.profileA();
        return new MaxNSearchConfig(config.maxDepth(), config.timeLimitMillis(), black, white);
    }

    public static TournamentResult runPairedTournament(TournamentConfig config) {
        List<TournamentGame> games = new ArrayList<>();
        int aWins = 0, bWins = 0, draws = 0;
        double marginA = 0; long nodesA = 0, nodesB = 0, millisA = 0, millisB = 0;
        int maxPlies = Math.max(40, config.rows() * config.cols() * 4);
        for (int pair = 0; pair < config.pairs(); pair++) {
            for (int leg = 0; leg < 2; leg++) {
                if (Thread.currentThread().isInterrupted()) throw new IllegalStateException("Turnier abgebrochen.");
                boolean aBlack = leg == 0;
                Engine state = new Engine(config.rows(), config.cols(), config.komi());
                long gameNodesA = 0, gameNodesB = 0, gameMillisA = 0, gameMillisB = 0;
                int plies = 0;
                while (!state.isFinished() && plies < maxPlies) {
                    if (Thread.currentThread().isInterrupted()) throw new IllegalStateException("Turnier abgebrochen.");
                    int color = state.toMove();
                    boolean actorA = (color == BLACK) == aBlack;
                    EvaluationWeights weights = actorA ? config.profileA() : config.profileB();
                    Move move;
                    long searchNodes, searchMillis;
                    if (config.maxN()) {
                        MaxNSearchResult search = new MaxNBot().choose(state.copy(), maxNConfigForLeg(config, aBlack));
                        move = search.bestMove(); searchNodes = search.nodes(); searchMillis = search.elapsedMillis();
                    } else {
                        SearchConfig searchConfig = new SearchConfig(config.maxDepth(), config.timeLimitMillis(), config.alphaBeta(), weights);
                        SearchResult search = new AlphaBetaBot().choose(state.copy(), searchConfig);
                        move = search.bestMove(); searchNodes = search.nodes(); searchMillis = search.elapsedMillis();
                    }
                    if (actorA) { gameNodesA += searchNodes; gameMillisA += searchMillis; }
                    else { gameNodesB += searchNodes; gameMillisB += searchMillis; }
                    MoveResult applied = move.pass() ? state.pass() : state.play(move.row(), move.col());
                    if (!applied.legal()) throw new IllegalStateException("Agent hat illegalen Zug erzeugt: " + move + " / " + applied.message());
                    plies++;
                }
                Score score = state.score();
                String boardWinner = score.winner();
                String winner = "Remis";
                if (!boardWinner.equals("Remis")) {
                    boolean blackWon = boardWinner.equals("Schwarz");
                    boolean aWon = blackWon == aBlack;
                    winner = aWon ? "Profil A" : "Profil B";
                    if (aWon) aWins++; else bWins++;
                } else draws++;
                double aMargin = score.marginFor(aBlack ? BLACK : WHITE);
                marginA += aMargin; nodesA += gameNodesA; nodesB += gameNodesB; millisA += gameMillisA; millisB += gameMillisB;
                games.add(new TournamentGame(pair * 2 + leg + 1, aBlack, winner, boardWinner,
                        score.blackTotal(), score.whiteTotal(), plies, gameNodesA, gameNodesB,
                        gameMillisA, gameMillisB, state.isFinished()));
            }
        }
        return new TournamentResult(config, List.copyOf(games), aWins, bWins, draws, marginA, nodesA, nodesB, millisA, millisB);
    }

    private static String formatTournament(TournamentResult result) {
        StringBuilder out = new StringBuilder("KI-Strategieturnier — Hin- und Rückrunden\n\n");
        out.append("Profil A: ").append(result.profileAWins()).append(" Siege | Profil B: ")
           .append(result.profileBWins()).append(" Siege | Remis: ").append(result.draws()).append("\n")
           .append(String.format("Punktedifferenz A aufsummiert: %+.1f%n", result.profileAMarginTotal()))
           .append("\nSpiele:\n");
        for (TournamentGame game : result.games()) {
            out.append("#").append(game.number()).append(" | A spielt ").append(game.profileAIsBlack() ? "Schwarz" : "Weiß")
               .append(" | Gewinner: ").append(game.winner()).append(" (Brett: ").append(game.boardWinner()).append(")")
               .append(" | Züge: ").append(game.plies()).append(game.endedByTwoPasses() ? " | regulär beendet" : " | Zuglimit-Auswertung")
               .append("\n   A: ").append(game.nodesA()).append(" Knoten / ").append(game.millisA()).append(" ms")
               .append(" | B: ").append(game.nodesB()).append(" Knoten / ").append(game.millisB()).append(" ms")
               .append(" | Punkte Schwarz ").append(String.format("%.1f", game.blackPoints()))
               .append(" : Weiß ").append(String.format("%.1f", game.whitePoints())).append("\n");
        }
        out.append("\nRechenaufwand gesamt: A ").append(result.nodesA()).append(" Knoten / ").append(result.millisA())
           .append(" ms; B ").append(result.nodesB()).append(" Knoten / ").append(result.millisB()).append(" ms.")
           .append("\nBeide Profile wurden in jedem Paar mit Schwarz und Weiß getestet.");
        out.append("\nBrett: ").append(result.config().rows()).append("×").append(result.config().cols())
           .append(" | Komi: ").append(result.config().komi()).append(" | Suchzeit je Zug: ").append(result.config().timeLimitMillis())
           .append(" ms | Tiefe: ").append(result.config().maxDepth());
        out.append("\n\nProfil A (zu Beginn Schwarz): ").append(result.config().profileA())
           .append("\nProfil B (zu Beginn Weiß): ").append(result.config().profileB());
        if (result.config().maxN()) out.append("\nSuchmodell: MaxN mit getrennten Nutzenwerten; am jeweiligen Knoten maximiert der Spieler am Zug seinen eigenen Profilwert.")
                .append("\nFür unterschiedliche Nutzenfunktionen ist klassisches Alpha-Beta-Pruning im Allgemeinen nicht gültig.");
        else out.append("\nSuchmodell: unabhängige Minimax-Policies; jeder Agent sucht beim eigenen Zug mit seinem Profil und adversarialer Gegenannahme.")
                .append("\nDas Gesamtspiel mit unterschiedlichen Profilen ist kein gemeinsames Nullsummenmodell.");
        return out.toString();
    }

    public static void writeTournamentCsv(TournamentResult result, Path path) throws IOException {
        StringBuilder csv = new StringBuilder();
        TournamentConfig c = result.config();
        csv.append("# Matrixgame Go paired strategy tournament\n")
           .append("# board=").append(c.rows()).append("x").append(c.cols()).append(";komi=").append(c.komi())
           .append(";pairs=").append(c.pairs()).append(";depth=").append(c.maxDepth())
           .append(";timeMsPerMove=").append(c.timeLimitMillis()).append(";algorithm=").append(c.maxN() ? "MaxN" : c.alphaBeta() ? "AlphaBeta" : "Minimax")
           .append("\n# profileA=").append(c.profileA()).append("\n# profileB=").append(c.profileB()).append("\n")
           .append("game;profileAColor;winnerProfile;boardWinner;blackPoints;whitePoints;plies;nodesA;nodesB;millisA;millisB;endedByTwoPasses\n");
        for (TournamentGame g : result.games()) {
            csv.append(g.number()).append(';').append(g.profileAIsBlack() ? "Black" : "White").append(';')
               .append(g.winner()).append(';').append(g.boardWinner()).append(';')
               .append(g.blackPoints()).append(';').append(g.whitePoints()).append(';').append(g.plies()).append(';')
               .append(g.nodesA()).append(';').append(g.nodesB()).append(';').append(g.millisA()).append(';')
               .append(g.millisB()).append(';').append(g.endedByTwoPasses()).append('\n');
        }
        Path absolute = path.toAbsolutePath();
        if (absolute.getParent() != null) Files.createDirectories(absolute.getParent());
        Files.writeString(absolute, csv.toString(), java.nio.charset.StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
    }

    private record AgentDecision(Move move, String analysisText) {}

    private transient Engine engine;
    private JButton[][] cells;
    private JPanel boardPanel;
    private JTextArea analysis;
    private final JLabel status = new JLabel(" ");
    private final JLabel info = new JLabel(" ");
    private final JComboBox<Mode> modeBox = new JComboBox<>(Mode.values());
    private final JSpinner rowsSpinner = new JSpinner(new SpinnerNumberModel(3, 2, 19, 1));
    private final JSpinner colsSpinner = new JSpinner(new SpinnerNumberModel(3, 2, 19, 1));
    private final JSpinner komiSpinner = new JSpinner(new SpinnerNumberModel(0.5, 0.0, 1000.0, 0.5));
    private final JSpinner depthSpinner = new JSpinner(new SpinnerNumberModel(2, 1, 200, 1));
    private final JSpinner timeSpinner = new JSpinner(new SpinnerNumberModel(1000, 50, 60000, 250));
    private final JComboBox<String> algorithmBox = new JComboBox<>(new String[]{
            "Alpha-Beta-Pruning (Einzelagent)", "Minimax ohne Pruning (Einzelagent)", "MaxN – getrennte Profile"});
    private EvaluationWeights blackWeights = loadSideWeights("matrixgame-go-black.properties");
    private EvaluationWeights whiteWeights = loadSideWeights("matrixgame-go-white.properties");
    private static final Path DEFAULT_WEIGHTS_PATH = Path.of("matrixgame-go-evaluation.properties");
    private static final Path BLACK_WEIGHTS_PATH = Path.of("matrixgame-go-black.properties");
    private static final Path WHITE_WEIGHTS_PATH = Path.of("matrixgame-go-white.properties");
    private final transient AlphaBetaBot bot = new AlphaBetaBot();
    private final Timer aiTimer;
    private transient javax.swing.SwingWorker<AgentDecision, Void> activeWorker;
    private transient javax.swing.SwingWorker<AgentDecision, Void> analysisWorker;
    private transient javax.swing.SwingWorker<TournamentResult, Void> tournamentWorker;
    private TournamentResult lastTournamentResult;
    private boolean aiThinking, analyzing;

    private MatrixgameGo() {
        super("Matrixgame Go — getrennte KI-Profile · Minimax / Alpha-Beta / MaxN");
        setDefaultCloseOperation(EXIT_ON_CLOSE); setLayout(new BorderLayout(8, 8));
        add(buildControls(), BorderLayout.NORTH);
        modeBox.addActionListener(e -> {
            cancelWorkers();
            if (modeBox.getSelectedItem() == Mode.AI_VS_AI && algorithmBox.getSelectedIndex() != 2) algorithmBox.setSelectedIndex(2);
            if (modeBox.getSelectedItem() != Mode.AI_VS_AI && algorithmBox.getSelectedIndex() == 2) algorithmBox.setSelectedIndex(0);
            if (engine != null) { refresh("Spielmodus geändert."); maybeScheduleAi(); }
        });
        boardPanel = new JPanel(); add(boardPanel, BorderLayout.CENTER);
        analysis = new JTextArea(12, 34); analysis.setEditable(false);
        analysis.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JPanel east = new JPanel(new BorderLayout(4, 4)); east.add(new JLabel("KI-Analyse: Zugbewertungen aus Sicht des Spielers am Zug"), BorderLayout.NORTH);
        east.add(new JScrollPane(analysis), BorderLayout.CENTER);
        JPanel analysisActions = new JPanel(new GridLayout(1, 2, 6, 4));
        JButton analyzeButton = new JButton("Position analysieren"); analyzeButton.addActionListener(e -> analyzePosition());
        JButton blackProfileButton = new JButton("Profil Schwarz"); blackProfileButton.addActionListener(e -> showEvaluationWeightsDialog(BLACK));
        JButton whiteProfileButton = new JButton("Profil Weiß"); whiteProfileButton.addActionListener(e -> showEvaluationWeightsDialog(WHITE));
        JButton tournamentButton = new JButton("Turnier A ↔ B"); tournamentButton.addActionListener(e -> showTournamentDialog());
        JButton exportTournamentButton = new JButton("Turnier-CSV"); exportTournamentButton.addActionListener(e -> exportLastTournament());
        JPanel profileActions = new JPanel(new GridLayout(0, 2, 5, 4));
        profileActions.add(blackProfileButton); profileActions.add(whiteProfileButton); profileActions.add(tournamentButton); profileActions.add(exportTournamentButton);
        analysisActions.add(analyzeButton); analysisActions.add(profileActions);
        east.add(analysisActions, BorderLayout.SOUTH); add(east, BorderLayout.EAST);
        JPanel south = new JPanel(new GridLayout(0, 1)); south.add(status); south.add(info); add(south, BorderLayout.SOUTH);
        aiTimer = new Timer(250, e -> runAiTurn()); aiTimer.setRepeats(false);
        startNewGame(); pack(); setMinimumSize(new Dimension(760, 560)); setLocationRelativeTo(null);
    }

    private JPanel buildControls() {
        JPanel p = new JPanel();
        p.add(new JLabel("Zeilen:")); p.add(rowsSpinner); p.add(new JLabel("Spalten:")); p.add(colsSpinner);
        p.add(new JLabel("Komi:")); p.add(komiSpinner); p.add(new JLabel("Modus:")); p.add(modeBox);
        JButton newGame = new JButton("Neues Spiel"); newGame.addActionListener(e -> startNewGame()); p.add(newGame);
        p.add(new JLabel("Suche:")); p.add(algorithmBox); p.add(new JLabel("Tiefe:")); p.add(depthSpinner); p.add(new JLabel("Zeit ms:")); p.add(timeSpinner);
        JButton pass = new JButton("Passen"); pass.addActionListener(e -> doPass()); p.add(pass);
        JButton score = new JButton("Punkte" ); score.addActionListener(e -> showScore()); p.add(score);
        return p;
    }

    private void startNewGame() {
        aiTimer.stop(); cancelWorkers(); int rows = (Integer) rowsSpinner.getValue(), cols = (Integer) colsSpinner.getValue();
        double komi = ((Number) komiSpinner.getValue()).doubleValue();
        engine = new Engine(rows, cols, komi);
        boardPanel.removeAll(); boardPanel.setLayout(new GridLayout(rows, cols, 4, 4));
        cells = new JButton[rows][cols];
        int buttonSize = Math.max(34, Math.min(92, 520 / Math.max(rows, cols)));
        for (int r=0;r<rows;r++) for (int c=0;c<cols;c++) {
            final int rr=r, cc=c; JButton b = new JButton(); b.setPreferredSize(new Dimension(buttonSize, buttonSize));
            b.setFont(new Font(Font.SANS_SERIF, Font.BOLD, Math.max(18, buttonSize / 2)));
            b.setBackground(new Color(222,183,112)); b.setOpaque(true);
            b.setBorder(BorderFactory.createLineBorder(new Color(90,65,35), 1));
            b.addActionListener(e -> humanPlay(rr,cc)); cells[r][c]=b; boardPanel.add(b);
        }
        analysis.setText("Neue Partie. Schwarz beginnt.\n" + rows + "×" + cols + " · Komi " + komi +
                "\nSuchverfahren: Alpha-Beta, Minimax oder MaxN (getrennte Profile).\nProfil Schwarz: " + blackWeights +
                "\nProfil Weiß: " + whiteWeights);
        boardPanel.revalidate(); boardPanel.repaint(); refresh("Neues Spiel. Schwarz beginnt."); pack(); maybeScheduleAi();
    }

    private boolean isAi(int color) {
        Mode mode = (Mode) modeBox.getSelectedItem();
        return mode == Mode.AI_VS_AI || (mode == Mode.HUMAN_BLACK && color == WHITE) ||
               (mode == Mode.HUMAN_WHITE && color == BLACK);
    }
    private void humanPlay(int r, int c) {
        if (engine.isFinished() || isAi(engine.toMove())) return;
        cancelAnalysis();
        MoveResult result = engine.play(r,c); refresh(result.message());
        if (!result.legal()) JOptionPane.showMessageDialog(this,result.message(),"Ungültiger Zug",JOptionPane.INFORMATION_MESSAGE);
        else maybeScheduleAi();
    }
    private void doPass() {
        if (engine.isFinished() || isAi(engine.toMove())) return;
        cancelAnalysis();
        MoveResult result=engine.pass(); refresh(result.message());
        if (engine.isFinished()) showFinalScore(); else maybeScheduleAi();
    }
    private void maybeScheduleAi() {
        boolean tournamentActive = tournamentWorker != null && !tournamentWorker.isDone();
        if (!engine.isFinished() && isAi(engine.toMove()) && !aiThinking && !analyzing && !tournamentActive) aiTimer.restart();
    }
    private void runAiTurn() {
        if (engine.isFinished() || !isAi(engine.toMove()) || aiThinking || analyzing
                || (tournamentWorker != null && !tournamentWorker.isDone())) return;
        int searchTime = (Integer) timeSpinner.getValue();
        Engine searchedPosition = engine;
        Engine searchCopy = engine.copy();
        aiThinking = true;
        status.setText("KI denkt … Suchbudget " + searchTime + " ms");
        activeWorker = new javax.swing.SwingWorker<>() {
            @Override protected AgentDecision doInBackground() { return computeAgentDecision(searchCopy); }
            @Override protected void done() {
                aiThinking = false;
                if (isCancelled() || engine != searchedPosition || engine.isFinished()) return;
                try {
                    AgentDecision decision = get();
                    Move m = decision.move();
                    MoveResult applied = m.pass() ? engine.pass() : engine.play(m.row(), m.col());
                    analysis.setText(decision.analysisText());
                    refresh("KI: " + m + " — " + applied.message());
                    if (engine.isFinished()) showFinalScore(); else maybeScheduleAi();
                } catch (Exception ex) {
                    analysis.setText("KI-Fehler: " + ex.getMessage());
                    refresh("KI-Suche fehlgeschlagen.");
                }
            }
        };
        activeWorker.execute();
    }
    private void analyzePosition() {
        if (engine.isFinished()) { analysis.setText("Partie beendet.\n" + scoreText(engine.score())); return; }
        if (aiThinking || analyzing) { analysis.setText("Es läuft bereits eine KI-Berechnung."); return; }
        aiTimer.stop();
        Engine analyzedPosition = engine; Engine snapshot = engine.copy(); analyzing = true;
        status.setText("Positionsanalyse läuft …");
        analysisWorker = new javax.swing.SwingWorker<>() {
            @Override protected AgentDecision doInBackground() { return computeAgentDecision(snapshot); }
            @Override protected void done() {
                analyzing = false;
                if (isCancelled() || engine != analyzedPosition) return;
                try { analysis.setText(get().analysisText()); refresh("Analyse abgeschlossen; kein Zug wurde ausgeführt."); }
                catch (Exception ex) { analysis.setText("Analysefehler: " + ex.getMessage()); }
                maybeScheduleAi();
            }
        };
        analysisWorker.execute();
    }

    private void cancelAnalysis() {
        if (analysisWorker != null) analysisWorker.cancel(true);
        analyzing = false;
    }
    private void cancelWorkers() {
        if (activeWorker != null) activeWorker.cancel(true);
        if (tournamentWorker != null) tournamentWorker.cancel(true);
        cancelAnalysis(); aiThinking = false;
    }
    private AgentDecision computeAgentDecision(Engine snapshot) {
        int depth = (Integer) depthSpinner.getValue();
        long time = ((Number) timeSpinner.getValue()).longValue();
        if (algorithmBox.getSelectedIndex() == 2) {
            MaxNSearchResult result = new MaxNBot().choose(snapshot,
                    new MaxNSearchConfig(depth, time, blackWeights, whiteWeights));
            return new AgentDecision(result.bestMove(), formatMaxNSearch(result));
        }
        SearchConfig config = new SearchConfig(depth, time, algorithmBox.getSelectedIndex() == 0,
                weightsFor(snapshot.toMove()));
        SearchResult result = bot.choose(snapshot, config);
        return new AgentDecision(result.bestMove(), formatSearch(result));
    }

    private String formatMaxNSearch(MaxNSearchResult r) {
        StringBuilder s = new StringBuilder();
        s.append("MaxN — getrennte Nutzenprofile\nEmpfehlung: ").append(r.bestMove())
         .append("\nNutzen Profil Schwarz: ").append(String.format("%.2f", r.utility().black()))
         .append("\nNutzen Profil Weiß: ").append(String.format("%.2f", r.utility().white()))
         .append("\nAm Zug: ").append(r.perspective() == BLACK ? "Schwarz" : "Weiß")
         .append("\nAbgeschlossene Tiefe: ").append(r.completedDepth())
         .append("\nKnoten: ").append(r.nodes()).append("\nZeit: ").append(r.elapsedMillis()).append(" ms")
         .append("\nZeitlimit erreicht: ").append(r.timedOut() ? "ja" : "nein")
         .append("\nTerminale Blätter: ").append(r.terminalLeaves())
         .append("\nHeuristische Horizonte: ").append(r.horizonLeaves())
         .append("\n\nKandidatenzüge (Nutzen des Spielers am Zug zuerst):\n");
        for (MaxNMoveEvaluation e : r.rootMoves().stream()
                .sorted(Comparator.comparingDouble((MaxNMoveEvaluation x) -> x.utility().forPlayer(r.perspective())).reversed()).limit(20).toList()) {
            s.append(String.format("%-12s Schwarz=%10.2f Weiß=%10.2f  1-Zug=%9.2f%n",
                    e.move(), e.utility().black(), e.utility().white(), e.onePlyHeuristic().total()));
        }
        s.append("\nProfil Schwarz: ").append(r.blackWeights())
         .append("\nProfil Weiß: ").append(r.whiteWeights())
         .append("\nMaxN modelliert an jedem Knoten die Nutzenmaximierung des Spielers am Zug.")
         .append("\nKeine Alpha-Beta-Pruning-Garantie für unterschiedliche Nutzenfunktionen.");
        return s.toString();
    }

    private SearchConfig currentSearchConfig() {
        return new SearchConfig((Integer)depthSpinner.getValue(), ((Number)timeSpinner.getValue()).longValue(),
                algorithmBox.getSelectedIndex()==0, weightsFor(engine.toMove()));
    }

    private String formatSearch(SearchResult r) {
        StringBuilder s=new StringBuilder();
        s.append("Empfehlung: ").append(r.bestMove()).append("\nBewertung: ").append(String.format("%.2f",r.scoreForRoot()))
         .append(" (Perspektive ").append(r.perspective()==BLACK?"Schwarz":"Weiß").append(")\n")
         .append("Algorithmus: ").append(r.alphaBetaPruning()?"Alpha-Beta-Pruning":"Minimax ohne Pruning").append("\nAbgeschlossene Tiefe: ").append(r.completedDepth()).append("\nKnoten: ").append(r.nodes())
         .append("\nZeit: ").append(r.elapsedMillis()).append(" ms")
         .append("\nZeitlimit erreicht: ").append(r.timedOut()?"ja":"nein")
         .append("\nTerminale Blätter: ").append(r.terminalLeaves())
         .append("\nHeuristische Horizonte: ").append(r.horizonLeaves())
         .append("\nVollständig gelöst auf dieser Tiefe: ").append(r.fullySolvedAtCompletedDepth()?"ja":"nein")
         .append("\n\nZugbewertungen (bester zuerst):\n");
        int count=0; for(MoveEvaluation e:r.rootMoves()) {
            s.append(String.format("%-12s Suche=%10.2f  1-Zug-Heuristik=%9.2f%n",
                    e.move().toString(), e.scoreForRoot(), e.onePlyHeuristic().total()));
            if(++count>=20) break;
        }
        if(r.rootMoves().size()>20)s.append("... ").append(r.rootMoves().size()-20).append(" weitere Züge\n");
        if (!r.rootMoves().isEmpty()) {
            MoveEvaluation best = r.rootMoves().get(0); EvaluationBreakdown b = best.onePlyHeuristic();
            s.append("\nFaktoren nach dem besten Zug ").append(best.move()).append(":\n")
             .append(String.format("Fläche: %+8.2f | Freiheiten: %+8.2f | Gefangene: %+8.2f%n", b.area(), b.liberties(), b.captures()))
             .append(String.format("Zentrum: %+7.2f | Verbindung: %+7.2f%n", b.centrality(), b.connectivity()))
             .append(String.format("Atari-Risiko: %+7.2f | Isolationsrisiko: %+7.2f%n", b.atariRisk(), b.isolationRisk()))
             .append(String.format("Zentrum-Eröffnung: %+7.2f | Diagonalabstand: %+7.2f%n", b.openingCenter(), b.diagonalSpacing()));
        }
        EvaluationWeights w = r.weights();
        s.append("\nGewichte: Fläche ").append(w.area()).append(", Freiheiten ").append(w.liberties())
         .append(", Gefangene ").append(w.captures()).append(", Zentrum ").append(w.centrality())
         .append(", Verbindung ").append(w.connectivity()).append(", Atari-Risiko ").append(w.atariRisk())
         .append(", Isolation ").append(w.isolationRisk()).append(", Zentrum-Eröffnung ").append(w.openingCenter())
         .append(", Diagonalabstand ").append(w.diagonalSpacing())
         .append(" | Zentrum-Policy ").append(w.centralOpeningPolicy() ? "an" : "aus")
         .append(" | Diagonal-Policy ").append(w.diagonalSpacingPolicy() ? "an" : "aus").append(".");
        s.append("\nAlpha-Beta kann bei schwächeren Kandidaten Schrankenwerte ausgeben.");
        s.append("\nHinweis: Heuristische Tiefensuche, keine Garantie optimalen Go-Spiels.");
        return s.toString();
    }
    private static EvaluationWeights loadDefaultWeights() {
        try { return Files.exists(DEFAULT_WEIGHTS_PATH) ? EvaluationWeights.load(DEFAULT_WEIGHTS_PATH) : EvaluationWeights.defaults(); }
        catch (Exception ex) { return EvaluationWeights.defaults(); }
    }
    private static EvaluationWeights loadSideWeights(String fileName) {
        Path path = Path.of(fileName);
        try { return Files.exists(path) ? EvaluationWeights.load(path) : loadDefaultWeights(); }
        catch (Exception ex) { return loadDefaultWeights(); }
    }
    private EvaluationWeights weightsFor(int color) { return color == BLACK ? blackWeights : whiteWeights; }
    private void setWeightsFor(int color, EvaluationWeights weights) {
        if (color == BLACK) blackWeights = weights; else whiteWeights = weights;
    }

    private void showEvaluationWeightsDialog(int color) {
        EvaluationWeights initial = weightsFor(color);
        String colorName = color == BLACK ? "Schwarz" : "Weiß";
        JDialog dialog = new JDialog(this, "Evaluierungsprofil " + colorName, true);
        JPanel fields = new JPanel(new GridLayout(0, 2, 8, 5));
        String[] labels = {"Flächenwertung", "Freiheiten", "Gefangene Steine", "Zentrum / Randabstand",
                "Verbundene Gruppen", "Atari-/Fangrisiko", "Isolierte Einzelsteine", "Zentrumseröffnung", "Diagonalabstand"};
        double[] values = {initial.area(), initial.liberties(), initial.captures(), initial.centrality(), initial.connectivity(),
                initial.atariRisk(), initial.isolationRisk(), initial.openingCenter(), initial.diagonalSpacing()};
        JSpinner[] spinners = new JSpinner[values.length];
        for (int i = 0; i < values.length; i++) {
            fields.add(new JLabel(labels[i]));
            spinners[i] = new JSpinner(new SpinnerNumberModel(values[i], 0.0, 10_000.0, 0.1));
            spinners[i].setEditor(new JSpinner.NumberEditor(spinners[i], "0.00")); fields.add(spinners[i]);
        }
        JTextField seedField = new JTextField(Long.toString(System.currentTimeMillis()));
        JCheckBox centerPolicyBox = new JCheckBox("Zentrumseröffnung als Kandidatenfilter aktivieren", initial.centralOpeningPolicy());
        JCheckBox diagonalPolicyBox = new JCheckBox("Diagonalabstand im zweiten Stein als Kandidatenfilter aktivieren", initial.diagonalSpacingPolicy());
        JPanel seedPanel = new JPanel(new GridLayout(0, 1, 4, 4));
        JPanel seedRow = new JPanel(new BorderLayout(6, 0));
        seedRow.add(new JLabel("Zufalls-Seed (reproduzierbar):"), BorderLayout.WEST); seedRow.add(seedField, BorderLayout.CENTER);
        seedPanel.add(seedRow); seedPanel.add(centerPolicyBox); seedPanel.add(diagonalPolicyBox);
        JPanel body = new JPanel(new BorderLayout(8, 8)); body.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        body.add(fields, BorderLayout.CENTER); body.add(seedPanel, BorderLayout.SOUTH);

        JButton randomButton = new JButton("Zufallsprofil erzeugen");
        randomButton.addActionListener(e -> {
            try {
                long seed = Long.parseLong(seedField.getText().trim());
                EvaluationWeights current = readWeightSpinners(spinners, centerPolicyBox, diagonalPolicyBox);
                setWeightSpinners(spinners, centerPolicyBox, diagonalPolicyBox, current.randomized(seed));
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Bitte einen ganzzahligen Seed eingeben.", "Ungültiger Seed", JOptionPane.WARNING_MESSAGE);
            }
        });
        JButton standardButton = new JButton("Standardwerte");
        standardButton.addActionListener(e -> setWeightSpinners(spinners, centerPolicyBox, diagonalPolicyBox, EvaluationWeights.defaults()));
        JButton loadButton = new JButton("Profil laden…");
        loadButton.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showOpenDialog(dialog) == JFileChooser.APPROVE_OPTION) try {
                setWeightSpinners(spinners, centerPolicyBox, diagonalPolicyBox, EvaluationWeights.load(chooser.getSelectedFile().toPath()));
            } catch (Exception ex) { JOptionPane.showMessageDialog(dialog, "Profil konnte nicht geladen werden: " + ex.getMessage()); }
        });
        JButton saveButton = new JButton("Profil für " + colorName + " speichern");
        saveButton.addActionListener(e -> {
            try {
                EvaluationWeights current = readWeightSpinners(spinners, centerPolicyBox, diagonalPolicyBox);
                Path defaultPath = color == BLACK ? BLACK_WEIGHTS_PATH : WHITE_WEIGHTS_PATH;
                JFileChooser chooser = new JFileChooser(); chooser.setSelectedFile(defaultPath.toFile());
                if (chooser.showSaveDialog(dialog) == JFileChooser.APPROVE_OPTION) {
                    current.save(chooser.getSelectedFile().toPath());
                    JOptionPane.showMessageDialog(dialog, "Profil gespeichert. Du kannst es beim nächsten Start laden.");
                }
            } catch (Exception ex) { JOptionPane.showMessageDialog(dialog, "Profil konnte nicht gespeichert werden: " + ex.getMessage()); }
        });
        JButton applyButton = new JButton("Nur für " + colorName + " übernehmen");
        applyButton.addActionListener(e -> {
            try { setWeightsFor(color, readWeightSpinners(spinners, centerPolicyBox, diagonalPolicyBox)); dialog.dispose();
                analysis.setText("Evaluierungsprofil " + colorName + " übernommen.\nSchwarz: " + blackWeights + "\nWeiß: " + whiteWeights);
                refresh("Strategieprofil " + colorName + " aktualisiert.");
            } catch (Exception ex) { JOptionPane.showMessageDialog(dialog, "Ungültige Gewichtung: " + ex.getMessage()); }
        });
        JButton cancelButton = new JButton("Abbrechen"); cancelButton.addActionListener(e -> dialog.dispose());
        JPanel buttons = new JPanel(new GridLayout(0, 3, 5, 5));
        buttons.add(randomButton); buttons.add(standardButton); buttons.add(loadButton);
        buttons.add(saveButton); buttons.add(applyButton); buttons.add(cancelButton);
        body.add(buttons, BorderLayout.NORTH);
        dialog.setContentPane(body); dialog.pack(); dialog.setLocationRelativeTo(this); dialog.setVisible(true);
    }

    private static void setWeightSpinners(JSpinner[] s, JCheckBox centerPolicy, JCheckBox diagonalPolicy, EvaluationWeights w) {
        double[] v = {w.area(), w.liberties(), w.captures(), w.centrality(), w.connectivity(), w.atariRisk(), w.isolationRisk(),
                w.openingCenter(), w.diagonalSpacing()};
        for (int i = 0; i < s.length; i++) s[i].setValue(v[i]);
        centerPolicy.setSelected(w.centralOpeningPolicy());
        diagonalPolicy.setSelected(w.diagonalSpacingPolicy());
    }
    private static EvaluationWeights readWeightSpinners(JSpinner[] s, JCheckBox centerPolicy, JCheckBox diagonalPolicy) {
        return new EvaluationWeights(((Number)s[0].getValue()).doubleValue(), ((Number)s[1].getValue()).doubleValue(),
                ((Number)s[2].getValue()).doubleValue(), ((Number)s[3].getValue()).doubleValue(),
                ((Number)s[4].getValue()).doubleValue(), ((Number)s[5].getValue()).doubleValue(),
                ((Number)s[6].getValue()).doubleValue(), ((Number)s[7].getValue()).doubleValue(),
                ((Number)s[8].getValue()).doubleValue(), centerPolicy.isSelected(), diagonalPolicy.isSelected());
    }

    private void showTournamentDialog() {
        if (aiThinking || analyzing || (tournamentWorker != null && !tournamentWorker.isDone())) {
            JOptionPane.showMessageDialog(this, "Bitte laufende KI-Berechnung oder ein anderes Turnier zuerst abschließen.");
            return;
        }
        JSpinner pairs = new JSpinner(new SpinnerNumberModel(1, 1, 25, 1));
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 6));
        form.add(new JLabel("Hin-/Rückspiel-Paare:")); form.add(pairs);
        form.add(new JLabel("Brett:")); form.add(new JLabel(engine.rows() + "×" + engine.cols()));
        form.add(new JLabel("Komi:")); form.add(new JLabel(Double.toString(engine.komi())));
        form.add(new JLabel("Suchverfahren:")); form.add(new JLabel(algorithmBox.getSelectedItem().toString()));
        form.add(new JLabel("Hinweis:")); form.add(new JLabel("MaxN berücksichtigt getrennte Nutzenprofile."));
        form.add(new JLabel("Tiefe / Zeit:")); form.add(new JLabel(depthSpinner.getValue() + " / " + timeSpinner.getValue() + " ms je Zug"));
        form.add(new JLabel("Profil A:")); form.add(new JLabel("Schwarz-Profil"));
        form.add(new JLabel("Profil B:")); form.add(new JLabel("Weiß-Profil"));
        int choice = JOptionPane.showConfirmDialog(this, form,
                "KI-Turnier — A gegen B mit Farbtausch", JOptionPane.OK_CANCEL_OPTION, JOptionPane.INFORMATION_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) return;
        int pairCount = (Integer)pairs.getValue();
        aiTimer.stop();
        lastTournamentResult = null;
        TournamentConfig config = new TournamentConfig(engine.rows(), engine.cols(), engine.komi(), pairCount,
                (Integer)depthSpinner.getValue(), ((Number)timeSpinner.getValue()).longValue(), algorithmBox.getSelectedIndex() == 0,
                algorithmBox.getSelectedIndex() == 2, blackWeights, whiteWeights);
        analysis.setText("Turnier läuft: " + pairCount + " Hin-/Rückspiel-Paare, insgesamt " + (pairCount * 2) + " Partien.\n" +
                "Profil A erhält zuerst Schwarz, danach Weiß. Profile werden pro KI-Zug separat verwendet.");
        status.setText("KI-Strategieturnier läuft im Hintergrund …");
        tournamentWorker = new javax.swing.SwingWorker<>() {
            @Override protected TournamentResult doInBackground() { return runPairedTournament(config); }
            @Override protected void done() {
                if (isCancelled()) return;
                try {
                    TournamentResult result = get(); lastTournamentResult = result; analysis.setText(formatTournament(result));
                    status.setText("Turnier abgeschlossen: A " + result.profileAWins() + " – B " + result.profileBWins() +
                            " – Remis " + result.draws());
                    maybeScheduleAi();
                } catch (Exception ex) { analysis.setText("Turnierfehler: " + ex.getMessage()); status.setText("Turnier fehlgeschlagen."); }
            }
        };
        tournamentWorker.execute();
    }

    private void exportLastTournament() {
        if (lastTournamentResult == null) {
            JOptionPane.showMessageDialog(this, "Noch kein Turnierergebnis vorhanden.");
            return;
        }
        JFileChooser chooser = new JFileChooser(); chooser.setSelectedFile(Path.of("matrixgame-go-tournament.csv").toFile());
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                writeTournamentCsv(lastTournamentResult, chooser.getSelectedFile().toPath());
                JOptionPane.showMessageDialog(this, "Turnierergebnis exportiert: " + chooser.getSelectedFile());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "CSV-Export fehlgeschlagen: " + ex.getMessage());
            }
        }
    }

    private void showScore() { JOptionPane.showMessageDialog(this,scoreText(engine.score()),"Gebietswertung",JOptionPane.INFORMATION_MESSAGE); }
    private void showFinalScore() { refresh("Spiel beendet: " + engine.score().winner()); showScore(); }
    private String scoreText(Score s) {
        return "Schwarz: " + s.blackPoints() + " (Steine " + s.blackStones() + " + Gebiet " + s.blackTerritory() + ")\n"+
               "Weiß: " + s.whitePoints() + " + Komi " + s.komi() + " (Steine " + s.whiteStones() + " + Gebiet " + s.whiteTerritory() + ")\n"+
               "Neutrale Punkte: " + s.neutral() + "\nErgebnis: " + s.winner();
    }
    private void refresh(String message) {
        int legal=0;
        for(int r=0;r<engine.rows();r++)for(int c=0;c<engine.cols();c++) {
            int v=engine.at(r,c); cells[r][c].setText(v==BLACK?"●":v==WHITE?"○":"");
            cells[r][c].setForeground(v==BLACK?Color.BLACK:Color.WHITE);
            boolean allowed=!engine.isFinished()&&v==EMPTY&&engine.isLegal(r,c);
            cells[r][c].setEnabled(allowed&&!isAi(engine.toMove()));
            cells[r][c].setBackground(v==EMPTY?(allowed?new Color(232,207,157):new Color(185,174,151)):new Color(222,183,112));
            if(allowed)legal++;
        }
        status.setText(engine.isFinished()?"Spiel beendet":"Am Zug: "+(engine.toMove()==BLACK?"Schwarz ●":"Weiß ○")+
                " | Legale Setzzüge: "+legal+" | Pass möglich");
        info.setText(message+" | Gefangene: Schwarz "+engine.capturesBy(BLACK)+" – Weiß "+engine.capturesBy(WHITE)+
                " | Pässe: "+engine.consecutivePasses()+" | "+engine.rows()+"×"+engine.cols()+" | Komi "+engine.komi());
    }

    private static int testCount;
    private static void test(boolean condition,String name) { if(!condition)throw new AssertionError(name); testCount++; }
    private static boolean inCentralBandForTest(int index, int size) { return index >= (size - 1) / 2 && index <= size / 2; }

    public static void selfTest() {
        testCount=0;
        Engine e=new Engine(3,3,0.5); test(e.toMove()==BLACK,"black starts");
        test(e.play(1,1).legal(),"first move legal"); test(!e.play(1,1).legal(),"occupied point rejected");
        test(e.toMove()==WHITE,"turn alternates");
        Engine p=new Engine(2,3,0.5); p.pass(); test(p.consecutivePasses()==1&&!p.isFinished(),"one pass continues");
        p.pass(); test(p.isFinished(),"two passes end game");
        Engine empty=new Engine(3,4,0.5); Score es=empty.score(); test(es.neutral()==12&&es.blackPoints()==0&&es.whitePoints()==0,"empty rectangular board neutral");
        test(new Engine(2,2,0.0).rows()==2&&new Engine(2,3,0.0).cols()==3,"small rectangular dimensions");
        test(new Engine(9,13,6.5).komi()==6.5,"configurable komi");
        int[][] surrounded={{BLACK,BLACK,BLACK},{BLACK,WHITE,BLACK},{BLACK,BLACK,BLACK}};
        test(Engine.libertiesFor(surrounded,1,1).isEmpty(),"surrounded group has no liberties");
        Engine cap=new Engine(3,3,0.5); cap.play(0,0); cap.play(0,1); cap.play(0,2); cap.play(2,2);
        MoveResult cr=cap.play(1,1); test(cr.legal()&&cr.captured()==1&&cap.at(0,1)==EMPTY,"single stone capture");
        Engine suicide=new Engine(5,5,0.5);
        test(suicide.play(0,0).legal(),"suicide test setup B1");
        test(suicide.play(1,2).legal(),"suicide test setup W1");
        test(suicide.play(0,4).legal(),"suicide test setup B2");
        test(suicide.play(2,1).legal(),"suicide test setup W2");
        test(suicide.play(4,0).legal(),"suicide test setup B3");
        test(suicide.play(2,3).legal(),"suicide test setup W3");
        test(suicide.play(4,4).legal(),"suicide test setup B4");
        test(suicide.play(3,2).legal(),"suicide test setup W4");
        test(!suicide.isLegal(2,2),"true suicide is rejected");
        test(!new Engine(3,3,0.5).isFinished(),"fresh game unfinished");
        Engine cloneSource=new Engine(3,3,0.5); cloneSource.play(0,0); Engine clone=cloneSource.copy();
        test(clone.toMove()==cloneSource.toMove()&&clone.at(0,0)==BLACK,"copy preserves state");
        Engine centerStone = new Engine(5,5,0.5); centerStone.play(2,2);
        Engine cornerStone = new Engine(5,5,0.5); cornerStone.play(0,0);
        test(AlphaBetaBot.centralitySignal(centerStone, BLACK) > AlphaBetaBot.centralitySignal(cornerStone, BLACK),
                "central placement has higher safe-layer signal than corner placement");
        Engine connected = new Engine(5,5,0.5); connected.play(2,1); connected.play(0,0); connected.play(2,2);
        test(AlphaBetaBot.connectivitySignal(connected, BLACK) == 1, "adjacent own stones produce connected-formation signal");
        Engine exposed = new Engine(3,3,0.5); exposed.play(1,1); exposed.play(0,1); exposed.play(2,2); exposed.play(1,0);
        test(AlphaBetaBot.atariRiskSignal(exposed, BLACK) > 0.0, "enemy contact with a two-liberty group is detected as risk");
        test(AlphaBetaBot.isolationRiskSignal(exposed, BLACK) > 0.0, "isolated single stone under enemy contact is penalized");
        EvaluationWeights defaults = EvaluationWeights.defaults();
        test(defaults.randomized(12345L).equals(defaults.randomized(12345L)), "random weight profile is reproducible with its seed");
        test(!defaults.equals(defaults.randomized(12345L)), "random profile changes at least some coefficients");
        try {
            Path profile = Files.createTempFile("matrixgame-go-weights", ".properties");
            defaults.randomized(777L).save(profile);
            test(EvaluationWeights.load(profile).equals(defaults.randomized(777L)), "weight profile save/load round trip");
            EvaluationWeights freeProfile = new EvaluationWeights(100,2.5,1.5,1.25,0.45,2.8,1.0,35,45,false,false);
            freeProfile.save(profile);
            test(EvaluationWeights.load(profile).equals(freeProfile), "opening-policy switches persist independently in profiles");
            Files.deleteIfExists(profile);
        } catch (IOException ex) { throw new AssertionError("weight profile persistence", ex); }
        Engine openingStart = new Engine(4,4,0.5);
        test(policyCandidateMoves(openingStart, defaults).size() == 4, "central opening policy restricts 4x4 first candidates to central 2x2");
        EvaluationWeights freeOpening = new EvaluationWeights(100,2.5,1.5,1.25,0.45,2.8,1.0,35,45,false,false);
        test(policyCandidateMoves(openingStart, freeOpening).size() == openingStart.legalMoves().size(),
                "opening candidate filters can be disabled independently in a profile");
        Engine openingCenter = openingStart.copy(); openingCenter.play(1,1);
        Engine openingCorner = openingStart.copy(); openingCorner.play(0,0);
        test(AlphaBetaBot.openingCenterSignal(openingCenter, BLACK) == 1 && AlphaBetaBot.openingCenterSignal(openingCorner, BLACK) == 0,
                "4x4 opening strongly distinguishes central band from corner");
        Engine diagonalOpening = new Engine(4,4,0.5); diagonalOpening.play(1,1);
        test(policyCandidateMoves(diagonalOpening, defaults).size() == 1, "diagonal opening policy selects the opposite central point on 4x4");
        test(policyCandidateMoves(diagonalOpening, freeOpening).size() == diagonalOpening.legalMoves().size(),
                "diagonal opening candidate filter can be disabled by the other profile");
        diagonalOpening.play(2,2);
        Engine orthogonalOpening = new Engine(4,4,0.5); orthogonalOpening.play(1,1); orthogonalOpening.play(1,2);
        test(AlphaBetaBot.diagonalSpacingSignal(diagonalOpening, WHITE) > AlphaBetaBot.diagonalSpacingSignal(orthogonalOpening, WHITE),
                "diagonal opening gap preferred over orthogonal enemy contact");
        SearchConfig openingConfig = new SearchConfig(3, 5000, true, defaults);
        SearchResult openingBlack = new AlphaBetaBot().choose(new Engine(4,4,0.5), openingConfig);
        test(inCentralBandForTest(openingBlack.bestMove().row(),4) && inCentralBandForTest(openingBlack.bestMove().col(),4),
                "4x4 AI opening selects central 2x2 band");
        Engine afterBlackOpening = new Engine(4,4,0.5);
        afterBlackOpening.play(openingBlack.bestMove().row(), openingBlack.bestMove().col());
        SearchResult openingWhite = new AlphaBetaBot().choose(afterBlackOpening, openingConfig);
        int drOpening = Math.abs(openingWhite.bestMove().row() - openingBlack.bestMove().row());
        int dcOpening = Math.abs(openingWhite.bestMove().col() - openingBlack.bestMove().col());
        test(drOpening == 1 && dcOpening == 1, "4x4 Alpha-Beta depth-3 reply chooses diagonally opposite central point");
        Engine retainedOpening = afterBlackOpening.copy();
        retainedOpening.play(0,0);
        test(AlphaBetaBot.openingCenterSignal(retainedOpening, BLACK) == 1
                        && AlphaBetaBot.diagonalSpacingSignal(retainedOpening, WHITE) == 1,
                "opening preference history persists beyond the second ply");
        EvaluationWeights zeroProfile = new EvaluationWeights(0,0,0,0,0,0,0,0,0,false,false);
        test(AlphaBetaBot.evaluate(centerStone, BLACK, zeroProfile) == 0.0,
                "zero-weight profile disables all heuristic feature calculations cleanly");
        EvaluationBreakdown breakdown = AlphaBetaBot.evaluateBreakdown(centerStone, BLACK, defaults);
        test(Math.abs(breakdown.total() - AlphaBetaBot.evaluate(centerStone, BLACK, defaults)) < 0.000001,
                "evaluation breakdown sums to search evaluation");
        SearchResult small=new AlphaBetaBot().choose(new Engine(2,2,0.5),new SearchConfig(3,500,true));
        test(small.bestMove()!=null&&small.nodes()>0&&small.completedDepth()>=1,"search returns a legal recommendation");
        test(new AlphaBetaBot().choose(new Engine(2,3,0.5),new SearchConfig(2,1000,true)).bestMove()!=null,"search supports 2x3");
        SearchResult pruned=new AlphaBetaBot().choose(new Engine(3,3,0.5),new SearchConfig(3,5000,true));
        SearchResult plain=new AlphaBetaBot().choose(new Engine(3,3,0.5),new SearchConfig(3,5000,false));
        test(pruned.completedDepth()==3&&plain.completedDepth()==3,"both search modes complete same test depth");
        test(Math.abs(pruned.scoreForRoot()-plain.scoreForRoot())<0.0001,"alpha-beta and minimax return same root value");
        test(pruned.nodes()<=plain.nodes(),"alpha-beta expands no more nodes than plain minimax");
        TournamentConfig tournamentConfig = new TournamentConfig(2,2,0.5,1,1,50,true,true,defaults,defaults.randomized(12));
        TournamentResult tournament = runPairedTournament(tournamentConfig);
        test(maxNConfigForLeg(tournamentConfig, true).blackWeights().equals(tournamentConfig.profileA())
                        && maxNConfigForLeg(tournamentConfig, true).whiteWeights().equals(tournamentConfig.profileB()),
                "first tournament leg maps profile A to Black and B to White");
        test(maxNConfigForLeg(tournamentConfig, false).blackWeights().equals(tournamentConfig.profileB())
                        && maxNConfigForLeg(tournamentConfig, false).whiteWeights().equals(tournamentConfig.profileA()),
                "return tournament leg swaps MaxN profiles with the colours");
        test(tournament.games().size()==2,"paired tournament plays both color assignments");
        test(tournament.games().get(0).profileAIsBlack()&&!tournament.games().get(1).profileAIsBlack(),
                "return leg swaps profile colors");
        test(tournament.profileAWins()+tournament.profileBWins()+tournament.draws()==2,
                "paired tournament accounts for every result");
        try {
            Path csvPath = Files.createTempFile("matrixgame-go-tournament", ".csv");
            writeTournamentCsv(tournament, csvPath);
            String csv = Files.readString(csvPath, java.nio.charset.StandardCharsets.UTF_8);
            test(csv.contains("profileAColor;winnerProfile") && csv.contains("Black") && csv.contains("White"),
                    "paired tournament CSV includes metadata and both colour assignments");
            Files.deleteIfExists(csvPath);
        } catch (IOException ex) { throw new AssertionError("tournament csv export", ex); }
        MaxNSearchResult maxN = new MaxNBot().choose(new Engine(4,4,0.5),
                new MaxNSearchConfig(3,5000,defaults,defaults));
        test(maxN.bestMove()!=null && inCentralBandForTest(maxN.bestMove().row(),4)
                        && inCentralBandForTest(maxN.bestMove().col(),4),
                "MaxN 4x4 opening chooses centre at depth 3");
        Engine maxNReply = new Engine(4,4,0.5); maxNReply.play(maxN.bestMove().row(),maxN.bestMove().col());
        MaxNSearchResult maxNWhite = new MaxNBot().choose(maxNReply,
                new MaxNSearchConfig(3,5000,defaults,defaults));
        test(Math.abs(maxNWhite.bestMove().row()-maxN.bestMove().row())==1
                        && Math.abs(maxNWhite.bestMove().col()-maxN.bestMove().col())==1,
                "MaxN 4x4 second profile answers diagonally across centre at depth 3");
        System.out.println("MatrixgameGo self-test: "+testCount+" assertions passed.");
    }

    public static void main(String[] args) {
        if(args.length>0&&args[0].equals("--self-test")){selfTest();return;}
        SwingUtilities.invokeLater(()->new MatrixgameGo().setVisible(true));
    }
}