package matrixgame.boulderdash;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Matrixgame Boulder Dash – 2D Grid MVP
 *
 * Controls:
 *   Arrow keys / WASD = move
 *   SPACE             = wait one turn
 *   R                 = restart
 *   P                 = pause/resume
 *
 * The playable world always uses grid coordinates.
 * The Analysis tab can project entities onto selectable data axes.
 * This keeps game topology separate from analytical visualization.
 *
 * Java: 17+
 */
public final class MatrixgameBoulderDash extends JFrame {
    private final GameModel model = new GameModel(GameConfig.defaultConfig());
    private final GridPanel gridPanel = new GridPanel(model);
    private final ProjectionPanel projectionPanel = new ProjectionPanel(model);
    private final LevelEditorPanel editorPanel = new LevelEditorPanel(model, this::refreshViews);
    private final javax.swing.Timer timer;
    private boolean paused = false;

    private final JComboBox<Axis> xAxis = new JComboBox<>(Axis.values());
    private final JComboBox<Axis> yAxis = new JComboBox<>(Axis.values());

    public MatrixgameBoulderDash() {
        super("Matrixgame – Boulder Dash Grid MVP");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Spielwelt", gridPanel);
        tabs.addTab("Variablen-Canvas", projectionPanel);
        tabs.addTab("Level-Editor", editorPanel);
        add(tabs, BorderLayout.CENTER);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.add(new JLabel("Canvas X:"));
        xAxis.setSelectedItem(Axis.GRID_X);
        controls.add(xAxis);
        controls.add(new JLabel("Canvas Y:"));
        yAxis.setSelectedItem(Axis.GRID_Y);
        controls.add(yAxis);

        JButton applyAxes = new JButton("Achsen anwenden");
        applyAxes.addActionListener(e -> {
            Axis x = (Axis) xAxis.getSelectedItem();
            Axis y = (Axis) yAxis.getSelectedItem();
            if (x == y) {
                JOptionPane.showMessageDialog(this,
                        "Bitte für X und Y unterschiedliche Variablen wählen.",
                        "Achsenwahl", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            projectionPanel.setAxes(x, y);
            tabs.setSelectedComponent(projectionPanel);
        });
        controls.add(applyAxes);

        JButton restart = new JButton("Neustart (R)");
        restart.addActionListener(e -> restartGame());
        controls.add(restart);

        JButton settings = new JButton("Einstellungen");
        settings.addActionListener(e -> showSettingsDialog()); controls.add(settings);
        JButton loadLevel = new JButton("Level laden");
        loadLevel.addActionListener(e -> loadLevelFromFile()); controls.add(loadLevel);
        JButton saveLevel = new JButton("Level speichern");
        saveLevel.addActionListener(e -> saveLevelToFile()); controls.add(saveLevel);
        JButton exportSnapshot = new JButton("WorldSnapshot exportieren");
        exportSnapshot.addActionListener(e -> saveWorldSnapshotToFile()); controls.add(exportSnapshot);

        JButton pause = new JButton("Pause (P)");
        pause.addActionListener(e -> togglePause());
        controls.add(pause);
        add(controls, BorderLayout.NORTH);

        JLabel help = new JLabel(
                "  Pfeile/WASD: bewegen | Leertaste: warten | Felsen horizontal schieben | "
                + "R: Neustart | P: Pause  —  Canvas-Achsen wirken nur auf die Analyseansicht");
        help.setBorder(BorderFactory.createEmptyBorder(5, 8, 7, 8));
        add(help, BorderLayout.SOUTH);

        bindKeys();

        timer = new javax.swing.Timer(model.config.tickMillis, e -> {
            if (!paused && !model.isGameOver()) {
                model.tickEnvironment();
                refreshViews();
            }
        });
        timer.setDelay(model.config.tickMillis);
        if (model.config.realtimeMode) timer.start();

        pack();
        setMinimumSize(new Dimension(850, 650));
        setLocationRelativeTo(null);
    }

    private void bindKeys() {
        JRootPane root = getRootPane();
        InputMap im = root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = root.getActionMap();

        bind(im, am, "UP", "moveUp", () -> movePlayerInput(0, -1));
        bind(im, am, "W", "moveUpW", () -> movePlayerInput(0, -1));
        bind(im, am, "DOWN", "moveDown", () -> movePlayerInput(0, 1));
        bind(im, am, "S", "moveDownS", () -> movePlayerInput(0, 1));
        bind(im, am, "LEFT", "moveLeft", () -> movePlayerInput(-1, 0));
        bind(im, am, "A", "moveLeftA", () -> movePlayerInput(-1, 0));
        bind(im, am, "RIGHT", "moveRight", () -> movePlayerInput(1, 0));
        bind(im, am, "D", "moveRightD", () -> movePlayerInput(1, 0));
        bind(im, am, "SPACE", "waitTurn", () -> {
            if (!paused && !model.isGameOver()) {
                if (model.performWait()) refreshViews();
            }
        });
        bind(im, am, "R", "restart", this::restartGame);
        bind(im, am, "P", "pause", this::togglePause);
    }

    private void bind(InputMap im, ActionMap am, String key, String name, Runnable action) {
        im.put(KeyStroke.getKeyStroke(key), name);
        am.put(name, new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { action.run(); }
        });
    }

    private void movePlayerInput(int dx, int dy) {
        if (paused || model.isGameOver()) return;
        if (model.performMove(dx, dy)) refreshViews();
    }

    private void restartGame() {
        model.reset();
        paused = false;
        refreshViews();
    }

    private void togglePause() {
        paused = !paused;
        refreshViews();
    }

    private void showSettingsDialog() {
        GameConfig old = model.config;
        JTextField width = new JTextField(Integer.toString(old.width));
        JTextField height = new JTextField(Integer.toString(old.height));
        JTextField seed = new JTextField(Long.toString(old.seed));
        JTextField dirt = new JTextField(Double.toString(old.dirtDensity));
        JTextField rocks = new JTextField(Integer.toString(old.rockCount));
        JTextField gems = new JTextField(Integer.toString(old.gemCount));
        JTextField target = new JTextField(Integer.toString(old.gemsRequired));
        JCheckBox realtime = new JCheckBox("Echtzeitmodus", old.realtimeMode);
        JPanel panel = new JPanel(new GridLayout(0, 2, 6, 6));
        panel.add(new JLabel("Breite")); panel.add(width);
        panel.add(new JLabel("Höhe")); panel.add(height);
        panel.add(new JLabel("Seed")); panel.add(seed);
        panel.add(new JLabel("Erd-Dichte (0–1)")); panel.add(dirt);
        panel.add(new JLabel("Felsanzahl")); panel.add(rocks);
        panel.add(new JLabel("Edelsteinanzahl")); panel.add(gems);
        panel.add(new JLabel("Edelsteinziel")); panel.add(target);
        panel.add(new JLabel("Spielmodus")); panel.add(realtime);
        int result = JOptionPane.showConfirmDialog(this, panel, "BoulderDash – Welt konfigurieren",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;
        try {
            GameConfig next = new GameConfig(Integer.parseInt(width.getText().trim()),
                    Integer.parseInt(height.getText().trim()), Long.parseLong(seed.getText().trim()),
                    Double.parseDouble(dirt.getText().trim()), Integer.parseInt(rocks.getText().trim()),
                    Integer.parseInt(gems.getText().trim()), Integer.parseInt(target.getText().trim()),
                    old.tickMillis, realtime.isSelected());
            model.configure(next);
            timer.setDelay(next.tickMillis);
            if (next.realtimeMode && !paused) timer.start(); else timer.stop();
            refreshViews();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Ungültige Konfiguration", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadLevelFromFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("BoulderDash-Level als JSON laden");
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            String json = Files.readString(chooser.getSelectedFile().toPath(), StandardCharsets.UTF_8);
            model.applyLevel(LevelDefinition.fromJson(json));
            paused = false;
            if (model.config.realtimeMode && !paused) timer.start(); else timer.stop();
            refreshViews();
        } catch (IOException | RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Level wurde nicht geladen: " + ex.getMessage(),
                    "Import fehlgeschlagen", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveLevelToFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("BoulderDash-Level als JSON speichern");
        chooser.setSelectedFile(new java.io.File("boulderdash-level.json"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            Files.writeString(chooser.getSelectedFile().toPath(), model.toLevelDefinition().toJson(),
                    StandardCharsets.UTF_8);
        } catch (IOException | RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Level wurde nicht gespeichert: " + ex.getMessage(),
                    "Export fehlgeschlagen", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveWorldSnapshotToFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("BoulderDash WorldSnapshot als JSON speichern");
        chooser.setSelectedFile(new java.io.File("boulderdash-worldsnapshot.json"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            String snapshot = exportWorldSnapshot(model);
            Files.writeString(chooser.getSelectedFile().toPath(), snapshot, StandardCharsets.UTF_8);
        } catch (IOException | RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "WorldSnapshot wurde nicht gespeichert: " + ex.getMessage(),
                    "Snapshot-Export fehlgeschlagen", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshViews() {
        gridPanel.setPaused(paused);
        gridPanel.repaint();
        projectionPanel.repaint();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MatrixgameBoulderDash().setVisible(true));
    }

    static final class GameConfig {
        final int width, height;
        final long seed;
        final double dirtDensity;
        final int rockCount, gemCount, gemsRequired, tickMillis;
        final boolean realtimeMode;
        GameConfig(int width, int height, long seed, double dirtDensity, int rockCount, int gemCount, int gemsRequired, int tickMillis, boolean realtimeMode) {
            if (width < 8 || height < 8) throw new IllegalArgumentException("Spielfeld muss mindestens 8x8 sein.");
            if (dirtDensity < 0 || dirtDensity > 1 || rockCount < 0 || gemCount < 0 || gemsRequired < 0 || gemsRequired > gemCount || tickMillis < 1) throw new IllegalArgumentException("Ungültige Spielkonfiguration.");
            if (rockCount + gemCount + 1 > (width - 2) * (height - 2) - 5) throw new IllegalArgumentException("Zu viele Objekte für diese Spielfeldgröße.");
            this.width=width; this.height=height; this.seed=seed; this.dirtDensity=dirtDensity;
            this.rockCount=rockCount; this.gemCount=gemCount; this.gemsRequired=gemsRequired; this.tickMillis=tickMillis; this.realtimeMode=realtimeMode;
        }
        static GameConfig defaultConfig() { return new GameConfig(28,18,42L,0.70,34,13,5,130,false); }
    }

    enum Tile { EMPTY, DIRT, ROCK, GEM, EXIT }

    enum EntityType { PLAYER, ROCK, GEM, EXIT }

    enum Axis {
        GRID_X("Grid X"), GRID_Y("Grid Y"),
        ENERGY("Energie"), MOTIVATION("Motivation"),
        COOPERATION("Kooperation"), STRESS("Stress"),
        HEALTH("Gesundheit"), SCORE("Punktzahl"), AGE("Alter");

        final String label;
        Axis(String label) { this.label = label; }
        @Override public String toString() { return label; }
    }

    static final class Entity {
        final String id;
        final EntityType type;
        double x, y;
        double energy, motivation, cooperation, stress, health, score, age;

        Entity(String id, EntityType type, double x, double y) {
            this.id = id;
            this.type = type;
            this.x = x;
            this.y = y;
            this.energy = 0.8;
            this.motivation = 0.7;
            this.cooperation = 0.5;
            this.stress = 0.1;
            this.health = 1.0;
        }

        double value(Axis axis) {
            return switch (axis) {
                case GRID_X -> x;
                case GRID_Y -> y;
                case ENERGY -> energy;
                case MOTIVATION -> motivation;
                case COOPERATION -> cooperation;
                case STRESS -> stress;
                case HEALTH -> health;
                case SCORE -> score;
                case AGE -> age;
            };
        }
    }

    static final class GameModel {
        GameConfig config;
        int width, height;
        long seed;
        Random random;
        LevelDefinition activeLevel;
        Tile[][] map;
        final List<Entity> entities = new ArrayList<>();
        // Diagnostic metric used to guard the cost of rebuilding the projection entity index.
        long entityRebuildCount = 0;
        Entity player;
        int gemsCollected = 0;
        int gemsRequired;
        int score = 0;
        int ticks = 0;
        boolean gameOver = false;
        String message;

        GameModel(int width, int height, long seed) { this(new GameConfig(width,height,seed,0.70,34,13,5,130,false)); }

        GameModel(GameConfig config) {
            this.config = Objects.requireNonNull(config, "config");
            this.width = config.width; this.height = config.height; this.seed = config.seed;
            this.gemsRequired = config.gemsRequired;
            this.message = "Sammle mindestens " + gemsRequired + " Edelsteine und erreiche den Ausgang.";
            this.random = new Random(seed); reset();
        }

        void configure(GameConfig next) {
            config = Objects.requireNonNull(next, "config");
            width = next.width; height = next.height; seed = next.seed;
            gemsRequired = next.gemsRequired; random = new Random(seed); activeLevel = null;
            resetGenerated();
        }

        void reset() {
            if (activeLevel != null) { applyLevel(activeLevel); return; }
            resetGenerated();
        }

        private void resetGenerated() {
            random.setSeed(seed);
            map = new Tile[height][width];
            entities.clear();
            gemsCollected = 0;
            score = 0;
            ticks = 0;
            gameOver = false;
            message = "Sammle mindestens " + gemsRequired + " Edelsteine und erreiche den Ausgang.";

            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    if (x == 0 || y == 0 || x == width - 1 || y == height - 1) {
                        map[y][x] = Tile.ROCK;
                    } else {
                        map[y][x] = random.nextDouble() < config.dirtDensity ? Tile.DIRT : Tile.EMPTY;
                    }
                }
            }

            player = new Entity("PLAYER", EntityType.PLAYER, 1, 1);
            player.energy = 1.0;
            player.motivation = 0.85;
            player.cooperation = 0.65;
            player.stress = 0.05;
            entities.add(player);
            map[1][1] = Tile.EMPTY;

            place(Tile.EXIT, width - 2, height - 2);
            for (int x = 1; x <= 4; x++) map[1][x] = Tile.EMPTY;
            for (int y = 1; y <= 3; y++) map[y][1] = Tile.EMPTY;
            placeRandom(Tile.ROCK, config.rockCount);
            placeRandom(Tile.GEM, config.gemCount);
            rebuildEntities();
        }

        void applyLevel(LevelDefinition level) {
            Objects.requireNonNull(level, "level").validate();
            Tile[][] nextMap = new Tile[level.height()][level.width()];
            Entity nextPlayer = null;
            for (int y = 0; y < level.height(); y++) {
                String row = level.rows().get(y);
                for (int x = 0; x < widthOf(level); x++) {
                    char tile = row.charAt(x);
                    switch (tile) {
                        case '#' -> nextMap[y][x] = Tile.ROCK;
                        case '.' -> nextMap[y][x] = Tile.EMPTY;
                        case 'd' -> nextMap[y][x] = Tile.DIRT;
                        case 'R' -> nextMap[y][x] = Tile.ROCK;
                        case 'G' -> nextMap[y][x] = Tile.GEM;
                        case 'E' -> nextMap[y][x] = Tile.EXIT;
                        case 'P' -> { nextMap[y][x] = Tile.EMPTY; nextPlayer = new Entity("PLAYER", EntityType.PLAYER, x, y); }
                        default -> throw new IllegalArgumentException("Unbekanntes Level-Zeichen: " + tile);
                    }
                }
            }
            int nextWidth = level.width(), nextHeight = level.height();
            int rocks = 0, gems = 0;
            for (int y = 1; y < nextHeight - 1; y++) {
                for (int x = 1; x < nextWidth - 1; x++) {
                    if (nextMap[y][x] == Tile.ROCK) rocks++;
                    if (nextMap[y][x] == Tile.GEM) gems++;
                }
            }
            GameConfig nextConfig = new GameConfig(nextWidth, nextHeight, level.seed(), 0.0,
                    rocks, gems, level.requiredGems(), config.tickMillis, config.realtimeMode);
            // Commit the new world only after parsing and validation have fully succeeded.
            width = nextWidth; height = nextHeight; seed = level.seed(); config = nextConfig;
            random = new Random(seed); activeLevel = level; map = nextMap; player = nextPlayer;
            entities.clear(); entities.add(player);
            gemsCollected = 0; score = 0; ticks = 0; gameOver = false;
            gemsRequired = level.requiredGems();
            message = "Eigenes Level: Sammle " + gemsRequired + " Edelsteine und erreiche den Ausgang.";
            rebuildEntities();
        }

        private int widthOf(LevelDefinition level) { return level.width(); }

        LevelDefinition toLevelDefinition() {
            if (map[(int) player.y][(int) player.x] == Tile.EXIT)
                throw new IllegalStateException("Der Spieler steht bereits auf dem Ausgang. Bitte vor dem Export neu starten.");
            List<String> rows = new ArrayList<>();
            for (int y = 0; y < height; y++) {
                StringBuilder row = new StringBuilder(width);
                for (int x = 0; x < width; x++) {
                    if ((int) player.x == x && (int) player.y == y) { row.append('P'); continue; }
                    row.append(switch (map[y][x]) {
                        case EMPTY -> '.';
                        case DIRT -> 'd';
                        case ROCK -> (x == 0 || y == 0 || x == width - 1 || y == height - 1) ? '#' : 'R';
                        case GEM -> 'G';
                        case EXIT -> 'E';
                    });
                }
                rows.add(row.toString());
            }
            int remainingGems = 0;
            for (Tile[] row : map) for (Tile tile : row) if (tile == Tile.GEM) remainingGems++;
            // Export describes the current board as a fresh level, not an in-progress savegame.
            int exportTarget = Math.min(gemsRequired, remainingGems);
            return new LevelDefinition(LevelDefinition.CURRENT_SCHEMA_VERSION, width, height,
                    seed, exportTarget, rows);
        }

        int randomInteriorX() { return 2 + random.nextInt(width - 4); }
        int randomInteriorY() { return 2 + random.nextInt(height - 4); }

        void place(Tile tile, int x, int y) {
            if (map[y][x] == Tile.EMPTY || map[y][x] == Tile.DIRT) map[y][x] = tile;
        }

        void placeRandom(Tile tile, int count) {
            int placed=0, attempts=Math.max(100,width*height*10);
            while (placed<count && attempts-->0) { int x=randomInteriorX(), y=randomInteriorY(); if (map[y][x]==Tile.EMPTY || map[y][x]==Tile.DIRT) { map[y][x]=tile; placed++; } }
            for (int y=2; placed<count && y<height-1; y++) for (int x=2; placed<count && x<width-1; x++) if (map[y][x]==Tile.EMPTY || map[y][x]==Tile.DIRT) { map[y][x]=tile; placed++; }
            if (placed!=count) throw new IllegalStateException("Objektanzahl konnte nicht platziert werden: "+tile);
        }

        void rebuildEntities() {
            entityRebuildCount++;
            entities.removeIf(e -> e.type != EntityType.PLAYER);
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    if (map[y][x] == Tile.ROCK)
                        entities.add(new Entity("ROCK-" + x + "-" + y, EntityType.ROCK, x, y));
                    else if (map[y][x] == Tile.GEM)
                        entities.add(new Entity("GEM-" + x + "-" + y, EntityType.GEM, x, y));
                    else if (map[y][x] == Tile.EXIT)
                        entities.add(new Entity("EXIT", EntityType.EXIT, x, y));
                }
            }
        }

        boolean inside(int x, int y) {
            return x >= 0 && y >= 0 && x < width && y < height;
        }

        boolean performMove(int dx,int dy) { if (!movePlayer(dx,dy)) return false; tickEnvironment(); return true; }
        boolean performWait() { if (gameOver) return false; playerWait(); tickEnvironment(); return true; }

        boolean movePlayer(int dx, int dy) {
            if (gameOver) return false;
            int nx = (int) player.x + dx;
            int ny = (int) player.y + dy;
            if (!inside(nx, ny)) return false;

            Tile target = map[ny][nx];
            if (target == Tile.ROCK) {
                // Classic-style push: only horizontal, only into an empty cell.
                if (dy == 0) {
                    int beyondX = nx + dx;
                    if (inside(beyondX, ny) && map[ny][beyondX] == Tile.EMPTY) {
                        map[ny][beyondX] = Tile.ROCK;
                        map[ny][nx] = Tile.EMPTY;
                    } else return false;
                } else return false;
            } else if (target == Tile.DIRT) {
                map[ny][nx] = Tile.EMPTY;
                player.energy = clamp(player.energy - 0.004);
                player.score += 0.1;
            } else if (target == Tile.GEM) {
                map[ny][nx] = Tile.EMPTY;
                gemsCollected++;
                score += 10;
                player.score = score;
                player.motivation = clamp(player.motivation + 0.04);
            } else if (target == Tile.EXIT) {
                if (gemsCollected >= gemsRequired) {
                    gameOver = true;
                    message = "QUEST ERFOLGREICH! Ausgang erreicht.";
                } else {
                    message = "Ausgang verschlossen: " + gemsCollected + "/" + gemsRequired + " Edelsteine.";
                    return false;
                }
            }

            player.x = nx;
            player.y = ny;
            player.age++;
            player.energy = clamp(player.energy - 0.002);
            player.stress = clamp(player.stress + 0.001);
            if (player.energy <= 0.02) {
                gameOver = true;
                message = "Energie erschöpft. Drücke R für einen Neustart.";
            }
            // Entity projection is rebuilt once after the complete environment tick.
            // Avoid a second full-grid scan here; performMove() always follows with tickEnvironment().
            return true;
        }

        void playerWait() {
            player.age++;
            player.energy = clamp(player.energy + 0.01);
            player.stress = clamp(player.stress - 0.01);
        }

        void tickEnvironment() {
            ticks++;
            if (gameOver) { rebuildEntities(); return; }
            // Rocks fall one cell when the cell below is empty.
            for (int y = height - 2; y >= 1; y--) {
                for (int x = 1; x < width - 1; x++) {
                    if (map[y][x] != Tile.ROCK) continue;
                    if (map[y + 1][x] == Tile.EMPTY) {
                        if ((int) player.x == x && (int) player.y == y + 1) {
                            gameOver = true;
                            message = "Ein Felsen hat dich getroffen. Drücke R für Neustart.";
                        } else {
                            map[y + 1][x] = Tile.ROCK;
                            map[y][x] = Tile.EMPTY;
                        }
                    }
                }
            }
            rebuildEntities();
        }

        boolean isGameOver() { return gameOver; }
        static double clamp(double v) { return Math.max(0.0, Math.min(1.0, v)); }
    }

    static final class GridPanel extends JPanel {
        final GameModel model;
        boolean paused;
        GridPanel(GameModel model) {
            this.model = model;
            setPreferredSize(new Dimension(840, 540));
            setBackground(new Color(12, 16, 22));
        }
        void setPaused(boolean paused) { this.paused = paused; }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int cell = Math.min((getWidth() - 30) / model.width, (getHeight() - 90) / model.height);
            int ox = (getWidth() - cell * model.width) / 2;
            int oy = 52 + (getHeight() - 70 - cell * model.height) / 2;

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Monospaced", Font.BOLD, 14));
            g2.drawString("MATRIXGAME BOULDER DASH  |  Gems: " + model.gemsCollected
                    + "/" + model.gemsRequired + "  |  Score: " + model.score
                    + "  |  Tick: " + model.ticks + (paused ? "  |  PAUSE" : ""), 14, 22);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
            g2.setColor(new Color(190, 200, 215));
            g2.drawString(model.message, 14, 42);

            for (int y = 0; y < model.height; y++) {
                for (int x = 0; x < model.width; x++) {
                    int px = ox + x * cell, py = oy + y * cell;
                    Tile tile = model.map[y][x];
                    switch (tile) {
                        case EMPTY -> g2.setColor(new Color(22, 29, 39));
                        case DIRT -> g2.setColor(new Color(126, 78, 43));
                        case ROCK -> g2.setColor(new Color(115, 126, 139));
                        case GEM -> g2.setColor(new Color(30, 170, 190));
                        case EXIT -> g2.setColor(new Color(65, 145, 80));
                    }
                    g2.fillRect(px + 1, py + 1, cell - 2, cell - 2);
                    if (tile == Tile.DIRT) {
                        g2.setColor(new Color(160, 110, 68));
                        g2.drawLine(px + 4, py + cell / 2, px + cell - 4, py + cell / 2);
                    } else if (tile == Tile.ROCK) {
                        g2.setColor(new Color(190, 198, 208));
                        g2.drawOval(px + cell / 5, py + cell / 5, cell * 3 / 5, cell * 3 / 5);
                    } else if (tile == Tile.GEM) {
                        g2.setColor(new Color(180, 255, 255));
                        int[] xs = {px + cell / 2, px + cell * 3 / 4, px + cell / 2, px + cell / 4};
                        int[] ys = {py + cell / 6, py + cell / 2, py + cell * 5 / 6, py + cell / 2};
                        g2.fillPolygon(xs, ys, 4);
                    } else if (tile == Tile.EXIT) {
                        g2.setColor(Color.WHITE);
                        g2.drawRect(px + cell / 4, py + cell / 5, cell / 2, cell * 3 / 5);
                    }
                }
            }

            int px = ox + (int) model.player.x * cell;
            int py = oy + (int) model.player.y * cell;
            g2.setColor(new Color(255, 210, 65));
            g2.fillOval(px + cell / 6, py + cell / 6, cell * 2 / 3, cell * 2 / 3);
            g2.setColor(Color.BLACK);
            g2.drawOval(px + cell / 6, py + cell / 6, cell * 2 / 3, cell * 2 / 3);

            g2.dispose();
        }
    }

    static final class ProjectionPanel extends JPanel {
        final GameModel model;
        Axis xAxis = Axis.GRID_X;
        Axis yAxis = Axis.GRID_Y;

        ProjectionPanel(GameModel model) {
            this.model = model;
            setPreferredSize(new Dimension(840, 540));
            setBackground(new Color(12, 16, 22));
        }

        void setAxes(Axis x, Axis y) {
            xAxis = x;
            yAxis = y;
            repaint();
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int left = 75, right = getWidth() - 35, top = 65, bottom = getHeight() - 65;
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Monospaced", Font.BOLD, 14));
            g2.drawString("VARIABLE PROJECTION  |  X: " + xAxis + "  Y: " + yAxis, 18, 25);
            g2.setColor(new Color(100, 115, 135));
            g2.drawLine(left, bottom, right, bottom);
            g2.drawLine(left, top, left, bottom);

            List<Entity> data = new ArrayList<>(model.entities);
            double minX = Double.POSITIVE_INFINITY, maxX = Double.NEGATIVE_INFINITY;
            double minY = Double.POSITIVE_INFINITY, maxY = Double.NEGATIVE_INFINITY;
            for (Entity e : data) {
                minX = Math.min(minX, e.value(xAxis)); maxX = Math.max(maxX, e.value(xAxis));
                minY = Math.min(minY, e.value(yAxis)); maxY = Math.max(maxY, e.value(yAxis));
            }
            if (maxX - minX < 1e-9) maxX = minX + 1;
            if (maxY - minY < 1e-9) maxY = minY + 1;

            for (Entity e : data) {
                double vx = e.value(xAxis), vy = e.value(yAxis);
                int sx = (int) (left + 8 + (vx - minX) / (maxX - minX) * (right - left - 16));
                int sy = (int) (bottom - 8 - (vy - minY) / (maxY - minY) * (bottom - top - 16));
                g2.setColor(switch (e.type) {
                    case PLAYER -> new Color(255, 210, 65);
                    case ROCK -> new Color(155, 165, 180);
                    case GEM -> new Color(40, 205, 220);
                    case EXIT -> new Color(90, 190, 110);
                });
                int r = e.type == EntityType.PLAYER ? 9 : 5;
                g2.fillOval(sx - r, sy - r, r * 2, r * 2);
            }
            g2.setColor(new Color(190, 200, 215));
            g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
            g2.drawString(xAxis.toString() + "  [" + String.format(Locale.ROOT, "%.2f", minX)
                    + " … " + String.format(Locale.ROOT, "%.2f", maxX) + "]", left, getHeight() - 25);
            g2.rotate(-Math.PI / 2);
            g2.drawString(yAxis.toString(), -getHeight() + 18, 22);
            g2.dispose();
        }
    }

    static String exportWorldSnapshot(MatrixgameBoulderDash.GameModel model) {
        Objects.requireNonNull(model, "model");
        String canonical = buildCanonicalPayload(model);
        return "{\"snapshotId\":\"boulderdash-" + sha256(canonical) + "\","
                + canonical.substring(1);
    }

    private static String buildCanonicalPayload(MatrixgameBoulderDash.GameModel model) {
        if (model.map == null || model.map.length != model.height) {
            throw new IllegalArgumentException("GameModel grid is inconsistent.");
        }
        StringBuilder out = new StringBuilder(2048);
        out.append("{")
           .append("\"schemaVersion\":\"matrixgame.world-snapshot.v1\",")
           .append("\"modelVersion\":\"boulderdash-game-model-phase-3\",")
           .append("\"scenarioId\":").append(quote(
                   "boulderdash-seed-" + model.seed + "-" + model.width + "x" + model.height)).append(",")
           .append("\"epistemicStatus\":\"MODEL\",")
           .append("\"dataClass\":\"SIMULATION_STATE\",")
           .append("\"tick\":").append(model.ticks).append(",")
           .append("\"configuration\":{")
           .append("\"width\":").append(model.config.width).append(",")
           .append("\"height\":").append(model.config.height).append(",")
           .append("\"seed\":").append(model.config.seed).append(",")
           .append("\"dirtDensity\":").append(number(model.config.dirtDensity)).append(",")
           .append("\"rockCount\":").append(model.config.rockCount).append(",")
           .append("\"gemCount\":").append(model.config.gemCount).append(",")
           .append("\"gemsRequired\":").append(model.config.gemsRequired).append(",")
           .append("\"tickMillis\":").append(model.config.tickMillis).append(",")
           .append("\"realtimeMode\":").append(model.config.realtimeMode)
           .append("},")
           .append("\"status\":{")
           .append("\"score\":").append(model.score).append(",")
           .append("\"gemsCollected\":").append(model.gemsCollected).append(",")
           .append("\"gemsRequired\":").append(model.gemsRequired).append(",")
           .append("\"gameOver\":").append(model.gameOver)
           .append("},")
           .append("\"grid\":{")
           .append("\"width\":").append(model.width).append(",")
           .append("\"height\":").append(model.height).append(",")
           .append("\"rows\":[");
        for (int y = 0; y < model.height; y++) {
            if (model.map[y] == null || model.map[y].length != model.width) {
                throw new IllegalArgumentException("GameModel row " + y + " has invalid width.");
            }
            if (y > 0) out.append(",");
            StringBuilder row = new StringBuilder(model.width);
            for (int x = 0; x < model.width; x++) {
                MatrixgameBoulderDash.Tile tile = Objects.requireNonNull(
                        model.map[y][x], "grid tile " + x + "," + y);
                row.append(switch (tile) {
                    case EMPTY -> '.';
                    case DIRT -> 'd';
                    case ROCK -> (x == 0 || y == 0 || x == model.width - 1 || y == model.height - 1)
                            ? '#' : 'R';
                    case GEM -> 'G';
                    case EXIT -> 'E';
                });
            }
            out.append(quote(row.toString()));
        }
        out.append("]},\"entities\":[");
        List<MatrixgameBoulderDash.Entity> entities = new ArrayList<>(model.entities);
        entities.sort(Comparator.comparing(entity -> entity.id));
        for (int i = 0; i < entities.size(); i++) {
            MatrixgameBoulderDash.Entity entity = entities.get(i);
            if (entity == null || entity.id == null || entity.type == null) {
                throw new IllegalArgumentException("Entity identity and type are required.");
            }
            if (i > 0) out.append(",");
            out.append("{")
               .append("\"id\":").append(quote(entity.id)).append(",")
               .append("\"entityType\":").append(quote(entity.type.name())).append(",")
               .append("\"gridPosition\":{\"x\":").append(number(entity.x))
               .append(",\"y\":").append(number(entity.y)).append("},")
               .append("\"variables\":{")
               .append("\"energy\":").append(number(entity.energy)).append(",")
               .append("\"motivation\":").append(number(entity.motivation)).append(",")
               .append("\"cooperation\":").append(number(entity.cooperation)).append(",")
               .append("\"stress\":").append(number(entity.stress)).append(",")
               .append("\"health\":").append(number(entity.health)).append(",")
               .append("\"score\":").append(number(entity.score)).append(",")
               .append("\"age\":").append(number(entity.age))
               .append("},")
               .append("\"variableSemantics\":\"Symbolic game values only; not clinical or real-world measurements.\"")
               .append("}");
        }
        out.append("],")
           .append("\"units\":{")
           .append("\"gridPosition\":\"GRID_CELL\",")
           .append("\"energy\":\"GAME_UNIT\",")
           .append("\"motivation\":\"GAME_UNIT\",")
           .append("\"cooperation\":\"GAME_UNIT\",")
           .append("\"stress\":\"GAME_UNIT\",")
           .append("\"health\":\"GAME_UNIT\",")
           .append("\"score\":\"GAME_SCORE\",")
           .append("\"age\":\"GAME_TICK\"")
           .append("},")
           .append("\"provenance\":{")
           .append("\"source\":\"MatrixgameBoulderDash.GameModel\",")
           .append("\"seed\":").append(model.seed).append(",")
           .append("\"sourceType\":\"LOCAL_DETERMINISTIC_SIMULATION\"")
           .append("}")
           .append("}");
        return out.toString();
    }

    private static String number(double value) {
        if (!Double.isFinite(value)) throw new IllegalArgumentException("Snapshot numbers must be finite.");
        return Double.toString(value);
    }

    private static String quote(String value) {
        StringBuilder out = new StringBuilder(value.length() + 2).append('"');
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                default -> {
                    if (c < 0x20) out.append(String.format("\\u%04x", (int) c));
                    else out.append(c);
                }
            }
        }
        return out.append('"').toString();
    }

    private static String sha256(String value) {
        try {
            byte[] digest = java.security.MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(digest.length * 2);
            for (byte b : digest) hex.append(String.format("%02x", b & 0xff));
            return hex.toString();
        } catch (java.security.NoSuchAlgorithmException impossible) {
            throw new IllegalStateException("SHA-256 is required by the Java runtime.", impossible);
        }
    }

}
