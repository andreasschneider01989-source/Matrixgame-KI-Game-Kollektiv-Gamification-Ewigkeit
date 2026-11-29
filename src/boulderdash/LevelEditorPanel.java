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
    private final JToggleButton selectModeButton = new JToggleButton("Rechteck wählen");
    private final JButton copySelectionButton = new JButton("Kopieren");
    private final JButton pasteSelectionButton = new JButton("Einfügen");
    private final JButton moveSelectionButton = new JButton("Verschieben");
    private boolean selectionMode;
    private boolean transformMode;
    private boolean moveTransform;
    private Point selectionStart;
    private Rectangle selection;
    private Rectangle selectionPreview;
    private Rectangle transformPreview;
    private char[][] clipboard;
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
        selectModeButton.setToolTipText("Rechteck mit gedrückter linker Maustaste aufziehen");
        selectModeButton.addActionListener(e -> {
            selectionMode = selectModeButton.isSelected();
            if (selectionMode) setFillMode(false);
            selectionPreview = null;
            canvas.repaint();
        });
        toolbar.add(selectModeButton);
        copySelectionButton.setToolTipText("Ausgewähltes Rechteck in den Editor-Zwischenspeicher kopieren");
        copySelectionButton.addActionListener(e -> copySelection());
        toolbar.add(copySelectionButton);
        pasteSelectionButton.addActionListener(e -> beginTransform(false));
        toolbar.add(pasteSelectionButton);
        moveSelectionButton.addActionListener(e -> beginTransform(true));
        toolbar.add(moveSelectionButton);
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
        if (enabled) {
            selectionMode = false;
            selectModeButton.setSelected(false);
            transformMode = false;
            transformPreview = null;
        }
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


    /** Selects a normalized interior rectangle; coordinates are grid cells, inclusive. */
    boolean selectRectangle(int x1, int y1, int x2, int y2) {
        if (draft == null) return false;
        int left = Math.min(x1, x2), right = Math.max(x1, x2);
        int top = Math.min(y1, y2), bottom = Math.max(y1, y2);
        if (left <= 0 || top <= 0 || right >= draft[0].length - 1
                || bottom >= draft.length - 1) return false;
        selection = new Rectangle(left, top, right - left + 1, bottom - top + 1);
        selectionPreview = null;
        status.setText("Rechteck ausgewählt: " + selection.width + " × " + selection.height + ".");
        canvas.repaint();
        return true;
    }

    /** Copies only interior cells; unique player/exit markers are deliberately excluded. */
    boolean copySelection() {
        if (selection == null || selection.width <= 0 || selection.height <= 0) return false;
        char[][] copy = new char[selection.height][selection.width];
        for (int y = 0; y < selection.height; y++) {
            for (int x = 0; x < selection.width; x++) {
                char tile = draft[selection.y + y][selection.x + x];
                if (tile == 'P' || tile == 'E') {
                    status.setText("Bereich enthält Spieler/Ausgang – Kopieren nicht erlaubt.");
                    return false;
                }
                copy[y][x] = tile;
            }
        }
        clipboard = copy;
        status.setText("Rechteck kopiert: " + selection.width + " × " + selection.height + ".");
        return true;
    }

    private void beginTransform(boolean move) {
        if (move && selection == null) {
            status.setText("Zum Verschieben zuerst ein Rechteck auswählen.");
            return;
        }
        if (!copySelection()) return;
        transformMode = true;
        moveTransform = move;
        selectionMode = false;
        selectModeButton.setSelected(false);
        setFillMode(false);
        transformPreview = null;
        status.setText(move ? "Verschieben aktiv – Zielposition anklicken."
                : "Einfügen aktiv – Zielposition anklicken.");
        canvas.repaint();
    }

    private boolean canPlaceClipboardAt(int x, int y, Rectangle ignoredSource) {
        if (clipboard == null || x <= 0 || y <= 0
                || x + clipboard[0].length > draft[0].length - 1
                || y + clipboard.length > draft.length - 1) return false;
        for (int row = 0; row < clipboard.length; row++) {
            for (int col = 0; col < clipboard[row].length; col++) {
                int tx = x + col, ty = y + row;
                if (ignoredSource != null && ignoredSource.contains(tx, ty)) continue;
                if (draft[ty][tx] == 'P' || draft[ty][tx] == 'E') return false;
            }
        }
        return true;
    }

    /** Pastes the editor-local clipboard as one undoable transaction. */
    boolean pasteClipboardAt(int x, int y) {
        if (!canPlaceClipboardAt(x, y, null)) return false;
        beginStroke();
        for (int row = 0; row < clipboard.length; row++)
            System.arraycopy(clipboard[row], 0, draft[y + row], x, clipboard[row].length);
        strokeChanged = true;
        refreshGemTargetForDraft();
        endStroke();
        selection = new Rectangle(x, y, clipboard[0].length, clipboard.length);
        status.setText("Rechteck eingefügt – noch nicht übernommen.");
        canvas.repaint();
        return true;
    }

    /** Moves the selected rectangle; overlapping source/destination regions are supported. */
    boolean moveSelectionTo(int x, int y) {
        if (selection == null || !copySelection()
                || !canPlaceClipboardAt(x, y, selection)) return false;
        Rectangle source = new Rectangle(selection);
        beginStroke();
        for (int row = 0; row < source.height; row++)
            for (int col = 0; col < source.width; col++)
                draft[source.y + row][source.x + col] = '.';
        for (int row = 0; row < clipboard.length; row++)
            System.arraycopy(clipboard[row], 0, draft[y + row], x, clipboard[row].length);
        strokeChanged = true;
        refreshGemTargetForDraft();
        endStroke();
        selection = new Rectangle(x, y, clipboard[0].length, clipboard.length);
        status.setText("Rechteck verschoben – noch nicht übernommen.");
        canvas.repaint();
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
                    if (transformMode) {
                        Point cell = toCell(e);
                        if (cell != null) {
                            if (moveTransform) moveSelectionTo(cell.x, cell.y);
                            else pasteClipboardAt(cell.x, cell.y);
                        }
                        transformMode = false;
                        transformPreview = null;
                        canvas.repaint();
                        return;
                    }
                    if (selectionMode) {
                        selectionStart = toCell(e);
                        selectionPreview = selectionStart == null ? null
                                : new Rectangle(selectionStart.x, selectionStart.y, 1, 1);
                        return;
                    }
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
                    if (selectionMode && selectionStart != null) updateSelectionPreview(e);
                    else if (fillMode) updateFillPreview(e);
                    else paintAt(e);
                }
                @Override public void mouseMoved(MouseEvent e) {
                    if (transformMode) updateTransformPreview(e);
                    else if (fillMode) updateFillPreview(e);
                }
                @Override public void mouseReleased(MouseEvent e) {
                    if (!SwingUtilities.isLeftMouseButton(e)) return;
                    if (selectionMode && selectionStart != null) {
                        Point end = toCell(e);
                        if (end != null) selectRectangle(selectionStart.x, selectionStart.y, end.x, end.y);
                        selectionStart = null;
                        selectionPreview = null;
                        repaint();
                    } else if (!fillMode && !transformMode) endStroke();
                }
                private void updateSelectionPreview(MouseEvent e) {
                    Point end = toCell(e);
                    if (end == null) return;
                    int left = Math.min(selectionStart.x, end.x), top = Math.min(selectionStart.y, end.y);
                    selectionPreview = new Rectangle(left, top,
                            Math.abs(selectionStart.x - end.x) + 1,
                            Math.abs(selectionStart.y - end.y) + 1);
                    repaint();
                }
                private void updateTransformPreview(MouseEvent e) {
                    Point cell = toCell(e);
                    transformPreview = cell != null && canPlaceClipboardAt(cell.x, cell.y,
                            moveTransform ? selection : null)
                            ? new Rectangle(cell.x, cell.y, clipboard[0].length, clipboard.length) : null;
                    repaint();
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
            if (selection != null) drawRectangleOverlay(g, selection, new Color(90, 190, 255, 220));
            if (selectionPreview != null) drawRectangleOverlay(g, selectionPreview, new Color(110, 210, 255, 220));
            if (transformMode && transformPreview != null)
                drawRectangleOverlay(g, transformPreview, new Color(100, 240, 150, 210));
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

        private void drawRectangleOverlay(Graphics2D g, Rectangle rectangle, Color color) {
            int px = offsetX + rectangle.x * cellSize;
            int py = offsetY + rectangle.y * cellSize;
            int w = rectangle.width * cellSize, h = rectangle.height * cellSize;
            g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 45));
            g.fillRect(px, py, w, h);
            g.setColor(color);
            g.setStroke(new BasicStroke(2f));
            g.drawRect(px + 1, py + 1, Math.max(1, w - 2), Math.max(1, h - 2));
        }
    }
}