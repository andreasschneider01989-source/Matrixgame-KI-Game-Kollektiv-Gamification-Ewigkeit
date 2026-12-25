package matrixgame.learning.quest;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Sudoku-specific facts and point rules mapped onto the generic condition engine. */
public final class SudokuConditionQuestAdapter {
    public static final String RULESET_ID = "sudoku-balanced-v1";
    private SudokuConditionQuestAdapter() { }

    public static List<ConditionRule> createRules(int[][] puzzle) {
        List<ConditionRule> rules = new ArrayList<>();
        for (int r = 0; r < 9; r++) for (int c = 0; c < 9; c++) {
            if (puzzle[r][c] != 0) continue;
            String suffix = (r + 1) + "_" + (c + 1);
            rules.add(ConditionRule.edge("correct_cell_" + suffix,
                    "Zahl in Zeile " + (r + 1) + ", Spalte " + (c + 1) + " korrekt eingetragen",
                    Condition.eq(cellFact(r, c), true), 1, 1, ConditionRule.Severity.INFO, false));
            rules.add(ConditionRule.edge("incorrect_cell_" + suffix,
                    "Falscher Eintrag in Zeile " + (r + 1) + ", Spalte " + (c + 1),
                    Condition.eq(incorrectFact(r, c), true), -2, 1, ConditionRule.Severity.MINOR, false));
        }
        for (int i = 0; i < 9; i++) {
            int index = i + 1;
            rules.add(ConditionRule.edge("solved_row_" + index, "Reihe " + index + " korrekt geloest",
                    Condition.eq("sudoku.row." + index + ".solved", true), 4, 1, ConditionRule.Severity.MAJOR, false));
            rules.add(ConditionRule.edge("solved_column_" + index, "Spalte " + index + " korrekt geloest",
                    Condition.eq("sudoku.column." + index + ".solved", true), 4, 1, ConditionRule.Severity.MAJOR, false));
            rules.add(ConditionRule.edge("solved_box_" + index, "9er-Quadrat " + index + " korrekt geloest",
                    Condition.eq("sudoku.box." + index + ".solved", true), 5, 1, ConditionRule.Severity.MAJOR, false));
        }
        rules.add(ConditionRule.edge("complete_sudoku", "Komplettes Sudoku korrekt geloest",
                Condition.eq("sudoku.complete", true), 30, 1, ConditionRule.Severity.CRITICAL, false));
        rules.add(ConditionRule.countIncrease("row_duplicate_penalty", "Doppelte Zahl in einer Reihe",
                Condition.gte("sudoku.rowViolations", 1), "sudoku.rowViolations", -3, 500,
                ConditionRule.Severity.CRITICAL, true));
        rules.add(ConditionRule.countIncrease("column_duplicate_penalty", "Doppelte Zahl in einer Spalte",
                Condition.gte("sudoku.columnViolations", 1), "sudoku.columnViolations", -3, 500,
                ConditionRule.Severity.CRITICAL, true));
        rules.add(ConditionRule.countIncrease("box_duplicate_penalty", "Doppelte Zahl in einem 9er-Quadrat",
                Condition.gte("sudoku.boxViolations", 1), "sudoku.boxViolations", -4, 500,
                ConditionRule.Severity.CRITICAL, true));
        return List.copyOf(rules);
    }

    public static GameSnapshot snapshot(SudokuBoard board, long turnIndex, long elapsedMillis) {
        int[][] values = board.valuesCopy();
        int[][] puzzle = board.puzzleCopy();
        int[][] solution = board.solutionCopy();
        Map<String, Object> facts = new HashMap<>();
        int correctCells = 0, incorrectCells = 0;
        for (int r = 0; r < 9; r++) for (int c = 0; c < 9; c++) {
            boolean playerCell = puzzle[r][c] == 0;
            boolean correct = playerCell && values[r][c] != 0 && values[r][c] == solution[r][c];
            boolean incorrect = playerCell && values[r][c] != 0 && values[r][c] != solution[r][c];
            facts.put(cellFact(r, c), correct);
            facts.put(incorrectFact(r, c), incorrect);
            if (correct) correctCells++;
            if (incorrect) incorrectCells++;
        }
        int solvedRows = 0, solvedColumns = 0, solvedBoxes = 0;
        for (int i = 0; i < 9; i++) {
            boolean rowSolved = true, columnSolved = true, boxSolved = true;
            for (int j = 0; j < 9; j++) {
                rowSolved &= values[i][j] == solution[i][j];
                columnSolved &= values[j][i] == solution[j][i];
                int r = (i / 3) * 3 + j / 3;
                int c = (i % 3) * 3 + j % 3;
                boxSolved &= values[r][c] == solution[r][c];
            }
            facts.put("sudoku.row." + (i + 1) + ".solved", rowSolved);
            facts.put("sudoku.column." + (i + 1) + ".solved", columnSolved);
            facts.put("sudoku.box." + (i + 1) + ".solved", boxSolved);
            if (rowSolved) solvedRows++;
            if (columnSolved) solvedColumns++;
            if (boxSolved) solvedBoxes++;
        }
        facts.put("sudoku.correctCells", correctCells);
        facts.put("sudoku.incorrectCells", incorrectCells);
        facts.put("sudoku.solvedRows", solvedRows);
        facts.put("sudoku.solvedColumns", solvedColumns);
        facts.put("sudoku.solvedBoxes", solvedBoxes);
        facts.put("sudoku.rowViolations", countRowViolations(values));
        facts.put("sudoku.columnViolations", countColumnViolations(values));
        facts.put("sudoku.boxViolations", countBoxViolations(values));
        facts.put("sudoku.complete", board.isSolved());
        return new GameSnapshot(turnIndex, elapsedMillis, facts);
    }

    public static String cellFact(int zeroBasedRow, int zeroBasedColumn) {
        return "sudoku.cell." + (zeroBasedRow + 1) + "." + (zeroBasedColumn + 1) + ".correct";
    }
    public static String incorrectFact(int zeroBasedRow, int zeroBasedColumn) {
        return "sudoku.cell." + (zeroBasedRow + 1) + "." + (zeroBasedColumn + 1) + ".incorrect";
    }

    private static int countRowViolations(int[][] values) {
        int count = 0;
        for (int r = 0; r < 9; r++) count += duplicatePairs(values[r]);
        return count;
    }
    private static int countColumnViolations(int[][] values) {
        int count = 0;
        for (int c = 0; c < 9; c++) {
            int[] line = new int[9];
            for (int r = 0; r < 9; r++) line[r] = values[r][c];
            count += duplicatePairs(line);
        }
        return count;
    }
    private static int countBoxViolations(int[][] values) {
        int count = 0;
        for (int br = 0; br < 3; br++) for (int bc = 0; bc < 3; bc++) {
            int[] box = new int[9];
            int i = 0;
            for (int r = br * 3; r < br * 3 + 3; r++) for (int c = bc * 3; c < bc * 3 + 3; c++) box[i++] = values[r][c];
            count += duplicatePairs(box);
        }
        return count;
    }
    private static int duplicatePairs(int[] values) {
        int[] counts = new int[10];
        for (int value : values) if (value > 0) counts[value]++;
        int result = 0;
        for (int count : counts) result += count * (count - 1) / 2;
        return result;
    }
}
