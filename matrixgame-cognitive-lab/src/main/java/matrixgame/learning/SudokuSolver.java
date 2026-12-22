package matrixgame.learning;

/** 9x9 Sudoku solver using candidate filtering and MRV backtracking. */
public final class SudokuSolver {
    private SudokuSolver() { }
    public static final class Result {
        private final boolean solvable;
        private final int solutionsFound;
        private final int[][] solution;
        private Result(boolean solvable, int count, int[][] solution) {
            this.solvable = solvable; this.solutionsFound = count; this.solution = copy(solution);
        }
        public boolean solvable() { return solvable; }
        /** Count is capped at two: 0 none, 1 unique in this search, 2 at least two. */
        public int solutionsFound() { return solutionsFound; }
        public int[][] solution() { return copy(solution); }
    }

    public static Result solve(int[][] puzzle) {
        validateShapeAndValues(puzzle);
        if (!isValid(puzzle)) return new Result(false, 0, new int[9][9]);
        int[][] working = copy(puzzle);
        SearchState state = new SearchState();
        search(working, state);
        return new Result(state.count > 0, state.count, state.first == null ? new int[9][9] : state.first);
    }

    public static boolean isValid(int[][] board) {
        try { validateShapeAndValues(board); } catch (IllegalArgumentException ex) { return false; }
        for (int r = 0; r < 9; r++) for (int c = 0; c < 9; c++) {
            int value = board[r][c]; if (value == 0) continue;
            board[r][c] = 0;
            boolean allowed = (candidateMask(board, r, c) & (1 << value)) != 0;
            board[r][c] = value;
            if (!allowed) return false;
        }
        return true;
    }

    private static void search(int[][] board, SearchState state) {
        if (state.count >= 2) return;
        int br = -1, bc = -1, bm = 0, best = 10;
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (board[r][c] != 0) continue;
                int mask = candidateMask(board, r, c), count = Integer.bitCount(mask);
                if (count == 0) return;
                if (count < best) { best = count; br = r; bc = c; bm = mask; if (count == 1) break; }
            }
            if (best == 1) break;
        }
        if (br == -1) { state.count++; if (state.first == null) state.first = copy(board); return; }
        for (int value = 1; value <= 9 && state.count < 2; value++) {
            if ((bm & (1 << value)) == 0) continue;
            board[br][bc] = value; search(board, state); board[br][bc] = 0;
        }
    }

    private static int candidateMask(int[][] board, int row, int col) {
        int used = 0;
        for (int i = 0; i < 9; i++) { used |= 1 << board[row][i]; used |= 1 << board[i][col]; }
        int r0 = row / 3 * 3, c0 = col / 3 * 3;
        for (int r = r0; r < r0 + 3; r++) for (int c = c0; c < c0 + 3; c++) used |= 1 << board[r][c];
        return 0x3FE & ~used;
    }
    private static void validateShapeAndValues(int[][] board) {
        if (board == null || board.length != 9) throw new IllegalArgumentException("Sudoku must have 9 rows");
        for (int[] row : board) {
            if (row == null || row.length != 9) throw new IllegalArgumentException("Each row must have 9 cells");
            for (int value : row) if (value < 0 || value > 9) throw new IllegalArgumentException("Cell values must be in [0,9]");
        }
    }
    private static int[][] copy(int[][] board) {
        if (board == null) return new int[0][0];
        int[][] result = new int[board.length][];
        for (int i = 0; i < board.length; i++) result[i] = board[i].clone();
        return result;
    }
    private static final class SearchState { int count; int[][] first; }
}
