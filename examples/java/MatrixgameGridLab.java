import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Queue;

/**
 * Matrixgame Grid Lab: a dependency-free 2D grid editor and strategy sandbox.
 *
 * Java compatibility: Java 11+ (validated with --release 11).
 * Run:       javac --release 11 -encoding UTF-8 MatrixgameGridLab.java
 *            java MatrixgameGridLab
 * Self-test: java MatrixgameGridLab --self-test
 *
 * The model is deliberately independent from the Swing UI so it can be tested
 * headlessly and later connected to the Matrixgame agent/quest modules.
 */
public final class MatrixgameGridLab extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final int BASE_TILE = 34;

    private transient GridModel model;
    private final BoardPanel board;
    private final JLabel statusLabel = new JLabel();
    private final JLabel hintLabel = new JLabel("Editor: Werkzeug wählen und Felder anklicken. Spiel: Pfeile/WASD.");
    private final JTextArea inspector = new JTextArea();
    private final Timer agentTimer;
    private final transient GridHistory history = new GridHistory();
    private Tile brush = Tile.DIRT;
    private boolean editorMode = true;
    private int selectedX = -1;
    private int selectedY = -1;

    private MatrixgameGridLab() {
        super("Matrixgame | Grid Lab");
        model = GridModel.createDefault();
        board = new BoardPanel();
        agentTimer = new Timer(260, e -> runAgentStep());

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));
        setMinimumSize(new Dimension(980, 650));
        setSize(1280, 850);
        setLocationRelativeTo(null);

        buildMenu();
        buildTopPanel();
        buildInspector();
        add(board, BorderLayout.CENTER);

        hintLabel.setBorder(BorderFactory.createEmptyBorder(4, 12, 10, 12));
        add(hintLabel, BorderLayout.SOUTH);
        bindKeys();
        refreshAll();
    }

    private void buildMenu() {
        JMenuBar bar = new JMenuBar();
        JMenu file = new JMenu("Datei");
        JMenuItem save = new JMenuItem("Level speichern…");
        save.addActionListener(e -> saveLevel());
        JMenuItem load = new JMenuItem("Level laden…");
        load.addActionListener(e -> loadLevel());
        JMenuItem reset = new JMenuItem("Standardlevel zurücksetzen");
        reset.addActionListener(e -> resetLevel());
        JMenu edit = new JMenu("Bearbeiten");
        JMenuItem undo = new JMenuItem("Rückgängig");
        undo.addActionListener(e -> undoEdit());
        JMenuItem redo = new JMenuItem("Wiederholen");
        redo.addActionListener(e -> redoEdit());
        edit.add(undo);
        edit.add(redo);
        JMenuItem exit = new JMenuItem("Beenden");
        exit.addActionListener(e -> dispose());
        file.add(save);
        file.add(load);
        file.addSeparator();
        file.add(reset);
        file.addSeparator();
        file.add(exit);
        bar.add(file);
        bar.add(edit);

        JMenu help = new JMenu("Hilfe");
        JMenuItem controls = new JMenuItem("Steuerung und Spielregeln");
        controls.addActionListener(e -> hintLabel.setText(
                "Editor: Werkzeug anklicken + Feld anklicken. Spiel: Pfeile/WASD, SPACE wartet, P pausiert, R setzt zurück. " +
                "Mausrad zoomt, rechte Maustaste verschiebt die Karte."));
        help.add(controls);
        bar.add(help);
        setJMenuBar(bar);
    }

    private void buildTopPanel() {
        JPanel outer = new JPanel(new BorderLayout(4, 4));
        JPanel tools = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        tools.setBorder(BorderFactory.createTitledBorder("Werkzeuge"));
        ButtonGroup group = new ButtonGroup();
        addBrush(tools, group, "Wand", Tile.WALL, false);
        addBrush(tools, group, "Erde", Tile.DIRT, true);
        addBrush(tools, group, "Leer", Tile.EMPTY, false);
        addBrush(tools, group, "Fels", Tile.ROCK, false);
        addBrush(tools, group, "Kristall", Tile.GEM, false);
        addBrush(tools, group, "Spieler", Tile.PLAYER, false);
        addBrush(tools, group, "Ausgang", Tile.EXIT, false);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 4));
        actions.setBorder(BorderFactory.createTitledBorder("Spielsteuerung"));
        actions.add(button("Editor", e -> setEditorMode(true)));
        actions.add(button("Spielen", e -> setEditorMode(false)));
        actions.add(button("Speichern", e -> saveLevel()));
        actions.add(button("Laden", e -> loadLevel()));
        actions.add(button("Reset", e -> resetLevel()));
        actions.add(button("↶ Undo", e -> undoEdit()));
        actions.add(button("↷ Redo", e -> redoEdit()));
        actions.add(button("Ziel −", e -> adjustGemTarget(-1)));
        actions.add(button("Ziel +", e -> adjustGemTarget(1)));
        actions.add(button("Agent: Schritt", e -> runAgentStep()));
        actions.add(button("Agent: Auto", e -> toggleAgent()));
        actions.add(button("Zoom +", e -> board.zoom(1.15)));
        actions.add(button("Zoom −", e -> board.zoom(1.0 / 1.15)));
        actions.add(button("Ansicht", e -> board.resetView()));

        statusLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        outer.add(tools, BorderLayout.NORTH);
        outer.add(actions, BorderLayout.CENTER);
        outer.add(statusLabel, BorderLayout.SOUTH);
        add(outer, BorderLayout.NORTH);
    }

    private void addBrush(JPanel panel, ButtonGroup group, String label, Tile tile, boolean selected) {
        JRadioButton radio = new JRadioButton(label, selected);
        radio.addActionListener(e -> {
            brush = tile;
            if (!editorMode) setEditorMode(true);
            hintLabel.setText("Werkzeug: " + label + " — Feld im Grid anklicken.");
        });
        group.add(radio);
        panel.add(radio);
    }

    private JButton button(String label, java.awt.event.ActionListener listener) {
        JButton button = new JButton(label);
        button.addActionListener(listener);
        return button;
    }

    private void buildInspector() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setPreferredSize(new Dimension(260, 100));
        panel.setBorder(BorderFactory.createTitledBorder("Didaktik / Zustand"));
        inspector.setEditable(false);
        inspector.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        inspector.setLineWrap(true);
        inspector.setWrapStyleWord(true);
        inspector.setBackground(new Color(247, 249, 250));
        panel.add(new JScrollPane(inspector), BorderLayout.CENTER);
        add(panel, BorderLayout.EAST);
    }

    private void bindKeys() {
        bind("UP", "move-up", () -> movePlayer(0, -1));
        bind("W", "move-up-w", () -> movePlayer(0, -1));
        bind("DOWN", "move-down", () -> movePlayer(0, 1));
        bind("S", "move-down-s", () -> movePlayer(0, 1));
        bind("LEFT", "move-left", () -> movePlayer(-1, 0));
        bind("A", "move-left-a", () -> movePlayer(-1, 0));
        bind("RIGHT", "move-right", () -> movePlayer(1, 0));
        bind("D", "move-right-d", () -> movePlayer(1, 0));
        bind("SPACE", "wait", this::waitTurn);
        bind("P", "pause-agent", this::toggleAgent);
        bind("R", "restart", this::resetLevel);
        bind("E", "editor", () -> setEditorMode(!editorMode));
        bind("ESCAPE", "stop-agent", () -> agentTimer.stop());
        bind("control Z", "undo-edit", this::undoEdit);
        bind("control Y", "redo-edit", this::redoEdit);
    }

    private void bind(String key, String name, Runnable action) {
        board.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(key), name);
        board.getActionMap().put(name, new AbstractAction() {
            private static final long serialVersionUID = 1L;
            @Override public void actionPerformed(ActionEvent e) { action.run(); }
        });
    }

    private void setEditorMode(boolean editor) {
        editorMode = editor;
        if (editor) agentTimer.stop();
        hintLabel.setText(editor
                ? "EDITOR: Werkzeug auswählen und Zellen anklicken. Spieler und Ausgang bleiben eindeutig."
                : "SPIEL: Pfeile/WASD bewegen. Erde wird gegraben; Felsen können horizontal geschoben werden.");
        refreshAll();
    }

    private void movePlayer(int dx, int dy) {
        if (editorMode || model.finished) return;
        model.move(dx, dy);
        refreshAll();
        if (model.finished) agentTimer.stop();
    }

    private void waitTurn() {
        if (editorMode || model.finished) return;
        model.waitTurn();
        refreshAll();
    }

    private void toggleAgent() {
        if (editorMode) setEditorMode(false);
        if (model.finished) return;
        if (agentTimer.isRunning()) {
            agentTimer.stop();
            hintLabel.setText("Agent pausiert. Mit Agent: Auto fortsetzen oder Agent: Schritt ausführen.");
        } else {
            agentTimer.start();
            hintLabel.setText("Agent läuft: BFS sucht den nächstgelegenen erreichbaren Kristall, danach den Ausgang.");
        }
    }

    private void adjustGemTarget(int delta) {
        int next = Math.max(1, Math.min(model.width * model.height, model.gemTarget + delta));
        if (next == model.gemTarget) return;
        GridModel before = model.snapshot();
        model.gemTarget = next;
        model.message = "Kristallziel auf " + next + " gesetzt.";
        history.commit(before, model);
        refreshAll();
    }

    private void undoEdit() {
        agentTimer.stop();
        GridModel previous = history.undo(model);
        if (previous == null) {
            hintLabel.setText("Nichts zum Rückgängigmachen vorhanden.");
            return;
        }
        model = previous;
        selectedX = -1;
        selectedY = -1;
        model.message = "Letzte Editor-Aktion rückgängig gemacht.";
        hintLabel.setText("Undo: Der vorherige Levelzustand wurde wiederhergestellt.");
        refreshAll();
    }

    private void redoEdit() {
        agentTimer.stop();
        GridModel next = history.redo(model);
        if (next == null) {
            hintLabel.setText("Nichts zum Wiederholen vorhanden.");
            return;
        }
        model = next;
        selectedX = -1;
        selectedY = -1;
        model.message = "Editor-Aktion wiederhergestellt.";
        hintLabel.setText("Redo: Die Änderung wurde erneut angewendet.");
        refreshAll();
    }

    private void runAgentStep() {
        if (model.finished) {
            agentTimer.stop();
            refreshAll();
            return;
        }
        boolean moved = model.agentStep();
        if (!moved || model.finished) agentTimer.stop();
        refreshAll();
    }

    private void resetLevel() {
        agentTimer.stop();
        GridModel before = model.snapshot();
        model = GridModel.createDefault();
        history.commit(before, model);
        selectedX = -1;
        selectedY = -1;
        refreshAll();
        hintLabel.setText("Standardlevel geladen. Starte im Editor oder wechsle in den Spielmodus.");
    }

    private void saveLevel() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Matrixgame-Grid-Level speichern");
        chooser.setFileFilter(new FileNameExtensionFilter("Matrixgame Grid (*.mgrid)", "mgrid"));
        chooser.setSelectedFile(new java.io.File("matrixgame-level.mgrid"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        java.io.File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".mgrid")) {
            file = new java.io.File(file.getParentFile(), file.getName() + ".mgrid");
        }
        try {
            Files.write(file.toPath(), model.encode().getBytes(StandardCharsets.UTF_8));
            hintLabel.setText("Level gespeichert: " + file.getName());
        } catch (IOException ex) {
            hintLabel.setText("Speichern fehlgeschlagen: " + ex.getMessage());
        }
    }

    private void loadLevel() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Matrixgame-Grid-Level laden");
        chooser.setFileFilter(new FileNameExtensionFilter("Matrixgame Grid (*.mgrid)", "mgrid"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            String content = new String(Files.readAllBytes(chooser.getSelectedFile().toPath()), StandardCharsets.UTF_8);
            GridModel loaded = GridModel.decode(content);
            agentTimer.stop();
            GridModel before = model.snapshot();
            model = loaded;
            history.commit(before, model);
            setEditorMode(true);
            hintLabel.setText("Level geladen: " + chooser.getSelectedFile().getName());
            refreshAll();
        } catch (IOException | IllegalArgumentException ex) {
            hintLabel.setText("Laden fehlgeschlagen: " + ex.getMessage());
        }
    }

    private void refreshAll() {
        statusLabel.setText(model.statusText(editorMode));
        inspector.setText(model.inspectorText(editorMode, selectedX, selectedY));
        inspector.setCaretPosition(0);
        board.repaint();
    }

    private final class BoardPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private double zoom = 1.0;
        private double offsetX;
        private double offsetY;
        private int dragX;
        private int dragY;
        private boolean dragging;
        private boolean paintDragging;
        private boolean strokeChanged;
        private transient GridModel strokeSnapshot;
        private int lastPaintX = -1;
        private int lastPaintY = -1;

        BoardPanel() {
            setBackground(new Color(24, 29, 34));
            setFocusable(true);
            setPreferredSize(new Dimension(900, 650));
            MouseAdapter mouse = new MouseAdapter() {
                @Override public void mousePressed(MouseEvent e) {
                    if (SwingUtilities.isRightMouseButton(e)) {
                        dragX = e.getX(); dragY = e.getY(); dragging = true;
                    } else if (SwingUtilities.isLeftMouseButton(e)) {
                        requestFocusInWindow();
                        Point cell = screenToCell(e.getX(), e.getY());
                        if (cell != null) {
                            if (editorMode) {
                                paintDragging = true;
                                strokeChanged = false;
                                strokeSnapshot = model.snapshot();
                                lastPaintX = -1;
                                lastPaintY = -1;
                                paintCell(cell);
                            } else {
                                selectedX = cell.x; selectedY = cell.y;
                                model.message = "Zelle (" + cell.x + ", " + cell.y + "): " + model.tileAt(cell.x, cell.y).label + ".";
                                refreshAll();
                            }
                        }
                    }
                }
                @Override public void mouseDragged(MouseEvent e) {
                    if (dragging && (e.getModifiersEx() & MouseEvent.BUTTON3_DOWN_MASK) != 0) {
                        offsetX += e.getX() - dragX;
                        offsetY += e.getY() - dragY;
                        dragX = e.getX(); dragY = e.getY(); repaint();
                    } else if (paintDragging && editorMode
                            && (e.getModifiersEx() & MouseEvent.BUTTON1_DOWN_MASK) != 0) {
                        Point cell = screenToCell(e.getX(), e.getY());
                        if (cell != null) paintCell(cell);
                    }
                }
                @Override public void mouseReleased(MouseEvent e) {
                    if (SwingUtilities.isRightMouseButton(e)) dragging = false;
                    if (SwingUtilities.isLeftMouseButton(e) && paintDragging) {
                        paintDragging = false;
                        if (strokeChanged && strokeSnapshot != null) history.commit(strokeSnapshot, model);
                        strokeSnapshot = null;
                        strokeChanged = false;
                        refreshAll();
                    }
                }

                private void paintCell(Point cell) {
                    if (cell.x == lastPaintX && cell.y == lastPaintY) return;
                    lastPaintX = cell.x;
                    lastPaintY = cell.y;
                    selectedX = cell.x;
                    selectedY = cell.y;
                    String before = model.encode();
                    boolean applied = model.setTile(cell.x, cell.y, brush);
                    if (applied && !before.equals(model.encode())) {
                        strokeChanged = true;
                        model.message = "Werkzeug " + brush.label + " auf (" + cell.x + ", " + cell.y + ") gesetzt.";
                    }
                    refreshAll();
                }
                @Override public void mouseWheelMoved(MouseWheelEvent e) {
                    zoom(e.getWheelRotation() < 0 ? 1.12 : 1.0 / 1.12);
                }
            };
            addMouseListener(mouse);
            addMouseMotionListener(mouse);
            addMouseWheelListener(mouse);
        }

        void zoom(double factor) { zoom = Math.max(0.55, Math.min(2.4, zoom * factor)); repaint(); }
        void resetView() { zoom = 1.0; offsetX = 0; offsetY = 0; repaint(); }
        int tileSize() { return Math.max(16, (int) Math.round(BASE_TILE * zoom)); }

        Point screenToCell(int sx, int sy) {
            int size = tileSize();
            int left = (getWidth() - model.width * size) / 2 + (int) offsetX;
            int top = (getHeight() - model.height * size) / 2 + (int) offsetY;
            int x = (sx - left) / size;
            int y = (sy - top) / size;
            if (sx < left || sy < top || x < 0 || y < 0 || x >= model.width || y >= model.height) return null;
            return new Point(x, y);
        }

        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int size = tileSize();
            int left = (getWidth() - model.width * size) / 2 + (int) offsetX;
            int top = (getHeight() - model.height * size) / 2 + (int) offsetY;
            for (int y = 0; y < model.height; y++) {
                for (int x = 0; x < model.width; x++) {
                    int px = left + x * size;
                    int py = top + y * size;
                    drawTile(g, model.tileAt(x, y), px, py, size);
                    g.setColor(new Color(18, 22, 26, 95));
                    g.drawRect(px, py, size, size);
                    if (x == selectedX && y == selectedY) {
                        g.setColor(new Color(255, 255, 255, 210));
                        g.setStroke(new BasicStroke(2f));
                        g.drawRect(px + 2, py + 2, size - 4, size - 4);
                    }
                }
            }
            g.setColor(new Color(235, 241, 245));
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
            g.drawString("GRID LAB  |  " + (editorMode ? "EDITOR" : "PLAY") + "  |  " + model.width + " × " + model.height,
                    12, 20);
            g.dispose();
        }

        private void drawTile(Graphics2D g, Tile tile, int x, int y, int size) {
            Color bg;
            switch (tile) {
                case WALL: bg = new Color(65, 75, 83); break;
                case DIRT: bg = new Color(117, 78, 48); break;
                case ROCK: bg = new Color(94, 103, 111); break;
                case GEM: bg = new Color(24, 76, 91); break;
                case EXIT: bg = new Color(22, 91, 56); break;
                case PLAYER: bg = new Color(56, 67, 87); break;
                default: bg = new Color(32, 42, 44); break;
            }
            g.setColor(bg);
            g.fillRect(x, y, size, size);
            int pad = Math.max(4, size / 5);
            switch (tile) {
                case WALL:
                    g.setColor(new Color(116, 128, 137));
                    g.drawLine(x + 3, y + size / 2, x + size - 3, y + size / 2);
                    g.drawLine(x + size / 2, y + 3, x + size / 2, y + size - 3);
                    break;
                case DIRT:
                    g.setColor(new Color(171, 126, 78));
                    g.fillOval(x + pad, y + pad, Math.max(3, size / 8), Math.max(3, size / 8));
                    g.fillOval(x + size - pad - 4, y + size - pad - 4, 4, 4);
                    break;
                case ROCK:
                    g.setColor(new Color(177, 186, 192));
                    g.fillOval(x + pad / 2, y + pad / 2, size - pad, size - pad);
                    g.setColor(new Color(225, 230, 233));
                    g.drawArc(x + pad, y + pad, size - 2 * pad, size - 2 * pad, 25, 115);
                    break;
                case GEM:
                    g.setColor(new Color(76, 232, 241));
                    int[] dx = {x + size / 2, x + size - pad, x + size / 2, x + pad};
                    int[] dy = {y + pad / 2, y + size / 2, y + size - pad / 2, y + size / 2};
                    g.fillPolygon(dx, dy, 4);
                    g.setColor(Color.WHITE);
                    g.drawLine(x + size / 2, y + pad, x + size - pad, y + size / 2);
                    break;
                case PLAYER:
                    g.setColor(new Color(255, 211, 76));
                    g.fillOval(x + pad, y + pad / 2, size - 2 * pad, size - 2 * pad);
                    g.setColor(new Color(37, 47, 61));
                    g.fillOval(x + size / 2 - 2, y + size / 2 - 3, 3, 3);
                    break;
                case EXIT:
                    g.setColor(new Color(100, 245, 158));
                    g.setStroke(new BasicStroke(Math.max(2f, size / 12f)));
                    g.drawRoundRect(x + pad / 2, y + pad / 2, size - pad, size - pad, 5, 5);
                    g.drawLine(x + size / 2, y + pad, x + size / 2, y + size - pad);
                    break;
                default: break;
            }
        }
    }

    private enum Tile {
        WALL('#', "Wand"), EMPTY('.', "Leer"), DIRT(':', "Erde"), ROCK('O', "Fels"),
        GEM('*', "Kristall"), PLAYER('P', "Spieler"), EXIT('X', "Ausgang");
        final char code;
        final String label;
        Tile(char code, String label) { this.code = code; this.label = label; }
        static Tile fromCode(char c) {
            for (Tile tile : values()) if (tile.code == c) return tile;
            throw new IllegalArgumentException("Unbekanntes Feldsymbol: " + c);
        }
    }

    private static final class GridModel {
        final int width;
        final int height;
        Tile[][] cells;
        int playerX;
        int playerY;
        int spawnX;
        int spawnY;
        int exitX;
        int exitY;
        int gemTarget = 4;
        int gemsCollected;
        int moves;
        int score;
        boolean finished;
        boolean won;
        String message = "Sammle vier Kristalle und erreiche den Ausgang.";

        GridModel(int width, int height) {
            if (width < 5 || width > 80 || height < 5 || height > 60) {
                throw new IllegalArgumentException("Grid-Größe außerhalb des erlaubten Bereichs.");
            }
            this.width = width;
            this.height = height;
            cells = new Tile[height][width];
            for (int y = 0; y < height; y++) for (int x = 0; x < width; x++) cells[y][x] = Tile.EMPTY;
        }

        static GridModel createDefault() {
            GridModel m = new GridModel(24, 16);
            for (int x = 0; x < m.width; x++) {
                m.cells[0][x] = Tile.WALL;
                m.cells[m.height - 1][x] = Tile.WALL;
            }
            for (int y = 0; y < m.height; y++) {
                m.cells[y][0] = Tile.WALL;
                m.cells[y][m.width - 1] = Tile.WALL;
            }
            for (int y = 1; y < m.height - 1; y++) {
                for (int x = 1; x < m.width - 1; x++) m.cells[y][x] = Tile.DIRT;
            }
            for (int x = 1; x <= 22; x++) m.cells[1][x] = Tile.EMPTY;
            for (int y = 1; y <= 14; y++) m.cells[y][6] = Tile.EMPTY;
            for (int x = 6; x <= 21; x++) m.cells[8][x] = Tile.EMPTY;
            for (int y = 8; y <= 14; y++) m.cells[y][18] = Tile.EMPTY;
            for (int x = 3; x <= 21; x++) m.cells[14][x] = Tile.EMPTY;
            for (int y = 3; y <= 6; y++) m.cells[y][12] = Tile.WALL;
            m.cells[5][12] = Tile.DIRT;
            for (int x = 14; x <= 17; x++) m.cells[4][x] = Tile.WALL;
            m.cells[4][16] = Tile.DIRT;
            m.cells[1][1] = Tile.EMPTY;
            m.playerX = 1; m.playerY = 1; m.spawnX = 1; m.spawnY = 1;
            m.cells[14][22] = Tile.EXIT;
            m.exitX = 22; m.exitY = 14;
            m.cells[1][5] = Tile.GEM;
            m.cells[6][8] = Tile.GEM;
            m.cells[8][15] = Tile.GEM;
            m.cells[12][18] = Tile.GEM;
            m.cells[13][4] = Tile.GEM;
            m.cells[10][10] = Tile.GEM;
            m.cells[5][19] = Tile.GEM;
            m.cells[3][8] = Tile.ROCK;
            m.cells[7][6] = Tile.ROCK;
            m.cells[7][16] = Tile.ROCK;
            m.cells[12][12] = Tile.ROCK;
            m.gemTarget = 4;
            m.message = "Quest: Sammle mindestens 4 Kristalle und erreiche den grünen Ausgang.";
            return m;
        }

        Tile tileAt(int x, int y) {
            if (!inside(x, y)) return Tile.WALL;
            if (x == playerX && y == playerY) return Tile.PLAYER;
            return cells[y][x];
        }

        Tile rawTileAt(int x, int y) {
            if (!inside(x, y)) return Tile.WALL;
            return cells[y][x];
        }

        boolean inside(int x, int y) { return x >= 0 && y >= 0 && x < width && y < height; }

        boolean setTile(int x, int y, Tile tile) {
            if (!inside(x, y)) return false;
            if ((x == playerX && y == playerY && tile != Tile.PLAYER)
                    || (x == exitX && y == exitY && tile != Tile.EXIT)) {
                message = "Spieler und Ausgang bitte mit dem passenden Werkzeug verschieben.";
                return false;
            }
            if (tile == Tile.PLAYER) {
                if (x == exitX && y == exitY) { message = "Spieler und Ausgang benötigen getrennte Felder."; return false; }
                cells[playerY][playerX] = Tile.EMPTY;
                playerX = x; playerY = y;
                spawnX = x; spawnY = y;
                cells[y][x] = Tile.EMPTY;
            } else if (tile == Tile.EXIT) {
                if (x == playerX && y == playerY) { message = "Spieler und Ausgang benötigen getrennte Felder."; return false; }
                cells[exitY][exitX] = Tile.EMPTY;
                exitX = x; exitY = y;
                cells[y][x] = Tile.EXIT;
            } else {
                cells[y][x] = tile;
            }
            finished = false;
            won = false;
            gemsCollected = 0;
            moves = 0;
            score = 0;
            return true;
        }

        boolean move(int dx, int dy) {
            if (finished || Math.abs(dx) + Math.abs(dy) != 1) return false;
            int nx = playerX + dx;
            int ny = playerY + dy;
            Tile target = rawTileAt(nx, ny);
            if (target == Tile.WALL) { message = "Wand: Dieser Weg ist blockiert."; return false; }
            if (target == Tile.ROCK) {
                int rx = nx + dx;
                int ry = ny + dy;
                if (dy != 0 || rawTileAt(rx, ry) != Tile.EMPTY) {
                    message = "Fels: Nur horizontal und in ein freies Feld schiebbar.";
                    return false;
                }
                cells[ry][rx] = Tile.ROCK;
            }
            if (target == Tile.EXIT && gemsCollected < gemTarget) {
                message = "Ausgang gesperrt: Noch " + (gemTarget - gemsCollected) + " Kristall(e) sammeln.";
                return false;
            }
            cells[playerY][playerX] = Tile.EMPTY;
            if (target == Tile.GEM) { gemsCollected++; score += 100; cells[ny][nx] = Tile.EMPTY; }
            if (target == Tile.DIRT) cells[ny][nx] = Tile.EMPTY;
            playerX = nx; playerY = ny;
            moves++;
            if (target == Tile.EXIT) {
                finished = true; won = true; score += 250;
                message = "Quest geschafft! Ausgang erreicht. +250 Bonuspunkte.";
            } else {
                message = target == Tile.DIRT ? "Erde gegraben." : "Bewegung ausgeführt.";
                advanceTurn();
            }
            return true;
        }

        void waitTurn() {
            if (finished) return;
            moves++;
            message = "Du wartest einen Zug. Die Physik wird trotzdem aktualisiert.";
            advanceTurn();
        }

        void advanceTurn() {
            if (finished) return;
            for (int y = height - 2; y >= 1; y--) {
                for (int x = 1; x < width - 1; x++) {
                    if (cells[y][x] != Tile.ROCK) continue;
                    if (x == playerX && y + 1 == playerY) {
                        finished = true; won = false;
                        message = "Game over: Ein fallender Fels hat den Weg des Spielers getroffen.";
                        return;
                    }
                    if (cells[y + 1][x] == Tile.EMPTY) {
                        cells[y + 1][x] = Tile.ROCK;
                        cells[y][x] = Tile.EMPTY;
                    }
                }
            }
        }

        boolean agentStep() {
            if (finished) return false;
            Point target = null;
            if (gemsCollected < gemTarget) target = nearestReachableGem();
            if (target == null && gemsCollected >= gemTarget) target = new Point(exitX, exitY);
            if (target == null) {
                message = "Agent: Kein erreichbares Ziel gefunden. Level prüfen oder manuell eingreifen.";
                return false;
            }
            List<Point> path = findPath(playerX, playerY, target.x, target.y);
            if (path.size() < 2) {
                if (target.x == playerX && target.y == playerY) return false;
                message = "Agent: Ziel ist aktuell nicht erreichbar.";
                return false;
            }
            Point next = path.get(1);
            return move(Integer.compare(next.x, playerX), Integer.compare(next.y, playerY));
        }

        Point nearestReachableGem() {
            Point best = null;
            int bestLength = Integer.MAX_VALUE;
            for (int y = 1; y < height - 1; y++) {
                for (int x = 1; x < width - 1; x++) {
                    if (cells[y][x] == Tile.GEM) {
                        int length = findPath(playerX, playerY, x, y).size();
                        if (length > 1 && length < bestLength) {
                            bestLength = length; best = new Point(x, y);
                        }
                    }
                }
            }
            return best;
        }

        List<Point> findPath(int sx, int sy, int tx, int ty) {
            if (!inside(sx, sy) || !inside(tx, ty)) return Collections.emptyList();
            int start = sy * width + sx;
            int goal = ty * width + tx;
            int[] parent = new int[width * height];
            for (int i = 0; i < parent.length; i++) parent[i] = -2;
            Queue<Integer> queue = new ArrayDeque<>();
            parent[start] = -1;
            queue.add(start);
            int[] dx = {0, -1, 1, 0};
            int[] dy = {-1, 0, 0, 1};
            while (!queue.isEmpty()) {
                int current = queue.remove();
                if (current == goal) break;
                int x = current % width;
                int y = current / width;
                for (int i = 0; i < dx.length; i++) {
                    int nx = x + dx[i];
                    int ny = y + dy[i];
                    if (!inside(nx, ny)) continue;
                    int next = ny * width + nx;
                    if (parent[next] != -2) continue;
                    Tile tile = rawTileAt(nx, ny);
                    if (tile == Tile.WALL || tile == Tile.ROCK || tile == Tile.PLAYER && next != start
                            || isExposedToRock(nx, ny)) continue;
                    parent[next] = current;
                    queue.add(next);
                }
            }
            if (parent[goal] == -2) return Collections.emptyList();
            List<Point> path = new ArrayList<>();
            int cursor = goal;
            while (cursor != -1) {
                path.add(new Point(cursor % width, cursor / width));
                cursor = parent[cursor];
            }
            Collections.reverse(path);
            return path;
        }

        boolean isExposedToRock(int x, int y) {
            return y > 0 && cells[y - 1][x] == Tile.ROCK;
        }

        String statusText(boolean editor) {
            int remaining = 0;
            for (int y = 0; y < height; y++) for (int x = 0; x < width; x++) if (cells[y][x] == Tile.GEM) remaining++;
            return String.format("%s  |  Züge: %d  |  Kristalle: %d/%d  |  Übrig: %d  |  Score: %d  |  %s",
                    editor ? "EDITOR" : (finished ? (won ? "GEWONNEN" : "GAME OVER") : "PLAY"),
                    moves, gemsCollected, gemTarget, remaining, score, message);
        }

        String inspectorText(boolean editor, int sx, int sy) {
            StringBuilder sb = new StringBuilder();
            sb.append("MODUS\n  ").append(editor ? "EDITOR" : "SPIEL").append("\n\n");
            sb.append("QUEST\n  Sammle ").append(gemTarget).append(" Kristalle.\n  Erreiche danach X.\n\n");
            sb.append("SPIELER\n  Position: ").append(playerX).append(", ").append(playerY).append("\n");
            sb.append("  Kristalle: ").append(gemsCollected).append("\n  Score: ").append(score).append("\n  Züge: ").append(moves).append("\n\n");
            sb.append("REGELN\n  Erde: begehbar / grabbar\n  Fels: horizontal schiebbar, fällt nach unten\n  Wand: blockiert\n  Kristall: +100 Punkte\n  Ausgang: erst nach Questziel\n\n");
            sb.append("AGENT\n  BFS = Breitensuche\n  Ziel: nächster erreichbarer Kristall;\n  danach Ausgang.\n  Felsen werden als Hindernis behandelt.\n\n");
            if (sx >= 0 && sy >= 0) {
                sb.append("AUSGEWÄHLTE ZELLE\n  ( ").append(sx).append(", ").append(sy).append(" )\n  ")
                        .append(tileAt(sx, sy).label).append("\n\n");
            }
            sb.append("STATUS\n  ").append(message).append("\n\n");
            sb.append("TASTEN\n  Pfeile/WASD: bewegen\n  SPACE: warten\n  P: Agent starten/pausieren\n  E: Editor/Spiel\n  R: Reset\n  ESC: Agent stoppen\n  Mausrad: Zoom\n  Rechts ziehen: Kamera");
            return sb.toString();
        }

        String encode() {
            StringBuilder out = new StringBuilder();
            out.append("MATRIXGRID 1 ").append(width).append(' ').append(height).append(' ').append(gemTarget).append('\n');
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) out.append(x == spawnX && y == spawnY ? Tile.PLAYER.code : cells[y][x].code);
                out.append('\n');
            }
            return out.toString();
        }

        static GridModel decode(String text) {
            if (text == null) throw new IllegalArgumentException("Datei ist leer.");
            String[] lines = text.replace("\r", "").split("\n");
            if (lines.length < 2) throw new IllegalArgumentException("Dateiformat unvollständig.");
            String[] header = lines[0].trim().split("\\s+");
            if (header.length != 5 || !"MATRIXGRID".equals(header[0]) || !"1".equals(header[1])) {
                throw new IllegalArgumentException("Ungültiger Header. Erwartet: MATRIXGRID 1 Breite Höhe Kristallziel.");
            }
            int w, h, target;
            try { w = Integer.parseInt(header[2]); h = Integer.parseInt(header[3]); target = Integer.parseInt(header[4]); }
            catch (NumberFormatException ex) { throw new IllegalArgumentException("Breite, Höhe und Ziel müssen Zahlen sein."); }
            if (target < 1 || target > w * h) throw new IllegalArgumentException("Ungültiges Kristallziel.");
            if (lines.length < h + 1) throw new IllegalArgumentException("Nicht genügend Grid-Zeilen.");
            GridModel m = new GridModel(w, h);
            int players = 0, exits = 0;
            for (int y = 0; y < h; y++) {
                if (lines[y + 1].length() != w) throw new IllegalArgumentException("Zeile " + (y + 1) + " hat nicht die erwartete Breite.");
                for (int x = 0; x < w; x++) {
                    Tile tile = Tile.fromCode(lines[y + 1].charAt(x));
                    if (tile == Tile.PLAYER) {
                        players++; m.playerX = x; m.playerY = y; m.spawnX = x; m.spawnY = y;
                        m.cells[y][x] = Tile.EMPTY;
                    } else {
                        m.cells[y][x] = tile;
                    }
                    if (tile == Tile.EXIT) { exits++; m.exitX = x; m.exitY = y; }
                }
            }
            if (players != 1 || exits != 1) throw new IllegalArgumentException("Ein Level braucht genau einen Spieler und einen Ausgang.");
            if (m.playerX == 0 || m.playerY == 0 || m.playerX == w - 1 || m.playerY == h - 1) {
                throw new IllegalArgumentException("Spielerposition muss innerhalb des Spielfelds liegen.");
            }
            m.gemTarget = target;
            m.message = "Level erfolgreich geladen.";
            return m;
        }

        GridModel snapshot() {
            GridModel copy = new GridModel(width, height);
            for (int y = 0; y < height; y++) System.arraycopy(cells[y], 0, copy.cells[y], 0, width);
            copy.playerX = playerX; copy.playerY = playerY;
            copy.spawnX = spawnX; copy.spawnY = spawnY;
            copy.exitX = exitX; copy.exitY = exitY;
            copy.gemTarget = gemTarget; copy.gemsCollected = gemsCollected;
            copy.moves = moves; copy.score = score; copy.finished = finished; copy.won = won;
            copy.message = message;
            return copy;
        }
    }

    private static final class GridHistory {
        private static final int LIMIT = 80;
        private final Deque<GridModel> undo = new ArrayDeque<>();
        private final Deque<GridModel> redo = new ArrayDeque<>();

        void commit(GridModel before, GridModel after) {
            if (before == null || after == null || before.encode().equals(after.encode())) return;
            undo.push(before.snapshot());
            while (undo.size() > LIMIT) undo.removeLast();
            redo.clear();
        }

        GridModel undo(GridModel current) {
            if (undo.isEmpty()) return null;
            redo.push(current.snapshot());
            while (redo.size() > LIMIT) redo.removeLast();
            return undo.pop();
        }

        GridModel redo(GridModel current) {
            if (redo.isEmpty()) return null;
            undo.push(current.snapshot());
            while (undo.size() > LIMIT) undo.removeLast();
            return redo.pop();
        }
    }

    private static int testsPassed;
    private static int testsTotal;

    private static void check(boolean condition, String name) {
        testsTotal++;
        if (!condition) throw new AssertionError("FAIL: " + name);
        testsPassed++;
        System.out.println("PASS: " + name);
    }

    private static GridModel tinyLevel() {
        GridModel m = new GridModel(7, 7);
        for (int x = 0; x < m.width; x++) { m.cells[0][x] = Tile.WALL; m.cells[6][x] = Tile.WALL; }
        for (int y = 0; y < m.height; y++) { m.cells[y][0] = Tile.WALL; m.cells[y][6] = Tile.WALL; }
        m.playerX = 1; m.playerY = 1; m.spawnX = 1; m.spawnY = 1; m.cells[1][1] = Tile.EMPTY;
        m.exitX = 5; m.exitY = 5; m.cells[5][5] = Tile.EXIT;
        m.gemTarget = 1;
        return m;
    }

    private static void runSelfTests() {
        GridModel base = GridModel.createDefault();
        check(base.width == 24 && base.height == 16, "default grid dimensions");
        check(base.tileAt(base.playerX, base.playerY) == Tile.PLAYER, "one player starts on the board");
        check(base.tileAt(base.exitX, base.exitY) == Tile.EXIT, "one exit starts on the board");
        boolean boundary = true;
        for (int x = 0; x < base.width; x++) boundary &= base.tileAt(x, 0) == Tile.WALL && base.tileAt(x, base.height - 1) == Tile.WALL;
        for (int y = 0; y < base.height; y++) boundary &= base.tileAt(0, y) == Tile.WALL && base.tileAt(base.width - 1, y) == Tile.WALL;
        check(boundary, "default boundary is closed");

        GridModel editor = tinyLevel();
        check(editor.setTile(2, 2, Tile.GEM) && editor.tileAt(2, 2) == Tile.GEM, "editor places a gem");
        check(editor.setTile(3, 3, Tile.PLAYER) && editor.tileAt(1, 1) == Tile.EMPTY && editor.tileAt(3, 3) == Tile.PLAYER, "editor moves player without duplicating it");
        check(!editor.setTile(3, 3, Tile.ROCK), "editor protects player marker");

        GridModel beforeStroke = tinyLevel();
        GridModel afterStroke = beforeStroke.snapshot();
        afterStroke.setTile(2, 2, Tile.ROCK);
        afterStroke.setTile(3, 2, Tile.GEM);
        GridHistory history = new GridHistory();
        history.commit(beforeStroke, afterStroke);
        GridModel undone = history.undo(afterStroke);
        check(undone != null && undone.encode().equals(beforeStroke.encode()), "undo restores the complete pre-stroke level");
        GridModel redone = history.redo(undone);
        check(redone != null && redone.encode().equals(afterStroke.encode()), "redo reapplies the complete editor stroke");
        GridModel branch = redone.snapshot();
        branch.setTile(4, 2, Tile.DIRT);
        history.commit(redone, branch);
        check(history.redo(branch) == null, "new edit clears the redo branch");
        check(history.undo(branch) != null, "undo history is available after a new edit");

        GridModel dig = tinyLevel();
        dig.setTile(2, 1, Tile.DIRT);
        check(dig.move(1, 0) && dig.playerX == 2 && dig.tileAt(2, 1) == Tile.PLAYER, "player can dig through earth");

        GridModel gem = tinyLevel();
        gem.setTile(2, 1, Tile.GEM);
        check(gem.move(1, 0) && gem.gemsCollected == 1 && gem.score == 100, "collecting gem updates quest and score");

        GridModel rock = tinyLevel();
        rock.setTile(2, 1, Tile.ROCK);
        check(rock.move(1, 0) && rock.tileAt(3, 2) == Tile.ROCK && rock.playerX == 2, "rock can be pushed horizontally and then fall one cell");
        GridModel blocked = tinyLevel();
        blocked.setTile(2, 1, Tile.ROCK); blocked.setTile(3, 1, Tile.WALL);
        check(!blocked.move(1, 0) && blocked.playerX == 1, "rock cannot be pushed into a blocked cell");

        GridModel exit = tinyLevel();
        exit.setTile(2, 1, Tile.GEM);
        check(exit.move(1, 0) && exit.gemsCollected == 1, "gem collected before exit test");
        exit.move(1, 0);
        for (int i = 0; i < 4; i++) exit.move(0, 1);
        exit.move(1, 0);
        check(exit.move(1, 0) && exit.finished && exit.won, "exit opens after required gem is collected");
        GridModel wonRoundTrip = GridModel.decode(exit.encode());
        check(wonRoundTrip.tileAt(wonRoundTrip.spawnX, wonRoundTrip.spawnY) == Tile.PLAYER
                && wonRoundTrip.tileAt(wonRoundTrip.exitX, wonRoundTrip.exitY) == Tile.EXIT,
                "saving after victory preserves the level spawn and exit");

        GridModel roundTrip = GridModel.decode(base.encode());
        check(roundTrip.encode().equals(base.encode()), "save/load encoding round-trip");
        GridModel customSize = new GridModel(10, 8);
        customSize.playerX = 1; customSize.playerY = 1; customSize.spawnX = 1; customSize.spawnY = 1; customSize.cells[1][1] = Tile.EMPTY;
        customSize.exitX = 8; customSize.exitY = 6; customSize.cells[6][8] = Tile.EXIT;
        GridModel resizedRoundTrip = GridModel.decode(customSize.encode());
        check(resizedRoundTrip.width == 10 && resizedRoundTrip.height == 8, "save/load supports custom grid dimensions");
        boolean malformedRejected = false;
        try { GridModel.decode("MATRIXGRID 1 7 7 1\n.......\n.......\n.......\n.......\n.......\n.......\n.......\n"); }
        catch (IllegalArgumentException expected) { malformedRejected = true; }
        check(malformedRejected, "loader rejects levels without required player and exit markers");

        GridModel path = tinyLevel();
        path.setTile(2, 1, Tile.GEM);
        check(path.findPath(1, 1, 2, 1).size() == 2, "BFS finds shortest path to reachable gem");
        check(path.agentStep() && path.gemsCollected == 1, "agent follows BFS path and collects target");
        GridModel hazard = tinyLevel();
        hazard.setTile(2, 2, Tile.ROCK);
        check(hazard.isExposedToRock(2, 3), "path safety identifies a cell under a falling rock");

        GridModel gravity = tinyLevel();
        gravity.setTile(2, 2, Tile.ROCK);
        gravity.advanceTurn();
        check(gravity.tileAt(2, 3) == Tile.ROCK, "rock gravity advances one cell per turn");

        GridModel fullRun = GridModel.createDefault();
        int agentTicks = 0;
        while (!fullRun.finished && agentTicks < 1200) {
            if (!fullRun.agentStep()) break;
            agentTicks++;
        }
        check(fullRun.won && fullRun.gemsCollected >= fullRun.gemTarget,
                "default level is solvable by the deterministic BFS agent");

        System.out.println("MatrixgameGridLab self-test: " + testsPassed + "/" + testsTotal + " passed.");
    }

    public static void main(String[] args) {
        if (args.length > 0 && "--self-test".equals(args[0])) {
            runSelfTests();
            return;
        }
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) { /* Default Swing look and feel is sufficient. */ }
        SwingUtilities.invokeLater(() -> new MatrixgameGridLab().setVisible(true));
    }
}
