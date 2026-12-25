package matrixgame.learning.quest;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Deque;

/** Interactive five-minute Sudoku scoring quest for the Cognitive Lab Swing application. */
public final class SudokuConditionQuestPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final long GAME_DURATION_MS = 5 * 60 * 1000L;
    private static final int[][] PUZZLE = {
            {5,3,0,0,7,0,0,0,0}, {6,0,0,1,9,5,0,0,0}, {0,9,8,0,0,0,0,6,0},
            {8,0,0,0,6,0,0,0,3}, {4,0,0,8,0,3,0,0,1}, {7,0,0,0,2,0,0,0,6},
            {0,6,0,0,0,0,2,8,0}, {0,0,0,4,1,9,0,0,5}, {0,0,0,0,8,0,0,7,9}
    };
    private static final int[][] SOLUTION = {
            {5,3,4,6,7,8,9,1,2}, {6,7,2,1,9,5,3,4,8}, {1,9,8,3,4,2,5,6,7},
            {8,5,9,7,6,1,4,2,3}, {4,2,6,8,5,3,7,9,1}, {7,1,3,9,2,4,8,5,6},
            {9,6,1,5,3,7,2,8,4}, {2,8,7,4,1,9,6,3,5}, {3,4,5,2,8,6,1,7,9}
    };

    private final JLabel[][] cells = new JLabel[9][9];
    private final JLabel scoreLabel = new JLabel("Punkte: 0");
    private final JLabel timerLabel = new JLabel("05:00");
    private final JLabel statusLabel = new JLabel("Trage Zahlen ein und sammle Punkte durch korrekte Bedingungen.");
    private final JTextArea eventLog = new JTextArea(8, 34);
    private final JComboBox<Integer> rowChoice = new JComboBox<>();
    private final JComboBox<Integer> colChoice = new JComboBox<>();
    private final JComboBox<Integer> valueChoice = new JComboBox<>();
    private final JTextField nickname = new JTextField("Spieler", 12);
    private final JButton placeButton = new JButton("Zug setzen");
    private final JButton undoButton = new JButton("Zug rueckgaengig");
    private final JButton resetButton = new JButton("Neu starten");
    private final JButton saveScoreButton = new JButton("Highscore lokal speichern");
    private final transient Deque<int[][]> boardHistory = new ArrayDeque<>();
    private final Timer swingTimer;
    private final boolean autoStartTimer;

    private transient SudokuBoard board;
    private transient TimedConditionQuestSession session;
    private long startedNanos;
    private long elapsedMillis;

    public SudokuConditionQuestPanel() { this(true); }

    /** autoStartTimer=false is used by headless component tests. */
    public SudokuConditionQuestPanel(boolean autoStartTimer) {
        super(new BorderLayout(10, 10));
        this.autoStartTimer = autoStartTimer;
        this.swingTimer = new Timer(250, event -> updateClock());
        setBorder(new EmptyBorder(10, 10, 10, 10));
        buildUi();
        resetGame();
    }

    private void buildUi() {
        JPanel top = new JPanel(new BorderLayout(10, 4));
        JLabel heading = new JLabel("CONDITION QUEST — SUDOKU CHALLENGE");
        heading.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        JPanel counters = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 2));
        scoreLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 17));
        timerLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, 18));
        counters.add(scoreLabel);
        counters.add(timerLabel);
        top.add(heading, BorderLayout.WEST);
        top.add(counters, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        JPanel boardPanel = new JPanel(new GridLayout(3, 3, 4, 4));
        boardPanel.setPreferredSize(new Dimension(440, 440));
        for (int boxRow = 0; boxRow < 3; boxRow++) for (int boxCol = 0; boxCol < 3; boxCol++) {
            JPanel box = new JPanel(new GridLayout(3, 3, 1, 1));
            box.setBorder(BorderFactory.createLineBorder(new Color(80, 90, 100), 2));
            for (int r = boxRow * 3; r < boxRow * 3 + 3; r++) for (int c = boxCol * 3; c < boxCol * 3 + 3; c++) {
                JLabel cell = new JLabel("", SwingConstants.CENTER);
                cell.setOpaque(true);
                cell.setBackground(Color.WHITE);
                cell.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 20));
                cell.setBorder(BorderFactory.createLineBorder(new Color(205, 210, 218)));
                cells[r][c] = cell;
                box.add(cell);
            }
            boardPanel.add(box);
        }
        add(boardPanel, BorderLayout.CENTER);

        JPanel right = new JPanel();
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.setPreferredSize(new Dimension(355, 440));
        right.add(sectionTitle("Zug eingeben"));
        for (int i = 1; i <= 9; i++) { rowChoice.addItem(i); colChoice.addItem(i); }
        valueChoice.addItem(0);
        for (int i = 1; i <= 9; i++) valueChoice.addItem(i);
        right.add(labeled("Reihe", rowChoice));
        right.add(labeled("Spalte", colChoice));
        right.add(labeled("Zahl (0 = loeschen)", valueChoice));
        placeButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        undoButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        resetButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        saveScoreButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        saveScoreButton.setEnabled(false);
        right.add(placeButton);
        right.add(Box.createVerticalStrut(5));
        right.add(undoButton);
        right.add(Box.createVerticalStrut(5));
        right.add(resetButton);
        right.add(Box.createVerticalStrut(12));
        right.add(sectionTitle("Punkte-Regeln"));
        right.add(new JLabel("+1 je korrekt eingetragene Zahl"));
        right.add(new JLabel("+4 je geloeste Reihe / Spalte"));
        right.add(new JLabel("+5 je geloestes 9er-Quadrat"));
        right.add(new JLabel("+30 fuer das komplette Sudoku"));
        right.add(new JLabel("-2 je falschem Eintrag"));
        right.add(new JLabel("-3 je Reihen-/Spaltenkonflikt"));
        right.add(new JLabel("-4 je 9er-Quadrat-Konflikt"));
        right.add(Box.createVerticalStrut(12));
        right.add(sectionTitle("Highscore"));
        right.add(labeled("Nickname (nur lokal)", nickname));
        right.add(saveScoreButton);
        right.add(Box.createVerticalStrut(12));
        right.add(statusLabel);
        add(right, BorderLayout.EAST);

        eventLog.setEditable(false);
        eventLog.setLineWrap(true);
        eventLog.setWrapStyleWord(true);
        eventLog.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        JScrollPane logScroll = new JScrollPane(eventLog);
        logScroll.setBorder(BorderFactory.createTitledBorder("Ereignisprotokoll"));
        logScroll.setPreferredSize(new Dimension(100, 145));
        add(logScroll, BorderLayout.SOUTH);

        placeButton.addActionListener(event -> placeMove());
        undoButton.addActionListener(event -> undoMove());
        resetButton.addActionListener(event -> resetGame());
        saveScoreButton.addActionListener(event -> saveHighScore());
    }

    private static JLabel sectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        label.setBorder(new EmptyBorder(8, 0, 5, 0));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private static JPanel labeled(String text, JComponent component) {
        JPanel row = new JPanel(new BorderLayout(6, 2));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.add(new JLabel(text), BorderLayout.NORTH);
        row.add(component, BorderLayout.CENTER);
        row.setMaximumSize(new Dimension(330, 48));
        return row;
    }

    private void resetGame() {
        board = new SudokuBoard(PUZZLE, SOLUTION);
        GameSnapshot initial = SudokuConditionQuestAdapter.snapshot(board, 0, 0);
        session = new TimedConditionQuestSession(SudokuConditionQuestAdapter.createRules(PUZZLE), initial, GAME_DURATION_MS);
        boardHistory.clear();
        elapsedMillis = 0;
        startedNanos = System.nanoTime();
        eventLog.setText("Start: 5-Minuten-Challenge. Undo stellt den vorherigen Spielstand wieder her; die Zeit laeuft weiter.\n");
        statusLabel.setText("Spiel laeuft. Gute Zuege!");
        placeButton.setEnabled(true);
        undoButton.setEnabled(false);
        saveScoreButton.setEnabled(false);
        updateBoard();
        updateCounters();
        if (autoStartTimer) swingTimer.restart();
    }

    private void placeMove() {
        if (session.status() != TimedConditionQuestSession.Status.RUNNING) return;
        int row = (Integer) rowChoice.getSelectedItem() - 1;
        int col = (Integer) colChoice.getSelectedItem() - 1;
        int value = (Integer) valueChoice.getSelectedItem();
        if (board.isGiven(row, col)) {
            statusLabel.setText("Dieses Feld ist eine feste Vorgabe.");
            return;
        }
        int previous = board.valueAt(row, col);
        if (previous == value) return;
        int[][] previousBoard = board.valuesCopy();
        int previousEventCount = session.ledger().size();
        board.setCell(row, col, value);
        long nextTurn = session.engine().currentSnapshot().turnIndex() + 1;
        GameSnapshot snapshot = SudokuConditionQuestAdapter.snapshot(board, nextTurn, elapsedMillis);
        if (!session.apply(snapshot)) {
            board.restore(previousBoard);
            return;
        }
        boardHistory.push(previousBoard);
        appendEvents(session.ledger(), previousEventCount);
        if (board.isSolved()) {
            session.complete();
            finishUi("Sudoku korrekt geloest! Zeitbonus gibt es nicht; die Qualitaet zaehlt.");
        }
        updateBoard();
        updateCounters();
    }

    private void undoMove() {
        if (session.status() != TimedConditionQuestSession.Status.RUNNING || boardHistory.isEmpty()) return;
        if (!session.undoLast()) return;
        board.restore(boardHistory.pop());
        eventLog.append("UNDO: letzter Zug und seine Punkte/Strafen wurden exakt zurueckgesetzt.\n");
        updateBoard();
        updateCounters();
    }

    private void updateClock() {
        if (session == null || session.status() != TimedConditionQuestSession.Status.RUNNING) return;
        elapsedMillis = Math.max(elapsedMillis, (System.nanoTime() - startedNanos) / 1_000_000L);
        session.advanceClock(elapsedMillis);
        updateCounters();
        if (session.status() == TimedConditionQuestSession.Status.TIME_UP) {
            finishUi("Zeit abgelaufen. Endstand: " + session.score() + " Punkte.");
        }
    }

    private void finishUi(String message) {
        swingTimer.stop();
        placeButton.setEnabled(false);
        undoButton.setEnabled(false);
        saveScoreButton.setEnabled(true);
        statusLabel.setText(message);
        eventLog.append(message + "\n");
    }

    private void updateBoard() {
        for (int r = 0; r < 9; r++) for (int c = 0; c < 9; c++) {
            int value = board.valueAt(r, c);
            JLabel cell = cells[r][c];
            cell.setText(value == 0 ? "" : Integer.toString(value));
            if (board.isGiven(r, c)) {
                cell.setFont(new Font(Font.MONOSPACED, Font.BOLD, 20));
                cell.setForeground(new Color(35, 55, 85));
                cell.setBackground(new Color(235, 239, 245));
            } else {
                cell.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 20));
                cell.setForeground(Color.BLACK);
                cell.setBackground(Color.WHITE);
            }
        }
    }

    private void updateCounters() {
        scoreLabel.setText("Punkte: " + session.score());
        long remaining = session.remainingMillis();
        long seconds = remaining / 1000;
        timerLabel.setText(String.format("%02d:%02d", seconds / 60, seconds % 60));
        undoButton.setEnabled(session.status() == TimedConditionQuestSession.Status.RUNNING && !boardHistory.isEmpty());
    }

    private void appendEvents(java.util.List<ConditionQuestEngine.ScoreEvent> events, int startIndex) {
        for (int i = Math.max(0, startIndex); i < events.size(); i++) {
            ConditionQuestEngine.ScoreEvent item = events.get(i);
            eventLog.append(String.format("%+d | %s | %s%s%n", item.pointsDelta(), item.severity(),
                    item.description(), item.fundamental() ? " [FUNDAMENTAL]" : ""));
        }
        eventLog.setCaretPosition(eventLog.getDocument().getLength());
    }

    private void saveHighScore() {
        try {
            HighScoreStore.append(HighScoreStore.defaultPath(), nickname.getText().trim(),
                    SudokuConditionQuestAdapter.RULESET_ID, session.score(), elapsedMillis);
            statusLabel.setText("Highscore lokal gespeichert.");
            saveScoreButton.setEnabled(false);
        } catch (IOException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Highscore konnte nicht gespeichert werden: " + ex.getMessage(),
                    "Speicherfehler", JOptionPane.ERROR_MESSAGE);
        }
    }
}
