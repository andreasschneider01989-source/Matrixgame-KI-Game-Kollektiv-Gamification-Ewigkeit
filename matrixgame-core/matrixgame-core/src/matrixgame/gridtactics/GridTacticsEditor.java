package matrixgame.gridtactics;

import matrixgame.strategy.DecisionTrace;
import matrixgame.strategy.SearchAlgorithms;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JToggleButton;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.UUID;

/** Desktop editor and local two-team game. No networking or telemetry. */
@SuppressWarnings("serial")
public final class GridTacticsEditor extends JFrame {
    private static final long serialVersionUID = 1L;
    private final GridTacticsGame game = new GridTacticsGame();
    private GridTacticsGame.State state;
    private final Deque<GridTacticsGame.State> history = new ArrayDeque<>();
    private final String runId = UUID.randomUUID().toString();
    private int traceCounter;
    private GridTacticsGame.Unit selected;
    private boolean editorMode = true;
    private boolean placingUnit;
    private boolean blockingTerrain;

    private final GridCanvas canvas = new GridCanvas();
    private final JLabel status = new JLabel("Editor bereit. Wähle eine Unit oder platziere neue Einheiten.");
    private final JComboBox<String> teamChoice = new JComboBox<>(new String[]{"Team Blau", "Team Rot"});
    private final JComboBox<String> archetypeChoice = new JComboBox<>(new String[]{"König", "Infanterie", "Fernkämpfer", "Späher"});
    private final JSpinner hp = spinner(12, 1, 100, 1);
    private final JSpinner damage = spinner(4, 0, 30, 1);
    private final JSpinner move = spinner(2, 0, 8, 1);
    private final JSpinner range = spinner(1, 0, 8, 1);
    private final JSpinner width = spinner(8, 6, 20, 1);
    private final JSpinner height = spinner(8, 6, 20, 1);
    private final JComboBox<GridTacticsGame.DistanceMetric> metric = new JComboBox<>(GridTacticsGame.DistanceMetric.values());
    private final JCheckBox lineOfSight = new JCheckBox("Terrain blockiert Angriffe entlang der Sichtlinie");
    private final JCheckBox aiEnabled = new JCheckBox("Team Rot: Minimax-Gegner", true);
    private final JSpinner searchDepth = spinner(2, 1, 3, 1);
    private final JToggleButton editorToggle = new JToggleButton("Editor: EIN", true);
    private final JButton placeButton = new JButton("Unit platzieren …");
    private final JButton blockButton = new JButton("Blockfeld setzen/entfernen");
    private final JButton removeButton = new JButton("Ausgewählte Unit löschen");
    private final JButton updateStatsButton = new JButton("Unit-Werte übernehmen");
    private final JButton startButton = new JButton("Spiel starten");
    private final JButton undoButton = new JButton("Rückgängig");
    private final JButton passButton = new JButton("Passen (nur ohne legale Aktion)");

    public GridTacticsEditor() {
        super("Matrixgame — Grid Tactics & Minimax Editor v0.1");
        state = game.newGame(defaultRules());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));
        add(buildTopBar(), BorderLayout.NORTH);
        canvas.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        add(new JScrollPane(canvas), BorderLayout.CENTER);
        add(buildSidePanel(), BorderLayout.EAST);
        status.setBorder(BorderFactory.createEmptyBorder(5, 10, 8, 10));
        add(status, BorderLayout.SOUTH);
        setMinimumSize(new Dimension(950, 690));
        setSize(1120, 800);
        setLocationRelativeTo(null);
        refresh();
    }

    private static GridTacticsGame.BoardRules defaultRules() {
        return new GridTacticsGame.BoardRules(8, 8, GridTacticsGame.DistanceMetric.MANHATTAN, false);
    }

    private static JSpinner spinner(int value, int min, int max, int step) {
        return new JSpinner(new SpinnerNumberModel(value, min, max, step));
    }

    private JPanel buildTopBar() {
        JPanel panel = new JPanel();
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        JButton newGame = new JButton("Neue Demo");
        newGame.addActionListener(e -> resetDemo());
        editorToggle.addActionListener(e -> toggleEditor());
        startButton.addActionListener(e -> startGame());
        undoButton.addActionListener(e -> undo());
        panel.add(newGame);
        panel.add(editorToggle);
        panel.add(startButton);
        panel.add(undoButton);
        panel.add(aiEnabled);
        panel.add(new JLabel("Minimax Tiefe:"));
        panel.add(searchDepth);
        return panel;
    }

    private JPanel buildSidePanel() {
        JPanel panel = new JPanel(new GridLayout(0, 1, 4, 4));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(8, 0, 8, 8),
                BorderFactory.createTitledBorder("Regeln & Unit-Editor")));
        panel.setPreferredSize(new Dimension(285, 600));
        panel.add(new JLabel("Spielfeldgröße"));
        panel.add(labeled("Breite", width));
        panel.add(labeled("Höhe", height));
        panel.add(new JLabel("Distanzmetrik"));
        panel.add(metric);
        panel.add(lineOfSight);
        JButton applyRules = new JButton("Spielfeldregeln anwenden");
        applyRules.addActionListener(e -> applyBoardRules());
        panel.add(applyRules);
        panel.add(new JLabel(""));
        panel.add(new JLabel("Einheit konfigurieren"));
        panel.add(labeled("Team", teamChoice));
        panel.add(labeled("Klasse", archetypeChoice));
        panel.add(labeled("Lebenspunkte", hp));
        panel.add(labeled("Schaden", damage));
        panel.add(labeled("Bewegung (Felder)", move));
        panel.add(labeled("Angriffsreichweite", range));
        archetypeChoice.addActionListener(e -> loadPreset());
        placeButton.addActionListener(e -> beginPlacement());
        updateStatsButton.addActionListener(e -> updateSelectedStats());
        removeButton.addActionListener(e -> removeSelected());
        blockButton.addActionListener(e -> toggleBlockingMode());
        passButton.addActionListener(e -> passTurn());
        panel.add(placeButton);
        panel.add(updateStatsButton);
        panel.add(removeButton);
        panel.add(blockButton);
        panel.add(passButton);
        panel.add(new JLabel(""));
        JLabel guide = new JLabel("<html><b>Spielregeln</b><br>• Ein Zug = eine Unit bewegen ODER angreifen.<br>• König besiegen = Partie gewinnen.<br>• Bewegung: kürzester Pfad, blockierte Felder zählen nicht.<br>• Angriff: konfigurierte Distanz; optional Sichtlinie.<br>• Keine Zeit- oder XP-Strafen.</html>");
        panel.add(guide);
        return panel;
    }

    private JPanel labeled(String label, java.awt.Component component) {
        JPanel p = new JPanel(new BorderLayout(4, 0));
        p.add(new JLabel(label), BorderLayout.WEST);
        p.add(component, BorderLayout.EAST);
        return p;
    }

    private void resetDemo() {
        state = game.newGame(defaultRules());
        history.clear();
        selected = null;
        editorMode = true;
        editorToggle.setSelected(true);
        editorToggle.setText("Editor: EIN");
        status.setText("Neue Demo geladen. Team Blau beginnt; du kannst das Brett zuerst editieren.");
        refresh();
    }

    private void toggleEditor() {
        if (editorToggle.isSelected()) {
            editorMode = true;
            placingUnit = false;
            blockingTerrain = false;
            startButton.setText("Spiel starten");
            status.setText("Editor aktiv. Änderungen betreffen nur das lokale Brett.");
        } else {
            startGame();
        }
        refresh();
    }

    private void startGame() {
        if (!state.hasKing(0) || !state.hasKing(1)) {
            JOptionPane.showMessageDialog(this, "Jedes Team braucht genau einen König, um zu starten.",
                    "König fehlt", JOptionPane.INFORMATION_MESSAGE);
            editorToggle.setSelected(true);
            editorMode = true;
            return;
        }
        editorMode = false;
        editorToggle.setSelected(false);
        editorToggle.setText("Editor: AUS");
        placingUnit = false;
        blockingTerrain = false;
        startButton.setText("Spiel läuft");
        status.setText("Team Blau am Zug. Wähle eine eigene Unit und dann ein Ziel oder einen Gegner.");
        selected = null;
        refresh();
        runAiIfNeeded();
    }

    private void applyBoardRules() {
        try {
            GridTacticsGame.BoardRules rules = new GridTacticsGame.BoardRules(
                    (Integer) width.getValue(), (Integer) height.getValue(),
                    (GridTacticsGame.DistanceMetric) metric.getSelectedItem(), lineOfSight.isSelected());
            state = game.newGame(rules);
            history.clear();
            selected = null;
            editorMode = true;
            editorToggle.setSelected(true);
            editorToggle.setText("Editor: EIN");
            status.setText("Regeln übernommen; das Brett wurde mit einer neuen Demo-Aufstellung zurückgesetzt.");
            refresh();
        } catch (IllegalArgumentException ex) { showError(ex.getMessage()); }
    }

    private void loadPreset() {
        String kind = (String) archetypeChoice.getSelectedItem();
        if (kind == null) return;
        switch (kind) {
            case "König" -> setStats(18, 4, 1, 1);
            case "Infanterie" -> setStats(12, 5, 2, 1);
            case "Fernkämpfer" -> setStats(8, 3, 1, 3);
            case "Späher" -> setStats(7, 3, 3, 1);
            default -> { }
        }
    }

    private void setStats(int h, int d, int m, int r) {
        hp.setValue(h); damage.setValue(d); move.setValue(m); range.setValue(r);
    }

    private GridTacticsGame.UnitSpec specFromControls() {
        String kind = (String) archetypeChoice.getSelectedItem();
        return new GridTacticsGame.UnitSpec(kind == null ? "Custom" : kind,
                (Integer) hp.getValue(), (Integer) damage.getValue(),
                (Integer) move.getValue(), (Integer) range.getValue(), "König".equals(kind));
    }

    private void beginPlacement() {
        if (!editorMode) { status.setText("Zum Platzieren zuerst den Editor aktivieren."); return; }
        placingUnit = true;
        blockingTerrain = false;
        selected = null;
        status.setText("Platzierungsmodus: Klicke ein freies Feld. Team und Werte kommen aus dem rechten Editor.");
        refresh();
    }

    private void toggleBlockingMode() {
        if (!editorMode) { status.setText("Terrain kann nur im Editor verändert werden."); return; }
        blockingTerrain = !blockingTerrain;
        placingUnit = false;
        status.setText(blockingTerrain ? "Blockfeld-Modus: Klicke Felder zum Sperren/Freigeben." : "Blockfeld-Modus beendet.");
        refresh();
    }

    private void updateSelectedStats() {
        if (!editorMode || selected == null) { status.setText("Wähle im Editor zuerst eine Unit."); return; }
        try {
            pushHistory();
            state = game.updateUnitSpec(state, selected.id(), specFromControls());
            selected = state.unit(selected.id());
            status.setText("Unit-Werte aktualisiert: " + selected.id());
            refresh();
        } catch (IllegalArgumentException ex) { undoLastHistory(); showError(ex.getMessage()); }
    }

    private void removeSelected() {
        if (!editorMode || selected == null) return;
        pushHistory();
        state = game.removeUnit(state, selected.id());
        selected = null;
        status.setText("Unit entfernt. (Könige können im Editor ebenfalls neu gesetzt werden.)");
        refresh();
    }

    private void passTurn() {
        if (editorMode || game.isTerminal(state)) return;
        List<GridTacticsGame.Action> legal = game.legalActions(state);
        if (legal.size() != 1 || legal.get(0).type() != GridTacticsGame.ActionType.PASS) {
            status.setText("Passen ist nur erlaubt, wenn keine legale Bewegung oder Attacke existiert.");
            return;
        }
        applyHumanAction(legal.get(0));
        refresh();
        runAiIfNeeded();
    }

    private void undo() {
        if (history.isEmpty()) { status.setText("Noch kein Zug oder Editiervorgang zum Rückgängigmachen."); return; }
        state = history.pop();
        selected = null;
        status.setText("Letzte Aktion rückgängig gemacht.");
        refresh();
    }

    private void pushHistory() { history.push(state); }
    private void undoLastHistory() { if (!history.isEmpty()) state = history.pop(); }

    private void onCellClicked(GridTacticsGame.Position position) {
        GridTacticsGame.Unit onCell = state.unitAt(position);
        if (editorMode) {
            if (blockingTerrain) {
                try { pushHistory(); state = game.toggleBlocked(state, position); status.setText("Terrain aktualisiert auf Feld " + position); }
                catch (IllegalArgumentException ex) { undoLastHistory(); showError(ex.getMessage()); }
            } else if (placingUnit) {
                try {
                    pushHistory();
                    int team = teamChoice.getSelectedIndex();
                    state = game.addUnit(state, team, position, specFromControls());
                    placingUnit = false;
                    status.setText("Unit platziert. Du kannst Werte ändern oder das Spiel starten.");
                } catch (IllegalArgumentException ex) { undoLastHistory(); showError(ex.getMessage()); }
            } else if (onCell != null) {
                selected = onCell;
                teamChoice.setSelectedIndex(selected.team());
                archetypeChoice.setSelectedItem(selected.spec().archetype());
                hp.setValue(selected.spec().maxHealth());
                damage.setValue(selected.spec().damage());
                move.setValue(selected.spec().moveRange());
                range.setValue(selected.spec().attackRange());
                status.setText("Ausgewählt: " + selected.id() + " — Team " + (selected.team() == 0 ? "Blau" : "Rot"));
            } else if (selected != null) {
                try { pushHistory(); state = game.moveUnitInEditor(state, selected.id(), position); selected = state.unit(selected.id()); }
                catch (IllegalArgumentException ex) { undoLastHistory(); showError(ex.getMessage()); }
            }
            refresh();
            return;
        }
        if (game.isTerminal(state)) { status.setText("Partie beendet. Nutze Neue Demo, um neu zu starten."); return; }
        if (selected == null) {
            if (onCell != null && onCell.team() == state.currentPlayer()) {
                selected = onCell;
                status.setText("Ausgewählt: " + selected.id() + " — Zug " + (state.ply() + 1));
            } else status.setText("Wähle eine eigene Unit des aktiven Teams.");
            refresh();
            return;
        }
        if (onCell != null && onCell.team() == state.currentPlayer()) {
            selected = onCell;
            status.setText("Ausgewählt: " + selected.id());
            refresh();
            return;
        }
        List<GridTacticsGame.Action> legal = game.legalActions(state);
        GridTacticsGame.Action chosen = null;
        if (onCell != null) {
            for (GridTacticsGame.Action action : legal) {
                if (action.type() == GridTacticsGame.ActionType.ATTACK
                        && action.unitId().equals(selected.id()) && action.targetUnitId().equals(onCell.id())) { chosen = action; break; }
            }
        } else {
            for (GridTacticsGame.Action action : legal) {
                if (action.type() == GridTacticsGame.ActionType.MOVE
                        && action.unitId().equals(selected.id()) && action.destination().equals(position)) { chosen = action; break; }
            }
        }
        if (chosen == null) {
            status.setText("Dieses Ziel ist für die ausgewählte Unit nicht legal. Markierte Felder zeigen Bewegungsziele.");
        } else {
            applyHumanAction(chosen);
        }
        refresh();
        runAiIfNeeded();
    }

    private void applyHumanAction(GridTacticsGame.Action action) {
        pushHistory();
        state = game.apply(state, action);
        selected = null;
        status.setText(describe(action) + " — Team " + (state.currentPlayer() == 0 ? "Blau" : "Rot") + " ist am Zug.");
        if (game.isTerminal(state)) status.setText("Partie beendet — Team " + (game.winner(state) == 0 ? "Blau" : "Rot") + " gewinnt: König besiegt.");
    }

    private void runAiIfNeeded() {
        if (editorMode || !aiEnabled.isSelected() || game.isTerminal(state) || state.currentPlayer() != 1) return;
        int depthValue = (Integer) searchDepth.getValue();
        SearchAlgorithms.SearchResult<GridTacticsGame.Action> result;
        try {
            result = SearchAlgorithms.minimaxAlphaBeta(game, state, depthValue);
        } catch (RuntimeException ex) {
            status.setText("Minimax konnte nicht suchen: " + ex.getMessage());
            return;
        }
        if (result.action() == null) return;
        DecisionTrace trace = DecisionTrace.capture(runId, "event-" + (++traceCounter), Instant.now(),
                "matrixgame.grid-tactics", "0.1.0", state.ply(), 0L, depthValue, game, state, result);
        pushHistory();
        state = game.apply(state, result.action());
        selected = null;
        status.setText("Minimax: " + describe(result.action()) + " | Tiefe " + depthValue
                + " | Knoten " + trace.searchStats().nodesVisited() + " | verworfene Äste "
                + trace.searchStats().prunedBranches() + (game.isTerminal(state) ? " | Team Rot gewinnt!" : " | Team Blau ist am Zug."));
        refresh();
    }

    private static String describe(GridTacticsGame.Action action) {
        return switch (action.type()) {
            case MOVE -> action.unitId() + " bewegt nach " + action.destination();
            case ATTACK -> action.unitId() + " greift " + action.targetUnitId() + " an";
            case PASS -> "Keine legale Aktion — passen";
        };
    }

    private void showError(String message) {
        status.setText("Hinweis: " + message);
    }

    private void refresh() {
        canvas.revalidate();
        canvas.repaint();
        undoButton.setEnabled(!history.isEmpty());
        startButton.setEnabled(editorMode);
        startButton.setText(editorMode ? "Spiel starten" : "Spiel läuft");
        removeButton.setEnabled(editorMode && selected != null);
        updateStatsButton.setEnabled(editorMode && selected != null);
        placeButton.setEnabled(editorMode);
        blockButton.setEnabled(editorMode);
        boolean canPass = !editorMode && !game.isTerminal(state);
        if (canPass) {
            List<GridTacticsGame.Action> actions = game.legalActions(state);
            canPass = actions.size() == 1 && actions.get(0).type() == GridTacticsGame.ActionType.PASS;
        }
        passButton.setEnabled(canPass);
    }

    private final class GridCanvas extends JPanel {
        private static final long serialVersionUID = 1L;
        private static final int CELL = 62;
        GridCanvas() {
            setBackground(new Color(16, 22, 32));
            addMouseListener(new MouseAdapter() {
                @Override public void mousePressed(MouseEvent e) {
                    int x = (e.getX() - 6) / CELL;
                    int y = (e.getY() - 6) / CELL;
                    if (e.getX() >= 6 && e.getY() >= 6 && x >= 0 && y >= 0
                            && x < state.rules().width() && y < state.rules().height()) {
                        onCellClicked(new GridTacticsGame.Position(x, y));
                    }
                }
            });
        }
        @Override public Dimension getPreferredSize() {
            return new Dimension(state.rules().width() * CELL + 12, state.rules().height() * CELL + 12);
        }
        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            List<GridTacticsGame.Position> validMoves = List.of();
            if (selected != null && !editorMode) {
                validMoves = game.legalActions(state).stream()
                        .filter(a -> a.type() == GridTacticsGame.ActionType.MOVE && a.unitId().equals(selected.id()))
                        .map(GridTacticsGame.Action::destination).toList();
            }
            for (int y = 0; y < state.rules().height(); y++) {
                for (int x = 0; x < state.rules().width(); x++) {
                    int px = 6 + x * CELL, py = 6 + y * CELL;
                    GridTacticsGame.Position p = new GridTacticsGame.Position(x, y);
                    g.setColor((x + y) % 2 == 0 ? new Color(40, 54, 68) : new Color(31, 43, 56));
                    g.fillRoundRect(px, py, CELL - 2, CELL - 2, 5, 5);
                    if (validMoves.contains(p)) {
                        g.setColor(new Color(70, 180, 125, 115));
                        g.fillRoundRect(px + 4, py + 4, CELL - 10, CELL - 10, 8, 8);
                    }
                    if (state.blocked().contains(p)) {
                        g.setColor(new Color(95, 103, 113));
                        g.fillRoundRect(px + 6, py + 6, CELL - 16, CELL - 16, 6, 6);
                        g.setColor(new Color(195, 205, 215));
                        g.drawLine(px + 12, py + 12, px + CELL - 16, py + CELL - 16);
                        g.drawLine(px + CELL - 16, py + 12, px + 12, py + CELL - 16);
                    }
                    g.setColor(new Color(85, 100, 118));
                    g.setStroke(new BasicStroke(1f));
                    g.drawRoundRect(px, py, CELL - 2, CELL - 2, 5, 5);
                }
            }
            for (GridTacticsGame.Unit unit : state.units()) {
                int px = 6 + unit.position().x() * CELL;
                int py = 6 + unit.position().y() * CELL;
                boolean isSelected = selected != null && selected.id().equals(unit.id());
                g.setColor(unit.team() == 0 ? new Color(65, 145, 245) : new Color(225, 85, 78));
                g.fillOval(px + 8, py + 7, CELL - 20, CELL - 20);
                if (isSelected) {
                    g.setColor(new Color(255, 232, 105));
                    g.setStroke(new BasicStroke(3f));
                    g.drawOval(px + 5, py + 4, CELL - 14, CELL - 14);
                }
                g.setColor(Color.WHITE);
                g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
                String glyph = unit.spec().king() ? "K" : unit.spec().archetype().substring(0, 1).toUpperCase(java.util.Locale.ROOT);
                g.drawString(glyph, px + CELL / 2 - 7, py + 31);
                g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 10));
                g.drawString("" + unit.health() + " HP", px + 5, py + CELL - 7);
            }
            g.setColor(new Color(215, 225, 238));
            g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
            g.drawString("Team " + (state.currentPlayer() == 0 ? "BLAU" : "ROT") + " am Zug | Aktion: bewegen ODER angreifen",
                    10, state.rules().height() * CELL + 10);
            g.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GridTacticsEditor().setVisible(true));
    }
}
