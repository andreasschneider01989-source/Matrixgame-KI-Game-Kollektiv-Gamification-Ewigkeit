import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * Matrixgame Tic-Tac-Toe: playable Swing game with a perfect Minimax AI.
 * Java 17+; no external libraries. X always starts.
 */
public final class MatrixgameTicTacToe extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final char EMPTY = ' ';
    private static final char X = 'X';
    private static final char O = 'O';
    private static final int[][] WIN_LINES = {
        {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
        {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
        {0, 4, 8}, {2, 4, 6}
    };
    private static final int[] MOVE_ORDER = {4, 0, 2, 6, 8, 1, 3, 5, 7};
    private static int selfTestCount;

    private enum Mode {
        HUMAN_X("Du spielst X (KI = O)"),
        HUMAN_O("Du spielst O (KI = X)"),
        AI_VS_AI("KI gegen KI (beobachten)"),
        TWO_HUMANS("Zwei Menschen");

        private final String label;
        Mode(String label) { this.label = label; }
        @Override public String toString() { return label; }
    }

    private final char[] board = new char[9];
    private final JButton[] cells = new JButton[9];
    private final JLabel statusLabel = new JLabel(" ");
    private final JLabel statsLabel = new JLabel(" ");
    private final JTextArea analysisArea = new JTextArea(14, 30);
    private final JComboBox<Mode> modeBox = new JComboBox<>(Mode.values());
    private final JCheckBox hintsBox = new JCheckBox("Strategieanalyse nach jedem Zug anzeigen", false);
    private final Timer aiTimer;

    private char currentPlayer = X;
    private boolean gameOver;
    private int humanWins;
    private int aiWins;
    private int draws;
    private long positionNumber;

    public MatrixgameTicTacToe() {
        super("Matrixgame Tic-Tac-Toe - Perfect Minimax");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(790, 560));
        setLocationRelativeTo(null);

        Arrays.fill(board, EMPTY);
        buildUi();
        aiTimer = new Timer(450, this::performAiMove);
        aiTimer.setRepeats(false);
        resetGame();
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        setContentPane(root);

        JPanel top = new JPanel(new BorderLayout(8, 8));
        JPanel controls = new JPanel();
        controls.add(new JLabel("Spielmodus:"));
        controls.add(modeBox);
        JButton newGameButton = new JButton("Neues Spiel");
        newGameButton.addActionListener(event -> resetGame());
        controls.add(newGameButton);
        top.add(controls, BorderLayout.NORTH);
        statusLabel.setFont(statusLabel.getFont().deriveFont(Font.BOLD, 16f));
        top.add(statusLabel, BorderLayout.SOUTH);
        root.add(top, BorderLayout.NORTH);

        JPanel boardPanel = new JPanel(new GridLayout(3, 3, 7, 7));
        boardPanel.setPreferredSize(new Dimension(430, 430));
        for (int i = 0; i < 9; i++) {
            final int index = i;
            JButton button = new JButton(Integer.toString(i + 1));
            button.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 58));
            button.setFocusPainted(false);
            button.setOpaque(true);
            button.setBackground(Color.WHITE);
            button.setBorder(BorderFactory.createLineBorder(new Color(90, 100, 115), 2));
            button.addActionListener(event -> humanMove(index));
            cells[i] = button;
            boardPanel.add(button);
        }
        root.add(boardPanel, BorderLayout.CENTER);

        JPanel right = new JPanel(new BorderLayout(8, 8));
        right.setPreferredSize(new Dimension(300, 430));
        JLabel title = new JLabel("Spielanalyse");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        right.add(title, BorderLayout.NORTH);
        analysisArea.setEditable(false);
        analysisArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        analysisArea.setText("Starte ein Spiel.\n\nMit 'Position analysieren' kannst du die\nMinimax-Bewertung möglicher Züge ansehen.");
        right.add(new JScrollPane(analysisArea), BorderLayout.CENTER);
        JPanel rightControls = new JPanel(new GridLayout(0, 1, 4, 4));
        JButton analyzeButton = new JButton("Position analysieren");
        analyzeButton.addActionListener(event -> showAnalysis());
        JButton rulesButton = new JButton("Regeln & Minimax erklären");
        rulesButton.addActionListener(event -> showRules());
        rightControls.add(analyzeButton);
        rightControls.add(rulesButton);
        rightControls.add(hintsBox);
        right.add(rightControls, BorderLayout.SOUTH);
        root.add(right, BorderLayout.EAST);

        JPanel bottom = new JPanel(new BorderLayout());
        statsLabel.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
        bottom.add(statsLabel, BorderLayout.CENTER);
        JLabel footer = new JLabel("X beginnt | Perfektes Spiel beider Seiten endet remis | Zugfelder 1-9");
        footer.setForeground(new Color(75, 85, 100));
        bottom.add(footer, BorderLayout.SOUTH);
        root.add(bottom, BorderLayout.SOUTH);

        modeBox.addActionListener(event -> {
            if (aiTimer != null) aiTimer.stop();
            resetGame();
        });
    }

    private void resetGame() {
        if (aiTimer != null) aiTimer.stop();
        Arrays.fill(board, EMPTY);
        currentPlayer = X;
        gameOver = false;
        positionNumber++;
        updateBoardUi();
        updateStatus();
        analysisArea.setText("Neues Spiel gestartet.\nX beginnt.\n\nWähle 'Position analysieren', um die\noptimalen Züge zu untersuchen.");
        if (isAiTurn()) scheduleAiMove();
    }

    private Mode mode() {
        return (Mode) modeBox.getSelectedItem();
    }

    private char humanSymbol() {
        return mode() == Mode.HUMAN_O ? O : X;
    }

    private boolean isAiTurn() {
        if (gameOver) return false;
        return switch (mode()) {
            case HUMAN_X -> currentPlayer == O;
            case HUMAN_O -> currentPlayer == X;
            case AI_VS_AI -> true;
            case TWO_HUMANS -> false;
        };
    }

    private void humanMove(int index) {
        if (gameOver || board[index] != EMPTY || isAiTurn()) return;
        if (mode() != Mode.TWO_HUMANS && currentPlayer != humanSymbol()) return;
        makeMove(index);
        if (!gameOver && isAiTurn()) scheduleAiMove();
    }

    private void scheduleAiMove() {
        if (!gameOver && isAiTurn()) {
            statusLabel.setText("Minimax berechnet den optimalen Zug für " + currentPlayer + " ...");
            updateBoardUi();
            aiTimer.restart();
        }
    }

    private void performAiMove(ActionEvent event) {
        if (gameOver || !isAiTurn()) return;
        MinimaxAnalysis analysis = Minimax.analyze(board, currentPlayer);
        if (analysis.bestMoves.isEmpty()) {
            finishIfNeeded();
            return;
        }
        int move = analysis.bestMoves.get(0);
        analysisArea.setText(formatAnalysis(analysis, currentPlayer, "Minimax wählt Feld " + (move + 1)));
        makeMove(move);
        if (!gameOver && isAiTurn()) scheduleAiMove();
    }

    private void makeMove(int index) {
        if (board[index] != EMPTY || gameOver) return;
        board[index] = currentPlayer;
        finishIfNeeded();
        if (!gameOver) currentPlayer = opponent(currentPlayer);
        updateBoardUi();
        updateStatus();
        if (hintsBox.isSelected() && !gameOver) showAnalysis();
    }

    private void finishIfNeeded() {
        char won = winner(board);
        if (won != EMPTY) {
            gameOver = true;
            if (mode() == Mode.TWO_HUMANS) humanWins++;
            else if ((mode() == Mode.HUMAN_X && won == X)
                    || (mode() == Mode.HUMAN_O && won == O)) humanWins++;
            else aiWins++;
            analysisArea.setText(analysisArea.getText() + "\n\nSpiel beendet: " + won + " gewinnt.");
        } else if (isFull(board)) {
            gameOver = true;
            draws++;
            analysisArea.setText(analysisArea.getText() + "\n\nSpiel beendet: REMIS.");
        }
    }

    private void updateBoardUi() {
        int[] line = winningLine(board);
        for (int i = 0; i < 9; i++) {
            JButton button = cells[i];
            button.setText(board[i] == EMPTY ? Integer.toString(i + 1) : String.valueOf(board[i]));
            button.setForeground(board[i] == X ? new Color(28, 93, 175)
                    : board[i] == O ? new Color(185, 68, 55) : Color.DARK_GRAY);
            boolean winningCell = line != null && (line[0] == i || line[1] == i || line[2] == i);
            button.setBackground(winningCell ? new Color(190, 235, 190) : Color.WHITE);
            button.setEnabled(!gameOver && board[i] == EMPTY && !isAiTurn());
        }
    }

    private void updateStatus() {
        if (gameOver) {
            char won = winner(board);
            statusLabel.setText(won == EMPTY ? "Remis! Beide Seiten haben optimal verteidigt." : won + " gewinnt!");
        } else if (isAiTurn()) {
            statusLabel.setText("KI " + currentPlayer + " ist am Zug ...");
        } else if (mode() == Mode.TWO_HUMANS) {
            statusLabel.setText("Spieler " + currentPlayer + " ist am Zug.");
        } else {
            statusLabel.setText("Du spielst " + humanSymbol() + " - jetzt bist du am Zug.");
        }
        statsLabel.setText("Position " + positionNumber + "   |   Mensch/Spieler-Siege: " + humanWins
                + "   |   KI-Siege: " + aiWins + "   |   Remis: " + draws);
    }

    private void showAnalysis() {
        if (gameOver) {
            analysisArea.setText("Das Spiel ist beendet. Starte ein neues Spiel, um eine weitere Position zu analysieren.");
            return;
        }
        MinimaxAnalysis analysis = Minimax.analyze(board, currentPlayer);
        analysisArea.setText(formatAnalysis(analysis, currentPlayer, "Analyse für " + currentPlayer + " am Zug"));
    }

    private String formatAnalysis(MinimaxAnalysis analysis, char player, String heading) {
        StringBuilder text = new StringBuilder();
        text.append(heading).append("\n");
        text.append("Bewertung aus Sicht von ").append(player).append(".\n");
        text.append("+ = Sieg erzwingbar | 0 = Remis bei bestem Spiel | - = Niederlage erzwingbar\n\n");
        text.append(String.format("%-8s %-10s %s%n", "Feld", "Score", "Bewertung"));
        for (MoveEvaluation move : analysis.moves) {
            String marker = analysis.bestMoves.contains(move.index) ? "  <- OPTIMAL" : "";
            text.append(String.format("%-8d %-10d %s%s%n", move.index + 1, move.score,
                    describeScore(move.score), marker));
        }
        text.append("\nOptimale Felder: ").append(formatSquares(analysis.bestMoves));
        text.append("\nDurchsuchte Knoten: ").append(analysis.visitedNodes);
        text.append("\nErgebnis bei perfektem Spiel: ").append(analysis.bestScore == 0 ? "Remis" :
                analysis.bestScore > 0 ? "Sieg für " + player : "Sieg für " + opponent(player));
        text.append("\n\nMinimax betrachtet für jeden legalen Zug\nalle möglichen weiteren Spielverläufe.");
        return text.toString();
    }

    private static String describeScore(int score) {
        if (score > 0) return "Sieg möglich";
        if (score < 0) return "Verlust möglich";
        return "Remis möglich";
    }

    private static String formatSquares(List<Integer> moves) {
        if (moves.isEmpty()) return "keine";
        List<String> labels = new ArrayList<>();
        for (int move : moves) labels.add(Integer.toString(move + 1));
        return String.join(", ", labels);
    }

    private void showRules() {
        String message = "TIC-TAC-TOE UND MINIMAX\n\n"
                + "1. X beginnt. Wer drei Zeichen in einer Reihe, Spalte oder Diagonale hat, gewinnt.\n"
                + "2. Minimax simuliert jeden legalen Zug und alle möglichen Antworten.\n"
                + "3. Ein Gewinn für die gerade betrachtete Seite erhält einen positiven Score, eine Niederlage einen negativen, ein Remis null.\n"
                + "4. Die KI wählt den Zug mit dem besten garantierten Ergebnis.\n\n"
                + "Tic-Tac-Toe ist gelöst: Bei optimalem Spiel beider Seiten endet die Partie remis.\n"
                + "Du kannst X oder O spielen, zwei Menschen gegeneinander spielen lassen oder KI gegen KI beobachten.\n\n"
                + "Die Positionsanalyse zeigt, welche Felder aus Sicht des aktuellen Spielers optimal sind.";
        JOptionPane.showMessageDialog(this, message, "Spielregeln und Minimax", JOptionPane.INFORMATION_MESSAGE);
    }

    private static char opponent(char player) {
        return player == X ? O : X;
    }

    private static boolean isFull(char[] position) {
        for (char cell : position) if (cell == EMPTY) return false;
        return true;
    }

    private static char winner(char[] position) {
        for (int[] line : WIN_LINES) {
            char a = position[line[0]];
            if (a != EMPTY && a == position[line[1]] && a == position[line[2]]) return a;
        }
        return EMPTY;
    }

    private static int[] winningLine(char[] position) {
        for (int[] line : WIN_LINES) {
            char a = position[line[0]];
            if (a != EMPTY && a == position[line[1]] && a == position[line[2]]) return line;
        }
        return null;
    }

    private static boolean isTerminal(char[] position) {
        return winner(position) != EMPTY || isFull(position);
    }

    private static final class MoveEvaluation {
        final int index;
        final int score;
        MoveEvaluation(int index, int score) { this.index = index; this.score = score; }
    }

    private static final class MinimaxAnalysis {
        final List<MoveEvaluation> moves = new ArrayList<>();
        final List<Integer> bestMoves = new ArrayList<>();
        int bestScore;
        long visitedNodes;
    }

    /** Exhaustive minimax. Tic-Tac-Toe is small enough to search without pruning. */
    private static final class Minimax {
        static MinimaxAnalysis analyze(char[] position, char player) {
            MinimaxAnalysis result = new MinimaxAnalysis();
            if (isTerminal(position)) return result;

            // Scores are always from the perspective of the player who is about to move.
            // Therefore that player maximizes, whether the symbol is X or O.
            int best = Integer.MIN_VALUE;
            for (int index : MOVE_ORDER) {
                if (position[index] != EMPTY) continue;
                char[] next = position.clone();
                next[index] = player;
                long[] nodes = {0};
                int score = search(next, opponent(player), player, 1, nodes);
                result.moves.add(new MoveEvaluation(index, score));
                result.visitedNodes += nodes[0];
                best = Math.max(best, score);
            }
            result.bestScore = best;
            for (MoveEvaluation move : result.moves) {
                if (move.score == best) result.bestMoves.add(move.index);
            }
            return result;
        }

        private static int search(char[] position, char turn, char perspective, int depth, long[] nodes) {
            nodes[0]++;
            char won = winner(position);
            if (won != EMPTY) return won == perspective ? 10 - depth : depth - 10;
            if (isFull(position)) return 0;

            boolean maximize = turn == perspective;
            int best = maximize ? Integer.MIN_VALUE : Integer.MAX_VALUE;
            for (int index : MOVE_ORDER) {
                if (position[index] != EMPTY) continue;
                position[index] = turn;
                int score = search(position, opponent(turn), perspective, depth + 1, nodes);
                position[index] = EMPTY;
                best = maximize ? Math.max(best, score) : Math.min(best, score);
            }
            return best;
        }
    }

    private static final class TerminalCounts {
        long xWins;
        long oWins;
        long draws;
        long games() { return xWins + oWins + draws; }
    }

    private static void enumerateTerminalGames(char[] position, char turn, TerminalCounts counts) {
        char won = winner(position);
        if (won == X) { counts.xWins++; return; }
        if (won == O) { counts.oWins++; return; }
        if (isFull(position)) { counts.draws++; return; }
        for (int index = 0; index < 9; index++) {
            if (position[index] != EMPTY) continue;
            position[index] = turn;
            enumerateTerminalGames(position, opponent(turn), counts);
            position[index] = EMPTY;
        }
    }

    /** Explore every legal human reply while the AI always selects a Minimax-optimal move. */
    private static boolean cannotBeBeaten(char[] position, char turn, char aiPlayer, long[] visited) {
        visited[0]++;
        char won = winner(position);
        if (won != EMPTY) return won == aiPlayer;
        if (isFull(position)) return true;

        if (turn == aiPlayer) {
            MinimaxAnalysis analysis = Minimax.analyze(position, aiPlayer);
            for (int move : analysis.bestMoves) {
                char[] next = position.clone();
                next[move] = aiPlayer;
                if (!cannotBeBeaten(next, opponent(aiPlayer), aiPlayer, visited)) return false;
            }
            return true;
        }

        // The human may choose any currently empty square.
        for (int move = 0; move < position.length; move++) {
            if (position[move] != EMPTY) continue;
            char[] next = position.clone();
            next[move] = turn;
            if (!cannotBeBeaten(next, opponent(turn), aiPlayer, visited)) return false;
        }
        return true;
    }

    private static void runSelfTests() {
        selfTestCount = 0;
        char[] empty = new char[9];
        Arrays.fill(empty, EMPTY);
        MinimaxAnalysis firstX = Minimax.analyze(empty, X);
        require(firstX.bestScore == 0, "perfect X from the empty board should draw");
        require(firstX.moves.size() == 9, "nine legal opening moves");
        for (MoveEvaluation move : firstX.moves) {
            require(move.score == 0, "every legal first move can still draw");
        }

        char[] winNow = {X, X, EMPTY, O, O, EMPTY, EMPTY, EMPTY, EMPTY};
        MinimaxAnalysis winningPosition = Minimax.analyze(winNow, X);
        require(winningPosition.bestMoves.contains(2), "AI takes immediate win at square 3");

        char[] mustBlock = {O, O, EMPTY, X, EMPTY, EMPTY, X, EMPTY, EMPTY};
        MinimaxAnalysis blockingPosition = Minimax.analyze(mustBlock, X);
        require(blockingPosition.bestMoves.contains(2), "AI blocks immediate opponent win at square 3");

        char[] emptyO = new char[9];
        Arrays.fill(emptyO, EMPTY);
        require(Minimax.analyze(emptyO, O).bestScore == 0, "perfect O from empty board should draw");

        long[] xPolicyNodes = {0};
        require(cannotBeBeaten(empty.clone(), X, X, xPolicyNodes),
                "no human strategy can beat perfect AI as X");
        long[] oPolicyNodes = {0};
        require(cannotBeBeaten(empty.clone(), X, O, oPolicyNodes),
                "no human strategy can beat perfect AI as O");

        char[] oWinNow = {O, O, EMPTY, X, X, EMPTY, EMPTY, EMPTY, EMPTY};
        MinimaxAnalysis oWinningPosition = Minimax.analyze(oWinNow, O);
        require(oWinningPosition.bestMoves.contains(2), "AI as O takes immediate win at square 3");

        char[] oMustBlock = {X, X, EMPTY, O, EMPTY, EMPTY, O, EMPTY, EMPTY};
        MinimaxAnalysis oBlockingPosition = Minimax.analyze(oMustBlock, O);
        require(oBlockingPosition.bestMoves.contains(2), "AI as O blocks immediate X win at square 3");

        TerminalCounts counts = new TerminalCounts();
        enumerateTerminalGames(empty.clone(), X, counts);
        require(counts.games() == 255168, "all 255168 legal game sequences enumerated");
        require(counts.xWins == 131184, "X win sequence count");
        require(counts.oWins == 77904, "O win sequence count");
        require(counts.draws == 46080, "draw sequence count");

        System.out.println("Alle " + selfTestCount + " Selbsttests bestanden.");
        System.out.println("Optimale Partie von X gegen optimales O: Remis.");
        System.out.println("Vollständige Spielbaum-Auswertung:");
        System.out.println("  Spiele: " + counts.games());
        System.out.println("  X-Siege: " + counts.xWins);
        System.out.println("  O-Siege: " + counts.oWins);
        System.out.println("  Remis:   " + counts.draws);
        System.out.println("  Optimale Startzüge X: " + firstX.bestMoves.size());
        System.out.println("  Geprüfte Antwortpfade AI=X: " + xPolicyNodes[0]);
        System.out.println("  Geprüfte Antwortpfade AI=O: " + oPolicyNodes[0]);
    }

    private static void require(boolean condition, String message) {
        selfTestCount++;
        if (!condition) throw new IllegalStateException("Selbsttest fehlgeschlagen: " + message);
    }

    public static void main(String[] args) {
        if (args.length > 0 && "--self-test".equals(args[0])) {
            runSelfTests();
            return;
        }
        SwingUtilities.invokeLater(() -> {
            MatrixgameTicTacToe game = new MatrixgameTicTacToe();
            game.setVisible(true);
        });
    }
}
