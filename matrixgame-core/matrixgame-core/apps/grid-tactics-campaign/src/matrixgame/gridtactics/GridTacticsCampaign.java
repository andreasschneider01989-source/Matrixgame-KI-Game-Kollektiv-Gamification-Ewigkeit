package matrixgame.gridtactics;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import java.util.UUID;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.UIManager;

/**
 * Local, self-contained tactical puzzle campaign built on the v0.5 Grid Tactics rules.
 * No telemetry, cloud connection, or automatic upload is performed.
 */
@SuppressWarnings("serial")
public final class GridTacticsCampaign extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final int BOARD_SIZE = 8;
    private static final int AI_DEPTH = 4;
    private static final long AI_TIME_MS = 650L;
    private static final int AI_CHAIN_CAP = 12;

    public enum TacticalGoal {
        KING_CAPTURE,
        MOVE_AND_ATTACK_CAPTURE,
        FORK,
        KING_ESCAPE,
        FOCUS_FIRE_CAPTURE
    }

    public record Placement(int team, int x, int y, GridTacticsGame.UnitSpec spec) {
        public Placement {
            if ((team != 0 && team != 1) || x < 0 || y < 0 || x >= BOARD_SIZE || y >= BOARD_SIZE) {
                throw new IllegalArgumentException("Invalid unit placement.");
            }
            if (spec == null) throw new IllegalArgumentException("Unit specification is required.");
        }
    }

    public record Scenario(String id, String title, String focus, String description,
                           String objective, String hint, int decisionLimitSeconds,
                           boolean lineOfSightRequired, List<Placement> units,
                           List<GridTacticsGame.Position> blocked, TacticalGoal tacticalGoal) {
        public Scenario {
            if (id == null || id.isBlank() || title == null || title.isBlank()) {
                throw new IllegalArgumentException("Scenario id and title are required.");
            }
            if (decisionLimitSeconds < 10) throw new IllegalArgumentException("Decision limit is too short.");
            if (tacticalGoal == null) throw new IllegalArgumentException("Tactical goal is required.");
            units = List.copyOf(units);
            blocked = List.copyOf(blocked);
        }
    }

    private record Attempt(String scenarioId, String title, boolean won, int xp,
                           long totalDecisionMs, long slowestDecisionMs,
                           boolean matchedReference, boolean tacticalObjectiveMet,
                           int blueActionCount, boolean sameActivationMoveAttack,
                           boolean coordinatedFocusFire, int hintsUsed,
                           List<Long> decisionTimes, List<String> actionLog,
                           String aiTrace) {
        private Attempt {
            decisionTimes = List.copyOf(decisionTimes);
            actionLog = List.copyOf(actionLog);
        }
    }

    private static final List<Scenario> SCENARIOS = List.of(
            new Scenario(
                    "GT-001", "Der direkte Schlag", "Angriff erkennen",
                    "Die rote Königs-Unit steht offen. Prüfe zuerst, ob du den entscheidenden Angriff schon jetzt ausführen kannst.",
                    "Gewinne durch Ausschalten des roten Königs.",
                    "Wähle den blauen Bogenschützen und prüfe das rote Königsziel. Ein Zug kann die Partie sofort beenden.",
                    45, false,
                    List.of(
                            new Placement(0, 0, 0, kingSpec()),
                            new Placement(0, 2, 3, new GridTacticsGame.UnitSpec(
                                    "Bogenschütze", 8, 8, 1, 4, false,
                                    GridTacticsGame.ActionEconomy.SINGLE_ACTION, 'A')),
                            new Placement(1, 6, 3, kingSpec())),
                    List.of(), TacticalGoal.KING_CAPTURE),
            new Scenario(
                    "GT-002", "Vorrücken und abschließen", "Zwei-Phasen-Taktik",
                    "Der Sturmspäher kann in derselben Unit-Aktivierung ziehen und angreifen. Entscheidend ist das Zielfeld: Nach dem Zug muss der rote König bereits in Reichweite sein.",
                    "Gewinne und führe Bewegung + Angriff mit derselben Unit ohne roten Zwischenzug aus.",
                    "Von der Startposition aus gibt es viele mögliche Felder. Suche eines, das den Abstand zum roten König auf höchstens ein Feld reduziert.",
                    60, false,
                    List.of(
                            new Placement(0, 0, 0, kingSpec()),
                            new Placement(0, 2, 4, new GridTacticsGame.UnitSpec(
                                    "Sturmspäher", 8, 8, 2, 1, false,
                                    GridTacticsGame.ActionEconomy.MOVE_AND_ATTACK, 'S')),
                            new Placement(1, 5, 4, kingSpec())),
                    List.of(), TacticalGoal.MOVE_AND_ATTACK_CAPTURE),
            new Scenario(
                    "GT-003", "Der freie Schusskorridor", "Wegfindung und Sichtlinie",
                    "Eine Mauer sperrt die direkte Reihe. Finde einen Weg um die Sperre und richte den Linienbrecher so aus, dass anschließend eine freie diagonale oder gerade Schusslinie entsteht.",
                    "Gewinne durch Bewegung + Angriff derselben Unit in einer Aktivierung.",
                    "Bewege dich nicht nur möglichst nah heran. Entscheidend sind zugleich Reichweite und die tatsächliche Sichtlinie nach dem Zug.",
                    75, true,
                    List.of(
                            new Placement(0, 0, 0, kingSpec()),
                            new Placement(0, 2, 4, new GridTacticsGame.UnitSpec(
                                    "Linienbrecher", 8, 8, 2, 2, false,
                                    GridTacticsGame.ActionEconomy.MOVE_AND_ATTACK, 'L')),
                            new Placement(1, 6, 4, kingSpec())),
                    List.of(
                            new GridTacticsGame.Position(3, 4),
                            new GridTacticsGame.Position(4, 4),
                            new GridTacticsGame.Position(5, 4)),
                    TacticalGoal.MOVE_AND_ATTACK_CAPTURE),
            new Scenario(
                    "GT-004", "Die Gabel über den Umweg", "Doppelte Bedrohung",
                    "Der Gabelmeister steht vor einer Sperre. Ein einziges gutes Zielfeld bringt den roten König und seine Wache gleichzeitig in Angriffsreichweite.",
                    "Erzeuge mit einer Bewegung eine Gabel: Mindestens zwei rote Units müssen danach von derselben blauen Unit angreifbar sein.",
                    "Die direkte Reihe ist versperrt. Prüfe auch diagonale Nachbarfelder und zähle danach die tatsächlich legalen Angriffsziele.",
                    65, true,
                    List.of(
                            new Placement(0, 0, 0, kingSpec()),
                            new Placement(0, 1, 4, new GridTacticsGame.UnitSpec(
                                    "Gabelmeister", 10, 3, 2, 2, false,
                                    GridTacticsGame.ActionEconomy.SINGLE_ACTION, 'G')),
                            new Placement(1, 5, 4, kingSpec()),
                            new Placement(1, 4, 4, new GridTacticsGame.UnitSpec(
                                    "Wache", 10, 2, 1, 1, false,
                                    GridTacticsGame.ActionEconomy.SINGLE_ACTION, 'W'))),
                    List.of(new GridTacticsGame.Position(2, 4)),
                    TacticalGoal.FORK),
            new Scenario(
                    "GT-005", "Der sichere Rückzug", "Königssicherheit",
                    "Der blaue König steht bereits in Reichweite eines roten Fernkämpfers. Ein Zug muss die unmittelbare Bedrohung beenden.",
                    "Bewege den blauen König auf ein Feld, von dem aus keine rote Unit ihn aktuell angreifen kann.",
                    "Nicht jedes erreichbare Nachbarfeld ist sicher. Prüfe die Angriffsreichweite und die Sichtlinie aus der neuen Position.",
                    70, false,
                    List.of(
                            new Placement(0, 2, 3, kingSpec()),
                            new Placement(1, 7, 7, kingSpec()),
                            new Placement(1, 6, 3, new GridTacticsGame.UnitSpec(
                                    "Fernkämpfer", 8, 5, 0, 4, false,
                                    GridTacticsGame.ActionEconomy.SINGLE_ACTION, 'F'))),
                    List.of(),
                    TacticalGoal.KING_ESCAPE),
            new Scenario(
                    "GT-006", "Zwei Treffer, ein Ziel", "Koordinierter Angriff",
                    "Der rote König ist von zwei blauen Angreifern erreichbar, aber ein einzelner Treffer reicht nicht. Konzentriere zwei verschiedene Units auf dasselbe Ziel.",
                    "Gewinne, indem zwei unterschiedliche blaue Units denselben roten König nacheinander treffen.",
                    "Ein einzelner Angriff reduziert nur die Lebenspunkte. Plane bereits vor dem ersten Treffer, welche zweite Unit den Angriff abschließt.",
                    80, false,
                    List.of(
                            new Placement(0, 0, 0, kingSpec()),
                            new Placement(0, 5, 3, new GridTacticsGame.UnitSpec(
                                    "Angreifer Alpha", 8, 4, 1, 1, false,
                                    GridTacticsGame.ActionEconomy.SINGLE_ACTION, 'A')),
                            new Placement(0, 5, 5, new GridTacticsGame.UnitSpec(
                                    "Angreifer Beta", 8, 4, 1, 1, false,
                                    GridTacticsGame.ActionEconomy.SINGLE_ACTION, 'B')),
                            new Placement(1, 6, 4, new GridTacticsGame.UnitSpec(
                                    "Belagerter König", 8, 0, 0, 0, true,
                                    GridTacticsGame.ActionEconomy.SINGLE_ACTION, 'K'))),
                    List.of(
                            new GridTacticsGame.Position(5, 4),
                            new GridTacticsGame.Position(6, 3),
                            new GridTacticsGame.Position(6, 5),
                            new GridTacticsGame.Position(7, 3),
                            new GridTacticsGame.Position(7, 4),
                            new GridTacticsGame.Position(7, 5)),
                    TacticalGoal.FOCUS_FIRE_CAPTURE)
    );

    private final GridTacticsGame game = new GridTacticsGame();
    private final JButton[][] cells = new JButton[BOARD_SIZE][BOARD_SIZE];
    private final JPanel boardPanel = new JPanel(new GridLayout(BOARD_SIZE, BOARD_SIZE, 3, 3));
    private final JLabel campaignLabel = new JLabel();
    private final JLabel titleLabel = new JLabel();
    private final JLabel descriptionLabel = new JLabel();
    private final JLabel objectiveLabel = new JLabel();
    private final JLabel clockLabel = new JLabel("Zeitfenster wird vorbereitet …");
    private final JLabel selectedLabel = new JLabel("Keine Unit ausgewählt.");
    private final JLabel scoreLabel = new JLabel();
    private final JLabel highScoreLabel = new JLabel();
    private final JLabel statusLabel = new JLabel("Kampagne wird geladen …");
    private final JLabel traceLabel = new JLabel("<html><b>KI-Protokoll</b><br>Noch kein KI-Zug.</html>");
    private final JButton hintButton = new JButton("Hinweis ansehen");
    private final JButton endTurnButton = new JButton("Aktivierung beenden");
    private final JButton retryAiButton = new JButton("KI-Zug erneut versuchen");
    private final JButton restartButton = new JButton("Level neu starten");
    private final JButton nextButton = new JButton("Nächstes Level");
    private final JButton exportButton = new JButton("Ergebnis als JSON speichern");
    private final JButton copyButton = new JButton("Bericht in Chat kopieren");

    private final Timer decisionTimer = new Timer(100, event -> updateClock());
    private final List<Attempt> attempts = new ArrayList<>();
    private final List<Long> decisionTimes = new ArrayList<>();
    private final List<String> actionLog = new ArrayList<>();
    private final Map<String, Integer> personalBests = new HashMap<>();
    private final String sessionId = UUID.randomUUID().toString();

    private int scenarioIndex;
    private Scenario scenario;
    private GridTacticsGame.State state;
    private String selectedUnitId;
    private GridTacticsGame.Action firstHumanAction;
    private GridTacticsGame.Action referenceAction;
    private GridTacticsSearch.SearchResult referenceResult;
    private String lastAiTrace = "Noch kein KI-Zug.";
    private long decisionStartedAtNanos;
    private long totalDecisionMs;
    private long slowestDecisionMs;
    private int hintsUsed;
    private int sessionXp;
    private int consecutiveAiActions;
    private boolean preparing;
    private boolean aiThinking;
    private boolean aiError;
    private boolean solved;
    private boolean failed;
    private boolean attemptRecorded;
    private boolean tacticalObjectiveMet;
    private int blueActionCount;
    private String pendingMoveAttackUnitId;
    private boolean sameActivationMoveAttack;
    private String firstFocusFireTargetId;
    private String firstFocusFireAttackerId;
    private boolean coordinatedFocusFire;

    public static List<Scenario> scenarios() {
        return SCENARIOS;
    }

    /** Builds a fresh scenario state. Public for deterministic regression checks. */
    public static GridTacticsGame.State createInitialState(Scenario scenario) {
        GridTacticsGame rulesEngine = new GridTacticsGame();
        GridTacticsGame.BoardRules rules = new GridTacticsGame.BoardRules(
                BOARD_SIZE, BOARD_SIZE, GridTacticsGame.DistanceMetric.CHEBYSHEV,
                scenario.lineOfSightRequired());
        GridTacticsGame.State result = rulesEngine.emptyState(rules);
        for (GridTacticsGame.Position block : scenario.blocked()) {
            result = rulesEngine.toggleBlocked(result, block);
        }
        for (Placement placement : scenario.units()) {
            result = rulesEngine.addUnit(result, placement.team(),
                    new GridTacticsGame.Position(placement.x(), placement.y()), placement.spec());
        }
        return rulesEngine.resetRepetitionHistory(result);
    }

    private static GridTacticsGame.UnitSpec kingSpec() {
        return new GridTacticsGame.UnitSpec(
                "König", 8, 2, 1, 1, true,
                GridTacticsGame.ActionEconomy.SINGLE_ACTION, 'K');
    }

    public GridTacticsCampaign() {
        super("Matrixgame · Grid Tactics — Taktik-Kampagne");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(980, 720));
        setSize(1160, 820);
        setLocationRelativeTo(null);
        buildInterface();
        loadPersonalBests();
        loadScenario(0);
    }

    private void buildInterface() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel header = new JPanel(new BorderLayout(8, 8));
        JPanel heading = new JPanel();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        JLabel brand = new JLabel("MATRIXGAME  /  GRID TACTICS");
        brand.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        heading.add(brand);
        heading.add(Box.createVerticalStrut(4));
        campaignLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        heading.add(campaignLabel);
        header.add(heading, BorderLayout.CENTER);
        clockLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, 18));
        clockLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        header.add(clockLabel, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        boardPanel.setPreferredSize(new Dimension(600, 600));
        for (int y = 0; y < BOARD_SIZE; y++) {
            for (int x = 0; x < BOARD_SIZE; x++) {
                final int cellX = x;
                final int cellY = y;
                JButton cell = new JButton();
                cell.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
                cell.setMargin(new Insets(2, 2, 2, 2));
                cell.setFocusPainted(false);
                cell.setOpaque(true);
                cell.addActionListener(event -> onCellClicked(
                        new GridTacticsGame.Position(cellX, cellY)));
                cells[y][x] = cell;
                boardPanel.add(cell);
            }
        }
        root.add(boardPanel, BorderLayout.CENTER);

        JPanel side = new JPanel();
        side.setPreferredSize(new Dimension(300, 600));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        descriptionLabel.setVerticalAlignment(SwingConstants.TOP);
        objectiveLabel.setVerticalAlignment(SwingConstants.TOP);
        selectedLabel.setVerticalAlignment(SwingConstants.TOP);
        scoreLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
        highScoreLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        traceLabel.setVerticalAlignment(SwingConstants.TOP);

        side.add(titleLabel);
        side.add(Box.createVerticalStrut(8));
        side.add(descriptionLabel);
        side.add(Box.createVerticalStrut(10));
        side.add(objectiveLabel);
        side.add(Box.createVerticalStrut(12));
        side.add(selectedLabel);
        side.add(Box.createVerticalStrut(12));
        side.add(scoreLabel);
        side.add(Box.createVerticalStrut(4));
        side.add(highScoreLabel);
        side.add(Box.createVerticalStrut(14));
        side.add(hintButton);
        side.add(Box.createVerticalStrut(6));
        side.add(endTurnButton);
        side.add(Box.createVerticalStrut(6));
        side.add(retryAiButton);
        side.add(Box.createVerticalStrut(6));
        side.add(restartButton);
        side.add(Box.createVerticalStrut(6));
        side.add(nextButton);
        side.add(Box.createVerticalStrut(6));
        side.add(exportButton);
        side.add(Box.createVerticalStrut(6));
        side.add(copyButton);
        side.add(Box.createVerticalStrut(14));
        side.add(traceLabel);

        JScrollPane sideScroll = new JScrollPane(side);
        sideScroll.setBorder(BorderFactory.createEmptyBorder());
        sideScroll.setPreferredSize(new Dimension(315, 600));
        root.add(sideScroll, BorderLayout.EAST);

        statusLabel.setBorder(BorderFactory.createEmptyBorder(8, 2, 2, 2));
        root.add(statusLabel, BorderLayout.SOUTH);
        setContentPane(root);

        hintButton.addActionListener(event -> showHint());
        endTurnButton.addActionListener(event -> endActivation());
        retryAiButton.addActionListener(event -> runAiTurn());
        restartButton.addActionListener(event -> loadScenario(scenarioIndex));
        nextButton.addActionListener(event -> {
            if (solved && scenarioIndex + 1 < SCENARIOS.size()) loadScenario(scenarioIndex + 1);
            else if (solved) {
                statusLabel.setText("Kampagne abgeschlossen! Exportiere deinen Bericht für die Matrixgame-Wertung.");
                refreshAll();
            }
        });
        exportButton.addActionListener(event -> exportReport());
        copyButton.addActionListener(event -> copyReport());
    }

    private void loadScenario(int index) {
        decisionTimer.stop();
        scenarioIndex = Math.max(0, Math.min(index, SCENARIOS.size() - 1));
        scenario = SCENARIOS.get(scenarioIndex);
        state = createInitialState(scenario);
        selectedUnitId = null;
        firstHumanAction = null;
        referenceAction = null;
        referenceResult = null;
        lastAiTrace = "Referenzsuche wird vorbereitet …";
        decisionTimes.clear();
        actionLog.clear();
        totalDecisionMs = 0L;
        slowestDecisionMs = 0L;
        hintsUsed = 0;
        consecutiveAiActions = 0;
        preparing = true;
        aiThinking = false;
        aiError = false;
        solved = false;
        failed = false;
        attemptRecorded = false;
        tacticalObjectiveMet = false;
        blueActionCount = 0;
        pendingMoveAttackUnitId = null;
        sameActivationMoveAttack = false;
        firstFocusFireTargetId = null;
        firstFocusFireAttackerId = null;
        coordinatedFocusFire = false;
        campaignLabel.setText("Level " + (scenarioIndex + 1) + " / " + SCENARIOS.size()
                + "   ·   " + scenario.focus());
        titleLabel.setText("<html><div style='width:270px'>" + escapeHtml(scenario.title()) + "</div></html>");
        descriptionLabel.setText(wrapHtml(scenario.description()));
        objectiveLabel.setText(wrapHtml("<b>Ziel:</b> " + scenario.objective()
                + "<br><br><b>Taktik-Prinzip:</b> " + tacticalGoalDescription()
                + "<br><br><b>Zeitfenster:</b> " + scenario.decisionLimitSeconds()
                + " Sekunden pro Entscheidung. Danach darfst du ohne XP-Abzug weiterspielen."));
        statusLabel.setText("Taktik-Lupe: Die Startstellung wird analysiert …");
        traceLabel.setText("<html><b>KI-Protokoll</b><br>" + escapeHtml(lastAiTrace) + "</html>");
        refreshAll();

        final GridTacticsGame.State initial = state;
        new SwingWorker<GridTacticsSearch.SearchResult, Void>() {
            @Override
            protected GridTacticsSearch.SearchResult doInBackground() {
                return GridTacticsSearch.search(game, initial, 4, 1_500L,
                        GridTacticsSearch.EvaluationProfile.BALANCED);
            }

            @Override
            protected void done() {
                if (state != initial) return;
                preparing = false;
                try {
                    referenceResult = get();
                    referenceAction = referenceResult.action();
                    lastAiTrace = "Referenzzug berechnet: " + describe(referenceAction)
                            + " · Tiefe " + referenceResult.completedDepth();
                } catch (Exception exception) {
                    lastAiTrace = "Referenzsuche nicht verfügbar: " + safeMessage(exception);
                }
                statusLabel.setText("Du spielst Blau. Wähle eine blaue Unit und dann ein Zielfeld oder ein rotes Ziel.");
                beginDecisionClock();
                refreshAll();
            }
        }.execute();
    }

    private static String wrapHtml(String value) {
        return "<html><div style='width:270px'>" + value + "</div></html>";
    }

    private static String escapeHtml(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private void onCellClicked(GridTacticsGame.Position position) {
        if (preparing || aiThinking || solved || failed || state.currentPlayer() != 0) return;
        GridTacticsGame.Unit clicked = state.unitAt(position);

        if (clicked != null && clicked.team() == 0) {
            if (state.activeUnitId() != null && !state.activeUnitId().equals(clicked.id())) {
                statusLabel.setText("Diese Unit ist nicht aktiv. Schließe zuerst die laufende Unit-Aktivierung ab.");
                return;
            }
            selectedUnitId = clicked.id();
            statusLabel.setText("Ausgewählt: " + clicked.spec().archetype() + " · "
                    + clicked.health() + "/" + clicked.spec().maxHealth() + " HP. Wähle nun Ziel oder Feld.");
            refreshAll();
            return;
        }

        if (selectedUnitId == null) {
            statusLabel.setText("Wähle zuerst eine blaue Unit.");
            return;
        }

        GridTacticsGame.Action chosen = null;
        for (GridTacticsGame.Action action : game.legalActions(state)) {
            if (!selectedUnitId.equals(action.unitId())) continue;
            if (clicked == null && action.type() == GridTacticsGame.ActionType.MOVE
                    && position.equals(action.destination())) {
                chosen = action;
                break;
            }
            if (clicked != null && clicked.team() == 1
                    && action.type() == GridTacticsGame.ActionType.ATTACK
                    && clicked.id().equals(action.targetUnitId())) {
                chosen = action;
                break;
            }
        }
        if (chosen == null) {
            statusLabel.setText(clicked == null
                    ? "Dieses Feld ist für die ausgewählte Unit kein legaler Zug."
                    : "Dieses rote Ziel ist von der ausgewählten Unit aus nicht legal angreifbar.");
            return;
        }
        applyHumanAction(chosen);
    }

    private void applyHumanAction(GridTacticsGame.Action action) {
        long elapsed = stopDecisionClock();
        decisionTimes.add(elapsed);
        totalDecisionMs += elapsed;
        slowestDecisionMs = Math.max(slowestDecisionMs, elapsed);
        if (firstHumanAction == null) firstHumanAction = action;
        actionLog.add("BLAU: " + describe(action) + " (" + elapsed + " ms)");

        try {
            state = game.apply(state, action);
            updateTacticalCounters(action);
        } catch (IllegalArgumentException exception) {
            statusLabel.setText("Zug wurde nicht übernommen: " + safeMessage(exception));
            beginDecisionClock();
            refreshAll();
            return;
        }

        selectedUnitId = state.activeUnitId();
        if (nonTerminalObjectiveSatisfied(action)) {
            finishTacticalObjective();
        } else if (game.isTerminal(state)) {
            finishTerminal();
        } else if (state.currentPlayer() == 1) {
            selectedUnitId = null;
            consecutiveAiActions = 0;
            statusLabel.setText("Blau hat gezogen. Rot berechnet seine Antwort …");
            refreshAll();
            runAiTurn();
        } else {
            statusLabel.setText("Gute Fortsetzung: Die Unit ist noch aktiv. Prüfe die zweite Aktion.");
            beginDecisionClock();
        }
        refreshAll();
    }

    private void endActivation() {
        if (preparing || aiThinking || solved || failed || state.currentPlayer() != 0) return;
        for (GridTacticsGame.Action action : game.legalActions(state)) {
            if (action.type() == GridTacticsGame.ActionType.END_TURN) {
                applyHumanAction(action);
                return;
            }
        }
        statusLabel.setText("Aktuell gibt es keine offene Teilaktivierung, die beendet werden könnte.");
    }

    private void runAiTurn() {
        if (preparing || aiThinking || solved || failed || state.currentPlayer() != 1) return;
        decisionTimer.stop();
        aiThinking = true;
        aiError = false;
        statusLabel.setText("Rot sucht einen Zug …");
        refreshAll();
        final GridTacticsGame.State searchState = state;

        new SwingWorker<GridTacticsSearch.SearchResult, Void>() {
            @Override
            protected GridTacticsSearch.SearchResult doInBackground() {
                return GridTacticsSearch.search(game, searchState, AI_DEPTH, AI_TIME_MS,
                        GridTacticsSearch.EvaluationProfile.BALANCED);
            }

            @Override
            protected void done() {
                aiThinking = false;
                if (state != searchState) {
                    refreshAll();
                    return;
                }
                try {
                    GridTacticsSearch.SearchResult result = get();
                    if (result.action() == null) throw new IllegalStateException("Die Suche lieferte keinen Zug.");
                    state = game.apply(state, result.action());
                    consecutiveAiActions++;
                    actionLog.add("ROT: " + describe(result.action()));
                    lastAiTrace = String.format(java.util.Locale.ROOT,
                            "%s · Tiefe %d/%d · %.1f ms · %d Knoten · %s",
                            result.profile(), result.completedDepth(), AI_DEPTH,
                            result.elapsedNanos() / 1_000_000.0, result.nodesVisited(),
                            result.stopReason(AI_DEPTH));
                    traceLabel.setText(wrapHtml("<b>KI-Protokoll</b><br>" + escapeHtml(lastAiTrace)));
                    if (game.isTerminal(state)) {
                        finishTerminal();
                    } else if (state.currentPlayer() == 1 && consecutiveAiActions < AI_CHAIN_CAP) {
                        runAiTurn();
                    } else if (state.currentPlayer() == 1) {
                        aiError = true;
                        statusLabel.setText("KI-Abschnitt vorsorglich pausiert. Mit „KI-Zug erneut versuchen“ fortsetzen.");
                    } else {
                        selectedUnitId = null;
                        statusLabel.setText("Rot hat geantwortet. Du bist wieder am Zug.");
                        beginDecisionClock();
                    }
                } catch (Exception exception) {
                    aiError = true;
                    statusLabel.setText("KI-Zug wurde unterbrochen: " + safeMessage(exception)
                            + " · Du kannst die Berechnung erneut starten.");
                }
                refreshAll();
            }
        }.execute();
    }

    private void finishTerminal() {
        decisionTimer.stop();
        int winner = game.winner(state);
        if (winner == 0) {
            solved = true;
            int xp = calculateXp();
            sessionXp += xp;
            recordAttempt(true, xp);
            statusLabel.setText("Level gelöst! +" + xp + " XP"
                    + (tacticalObjectiveMet ? " · Taktikziel erfüllt." : " · Basis-Sieg, Taktikbonus offen."));
        } else if (winner == 1) {
            failed = true;
            recordAttempt(false, 0);
            statusLabel.setText("Rot hat gewonnen. Kein XP-Abzug – starte das Level neu und probiere eine andere Linie.");
        } else {
            failed = true;
            recordAttempt(false, 0);
            statusLabel.setText("Die Partie endete remis. Kein XP-Abzug – du kannst die Stellung erneut versuchen.");
        }
        refreshAll();
    }

    private String tacticalGoalDescription() {
        return switch (scenario.tacticalGoal()) {
            case KING_CAPTURE -> "Den roten König mit einem legalen Angriff ausschalten.";
            case MOVE_AND_ATTACK_CAPTURE -> "Nach dem Bewegen muss dieselbe Unit noch in derselben Aktivierung angreifen.";
            case FORK -> "Eine blaue Unit bedroht nach einer Bewegung mindestens zwei rote Units.";
            case KING_ESCAPE -> "Der blaue König muss nach seinem Zug außerhalb aller roten Angriffe stehen.";
            case FOCUS_FIRE_CAPTURE -> "Zwei verschiedene blaue Units treffen denselben roten König.";
        };
    }

    private void updateTacticalCounters(GridTacticsGame.Action action) {
        blueActionCount++;
        if (action.type() == GridTacticsGame.ActionType.MOVE) {
            pendingMoveAttackUnitId = state.currentPlayer() == 0
                    && action.unitId().equals(state.activeUnitId()) ? action.unitId() : null;
        } else if (action.type() == GridTacticsGame.ActionType.ATTACK) {
            if (pendingMoveAttackUnitId != null
                    && pendingMoveAttackUnitId.equals(action.unitId())) {
                sameActivationMoveAttack = true;
            }
            pendingMoveAttackUnitId = null;

            if (firstFocusFireTargetId == null) {
                firstFocusFireTargetId = action.targetUnitId();
                firstFocusFireAttackerId = action.unitId();
            } else if (firstFocusFireTargetId.equals(action.targetUnitId())
                    && !firstFocusFireAttackerId.equals(action.unitId())) {
                coordinatedFocusFire = true;
            } else if (!firstFocusFireTargetId.equals(action.targetUnitId())) {
                firstFocusFireTargetId = action.targetUnitId();
                firstFocusFireAttackerId = action.unitId();
            }
        } else {
            pendingMoveAttackUnitId = null;
        }
    }

    private boolean nonTerminalObjectiveSatisfied(GridTacticsGame.Action action) {
        if (game.isTerminal(state)) return false;
        return switch (scenario.tacticalGoal()) {
            case FORK -> action.type() == GridTacticsGame.ActionType.MOVE
                    && hasFork(game, state, action.unitId());
            case KING_ESCAPE -> {
                GridTacticsGame.Unit moved = action.type() == GridTacticsGame.ActionType.MOVE
                        ? state.unit(action.unitId()) : null;
                yield moved != null && moved.team() == 0 && moved.spec().king()
                        && kingIsSafe(game, state, 0);
            }
            default -> false;
        };
    }

    public static boolean hasFork(GridTacticsGame engine, GridTacticsGame.State position, String attackerId) {
        GridTacticsGame.Unit attacker = position.unit(attackerId);
        if (attacker == null || attacker.team() != 0) return false;
        int threatened = 0;
        for (GridTacticsGame.Unit target : position.units()) {
            if (target.team() == 1 && engine.canAttack(position, attacker, target)) {
                threatened++;
            }
        }
        return threatened >= 2;
    }

    public static boolean kingIsSafe(GridTacticsGame engine, GridTacticsGame.State position, int team) {
        GridTacticsGame.Unit king = position.units().stream()
                .filter(unit -> unit.team() == team && unit.spec().king())
                .findFirst().orElse(null);
        if (king == null) return false;
        for (GridTacticsGame.Unit enemy : position.units()) {
            if (enemy.team() != team && engine.canAttack(position, enemy, king)) return false;
        }
        return true;
    }

    private boolean tacticalObjectiveSatisfied() {
        if (scenario.tacticalGoal() == TacticalGoal.FORK || scenario.tacticalGoal() == TacticalGoal.KING_ESCAPE) {
            return tacticalObjectiveMet;
        }
        if (!game.isTerminal(state) || game.winner(state) != 0) return false;
        return switch (scenario.tacticalGoal()) {
            case KING_CAPTURE -> true;
            case MOVE_AND_ATTACK_CAPTURE -> sameActivationMoveAttack;
            case FOCUS_FIRE_CAPTURE -> coordinatedFocusFire;
            case FORK, KING_ESCAPE -> tacticalObjectiveMet;
        };
    }

    private void finishTacticalObjective() {
        decisionTimer.stop();
        tacticalObjectiveMet = true;
        solved = true;
        int xp = calculateXp();
        sessionXp += xp;
        recordAttempt(true, xp);
        statusLabel.setText("Taktikziel erfüllt! +" + xp + " XP · Keine Strafpunkte für Umwege oder Hinweise.");
        refreshAll();
    }

    private int calculateXp() {
        boolean objectiveMet = tacticalObjectiveSatisfied();
        long limitMs = scenario.decisionLimitSeconds() * 1_000L;
        int timeBonus = (int) Math.min(15L, Math.max(0L, (limitMs - slowestDecisionMs) / 3_000L));
        return 100 + (objectiveMet ? 20 : 0) + timeBonus;
    }

    private int bestOfLevelXp() {
        return personalBests.values().stream().mapToInt(Integer::intValue).sum();
    }

    private void recordAttempt(boolean won, int xp) {
        if (attemptRecorded) return;
        attemptRecorded = true;
        boolean matched = referenceAction != null && firstHumanAction != null
                && game.actionKey(referenceAction).equals(game.actionKey(firstHumanAction));
        tacticalObjectiveMet = won && tacticalObjectiveSatisfied();
        Attempt attempt = new Attempt(scenario.id(), scenario.title(), won, xp,
                totalDecisionMs, slowestDecisionMs, matched, tacticalObjectiveMet,
                blueActionCount, sameActivationMoveAttack, coordinatedFocusFire, hintsUsed,
                decisionTimes, actionLog, lastAiTrace);
        attempts.add(attempt);
        if (won) {
            personalBests.merge(scenario.id(), xp, Math::max);
            appendScore(attempt);
        }
    }

    private void appendScore(Attempt attempt) {
        Path directory = scoreDirectory();
        Path file = directory.resolve("scores.csv");
        try {
            Files.createDirectories(directory);
            if (!Files.exists(file)) {
                Files.writeString(file,
                        "timestamp,scenario_id,won,xp,total_decision_ms,slowest_decision_ms,hints,reference_match,tactical_objective_met,blue_actions,same_activation_move_attack,coordinated_focus_fire\n",
                        StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW);
            }
            String row = Instant.now() + "," + attempt.scenarioId() + ",true," + attempt.xp()
                    + "," + attempt.totalDecisionMs() + "," + attempt.slowestDecisionMs()
                    + "," + attempt.hintsUsed() + "," + attempt.matchedReference()
                    + "," + attempt.tacticalObjectiveMet() + "," + attempt.blueActionCount()
                    + "," + attempt.sameActivationMoveAttack() + "," + attempt.coordinatedFocusFire() + "\n";
            Files.writeString(file, row, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException exception) {
            statusLabel.setText("Level gelöst, aber der lokale Highscore konnte nicht gespeichert werden: "
                    + safeMessage(exception));
        }
    }

    private Path scoreDirectory() {
        return Path.of(System.getProperty("user.home"), ".matrixgame", "grid-tactics-campaign-v0.2");
    }

    private void loadPersonalBests() {
        Path file = scoreDirectory().resolve("scores.csv");
        if (!Files.exists(file)) return;
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                String[] columns = line.split(",", -1);
                if (columns.length >= 4 && !columns[1].equals("scenario_id")) {
                    try {
                        personalBests.merge(columns[1], Integer.parseInt(columns[3]), Math::max);
                    } catch (NumberFormatException ignored) {
                        // Ignore a malformed row; the rest of the local score file remains usable.
                    }
                }
            }
        } catch (IOException ignored) {
            // A missing or unreadable local score file must never prevent the campaign from starting.
        }
    }

    private void showHint() {
        if (preparing || aiThinking || solved || failed || state.currentPlayer() != 0) return;
        hintsUsed++;
        statusLabel.setText("Hinweis: " + scenario.hint());
    }

    private void beginDecisionClock() {
        if (solved || failed || preparing || aiThinking || state.currentPlayer() != 0) return;
        decisionStartedAtNanos = System.nanoTime();
        decisionTimer.start();
        updateClock();
    }

    private long stopDecisionClock() {
        if (!decisionTimer.isRunning()) return 0L;
        decisionTimer.stop();
        long elapsed = Math.max(0L, (System.nanoTime() - decisionStartedAtNanos) / 1_000_000L);
        updateClock();
        return elapsed;
    }

    private void updateClock() {
        if (!decisionTimer.isRunning()) return;
        long elapsedMs = Math.max(0L, (System.nanoTime() - decisionStartedAtNanos) / 1_000_000L);
        long limitMs = scenario.decisionLimitSeconds() * 1_000L;
        long remainingMs = limitMs - elapsedMs;
        if (remainingMs >= 0L) {
            clockLabel.setText(String.format(java.util.Locale.ROOT, "ENTSCHEIDUNG  %02d.%1d s",
                    remainingMs / 1_000L, (remainingMs % 1_000L) / 100L));
        } else {
            clockLabel.setText(String.format(java.util.Locale.ROOT, "ZEITFENSTER +%.1f s",
                    -remainingMs / 1_000.0));
        }
    }

    private void refreshAll() {
        refreshBoard();
        scoreLabel.setText("Session: " + sessionXp + " XP · Best-of-Level: " + bestOfLevelXp() + " XP");
        highScoreLabel.setText("Persönlicher Level-Bestwert: "
                + personalBests.getOrDefault(scenario.id(), 0) + " XP");
        selectedLabel.setText(selectedDescription());
        hintButton.setEnabled(!preparing && !aiThinking && !solved && !failed && state.currentPlayer() == 0);
        endTurnButton.setEnabled(!preparing && !aiThinking && !solved && !failed
                && state.currentPlayer() == 0
                && game.legalActions(state).stream().anyMatch(a -> a.type() == GridTacticsGame.ActionType.END_TURN));
        retryAiButton.setEnabled(aiError && !aiThinking);
        retryAiButton.setVisible(aiError);
        restartButton.setEnabled(!preparing && !aiThinking);
        nextButton.setEnabled(solved);
        for (int y = 0; y < BOARD_SIZE; y++) {
            for (int x = 0; x < BOARD_SIZE; x++) {
                cells[y][x].setEnabled(!preparing && !aiThinking && !solved && !failed && state.currentPlayer() == 0);
            }
        }
        traceLabel.setToolTipText(lastAiTrace);
        revalidate();
        repaint();
    }

    private String selectedDescription() {
        if (selectedUnitId == null) {
            if (state.activeUnitId() != null) return "Aktive Unit: " + state.activeUnitId()
                    + " · Wähle die erlaubte Folgeaktion.";
            return "Keine Unit ausgewählt. Klicke eine blaue Unit.";
        }
        GridTacticsGame.Unit unit = state.unit(selectedUnitId);
        if (unit == null) return "Unit nicht mehr vorhanden.";
        return "<html><b>" + escapeHtml(unit.spec().archetype()) + "</b><br>"
                + unit.health() + "/" + unit.spec().maxHealth() + " HP · Schaden "
                + unit.spec().damage() + " · Bewegung " + unit.spec().moveRange()
                + " · Reichweite " + unit.spec().attackRange() + "</html>";
    }

    private void refreshBoard() {
        Set<GridTacticsGame.Position> moveTargets = new HashSet<>();
        Set<String> attackTargets = new HashSet<>();
        if (selectedUnitId != null && state.currentPlayer() == 0 && !game.isTerminal(state)) {
            for (GridTacticsGame.Action action : game.legalActions(state)) {
                if (!selectedUnitId.equals(action.unitId())) continue;
                if (action.type() == GridTacticsGame.ActionType.MOVE) moveTargets.add(action.destination());
                if (action.type() == GridTacticsGame.ActionType.ATTACK) attackTargets.add(action.targetUnitId());
            }
        }

        for (int y = 0; y < BOARD_SIZE; y++) {
            for (int x = 0; x < BOARD_SIZE; x++) {
                GridTacticsGame.Position position = new GridTacticsGame.Position(x, y);
                JButton button = cells[y][x];
                GridTacticsGame.Unit unit = state.unitAt(position);
                button.setBorder(BorderFactory.createLineBorder(new Color(175, 181, 190), 1));
                button.setForeground(Color.BLACK);
                if (state.blocked().contains(position)) {
                    button.setText("■");
                    button.setBackground(new Color(90, 96, 104));
                    button.setForeground(Color.WHITE);
                } else if (unit != null) {
                    String label = "<html><center><b>" + unit.spec().symbol() + "</b><br>"
                            + unit.health() + "/" + unit.spec().maxHealth() + "</center></html>";
                    button.setText(label);
                    int rgb = unit.spec().displayColorRgb();
                    if (rgb >= 0) {
                        button.setBackground(new Color(rgb));
                    } else {
                        button.setBackground(unit.team() == 0
                                ? new Color(65, 116, 185) : new Color(181, 76, 76));
                    }
                    button.setForeground(Color.WHITE);
                    if (unit.team() == 0 && selectedUnitId != null && unit.id().equals(selectedUnitId)) {
                        button.setBorder(BorderFactory.createLineBorder(new Color(246, 190, 62), 4));
                    } else if (attackTargets.contains(unit.id())) {
                        button.setBorder(BorderFactory.createLineBorder(new Color(246, 190, 62), 3));
                    }
                } else {
                    button.setText("");
                    button.setBackground(new Color(232, 236, 242));
                    if (moveTargets.contains(position)) {
                        button.setBackground(new Color(189, 226, 190));
                        button.setBorder(BorderFactory.createLineBorder(new Color(60, 135, 80), 2));
                    }
                }
                button.setToolTipText("Feld " + x + "," + y);
            }
        }
    }

    private void exportReport() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Matrixgame-Taktikbericht speichern");
        chooser.setSelectedFile(new java.io.File("Matrixgame-Tactics-Result.json"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            Files.writeString(chooser.getSelectedFile().toPath(), reportJson(), StandardCharsets.UTF_8);
            statusLabel.setText("Ergebnisbericht gespeichert: " + chooser.getSelectedFile().getName());
        } catch (IOException exception) {
            JOptionPane.showMessageDialog(this, "Bericht konnte nicht gespeichert werden:\n"
                    + safeMessage(exception), "Exportfehler", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void copyReport() {
        StringSelection selection = new StringSelection(reportJson());
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, selection);
        statusLabel.setText("Bericht in die Zwischenablage kopiert. Du kannst ihn hier im Chat einfügen.");
    }

    private String reportJson() {
        StringBuilder json = new StringBuilder();
        json.append("{\n");
        json.append("  \"format\": \"Matrixgame Grid Tactics Campaign Result v0.2\",\n");
        json.append("  \"sessionId\": \"").append(sessionId).append("\",\n");
        json.append("  \"createdAt\": \"").append(Instant.now()).append("\",\n");
        json.append("  \"sessionXp\": ").append(sessionXp).append(",\n");
        json.append("  \"bestOfLevelXp\": ").append(bestOfLevelXp()).append(",\n");
        json.append("  \"currentLevel\": \"").append(jsonEscape(scenario.id())).append("\",\n");
        json.append("  \"currentTacticalGoal\": \"").append(scenario.tacticalGoal()).append("\",\n");
        json.append("  \"attempts\": [\n");
        for (int i = 0; i < attempts.size(); i++) {
            Attempt a = attempts.get(i);
            json.append("    {\n");
            json.append("      \"scenarioId\": \"").append(jsonEscape(a.scenarioId())).append("\",\n");
            json.append("      \"title\": \"").append(jsonEscape(a.title())).append("\",\n");
            json.append("      \"won\": ").append(a.won()).append(",\n");
            json.append("      \"xp\": ").append(a.xp()).append(",\n");
            json.append("      \"totalDecisionMs\": ").append(a.totalDecisionMs()).append(",\n");
            json.append("      \"slowestDecisionMs\": ").append(a.slowestDecisionMs()).append(",\n");
            json.append("      \"referenceOpeningActionMatch\": ").append(a.matchedReference()).append(",\n");
            json.append("      \"tacticalObjectiveMet\": ").append(a.tacticalObjectiveMet()).append(",\n");
            json.append("      \"blueActionCount\": ").append(a.blueActionCount()).append(",\n");
            json.append("      \"sameActivationMoveAttack\": ").append(a.sameActivationMoveAttack()).append(",\n");
            json.append("      \"coordinatedFocusFire\": ").append(a.coordinatedFocusFire()).append(",\n");
            json.append("      \"hintsUsed\": ").append(a.hintsUsed()).append(",\n");
            json.append("      \"decisionTimesMs\": ").append(numberArray(a.decisionTimes())).append(",\n");
            json.append("      \"actionLog\": ").append(stringArray(a.actionLog())).append(",\n");
            json.append("      \"aiTrace\": \"").append(jsonEscape(a.aiTrace())).append("\"\n");
            json.append("    }");
            if (i + 1 < attempts.size()) json.append(',');
            json.append('\n');
        }
        json.append("  ]\n");
        json.append("}\n");
        return json.toString();
    }

    private static String numberArray(List<Long> values) {
        StringBuilder result = new StringBuilder("[");
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) result.append(',');
            result.append(values.get(i));
        }
        return result.append(']').toString();
    }

    private static String stringArray(List<String> values) {
        StringBuilder result = new StringBuilder("[");
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) result.append(',');
            result.append('"').append(jsonEscape(values.get(i))).append('"');
        }
        return result.append(']').toString();
    }

    private static String jsonEscape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t");
    }

    private static String describe(GridTacticsGame.Action action) {
        if (action == null) return "kein Zug";
        return switch (action.type()) {
            case MOVE -> "Move " + action.unitId() + " → " + action.destination();
            case ATTACK -> "Attack " + action.unitId() + " → " + action.targetUnitId();
            case END_TURN -> "Aktivierung beenden";
            case PASS -> "Pass";
        };
    }

    private static String safeMessage(Exception exception) {
        Throwable cause = exception.getCause() == null ? exception : exception.getCause();
        String message = cause.getMessage();
        return message == null || message.isBlank() ? cause.getClass().getSimpleName() : message;
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // The default Swing look and feel is sufficient.
        }
        javax.swing.SwingUtilities.invokeLater(() -> new GridTacticsCampaign().setVisible(true));
    }
}
