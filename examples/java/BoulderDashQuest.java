import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.BorderFactory;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;

/**
 * Matrixgame Boulder Dash Quest - a dependency-free, single-file Swing game.
 *
 * Java compatibility: Java 11+ (validated with --release 11)
 * Run:       javac -encoding UTF-8 BoulderDashQuest.java
 *            java BoulderDashQuest
 * Self-test: java BoulderDashQuest --self-test
 *
 * Controls: Arrow keys / WASD = move, SPACE = wait one turn,
 *           P = pause, R = restart.
 *
 * One accepted action advances one game turn. The board is deterministic.
 */
public final class BoulderDashQuest extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final int CELL_SIZE = 38;

    private final transient GameModel model = new GameModel();
    private final BoardPanel boardPanel = new BoardPanel(model);
    private final JLabel statusLabel = new JLabel();
    private final JLabel messageLabel = new JLabel();
    private boolean paused;

    private BoulderDashQuest() {
        super("Matrixgame | Boulder Dash Quest");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        JPanel header = new JPanel(new BorderLayout(8, 4));
        header.setBorder(BorderFactory.createEmptyBorder(10, 12, 0, 12));
        JLabel title = new JLabel("BOULDER DASH QUEST  |  Sammle 6 Edelsteine und erreiche den Ausgang");
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
        header.add(title, BorderLayout.NORTH);
        statusLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
        header.add(statusLabel, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout());
        center.add(boardPanel, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(8, 4));
        footer.setBorder(BorderFactory.createEmptyBorder(0, 12, 10, 12));
        messageLabel.setVerticalAlignment(SwingConstants.CENTER);
        footer.add(messageLabel, BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        JButton pauseButton = new JButton("Pause (P)");
        pauseButton.addActionListener(e -> togglePause());
        JButton restartButton = new JButton("Neustart (R)");
        restartButton.addActionListener(e -> restartGame());
        buttons.add(pauseButton);
        buttons.add(restartButton);
        footer.add(buttons, BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);

        bindKeys();
        refresh();
        pack();
        setMinimumSize(new Dimension(810, 600));
        setLocationRelativeTo(null);
    }

    private void bindKeys() {
        JRootPane root = getRootPane();
        InputMap input = root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actions = root.getActionMap();

        bind(input, actions, "UP", "move-up", () -> handleMove(0, -1));
        bind(input, actions, "W", "move-up-w", () -> handleMove(0, -1));
        bind(input, actions, "DOWN", "move-down", () -> handleMove(0, 1));
        bind(input, actions, "S", "move-down-s", () -> handleMove(0, 1));
        bind(input, actions, "LEFT", "move-left", () -> handleMove(-1, 0));
        bind(input, actions, "A", "move-left-a", () -> handleMove(-1, 0));
        bind(input, actions, "RIGHT", "move-right", () -> handleMove(1, 0));
        bind(input, actions, "D", "move-right-d", () -> handleMove(1, 0));
        bind(input, actions, "SPACE", "wait", this::waitTurn);
        bind(input, actions, "P", "pause", this::togglePause);
        bind(input, actions, "R", "restart", this::restartGame);
    }

    private void bind(InputMap input, ActionMap actions, String key, String name, Runnable callback) {
        input.put(KeyStroke.getKeyStroke(key), name);
        actions.put(name, new AbstractAction() {
            private static final long serialVersionUID = 1L;
            @Override public void actionPerformed(ActionEvent event) {
                callback.run();
            }
        });
    }

    private void handleMove(int dx, int dy) {
        if (!paused && !model.gameOver) {
            model.movePlayer(dx, dy);
            refresh();
        }
    }

    private void waitTurn() {
        if (!paused && !model.gameOver) {
            model.waitTurn();
            refresh();
        }
    }

    private void togglePause() {
        if (!model.gameOver) {
            paused = !paused;
            refresh();
        }
    }

    private void restartGame() {
        model.reset();
        paused = false;
        refresh();
    }

    private void refresh() {
        statusLabel.setText("Edelsteine: " + model.gemsCollected + "/" + GameModel.GEMS_REQUIRED
                + "    Punkte: " + model.score + "    Züge: " + model.moves
                + (paused ? "    PAUSE" : ""));
        messageLabel.setText(model.message + "    |    Pfeile/WASD: bewegen   SPACE: warten   P: Pause   R: Neustart");
        boardPanel.repaint();
    }

    public static void main(String[] args) {
        if (args.length > 0 && "--self-test".equals(args[0])) {
            runSelfTests();
            return;
        }
        SwingUtilities.invokeLater(() -> new BoulderDashQuest().setVisible(true));
    }

    private static void runSelfTests() {
        int passed = 0;
        passed += check("deterministic reset", testDeterministicReset());
        passed += check("dirt is cleared", testDigDirt());
        passed += check("gem is collected", testCollectGem());
        passed += check("wall blocks movement", testWallBlocksMovement());
        passed += check("rock can be pushed", testPushRock());
        passed += check("rock cannot be pushed into dirt", testBlockedPush());
        passed += check("rock falls exactly one tile per turn", testRockFallsOneTile());
        passed += check("falling rock ends the quest", testRockHitsPlayer());
        passed += check("exit stays locked before gem target", testLockedExit());
        passed += check("exit completes quest after gem target", testWinAtExit());
        System.out.println("BoulderDashQuest self-test: " + passed + "/10 passed.");
    }

    private static int check(String name, boolean passed) {
        if (!passed) {
            throw new IllegalStateException("FAILED: " + name);
        }
        System.out.println("PASS: " + name);
        return 1;
    }

    private static boolean testDeterministicReset() {
        GameModel model = new GameModel();
        String first = model.snapshot();
        model.movePlayer(1, 0);
        model.reset();
        return first.equals(model.snapshot());
    }

    private static boolean testDigDirt() {
        GameModel model = new GameModel();
        model.tiles[1][5] = Tile.DIRT;
        model.playerX = 4;
        model.playerY = 1;
        return model.movePlayer(1, 0) && model.tiles[1][5] == Tile.EMPTY;
    }

    private static boolean testCollectGem() {
        GameModel model = new GameModel();
        model.tiles[1][2] = Tile.GEM;
        return model.movePlayer(1, 0) && model.gemsCollected == 1 && model.score == 10;
    }

    private static boolean testWallBlocksMovement() {
        GameModel model = new GameModel();
        int originalMoves = model.moves;
        return !model.movePlayer(0, -1) && model.playerY == 1 && model.moves == originalMoves;
    }

    private static boolean testPushRock() {
        GameModel model = new GameModel();
        model.tiles[1][2] = Tile.ROCK;
        model.tiles[1][3] = Tile.EMPTY;
        return model.movePlayer(1, 0) && model.playerX == 2
                && model.tiles[1][2] == Tile.EMPTY && model.tiles[1][3] == Tile.ROCK;
    }

    private static boolean testBlockedPush() {
        GameModel model = new GameModel();
        model.tiles[1][2] = Tile.ROCK;
        model.tiles[1][3] = Tile.DIRT;
        int originalMoves = model.moves;
        return !model.movePlayer(1, 0) && model.playerX == 1 && model.moves == originalMoves;
    }

    private static boolean testRockFallsOneTile() {
        GameModel model = new GameModel();
        model.tiles[4][4] = Tile.ROCK;
        model.tiles[5][4] = Tile.EMPTY;
        model.tiles[6][4] = Tile.EMPTY;
        model.tickEnvironment();
        return model.tiles[5][4] == Tile.ROCK && model.tiles[6][4] == Tile.EMPTY;
    }

    private static boolean testRockHitsPlayer() {
        GameModel model = new GameModel();
        model.playerX = 5;
        model.playerY = 5;
        model.tiles[4][5] = Tile.ROCK;
        model.tiles[5][5] = Tile.EMPTY;
        model.tickEnvironment();
        return model.gameOver && !model.won;
    }

    private static boolean testLockedExit() {
        GameModel model = new GameModel();
        model.playerX = GameModel.WIDTH - 3;
        model.playerY = GameModel.HEIGHT - 2;
        return !model.movePlayer(1, 0) && !model.gameOver;
    }

    private static boolean testWinAtExit() {
        GameModel model = new GameModel();
        model.playerX = GameModel.WIDTH - 3;
        model.playerY = GameModel.HEIGHT - 2;
        model.gemsCollected = GameModel.GEMS_REQUIRED;
        return model.movePlayer(1, 0) && model.gameOver && model.won;
    }

    private enum Tile { WALL, EMPTY, DIRT, ROCK, GEM, EXIT }

    private static final class GameModel {
        static final int WIDTH = 20;
        static final int HEIGHT = 13;
        static final int GEMS_REQUIRED = 6;

        final Tile[][] tiles = new Tile[HEIGHT][WIDTH];
        int playerX;
        int playerY;
        int gemsCollected;
        int score;
        int moves;
        boolean gameOver;
        boolean won;
        String message;

        GameModel() {
            reset();
        }

        void reset() {
            for (int y = 0; y < HEIGHT; y++) {
                for (int x = 0; x < WIDTH; x++) {
                    tiles[y][x] = (x == 0 || y == 0 || x == WIDTH - 1 || y == HEIGHT - 1)
                            ? Tile.WALL : Tile.DIRT;
                }
            }

            playerX = 1;
            playerY = 1;
            for (int x = 1; x <= 4; x++) tiles[1][x] = Tile.EMPTY;

            // Fixed, reproducible starter level. Interior is diggable; boundary walls are not.
            place(Tile.GEM, 5, 1);
            place(Tile.GEM, 8, 2);
            place(Tile.GEM, 15, 2);
            place(Tile.GEM, 4, 5);
            place(Tile.GEM, 10, 6);
            place(Tile.GEM, 16, 7);
            place(Tile.GEM, 7, 9);
            place(Tile.GEM, 14, 10);

            place(Tile.ROCK, 10, 1);
            place(Tile.ROCK, 12, 3);
            place(Tile.ROCK, 6, 5);
            place(Tile.ROCK, 11, 7);
            place(Tile.ROCK, 15, 9);
            place(Tile.ROCK, 4, 10);
            place(Tile.EXIT, WIDTH - 2, HEIGHT - 2);

            gemsCollected = 0;
            score = 0;
            moves = 0;
            gameOver = false;
            won = false;
            message = "Quest gestartet: Sammle mindestens 6 von 8 Edelsteinen.";
        }

        private void place(Tile tile, int x, int y) {
            tiles[y][x] = tile;
        }

        boolean movePlayer(int dx, int dy) {
            if (gameOver || Math.abs(dx) + Math.abs(dy) != 1) return false;

            int nextX = playerX + dx;
            int nextY = playerY + dy;
            Tile target = tiles[nextY][nextX];

            if (target == Tile.WALL) {
                message = "Hier ist eine massive Begrenzung.";
                return false;
            }

            if (target == Tile.ROCK) {
                if (dy != 0) {
                    message = "Felsen lassen sich nur horizontal schieben.";
                    return false;
                }
                int beyondX = nextX + dx;
                if (tiles[nextY][beyondX] != Tile.EMPTY) {
                    message = "Zum Schieben braucht der Felsen ein freies Feld.";
                    return false;
                }
                tiles[nextY][beyondX] = Tile.ROCK;
                tiles[nextY][nextX] = Tile.EMPTY;
            }

            if (target == Tile.EXIT && gemsCollected < GEMS_REQUIRED) {
                message = "Ausgang verschlossen: Noch " + (GEMS_REQUIRED - gemsCollected) + " Edelsteine sammeln.";
                return false;
            }

            if (target == Tile.DIRT) {
                tiles[nextY][nextX] = Tile.EMPTY;
            } else if (target == Tile.GEM) {
                tiles[nextY][nextX] = Tile.EMPTY;
                gemsCollected++;
                score += 10;
                message = "Edelstein gefunden! Weiter so.";
            }

            playerX = nextX;
            playerY = nextY;
            moves++;

            if (target == Tile.EXIT) {
                gameOver = true;
                won = true;
                score += 100;
                message = "QUEST ERFOLGREICH! Ausgang erreicht. +100 Bonuspunkte.";
                return true;
            }

            tickEnvironment();
            return true;
        }

        void waitTurn() {
            if (!gameOver) {
                moves++;
                message = "Eine Runde gewartet. Beobachte die fallenden Felsen.";
                tickEnvironment();
            }
        }

        void tickEnvironment() {
            if (gameOver) return;
            // Bottom-to-top update: a rock can fall at most one cell per turn.
            for (int y = HEIGHT - 2; y >= 1; y--) {
                for (int x = 1; x < WIDTH - 1; x++) {
                    if (tiles[y][x] != Tile.ROCK || tiles[y + 1][x] != Tile.EMPTY) continue;
                    if (playerX == x && playerY == y + 1) {
                        gameOver = true;
                        won = false;
                        message = "Ein Felsen hat dich getroffen. R startet die Quest neu.";
                        return;
                    }
                    tiles[y + 1][x] = Tile.ROCK;
                    tiles[y][x] = Tile.EMPTY;
                }
            }
        }

        String snapshot() {
            StringBuilder result = new StringBuilder();
            for (int y = 0; y < HEIGHT; y++) {
                for (int x = 0; x < WIDTH; x++) result.append(tiles[y][x].ordinal()).append(',');
                result.append('|');
            }
            result.append(playerX).append(':').append(playerY).append(':')
                    .append(gemsCollected).append(':').append(score).append(':').append(moves);
            return result.toString();
        }
    }

    private static final class BoardPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private final transient GameModel model;

        BoardPanel(GameModel model) {
            this.model = model;
            setPreferredSize(new Dimension(GameModel.WIDTH * CELL_SIZE + 24,
                    GameModel.HEIGHT * CELL_SIZE + 24));
            setBackground(new Color(16, 22, 30));
            setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        }

        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int ox = (getWidth() - GameModel.WIDTH * CELL_SIZE) / 2;
            int oy = (getHeight() - GameModel.HEIGHT * CELL_SIZE) / 2;

            for (int y = 0; y < GameModel.HEIGHT; y++) {
                for (int x = 0; x < GameModel.WIDTH; x++) {
                    int px = ox + x * CELL_SIZE;
                    int py = oy + y * CELL_SIZE;
                    Tile tile = model.tiles[y][x];
                    drawTile(g, tile, px, py);
                }
            }

            int playerPx = ox + model.playerX * CELL_SIZE;
            int playerPy = oy + model.playerY * CELL_SIZE;
            g.setColor(new Color(255, 205, 72));
            g.fillOval(playerPx + 7, playerPy + 7, CELL_SIZE - 14, CELL_SIZE - 14);
            g.setColor(new Color(80, 52, 18));
            g.setStroke(new BasicStroke(2f));
            g.drawOval(playerPx + 7, playerPy + 7, CELL_SIZE - 14, CELL_SIZE - 14);

            if (model.gameOver) {
                g.setColor(new Color(0, 0, 0, 150));
                g.fillRoundRect(ox + 110, oy + 190, GameModel.WIDTH * CELL_SIZE - 220, 95, 16, 16);
                g.setColor(Color.WHITE);
                g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 23));
                String text = model.won ? "QUEST COMPLETE!" : "TRY AGAIN";
                int textWidth = g.getFontMetrics().stringWidth(text);
                g.drawString(text, (getWidth() - textWidth) / 2, oy + 246);
            }
            g.dispose();
        }

        private void drawTile(Graphics2D g, Tile tile, int x, int y) {
            switch (tile) {
                case WALL:
                    g.setColor(new Color(67, 78, 91));
                    g.fillRect(x, y, CELL_SIZE, CELL_SIZE);
                    g.setColor(new Color(100, 113, 127));
                    g.drawRect(x + 2, y + 2, CELL_SIZE - 5, CELL_SIZE - 5);
                    break;
                case DIRT:
                    g.setColor(new Color(126, 78, 43));
                    g.fillRect(x, y, CELL_SIZE, CELL_SIZE);
                    g.setColor(new Color(151, 99, 58));
                    g.drawLine(x + 6, y + 12, x + 17, y + 8);
                    g.drawLine(x + 22, y + 28, x + 32, y + 24);
                    break;
                case ROCK:
                    g.setColor(new Color(28, 35, 44));
                    g.fillRect(x, y, CELL_SIZE, CELL_SIZE);
                    g.setColor(new Color(135, 148, 162));
                    g.fillOval(x + 5, y + 5, CELL_SIZE - 10, CELL_SIZE - 10);
                    g.setColor(new Color(205, 213, 221));
                    g.drawArc(x + 8, y + 7, CELL_SIZE - 18, CELL_SIZE - 18, 30, 120);
                    break;
                case GEM:
                    g.setColor(new Color(28, 35, 44));
                    g.fillRect(x, y, CELL_SIZE, CELL_SIZE);
                    g.setColor(new Color(60, 220, 235));
                    int[] xs = {x + CELL_SIZE / 2, x + CELL_SIZE - 8, x + CELL_SIZE / 2, x + 8};
                    int[] ys = {y + 5, y + CELL_SIZE / 2, y + CELL_SIZE - 5, y + CELL_SIZE / 2};
                    g.fillPolygon(xs, ys, 4);
                    break;
                case EXIT:
                    g.setColor(new Color(28, 35, 44));
                    g.fillRect(x, y, CELL_SIZE, CELL_SIZE);
                    g.setColor(new Color(70, 180, 105));
                    g.fillRoundRect(x + 8, y + 5, CELL_SIZE - 16, CELL_SIZE - 10, 7, 7);
                    g.setColor(Color.WHITE);
                    g.drawOval(x + CELL_SIZE - 15, y + CELL_SIZE / 2 - 2, 3, 3);
                    break;
                case EMPTY:
                default:
                    g.setColor(new Color(28, 35, 44));
                    g.fillRect(x, y, CELL_SIZE, CELL_SIZE);
                    break;
            }
            g.setColor(new Color(255, 255, 255, 18));
            g.drawRect(x, y, CELL_SIZE, CELL_SIZE);
        }
    }
}
