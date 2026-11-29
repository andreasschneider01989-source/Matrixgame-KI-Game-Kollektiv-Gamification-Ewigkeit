package matrixgame.boulderdash;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.function.Consumer;

/**
 * Draft-based mouse editor. Changes are isolated until a validated Apply.
 * All edits are performed on a local character-grid snapshot before model commit.
 * The runtime model is only replaced after LevelDefinition validation succeeds.
 */
final class LevelEditorPanel extends JPanel {
    private final MatrixgameBoulderDash.GameModel model;
    private final Consumer<Void> afterApply;
    private final EditorCanvas canvas = new EditorCanvas();
    private final JComboBox<Tool> tool = new JComboBox<>(Tool.values());
    private final JSpinner gemTarget = new JSpinner(new SpinnerNumberModel(1, 0, 999, 1));
    private final JLabel status = new JLabel("Entwurf geladen.");
    private final JButton undoButton = new JButton("Rückgängig");
    private final JButton redoButton = new JButton("Wiederholen");
    private final JToggleButton fillModeButton = new JToggleButton("Fläche füllen");
    private boolean fillMode;
    private List<Point> fillPreview = List.of();
    private char[][] draft;
    private static final int MAX_HISTORY = 100;
    private final Deque<EditorState> undoHistory = new ArrayDeque<>();
    private final Deque<EditorState> redoHistory = new ArrayDeque<>();
    private boolean strokeActive;
    private boolean strokeChanged;
    private EditorState strokeBefore;

    private record EditorState(char[][] cells, int gemTarget) { }

    private enum Tool {
        EMPTY("Leer", '.'), DIRT("Erde", 'd'), ROCK("Fels", 'R'),
        GEM("Edelstein", 'G'), PLAYER("Spielerstart", 'P'), EXIT("Ausgang", 'E');
        final String label;
        final char symbol;
        Tool(String label, char symbol) { this.label = label; this.symbol = symbol; }
        @Override public String toString() { return label; }
    }

    LevelEditorPanel(MatrixgameBoulderDash.GameModel model, Runnable afterApply) {
        super(new BorderLayout(6, 6));
        this.model = model;
        this.afterApply = ignored -> afterApply.run();
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.add(new JLabel("Malwerkzeug:"));
        toolbar.add(tool);
        fillModeButton.setToolTipText("Einmal klicken: zusammenhängende Fläche mit dem gewählten Werkzeug füllen");
        fillModeButton.addActionListener(e -> setFillMode(fillModeButton.isSelected()));
        toolbar.add(fillModeButton);
        toolbar.add(new JLabel("Edelsteinziel:"));
        gemTarget.setValue(model.gemsRequired);
        toolbar.add(gemTarget);

        undoButton.setActionCommand("undo");
        undoButton.addActionListener(e -> undo());
        toolbar.add(undoButton);
        redoButton.addActionListener(e -> redo());
        toolbar.add(redoButton);

        JButton validate = new JButton("Entwurf prüfen");
        validate.addActionListener(e -> validateDraft());
        toolbar.add(validate);
        JButton apply = new JButton("Übernehmen");
        apply.addActionListener(e -> applyDraft());
        toolbar.add(apply);
        JButton discard = new JButton("Verwerfen / neu laden");
        discard.addActionListener(e -> reloadFromModel());
        toolbar.add(discard);

        add(toolbar, BorderLayout.NORTH);
        add(canvas, BorderLayout.CENTER);
        getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
                .put(KeyStroke.getKeyStroke("control Z"), "editor-undo");
        getActionMap().put("editor-undo", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { undo(); }
        });
        getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
                .put(KeyStroke.getKeyStroke("control Y"), "editor-redo");
        getActionMap().put("editor-redo", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { redo(); }
        });
        status.setBorder(BorderFactory.createEmptyBorder(4, 8, 6, 8));
        add(status, BorderLayout.SOUTH);
        reloadFromModel();
    }

    void reloadFromModel() {
        cancelStroke();
        try {
            LevelDefinition level = model.toLevelDefinition();
            draft = new char[level.height()][level.width()];
            for (int y = 0; y < level.height(); y++)
                draft[y] = level.rows().get(y).toCharArray();
            gemTarget.setValue(Math.min(model.gemsRequired, countGems()));
            clearHistory();
            status.setText("Entwurf geladen – Änderungen werden erst nach „Übernehmen“ aktiv.");
            canvas.revalidate();
            canvas.repaint();
        } catch (RuntimeException ex) {
            status.setText("Neuladen nicht möglich: " + ex.getMessage());
        }
    }

    void selectTool(String label) {
        for (int i = 0; i < tool.getItemCount(); i++) {
            Tool candidate = tool.getItemAt(i);
            if (candidate.label.equals(label)) { tool.setSelectedIndex(i); return; }
        }
        throw new IllegalArgumentException("Unknown editor tool: " + label);
    }

    boolean paintCell(int x, int y) {
        if (draft == null || x <= 0 || y <= 0 || y >= draft.length - 1 || x >= draft[0].length - 1)
            return false;
        Tool selected = (Tool) tool.getSelectedItem();
        if (selected == null) return false;
        char current = draft[y][x];
        if ((current == 'P' || current == 'E') && selected.symbol != current) return false;
        if (current == selected.symbol) return false;

        if (!strokeActive) recordUndoState();
        if (selected.symbol == 'P') {
            if (current == 'E') return false;
            clearPrevious('P');
        } else if (selected.symbol == 'E') {
            if (current == 'P') return false;
            clearPrevious('E');
        }
        draft[y][x] = selected.symbol;
        if (strokeActive) strokeChanged = true;

        refreshGemTargetForDraft();
        status.setText("Entwurf geändert – noch nicht übernommen.");
        canvas.repaint();
        return true;
    }

    /** Starts a draft transaction. Multiple successful cell edits become one history step. */
    void beginStroke() {
        if (strokeActive) endStroke();
        strokeBefore = captureState();
        strokeChanged = false;
        strokeActive = true;
    }

    /** Commits the active transaction as one undo step; no-op strokes are ignored. */
    void endStroke() {
        if (!strokeActive) return;
        if (strokeChanged) {
            pushUndoState(strokeBefore);
            redoHistory.clear();
            refreshHistoryControls();
        }
        strokeActive = false;
        strokeChanged = false;
        strokeBefore = null;
    }

    /** Rolls back an in-progress transaction without adding it to either history stack. */
    void cancelStroke() {
        if (!strokeActive) return;
        if (strokeChanged && strokeBefore != null) {
            restoreState(strokeBefore);
            status.setText("Zeichenstrich verworfen.");
        }
        strokeActive = false;
        strokeChanged = false;
        strokeBefore = null;
        refreshHistoryControls();
    }

    private void setFillMode(boolean enabled) {
        fillMode = enabled;
        if (!enabled) fillPreview = List.of();
        status.setText(enabled
                ? "Füllmodus aktiv – mit der Maus über eine Fläche fahren und klicken."
                : "Füllmodus beendet.");
        canvas.repaint();
    }

    /** Returns the connected, editable region that would be affected by a fill preview. */
    List<Point> previewFillRegion(int x, int y) {
        if (draft == null || x <= 0 || y <= 0 || y >= draft.length - 1
                || x >= draft[0].length - 1) return List.of();
        Tool selected = (Tool) tool.getSelectedItem();
        if (selected == null || selected.symbol == 'P' || selected.symbol == 'E') return List.of();
        char source = draft[y][x];
        if (source == '#' || source == 'P' || source == 'E' || source == selected.symbol)
            return List.of();

        boolean[][] visited = new boolean[draft.length][draft[0].length];
        ArrayDeque<Point> queue = new ArrayDeque<>();
        List<Point> region = new ArrayList<>();
        queue.add(new Point(x, y));
        visited[y][x] = true;
        int[][] directions = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (!queue.isEmpty()) {
            Point current = queue.removeFirst();
            if (draft[current.y][current.x] != source) continue;
            region.add(current);
            for (int[] direction : directions) {
                int nx = current.x + direction[0], ny = current.y + direction[1];
                if (nx <= 0 || ny <= 0 || nx >= draft[0].length - 1 || ny >= draft.length - 1)
                    continue;
                if (!visited[ny][nx] && draft[ny][nx] == source) {
                    visited[ny][nx] = true;
                    queue.addLast(new Point(nx, ny));
                }
            }
        }
        return List.copyOf(region);
    }

    /** Applies the currently previewable region as exactly one undoable editor transaction. */
    boolean fillRegionAt(int x, int y) {
        List<Point> region = previewFillRegion(x, y);
        if (region.isEmpty()) return false;
        Tool selected = (Tool) tool.getSelectedItem();
        beginStroke();
        for (Point cell : region) draft[cell.y][cell.x] = selected.symbol;
        strokeChanged = true;
        refreshGemTargetForDraft();
        status.setText("Fläche gefüllt: " + region.size() + " Kacheln – noch nicht übernommen.");
        canvas.repaint();
        endStroke();
        return true;
    }

    private void refreshGemTargetForDraft() {
        int gems = countGems();
        SpinnerNumberModel spinner = (SpinnerNumberModel) gemTarget.getModel();
        spinner.setMaximum(Math.max(0, gems));
        if (((Number) gemTarget.getValue()).intValue() > gems) gemTarget.setValue(gems);
    }

    private void recordUndoState() {
        pushUndoState(captureState());
        redoHistory.clear();
        refreshHistoryControls();
    }

    private void pushUndoState(EditorState state) {
        undoHistory.push(state);
        while (undoHistory.size() > MAX_HISTORY) undoHistory.removeLast();
    }

    private EditorState captureState() {
        char[][] copy = new char[draft.length][];
        for (int y = 0; y < draft.length; y++) copy[y] = draft[y].clone();
        return new EditorState(copy, ((Number) gemTarget.getValue()).intValue());
    }

    private void restoreState(EditorState state) {
        draft = new char[state.cells().length][];
        for (int y = 0; y < state.cells().length; y++)
            draft[y] = state.cells()[y].clone();
        SpinnerNumberModel spinner = (SpinnerNumberModel) gemTarget.getModel();
        int gems = countGems();
        spinner.setMaximum(Math.max(0, gems));
        gemTarget.setValue(Math.min(state.gemTarget(), gems));
        canvas.revalidate();
        canvas.repaint();
    }

    private void clearHistory() {
        undoHistory.clear();
        redoHistory.clear();
        refreshHistoryControls();
    }

    private void refreshHistoryControls() {
        undoButton.setEnabled(canUndo());
        redoButton.setEnabled(canRedo());
    }

    boolean canUndo() { return !undoHistory.isEmpty(); }
    boolean canRedo() { return !redoHistory.isEmpty(); }
    boolean isUndoButtonEnabled() { return undoButton.isEnabled(); }
    boolean isRedoButtonEnabled() { return redoButton.isEnabled(); }

    boolean undo() {
        if (strokeActive) endStroke();
        if (undoHistory.isEmpty()) return false;
        redoHistory.push(captureState());
        restoreState(undoHistory.pop());
        refreshHistoryControls();
        status.setText("Letzte Änderung rückgängig gemacht.");
        return true;
    }

    boolean redo() {
        if (strokeActive) endStroke();
        if (redoHistory.isEmpty()) return false;
        pushUndoState(captureState());
        restoreState(redoHistory.pop());
        refreshHistoryControls();
        status.setText("Änderung wiederhergestellt.");
        return true;
    }

    private void clearPrevious(char symbol) {
        for (int row = 1; row < draft.length - 1; row++)
            for (int col = 1; col < draft[row].length - 1; col++)
                if (draft[row][col] == symbol) draft[row][col] = '.';
    }

    int countGems() {
        if (draft == null) return 0;
        int count = 0;
        for (char[] row : draft) for (char tile : row) if (tile == 'G') count++;
        return count;
    }

    LevelDefinition buildDefinition() {
        List<String> rows = new ArrayList<>();
        for (char[] row : draft) rows.add(new String(row));
        int target = ((Number) gemTarget.getValue()).intValue();
        return new LevelDefinition(LevelDefinition.CURRENT_SCHEMA_VERSION,
                draft[0].length, draft.length, model.seed, target, rows);
    }

    boolean validateDraft() {
        try {
            LevelDefinition level = buildDefinition();
            status.setText("Gültig: " + level.width() + " × " + level.height()
                    + ", " + countGems() + " Edelsteine, Ziel " + level.requiredGems() + ".");
            return true;
        } catch (RuntimeException ex) {
            status.setText("Prüfung fehlgeschlagen: " + ex.getMessage());
            return false;
        }
    }

    boolean applyDraft() {
        endStroke();
        try {
            LevelDefinition level = buildDefinition();
            model.applyLevel(level);
            clearHistory();
            status.setText("Level übernommen. Die Spielwelt verwendet jetzt den geprüften Entwurf.");
            canvas.repaint();
            afterApply.accept(null);
            return true;
        } catch (RuntimeException ex) {
            status.setText("Nicht übernommen: " + ex.getMessage());
            return false;
        }
    }

    private final class EditorCanvas extends JPanel {
        private int cellSize, offsetX, offsetY;
        EditorCanvas() {
            setPreferredSize(new Dimension(840, 540));
            setBackground(new Color(12, 16, 22));
            MouseAdapter painter = new MouseAdapter() {
                @Override public void mousePressed(MouseEvent e) {
                    if (!SwingUtilities.isLeftMouseButton(e)) return;
                    if (fillMode) {
                        Point cell = toCell(e);
                        if (cell != null) fillRegionAt(cell.x, cell.y);
                        setFillMode(false);
                        return;
                    }
                    beginStroke();
                    paintAt(e);
                }
                @Override public void mouseDragged(MouseEvent e) {
                    if (fillMode) updateFillPreview(e); else paintAt(e);
                }
                @Override public void mouseMoved(MouseEvent e) {
                    if (fillMode) updateFillPreview(e);
                }
                @Override public void mouseReleased(MouseEvent e) {
                    if (SwingUtilities.isLeftMouseButton(e) && !fillMode) endStroke();
                }
                private Point toCell(MouseEvent e) {
                    if (cellSize <= 0 || draft == null || e.getX() < offsetX || e.getY() < offsetY)
                        return null;
                    int x = (e.getX() - offsetX) / cellSize;
                    int y = (e.getY() - offsetY) / cellSize;
                    return x >= 0 && y >= 0 && x < draft[0].length && y < draft.length
                            ? new Point(x, y) : null;
                }
                private void updateFillPreview(MouseEvent e) {
                    Point cell = toCell(e);
                    fillPreview = cell == null ? List.of() : previewFillRegion(cell.x, cell.y);
                    repaint();
                }
                private void paintAt(MouseEvent e) {
                    Point cell = toCell(e);
                    if (cell != null) paintCell(cell.x, cell.y);
                }
            };
            addMouseListener(painter);
            addMouseMotionListener(painter);
        }

        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (draft == null) return;
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int width = draft[0].length, height = draft.length;
            cellSize = Math.max(1, Math.min((getWidth() - 30) / width, (getHeight() - 65) / height));
            offsetX = (getWidth() - cellSize * width) / 2;
            offsetY = 38 + (getHeight() - 55 - cellSize * height) / 2;
            g.setColor(Color.WHITE);
            g.setFont(new Font("Monospaced", Font.BOLD, 14));
            g.drawString("LEVEL EDITOR  |  Linksklick oder ziehen zum Malen", 14, 22);
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    char tile = draft[y][x];
                    g.setColor(switch (tile) {
                        case '#' -> new Color(70, 78, 90);
                        case '.' -> new Color(22, 29, 39);
                        case 'd' -> new Color(126, 78, 43);
                        case 'R' -> new Color(115, 126, 139);
                        case 'G' -> new Color(30, 170, 190);
                        case 'P' -> new Color(235, 180, 45);
                        case 'E' -> new Color(65, 145, 80);
                        default -> Color.MAGENTA;
                    });
                    int px = offsetX + x * cellSize, py = offsetY + y * cellSize;
                    g.fillRect(px + 1, py + 1, cellSize - 2, cellSize - 2);
                    g.setColor(new Color(220, 225, 235, 130));
                    g.drawRect(px + 1, py + 1, cellSize - 2, cellSize - 2);
                    if (tile != '.' && tile != 'd') {
                        g.setColor(Color.WHITE);
                        g.setFont(new Font("SansSerif", Font.BOLD, Math.max(9, cellSize / 2)));
                        g.drawString(String.valueOf(tile), px + cellSize / 3, py + cellSize * 2 / 3);
                    }
                }
            }
            if (fillMode && !fillPreview.isEmpty()) {
                g.setColor(new Color(255, 220, 80, 95));
                for (Point cell : fillPreview) {
                    int px = offsetX + cell.x * cellSize, py = offsetY + cell.y * cellSize;
                    g.fillRect(px + 2, py + 2, Math.max(1, cellSize - 4), Math.max(1, cellSize - 4));
                    g.setColor(new Color(255, 235, 150, 210));
                    g.drawRect(px + 2, py + 2, Math.max(1, cellSize - 4), Math.max(1, cellSize - 4));
                    g.setColor(new Color(255, 220, 80, 95));
                }
            }
            g.dispose();
        }
    }
}