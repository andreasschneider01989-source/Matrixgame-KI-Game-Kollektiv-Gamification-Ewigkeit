package matrixgame.learning;

import java.util.Arrays;
import java.util.Scanner;

/** Dependency-free console entry point for the first Cognitive Lab vertical slice. */
public final class MatrixgameCognitiveLab {
    private static final double[][] TWO_BY_TWO = {{1, 1, 7}, {2, -1, 5}};
    private static final double[][] THREE_BY_FOUR = {
            {1, 1, 1, 1, 10}, {2, -1, 1, 0, 3}, {1, 2, 0, -1, 4}
    };
    private static final int[][] SUDOKU = {
            {5,3,0,0,7,0,0,0,0}, {6,0,0,1,9,5,0,0,0}, {0,9,8,0,0,0,0,6,0},
            {8,0,0,0,6,0,0,0,3}, {4,0,0,8,0,3,0,0,1}, {7,0,0,0,2,0,0,0,6},
            {0,6,0,0,0,0,2,8,0}, {0,0,0,4,1,9,0,0,5}, {0,0,0,0,8,0,0,7,9}
    };
    private MatrixgameCognitiveLab() { }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        TrainingSession session = new TrainingSession();
        boolean running = true;
        System.out.println("=== MATRIXGAME COGNITIVE LAB v0.1 ===");
        System.out.println("Bedingungen pruefen. Loesungen suchen. Prognosen mit Ergebnissen vergleichen.\\n");
        while (running) {
            System.out.println("1 Boolean-Logik | 2 Gleichungssystem 2x2 | 3 System 3x4 | 4 Sudoku | 5 I/O-Modell | 0 Ende");
            System.out.print("> ");
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> runBoolean(scanner, session);
                    case "2" -> runTwoByTwo(scanner, session);
                    case "3" -> runThreeByFour();
                    case "4" -> runSudoku(scanner);
                    case "5" -> runInputOperationOutput();
                    case "0" -> running = false;
                    default -> System.out.println("Bitte 0 bis 5 waehlen.\\n");
                }
            } catch (RuntimeException ex) {
                System.out.println("Eingabe konnte nicht verarbeitet werden: " + ex.getMessage() + "\\n");
            }
        }
        System.out.printf("\\nSession: %d Aufgaben, %d richtig, %.1f%% Genauigkeit, %d Punkte, %d ms.%n",
                session.attempts(), session.correct(), 100.0 * session.accuracy(), session.points(), session.elapsedMillis());
        System.out.println("Zeit wird gemessen, aber nicht auf Kosten der Genauigkeit belohnt.");
    }

    private static void runBoolean(Scanner scanner, TrainingSession session) {
        BooleanLogicTask task = new BooleanLogicTask(false, true, true);
        System.out.println("\\n" + task.prompt());
        System.out.print("Antwort (true/false): ");
        boolean correct = task.accepts(scanner.nextLine());
        session.record(correct);
        System.out.println(correct ? "Richtig. +10 Punkte.\\n" : "Noch nicht. Erwartet: " + task.expected() + ".\\n");
    }

    private static void runTwoByTwo(Scanner scanner, TrainingSession session) {
        System.out.println("\\nLoese: x + y = 7 und 2x - y = 5.");
        System.out.print("Gib x,y ein (zum Beispiel 4,3): ");
        String[] parts = scanner.nextLine().trim().replace(';', ',').split("[,\\\\s]+");
        if (parts.length != 2) throw new IllegalArgumentException("Bitte zwei Zahlen eingeben");
        double x = Double.parseDouble(parts[0]), y = Double.parseDouble(parts[1]);
        double[] expected = LinearSystemSolver.solve(TWO_BY_TWO, 2).particularSolution();
        boolean correct = Math.abs(x - expected[0]) < 1.0e-8 && Math.abs(y - expected[1]) < 1.0e-8;
        session.record(correct);
        System.out.println(correct ? "Richtig. Beide Gleichungen sind erfuellt. +10 Punkte.\\n"
                : "Noch nicht. Erwartete Werte: " + Arrays.toString(expected) + "\\n");
    }

    private static void runThreeByFour() {
        System.out.println("\\n3 Gleichungen, 4 Variablen: x+y+z+w=10; 2x-y+z=3; x+2y-w=4.");
        LinearSystemSolver.Result result = LinearSystemSolver.solve(THREE_BY_FOUR, 4);
        System.out.println(result.summary());
        System.out.println("Nullraum-Basis: " + result.nullspaceBasis().stream().map(Arrays::toString).toList());
        System.out.println("Ein freier Parameter bedeutet mehrere Loesungen, keinen Rechenfehler.\\n");
    }

    private static void runSudoku(Scanner scanner) {
        System.out.println("\\nSudoku: 0 steht fuer ein leeres Feld.");
        printBoard(SUDOKU);
        System.out.print("Loesung mit MRV-Backtracking anzeigen? (j/n): ");
        if (!scanner.nextLine().trim().equalsIgnoreCase("j")) {
            System.out.println("Das Raetsel bleibt unveraendert.\\n"); return;
        }
        SudokuSolver.Result result = SudokuSolver.solve(SUDOKU);
        System.out.println("Loesbar: " + result.solvable() + ", Loesungen (bei 2 gekappt): " + result.solutionsFound());
        if (result.solvable()) printBoard(result.solution());
        System.out.println("Heuristik: Das Programm waehlt ein leeres Feld mit den wenigsten Kandidaten.\\n");
    }

    private static void runInputOperationOutput() {
        ExperimentRecord record = new ExperimentRecord("demo-001", "Eingangswert=4",
                "vereinfachtes Modell: Ausgang=3*Eingang", 12.0, 11.7, 0.1,
                "Synthetisches Beispiel, keine reale Messung", ExperimentRecord.EvidenceLevel.MODEL);
        System.out.println("\\nINPUT: 4 | OPERATION: 3*x | PROGNOSE: 12.0 | BEOBACHTUNG: 11.7");
        System.out.println("Residuum (beobachtet - prognostiziert): " + record.residual());
        System.out.println("Vergleich: " + record.verdict() + " | Evidenzlabel: " + record.evidenceLevel());
        System.out.println("JSONL: " + record.toJsonLine());
        System.out.println("Dies ist ein synthetisches Beispiel, kein empirischer Befund.\\n");
    }

    private static void printBoard(int[][] board) {
        for (int r = 0; r < 9; r++) {
            if (r > 0 && r % 3 == 0) System.out.println("------+-------+------");
            for (int c = 0; c < 9; c++) {
                if (c > 0 && c % 3 == 0) System.out.print("| ");
                System.out.print(board[r][c] == 0 ? ". " : board[r][c] + " ");
            }
            System.out.println();
        }
    }
}
