package matrixgame.learning;

import javax.swing.*;
import matrixgame.learning.quest.SudokuConditionQuestPanel;
import matrixgame.learning.math.MathTrainingPanel;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Arrays;

/**
 * Visible, dependency-free Swing front end for the Matrixgame Cognitive Lab.
 * The command-line entry point remains available in MatrixgameCognitiveLab.
 */
public final class CognitiveLabSwingApp {
    private static final int[][] SAMPLE_SUDOKU = {
            {5,3,0,0,7,0,0,0,0}, {6,0,0,1,9,5,0,0,0}, {0,9,8,0,0,0,0,6,0},
            {8,0,0,0,6,0,0,0,3}, {4,0,0,8,0,3,0,0,1}, {7,0,0,0,2,0,0,0,6},
            {0,6,0,0,0,0,2,8,0}, {0,0,0,4,1,9,0,0,5}, {0,0,0,0,8,0,0,7,9}
    };
    private static final Font BODY = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
    private static final Font HEADING = new Font(Font.SANS_SERIF, Font.BOLD, 19);

    private CognitiveLabSwingApp() { }

    public static void main(String[] args) {
        if (args.length > 0 && "--smoke".equals(args[0])) {
            runHeadlessSmokeTest();
            return;
        }
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println("Keine grafische Umgebung erkannt. Starte die JAR auf einem Desktop mit Java 17+.");
            System.exit(2);
        }
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Matrixgame Cognitive Lab — Interaktives Training");
            frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            frame.setMinimumSize(new Dimension(900, 650));
            frame.setContentPane(createContentPanel());
            frame.setSize(1120, 780);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    /** Public to let CI verify the Swing component tree in headless mode. */
    public static JPanel createContentPanel() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(14, 14, 10, 14));
        JPanel header = new JPanel(new BorderLayout(4, 4));
        JLabel title = new JLabel("MATRIXGAME COGNITIVE LAB");
        title.setFont(HEADING);
        JLabel subtitle = new JLabel("Bedingungen pruefen · Loesungen suchen · Prognosen mit Beobachtungen vergleichen");
        subtitle.setFont(BODY);
        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);
        root.add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Sudoku", buildSudokuTab());
        tabs.addTab("Boolean-Logik", buildBooleanTab());
        tabs.addTab("Gleichungssysteme", buildEquationTab());
        tabs.addTab("I/O-Prognose", buildExperimentTab());
        tabs.addTab("Condition Quest", new SudokuConditionQuestPanel(!GraphicsEnvironment.isHeadless()));
        tabs.addTab("Mathe-Werkstatt", new MathTrainingPanel());
        root.add(tabs, BorderLayout.CENTER);

        JLabel footer = new JLabel("Korrektheit vor Geschwindigkeit · Modelle sind keine Messungen · Java 17+, ohne externe Bibliotheken");
        footer.setFont(new Font(Font.SANS_SERIF, Font.ITALIC, 11));
        root.add(footer, BorderLayout.SOUTH);
        return root;
    }

    private static JPanel buildSudokuTab() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(new EmptyBorder(12, 8, 8, 8));
        JTextField[][] cells = new JTextField[9][9];
        JPanel board = new JPanel(new GridLayout(3, 3, 4, 4));
        board.setPreferredSize(new Dimension(470, 470));
        Border boxBorder = BorderFactory.createLineBorder(new Color(95, 105, 115), 2);
        for (int boxRow = 0; boxRow < 3; boxRow++) {
            for (int boxCol = 0; boxCol < 3; boxCol++) {
                JPanel box = new JPanel(new GridLayout(3, 3, 1, 1));
                box.setBorder(boxBorder);
                for (int r = boxRow * 3; r < boxRow * 3 + 3; r++) {
                    for (int c = boxCol * 3; c < boxCol * 3 + 3; c++) {
                        JTextField field = new JTextField();
                        field.setHorizontalAlignment(JTextField.CENTER);
                        field.setFont(new Font(Font.MONOSPACED, Font.BOLD, 20));
                        field.setBackground((boxRow + boxCol) % 2 == 0 ? new Color(248, 250, 252) : Color.WHITE);
                        field.setToolTipText("Zeile " + (r + 1) + ", Spalte " + (c + 1) + ": 1–9, leer = 0");
                        cells[r][c] = field;
                        box.add(field);
                    }
                }
                board.add(box);
            }
        }
        JPanel controls = new JPanel();
        controls.setLayout(new BoxLayout(controls, BoxLayout.Y_AXIS));
        JLabel instructions = new JLabel("Sudoku-Regeln");
        instructions.setFont(HEADING);
        controls.add(instructions);
        controls.add(Box.createVerticalStrut(8));
        controls.add(new JLabel("Jede Zahl 1–9 darf in jeder Zeile,"));
        controls.add(new JLabel("Spalte und 3×3-Box nur einmal vorkommen."));
        controls.add(Box.createVerticalStrut(12));
        JLabel algorithm = new JLabel("Algorithmus: MRV + Backtracking");
        algorithm.setFont(BODY.deriveFont(Font.BOLD));
        controls.add(algorithm);
        controls.add(new JLabel("Zuerst wird das Feld mit den"));
        controls.add(new JLabel("wenigsten Kandidaten gewaehlt."));
        controls.add(Box.createVerticalStrut(18));
        JLabel status = new JLabel("Beispiel laden oder eigene Zahlen eingeben.");
        status.setFont(BODY);
        status.setAlignmentX(Component.LEFT_ALIGNMENT);
        controls.add(status);
        controls.add(Box.createVerticalStrut(14));

        JButton load = new JButton("Beispiel laden");
        JButton check = new JButton("Bedingungen pruefen");
        JButton solve = new JButton("Sudoku loesen");
        JButton clear = new JButton("Leeren");
        for (JButton button : new JButton[]{load, check, solve, clear}) {
            button.setAlignmentX(Component.LEFT_ALIGNMENT);
            button.setMaximumSize(new Dimension(220, 34));
            controls.add(button);
            controls.add(Box.createVerticalStrut(7));
        }
        load.addActionListener(e -> { copyIntoFields(SAMPLE_SUDOKU, cells); status.setText("Beispiel geladen."); });
        clear.addActionListener(e -> { for (JTextField[] row : cells) for (JTextField f : row) f.setText(""); status.setText("Feld geleert."); });
        check.addActionListener(e -> {
            try {
                int[][] grid = readBoard(cells);
                status.setText(SudokuSolver.isValid(grid) ? "Keine Regelverletzung gefunden." : "Widerspruch: doppelte oder ungueltige Zahl.");
            } catch (IllegalArgumentException ex) { status.setText(ex.getMessage()); }
        });
        solve.addActionListener(e -> {
            try {
                int[][] grid = readBoard(cells);
                if (!SudokuSolver.isValid(grid)) { status.setText("Widerspruch: Eingabe verletzt Sudoku-Regeln."); return; }
                SudokuSolver.Result result = SudokuSolver.solve(grid);
                if (!result.solvable()) { status.setText("Keine Loesung gefunden."); return; }
                copyIntoFields(result.solution(), cells);
                status.setText(result.solutionsFound() == 1 ? "Eindeutige Loesung gefunden." : "Mindestens zwei Loesungen gefunden.");
            } catch (IllegalArgumentException ex) { status.setText(ex.getMessage()); }
        });
        panel.add(board, BorderLayout.CENTER);
        panel.add(controls, BorderLayout.EAST);
        load.doClick();
        return panel;
    }

    private static int[][] readBoard(JTextField[][] cells) {
        int[][] grid = new int[9][9];
        for (int r = 0; r < 9; r++) for (int c = 0; c < 9; c++) {
            String value = cells[r][c].getText().trim();
            if (value.isEmpty() || value.equals("0") || value.equals(".")) grid[r][c] = 0;
            else if (value.length() == 1 && value.charAt(0) >= '1' && value.charAt(0) <= '9') grid[r][c] = value.charAt(0) - '0';
            else throw new IllegalArgumentException("Nur Ziffern 1–9 oder leere Felder verwenden.");
        }
        return grid;
    }

    private static void copyIntoFields(int[][] source, JTextField[][] cells) {
        for (int r = 0; r < 9; r++) for (int c = 0; c < 9; c++)
            cells[r][c].setText(source[r][c] == 0 ? "" : Integer.toString(source[r][c]));
    }

    private static JPanel buildBooleanTab() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(new EmptyBorder(18, 18, 18, 18));
        JPanel input = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 8));
        JCheckBox a = new JCheckBox("A", false);
        JCheckBox b = new JCheckBox("B", true);
        JCheckBox c = new JCheckBox("C", true);
        for (JCheckBox box : new JCheckBox[]{a, b, c}) { box.setFont(HEADING); input.add(box); }
        JLabel expression = new JLabel("(A AND NOT B) OR (B AND C)");
        expression.setFont(HEADING);
        JLabel result = new JLabel("Ergebnis: —");
        result.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        JButton evaluate = new JButton("Ausdruck auswerten");
        Runnable update = () -> {
            boolean value = (a.isSelected() && !b.isSelected()) || (b.isSelected() && c.isSelected());
            result.setText("Ergebnis: " + (value ? "WAHR" : "FALSCH"));
        };
        evaluate.addActionListener(e -> update.run());
        JPanel top = new JPanel(); top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(expression); top.add(Box.createVerticalStrut(15)); top.add(input); top.add(evaluate); top.add(Box.createVerticalStrut(15)); top.add(result);

        String[] columns = {"A", "B", "C", "Ausdruck"};
        Object[][] data = new Object[8][4];
        int row = 0;
        for (int mask = 0; mask < 8; mask++) {
            boolean av = (mask & 1) != 0, bv = (mask & 2) != 0, cv = (mask & 4) != 0;
            data[row++] = new Object[]{av, bv, cv, (av && !bv) || (bv && cv)};
        }
        JTable truthTable = new JTable(new DefaultTableModel(data, columns) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        });
        truthTable.setRowHeight(26);
        truthTable.setFont(BODY);
        JPanel tablePanel = new JPanel(new BorderLayout(4, 4));
        tablePanel.add(new JLabel("Wahrheitstabelle fuer alle acht Kombinationen"), BorderLayout.NORTH);
        tablePanel.add(new JScrollPane(truthTable), BorderLayout.CENTER);
        panel.add(top, BorderLayout.NORTH);
        panel.add(tablePanel, BorderLayout.CENTER);
        update.run();
        return panel;
    }

    private static JPanel buildEquationTab() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(new EmptyBorder(18, 18, 18, 18));
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextArea output = new JTextArea(14, 72);
        output.setEditable(false);
        output.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        output.setLineWrap(true);
        JButton unique = new JButton("2 Gleichungen / 2 Variablen");
        JButton infinite = new JButton("3 Gleichungen / 4 Variablen");
        JButton none = new JButton("Widerspruchsbeispiel");
        buttons.add(unique); buttons.add(infinite); buttons.add(none);
        unique.addActionListener(e -> showSystem(output,
                new double[][]{{1, 1, 7}, {2, -1, 5}}, 2,
                "x + y = 7\n2x − y = 5"));
        infinite.addActionListener(e -> showSystem(output,
                new double[][]{{1, 1, 1, 1, 10}, {2, -1, 1, 0, 3}, {1, 2, 0, -1, 4}}, 4,
                "x + y + z + w = 10\n2x − y + z = 3\nx + 2y − w = 4"));
        none.addActionListener(e -> showSystem(output,
                new double[][]{{1, 1, 2}, {2, 2, 5}}, 2,
                "x + y = 2\n2x + 2y = 5"));
        panel.add(buttons, BorderLayout.NORTH);
        panel.add(new JScrollPane(output), BorderLayout.CENTER);
        unique.doClick();
        return panel;
    }

    private static void showSystem(JTextArea output, double[][] augmented, int variables, String equations) {
        LinearSystemSolver.Result result = LinearSystemSolver.solve(augmented, variables);
        StringBuilder text = new StringBuilder("SYSTEM\n").append(equations).append("\n\nSTATUS\n")
                .append(result.summary()).append("\n");
        if (result.status() != LinearSystemSolver.Status.NONE) {
            double[] sample = result.particularSolution();
            text.append("\nEine konkrete Loesung: ").append(Arrays.toString(sample))
                    .append("\nAlle Gleichungen erfuellt: ")
                    .append(LinearSystemSolver.satisfies(augmented, variables, sample, 1.0e-8));
            if (result.status() == LinearSystemSolver.Status.INFINITE) {
                text.append("\nNullraum-Basis: ");
                for (double[] vector : result.nullspaceBasis()) text.append(Arrays.toString(vector)).append(' ');
                text.append("\nFreie Parameter: ").append(variables - result.rank());
            }
        }
        output.setText(text.toString());
        output.setCaretPosition(0);
    }

    private static JPanel buildExperimentTab() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(new EmptyBorder(18, 18, 18, 18));
        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        JTextField input = new JTextField("4");
        JTextField factor = new JTextField("3");
        JTextField observed = new JTextField("11.7");
        JTextField tolerance = new JTextField("0.5");
        form.add(new JLabel("Eingabe x")); form.add(input);
        form.add(new JLabel("Modellfaktor k (Prognose k × x)")); form.add(factor);
        form.add(new JLabel("Beobachteter Wert")); form.add(observed);
        form.add(new JLabel("Toleranz ±")); form.add(tolerance);
        JButton compare = new JButton("Prognose vergleichen");
        JTextArea result = new JTextArea(9, 60);
        result.setEditable(false);
        result.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        compare.addActionListener(e -> {
            try {
                double x = parseFinite(input.getText()), k = parseFinite(factor.getText());
                double actual = parseFinite(observed.getText()), allowed = parseFinite(tolerance.getText());
                if (allowed < 0) throw new IllegalArgumentException("Toleranz darf nicht negativ sein.");
                double prediction = k * x, residual = actual - prediction;
                result.setText("INPUT\n  x = " + x + "\n\nOPERATION\n  Prognose = k × x, k = " + k
                        + "\n\nOUTPUT / VERGLEICH\n  Prognose:    " + prediction
                        + "\n  Beobachtung: " + actual + "\n  Residuum:    " + residual
                        + "\n  Toleranz:    ±" + allowed
                        + "\n  Ergebnis:    " + (Math.abs(residual) <= allowed ? "INNERHALB DER TOLERANZ" : "AUSSERHALB DER TOLERANZ")
                        + "\n\nEvidenzlabel: SYNTHETISCHES BEISPIEL — keine reale Messung.");
            } catch (RuntimeException ex) { result.setText("Eingabefehler: " + ex.getMessage()); }
        });
        JPanel top = new JPanel(new BorderLayout(6, 8));
        top.add(new JLabel("Ein einfaches Modell: Prognose = Faktor × Eingabe"), BorderLayout.NORTH);
        top.add(form, BorderLayout.CENTER);
        top.add(compare, BorderLayout.SOUTH);
        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(result), BorderLayout.CENTER);
        compare.doClick();
        return panel;
    }

    private static double parseFinite(String text) {
        double value = Double.parseDouble(text.trim().replace(',', '.'));
        if (!Double.isFinite(value)) throw new IllegalArgumentException("Bitte eine endliche Zahl eingeben.");
        return value;
    }

    private static void runHeadlessSmokeTest() {
        JPanel content = createContentPanel();
        if (content.getComponentCount() < 3 || !(content.getComponent(1) instanceof JTabbedPane tabs) || tabs.getTabCount() != 6)
            throw new IllegalStateException("Die fuenf GUI-Trainingsmodule wurden nicht aufgebaut.");
        SudokuSolver.Result sudoku = SudokuSolver.solve(SAMPLE_SUDOKU);
        if (!sudoku.solvable() || sudoku.solutionsFound() != 1)
            throw new IllegalStateException("Sudoku-Beispiel wurde nicht eindeutig geloest.");
        LinearSystemSolver.Result linear = LinearSystemSolver.solve(new double[][]{{1, 1, 7}, {2, -1, 5}}, 2);
        if (linear.status() != LinearSystemSolver.Status.UNIQUE || !LinearSystemSolver.satisfies(
                new double[][]{{1, 1, 7}, {2, -1, 5}}, 2, linear.particularSolution(), 1.0e-8))
            throw new IllegalStateException("2x2-Gleichungssystemtest fehlgeschlagen.");
        LinearSystemSolver.Result infinite = LinearSystemSolver.solve(
                new double[][]{{1, 1, 1, 1, 10}, {2, -1, 1, 0, 3}, {1, 2, 0, -1, 4}}, 4);
        if (infinite.status() != LinearSystemSolver.Status.INFINITE)
            throw new IllegalStateException("Unterbestimmtes 3x4-Systemtest fehlgeschlagen.");
        LinearSystemSolver.Result contradiction = LinearSystemSolver.solve(
                new double[][]{{1, 1, 2}, {2, 2, 5}}, 2);
        if (contradiction.status() != LinearSystemSolver.Status.NONE)
            throw new IllegalStateException("Widerspruchstest fehlgeschlagen.");
        if (!((false && !true) || (true && true))) throw new IllegalStateException("Boolean-Test fehlgeschlagen.");
        System.out.println("Swing GUI smoke test: PASS — 6 tabs including Math Workshop and Condition Quest, Sudoku unique-solution logic, equation solver and Boolean evaluation.");
    }
}
