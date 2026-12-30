package matrixgame.gridtactics;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JColorChooser;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JTextField;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JToggleButton;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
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
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Interactive Swing editor and local Human/AI/AI-vs-AI game. */
@SuppressWarnings("serial")
public final class GridTacticsEditor extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final int AI_AUTO_ACTION_CAP = 120;

    private final GridTacticsGame game = new GridTacticsGame();
    private GridTacticsGame.State state;
    private final Deque<GridTacticsGame.State> history = new ArrayDeque<>();
    private final String runId = UUID.randomUUID().toString();
    private int traceCounter;
    private int consecutiveAiActions;
    private boolean aiStepScheduled;
    private GridTacticsGame.Unit selected;
    private boolean editorMode = true;
    private boolean placingUnit;
    private boolean blockingTerrain;

    private final GridCanvas canvas = new GridCanvas();
    private final JLabel status = new JLabel("Editor bereit. Wähle eine Unit oder platziere neue Einheiten.");
    private final JLabel selectedInfo = new JLabel("<html><b>Keine Unit ausgewählt</b></html>");
    private final JLabel searchInfo = new JLabel("<html>Bewertung: Heuristik-Skala, keine kalibrierte Gewinnwahrscheinlichkeit.</html>");
    private final JLabel physicsInfo = new JLabel("<html><b>Physik-Ledger</b><br>Startet mit der Partie.</html>");
    private GridTacticsGame.State physicsBaseline;

    private final JComboBox<String> teamChoice = new JComboBox<>(new String[]{"Team Blau", "Team Rot"});
    private final JComboBox<String> archetypeChoice = new JComboBox<>(new String[]{"König", "Infanterie", "Fernkämpfer", "Späher"});
    private final JTextField symbolInput = new JTextField("K", 2);
    private int unitColorRgb = -1;
    private final JButton chooseUnitColorButton = new JButton("Einzelfarbe …");
    private final JButton resetUnitColorButton = new JButton("Teamfarbe");
    private final JSpinner hp = spinner(12, 1, 100, 1);
    private final JSpinner damage = spinner(4, 0, 30, 1);
    private final JSpinner move = spinner(2, 0, 8, 1);
    private final JSpinner range = spinner(1, 0, 8, 1);
    private final JCheckBox moveAndAttack = new JCheckBox("Bewegen + Angreifen im Teamzug");
    private final JSpinner width = spinner(8, 6, 20, 1);
    private final JSpinner height = spinner(8, 6, 20, 1);
    private final JComboBox<GridTacticsGame.DistanceMetric> metric =
            new JComboBox<>(GridTacticsGame.DistanceMetric.values());
    private final JCheckBox lineOfSight = new JCheckBox("Blockfelder sperren Sichtlinie");

    private final JComboBox<String> blueController = new JComboBox<>(new String[]{"Mensch", "KI"});
    private final JComboBox<String> redController = new JComboBox<>(new String[]{"KI", "Mensch"});
    private final JComboBox<GridTacticsSearch.EvaluationProfile> blueProfile =
            new JComboBox<>(GridTacticsSearch.EvaluationProfile.values());
    private final JComboBox<GridTacticsSearch.EvaluationProfile> redProfile =
            new JComboBox<>(GridTacticsSearch.EvaluationProfile.values());
    private final JSpinner searchDepth = spinner(3, 1, 12, 1);
    private final JSpinner searchTimeMs = spinner(250, 25, 5000, 25);
    private final JSpinner blueAiDepth = spinner(8, 1, 32, 1);
    private final JSpinner redAiDepth = spinner(8, 1, 32, 1);
    private final JSpinner blueAiTimeMs = spinner(1500, 10, 60000, 10);
    private final JSpinner redAiTimeMs = spinner(1500, 10, 60000, 10);
    private final JSpinner tournamentSeeds = spinner(2, 1, 10, 1);
    private final JSpinner tournamentMaxPlies = spinner(8, 4, 40, 2);

    private final JToggleButton editorToggle = new JToggleButton("Editor: EIN", true);
    private final JButton placeButton = new JButton("Unit platzieren …");
    private final JButton blockButton = new JButton("Blockfeld setzen/entfernen");
    private final JButton removeButton = new JButton("Ausgewählte Unit löschen");
    private final JButton updateStatsButton = new JButton("Unit-Werte übernehmen");
    private final JButton startButton = new JButton("Spiel starten");
    private final JButton undoButton = new JButton("Rückgängig");
    private final JButton endTurnButton = new JButton("Unit-Aktivierung beenden");
    private final JButton benchmarkButton = new JButton("Zwei Profile vergleichen");
    private final JButton leagueBenchmarkButton = new JButton("Alle vier KI-Profile: Turnier");
    private final JButton continueAiButton = new JButton("KI-Duell fortsetzen");

    public GridTacticsEditor() {
        super("Matrixgame — Grid Tactics AI Lab v0.5");
        state = game.newGame(defaultRules());
        archetypeChoice.setEditable(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setJMenuBar(buildMenuBar());
        setLayout(new BorderLayout(8, 8));
        add(buildTopBar(), BorderLayout.NORTH);
        canvas.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        add(new JScrollPane(canvas), BorderLayout.CENTER);
        add(new JScrollPane(buildSidePanel()), BorderLayout.EAST);
        status.setBorder(BorderFactory.createEmptyBorder(5, 10, 8, 10));
        add(status, BorderLayout.SOUTH);
        setMinimumSize(new Dimension(1180, 760));
        setSize(1460, 900);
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
        editorToggle.addActionListener(e -> {
            if (editorToggle.isSelected()) {
                editorMode = true;
                placingUnit = false;
                blockingTerrain = false;
                status.setText("Editor aktiviert. Das Spiel ist pausiert; Änderungen bleiben lokal.");
                refresh();
            } else {
                startGame();
            }
        });
        startButton.addActionListener(e -> startGame());
        undoButton.addActionListener(e -> undo());
        continueAiButton.addActionListener(e -> {
            consecutiveAiActions = 0;
            runAiIfNeeded();
        });
        JButton endTurnTop = new JButton("Aktivierung beenden");
        endTurnTop.addActionListener(e -> endTeamTurn());
        panel.add(newGame);
        panel.add(editorToggle);
        panel.add(startButton);
        panel.add(undoButton);
        panel.add(endTurnTop);
        panel.add(new JLabel("Blau:"));
        panel.add(blueController);
        panel.add(new JLabel("Rot:"));
        panel.add(redController);
        panel.add(continueAiButton);
        return panel;
    }

    private JPanel buildSidePanel() {
        JPanel panel = new JPanel(new GridLayout(0, 1, 4, 4));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(8, 0, 8, 8),
                BorderFactory.createTitledBorder("Regeln, Units & KI-Labor")));
        panel.setPreferredSize(new Dimension(360, 850));

        panel.add(new JLabel("Spielfeld"));
        panel.add(labeled("Breite", width));
        panel.add(labeled("Höhe", height));
        panel.add(labeled("Distanz", metric));
        panel.add(lineOfSight);
        JButton applyRules = new JButton("Spielfeldregeln anwenden");
        applyRules.addActionListener(e -> applyBoardRules());
        panel.add(applyRules);

        panel.add(new JLabel(" "));
        panel.add(new JLabel("Unit-Editor"));
        panel.add(labeled("Team", teamChoice));
        panel.add(labeled("Einheitentyp (frei editierbar)", archetypeChoice));
        panel.add(labeled("Einheiten-Buchstabe", symbolInput));
        chooseUnitColorButton.addActionListener(e -> chooseUnitColor());
        resetUnitColorButton.addActionListener(e -> {
            unitColorRgb = -1;
            updateColorButton();
        });
        panel.add(chooseUnitColorButton);
        panel.add(resetUnitColorButton);
        panel.add(labeled("Lebenspunkte", hp));
        panel.add(labeled("Schaden", damage));
        panel.add(labeled("Bewegung (Felder)", move));
        panel.add(labeled("Angriffsreichweite", range));
        panel.add(moveAndAttack);
        archetypeChoice.addActionListener(e -> loadPreset());
        placeButton.addActionListener(e -> beginPlacement());
        updateStatsButton.addActionListener(e -> updateSelectedStats());
        removeButton.addActionListener(e -> removeSelected());
        blockButton.addActionListener(e -> toggleBlockingMode());
        endTurnButton.addActionListener(e -> endTeamTurn());
        panel.add(placeButton);
        panel.add(updateStatsButton);
        panel.add(removeButton);
        panel.add(blockButton);
        panel.add(endTurnButton);

        panel.add(new JLabel(" "));
        panel.add(new JLabel("Ausgewählte Unit"));
        selectedInfo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(90, 110, 130)),
                BorderFactory.createEmptyBorder(7, 7, 7, 7)));
        panel.add(selectedInfo);

        panel.add(new JLabel(" "));
        panel.add(new JLabel("KI-Züge — Einstellungen gelten direkt"));
        panel.add(labeled("Blau: Evaluierung", blueProfile));
        panel.add(labeled("Blau: maximale Tiefe", blueAiDepth));
        panel.add(labeled("Blau: Zeitbudget je Zug (ms)", blueAiTimeMs));
        panel.add(labeled("Rot: Evaluierung", redProfile));
        panel.add(labeled("Rot: maximale Tiefe", redAiDepth));
        panel.add(labeled("Rot: Zeitbudget je Zug (ms)", redAiTimeMs));
        panel.add(new JLabel("Turnier / Benchmark — separat"));
        panel.add(labeled("Benchmark-Suchtiefe", searchDepth));
        panel.add(labeled("Benchmark-Zeitbudget (ms)", searchTimeMs));
        benchmarkButton.addActionListener(e -> runBenchmark());
        panel.add(benchmarkButton);
        panel.add(labeled("Round-Robin Seeds", tournamentSeeds));
        panel.add(labeled("Max. Teilaktionen je Partie", tournamentMaxPlies));
        leagueBenchmarkButton.addActionListener(e -> runLeagueBenchmark());
        panel.add(leagueBenchmarkButton);
        searchInfo.setBorder(BorderFactory.createEmptyBorder(6, 3, 6, 3));
        panel.add(searchInfo);
        physicsInfo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(90, 110, 130)),
                BorderFactory.createEmptyBorder(6, 7, 6, 7)));
        panel.add(physicsInfo);

        JLabel guide = new JLabel("<html><b>Spielregeln v0.5</b><br>"
                + "• Einzelaktion: Bewegung ODER Angriff pro Teamzug.<br>"
                + "• Flexibel: eine Bewegung UND ein Angriff pro Teamzug.<br>"
                + "• „Teamzug beenden“ wechselt die Farbe.<br>"
                + "• Rot markierte Gegner können ausgewählt angegriffen werden.<br>"
                + "• König besiegen = Partie gewinnen.<br>"
                + "• Minimax: iterative Vertiefung + Alpha-Beta + Zeitlimit.<br>"
                + "• Round-Robin vergleicht alle vier Profile mit vertauschten Farben.<br>"
                + "• Treffer-Vorschau zeigt Schaden und mögliches K.O.<br>"
                + "• Gewinn-Tendenz ist ein Heuristikindex, keine echte Prozentprognose.</html>");
        panel.add(guide);
        return panel;
    }

    private JMenuBar buildMenuBar() {
        JMenuBar bar = new JMenuBar();
        JMenu gameMenu = new JMenu("Partie");
        JMenuItem newGame = new JMenuItem("Neue Demo");
        newGame.addActionListener(e -> resetDemo());
        JMenuItem start = new JMenuItem("Spiel starten");
        start.addActionListener(e -> startGame());
        JMenuItem end = new JMenuItem("Aktivierung beenden / Zug übergeben");
        end.addActionListener(e -> endTeamTurn());
        JMenuItem undo = new JMenuItem("Rückgängig");
        undo.addActionListener(e -> undo());
        gameMenu.add(newGame);
        gameMenu.add(start);
        gameMenu.add(end);
        gameMenu.addSeparator();
        gameMenu.add(undo);

        JMenu blue = new JMenu("Blau");
        JMenuItem blueSettings = new JMenuItem("Controller & KI-Einstellungen …");
        blueSettings.addActionListener(e -> showTeamSettings(0));
        blue.add(blueSettings);

        JMenu red = new JMenu("Rot");
        JMenuItem redSettings = new JMenuItem("Controller & KI-Einstellungen …");
        redSettings.addActionListener(e -> showTeamSettings(1));
        red.add(redSettings);

        bar.add(gameMenu);
        bar.add(blue);
        bar.add(red);
        return bar;
    }

    private void showTeamSettings(int team) {
        JComboBox<String> controller = new JComboBox<>(new String[]{"Mensch", "KI"});
        JComboBox<GridTacticsSearch.EvaluationProfile> profile =
                new JComboBox<>(GridTacticsSearch.EvaluationProfile.values());
        JSpinner depth = spinner(depthFor(team), 1, 32, 1);
        JSpinner time = spinner((int) timeFor(team), 10, 60000, 10);
        controller.setSelectedItem((team == 0 ? blueController : redController).getSelectedItem());
        profile.setSelectedItem(profileFor(team));

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 6));
        form.add(new JLabel("Steuerung"));
        form.add(controller);
        form.add(new JLabel("Evaluierungsstrategie"));
        form.add(profile);
        form.add(new JLabel("Maximale Suchtiefe"));
        form.add(depth);
        form.add(new JLabel("Maximale Rechenzeit pro Zug (ms)"));
        form.add(time);
        int result = JOptionPane.showConfirmDialog(this, form,
                "Konfiguration Team " + teamName(team), JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        if (team == 0) {
            blueController.setSelectedItem(controller.getSelectedItem());
            blueProfile.setSelectedItem(profile.getSelectedItem());
            blueAiDepth.setValue(depth.getValue());
            blueAiTimeMs.setValue(time.getValue());
        } else {
            redController.setSelectedItem(controller.getSelectedItem());
            redProfile.setSelectedItem(profile.getSelectedItem());
            redAiDepth.setValue(depth.getValue());
            redAiTimeMs.setValue(time.getValue());
        }
        status.setText("Einstellungen für Team " + teamName(team) + " übernommen.");
        refresh();
        runAiIfNeeded();
    }

    private int depthFor(int team) {
        return (Integer) (team == 0 ? blueAiDepth.getValue() : redAiDepth.getValue());
    }

    private long timeFor(int team) {
        return (Integer) (team == 0 ? blueAiTimeMs.getValue() : redAiTimeMs.getValue());
    }

    private void chooseUnitColor() {
        Color initial = unitColorRgb >= 0 ? new Color(unitColorRgb)
                : (teamChoice.getSelectedIndex() == 0 ? new Color(65, 145, 245) : new Color(225, 85, 78));
        Color chosen = JColorChooser.showDialog(this, "Einheiten-Darstellungsfarbe", initial);
        if (chosen != null) {
            unitColorRgb = chosen.getRGB() & 0xFFFFFF;
            updateColorButton();
        }
    }

    private void updateColorButton() {
        chooseUnitColorButton.setText(unitColorRgb < 0 ? "Einzelfarbe …" :
                String.format(java.util.Locale.ROOT, "#%06X …", unitColorRgb));
    }

    private JPanel labeled(String label, java.awt.Component component) {
        JPanel p = new JPanel(new BorderLayout(4, 0));
        p.add(new JLabel(label), BorderLayout.WEST);
        p.add(component, BorderLayout.EAST);
        return p;
    }

    private void resetDemo() {
        state = game.newGame(defaultRules());
        physicsBaseline = null;
        history.clear();
        selected = null;
        editorMode = true;
        consecutiveAiActions = 0;
        editorToggle.setSelected(true);
        editorToggle.setText("Editor: EIN");
        status.setText("Demo neu geladen. Flexible Fernkämpfer und Späher können bewegen und angreifen.");
        refresh();
    }

    private void startGame() {
        if (!state.hasKing(0) || !state.hasKing(1)) {
            JOptionPane.showMessageDialog(this, "Jedes Team braucht einen König, um zu starten.",
                    "König fehlt", JOptionPane.INFORMATION_MESSAGE);
            editorToggle.setSelected(true);
            editorMode = true;
            return;
        }
        state = game.resetRepetitionHistory(state);
        physicsBaseline = state;
        editorMode = false;
        editorToggle.setSelected(false);
        editorToggle.setText("Editor: AUS");
        placingUnit = false;
        blockingTerrain = false;
        selected = null;
        consecutiveAiActions = 0;
        status.setText("Spiel gestartet. Team " + teamName(state.currentPlayer()) + " beginnt.");
        refresh();
        runAiIfNeeded();
    }

    private void applyBoardRules() {
        try {
            GridTacticsGame.BoardRules rules = new GridTacticsGame.BoardRules(
                    (Integer) width.getValue(), (Integer) height.getValue(),
                    (GridTacticsGame.DistanceMetric) metric.getSelectedItem(), lineOfSight.isSelected());
            state = game.newGame(rules);
            physicsBaseline = null;
            history.clear();
            selected = null;
            editorMode = true;
            editorToggle.setSelected(true);
            editorToggle.setText("Editor: EIN");
            status.setText("Regeln übernommen; neue Demo-Aufstellung geladen.");
            refresh();
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void loadPreset() {
        String kind = (String) archetypeChoice.getSelectedItem();
        if (kind == null) return;
        switch (kind) {
            case "König" -> setStats(18, 4, 1, 1, false);
            case "Infanterie" -> setStats(12, 5, 2, 1, false);
            case "Fernkämpfer" -> setStats(8, 3, 1, 3, false);
            case "Späher" -> setStats(7, 3, 3, 1, false);
            default -> setStats(10, 4, 2, 1, false);
        }
        symbolInput.setText(kind.equals("König") ? "K"
                : kind.isBlank() ? "U" : kind.substring(0, 1).toUpperCase(java.util.Locale.ROOT));
    }

    private void setStats(int h, int d, int m, int r, boolean flexible) {
        hp.setValue(h);
        damage.setValue(d);
        move.setValue(m);
        range.setValue(r);
        moveAndAttack.setSelected(flexible);
    }

    private GridTacticsGame.UnitSpec specFromControls() {
        Object selectedType = archetypeChoice.getSelectedItem();
        String kind = selectedType == null ? "Custom" : selectedType.toString().trim();
        String glyph = symbolInput.getText().trim();
        if (glyph.length() != 1 || !Character.isLetterOrDigit(glyph.charAt(0))) {
            throw new IllegalArgumentException("Bitte genau einen Buchstaben oder eine Ziffer als Einheitensymbol eingeben.");
        }
        GridTacticsGame.ActionEconomy economy = moveAndAttack.isSelected()
                ? GridTacticsGame.ActionEconomy.MOVE_AND_ATTACK
                : GridTacticsGame.ActionEconomy.SINGLE_ACTION;
        return new GridTacticsGame.UnitSpec(kind,
                (Integer) hp.getValue(), (Integer) damage.getValue(),
                (Integer) move.getValue(), (Integer) range.getValue(), "König".equals(kind),
                economy, glyph.charAt(0), unitColorRgb);
    }

    private void beginPlacement() {
        if (!editorMode) { status.setText("Zum Platzieren zuerst den Editor aktivieren."); return; }
        placingUnit = true;
        blockingTerrain = false;
        selected = null;
        status.setText("Platzierungsmodus: Klicke ein freies Feld. Team und Profil kommen aus dem Unit-Editor.");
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
            status.setText("Unit-Profil aktualisiert: " + selected.id());
            refresh();
        } catch (IllegalArgumentException ex) {
            undoLastHistory();
            showError(ex.getMessage());
        }
    }

    private void removeSelected() {
        if (!editorMode || selected == null) return;
        pushHistory();
        state = game.removeUnit(state, selected.id());
        selected = null;
        status.setText("Unit entfernt. Ein König kann im Editor neu platziert werden.");
        refresh();
    }

    private void endTeamTurn() {
        if (editorMode || game.isTerminal(state)) return;
        GridTacticsGame.Action end = game.legalActions(state).stream()
                .filter(a -> a.type() == GridTacticsGame.ActionType.END_TURN
                        || a.type() == GridTacticsGame.ActionType.PASS).findFirst().orElse(null);
        if (end == null) return;
        applyHumanAction(end);
        refresh();
        runAiIfNeeded();
    }

    private void undo() {
        if (history.isEmpty()) { status.setText("Noch kein Zug oder Editiervorgang zum Rückgängigmachen."); return; }
        state = history.pop();
        selected = null;
        consecutiveAiActions = 0;
        status.setText("Letzte Aktion rückgängig gemacht.");
        refresh();
        runAiIfNeeded();
    }

    private void pushHistory() { history.push(state); }
    private void undoLastHistory() { if (!history.isEmpty()) state = history.pop(); }

    private void onCellClicked(GridTacticsGame.Position position) {
        GridTacticsGame.Unit onCell = state.unitAt(position);
        if (editorMode) {
            if (blockingTerrain) {
                try { pushHistory(); state = game.toggleBlocked(state, position); status.setText("Terrain aktualisiert: " + position); }
                catch (IllegalArgumentException ex) { undoLastHistory(); showError(ex.getMessage()); }
            } else if (placingUnit) {
                try {
                    pushHistory();
                    int team = teamChoice.getSelectedIndex();
                    state = game.addUnit(state, team, position, specFromControls());
                    placingUnit = false;
                    status.setText("Unit platziert. Profil kann weiter angepasst werden.");
                } catch (IllegalArgumentException ex) {
                    undoLastHistory();
                    showError(ex.getMessage());
                }
            } else if (onCell != null) {
                loadUnitIntoEditor(onCell);
                status.setText("Ausgewählt: " + onCell.id() + " — Team " + teamName(onCell.team()));
            } else if (selected != null) {
                try {
                    pushHistory();
                    state = game.moveUnitInEditor(state, selected.id(), position);
                    selected = state.unit(selected.id());
                } catch (IllegalArgumentException ex) {
                    undoLastHistory();
                    showError(ex.getMessage());
                }
            }
            refresh();
            return;
        }
        if (game.isTerminal(state)) { status.setText("Partie beendet. Nutze Neue Demo, um neu zu starten."); return; }
        if (isAi(state.currentPlayer())) { status.setText("Diese Farbe wird gerade von der KI gesteuert."); return; }

        if (selected == null) {
            if (onCell != null && onCell.team() == state.currentPlayer()) {
                if (state.activeUnitId() != null && !state.activeUnitId().equals(onCell.id())) {
                    status.setText("Diese Unit ist bereits aktiviert. Wähle " + state.activeUnitId() + ".");
                    refresh();
                    return;
                }
                selected = onCell;
                status.setText("Ausgewählt: " + selected.id() + " — Team " + teamName(state.currentPlayer()));
            } else {
                status.setText("Wähle zuerst eine eigene Unit des aktiven Teams.");
            }
            refresh();
            return;
        }
        if (onCell != null && onCell.team() == state.currentPlayer()) {
            if (state.activeUnitId() != null && !state.activeUnitId().equals(onCell.id())) {
                status.setText("Diese Unit ist bereits aktiviert. Beende zuerst ihre zweite Aktion oder den Zug.");
                refresh();
                return;
            }
            selected = onCell;
            status.setText("Ausgewählt: " + selected.id());
            refresh();
            return;
        }

        GridTacticsGame.Action chosen = null;
        for (GridTacticsGame.Action action : game.legalActions(state)) {
            if (onCell != null && action.type() == GridTacticsGame.ActionType.ATTACK
                    && action.unitId().equals(selected.id()) && action.targetUnitId().equals(onCell.id())) {
                chosen = action;
                break;
            }
            if (onCell == null && action.type() == GridTacticsGame.ActionType.MOVE
                    && action.unitId().equals(selected.id()) && action.destination().equals(position)) {
                chosen = action;
                break;
            }
        }
        if (chosen == null) {
            status.setText("Ziel nicht legal. Grün = Bewegung; rot markierte Gegner = möglicher Angriff.");
        } else {
            applyHumanAction(chosen);
        }
        refresh();
        runAiIfNeeded();
    }

    private void loadUnitIntoEditor(GridTacticsGame.Unit unit) {
        selected = unit;
        teamChoice.setSelectedIndex(unit.team());
        archetypeChoice.setSelectedItem(unit.spec().archetype());
        symbolInput.setText(Character.toString(unit.spec().symbol()));
        unitColorRgb = unit.spec().displayColorRgb();
        updateColorButton();
        hp.setValue(unit.spec().maxHealth());
        damage.setValue(unit.spec().damage());
        move.setValue(unit.spec().moveRange());
        range.setValue(unit.spec().attackRange());
        moveAndAttack.setSelected(unit.spec().actionEconomy() == GridTacticsGame.ActionEconomy.MOVE_AND_ATTACK);
    }

    private void applyHumanAction(GridTacticsGame.Action action) {
        int teamBefore = state.currentPlayer();
        pushHistory();
        state = game.apply(state, action);
        selected = null;
        if (action.type() == GridTacticsGame.ActionType.MOVE || action.type() == GridTacticsGame.ActionType.ATTACK) {
            GridTacticsGame.Unit acted = state.unit(action.unitId());
            boolean hasMoreForUnit = acted != null && state.currentPlayer() == teamBefore
                    && game.legalActions(state).stream().anyMatch(a -> action.unitId().equals(a.unitId()));
            if (hasMoreForUnit) selected = acted;
        }
        status.setText(describe(action) + " — Team " + teamName(state.currentPlayer()) + " ist am Zug.");
        if (game.isTerminal(state)) {
            status.setText(game.winner(state) < 0
                    ? "Partie beendet — Remis durch dreifache Stellungswiederholung."
                    : "Partie beendet — Team " + teamName(game.winner(state)) + " gewinnt: König besiegt.");
        } else if (state.currentPlayer() == teamBefore) {
            status.setText("Team " + teamName(teamBefore) + " bleibt am Zug: "
                    + "die aktivierte Unit kann ihre zweite Teilaktion nutzen. "
                    + "Mit „Aktivierung beenden“ geht es zur nächsten Farbe.");
        }
    }

    private void runAiIfNeeded() {
        if (aiStepScheduled || editorMode || game.isTerminal(state) || !isAi(state.currentPlayer())) return;
        if (consecutiveAiActions >= AI_AUTO_ACTION_CAP) {
            status.setText("KI-Duell nach " + AI_AUTO_ACTION_CAP
                    + " Aktionen pausiert. „KI-Duell fortsetzen“ startet den nächsten Abschnitt.");
            refresh();
            return;
        }

        // Snapshot the immutable position; search runs off the Swing event thread.
        final GridTacticsGame.State searchState = state;
        final int actingTeam = state.currentPlayer();
        final GridTacticsSearch.EvaluationProfile profile = profileFor(actingTeam);
        final int depth = depthFor(actingTeam);
        final long timeMs = timeFor(actingTeam);
        aiStepScheduled = true;
        status.setText("KI Team " + teamName(actingTeam) + " sucht mit " + profile
                + " (Tiefe " + depth + ", " + timeMs + " ms) …");
        refresh();

        new SwingWorker<GridTacticsSearch.SearchResult, Void>() {
            @Override
            protected GridTacticsSearch.SearchResult doInBackground() {
                return GridTacticsSearch.search(game, searchState, depth, timeMs, profile);
            }

            @Override
            protected void done() {
                aiStepScheduled = false;
                // Discard stale calculations after undo, reset, editor changes or another state transition.
                if (editorMode || state != searchState || game.isTerminal(state)
                        || state.currentPlayer() != actingTeam || !isAi(state.currentPlayer())) {
                    refresh();
                    if (!editorMode && !game.isTerminal(state) && isAi(state.currentPlayer())) runAiIfNeeded();
                    return;
                }
                try {
                    GridTacticsSearch.SearchResult result = get();
                    if (result.action() == null) {
                        status.setText("Die KI hat keine Aktion geliefert.");
                        refresh();
                        return;
                    }
                    GridTacticsGame.Action action = result.action();
                    pushHistory();
                    state = game.apply(state, action);
                    selected = null;
                    consecutiveAiActions++;
                    traceCounter++;
                    double nodesPerSecond = result.elapsedMillis() > 0
                            ? result.nodesVisited() * 1000.0 / result.elapsedMillis() : 0.0;
                    String stopReason = result.timedOut() ? "Zeitbudget erreicht"
                            : result.completedDepth() >= depth ? "Tiefenlimit erreicht"
                            : "Suche beendet";
                    searchInfo.setText(String.format(java.util.Locale.ROOT,
                            "<html><b>KI-Suchprotokoll · %s</b><br>"
                            + "Tiefe: %d / %d Aktivierungen · Stopp: %s<br>"
                            + "Zeit: %d / %d ms · Wurzelzüge: %d<br>"
                            + "Knoten: %d · Blätter: %d · Prunes: %d · %.0f Knoten/s<br>"
                            + "Heuristik-Index: %.1f/100 (keine Gewinnwahrscheinlichkeit)</html>",
                            profile, result.completedDepth(), depth, stopReason,
                            result.elapsedMillis(), timeMs, result.rootActionCount(),
                            result.nodesVisited(), result.leafEvaluations(), result.prunedBranches(),
                            nodesPerSecond, result.heuristicTendency()));
                    status.setText("KI Team " + teamName(actingTeam) + ": " + describe(action)
                            + " | " + result.completedDepth() + "/" + depth + " Aktivierungen"
                            + " | " + result.elapsedMillis() + " ms"
                            + " | " + result.nodesVisited() + " Knoten"
                            + (game.isTerminal(state)
                                    ? (game.winner(state) < 0
                                            ? " | Remis durch dreifache Stellungswiederholung"
                                            : " | Team " + teamName(game.winner(state)) + " gewinnt!")
                                    : " | Team " + teamName(state.currentPlayer()) + " ist am Zug."));
                    if (game.isTerminal(state)) consecutiveAiActions = 0;
                    refresh();
                    runAiIfNeeded();
                } catch (Exception ex) {
                    status.setText("KI-Suche fehlgeschlagen: " + ex.getMessage());
                    refresh();
                }
            }
        }.execute();
    }

    private void runBenchmark() {
        GridTacticsSearch.EvaluationProfile a = (GridTacticsSearch.EvaluationProfile) blueProfile.getSelectedItem();
        GridTacticsSearch.EvaluationProfile b = (GridTacticsSearch.EvaluationProfile) redProfile.getSelectedItem();
        int depth = (Integer) searchDepth.getValue();
        long time = (Integer) searchTimeMs.getValue();
        GridTacticsGame.State initial = game.newGame(state.rules());
        benchmarkButton.setEnabled(false);
        status.setText("Vergleich läuft: " + a + " gegen " + b + ", mit vertauschten Teamfarben …");
        new SwingWorker<GridTacticsTournament.PairResult, Void>() {
            @Override protected GridTacticsTournament.PairResult doInBackground() {
                return GridTacticsTournament.comparePair(game, initial, a, b, depth, time, 16);
            }
            @Override protected void done() {
                benchmarkButton.setEnabled(true);
                try {
                    GridTacticsTournament.PairResult result = get();
                    searchInfo.setText("<html><b>Side-Swap-Vergleich</b><br>" + result.summary()
                            + "<br>" + result.totalNodesVisited() + " Suchknoten · " + depth
                            + " Aktivierungstiefe · " + time + " ms/Zug</html>");
                    status.setText("Vergleich abgeschlossen. Zwei Partien mit getauschten Farben; kleine Stichprobe, kein allgemeines Stärke-Rating.");
                } catch (Exception ex) {
                    status.setText("Vergleich fehlgeschlagen: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void runLeagueBenchmark() {
        int seeds = (Integer) tournamentSeeds.getValue();
        int maxPlies = (Integer) tournamentMaxPlies.getValue();
        int depth = (Integer) searchDepth.getValue();
        long time = (Integer) searchTimeMs.getValue();
        GridTacticsGame.BoardRules rules = state.rules();
        leagueBenchmarkButton.setEnabled(false);
        benchmarkButton.setEnabled(false);
        status.setText("Round-Robin läuft: alle vier Profile, " + seeds
                + " Start-Seeds, Tiefe " + depth + ", " + time + " ms/Zug …");
        new SwingWorker<GridTacticsTournament.LeagueResult, Void>() {
            @Override
            protected GridTacticsTournament.LeagueResult doInBackground() {
                return GridTacticsTournament.roundRobin(game, rules, seeds, depth, time, maxPlies);
            }

            @Override
            protected void done() {
                leagueBenchmarkButton.setEnabled(true);
                benchmarkButton.setEnabled(true);
                try {
                    GridTacticsTournament.LeagueResult result = get();
                    StringBuilder html = new StringBuilder("<html><b>Round-Robin: alle KI-Profile</b><br>");
                    for (int i = 0; i < result.standings().size(); i++) {
                        GridTacticsTournament.Standing standing = result.standings().get(i);
                        html.append(i + 1).append(". ").append(standing.profile())
                                .append(" · ").append(standing.points()).append(" Pkt · ")
                                .append(standing.wins()).append("S/")
                                .append(standing.draws()).append("R/")
                                .append(standing.losses()).append("N<br>");
                    }
                    html.append(result.seedCount()).append(" Seeds · ")
                            .append(result.games()).append(" Partien · ")
                            .append(result.totalNodesVisited()).append(" Knoten<br>")
                            .append("Tiefe ").append(depth).append(" · ")
                            .append(time).append(" ms/Zug</html>");
                    searchInfo.setText(html.toString());
                    status.setText("Round-Robin abgeschlossen. Ergebnis ist eine kleine Vergleichsstichprobe, kein kalibriertes Stärke-Rating.");
                } catch (Exception ex) {
                    status.setText("Round-Robin fehlgeschlagen: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private boolean isAi(int team) {
        return "KI".equals((team == 0 ? blueController : redController).getSelectedItem());
    }

    private GridTacticsSearch.EvaluationProfile profileFor(int team) {
        return (GridTacticsSearch.EvaluationProfile) (team == 0
                ? blueProfile.getSelectedItem() : redProfile.getSelectedItem());
    }

    private static String teamName(int team) { return team == 0 ? "Blau" : "Rot"; }

    private static String describe(GridTacticsGame.Action action) {
        return switch (action.type()) {
            case MOVE -> action.unitId() + " bewegt nach " + action.destination();
            case ATTACK -> action.unitId() + " greift " + action.targetUnitId() + " an";
            case END_TURN -> "Unit-Aktivierung beendet";
            case PASS -> "Keine Aktion möglich — Zug weitergegeben";
        };
    }

    private void showError(String message) { status.setText("Hinweis: " + message); }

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
        boolean mayEndUnitActivation = !editorMode && !game.isTerminal(state) && !isAi(state.currentPlayer())
                && game.legalActions(state).stream().anyMatch(a -> a.type() == GridTacticsGame.ActionType.END_TURN
                        || a.type() == GridTacticsGame.ActionType.PASS);
        endTurnButton.setEnabled(mayEndUnitActivation);
        continueAiButton.setEnabled(!editorMode && !game.isTerminal(state)
                && isAi(state.currentPlayer()) && consecutiveAiActions >= AI_AUTO_ACTION_CAP);
        updatePhysicsInfo();
        if (selected != null) {
            GridTacticsGame.Unit current = state.unit(selected.id());
            selected = current;
        }
        updateSelectedInfo();
    }

    private void updatePhysicsInfo() {
        if (physicsBaseline == null) {
            physicsInfo.setText("<html><b>Physik-Ledger</b><br>Startet mit der Partie.</html>");
            return;
        }
        GridTacticsPhysics.ConservationReport ledger =
                GridTacticsPhysics.measure(physicsBaseline, state);
        physicsInfo.setText(String.format(java.util.Locale.ROOT,
                "<html><b>Erhaltung (dimensionsloses Spielmodell)</b><br>"
                + "Masse: %d = %d lebend + %d Wrack · Rest %.1f<br>"
                + "Energie: %.0f = %.0f HP + %.0f freigesetzt · Rest %.1f</html>",
                ledger.initialMassUnits(), ledger.livingMassUnits(), ledger.destroyedMassUnits(),
                ledger.massResidual(), ledger.initialHealthEnergy(), ledger.storedHealthEnergy(),
                ledger.dissipatedEnergy(), ledger.energyResidual()));
    }

    private void updateSelectedInfo() {
        if (selected == null) {
            selectedInfo.setText("<html><b>Keine Unit ausgewählt</b><br>Wähle eine Unit auf dem Raster.</html>");
            return;
        }
        GridTacticsGame.Unit unit = state.unit(selected.id());
        if (unit == null) return;
        GridTacticsGame.UnitSpec spec = unit.spec();
        GridTacticsGame.ActionUsage used = state.usage(unit.id());
        String economy = spec.actionEconomy() == GridTacticsGame.ActionEconomy.MOVE_AND_ATTACK
                ? "Bewegung + Angriff" : "Eine Aktion";
        String usage = spec.actionEconomy() == GridTacticsGame.ActionEconomy.MOVE_AND_ATTACK
                ? "Bewegt: " + (used.moved() ? "ja" : "nein") + " · Angegriffen: " + (used.attacked() ? "ja" : "nein")
                : "Aktion verbraucht: " + (used.singleActionUsed() ? "ja" : "nein");
        String tacticalPreview = "";
        if (!editorMode && unit.team() == state.currentPlayer()) {
            StringBuilder targets = new StringBuilder();
            for (GridTacticsGame.Action action : game.legalActions(state)) {
                if (action.type() != GridTacticsGame.ActionType.ATTACK || !unit.id().equals(action.unitId())) continue;
                GridTacticsGame.Unit target = state.unit(action.targetUnitId());
                if (target == null) continue;
                if (targets.length() > 0) targets.append(", ");
                boolean knockout = spec.damage() >= target.health();
                targets.append(target.id()).append(" (").append(spec.damage()).append(" Schaden");
                targets.append(knockout ? " · K.O.)" : " · ").append(knockout ? "" : (target.health() - spec.damage()) + " HP danach)");
            }
            if (targets.length() > 0) tacticalPreview = "<br><b>Angriffsvorschau:</b> " + targets;
            else if (spec.attackRange() > 0) tacticalPreview = "<br>Aktuell kein legales Angriffsziel.";
        }
        selectedInfo.setText("<html><b>" + unit.id() + " · Team " + teamName(unit.team()) + "</b><br>"
                + "Leben: " + unit.health() + "/" + spec.maxHealth()
                + " · Schaden: " + spec.damage() + "<br>"
                + "Geschwindigkeit: " + spec.moveRange() + " Felder"
                + " · Reichweite: " + spec.attackRange() + "<br>"
                + "Aktionsprofil: " + economy + "<br>" + usage + tacticalPreview + "</html>");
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
            return new Dimension(state.rules().width() * CELL + 12, state.rules().height() * CELL + 48);
        }

        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            List<GridTacticsGame.Position> validMoves = List.of();
            Set<String> attackableIds = new HashSet<>();
            Set<GridTacticsGame.Position> attackableCells = new HashSet<>();
            if (selected != null && !editorMode) {
                for (GridTacticsGame.Action action : game.legalActions(state)) {
                    if (selected.id().equals(action.unitId()) && action.type() == GridTacticsGame.ActionType.MOVE) {
                        if (validMoves.isEmpty()) validMoves = new java.util.ArrayList<>();
                        validMoves = append(validMoves, action.destination());
                    }
                    if (selected.id().equals(action.unitId()) && action.type() == GridTacticsGame.ActionType.ATTACK) {
                        GridTacticsGame.Unit target = state.unit(action.targetUnitId());
                        if (target != null) {
                            attackableIds.add(target.id());
                            attackableCells.add(target.position());
                        }
                    }
                }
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
                    if (attackableCells.contains(p)) {
                        g.setColor(new Color(225, 35, 45, 115));
                        g.fillRoundRect(px + 3, py + 3, CELL - 8, CELL - 8, 8, 8);
                        g.setColor(new Color(255, 75, 75));
                        g.setStroke(new BasicStroke(3f));
                        g.drawRoundRect(px + 3, py + 3, CELL - 8, CELL - 8, 8, 8);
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
                boolean isAttackable = attackableIds.contains(unit.id());
                g.setColor(unit.spec().displayColorRgb() >= 0
                        ? new Color(unit.spec().displayColorRgb())
                        : (unit.team() == 0 ? new Color(65, 145, 245) : new Color(225, 85, 78)));
                g.fillOval(px + 8, py + 7, CELL - 20, CELL - 20);
                if (isAttackable) {
                    g.setColor(new Color(255, 45, 45));
                    g.setStroke(new BasicStroke(4f));
                    g.drawOval(px + 4, py + 3, CELL - 12, CELL - 12);
                }
                if (isSelected) {
                    g.setColor(new Color(255, 232, 105));
                    g.setStroke(new BasicStroke(3f));
                    g.drawOval(px + 5, py + 4, CELL - 14, CELL - 14);
                }
                g.setColor(Color.WHITE);
                g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
                String glyph = Character.toString(unit.spec().symbol());
                g.drawString(glyph, px + CELL / 2 - 7, py + 31);
                g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 10));
                g.drawString(unit.health() + " HP", px + 5, py + CELL - 7);
                if (isAttackable && selected != null) {
                    g.setColor(new Color(255, 245, 220));
                    g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 11));
                    g.drawString("-" + selected.spec().damage(), px + CELL - 24, py + 16);
                }
            }

            g.setColor(new Color(215, 225, 238));
            g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
            String activeLabel = state.activeUnitId() == null ? "Unit wählen" : "Aktiv: " + state.activeUnitId();
            String actionText = "Team " + teamName(state.currentPlayer()).toUpperCase(java.util.Locale.ROOT)
                    + " am Zug | " + activeLabel + " | Aktion " + state.ply()
                    + " | Grün: Bewegung · Rot: Angriff · Gelb: Auswahl";
            g.drawString(actionText, 10, state.rules().height() * CELL + 30);
            g.dispose();
        }

        private List<GridTacticsGame.Position> append(List<GridTacticsGame.Position> list,
                                                       GridTacticsGame.Position position) {
            if (list.contains(position)) return list;
            java.util.ArrayList<GridTacticsGame.Position> copy = new java.util.ArrayList<>(list);
            copy.add(position);
            return copy;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GridTacticsEditor().setVisible(true));
    }
}
