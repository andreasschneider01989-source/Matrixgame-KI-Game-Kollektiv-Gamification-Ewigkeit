package matrixgame.learning.quest;

/** Mutable game board with immutable puzzle clues and a known solution for scoring. */
public final class SudokuBoard {
    private final int[][] puzzle;
    private final int[][] solution;
    private final int[][] values;

    public SudokuBoard(int[][] puzzle, int[][] solution) {
        validateShape(puzzle, "puzzle");
        validateShape(solution, "solution");
        this.puzzle = copy(puzzle);
        this.solution = copy(solution);
        validateSolution(this.solution);
        values = copy(puzzle);
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (this.puzzle[r][c] != 0 && this.puzzle[r][c] != this.solution[r][c]) {
                    throw new IllegalArgumentException("Puzzle clue does not match solution at row " + r + ", column " + c);
                }
            }
        }
    }

    public int valueAt(int row, int col) { checkCell(row, col); return values[row][col]; }
    public boolean isGiven(int row, int col) { checkCell(row, col); return puzzle[row][col] != 0; }
    public int[][] valuesCopy() { return copy(values); }
    public int[][] puzzleCopy() { return copy(puzzle); }
    public int[][] solutionCopy() { return copy(solution); }

    public void setCell(int row, int col, int value) {
        checkCell(row, col);
        if (value < 0 || value > 9) throw new IllegalArgumentException("Cell value must be in [0,9]");
        if (isGiven(row, col)) throw new IllegalArgumentException("Given clues cannot be changed");
        values[row][col] = value;
    }

    public void restore(int[][] savedValues) {
        validateShape(savedValues, "savedValues");
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (puzzle[r][c] != 0 && savedValues[r][c] != puzzle[r][c]) {
                    throw new IllegalArgumentException("Cannot overwrite a given clue");
                }
                if (savedValues[r][c] < 0 || savedValues[r][c] > 9) throw new IllegalArgumentException("Cell value must be in [0,9]");
            }
        }
        for (int r = 0; r < 9; r++) System.arraycopy(savedValues[r], 0, values[r], 0, 9);
    }

    public boolean isSolved() {
        for (int r = 0; r < 9; r++) for (int c = 0; c < 9; c++) if (values[r][c] != solution[r][c]) return false;
        return true;
    }

    private static void validateShape(int[][] board, String label) {
        if (board == null || board.length != 9) throw new IllegalArgumentException(label + " must have 9 rows");
        for (int[] row : board) {
            if (row == null || row.length != 9) throw new IllegalArgumentException(label + " rows must have 9 columns");
            for (int value : row) if (value < 0 || value > 9) throw new IllegalArgumentException(label + " values must be in [0,9]");
        }
    }

    private static void validateSolution(int[][] board) {
        for (int r = 0; r < 9; r++) {
            boolean[] row = new boolean[10], col = new boolean[10];
            for (int c = 0; c < 9; c++) {
                int rv = board[r][c], cv = board[c][r];
                if (rv == 0 || cv == 0 || row[rv] || col[cv]) throw new IllegalArgumentException("Solution must be a complete valid Sudoku");
                row[rv] = true; col[cv] = true;
            }
        }
        for (int br = 0; br < 3; br++) for (int bc = 0; bc < 3; bc++) {
            boolean[] seen = new boolean[10];
            for (int r = br * 3; r < br * 3 + 3; r++) for (int c = bc * 3; c < bc * 3 + 3; c++) {
                int v = board[r][c];
                if (seen[v]) throw new IllegalArgumentException("Solution must have valid 3x3 boxes");
                seen[v] = true;
            }
        }
    }

    private static int[][] copy(int[][] source) {
        int[][] result = new int[source.length][];
        for (int i = 0; i < source.length; i++) result[i] = source[i].clone();
        return result;
    }
    private static void checkCell(int row, int col) {
        if (row < 0 || row >= 9 || col < 0 || col >= 9) throw new IndexOutOfBoundsException("Cell coordinates must be in [0,8]");
    }
}
