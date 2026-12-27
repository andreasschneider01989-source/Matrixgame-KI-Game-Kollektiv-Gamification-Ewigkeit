package matrixgame.go;

import matrixgame.strategy.GameDefinition;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

/**
 * Compact immutable-state Go-inspired engine for 2..N players.
 * v0.1 rules: orthogonal groups/liberties, simultaneous capture of every
 * adjacent opponent group with zero liberties (including several colours),
 * suicide forbidden, positional superko on placements, pass-cycle end,
 * and area scoring. This is a declared multi-colour variant, not tournament Go.
 */
public final class MultiplayerGo implements GameDefinition<MultiplayerGo.GoState, MultiplayerGo.GoAction> {
    public static final int EMPTY = 0;

    public record GoAction(int row, int column, boolean pass) {
        public GoAction {
            if (pass) {
                if (row != -1 || column != -1) throw new IllegalArgumentException("Pass uses -1,-1.");
            } else if (row < 0 || column < 0) {
                throw new IllegalArgumentException("Play coordinates must be non-negative.");
            }
        }
        public static GoAction play(int row, int column) { return new GoAction(row, column, false); }
        public static GoAction passTurn() { return new GoAction(-1, -1, true); }
    }

    public static final class GoState {
        private final int boardSize;
        private final int playerCount;
        private final int[] cells;
        private final int currentPlayer;
        private final int consecutivePasses;
        private final int moveNumber;
        private final Set<String> positionHistory;

        private GoState(int boardSize, int playerCount, int[] cells, int currentPlayer,
                        int consecutivePasses, int moveNumber, Set<String> positionHistory) {
            this.boardSize = boardSize;
            this.playerCount = playerCount;
            this.cells = cells.clone();
            this.currentPlayer = currentPlayer;
            this.consecutivePasses = consecutivePasses;
            this.moveNumber = moveNumber;
            this.positionHistory = Set.copyOf(positionHistory);
        }
        public int boardSize() { return boardSize; }
        public int playerCount() { return playerCount; }
        public int currentPlayer() { return currentPlayer; }
        public int consecutivePasses() { return consecutivePasses; }
        public int moveNumber() { return moveNumber; }
        public int stoneAt(int row, int column) {
            if (row < 0 || row >= boardSize || column < 0 || column >= boardSize) {
                throw new IndexOutOfBoundsException("Coordinate outside board.");
            }
            return cells[row * boardSize + column];
        }
        public int[] copyBoard() { return cells.clone(); }
    }

    private record Group(List<Integer> stones, int liberties) { }
    private record Region(List<Integer> cells, Set<Integer> borderingPlayers) { }

    private final int boardSize;
    private final int playerCount;
    private final int maxMoves;
    private final double[] komi;

    public MultiplayerGo(int boardSize, int playerCount) {
        this(boardSize, playerCount, zeroKomi(playerCount), Math.max(1, boardSize * boardSize * 2));
    }

    public MultiplayerGo(int boardSize, int playerCount, double[] komi, int maxMoves) {
        if (boardSize < 2 || boardSize > 25) throw new IllegalArgumentException("boardSize must be in [2,25].");
        if (playerCount < 2 || playerCount > 8) throw new IllegalArgumentException("playerCount must be in [2,8].");
        if (maxMoves < 1) throw new IllegalArgumentException("maxMoves must be positive.");
        if (komi == null || komi.length != playerCount) {
            throw new IllegalArgumentException("One komi value is required per player.");
        }
        for (double value : komi) {
            if (!Double.isFinite(value)) throw new IllegalArgumentException("Komi values must be finite.");
        }
        this.boardSize = boardSize;
        this.playerCount = playerCount;
        this.komi = komi.clone();
        this.maxMoves = maxMoves;
    }

    private static double[] zeroKomi(int players) {
        if (players < 0) return new double[0];
        return new double[players];
    }

    public GoState createInitialState() {
        int[] cells = new int[boardSize * boardSize];
        return new GoState(boardSize, playerCount, cells, 0, 0, 0, Set.of(boardKey(cells)));
    }

    /** Loads an editor/puzzle position. Stones are 0 for empty and 1..N for players. */
    public GoState fromPosition(int[] cells, int currentPlayer) {
        if (cells == null || cells.length != boardSize * boardSize) {
            throw new IllegalArgumentException("Board array length must equal boardSize squared.");
        }
        if (currentPlayer < 0 || currentPlayer >= playerCount) {
            throw new IllegalArgumentException("Invalid current player.");
        }
        int[] copy = cells.clone();
        for (int stone : copy) {
            if (stone < EMPTY || stone > playerCount) {
                throw new IllegalArgumentException("Stone value must be 0..playerCount.");
            }
        }
        boolean[] visited = new boolean[copy.length];
        for (int i = 0; i < copy.length; i++) {
            if (copy[i] != EMPTY && !visited[i]) {
                Group group = findGroup(copy, i, visited);
                if (group.liberties() == 0) {
                    throw new IllegalArgumentException("Puzzle position has a group without liberties.");
                }
            }
        }
        return new GoState(boardSize, playerCount, copy, currentPlayer, 0, 0, Set.of(boardKey(copy)));
    }

    @Override public int playerCount() { return playerCount; }

    @Override public int currentPlayer(GoState state) {
        requireCompatible(state);
        return state.currentPlayer;
    }

    @Override public List<GoAction> legalActions(GoState state) {
        requireCompatible(state);
        if (isTerminal(state)) return List.of();
        List<GoAction> actions = new ArrayList<>();
        for (int row = 0; row < boardSize; row++) {
            for (int column = 0; column < boardSize; column++) {
                if (state.cells[row * boardSize + column] == EMPTY) {
                    GoAction action = GoAction.play(row, column);
                    try {
                        apply(state, action);
                        actions.add(action);
                    } catch (IllegalArgumentException ignored) {
                        // Reject suicide and positional-superko moves.
                    }
                }
            }
        }
        actions.add(GoAction.passTurn());
        return List.copyOf(actions);
    }

    @Override public GoState apply(GoState state, GoAction action) {
        requireCompatible(state);
        Objects.requireNonNull(action, "action");
        if (isTerminal(state)) throw new IllegalArgumentException("Cannot play after terminal state.");

        int nextPlayer = (state.currentPlayer + 1) % playerCount;
        if (action.pass()) {
            return new GoState(boardSize, playerCount, state.cells, nextPlayer,
                    state.consecutivePasses + 1, state.moveNumber + 1, state.positionHistory);
        }
        if (action.row() >= boardSize || action.column() >= boardSize) {
            throw new IllegalArgumentException("Move is outside the board.");
        }
        int playedIndex = action.row() * boardSize + action.column();
        if (state.cells[playedIndex] != EMPTY) throw new IllegalArgumentException("Intersection is occupied.");

        int[] next = state.cells.clone();
        int ownStone = state.currentPlayer + 1;
        next[playedIndex] = ownStone;
        boolean[] checked = new boolean[next.length];
        Set<Integer> captured = new LinkedHashSet<>();

        for (int neighbour : neighbours(playedIndex)) {
            int stone = next[neighbour];
            if (stone == EMPTY || stone == ownStone || checked[neighbour]) continue;
            Group adjacentGroup = findGroup(next, neighbour, checked);
            if (adjacentGroup.liberties() == 0) captured.addAll(adjacentGroup.stones());
        }
        for (int capturedIndex : captured) next[capturedIndex] = EMPTY;

        boolean[] ownVisited = new boolean[next.length];
        Group ownGroup = findGroup(next, playedIndex, ownVisited);
        if (ownGroup.liberties() == 0) {
            throw new IllegalArgumentException("Suicide is forbidden in this ruleset.");
        }

        String newPositionKey = boardKey(next);
        if (state.positionHistory.contains(newPositionKey)) {
            throw new IllegalArgumentException("Positional superko: board position already occurred.");
        }
        Set<String> history = new HashSet<>(state.positionHistory);
        history.add(newPositionKey);
        return new GoState(boardSize, playerCount, next, nextPlayer, 0,
                state.moveNumber + 1, history);
    }

    @Override public boolean isTerminal(GoState state) {
        requireCompatible(state);
        if (state.consecutivePasses >= playerCount || state.moveNumber >= maxMoves) return true;
        for (int stone : state.cells) if (stone == EMPTY) return false;
        return true;
    }

    /** Area scoring: stones + empty regions bordered by exactly one colour + komi. */
    public List<Double> score(GoState state) {
        requireCompatible(state);
        double[] scores = new double[playerCount];
        for (int stone : state.cells) if (stone > EMPTY) scores[stone - 1] += 1.0;

        boolean[] visited = new boolean[state.cells.length];
        for (int i = 0; i < state.cells.length; i++) {
            if (state.cells[i] != EMPTY || visited[i]) continue;
            Region region = findEmptyRegion(state.cells, i, visited);
            if (region.borderingPlayers().size() == 1) {
                int owner = region.borderingPlayers().iterator().next();
                scores[owner - 1] += region.cells().size();
            }
        }
        List<Double> result = new ArrayList<>(playerCount);
        for (int p = 0; p < playerCount; p++) result.add(scores[p] + komi[p]);
        return List.copyOf(result);
    }

    @Override public double[] utilityVector(GoState state) {
        List<Double> values = score(state);
        double[] result = new double[values.size()];
        for (int i = 0; i < values.size(); i++) result[i] = values.get(i);
        return result;
    }

    @Override public String stateKey(GoState state) {
        requireCompatible(state);
        List<String> history = new ArrayList<>(state.positionHistory);
        history.sort(String::compareTo);
        return boardKey(state.cells) + "|p=" + state.currentPlayer
                + "|pass=" + state.consecutivePasses
                + "|moves=" + state.moveNumber
                + "|history=" + String.join(",", history);
    }

    @Override public String actionKey(GoAction action) {
        if (action.pass()) return "ZZ_PASS";
        return String.format("%03d:%03d", action.row(), action.column());
    }

    private Region findEmptyRegion(int[] board, int start, boolean[] visited) {
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        List<Integer> region = new ArrayList<>();
        Set<Integer> borders = new TreeSet<>();
        queue.add(start);
        visited[start] = true;
        while (!queue.isEmpty()) {
            int cell = queue.removeFirst();
            region.add(cell);
            for (int neighbour : neighbours(cell)) {
                int stone = board[neighbour];
                if (stone == EMPTY && !visited[neighbour]) {
                    visited[neighbour] = true;
                    queue.addLast(neighbour);
                } else if (stone != EMPTY) {
                    borders.add(stone);
                }
            }
        }
        return new Region(List.copyOf(region), Set.copyOf(borders));
    }

    private Group findGroup(int[] board, int start, boolean[] visited) {
        int colour = board[start];
        if (colour == EMPTY) return new Group(List.of(), 0);
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        List<Integer> stones = new ArrayList<>();
        boolean[] libertiesSeen = new boolean[board.length];
        int liberties = 0;
        queue.add(start);
        visited[start] = true;
        while (!queue.isEmpty()) {
            int cell = queue.removeFirst();
            stones.add(cell);
            for (int neighbour : neighbours(cell)) {
                if (board[neighbour] == EMPTY) {
                    if (!libertiesSeen[neighbour]) {
                        libertiesSeen[neighbour] = true;
                        liberties++;
                    }
                } else if (board[neighbour] == colour && !visited[neighbour]) {
                    visited[neighbour] = true;
                    queue.addLast(neighbour);
                }
            }
        }
        return new Group(List.copyOf(stones), liberties);
    }

    private int[] neighbours(int index) {
        int row = index / boardSize;
        int column = index % boardSize;
        int[] scratch = new int[4];
        int count = 0;
        if (row > 0) scratch[count++] = index - boardSize;
        if (row + 1 < boardSize) scratch[count++] = index + boardSize;
        if (column > 0) scratch[count++] = index - 1;
        if (column + 1 < boardSize) scratch[count++] = index + 1;
        return Arrays.copyOf(scratch, count);
    }

    private String boardKey(int[] board) {
        StringBuilder builder = new StringBuilder(board.length);
        for (int stone : board) builder.append((char) ('0' + stone));
        return builder.toString();
    }

    private void requireCompatible(GoState state) {
        Objects.requireNonNull(state, "state");
        if (state.boardSize != boardSize || state.playerCount != playerCount) {
            throw new IllegalArgumentException("State belongs to a different Go ruleset.");
        }
    }
}