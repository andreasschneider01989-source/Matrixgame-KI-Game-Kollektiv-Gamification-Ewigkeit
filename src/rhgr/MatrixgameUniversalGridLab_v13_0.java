package rhgr;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Matrixgame Universal Grid Lab v0.13.0 – keyboard camera controls over the v0.8.5 engine.
 *
 * Core contract:
 *   - Every entity is a GameObject stored in one World object list.
 *   - Every GameObject shares one fixed 49-option vocabulary per tick:
 *       WAIT + 4 MOVE options + 8 typed interactions in each direction.
 *   - Each controller chooses one legal option; the resolver validates it centrally.
 *   - Direction always means one adjacent grid cell: UP, DOWN, LEFT, RIGHT.
 *   - All strategies read the same immutable tick snapshot.
 *   - Actions are validated and resolved centrally by World.
 *   - Interactions are pluggable rules, not hard-coded into the renderer.
 *
 * Controls:
 *   Every GameObject has the same universal action vocabulary per tick:
 *       WAIT + MOVE(4 directions) + 11 typed interactions in each direction.
 *   Arrow keys / WASD : execute the selected mode in that direction
 *   Q / E             : cycle action modes; Y selects BUILD; C selects BUILD_DEPOT
 *   Left click        : select a GameObject (editor mode)
 *   Right drag        : pan camera
 *   Mouse wheel       : cursor-centred zoom
 *   Ctrl + arrows     : pan camera by three world cells
 *   Ctrl + = / -      : zoom in / out
 *   Ctrl + 0          : reset camera to fit world
 *   Space             : WAIT / advance one tick
 *   H                 : spawn intelligent hunter
 *   N                 : spawn random-moving enemy
 *   I                 : toggle enemy decision algorithm (adaptive softmax / random legal)
 *   T                 : toggle evolutionary auto-run
 *   V                 : switch Evolution / Boulder Dash scenario
 *   F                 : spawn 10 food resources
 *   G / B             : faster / slower evolution clock
 *   R                 : reset scenario
 *   P                 : pause
 *
 * Default interactive world: 120x80 cells (4x the previous 60x40 area).
 * Camera zoom: 0.15x to 300x; press 0 to fit the complete world.
 * Java 17+; no external libraries.
 */
public final class MatrixgameUniversalGridLab_v13_0 extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final long SEED = 20261116L;
    private static final int DEFAULT_WORLD_WIDTH = 320;
    private static final int DEFAULT_WORLD_HEIGHT = 200;
    private static final int TEAM_COUNT = 6;
    private static final int START_UNITS_PER_TEAM = 4;
    private static final int INFINITY_CHUNK_SIZE = 64;
    private static final int MAX_WORLD_COORDINATE = 1_000_000_000;
    private static final int MAX_CHUNKS_PER_VIEW = 81;
    private static final String[] HABITAT_SPECIES_NAMES = {
            "Wiesenblume", "Farn", "Beerenstrauch", "Apfelbaum", "Kaktus", "Moos"
    };
    private static final String[] HABITAT_SPECIES_GLYPHS = {"✿", "♧", "❧", "♠", "♨", "∿"};
    private static final Color[] HABITAT_SPECIES_COLORS = {
            new Color(120, 196, 84), new Color(77, 165, 111),
            new Color(87, 145, 73), new Color(65, 152, 85),
            new Color(143, 177, 91), new Color(128, 164, 103)
    };
    private static final int[] HABITAT_GERMINATION_TICKS = {3, 4, 4, 5, 6, 2};
    private static final int[] HABITAT_MATURITY_TICKS = {8, 10, 8, 12, 16, 6};
    private static final int[] HABITAT_FRUIT_INTERVALS = {5, 6, 3, 4, 8, 7};
    private static final double[] HABITAT_FRUIT_VALUES = {2.5, 2.0, 4.0, 5.0, 3.0, 1.5};
    private static final String[] BIOME_NAMES = {"Wiese", "Wald", "Feuchtgebiet", "Hochland", "Trockensteppe"};
    private static final int SEASON_LENGTH_TICKS = 120;
    private static final int CLIMATE_UPDATE_INTERVAL = 4;
    private static final String[] SEASON_NAMES = {"Frühling", "Sommer", "Herbst", "Winter"};
    private static final double[] SEASON_RAIN = {1.18, 0.58, 0.92, 0.42};
    private static final double[] SEASON_GROWTH = {1.00, 0.94, 0.72, 0.38};
    private static final double[] BIOME_MOISTURE = {0.56, 0.70, 0.88, 0.40, 0.24};
    private static final double[] SPECIES_MOISTURE_NEED = {0.30, 0.34, 0.32, 0.35, 0.19, 0.28};
    private static final String[] TEAM_NAMES = {"AZUR", "KORALLE", "JADE", "VIOLETT", "AMBER", "CYAN"};
    private static final Color[] TEAM_PALETTE = {
            new Color(70, 165, 245), new Color(238, 94, 102),
            new Color(86, 202, 135), new Color(190, 125, 235),
            new Color(245, 190, 65), new Color(65, 210, 205)
    };
    private static final int MAX_EVOLUTION_POPULATION = 360;
    private static final int MAX_FOOD = 1600;
    private static final double BUILDING_SPLIT_THRESHOLD = 24.0;
    private static final double LEVEL2_PRODUCTION_COST = 12.0;
    private static final double BUILDING_STORAGE_CAPACITY = 48.0;
    /** Evolution cells build with energy; conventional units use carried gems. */
    private static final double CREATURE_BUILD_ENERGY_COST = 6.0;
    private static final double CREATURE_BUILD_EXTRA_RESERVE = 7.0;
    private static final double CREATURE_REPRODUCTION_RESERVE_MULTIPLIER = 1.60;
    private static final double CREATURE_OFFSPRING_TRANSFER_FRACTION = 0.55;
    private static final int TEAM_BUILDING_PROTECTION_RADIUS = 14;
    private static final double STANDARD_BUILD_GEM_COST = 2.0;

    private static String teamName(int team) {
        return team >= 0 && team < TEAM_NAMES.length ? TEAM_NAMES[team] : "UNASSIGNED";
    }
    private static Color teamColor(int team) {
        return team >= 0 && team < TEAM_PALETTE.length ? TEAM_PALETTE[team] : Color.GRAY;
    }
    private static String ecologyRoleName(double roleCode) {
        return switch ((int) Math.round(roleCode)) {
            case 0 -> "GATHERER"; case 1 -> "HERBIVORE"; case 2 -> "OMNIVORE";
            case 3 -> "CARNIVORE"; case 4 -> "SCOUT"; default -> "ADAPTING";
        };
    }
    private static String relationName(double relation) {
        if (relation >= 0.45) return "ALLY";
        if (relation <= -0.35) return "RIVAL";
        return "NEUTRAL";
    }

    private final transient GameWorld world = GameWorld.createEvolutionScenario(SEED, DEFAULT_WORLD_WIDTH, DEFAULT_WORLD_HEIGHT);
    private final WorldCanvas canvas = new WorldCanvas(world);
    private final JLabel statusLabel = new JLabel();
    private final JLabel stateLabel = new JLabel();
    private final JLabel selectionLabel = new JLabel();
    private final JLabel genomeSummaryLabel = new JLabel();
    private final JLabel actionLabel = new JLabel("Modus: MOVE | Aktionsraum: 49");
    private final JToggleButton playerModeButton = new JToggleButton("Ausgewählte Unit: KI");
    private final JSlider speedSlider = new JSlider(100, 2000, 500);
    private final JLabel speedLabel = new JLabel("500 ms | 2,0 Ticks/s");
    private JButton enemyAlgorithmButton;
    private JButton evolutionAutoButton;
    private JButton mutationPressureButton;
    private boolean randomEnemyAlgorithm;
    private ActionMode actionMode = ActionMode.MOVE;
    private boolean playerMode;
    private boolean paused;
    private boolean evolutionAuto = true;
    private static final int DEFAULT_TICK_DELAY_MS = 500;
    private final javax.swing.Timer evolutionTimer;
    private String selectedObjectId = "cell-0001";
    private enum HabitatBrush { SELECT, WATER, SEED, PLANT, TREE, CRYSTAL }
    private HabitatBrush habitatBrush = HabitatBrush.SELECT;
    private final JLabel habitatQuestLabel = new JLabel();
    private JToggleButton blueLineageChallengeButton;

    public MatrixgameUniversalGridLab_v13_0() {
        super("Matrixgame – Universal Grid Lab v0.13.3 | Evolution Quest v6 – Infinity Canvas");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(4, 4));

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 9, 1, 9));
        stateLabel.setBorder(BorderFactory.createEmptyBorder(1, 9, 1, 9));
        selectionLabel.setBorder(BorderFactory.createEmptyBorder(1, 9, 5, 9));
        header.add(statusLabel);
        header.add(stateLabel);
        header.add(selectionLabel);
        genomeSummaryLabel.setBorder(BorderFactory.createEmptyBorder(1, 9, 5, 9));
        header.add(genomeSummaryLabel);
        habitatQuestLabel.setBorder(BorderFactory.createEmptyBorder(1, 9, 5, 9));
        header.add(habitatQuestLabel);
        add(header, BorderLayout.NORTH);

        add(canvas, BorderLayout.CENTER);
        add(buildControls(), BorderLayout.SOUTH);

        installKeyBindings();
        refresh();
        setSize(1220, 820);
        setMinimumSize(new Dimension(850, 600));
        setLocationRelativeTo(null);
        selectedObjectId = world.firstControllableObjectId();
        if (world.evolutionMode) {
            genomeSummaryLabel.setText(world.genomePopulationSummary() + String.format(Locale.ROOT,
                    " | Mutationsdruck %.1fx | %s", world.mutationPressure, world.blueLineageObjective()));
        } else {
            genomeSummaryLabel.setText("INPUT → OPERATION → OUTPUT | Vererbbare Sensor- und Entscheidungsparameter im Evolutionsmodus");
        }
        playerModeButton.setEnabled(true);
        canvas.resetCamera();
        // Begin with a readable close-up of team one instead of tiny units in a distant full-world view.
        canvas.focusOnTeam(0);
        refresh();
        evolutionTimer = new javax.swing.Timer(DEFAULT_TICK_DELAY_MS, e -> {
            if (evolutionAuto && !paused && world.evolutionMode && !world.gameOver) {
                world.tick();
                canvas.updateCameraFollow();
                refresh();
            }
        });
        evolutionTimer.start();
        canvas.requestFocusInWindow();
    }

    private JPanel buildControls() {
        JPanel controls = new JPanel(new GridLayout(7, 1, 0, 3));
        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 3));
        JPanel playRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 3));
        JPanel adminRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 3));
        JPanel evolutionRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 3));
        JPanel habitatRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 3));
        JPanel cameraRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 3));
        JPanel learningRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 3));

        JButton previousAction = new JButton("Aktion ← (Q)");
        previousAction.addActionListener(e -> changeActionMode(-1));
        JButton nextAction = new JButton("Aktion → (E)");
        nextAction.addActionListener(e -> changeActionMode(1));
        playerModeButton.addActionListener(e -> {
            GameObject selected = world.getObject(selectedObjectId);
            if (selected == null || !isControllable(selected)) return;
            playerMode = playerModeButton.isSelected();
            world.setHumanControlled(selected.id, playerMode);
            world.message = playerMode
                    ? selected.name + " wird ausschließlich von dir gesteuert."
                    : selected.name + " wird wieder von der KI gesteuert.";
            refresh();
            canvas.requestFocusInWindow();
        });
        JButton buildingBuildButton = new JButton("Gebäude bauen (Y)");
        buildingBuildButton.setToolTipText("Baut ein unbewegliches Gebäude auf einem freien Nachbarfeld. Evolution: 6 Energie; sonst: 2 Edelsteine.");
        buildingBuildButton.addActionListener(e -> selectActionMode(ActionMode.BUILD));
        actionRow.add(buildingBuildButton);

        JButton depotBuildButton = new JButton("Depot bauen (C)");
        depotBuildButton.setToolTipText("Aktiviert Depotbau; danach Richtungstaste oder Richtungsbutton drücken. Kosten: 3 Edelsteine.");
        depotBuildButton.addActionListener(e -> selectActionMode(ActionMode.BUILD_DEPOT));
        actionRow.add(previousAction);
        actionRow.add(actionLabel);
        actionRow.add(nextAction);
        actionRow.add(depotBuildButton);
        actionRow.add(playerModeButton);

        playRow.add(directionButton("↑ Hoch", Direction.UP));
        playRow.add(directionButton("← Links", Direction.LEFT));
        playRow.add(directionButton("↓ Runter", Direction.DOWN));
        playRow.add(directionButton("Rechts →", Direction.RIGHT));
        JButton wait = new JButton("Warten / Tick (Space)");
        wait.addActionListener(e -> advanceWait());
        playRow.add(wait);
        JButton hunter = new JButton("Hybrid-Gegner + (H)");
        hunter.addActionListener(e -> { world.spawnHunter(); refresh(); canvas.requestFocusInWindow(); });
        adminRow.add(hunter);
        JButton wanderer = new JButton("Wanderer + (N)");
        wanderer.addActionListener(e -> { world.spawnWanderer(); refresh(); canvas.requestFocusInWindow(); });
        adminRow.add(wanderer);
        enemyAlgorithmButton = new JButton("Gegner-KI: ADAPTIVE SOFTMAX (F2)");
        enemyAlgorithmButton.addActionListener(e -> toggleEnemyAlgorithm());
        adminRow.add(enemyAlgorithmButton);
        JButton pause = new JButton("Pause (P)");
        pause.addActionListener(e -> togglePause());
        adminRow.add(pause);
        JButton reset = new JButton("NEUSTART (R)");
        reset.setFont(reset.getFont().deriveFont(Font.BOLD, 14f));
        reset.setForeground(new Color(150, 35, 35));
        reset.setToolTipText("Szenario vollständig neu starten (Taste R)");
        reset.addActionListener(e -> restart());
        adminRow.add(reset);
        evolutionAutoButton = new JButton("Evolution AUTO: EIN (T)");
        evolutionAutoButton.addActionListener(e -> toggleEvolutionAuto(evolutionAutoButton));
        JButton scenario = new JButton("Modus wechseln: Evolution / Boulder Dash (V)");
        scenario.addActionListener(e -> switchScenario());
        JButton food = new JButton("Nahrung +10 (F)");
        food.addActionListener(e -> { world.spawnFood(10); refresh(); canvas.requestFocusInWindow(); });
        JButton faster = new JButton("Tempo + (G)");
        faster.addActionListener(e -> changeEvolutionSpeed(-20));
        JButton slower = new JButton("Tempo - (B)");
        slower.addActionListener(e -> changeEvolutionSpeed(20));
        mutationPressureButton = new JButton("Mutationsdruck: 1.0x (M)");
        mutationPressureButton.addActionListener(e -> cycleMutationPressure());
        evolutionRow.add(evolutionAutoButton);
        evolutionRow.add(scenario);
        evolutionRow.add(food);
        evolutionRow.add(faster);
        evolutionRow.add(slower);
        evolutionRow.add(new JLabel("Tempo:"));
        speedSlider.setToolTipText("Simulationsintervall: 100 bis 2000 Millisekunden pro Tick");
        speedSlider.setPreferredSize(new Dimension(150, 24));
        speedSlider.addChangeListener(e -> {
            int delay = speedSlider.getValue();
            speedLabel.setText(String.format(Locale.ROOT, "%d ms | %.1f Ticks/s", delay, 1000.0 / delay));
            if (evolutionTimer != null) evolutionTimer.setDelay(delay);
        });
        evolutionRow.add(speedSlider);
        evolutionRow.add(speedLabel);
        evolutionRow.add(mutationPressureButton);
        blueLineageChallengeButton = new JToggleButton("Linien-Quest: AUS");
        blueLineageChallengeButton.setToolTipText("Standard: offener Sechs-Völker-Sandboxmodus. Optionaler Sieg/Niederlage-Modus für die blaue Linie.");
        blueLineageChallengeButton.addActionListener(e -> {
            world.blueLineageChallengeEnabled = blueLineageChallengeButton.isSelected();
            if (!world.blueLineageChallengeEnabled && world.gameOver) {
                world.gameOver = false;
                world.won = false;
            }
            blueLineageChallengeButton.setText("Linien-Quest: "
                    + (world.blueLineageChallengeEnabled ? "EIN" : "AUS"));
            world.message = world.blueLineageChallengeEnabled
                    ? "BLAUE LINIEN-QUEST aktiv: Ziel 12 lebende Units und Generation 8; Auslöschung beendet die Quest."
                    : "OFFENE BIOSPHÄRE: Kein einzelnes Volk kann die gesamte Simulation durch Sieg oder Auslöschung stoppen.";
            refresh();
            canvas.requestFocusInWindow();
        });
        evolutionRow.add(blueLineageChallengeButton);
        habitatRow.add(habitatBrushButton("Auswählen", HabitatBrush.SELECT));
        habitatRow.add(habitatBrushButton("Wasser setzen", HabitatBrush.WATER));
        habitatRow.add(habitatBrushButton("Samen setzen", HabitatBrush.SEED));
        habitatRow.add(habitatBrushButton("Pflanze setzen", HabitatBrush.PLANT));
        habitatRow.add(habitatBrushButton("Baum setzen", HabitatBrush.TREE));
        habitatRow.add(habitatBrushButton("Kristall setzen", HabitatBrush.CRYSTAL));

        for (int team = 0; team < TEAM_COUNT; team++) {
            final int teamId = team;
            JButton focusTeam = new JButton("Volk " + (team + 1));
            focusTeam.setToolTipText("Kamera auf Volk " + (team + 1) + " fokussieren und dessen Siedlung verfolgen.");
            focusTeam.addActionListener(e -> {
                canvas.focusOnTeam(teamId);
                world.message = "Kamerafokus: Volk " + (teamId + 1) + " – die Ansicht folgt seiner Siedlung.";
                refresh();
                canvas.requestFocusInWindow();
            });
            cameraRow.add(focusTeam);
        }
        JButton overview = new JButton("Alle Völker (0)");
        overview.setToolTipText("Gesamtübersicht – beendet die automatische Teamverfolgung.");
        overview.addActionListener(e -> {
            canvas.fitWorld();
            world.message = "Gesamtübersicht: alle sechs Völker und die Biosphäre.";
            refresh();
            canvas.requestFocusInWindow();
        });
        cameraRow.add(overview);
        JButton minimaxLesson = new JButton("Minimax / Alpha-Beta");
        minimaxLesson.setToolTipText("Kleine interaktive Erklärung des Zwei-Spieler-Nullsummen-Minimax.");
        minimaxLesson.addActionListener(e -> showMinimaxLesson());
        learningRow.add(minimaxLesson);
        JButton unitFightArena = new JButton("Unit Fight Arena");
        unitFightArena.setToolTipText("Überträgt Werte lebender Evolutions-Units in eine isolierte taktische Testarena.");
        unitFightArena.addActionListener(e -> showUnitFightArena());
        learningRow.add(unitFightArena);

        controls.add(actionRow);
        controls.add(playRow);
        controls.add(adminRow);
        controls.add(evolutionRow);
        controls.add(cameraRow);
        controls.add(habitatRow);
        controls.add(learningRow);
        return controls;
    }

    private JButton habitatBrushButton(String label, HabitatBrush brush) {
        JButton button = new JButton(label);
        button.addActionListener(e -> {
            habitatBrush = brush;
            world.message = brush == HabitatBrush.SELECT
                    ? "Auswahlwerkzeug aktiv."
                    : "Werkzeug " + brush + ": Klicke ein freies Feld in der sichtbaren Welt.";
            refresh();
            canvas.requestFocusInWindow();
        });
        return button;
    }

    private void placeHabitatObject(int x, int y) {
        if (!world.evolutionMode) {
            world.message = "Habitat-Werkzeuge sind im Evolutionsmodus aktiv (V).";
            return;
        }
        if (!world.inside(x, y)) {
            world.message = "Diese Position liegt außerhalb des sicheren Koordinatenbereichs.";
            return;
        }
        if (!world.objectsAt(x, y).isEmpty()) {
            world.message = "Feld belegt – für ein Habitat-Objekt bitte ein freies Feld anklicken.";
            return;
        }
        GameObject object = switch (habitatBrush) {
            case WATER -> world.object("water", "WATER", "Wasserquelle", "≈",
                    new Color(65, 165, 235), x, y, false, 1, new IdleController());
            case SEED -> world.object("seed", "SEED", "Samen", "♧",
                    new Color(208, 168, 93), x, y, false, 1, new IdleController());
            case PLANT -> world.object("plant", "PLANT", "Jungpflanze", "♣",
                    new Color(74, 190, 96), x, y, false, 1, new IdleController());
            case TREE -> world.object("tree", "TREE", "Fruchtbaum", "♠",
                    new Color(46, 151, 77), x, y, false, 1, new IdleController());
            case CRYSTAL, SELECT -> null;
        };
        if (habitatBrush == HabitatBrush.CRYSTAL) {
            GameObject crystal = world.placeCrystal(x, y, 8);
            if (crystal == null) {
                world.message = "Kristall konnte nicht platziert werden – Zielzelle ist nicht verfügbar.";
                return;
            }
            world.message = "KRISTALL: 8 Edelsteine bei (" + x + ", " + y + ") platziert.";
            refresh();
            canvas.requestFocusInWindow();
            return;
        }
        if (object == null) return;
        object.set("growth", 0.0);
        object.set("age", habitatBrush == HabitatBrush.TREE ? 8.0 : 0.0);
        object.set("fruitTimer", 0.0);
        object.set("moisture", habitatBrush == HabitatBrush.WATER ? 10.0 : 0.0);
        object.set("species", 0.0);
        object.set("biome", 0.0);
        object.set("soilMoisture", habitatBrush == HabitatBrush.WATER ? 1.0 : BIOME_MOISTURE[0]);
        object.set("soilNutrients", 0.85);
        world.addObject(object);
        world.message = "HABITAT: " + object.name + " bei (" + x + ", " + y + ") platziert.";
        refresh();
        canvas.requestFocusInWindow();
    }

    private void showMinimaxLesson() {
        MinimaxDemo demo = minimaxDemo();
        String message = "MINIMAX · Zwei-Spieler-Nullsummenspiel\n\n"
                + "MAX wählt den Zug mit dem höchsten garantierten Wert. MIN wählt danach jeweils das schlechteste Ergebnis für MAX.\n\n"
                + "Beispiel-Zweige: [3, 5], [2, 9], [0, -1]\n"
                + "Minimax-Wert: " + demo.value() + "\n"
                + "Alpha-Beta: " + demo.evaluatedLeaves() + " von " + demo.totalLeaves()
                + " Blättern geprüft; " + demo.prunedLeaves() + " abgeschnitten.\n\n"
                + "Für sechs Ökosystem-Teams ist klassisches Minimax nicht automatisch passend: "
                + "Es setzt ein klar definiertes adversariales Nullsummenspiel voraus. "
                + "Hier vergleichen wir zusätzlich gemeinsame Ressourcen-, Habitat- und Überlebensziele.\n\n"
                + "Referenz: MinMax.txt im Matrixgame-GitHub.";
        JOptionPane.showMessageDialog(this, message, "Matrixgame · Minimax", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showUnitFightArena() {
        if (!world.evolutionMode) {
            JOptionPane.showMessageDialog(this,
                    "Die Unit-Fight-Arena nutzt die Evolutions-Units. Wechsle zuerst mit V in den Evolutionsmodus.",
                    "Matrixgame · Unit Fight", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        List<UnitFightProfile> roster = new ArrayList<>();
        for (int team = 0; team <= 1; team++) {
            final int teamId = team;
            world.objects.stream()
                    .filter(object -> object.alive && object.type.equals("CREATURE")
                            && (int) Math.round(object.value("team")) == teamId)
                    .sorted(Comparator.comparing(object -> object.id))
                    .limit(3)
                    .map(UnitFightProfile::from)
                    .forEach(roster::add);
        }
        if (roster.stream().filter(unit -> unit.team() == 0).count() < 1
                || roster.stream().filter(unit -> unit.team() == 1).count() < 1) {
            JOptionPane.showMessageDialog(this,
                    "Für die Arena werden mindestens eine lebende Unit aus Team 0 und Team 1 benötigt.",
                    "Matrixgame · Unit Fight", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        UnitFightResult result = simulateUnitFightArena(roster, 12);
        String outcome = result.winnerTeam() < 0 ? "Unentschieden" : "Team " + result.winnerTeam();
        StringBuilder report = new StringBuilder();
        report.append("UNIT FIGHT · Taktische Arena\n");
        report.append("Adapter: GameObject → Tactical Unit Profile\n");
        report.append("Die Arena simuliert eine Kopie. Die lebende Evolution wird NICHT verändert.\n\n");
        report.append("ROSTER\n");
        for (UnitFightProfile unit : roster) {
            report.append(String.format(Locale.ROOT,
                    "T%d  %-18s HP %.1f/%.1f | ATK %.2f | ARM %.2f | Energie %.1f%n",
                    unit.team(), unit.id(), unit.hp(), unit.maxHp(), unit.attackDamage(),
                    unit.armor(), unit.energy()));
        }
        report.append("\nERGEBNIS\n");
        report.append("Runden: ").append(result.rounds()).append(" | Sieger: ").append(outcome).append("\n");
        report.append(String.format(Locale.ROOT,
                "Überlebende: T0 %d | T1 %d | Rest-HP: T0 %.2f | T1 %.2f%n",
                result.survivorsTeam0(), result.survivorsTeam1(),
                result.remainingHpTeam0(), result.remainingHpTeam1()));
        report.append(String.format(Locale.ROOT,
                "Gemeinsamer Überlebenswert (Modell): %.1f/100%n%n",
                result.collectiveSurvivalScore()));
        report.append("RUNDE FÜR RUNDE\n");
        result.events().forEach(event -> report.append(event).append('\n'));
        report.append("\nMODELLGRENZE: Dies ist ein reproduzierbarer taktischer Prototyp, ");
        report.append("keine reale Kampfprognose. Der Siegerwert und der gemeinsame Überlebenswert ");
        report.append("werden getrennt ausgewiesen.");
        JTextArea area = new JTextArea(report.toString(), 22, 76);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setCaretPosition(0);
        JOptionPane.showMessageDialog(this, new JScrollPane(area),
                "Matrixgame · Unit Fight Arena", JOptionPane.INFORMATION_MESSAGE);
        world.message = "Unit Fight abgeschlossen: isolierte Arena-Kopie; Evolution unverändert.";
        refresh();
    }

    private record UnitFightProfile(String id, int team, double hp, double maxHp,
                                    double attackDamage, double armor, double energy) {
        static UnitFightProfile from(GameObject object) {
            double maxHp = Math.max(1.0, object.value("maxHp"));
            double hp = Math.max(0.0, Math.min(maxHp, object.value("hp")));
            return new UnitFightProfile(object.id, (int) Math.round(object.value("team")),
                    hp, maxHp, Math.max(0.1, object.value("attackDamage")),
                    Math.max(0.0, object.value("armor")), Math.max(0.0, object.value("energy")));
        }
    }

    private static final class UnitFightState {
        final UnitFightProfile profile;
        double hp;
        double energy;
        UnitFightState(UnitFightProfile profile) {
            this.profile = profile;
            this.hp = profile.hp();
            this.energy = profile.energy();
        }
    }

    private record UnitFightResult(int winnerTeam, int rounds, int survivorsTeam0,
                                   int survivorsTeam1, double remainingHpTeam0,
                                   double remainingHpTeam1, double collectiveSurvivalScore,
                                   List<String> events) { }

    private static UnitFightResult simulateUnitFightArena(List<UnitFightProfile> roster, int maxRounds) {
        if (roster == null || roster.size() < 2 || maxRounds < 1)
            throw new IllegalArgumentException("Unit Fight requires at least two profiles and one round.");
        if (roster.stream().noneMatch(unit -> unit.team() == 0)
                || roster.stream().noneMatch(unit -> unit.team() == 1))
            throw new IllegalArgumentException("Unit Fight requires team 0 and team 1.");
        List<UnitFightState> states = roster.stream().map(UnitFightState::new).toList();
        double initialHp = states.stream().mapToDouble(state -> state.profile.maxHp()).sum();
        List<String> events = new ArrayList<>();
        int rounds = 0;
        for (int round = 1; round <= maxRounds; round++) {
            List<UnitFightState> team0 = states.stream()
                    .filter(state -> state.profile.team() == 0 && state.hp > 0.0).toList();
            List<UnitFightState> team1 = states.stream()
                    .filter(state -> state.profile.team() == 1 && state.hp > 0.0).toList();
            if (team0.isEmpty() || team1.isEmpty()) break;
            Map<UnitFightState, Double> incomingDamage = new IdentityHashMap<>();
            double damageByTeam0 = 0.0;
            double damageByTeam1 = 0.0;
            for (UnitFightState attacker : states) {
                if (attacker.hp <= 0.0 || (attacker.profile.team() != 0 && attacker.profile.team() != 1))
                    continue;
                List<UnitFightState> targets = attacker.profile.team() == 0 ? team1 : team0;
                UnitFightState target = targets.stream()
                        .min(Comparator.comparingDouble((UnitFightState state) -> state.hp)
                                .thenComparing(state -> state.profile.id()))
                        .orElseThrow();
                double staminaFactor = 0.65 + 0.35 * Math.min(1.0, attacker.energy / 10.0);
                double damage = Math.max(0.10,
                        attacker.profile.attackDamage() * staminaFactor - target.profile.armor() * 0.35);
                incomingDamage.merge(target, damage, Double::sum);
                if (attacker.profile.team() == 0) damageByTeam0 += damage;
                else damageByTeam1 += damage;
                attacker.energy = Math.max(0.0, attacker.energy - 0.8);
            }
            incomingDamage.forEach((target, damage) -> target.hp = Math.max(0.0, target.hp - damage));
            events.add(String.format(Locale.ROOT,
                    "Runde %02d | T0 verursacht %.2f Schaden | T1 verursacht %.2f Schaden",
                    round, damageByTeam0, damageByTeam1));
            rounds = round;
        }
        int survivors0 = (int) states.stream().filter(state -> state.profile.team() == 0 && state.hp > 0.0).count();
        int survivors1 = (int) states.stream().filter(state -> state.profile.team() == 1 && state.hp > 0.0).count();
        double hp0 = states.stream().filter(state -> state.profile.team() == 0)
                .mapToDouble(state -> state.hp).sum();
        double hp1 = states.stream().filter(state -> state.profile.team() == 1)
                .mapToDouble(state -> state.hp).sum();
        int winner = survivors0 == 0 && survivors1 == 0 ? -1
                : survivors0 == 0 ? 1 : survivors1 == 0 ? 0
                : Math.abs(hp0 - hp1) < 1.0e-9 ? -1 : hp0 > hp1 ? 0 : 1;
        double remainingHp = hp0 + hp1;
        double survivalFraction = states.isEmpty() ? 0.0
                : (double) (survivors0 + survivors1) / states.size();
        double healthFraction = initialHp <= 0.0 ? 0.0 : remainingHp / initialHp;
        double collectiveScore = 100.0 * (0.5 * survivalFraction + 0.5 * healthFraction);
        return new UnitFightResult(winner, rounds, survivors0, survivors1, hp0, hp1,
                Math.max(0.0, Math.min(100.0, collectiveScore)), List.copyOf(events));
    }

    private record MinimaxDemo(int value, int evaluatedLeaves, int prunedLeaves, int totalLeaves) { }

    private static MinimaxDemo minimaxDemo() {
        int[][] branches = {{3, 5}, {2, 9}, {0, -1}};
        int fullValue = Integer.MIN_VALUE;
        for (int[] branch : branches) {
            int worstForMax = Integer.MAX_VALUE;
            for (int leaf : branch) worstForMax = Math.min(worstForMax, leaf);
            fullValue = Math.max(fullValue, worstForMax);
        }
        int alpha = Integer.MIN_VALUE;
        int best = Integer.MIN_VALUE;
        int evaluated = 0;
        int pruned = 0;
        int total = 0;
        for (int[] branch : branches) total += branch.length;
        for (int[] branch : branches) {
            int worstForMax = Integer.MAX_VALUE;
            for (int i = 0; i < branch.length; i++) {
                evaluated++;
                worstForMax = Math.min(worstForMax, branch[i]);
                if (worstForMax <= alpha) {
                    pruned += branch.length - i - 1;
                    break;
                }
            }
            best = Math.max(best, worstForMax);
            alpha = Math.max(alpha, best);
        }
        if (best != fullValue) throw new IllegalStateException("Alpha-beta changed the minimax value");
        return new MinimaxDemo(fullValue, evaluated, pruned, total);
    }

    private JButton directionButton(String label, Direction direction) {
        JButton button = new JButton(label);
        button.addActionListener(e -> submitDirection(direction));
        return button;
    }

    private void selectActionMode(ActionMode mode) {
        if (mode == ActionMode.BUILD || mode == ActionMode.BUILD_DEPOT) {
            GameObject selected = world.getObject(selectedObjectId);
            if (selected != null && isControllable(selected)) {
                world.setHumanControlled(selected.id, true);
                playerMode = true;
                playerModeButton.setSelected(true);
                playerModeButton.setText("Ausgewählte Unit: MENSCH");
            }
        }
        actionMode = Objects.requireNonNull(mode);
        canvas.setActionMode(actionMode);
        actionLabel.setText("Aktion: " + actionMode.label + " | Aktionsraum: 49");
        if (mode == ActionMode.BUILD) {
            world.message = world.evolutionMode
                    ? "GEBÄUDEBAU aktiv: Richtung wählen. Kosten: 6 Energie; Zielfeld muss frei sein. (Y)"
                    : "GEBÄUDEBAU aktiv: Richtung wählen. Kosten: 2 Edelsteine; Zielfeld muss frei sein. (Y)";
        } else if (mode == ActionMode.BUILD_DEPOT) {
            world.message = "DEPOTBAU aktiv: Richtung wählen. Kosten: 3 Edelsteine; freies Feld oder lockere Erde. (C)";
        } else {
            world.message = "Aktion gewählt: " + actionMode.label + ". Q/E wechseln die Aktionsauswahl.";
        }
        refresh();
        canvas.requestFocusInWindow();
    }

    private void changeActionMode(int delta) {
        ActionMode[] modes = ActionMode.values();
        int next = Math.floorMod(actionMode.ordinal() + delta, modes.length);
        actionMode = modes[next];
        canvas.setActionMode(actionMode);
        actionLabel.setText("Aktion: " + actionMode.label + " | Aktionsraum: 49");
        canvas.requestFocusInWindow();
    }

    private void installKeyBindings() {
        InputMap input = getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actions = getRootPane().getActionMap();
        bind(input, actions, "UP", "up", () -> submitDirection(Direction.UP));
        bind(input, actions, "W", "upW", () -> submitDirection(Direction.UP));
        bind(input, actions, "DOWN", "down", () -> submitDirection(Direction.DOWN));
        bind(input, actions, "S", "downS", () -> submitDirection(Direction.DOWN));
        bind(input, actions, "LEFT", "left", () -> submitDirection(Direction.LEFT));
        bind(input, actions, "A", "leftA", () -> submitDirection(Direction.LEFT));
        bind(input, actions, "RIGHT", "right", () -> submitDirection(Direction.RIGHT));
        bind(input, actions, "D", "rightD", () -> submitDirection(Direction.RIGHT));
        bind(input, actions, "SPACE", "wait", this::advanceWait);
        bind(input, actions, "R", "reset", this::restart);
        bind(input, actions, "P", "pause", this::togglePause);
        bind(input, actions, "H", "spawnHunter", () -> { world.spawnHunter(); refresh(); });
        bind(input, actions, "N", "spawnWanderer", () -> { world.spawnWanderer(); refresh(); });
        bind(input, actions, "F2", "toggleEnemyAlgorithm", this::toggleEnemyAlgorithm);
        bind(input, actions, "J", "actionMoveJ", () -> selectActionMode(ActionMode.MOVE));
        bind(input, actions, "I", "actionPushI", () -> selectActionMode(ActionMode.PUSH));
        bind(input, actions, "K", "actionAttackK", () -> selectActionMode(ActionMode.ATTACK));
        bind(input, actions, "L", "actionUseL", () -> selectActionMode(ActionMode.USE));
        bindCharacter(input, actions, 'ö', "actionReproduceOe", () -> selectActionMode(ActionMode.REPRODUCE));
        bind(input, actions, "Q", "previousActionQ", () -> changeActionMode(-1));
        bind(input, actions, "E", "nextActionE", () -> changeActionMode(1));
        bind(input, actions, "T", "toggleEvolution", this::toggleEvolutionAutoFromKey);
        bind(input, actions, "V", "switchScenario", this::switchScenario);
        bind(input, actions, "F", "spawnFood", () -> { world.spawnFood(10); refresh(); });
        bind(input, actions, "M", "mutationPressure", this::cycleMutationPressure);
        bind(input, actions, "G", "faster", () -> changeEvolutionSpeed(-20));
        bind(input, actions, "B", "slower", () -> changeEvolutionSpeed(20));
        bind(input, actions, "Y", "actionBuildBuilding", () -> selectActionMode(ActionMode.BUILD));
        bind(input, actions, "C", "actionBuildDepot", () -> selectActionMode(ActionMode.BUILD_DEPOT));
        bind(input, actions, "X", "actionDeposit", () -> selectActionMode(ActionMode.DEPOSIT));
        bind(input, actions, "Z", "actionProduce", () -> selectActionMode(ActionMode.PRODUCE));
        bind(input, actions, "0", "worldOverview", () -> canvas.fitWorld());
        for (int team = 0; team < TEAM_COUNT; team++) {
            final int teamId = team;
            bind(input, actions, Integer.toString(team + 1), "focusTeam" + (team + 1),
                    () -> canvas.focusOnTeam(teamId));
        }
        // Camera shortcuts use CTRL, preserving the existing unit movement keys.
        bind(input, actions, "ctrl UP", "cameraPanUp", () -> canvas.panByCells(0, -3));
        bind(input, actions, "ctrl DOWN", "cameraPanDown", () -> canvas.panByCells(0, 3));
        bind(input, actions, "ctrl LEFT", "cameraPanLeft", () -> canvas.panByCells(-3, 0));
        bind(input, actions, "ctrl RIGHT", "cameraPanRight", () -> canvas.panByCells(3, 0));
        bind(input, actions, "ctrl EQUALS", "cameraZoomIn", () -> canvas.zoomBy(1.12));
        bind(input, actions, "ctrl MINUS", "cameraZoomOut", () -> canvas.zoomBy(1.0 / 1.12));
        bind(input, actions, "ctrl 0", "cameraReset", canvas::resetCamera);
    }

    private static void bind(InputMap input, ActionMap actions, String key, String name, Runnable runnable) {
        input.put(KeyStroke.getKeyStroke(key), name);
        actions.put(name, new AbstractAction() {
            private static final long serialVersionUID = 1L;
            @Override public void actionPerformed(ActionEvent e) { runnable.run(); }
        });
    }

    private static void bindCharacter(InputMap input, ActionMap actions, char key, String name, Runnable runnable) {
        input.put(KeyStroke.getKeyStroke(key), name);
        actions.put(name, new AbstractAction() {
            private static final long serialVersionUID = 1L;
            @Override public void actionPerformed(ActionEvent e) { runnable.run(); }
        });
    }

    private void submitDirection(Direction direction) {
        if (paused || world.gameOver) return;
        GameObject selected = world.getObject(selectedObjectId);
        if (selected == null || !world.isHumanControlled(selected.id)) {
            world.message = "Diese Unit ist im KI-Modus. Aktiviere zuerst 'Ausgewählte Unit: MENSCH'.";
            refresh();
            return;
        }
        GameAction action = GameAction.fromMode(actionMode, direction);
        if (actionMode == ActionMode.BUILD) {
            String reason = world.buildFailure(selected, direction);
            if (reason != null) {
                world.message = reason;
                refresh();
                return;
            }
        } else if (actionMode == ActionMode.BUILD_DEPOT) {
            String reason = world.depotBuildFailure(selected, direction);
            if (reason != null) {
                world.message = reason;
                refresh();
                return;
            }
        }
        world.submitAction(selected.id, action);
        world.tick();
        canvas.updateCameraFollow();
        refresh();
    }

    private void advanceWait() {
        if (paused || world.gameOver) return;
        GameObject selected = world.getObject(selectedObjectId);
        if (selected == null || !world.isHumanControlled(selected.id)) {
            world.message = "Warten/Aktion ist nur für eine menschlich gesteuerte Unit verfügbar.";
            refresh();
            return;
        }
        world.submitAction(selected.id, GameAction.waitAction());
        world.tick();
        canvas.updateCameraFollow();
        refresh();
    }

    private void toggleEvolutionAutoFromKey() {
        evolutionAuto = !evolutionAuto;
        if (evolutionAutoButton != null)
            evolutionAutoButton.setText("Evolution AUTO: " + (evolutionAuto ? "EIN (T)" : "AUS (T)"));
        world.message = "Evolution-Automatik: " + (evolutionAuto ? "EIN" : "AUS");
        refresh();
    }

    private void toggleEvolutionAuto(JButton button) {
        evolutionAuto = !evolutionAuto;
        if (evolutionAutoButton != null)
            evolutionAutoButton.setText("Evolution AUTO: " + (evolutionAuto ? "EIN (T)" : "AUS (T)"));
        world.message = "Evolution-Automatik: " + (evolutionAuto ? "EIN" : "AUS");
        refresh();
        canvas.requestFocusInWindow();
    }

    private void changeEvolutionSpeed(int deltaMillis) {
        int delay = Math.max(speedSlider.getMinimum(), Math.min(speedSlider.getMaximum(), speedSlider.getValue() + deltaMillis));
        speedSlider.setValue(delay);
        evolutionTimer.setDelay(delay);
        world.message = "Simulationsintervall: " + delay + " ms pro Tick.";
        refresh();
    }

    private void cycleMutationPressure() {
        double current = world.mutationPressure;
        world.mutationPressure = current < 0.75 ? 1.0 : current < 1.5 ? 2.0 : 0.5;
        mutationPressureButton.setText(String.format(Locale.ROOT, "Mutationsdruck: %.1fx (M)", world.mutationPressure));
        world.message = String.format(Locale.ROOT, "Globaler Mutationsdruck: %.1fx", world.mutationPressure);
        refresh();
        canvas.requestFocusInWindow();
    }

    private void switchScenario() {
        world.evolutionMode = !world.evolutionMode;
        world.reset();
        selectedObjectId = world.firstControllableObjectId();
        playerMode = world.isHumanControlled(selectedObjectId);
        playerModeButton.setSelected(playerMode);
        if (world.evolutionMode) {
            genomeSummaryLabel.setText(world.genomePopulationSummary() + String.format(Locale.ROOT,
                    " | Mutationsdruck %.1fx | %s", world.mutationPressure, world.blueLineageObjective()));
        } else {
            genomeSummaryLabel.setText("INPUT → OPERATION → OUTPUT | Vererbbare Sensor- und Entscheidungsparameter im Evolutionsmodus");
        }
        playerModeButton.setText("Ausgewählte Unit: " + (playerMode ? "MENSCH" : "KI"));
        actionMode = ActionMode.MOVE;
        canvas.setActionMode(actionMode);
        canvas.setPlayerMode(false);
        canvas.resetCamera();
        if (world.evolutionMode) canvas.focusOnTeam(0);
        world.message = world.evolutionMode
                ? "EVOLUTION: Nahrung sammeln, Zellteilung und Mutation beobachten. T = Auto an/aus."
                : "BOULDER DASH: Sammle Edelsteine und erreiche den Ausgang.";
        refresh();
        canvas.requestFocusInWindow();
    }

    private void toggleEnemyAlgorithm() {
        randomEnemyAlgorithm = !randomEnemyAlgorithm;
        world.setEnemyDecisionAlgorithm(randomEnemyAlgorithm);
        if (enemyAlgorithmButton != null) {
            enemyAlgorithmButton.setText(randomEnemyAlgorithm
                    ? "Gegner-KI: RANDOM LEGAL (I)" : "Gegner-KI: ADAPTIVE SOFTMAX (I)");
        }
        world.message = randomEnemyAlgorithm
                ? "Gegner-KI: RANDOM_LEGAL – gleichverteilte Auswahl aus legalen Aktionen."
                : "Gegner-KI: ADAPTIVE_SOFTMAX – Controller-Präferenz und gelernte Aktionswerte beeinflussen die Wahrscheinlichkeit; Exploration bleibt aktiv.";
        refresh();
        canvas.requestFocusInWindow();
    }

    private void togglePause() {
        paused = !paused;
        refresh();
    }

    private void restart() {
        world.reset();
        randomEnemyAlgorithm = false;
        if (enemyAlgorithmButton != null) enemyAlgorithmButton.setText("Gegner-KI: ADAPTIVE SOFTMAX (I)");
        selectedObjectId = world.firstControllableObjectId();
        playerMode = world.isHumanControlled(selectedObjectId);
        playerModeButton.setSelected(playerMode);
        paused = false;
        canvas.resetCamera();
        if (world.evolutionMode) canvas.focusOnTeam(0);
        refresh();
        canvas.requestFocusInWindow();
    }

    private void selectObject(String id) {
        GameObject selected = world.getObject(id);
        if (selected != null) {
            selectedObjectId = id;
            playerMode = world.isHumanControlled(id);
            playerModeButton.setSelected(playerMode);
            refresh();
        }
    }

    private static boolean isControllable(GameObject object) {
        return object != null && object.alive
                && Set.of("PLAYER", "CREATURE", "HUNTER", "WANDERER").contains(object.type)
                && object.capabilities.contains(Capability.MOVE);
    }

    private void refresh() {
        if (blueLineageChallengeButton != null) {
            blueLineageChallengeButton.setSelected(world.blueLineageChallengeEnabled);
            blueLineageChallengeButton.setText("Linien-Quest: "
                    + (world.blueLineageChallengeEnabled ? "EIN" : "AUS"));
        }
        statusLabel.setText("<html><b>" + escapeHtml(world.message) + "</b>"
                + (paused ? " &nbsp; | &nbsp; PAUSE" : "")
                + (world.gameOver ? " &nbsp; | &nbsp; SPIEL BEENDET" : "") + "</html>");
        GameObject player = world.getObject("player");
        double hp = player == null ? 0.0 : player.value("hp");
        double energy = player == null ? 0.0 : player.value("energy");
        if (world.evolutionMode) {
            stateLabel.setText(String.format(Locale.ROOT,
                    "EVOLUTION | Tick: %d | Pop: %d | Nahrung: %d | Births: %d | Deaths: %d | Gen: %d | Kills: %d | %s",
                    world.tick, world.creatureCount(), world.countType("FOOD"), world.births,
                    world.deaths, world.maxGeneration(), world.predationKills,
                    world.teamPopulationSummary() + " | " + world.economyHudSummary()
                            + " | " + world.blueLineageObjective()));
        } else {
            stateLabel.setText(String.format(Locale.ROOT,
                    "BOULDER DASH | Tick: %d | GameObjects: %d | 49 Optionen/Objekt | Edelsteine: %d/%d | Inventar: %.0f | Punkte: %d | HP: %.0f | Energie: %.1f",
                    world.tick, world.objects.size(), world.gemsCollected, world.gemsRequired,
                    player == null ? 0.0 : player.value("inventoryGems"), world.score, hp, energy));
        }
        GameObject selected = world.getObject(selectedObjectId);
        if (selected == null) {
            selectedObjectId = world.firstControllableObjectId();
            selected = world.getObject(selectedObjectId);
        }
        playerModeButton.setEnabled(selected != null && isControllable(selected));
        playerModeButton.setSelected(selected != null && world.isHumanControlled(selected.id));
        playerModeButton.setText("Ausgewählte Unit: "
                + (selected != null && world.isHumanControlled(selected.id) ? "MENSCH" : "KI"));
        if (selected != null) {
            if (world.evolutionMode && selected.type.equals("CREATURE")) {
                Genome genome = selected.genome == null ? Genome.defaults() : selected.genome;
                int selectedTeam = (int) selected.value("team");
                selectionLabel.setText(String.format(Locale.ROOT,
                        "<html><b>Zelle %s</b> | Team %d %s | Rolle %s | Diet %.2f | Level %.0f | Gen %d | HP %.0f | Energie %.2f | Biomasse %.0f | Fitness %.2f | Teilungsschwelle %.2f | Reproduktionskosten %.2f | Eltern %s | Mutationen %d<br>" +
                        "INPUT: lokal %.2f | Reihe %.0f | Spalte %.0f | Radius %.0f | Unit-Sampling %.2f | Rauschen %.2f | gesehen %d<br>" +
                        "OPERATION: Nahrung %.2f | Beute %.2f | Gefahr %.2f | Teilung %.2f | Exploration %.2f | Mutation %.2f<br>" +
                        "Letzte Mutation: %s | Kontrolle: %s</html>",
                        selected.id, selectedTeam + 1, teamName(selectedTeam),
                        ecologyRoleName(selected.value("ecologyRole")), selected.value("dietPreference"),
                        selected.value("unitLevel"), (int) selected.value("generation"),
                        selected.value("hp"), selected.value("energy"),
                        selected.value("inventoryResources"), selected.value("fitness"), selected.value("reproductionThreshold"),
                        selected.value("reproductionThreshold") * CREATURE_OFFSPRING_TRANSFER_FRACTION,
                        selected.parentId.isBlank() ? "—" : selected.parentId,
                        selected.mutationEvents, genome.localSense(), genome.rowRange(), genome.columnRange(),
                        genome.radiusRange(), genome.unitSampling(), genome.sensorNoise(), selected.lastPerceivedCount,
                        genome.foodSeek(), genome.preySeek(), genome.threatAvoid(), genome.reproductionDrive(),
                        genome.exploration(), genome.mutationRate(), selected.lastMutationSummary,
                        world.isHumanControlled(selected.id) ? "MENSCH" : "KI"));
            } else {
                selectionLabel.setText("Ausgewählt: " + selected.id + " [" + selected.type + "]"
                        + " | KI: " + selected.decisionAlgorithm.name()
                        + " | Fähigkeiten: " + selected.capabilities
                        + " | gelernte Züge: " + selected.learnedActionValues.size()
                        + " | Position: (" + selected.x + ", " + selected.y + ")"
                        + " | Kontrolle: " + (world.isHumanControlled(selected.id) ? "MENSCH" : "KI"));
            }
        } else {
            selectionLabel.setText("Kein Objekt ausgewählt.");
        }
        if (world.evolutionMode) {
            genomeSummaryLabel.setText(world.genomePopulationSummary() + String.format(Locale.ROOT,
                    " | Mutationsdruck %.1fx | %s", world.mutationPressure, world.blueLineageObjective()));
        } else {
            genomeSummaryLabel.setText("INPUT → OPERATION → OUTPUT | Vererbbare Sensor- und Entscheidungsparameter im Evolutionsmodus");
        }
        playerMode = selected != null && world.isHumanControlled(selected.id);
        if (world.evolutionMode) {
            habitatQuestLabel.setText(String.format(Locale.ROOT,
                    "<html><b>BIOSPHÄRE</b> | Wasser %d · Samen %d · Pflanzen %d · Bäume %d · Kristalle %d"
                            + " · Früchte %d erzeugt / %d geerntet · Pflege %d"
                            + " · Flourishing %.1f/100 · Werkzeug %s · Fokus Volk %d</html>",
                    world.countType("WATER"), world.countType("SEED"), world.countType("PLANT"),
                    world.countType("TREE"), world.countType("GEM"), world.fruitsProduced, world.fruitsHarvested,
                    world.habitatCareActions, collectiveFlourishingIndex(world), habitatBrush,
                    canvas.followTeam < 0 ? 0 : canvas.followTeam + 1));
        } else {
            habitatQuestLabel.setText("Habitat-Quest: wechsle mit V in den Evolutionsmodus.");
        }
        playerModeButton.setSelected(playerMode);
        playerModeButton.setText("Ausgewählte Unit: " + (playerMode ? "MENSCH" : "KI"));
        playerModeButton.setEnabled(isControllable(selected));
        canvas.setPlayerMode(false);
        actionLabel.setText("Aktion: " + actionMode.label + " | Aktionsraum: " + GameAction.ACTION_SPACE_SIZE);
        canvas.setSelectedObjectId(selectedObjectId);
        canvas.setPaused(paused);
        canvas.repaint();
    }

    private static String escapeHtml(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static double collectiveFlourishingIndex(GameWorld world) {
        int population = world.creatureCount();
        int habitat = world.countType("WATER") + world.countType("SEED")
                + world.countType("PLANT") + world.countType("TREE");
        int food = world.countType("FOOD");
        long genomeDiversity = world.objects.stream()
                .filter(o -> o.alive && o.type.equals("CREATURE") && o.genome != null)
                .map(o -> o.genome).distinct().count();
        double survival = Math.min(1.0, population / 72.0);
        double habitatScore = Math.min(1.0, habitat / 16.0);
        double foodScore = Math.min(1.0, food / 100.0);
        double diversityScore = Math.min(1.0, genomeDiversity / 36.0);
        return 100.0 * (0.35 * survival + 0.25 * habitatScore
                + 0.25 * foodScore + 0.15 * diversityScore);
    }

    public static void main(String[] args) {
        if (args.length > 0 && "--self-test".equals(args[0])) {
            runSelfTests();
            return;
        }
        if (args.length > 0 && "--simulate".equals(args[0])) {
            runBatchSimulation(args);
            return;
        }
        if (args.length > 0 && "--benchmark".equals(args[0])) {
            runPerformanceBenchmark(args);
            return;
        }
        if (args.length > 0 && ("--help".equals(args[0]) || "-h".equals(args[0]))) {
            System.out.println("GUI: java -jar MatrixgameEvolutionQuest.jar");
            System.out.println("Tests: java -Djava.awt.headless=true -jar MatrixgameEvolutionQuest.jar --self-test");
            System.out.println("Simulation: java -Djava.awt.headless=true -jar MatrixgameEvolutionQuest.jar --simulate [ticks] [seed] [width] [height] [report.html]");
            System.out.println("Benchmark: java -Djava.awt.headless=true -jar MatrixgameEvolutionQuest.jar --benchmark [ticks] [seed] [width] [height]");
            return;
        }
        SwingUtilities.invokeLater(() -> new MatrixgameUniversalGridLab_v13_0().setVisible(true));
    }

    /** Measures real simulation tick cost after a small warm-up; values are diagnostic, not CI thresholds. */
    private static void runPerformanceBenchmark(String[] args) {
        try {
            int requestedTicks = args.length > 1 ? Integer.parseInt(args[1]) : 300;
            long seed = args.length > 2 ? Long.parseLong(args[2]) : SEED;
            int width = args.length > 3 ? Integer.parseInt(args[3]) : DEFAULT_WORLD_WIDTH;
            int height = args.length > 4 ? Integer.parseInt(args[4]) : DEFAULT_WORLD_HEIGHT;
            if (requestedTicks < 40 || requestedTicks > 20_000)
                throw new IllegalArgumentException("benchmark ticks must be between 40 and 20000");
            if (width < 24 || width > 800 || height < 18 || height > 800)
                throw new IllegalArgumentException("world dimensions must be within 24..800 x 18..800");
            GameWorld world = GameWorld.createEvolutionScenario(seed, width, height);
            int warmup = Math.min(30, requestedTicks / 4);
            long[] samples = new long[requestedTicks - warmup];
            for (int i = 0; i < requestedTicks; i++) {
                long start = System.nanoTime();
                world.tick();
                world.trimInactiveChunks(width / 2 - 22, height / 2 - 15,
                        width / 2 + 22, height / 2 + 15);
                long elapsed = System.nanoTime() - start;
                if (i >= warmup) samples[i - warmup] = elapsed;
                if (world.gameOver) break;
            }
            int measured = 0;
            while (measured < samples.length && samples[measured] > 0L) measured++;
            if (measured == 0) throw new IllegalStateException("Benchmark finished before a measurable tick.");
            long[] sorted = Arrays.copyOf(samples, measured);
            Arrays.sort(sorted);
            long total = 0L;
            for (int i = 0; i < measured; i++) total += sorted[i];
            double averageMs = total / (double) measured / 1_000_000.0;
            double p50Ms = sorted[(measured - 1) / 2] / 1_000_000.0;
            double p95Ms = sorted[Math.min(measured - 1, (int) Math.ceil(measured * 0.95) - 1)] / 1_000_000.0;
            double maxMs = sorted[measured - 1] / 1_000_000.0;
            System.out.printf(Locale.ROOT,
                    "MATRIXGAME_BENCHMARK ticks=%d measured=%d warmup=%d avg=%.3fms p50=%.3fms p95=%.3fms max=%.3fms activeObjects=%d creatures=%d activeChunks=%d cachedChunks=%d%n",
                    world.tick, measured, warmup, averageMs, p50Ms, p95Ms, maxMs,
                    world.objects.size(), world.creatureCount(), world.activeChunkCount(), world.dormantChunkCount());
            System.out.println("BENCHMARK_NOTE timings depend on CPU, JVM, memory and background load; compare runs on the same machine.");
        } catch (Exception exception) {
            System.err.println("MATRIXGAME_BENCHMARK_ERROR: " + exception.getMessage());
            System.err.println("Usage: --benchmark [ticks>=40] [seed] [width] [height]");
            System.exit(2);
        }
    }

    /** Executes the simulation without Swing and creates an interactive HTML5 Canvas report. */
    private static void runBatchSimulation(String[] args) {
        try {
            int requestedTicks = args.length > 1 ? Integer.parseInt(args[1]) : 306;
            long seed = args.length > 2 ? Long.parseLong(args[2]) : SEED;
            int width = args.length > 3 ? Integer.parseInt(args[3]) : DEFAULT_WORLD_WIDTH;
            int height = args.length > 4 ? Integer.parseInt(args[4]) : DEFAULT_WORLD_HEIGHT;
            Path output = Path.of(args.length > 5 ? args[5] : "matrixgame-report.html");
            if (requestedTicks < 1 || requestedTicks > 20_000)
                throw new IllegalArgumentException("ticks must be between 1 and 20000");
            if (width < 24 || width > 800 || height < 18 || height > 800)
                throw new IllegalArgumentException("world dimensions must be within 24..800 x 18..800");

            GameWorld world = GameWorld.createEvolutionScenario(seed, width, height);
            for (int i = 0; i < requestedTicks && !world.gameOver; i++) world.tick();
            String html = buildSimulationHtmlReport(world, requestedTicks, seed);
            Path parent = output.toAbsolutePath().getParent();
            if (parent != null) Files.createDirectories(parent);
            Files.writeString(output, html, StandardCharsets.UTF_8);

            int level2 = (int) world.objects.stream().filter(o -> o.alive && o.type.equals("CREATURE")
                    && o.value("unitLevel") >= 2.0).count();
            int teamsWithCitadel = 0;
            for (int team = 0; team < TEAM_COUNT; team++) {
                final int teamId = team;
                if (world.objects.stream().anyMatch(o -> o.alive && o.type.equals("BUILDING")
                        && (int) o.value("team") == teamId)) teamsWithCitadel++;
            }
            System.out.printf(Locale.ROOT,
                    "MATRIXGAME_SIMULATION_COMPLETE tick=%d/%d seed=%d world=%dx%d population=%d births=%d deaths=%d food=%d citadels=%d teamsWithCitadel=%d level2=%d level2Produced=%d%n",
                    world.tick, requestedTicks, seed, width, height, world.creatureCount(), world.births,
                    world.deaths, world.foodCollected, world.countType("BUILDING"), teamsWithCitadel,
                    level2, world.level2UnitsProduced);
            System.out.println("TEAM_POPULATION " + world.teamPopulationSummary());
            System.out.println(world.ecologyRoleSummary());
            System.out.println("TEAM_DIPLOMACY " + world.teamDiplomacySummary());
            System.out.println("REPORT_HTML " + output.toAbsolutePath());
        } catch (Exception exception) {
            System.err.println("MATRIXGAME_SIMULATION_ERROR: " + exception.getMessage());
            System.err.println("Usage: --simulate [ticks] [seed] [width] [height] [report.html]");
            System.exit(2);
        }
    }

    private static String buildSimulationHtmlReport(GameWorld world, int requestedTicks, long seed) {
        StringBuilder entities = new StringBuilder("[");
        boolean first = true;
        for (GameObject o : world.objects) {
            if (!o.alive || o.type.equals("WALL")) continue;
            if (!first) entities.append(',');
            first = false;
            entities.append("{\"id\":").append(jsonString(o.id))
                    .append(",\"type\":").append(jsonString(o.type))
                    .append(",\"name\":").append(jsonString(o.name))
                    .append(",\"x\":").append(o.x).append(",\"y\":").append(o.y)
                    .append(",\"team\":").append((int) o.value("team") + 1)
                    .append(",\"teamName\":").append(jsonString(teamName((int) o.value("team"))))
                    .append(",\"role\":").append(jsonString(o.type.equals("CREATURE")
                            ? ecologyRoleName(o.value("ecologyRole")) : o.type))
                    .append(",\"diet\":").append(String.format(Locale.ROOT, "%.3f", o.value("dietPreference")))
                    .append(",\"level\":").append((int) o.value("unitLevel"))
                    .append(",\"generation\":").append((int) o.value("generation"))
                    .append(",\"hp\":").append(String.format(Locale.ROOT, "%.2f", o.value("hp")))
                    .append(",\"energy\":").append(String.format(Locale.ROOT, "%.2f", o.value("energy")))
                    .append(",\"stored\":").append(String.format(Locale.ROOT, "%.2f", o.value("storedResources")))
                    .append(",\"cargo\":").append(String.format(Locale.ROOT, "%.2f", o.value("inventoryResources")))
                    .append(",\"color\":").append(jsonString(String.format(Locale.ROOT, "#%02x%02x%02x",
                            o.color.getRed(), o.color.getGreen(), o.color.getBlue())))
                    .append('}');
        }
        entities.append(']');

        StringBuilder history = new StringBuilder("[");
        for (int i = 0; i < world.populationHistory.size(); i++) {
            if (i > 0) history.append(',');
            int[] sample = world.populationHistory.get(i);
            history.append('[');
            for (int j = 0; j < sample.length; j++) {
                if (j > 0) history.append(',');
                history.append(sample[j]);
            }
            history.append(']');
        }
        history.append(']');

        int level2 = (int) world.objects.stream().filter(o -> o.alive && o.type.equals("CREATURE")
                && o.value("unitLevel") >= 2.0).count();
        int citadels = world.countType("BUILDING");
        int teamsWithCitadel = 0;
        for (int team = 0; team < TEAM_COUNT; team++) {
            final int teamId = team;
            if (world.objects.stream().anyMatch(o -> o.alive && o.type.equals("BUILDING")
                    && (int) o.value("team") == teamId)) teamsWithCitadel++;
        }

        return """
<!doctype html>
<html lang="de"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>Matrixgame v0.13.0 – Simulation Report</title>
<style>
:root{color-scheme:dark;font-family:Segoe UI,Arial,sans-serif;background:#08111d;color:#e8f0fa}
body{margin:0;padding:22px;background:linear-gradient(145deg,#0b1727,#060b12)}main{max-width:1500px;margin:auto}
h1{font-size:24px;margin:0 0 6px}p{color:#9fb0c4;margin:4px 0 18px}
.metrics{display:grid;grid-template-columns:repeat(auto-fit,minmax(130px,1fr));gap:10px;margin:16px 0}
.metric,.panel{background:#101e2e;border:1px solid #263c52;border-radius:12px;padding:14px}
.metric b{display:block;font-size:25px;color:#70d6b0}.metric span{font-size:12px;color:#9fb0c4}
.layout{display:grid;grid-template-columns:minmax(0,2fr) minmax(260px,1fr);gap:14px}
canvas{display:block;width:100%;background:#07101a;border:1px solid #29415a;border-radius:8px}
#world{height:auto;aspect-ratio:16/9}#population{height:230px}
.controls{display:flex;gap:12px;flex-wrap:wrap;align-items:center;margin:12px 0;color:#b8c7d9;font-size:13px}
button,select,input{accent-color:#59c5a5}button{background:#1b3047;color:#e8f0fa;border:1px solid #365575;border-radius:6px;padding:7px 12px;cursor:pointer}
label{display:flex;gap:5px;align-items:center}.legend{display:flex;gap:9px;flex-wrap:wrap;font-size:12px;margin:10px 0;color:#becbda}
.dot{display:inline-block;width:8px;height:8px;border-radius:50%;margin-right:4px}#tip{min-height:34px;color:#a8c7df;font-size:12px;margin-top:8px}
small{color:#8296ac}@media(max-width:900px){.layout{grid-template-columns:1fr}}
</style></head><body><main>
<h1>Matrixgame Universal Grid Lab v0.13.0</h1>
<p>Interaktiver Browser-Canvas-Bericht · Seed <b>SEED_VALUE</b> · Welt <b>WIDTH_VALUE × HEIGHT_VALUE</b> · Tick <b>TICK_VALUE / REQUESTED_VALUE</b></p>
<section class="metrics">
<div class="metric"><b>POP_VALUE</b><span>lebende Units</span></div><div class="metric"><b>BIRTH_VALUE</b><span>Geburten</span></div>
<div class="metric"><b>DEATH_VALUE</b><span>Todesfälle</span></div><div class="metric"><b>FOOD_VALUE</b><span>gesammelte Nahrung</span></div>
<div class="metric"><b>BUILDING_VALUE</b><span>Zitadellen</span></div><div class="metric"><b>LEVEL2_VALUE</b><span>lebende Level-2-Units</span></div>
<div class="metric"><b>TEAM_BUILDING_VALUE/6</b><span>Teams mit Zitadelle</span></div></section>
<div class="layout"><section class="panel"><h2>Weltkarte</h2>
<div class="controls"><label>Team <select id="team"><option value="0">Alle Teams</option><option>1</option><option>2</option><option>3</option><option>4</option><option>5</option><option>6</option></select></label>
<label><input type="checkbox" id="food" checked> Nahrung</label><label><input type="checkbox" id="units" checked> Units</label>
<label><input type="checkbox" id="buildings" checked> Zitadellen</label><label>Zoom <input id="zoom" type="range" min="1" max="5" value="1"></label>
<button id="fit">Ansicht einpassen</button></div>
<canvas id="world" width="1400" height="790"></canvas><div id="tip">Bewege die Maus über ein Objekt, um Details anzuzeigen.</div>
<div class="legend" id="legend"></div></section>
<section class="panel"><h2>Populationsentwicklung</h2><canvas id="population" width="620" height="300"></canvas>
<div class="legend" id="teamLegend"></div><h2>Simulation</h2>
<p>Die Karte zeigt den Endzustand. Die Kurve bildet die zuletzt gespeicherten Team-Populationen ab.</p>
<small>Headless Java-Simulation · keine externen JavaScript-Bibliotheken nötig.</small></section></div>
</main><script>
const worldData=ENTITY_DATA,populationData=HISTORY_DATA,worldWidth=WIDTH_VALUE,worldHeight=HEIGHT_VALUE;
const colors=['#46a5f5','#ee5e66','#56ca87','#be7deb','#f5be41','#41d2cd'];
const canvas=document.getElementById('world'),ctx=canvas.getContext('2d');let scale=1,offsetX=0,offsetY=0;const cellSize=7;
function fit(){scale=Math.min((canvas.width-30)/(worldWidth*cellSize),(canvas.height-30)/(worldHeight*cellSize));offsetX=(canvas.width-worldWidth*cellSize*scale)/2;offsetY=(canvas.height-worldHeight*cellSize*scale)/2;drawWorld()}
function visible(o){const team=+document.getElementById('team').value;if(team&&o.team!==team)return false;if(o.type==='FOOD'&&!document.getElementById('food').checked)return false;if(o.type==='CREATURE'&&!document.getElementById('units').checked)return false;if(o.type==='BUILDING'&&!document.getElementById('buildings').checked)return false;return true}
function hashChunk(x,y){let h=(x*374761393+y*668265263+20261116)|0;h=Math.imul(h^(h>>>13),1274126177);return (h^(h>>>16))>>>0}
function drawWorld(){ctx.clearRect(0,0,canvas.width,canvas.height);ctx.fillStyle='#050c14';ctx.fillRect(0,0,canvas.width,canvas.height);
const unit=cellSize*scale,wx0=Math.floor(-offsetX/unit)-1,wx1=Math.ceil((canvas.width-offsetX)/unit)+1,wy0=Math.floor(-offsetY/unit)-1,wy1=Math.ceil((canvas.height-offsetY)/unit)+1;
const biomes=['#0a1b25','#0e211d','#241c15','#171a2a','#101c2d'];
for(let cy=Math.floor(wy0/64);cy<=Math.floor(wy1/64);cy++)for(let cx=Math.floor(wx0/64);cx<=Math.floor(wx1/64);cx++){ctx.fillStyle=biomes[hashChunk(cx,cy)%biomes.length];ctx.fillRect(offsetX+cx*64*unit,offsetY+cy*64*unit,64*unit,64*unit);if(scale>0.45){ctx.strokeStyle='#455d7180';ctx.strokeRect(offsetX+cx*64*unit,offsetY+cy*64*unit,64*unit,64*unit)}}
ctx.strokeStyle='#1b3145';ctx.lineWidth=.7;const step=scale<.3?8:scale<.7?4:1;for(let x=Math.floor(wx0/step)*step;x<=wx1;x+=step){const sx=offsetX+x*unit;ctx.beginPath();ctx.moveTo(sx,0);ctx.lineTo(sx,canvas.height);ctx.stroke()}for(let y=Math.floor(wy0/step)*step;y<=wy1;y+=step){const sy=offsetY+y*unit;ctx.beginPath();ctx.moveTo(0,sy);ctx.lineTo(canvas.width,sy);ctx.stroke()}
ctx.save();ctx.translate(offsetX,offsetY);ctx.scale(scale,scale);
for(const o of worldData){if(!visible(o))continue;const x=o.x*cellSize,y=o.y*cellSize;if(o.type==='FOOD'){ctx.fillStyle='#73dc8e';ctx.beginPath();ctx.arc(x+3.5,y+3.5,2.1,0,Math.PI*2);ctx.fill()}else if(o.type==='BUILDING'){ctx.fillStyle=o.color;ctx.fillRect(x+.5,y+.5,6,6);ctx.strokeStyle='#ffe19a';ctx.strokeRect(x+.5,y+.5,6,6)}else if(o.type==='CREATURE'){ctx.fillStyle=o.color;ctx.beginPath();if(o.role==='HERBIVORE')ctx.rect(x+1,y+1,5,5);else if(o.role==='CARNIVORE'){ctx.moveTo(x+3.5,y);ctx.lineTo(x+7,y+3.5);ctx.lineTo(x+3.5,y+7);ctx.lineTo(x,y+3.5);ctx.closePath()}else if(o.role==='SCOUT'){ctx.moveTo(x+3.5,y);ctx.lineTo(x+7,y+7);ctx.lineTo(x,y+7);ctx.closePath()}else ctx.arc(x+3.5,y+3.5,o.level>=2?3.2:2.6,0,Math.PI*2);ctx.fill();if(o.level>=2){ctx.strokeStyle='#fff1b0';ctx.stroke()}if(scale>1.1){ctx.fillStyle='#07111a';ctx.font='bold 4px Segoe UI';ctx.fillText(({GATHERER:'G',HERBIVORE:'H',OMNIVORE:'O',CARNIVORE:'C',SCOUT:'S'})[o.role]||'?',x+2,y+5)}}}
ctx.restore();ctx.save();ctx.setLineDash([8,5]);ctx.strokeStyle='#8da9c0';ctx.lineWidth=2;ctx.strokeRect(offsetX,offsetY,worldWidth*unit,worldHeight*unit);ctx.restore()}
function drawPopulation(){const c=document.getElementById('population'),g=c.getContext('2d'),pad=34;g.clearRect(0,0,c.width,c.height);g.fillStyle='#0a1420';g.fillRect(0,0,c.width,c.height);if(!populationData.length)return;const max=Math.max(5,...populationData.map(a=>Math.max(...a.slice(1))));g.strokeStyle='#294057';g.fillStyle='#9caec2';g.font='11px Segoe UI';for(let i=0;i<=4;i++){const y=pad+(c.height-pad*1.5)*i/4;g.beginPath();g.moveTo(pad,y);g.lineTo(c.width-10,y);g.stroke();g.fillText(String(Math.round(max*(1-i/4))),4,y+4)}for(let team=0;team<6;team++){g.strokeStyle=colors[team];g.lineWidth=2;g.beginPath();populationData.forEach((a,i)=>{const x=pad+(c.width-pad-16)*i/Math.max(1,populationData.length-1),y=c.height-pad-(a[team+1]/max)*(c.height-pad*1.5);if(i===0)g.moveTo(x,y);else g.lineTo(x,y)});g.stroke()}}
function tipAt(e){const r=canvas.getBoundingClientRect(),x=(e.clientX-r.left)*canvas.width/r.width,y=(e.clientY-r.top)*canvas.height/r.height,wx=Math.floor((x-offsetX)/(scale*cellSize)),wy=Math.floor((y-offsetY)/(scale*cellSize));const o=worldData.find(v=>v.x===wx&&v.y===wy&&visible(v));document.getElementById('tip').textContent=o?(o.type+' '+o.id+' · Team '+o.teamName+' ('+o.team+') · Rolle '+o.role+' · Diet '+o.diet+' · Level '+o.level+' · Gen '+o.generation+' · HP '+o.hp+' · Energie '+o.energy+' · Biomasse '+o.cargo+' · Lager '+o.stored):('Frontier-Position ('+wx+', '+wy+')')}
for(const id of ['team','food','units','buildings'])document.getElementById(id).addEventListener('change',drawWorld);
document.getElementById('zoom').addEventListener('input',e=>{const z=+e.target.value;scale=Math.min((canvas.width-30)/(worldWidth*cellSize),(canvas.height-30)/(worldHeight*cellSize))*z;offsetX=(canvas.width-worldWidth*cellSize*scale)/2;offsetY=(canvas.height-worldHeight*cellSize*scale)/2;drawWorld()});
document.getElementById('fit').addEventListener('click',()=>{document.getElementById('zoom').value=1;fit()});canvas.addEventListener('mousemove',tipAt);
let dragging=false,lastX=0,lastY=0;canvas.addEventListener('pointerdown',e=>{dragging=true;lastX=e.clientX;lastY=e.clientY;canvas.setPointerCapture(e.pointerId)});canvas.addEventListener('pointermove',e=>{if(!dragging)return;offsetX+=e.clientX-lastX;offsetY+=e.clientY-lastY;lastX=e.clientX;lastY=e.clientY;drawWorld()});canvas.addEventListener('pointerup',()=>dragging=false);canvas.addEventListener('pointercancel',()=>dragging=false);
canvas.addEventListener('wheel',e=>{e.preventDefault();const r=canvas.getBoundingClientRect(),px=(e.clientX-r.left)*canvas.width/r.width,py=(e.clientY-r.top)*canvas.height/r.height,old=scale;scale=Math.max(.08,Math.min(4,scale*Math.pow(1.12,-e.deltaY/100)));const ratio=scale/old;offsetX=px-(px-offsetX)*ratio;offsetY=py-(py-offsetY)*ratio;document.getElementById('zoom').value=Math.max(1,Math.min(5,scale));drawWorld()},{passive:false});
document.getElementById('legend').innerHTML='<span>● Unit</span><span>■ Zitadelle</span><span>· Nahrung</span><span>Goldrand = Level 2</span>';
document.getElementById('teamLegend').innerHTML=colors.map((c,i)=>'<span><i class="dot" style="background:'+c+'"></i>Team '+(i+1)+'</span>').join('');fit();drawPopulation();
</script></body></html>
"""
                .replace("SEED_VALUE", Long.toString(seed))
                .replace("WIDTH_VALUE", Integer.toString(world.width))
                .replace("HEIGHT_VALUE", Integer.toString(world.height))
                .replace("TICK_VALUE", Integer.toString(world.tick))
                .replace("REQUESTED_VALUE", Integer.toString(requestedTicks))
                .replace("POP_VALUE", Integer.toString(world.creatureCount()))
                .replace("BIRTH_VALUE", Integer.toString(world.births))
                .replace("DEATH_VALUE", Integer.toString(world.deaths))
                .replace("FOOD_VALUE", Integer.toString(world.foodCollected))
                .replace("BUILDING_VALUE", Integer.toString(citadels))
                .replace("LEVEL2_VALUE", Integer.toString(level2))
                .replace("TEAM_BUILDING_VALUE", Integer.toString(teamsWithCitadel))
                .replace("ENTITY_DATA", entities.toString())
                .replace("HISTORY_DATA", history.toString());
    }

    private static String jsonString(String value) {
        StringBuilder result = new StringBuilder("\"");
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '\\' -> result.append("\\\\");
                case '"' -> result.append("\\\"");
                case '\n' -> result.append("\\n");
                case '\r' -> result.append("\\r");
                case '<' -> result.append("\\u003c");
                case '>' -> result.append("\\u003e");
                case '&' -> result.append("\\u0026");
                default -> result.append(c);
            }
        }
        return result.append('"').toString();
    }

    // ---------------------------------------------------------------------
    // 1) Universal action model
    // ---------------------------------------------------------------------

    enum Direction {
        UP(0, -1, "gridY", -1),
        DOWN(0, 1, "gridY", 1),
        LEFT(-1, 0, "gridX", -1),
        RIGHT(1, 0, "gridX", 1);

        final int dx;
        final int dy;
        final String variable;
        final int delta;

        Direction(int dx, int dy, String variable, int delta) {
            this.dx = dx;
            this.dy = dy;
            this.variable = variable;
            this.delta = delta;
        }
    }

    /** Human-selectable operation; Q/E cycles through these modes. */
    enum ActionMode {
        MOVE("MOVE", null), DIG("DIG", InteractionType.DIG), PUSH("PUSH", InteractionType.PUSH),
        ATTACK("ATTACK", InteractionType.ATTACK), COLLECT("COLLECT", InteractionType.COLLECT),
        DROP("DROP", InteractionType.DROP), BUILD("BUILD", InteractionType.BUILD),
        BUILD_DEPOT("BUILD_DEPOT", InteractionType.BUILD_DEPOT),
        DEPOSIT("DEPOSIT", InteractionType.DEPOSIT), PRODUCE("PRODUCE", InteractionType.PRODUCE),
        USE("USE", InteractionType.USE), REPRODUCE("REPRODUCE", InteractionType.REPRODUCE);
        final String label;
        final InteractionType interactionType;
        ActionMode(String label, InteractionType interactionType) {
            this.label = label;
            this.interactionType = interactionType;
        }
    }

    enum InteractionType { DIG, PUSH, ATTACK, COLLECT, DROP, BUILD, BUILD_DEPOT, DEPOSIT, PRODUCE, USE, REPRODUCE }

    enum Capability {
        MOVE, DIG, PUSH, ATTACK, COLLECT, DROP, BUILD, DEPOSIT, PRODUCE,
        DIGGABLE, PUSHABLE, ATTACKABLE, COLLECTABLE, STACKABLE, FALLS, REPRODUCE
    }

    /** Base operation; INTERACT is refined by a typed InteractionType. */
    enum ActionKind { MOVE, INTERACT, WAIT }

    record GameAction(ActionKind kind, Direction direction, InteractionType interactionType) {
        GameAction {
            Objects.requireNonNull(kind, "kind");
            if (kind == ActionKind.WAIT && (direction != null || interactionType != null))
                throw new IllegalArgumentException("WAIT has no direction or interaction type");
            if (kind == ActionKind.MOVE && (direction == null || interactionType != null))
                throw new IllegalArgumentException("MOVE requires a direction and no interaction type");
            if (kind == ActionKind.INTERACT && (direction == null || interactionType == null))
                throw new IllegalArgumentException("INTERACT requires direction and interaction type");
        }
        static GameAction move(Direction direction) {
            return new GameAction(ActionKind.MOVE, Objects.requireNonNull(direction), null);
        }
        static GameAction interact(Direction direction, InteractionType type) {
            return new GameAction(ActionKind.INTERACT, Objects.requireNonNull(direction), Objects.requireNonNull(type));
        }
        /** Compatibility convenience: generic USE, for custom registered interactions. */
        static GameAction interact(Direction direction) { return interact(direction, InteractionType.USE); }
        static GameAction waitAction() { return new GameAction(ActionKind.WAIT, null, null); }
        static GameAction fromMode(ActionMode mode, Direction direction) {
            return mode == ActionMode.MOVE ? move(direction) : interact(direction, mode.interactionType);
        }
        String key() {
            return kind == ActionKind.WAIT ? "WAIT"
                    : kind == ActionKind.MOVE ? "MOVE_" + direction
                    : interactionType + "_" + direction;
        }
        /** Fixed universal vocabulary: WAIT + four MOVE + eight directional interaction types. */
        static final int ACTION_SPACE_SIZE = 1 + 4 + 4 * InteractionType.values().length;
        static List<GameAction> allActionOptions() {
            List<GameAction> options = new ArrayList<>(ACTION_SPACE_SIZE);
            options.add(waitAction());
            for (Direction direction : Direction.values()) {
                options.add(move(direction));
                for (InteractionType type : InteractionType.values()) options.add(interact(direction, type));
            }
            return List.copyOf(options);
        }
    }

    /**
     * Heritable policy genome. Team identity and colour are intentionally not genes: they
     * remain stable across asexual cell division. Sensor genes shape INPUT; operation genes
     * shape action scores; mutationRate controls per-locus variation.
     */
    record Genome(
            double localSense,       // 0..1: cardinal adjacent-cell sensor activation
            double rowRange,         // 0 disables row scan; otherwise maximum |dx| on same y
            double columnRange,      // 0 disables column scan; otherwise maximum |dy| on same x
            double radiusRange,      // 0 disables Manhattan-radius sensor
            double unitSampling,     // 0..1: fraction of sensed units sampled
            double sensorNoise,      // 0..0.45: probability of missing a sensed object
            double foodSeek,         // operation weight: collect food / move toward food
            double preySeek,         // operation weight: approach and attack weaker opponents
            double threatAvoid,      // operation weight: avoid stronger opponents
            double reproductionDrive,// operation weight: reproduce when energy allows
            double exploration,      // operation weight: prefer open/unvisited-looking space
            double mutationRate) {   // per-locus mutation probability before global multiplier

        static Genome defaults() {
            return new Genome(0.8, 6.0, 6.0, 8.0, 0.85, 0.04,
                    1.0, 0.8, 0.9, 1.0, 0.35, 0.10);
        }

        static Genome random(Random random) {
            Objects.requireNonNull(random);
            return new Genome(
                    between(random, 0.35, 1.0),
                    between(random, 0.0, 10.0),
                    between(random, 0.0, 10.0),
                    between(random, 6.0, 12.0),
                    between(random, 0.35, 1.0),
                    between(random, 0.0, 0.12),
                    between(random, 0.55, 1.55),
                    between(random, 0.25, 1.45),
                    between(random, 0.25, 1.55),
                    between(random, 0.55, 1.55),
                    between(random, 0.05, 0.95),
                    between(random, 0.06, 0.14));
        }

        GenomeMutation mutate(Random random, double globalPressure) {
            Objects.requireNonNull(random);
            double rate = clamp(mutationRate * globalPressure, 0.0, 0.95);
            List<String> changed = new ArrayList<>();
            double local = mutateGene("localSense", localSense, 0.18, 0.0, 1.0, rate, random, changed);
            double row = mutateGene("rowRange", rowRange, 2.0, 0.0, 16.0, rate, random, changed);
            double column = mutateGene("columnRange", columnRange, 2.0, 0.0, 16.0, rate, random, changed);
            double radius = mutateGene("radiusRange", radiusRange, 2.0, 3.0, 18.0, rate, random, changed);
            double sampling = mutateGene("unitSampling", unitSampling, 0.15, 0.10, 1.0, rate, random, changed);
            double noise = mutateGene("sensorNoise", sensorNoise, 0.06, 0.0, 0.45, rate, random, changed);
            double food = mutateGene("foodSeek", foodSeek, 0.22, 0.0, 2.5, rate, random, changed);
            double prey = mutateGene("preySeek", preySeek, 0.22, 0.0, 2.5, rate, random, changed);
            double threat = mutateGene("threatAvoid", threatAvoid, 0.22, 0.0, 2.5, rate, random, changed);
            double reproduce = mutateGene("reproductionDrive", reproductionDrive, 0.22, 0.0, 2.5, rate, random, changed);
            double explore = mutateGene("exploration", exploration, 0.18, 0.0, 1.5, rate, random, changed);
            double nextMutationRate = mutateGene("mutationRate", mutationRate, 0.025, 0.01, 0.35, rate, random, changed);
            Genome child = new Genome(local, row, column, radius, sampling, noise, food, prey, threat,
                    reproduce, explore, nextMutationRate);
            return new GenomeMutation(child, List.copyOf(changed));
        }

        private static double mutateGene(String name, double value, double magnitude, double min, double max,
                                         double probability, Random random, List<String> changed) {
            if (random.nextDouble() >= probability) return value;
            double next = clamp(value + between(random, -magnitude, magnitude), min, max);
            if (Math.abs(next - value) > 1.0e-12) changed.add(name);
            return next;
        }

        private static double between(Random random, double min, double max) {
            return min + random.nextDouble() * (max - min);
        }

        private static double clamp(double value, double min, double max) {
            return Math.max(min, Math.min(max, value));
        }

        String sensorMode() {
            List<String> modes = new ArrayList<>();
            if (localSense >= 0.35) modes.add("LOCAL");
            if (rowRange >= 1.0) modes.add("ROW");
            if (columnRange >= 1.0) modes.add("COLUMN");
            if (radiusRange >= 1.0) modes.add("RADIUS");
            return modes.isEmpty() ? "BLIND" : String.join("+", modes);
        }

        String operationMode() {
            double[] weights = {foodSeek, preySeek, threatAvoid, reproductionDrive, exploration};
            String[] labels = {"FOOD", "PREY", "AVOID", "REPRODUCE", "EXPLORE"};
            int best = 0;
            for (int i = 1; i < weights.length; i++) if (weights[i] > weights[best]) best = i;
            return labels[best];
        }
    }

    record GenomeMutation(Genome genome, List<String> changedGenes) {
        GenomeMutation {
            Objects.requireNonNull(genome);
            changedGenes = List.copyOf(changedGenes);
        }
        int mutationCount() { return changedGenes.size(); }
        String summary() { return changedGenes.isEmpty() ? "keine" : String.join(",", changedGenes); }
    }

    interface ObjectController {
        GameAction chooseAction(Perception perception);
        String name();
    }

    interface InteractionRule {
        String apply(GameWorld world, GameObject actor, GameObject target, Direction direction);
    }

    record InteractionKey(String actorType, String targetType, InteractionType interactionType) { }

    static final class GameObject {
        final String id;
        final String type;
        final String name;
        final String glyph;
        final Color color;
        final boolean blocksMovement;
        final int initiative;
        final Map<String, Double> variables = new LinkedHashMap<>();
        final EnumSet<Capability> capabilities = EnumSet.noneOf(Capability.class);
        final Map<String, Double> learnedActionValues = new LinkedHashMap<>();
        final Map<String, Integer> learnedActionVisits = new LinkedHashMap<>();
        ObjectController controller;
        DecisionAlgorithm decisionAlgorithm;
        String parentId = "";
        Genome genome;
        int mutationEvents;
        String lastMutationSummary = "—";
        int lastPerceivedCount;
        int x;
        int y;
        boolean alive = true;

        GameObject(String id, String type, String name, String glyph, Color color,
                   int x, int y, boolean blocksMovement, int initiative, ObjectController controller) {
            this.id = id;
            this.type = type;
            this.name = name;
            this.glyph = glyph;
            this.color = color;
            this.x = x;
            this.y = y;
            this.blocksMovement = blocksMovement;
            this.initiative = initiative;
            this.controller = controller;
            this.decisionAlgorithm = new GreedyDecisionAlgorithm();
            configureDefaultCapabilities(type);
            variables.put("hp", 1.0);
            variables.put("maxHp", 1.0);
            variables.put("energy", 100.0);
            variables.put("motivation", 50.0);
            variables.put("cooperation", 50.0);
            variables.put("stress", 0.0);
            variables.put("score", 0.0);
            variables.put("inventoryGems", 0.0);
            variables.put("storedGems", 0.0);
            variables.put("storageCapacity", 0.0);
            variables.put("inventoryResources", 0.0);
            variables.put("storedResources", 0.0);
            variables.put("resourceCapacity", 0.0);
            variables.put("unitLevel", 1.0);
            variables.put("buildingLevel", 0.0);
            variables.put("buildingDivisions", 0.0);
            variables.put("resourcesDelivered", 0.0);
            variables.put("eliteUnitsProduced", 0.0);
            variables.put("attackable", 0.0);
            variables.put("attackDamage", 1.0);
            variables.put("diggable", 0.0);
            variables.put("pushable", 0.0);
            variables.put("stack", 1.0);
            variables.put("visionRange", 6.0);
            variables.put("team", 0.0);
            variables.put("generation", 0.0);
            variables.put("age", 0.0);
            variables.put("metabolism", 0.0);
            variables.put("aggression", 0.0);
            variables.put("foodEfficiency", 1.0);
            variables.put("reproductionThreshold", 0.0);
            variables.put("mutationRate", 0.08);
            variables.put("kills", 0.0);
            variables.put("fitness", 0.0);
            variables.put("mutationCount", 0.0);
            variables.put("foodValue", 3.5);
            variables.put("teamColorR", 128.0); variables.put("teamColorG", 128.0); variables.put("teamColorB", 128.0);
            variables.put("teamNameCode", -1.0);
            variables.put("dietPreference", 0.0); variables.put("plantIntake", 0.0);
            variables.put("preyIntake", 0.0); variables.put("ecologyRole", 2.0);
            variables.put("roleChanges", 0.0);
            if ("PLAYER".equals(type)) variables.put("attackable", 1.0);
            if ("DIRT".equals(type)) variables.put("diggable", 1.0);
            if ("ROCK".equals(type)) variables.put("pushable", 1.0);
            if ("GEM".equals(type)) variables.put("stack", 1.0);
            if ("HUNTER".equals(type) || "WANDERER".equals(type)) {
                variables.put("attackable", 1.0);
                variables.put("attackDamage", 20.0);
                variables.put("visionRange", 8.0);
            }
            syncPosition();
        }

        private void configureDefaultCapabilities(String objectType) {
            switch (objectType) {
                case "PLAYER" -> capabilities.addAll(EnumSet.of(Capability.MOVE, Capability.DIG,
                        Capability.PUSH, Capability.ATTACK, Capability.COLLECT, Capability.DROP, Capability.BUILD,
                        Capability.DEPOSIT, Capability.PRODUCE, Capability.ATTACKABLE));
                case "DIRT" -> capabilities.add(Capability.DIGGABLE);
                case "ROCK" -> capabilities.addAll(EnumSet.of(Capability.MOVE, Capability.PUSHABLE, Capability.FALLS));
                case "GEM" -> capabilities.addAll(EnumSet.of(Capability.COLLECTABLE, Capability.STACKABLE));
                case "HUNTER", "WANDERER" -> capabilities.addAll(EnumSet.of(Capability.MOVE,
                        Capability.ATTACK, Capability.COLLECT, Capability.BUILD, Capability.DEPOSIT,
                        Capability.PRODUCE, Capability.ATTACKABLE));
                case "CREATURE" -> capabilities.addAll(EnumSet.of(Capability.MOVE, Capability.ATTACK,
                        Capability.COLLECT, Capability.BUILD, Capability.DEPOSIT, Capability.PRODUCE,
                        Capability.ATTACKABLE, Capability.REPRODUCE));
                case "BRUISER" -> capabilities.addAll(EnumSet.of(Capability.MOVE, Capability.ATTACK,
                        Capability.COLLECT, Capability.BUILD, Capability.DEPOSIT, Capability.PRODUCE,
                        Capability.ATTACKABLE));
                case "FOOD" -> capabilities.addAll(EnumSet.of(Capability.COLLECTABLE, Capability.STACKABLE));
                case "BUILDING" -> capabilities.addAll(EnumSet.of(
                        Capability.PRODUCE, Capability.REPRODUCE, Capability.ATTACKABLE));
                default -> { }
            }
        }
        boolean has(Capability capability) { return capabilities.contains(capability); }
        void grantCapability(Capability capability) { capabilities.add(Objects.requireNonNull(capability)); }
        void revokeCapability(Capability capability) { capabilities.remove(Objects.requireNonNull(capability)); }
        double value(String key) { return variables.getOrDefault(key, 0.0); }
        void set(String key, double value) { variables.put(key, value); }
        void syncPosition() { set("gridX", x); set("gridY", y); }
        void learn(GameAction action, double reward) {
            String key = action.key();
            double oldValue = learnedActionValues.getOrDefault(key, 0.0);
            double alpha = 0.20;
            learnedActionValues.put(key, oldValue + alpha * (reward - oldValue));
            learnedActionVisits.merge(key, 1, Integer::sum);
        }
        List<GameAction> actionOptionsForTick() { return GameAction.allActionOptions(); }
    }

    record ObjectView(String id, String type, String name, int x, int y,
                      boolean blocksMovement, boolean alive, double hp,
                      Map<String, Double> variables, Set<Capability> capabilities,
                      Map<String, Double> learnedActionValues, Genome genome, int mutationEvents) {
        double value(String key) { return variables.getOrDefault(key, 0.0); }
        boolean has(Capability capability) { return capabilities.contains(capability); }
    }

    static final class WorldSnapshot {
        final int width;
        final int height;
        final int tick;
        final List<ObjectView> objects;
        final Map<String, ObjectView> byId;
        private final Map<Long, List<ObjectView>> byCell;

        WorldSnapshot(int width, int height, int tick, List<ObjectView> objects) {
            this.width = width;
            this.height = height;
            this.tick = tick;
            this.objects = List.copyOf(objects);
            Map<String, ObjectView> idIndex = new LinkedHashMap<>();
            Map<Long, List<ObjectView>> cellIndex = new HashMap<>();
            for (ObjectView object : objects) {
                idIndex.put(object.id(), object);
                if (object.alive()) {
                    cellIndex.computeIfAbsent(cellKey(object.x(), object.y()), ignored -> new ArrayList<>()).add(object);
                }
            }
            Map<Long, List<ObjectView>> frozenCells = new HashMap<>();
            cellIndex.forEach((key, value) -> frozenCells.put(key, List.copyOf(value)));
            this.byId = Collections.unmodifiableMap(idIndex);
            this.byCell = Collections.unmodifiableMap(frozenCells);
        }

        private static long cellKey(int x, int y) {
            return (((long) x) << 32) ^ (y & 0xffffffffL);
        }

        ObjectView get(String id) { return byId.get(id); }

        List<ObjectView> at(int x, int y) {
            return byCell.getOrDefault(cellKey(x, y), List.of());
        }

        void addCell(int x, int y, Map<String, ObjectView> destination) {
            for (ObjectView object : at(x, y)) destination.putIfAbsent(object.id(), object);
        }

        void addManhattan(int centerX, int centerY, int radius, Map<String, ObjectView> destination) {
            if (radius < 0) return;
            int minX = Math.max(-MAX_WORLD_COORDINATE, centerX - radius);
            int maxX = Math.min(MAX_WORLD_COORDINATE, centerX + radius);
            int minY = Math.max(-MAX_WORLD_COORDINATE, centerY - radius);
            int maxY = Math.min(MAX_WORLD_COORDINATE, centerY + radius);
            for (int y = minY; y <= maxY; y++) {
                int remaining = radius - Math.abs(y - centerY);
                for (int x = Math.max(minX, centerX - remaining);
                     x <= Math.min(maxX, centerX + remaining); x++) {
                    addCell(x, y, destination);
                }
            }
        }

        boolean isBlocked(int x, int y, String ignoreId) {
            for (ObjectView object : at(x, y)) {
                if (object.blocksMovement() && !object.id().equals(ignoreId)) return true;
            }
            return false;
        }
    }

    /**
     * Limited observation supplied to a GameObject controller. The simulation core keeps
     * the full world; the controller receives only objects inside its vision radius.
     */
    record Perception(ObjectView self, List<ObjectView> visibleObjects,
                      int worldWidth, int worldHeight, int visionRadius) {
        Perception {
            Objects.requireNonNull(self, "self");
            visibleObjects = List.copyOf(visibleObjects);
            if (visionRadius < 1) throw new IllegalArgumentException("visionRadius must be positive");
        }
        List<ObjectView> at(int x, int y) {
            return visibleObjects.stream().filter(o -> o.alive() && o.x() == x && o.y() == y).toList();
        }
        boolean isVisible(int x, int y) {
            long distance = Math.abs((long) x - self.x()) + Math.abs((long) y - self.y());
            return distance <= visionRadius;
        }
        boolean isBlocked(int x, int y, String ignoreId) {
            if (!isVisible(x, y)) return true;
            for (ObjectView object : at(x, y)) {
                if (object.blocksMovement() && !object.id().equals(ignoreId)) return true;
            }
            return false;
        }
    }

    /** Input to the decision operation: local perception, fixed vocabulary and legal-action mask. */
    record DecisionContext(Perception perception, ObjectView self,
                           List<GameAction> actionSpace, List<GameAction> legalOptions) {
        DecisionContext {
            Objects.requireNonNull(perception, "perception");
            Objects.requireNonNull(self, "self");
            if (!perception.self().id().equals(self.id()))
                throw new IllegalArgumentException("Perception and self must describe the same object");
            actionSpace = List.copyOf(actionSpace);
            legalOptions = List.copyOf(legalOptions);
            if (actionSpace.size() != GameAction.ACTION_SPACE_SIZE) throw new IllegalArgumentException("Canonical action space size mismatch");
            if (!actionSpace.containsAll(legalOptions)) throw new IllegalArgumentException("Legal options must belong to canonical action space");
        }
    }

    interface ActionEvaluator {
        double score(DecisionContext context, GameAction action);
        String name();
    }

    /** Selects one action from the same finite universal action vocabulary for every GameObject. */
    interface DecisionAlgorithm {
        GameAction chooseAction(DecisionContext context, ActionEvaluator evaluator);
        String name();
    }

    // ---------------------------------------------------------------------
    // 2) Generic world, tick loop, conflict resolution and interaction rules
    // ---------------------------------------------------------------------

    static final class GameWorld {
        final int width;
        final int height;
        final long seed;
        final List<GameObject> objects = new ArrayList<>();
        private final Map<Long, List<GameObject>> objectsByCell = new HashMap<>();
        private final Map<Long, List<GameObject>> objectsByChunk = new HashMap<>();
        private final Map<String, GameObject> objectsById = new HashMap<>();
        private final Map<String, Integer> typeCounts = new HashMap<>();
        private final Map<Long, List<GameObject>> dormantChunkObjects = new HashMap<>();
        final Set<Long> loadedChunkKeys = new HashSet<>();
        final Set<Long> proceduralChunkKeys = new HashSet<>();
        final Map<String, GameAction> queuedActions = new LinkedHashMap<>();
        final Set<String> humanControlledIds = new HashSet<>();
        final Map<InteractionKey, InteractionRule> interactionRules = new LinkedHashMap<>();
        final List<int[]> populationHistory = new ArrayList<>();
        final Deque<String> eventLog = new ArrayDeque<>();
        final Random environmentRandom;
        final double[][] teamRelations = new double[TEAM_COUNT][TEAM_COUNT];
        boolean evolutionMode;
        int births;
        int level2UnitsProduced;
        int deaths;
        int starvationDeaths;
        int combatDeaths;
        int foodCollected;
        int foodSpawned;
        int predationKills;
        int fruitsProduced;
        int fruitsHarvested;
        int habitatCareActions;
        int tick;
        int seasonIndex;
        double averageSoilMoisture;
        int score;
        int gemsCollected;
        int economyGemsCollected;
        int gemsRequired = 5;
        int nextId = 1;
        boolean gameOver;
        boolean won;
        boolean blueLineageChallengeEnabled;
        boolean randomEnemyDecision;
        double mutationPressure = 1.0;
        String message = "Wähle ein Objekt und sende pro Tick eine Aktion.";

        private GameWorld(long seed, int width, int height) {
            if (width < 8 || height < 8) throw new IllegalArgumentException("World must be at least 8x8");
            this.seed = seed;
            this.width = width;
            this.height = height;
            this.environmentRandom = new Random(seed ^ 0x51A7E5L);
            resetTeamRelations();
            registerDefaultRules();
        }

        private void logEvent(String category, String detail) {
            String entry = String.format(Locale.ROOT, "[TICK %d][%s] %s", tick, category, detail);
            eventLog.addLast(entry);
            while (eventLog.size() > 250) eventLog.removeFirst();
            System.out.println(entry);
        }

        static GameWorld createBoulderScenario(long seed, int width, int height) {
            GameWorld world = new GameWorld(seed, width, height);
            world.evolutionMode = false;
            world.reset();
            return world;
        }

        static GameWorld createEvolutionScenario(long seed, int width, int height) {
            GameWorld world = new GameWorld(seed, width, height);
            world.evolutionMode = true;
            world.reset();
            return world;
        }

        String firstControllableObjectId() {
            if (evolutionMode) {
                return objects.stream().filter(o -> o.alive && o.type.equals("CREATURE"))
                        .map(o -> o.id).findFirst().orElse("");
            }
            return getObject("player") != null ? "player" : "";
        }

        private void resetTeamRelations() {
            for (int a = 0; a < TEAM_COUNT; a++) {
                Arrays.fill(teamRelations[a], 0.0);
                teamRelations[a][a] = 1.0;
            }
            setTeamRelation(0, 1, -0.48); setTeamRelation(2, 3, -0.48); setTeamRelation(4, 5, -0.48);
            setTeamRelation(0, 3, 0.18); setTeamRelation(1, 4, 0.18); setTeamRelation(2, 5, 0.18);
        }
        private void setTeamRelation(int a, int b, double value) {
            if (a < 0 || a >= TEAM_COUNT || b < 0 || b >= TEAM_COUNT || a == b) return;
            double bounded = clamp(value, -1.0, 1.0);
            teamRelations[a][b] = bounded; teamRelations[b][a] = bounded;
        }
        double teamRelation(int observerTeam, int otherTeam) {
            if (observerTeam == otherTeam && observerTeam >= 0 && observerTeam < TEAM_COUNT) return 1.0;
            if (observerTeam < 0 || observerTeam >= TEAM_COUNT || otherTeam < 0 || otherTeam >= TEAM_COUNT) return 0.0;
            return teamRelations[observerTeam][otherTeam];
        }
        private void adjustTeamRelation(int actorTeam, int targetTeam, double delta) {
            if (actorTeam != targetTeam)
                setTeamRelation(actorTeam, targetTeam, teamRelation(actorTeam, targetTeam) + delta);
        }
        String teamDiplomacySummary() {
            StringJoiner result = new StringJoiner(" | ");
            for (int a = 0; a < TEAM_COUNT; a++) {
                StringJoiner row = new StringJoiner(",");
                for (int b = 0; b < TEAM_COUNT; b++) if (a != b)
                    row.add("T" + (b + 1) + ":" + relationName(teamRelation(a, b))
                            + "(" + String.format(Locale.ROOT, "%.2f", teamRelation(a, b)) + ")");
                result.add("T" + (a + 1) + "[" + row + "]");
            }
            return result.toString();
        }
        String ecologyRoleSummary() {
            int[] counts = new int[5];
            for (GameObject object : objects) if (object.alive && object.type.equals("CREATURE")) {
                int role = Math.max(0, Math.min(4, (int) Math.round(object.value("ecologyRole"))));
                counts[role]++;
            }
            return String.format(Locale.ROOT, "ROLES G:%d H:%d O:%d C:%d S:%d",
                    counts[0], counts[1], counts[2], counts[3], counts[4]);
        }

        int countType(String type) {
            return typeCounts.getOrDefault(type, 0);
        }

        int creatureCount() { return countType("CREATURE"); }

        int totalStoredGems() {
            return objects.stream().filter(object -> object.alive && object.type.equals("DEPOT"))
                    .mapToInt(object -> (int) object.value("storedGems")).sum();
        }

        int totalStoredBiomass() {
            return objects.stream().filter(object -> object.alive && object.type.equals("BUILDING"))
                    .mapToInt(object -> (int) object.value("storedResources")).sum();
        }

        int level2LiveCount() {
            return (int) objects.stream().filter(object -> object.alive && object.type.equals("CREATURE")
                    && object.value("unitLevel") >= 2.0).count();
        }

        GameObject placeCrystal(int x, int y, int stack) {
            if (!evolutionMode || !inside(x, y) || !objectsAt(x, y).isEmpty()) return null;
            GameObject crystal = object("placed-crystal", "GEM", "Edelsteinkristall", "◆",
                    new Color(45, 220, 245), x, y, false, 5, new IdleController());
            crystal.set("stack", Math.max(1, Math.min(9, stack)));
            crystal.set("resourceKind", 1.0);
            addObject(crystal);
            return crystal;
        }

        String economyHudSummary() {
            return String.format(Locale.ROOT,
                    "Kristalle:%d | Lager:%d | Depots:%d | Wächter:%d | Level-2:%d | Biomasse:%d",
                    economyGemsCollected, totalStoredGems(), countType("DEPOT"), countType("BRUISER"),
                    level2LiveCount(), totalStoredBiomass());
        }

        String currentSeasonName() { return SEASON_NAMES[Math.floorMod(seasonIndex, SEASON_NAMES.length)]; }

        private static long spatialCellKey(int x, int y) {
            return (((long) x) << 32) ^ (y & 0xffffffffL);
        }

        private void addActiveSpatialIndexes(GameObject object) {
            objectsByCell.computeIfAbsent(spatialCellKey(object.x, object.y), ignored -> new ArrayList<>()).add(object);
            int chunkX = Math.floorDiv(object.x, INFINITY_CHUNK_SIZE);
            int chunkY = Math.floorDiv(object.y, INFINITY_CHUNK_SIZE);
            objectsByChunk.computeIfAbsent(chunkKey(chunkX, chunkY), ignored -> new ArrayList<>()).add(object);
        }

        private void removeFromIndex(Map<Long, List<GameObject>> index, long key, GameObject object) {
            List<GameObject> bucket = index.get(key);
            if (bucket == null) return;
            bucket.remove(object);
            if (bucket.isEmpty()) index.remove(key);
        }

        private void removeActiveSpatialIndexes(GameObject object) {
            removeFromIndex(objectsByCell, spatialCellKey(object.x, object.y), object);
            int chunkX = Math.floorDiv(object.x, INFINITY_CHUNK_SIZE);
            int chunkY = Math.floorDiv(object.y, INFINITY_CHUNK_SIZE);
            removeFromIndex(objectsByChunk, chunkKey(chunkX, chunkY), object);
        }

        private void rebuildSpatialIndexes() {
            objectsByCell.clear();
            objectsByChunk.clear();
            objectsById.clear();
            typeCounts.clear();
            for (GameObject object : objects) {
                if (!object.alive) continue;
                objectsById.put(object.id, object);
                typeCounts.merge(object.type, 1, Integer::sum);
                addActiveSpatialIndexes(object);
            }
            for (List<GameObject> dormant : dormantChunkObjects.values()) {
                for (GameObject object : dormant) if (object.alive) {
                    objectsById.put(object.id, object);
                    typeCounts.merge(object.type, 1, Integer::sum);
                }
            }
        }

        boolean spatialIndexesConsistent() {
            Map<String, Integer> expectedTypes = new HashMap<>();
            Map<Long, Set<String>> expectedCells = new HashMap<>();
            Map<Long, Set<String>> expectedChunks = new HashMap<>();
            for (GameObject object : objects) {
                if (!object.alive) continue;
                expectedTypes.merge(object.type, 1, Integer::sum);
                expectedCells.computeIfAbsent(spatialCellKey(object.x, object.y), ignored -> new HashSet<>()).add(object.id);
                expectedChunks.computeIfAbsent(chunkKey(Math.floorDiv(object.x, INFINITY_CHUNK_SIZE),
                        Math.floorDiv(object.y, INFINITY_CHUNK_SIZE)), ignored -> new HashSet<>()).add(object.id);
                if (objectsById.get(object.id) != object) return false;
            }
            for (List<GameObject> dormant : dormantChunkObjects.values()) {
                for (GameObject object : dormant) if (object.alive) {
                    expectedTypes.merge(object.type, 1, Integer::sum);
                    if (objectsById.get(object.id) != object) return false;
                }
            }
            if (!expectedTypes.equals(typeCounts)
                    || objectsById.size() != expectedTypes.values().stream().mapToInt(Integer::intValue).sum())
                return false;
            if (objectsByCell.size() != expectedCells.size() || objectsByChunk.size() != expectedChunks.size())
                return false;
            for (Map.Entry<Long, Set<String>> entry : expectedCells.entrySet()) {
                Set<String> actual = new HashSet<>();
                for (GameObject object : objectsByCell.getOrDefault(entry.getKey(), List.of())) actual.add(object.id);
                if (!actual.equals(entry.getValue())) return false;
            }
            for (Map.Entry<Long, Set<String>> entry : expectedChunks.entrySet()) {
                Set<String> actual = new HashSet<>();
                for (GameObject object : objectsByChunk.getOrDefault(entry.getKey(), List.of())) actual.add(object.id);
                if (!actual.equals(entry.getValue())) return false;
            }
            return true;
        }

        List<GameObject> objectsInArea(int minX, int minY, int maxX, int maxY) {
            int firstX = Math.floorDiv(Math.min(minX, maxX), INFINITY_CHUNK_SIZE);
            int lastX = Math.floorDiv(Math.max(minX, maxX), INFINITY_CHUNK_SIZE);
            int firstY = Math.floorDiv(Math.min(minY, maxY), INFINITY_CHUNK_SIZE);
            int lastY = Math.floorDiv(Math.max(minY, maxY), INFINITY_CHUNK_SIZE);
            if ((long) (lastX - firstX + 1) * (lastY - firstY + 1) > MAX_CHUNKS_PER_VIEW) {
                int centerX = Math.floorDiv((minX + maxX) / 2, INFINITY_CHUNK_SIZE);
                int centerY = Math.floorDiv((minY + maxY) / 2, INFINITY_CHUNK_SIZE);
                firstX = centerX - 4; lastX = centerX + 4;
                firstY = centerY - 4; lastY = centerY + 4;
            }
            int lowX = Math.min(minX, maxX), highX = Math.max(minX, maxX);
            int lowY = Math.min(minY, maxY), highY = Math.max(minY, maxY);
            List<GameObject> visible = new ArrayList<>();
            for (int cy = firstY; cy <= lastY; cy++) for (int cx = firstX; cx <= lastX; cx++) {
                for (GameObject object : objectsByChunk.getOrDefault(chunkKey(cx, cy), List.of())) {
                    if (object.alive && object.x >= lowX && object.x <= highX
                            && object.y >= lowY && object.y <= highY) visible.add(object);
                }
            }
            return visible;
        }

        private void relocateObject(GameObject object, int newX, int newY) {
            if (object.x == newX && object.y == newY) return;
            removeActiveSpatialIndexes(object);
            object.x = newX;
            object.y = newY;
            object.syncPosition();
            addActiveSpatialIndexes(object);
        }

        int loadedChunkCount() { return loadedChunkKeys.size(); }
        int proceduralChunkCount() { return proceduralChunkKeys.size(); }
        int activeChunkCount() { return objectsByChunk.size(); }
        int dormantChunkCount() { return dormantChunkObjects.size(); }

        int habitatSpeciesDiversity() {
            Set<Integer> species = new HashSet<>();
            for (GameObject object : objects) {
                if (object.alive && Set.of("SEED", "PLANT", "TREE").contains(object.type))
                    species.add((int) Math.round(object.value("species")));
            }
            return species.size();
        }

        private boolean isStarterRegion(int x, int y) {
            return x >= 0 && y >= 0 && x < width && y < height;
        }

        private static long chunkKey(int chunkX, int chunkY) {
            return (((long) chunkX) << 32) ^ (chunkY & 0xffffffffL);
        }

        private static long chunkSeed(long worldSeed, int chunkX, int chunkY) {
            long z = worldSeed ^ ((long) chunkX * 0x9E3779B97F4A7C15L)
                    ^ ((long) chunkY * 0xC2B2AE3D27D4EB4FL);
            z ^= z >>> 30; z *= 0xBF58476D1CE4E5B9L;
            z ^= z >>> 27; z *= 0x94D049BB133111EBL;
            z ^= z >>> 31;
            return z;
        }

        private static int speciesIndex(GameObject object) {
            return Math.max(0, Math.min(HABITAT_SPECIES_NAMES.length - 1,
                    (int) Math.round(object.value("species"))));
        }

        int ensureChunksAround(int minX, int minY, int maxX, int maxY) {
            if (!evolutionMode) return 0;
            int firstX = Math.floorDiv(Math.min(minX, maxX), INFINITY_CHUNK_SIZE);
            int lastX = Math.floorDiv(Math.max(minX, maxX), INFINITY_CHUNK_SIZE);
            int firstY = Math.floorDiv(Math.min(minY, maxY), INFINITY_CHUNK_SIZE);
            int lastY = Math.floorDiv(Math.max(minY, maxY), INFINITY_CHUNK_SIZE);
            long requested = (long) (lastX - firstX + 1) * (lastY - firstY + 1);
            if (requested > MAX_CHUNKS_PER_VIEW) {
                int centerX = Math.floorDiv((minX + maxX) / 2, INFINITY_CHUNK_SIZE);
                int centerY = Math.floorDiv((minY + maxY) / 2, INFINITY_CHUNK_SIZE);
                int radius = 4;
                firstX = centerX - radius; lastX = centerX + radius;
                firstY = centerY - radius; lastY = centerY + radius;
            }
            int before = proceduralChunkKeys.size();
            for (int cy = firstY; cy <= lastY; cy++) {
                for (int cx = firstX; cx <= lastX; cx++) {
                    long key = chunkKey(cx, cy);
                    loadedChunkKeys.add(key);
                    List<GameObject> sleeping = dormantChunkObjects.remove(key);
                    if (sleeping != null) {
                        for (GameObject object : sleeping) {
                            if (!object.alive) continue;
                            objects.add(object);
                            addActiveSpatialIndexes(object);
                        }
                    } else {
                        generateProceduralChunk(cx, cy);
                    }
                }
            }
            return proceduralChunkKeys.size() - before;
        }

        int trimInactiveChunks(int minX, int minY, int maxX, int maxY) {
            if (!evolutionMode) return 0;
            int firstX = Math.floorDiv(Math.min(minX, maxX), INFINITY_CHUNK_SIZE);
            int lastX = Math.floorDiv(Math.max(minX, maxX), INFINITY_CHUNK_SIZE);
            int firstY = Math.floorDiv(Math.min(minY, maxY), INFINITY_CHUNK_SIZE);
            int lastY = Math.floorDiv(Math.max(minY, maxY), INFINITY_CHUNK_SIZE);
            if ((long) (lastX - firstX + 1) * (lastY - firstY + 1) > MAX_CHUNKS_PER_VIEW) {
                int centerX = Math.floorDiv((minX + maxX) / 2, INFINITY_CHUNK_SIZE);
                int centerY = Math.floorDiv((minY + maxY) / 2, INFINITY_CHUNK_SIZE);
                firstX = centerX - 4; lastX = centerX + 4;
                firstY = centerY - 4; lastY = centerY + 4;
            }
            Set<Long> keep = new HashSet<>();
            for (int cy = firstY; cy <= lastY; cy++)
                for (int cx = firstX; cx <= lastX; cx++) keep.add(chunkKey(cx, cy));
            for (GameObject object : objects) {
                if (object.alive && Set.of("CREATURE", "BUILDING", "DEPOT", "HUNTER", "WANDERER", "BRUISER", "PLAYER")
                        .contains(object.type)) {
                    keep.add(chunkKey(Math.floorDiv(object.x, INFINITY_CHUNK_SIZE),
                            Math.floorDiv(object.y, INFINITY_CHUNK_SIZE)));
                }
            }
            int trimmed = 0;
            for (long key : new HashSet<>(objectsByChunk.keySet())) {
                if (keep.contains(key)) continue;
                List<GameObject> bucket = objectsByChunk.get(key);
                if (bucket == null || bucket.isEmpty()) continue;
                List<GameObject> sleeping = new ArrayList<>(bucket);
                for (GameObject object : sleeping) {
                    objects.remove(object);
                    removeActiveSpatialIndexes(object);
                }
                dormantChunkObjects.put(key, sleeping);
                trimmed++;
            }
            return trimmed;
        }

        private int[] randomFreeCellInChunk(Random random, int chunkX, int chunkY) {
            long originX = (long) chunkX * INFINITY_CHUNK_SIZE;
            long originY = (long) chunkY * INFINITY_CHUNK_SIZE;
            for (int attempt = 0; attempt < 160; attempt++) {
                long candidateX = originX + random.nextInt(INFINITY_CHUNK_SIZE);
                long candidateY = originY + random.nextInt(INFINITY_CHUNK_SIZE);
                if (candidateX < -MAX_WORLD_COORDINATE || candidateX > MAX_WORLD_COORDINATE
                        || candidateY < -MAX_WORLD_COORDINATE || candidateY > MAX_WORLD_COORDINATE) continue;
                int x = (int) candidateX, y = (int) candidateY;
                if (isStarterRegion(x, y) || !objectsAt(x, y).isEmpty()) continue;
                return new int[]{x, y};
            }
            return null;
        }

        private void generateProceduralChunk(int chunkX, int chunkY) {
            if (Math.abs((long) chunkX) > MAX_WORLD_COORDINATE / INFINITY_CHUNK_SIZE
                    || Math.abs((long) chunkY) > MAX_WORLD_COORDINATE / INFINITY_CHUNK_SIZE) return;
            long key = chunkKey(chunkX, chunkY);
            loadedChunkKeys.add(key);
            if (!proceduralChunkKeys.add(key)) return;

            Random random = new Random(chunkSeed(seed, chunkX, chunkY));
            int biome = WorldCanvas.frontierBiomeIndex(seed, chunkX, chunkY);
            int speciesBase = switch (biome) {
                case 0 -> 0;
                case 1 -> 1;
                case 2 -> 5;
                case 3 -> 2;
                default -> 4;
            };
            int waterSources = biome == 2 ? 3 : biome == 4 ? 1 : 2;
            List<GameObject> waterNodes = new ArrayList<>();
            for (int i = 0; i < waterSources; i++) {
                int[] position = randomFreeCellInChunk(random, chunkX, chunkY);
                if (position == null) continue;
                GameObject water = object("chunk-water", "WATER", "Quellwasser", "≈",
                        new Color(65, 165, 235), position[0], position[1], false, 1, new IdleController());
                water.set("moisture", 10.0 + random.nextInt(11));
                water.set("soilMoisture", 1.0);
                water.set("biome", biome);
                addObject(water);
                waterNodes.add(water);
            }
            int seedOrdinal = 0;
            for (GameObject water : waterNodes) {
                int[] position = freeNeighborInChunk(random, chunkX, chunkY, water.x, water.y);
                if (position != null) addHabitatSeed(position[0], position[1],
                        Math.floorMod(speciesBase + seedOrdinal++, 6), "chunk-seed");
            }
            for (int i = 0; i < 3; i++) {
                int[] position = randomFreeCellInChunk(random, chunkX, chunkY);
                if (position != null) addHabitatSeed(position[0], position[1],
                        Math.floorMod(speciesBase + i + 2, 6), "chunk-seed");
            }
            for (int i = 0; i < 6; i++) {
                int[] position = randomFreeCellInChunk(random, chunkX, chunkY);
                if (position == null) continue;
                int species = Math.floorMod(speciesBase + i, HABITAT_SPECIES_NAMES.length);
                boolean mature = i >= 3;
                String type = mature ? "TREE" : "PLANT";
                GameObject flora = object("chunk-flora", type,
                        HABITAT_SPECIES_NAMES[species], HABITAT_SPECIES_GLYPHS[species],
                        HABITAT_SPECIES_COLORS[species], position[0], position[1],
                        false, 1, new IdleController());
                flora.set("species", species);
                flora.set("biome", biome);
                flora.set("age", mature ? HABITAT_MATURITY_TICKS[species] : random.nextInt(5));
                flora.set("fruitTimer", mature ? random.nextInt(HABITAT_FRUIT_INTERVALS[species]) : 0.0);
                flora.set("soilMoisture", BIOME_MOISTURE[biome]);
                flora.set("soilNutrients", 0.75 + random.nextDouble() * 0.20);
                addObject(flora);
            }
            // Explored chunks contain useful crystals as well as a living habitat.
            for (int i = 0, nodes = 2 + random.nextInt(3); i < nodes; i++) {
                int[] position = randomFreeCellInChunk(random, chunkX, chunkY);
                if (position == null) continue;
                GameObject gem = object("chunk-gem", "GEM", "Edelsteinkristall", "◆",
                        new Color(48, 210, 232), position[0], position[1], false, 5, new IdleController());
                gem.set("stack", 1.0 + random.nextInt(3));
                gem.set("resourceKind", 1.0);
                addObject(gem);
            }
        }

        private int[] freeNeighborInChunk(Random random, int chunkX, int chunkY, int x, int y) {
            int start = random.nextInt(Direction.values().length);
            for (int i = 0; i < Direction.values().length; i++) {
                Direction direction = Direction.values()[(start + i) % Direction.values().length];
                int nx = x + direction.dx, ny = y + direction.dy;
                if (Math.floorDiv(nx, INFINITY_CHUNK_SIZE) != chunkX
                        || Math.floorDiv(ny, INFINITY_CHUNK_SIZE) != chunkY
                        || !inside(nx, ny) || isStarterRegion(nx, ny) || !objectsAt(nx, ny).isEmpty()) continue;
                return new int[]{nx, ny};
            }
            return null;
        }

        private GameObject addHabitatSeed(int x, int y, int species, String prefix) {
            int index = Math.floorMod(species, HABITAT_SPECIES_NAMES.length);
            GameObject seedObject = object(prefix, "SEED", HABITAT_SPECIES_NAMES[index] + " – Samen",
                    HABITAT_SPECIES_GLYPHS[index], HABITAT_SPECIES_COLORS[index],
                    x, y, false, 1, new IdleController());
            seedObject.set("species", index);
            seedObject.set("growth", 0.0);
            seedObject.set("age", 0.0);
            seedObject.set("wetTicks", 0.0);
            seedObject.set("soilMoisture", BIOME_MOISTURE[Math.floorMod(
                    WorldCanvas.frontierBiomeIndex(seed, Math.floorDiv(x, INFINITY_CHUNK_SIZE),
                            Math.floorDiv(y, INFINITY_CHUNK_SIZE)), BIOME_MOISTURE.length)]);
            seedObject.set("soilNutrients", 0.75);
            addObject(seedObject);
            return seedObject;
        }

        private void markStarterChunks() {
            int lastX = Math.floorDiv(width - 1, INFINITY_CHUNK_SIZE);
            int lastY = Math.floorDiv(height - 1, INFINITY_CHUNK_SIZE);
            for (int cy = 0; cy <= lastY; cy++)
                for (int cx = 0; cx <= lastX; cx++) loadedChunkKeys.add(chunkKey(cx, cy));
        }

        int maxGeneration() {
            int max = 0;
            for (GameObject object : objects) if (object.alive && object.type.equals("CREATURE"))
                max = Math.max(max, (int) object.value("generation"));
            return max;
        }

        int teamMaxGeneration(int team) {
            int max = 0;
            for (GameObject object : objects) {
                if (object.alive && object.type.equals("CREATURE") && (int) object.value("team") == team)
                    max = Math.max(max, (int) object.value("generation"));
            }
            return max;
        }

        String blueLineageObjective() {
            int population = teamPopulationCount(0);
            int generation = teamMaxGeneration(0);
            if (population >= 12 && generation >= 8) return "ZIEL ERREICHT: Blaue Linie stabil (12+ Units, Gen 8+)";
            return String.format(Locale.ROOT, "LEVELZIEL BLAU: Pop %d/12 | Generation %d/8", population, generation);
        }

        int teamPopulationCount(int team) {
            int count = 0;
            for (GameObject object : objects)
                if (object.alive && object.type.equals("CREATURE") && (int) object.value("team") == team) count++;
            return count;
        }

        String teamPopulationSummary() {
            int[] counts = new int[TEAM_COUNT];
            for (GameObject object : objects) {
                if (object.alive && object.type.equals("CREATURE")) {
                    int team = (int) object.value("team");
                    if (team >= 0 && team < counts.length) counts[team]++;
                }
            }
            StringJoiner summary = new StringJoiner(" ");
            for (int i = 0; i < counts.length; i++) summary.add("T" + (i + 1) + ":" + counts[i]);
            return summary.toString();
        }

        String genomePopulationSummary() {
            List<GameObject> cells = objects.stream()
                    .filter(o -> o.alive && o.type.equals("CREATURE") && o.genome != null).toList();
            if (cells.isEmpty()) return "Keine lebenden Genome";
            double food = cells.stream().mapToDouble(o -> o.genome.foodSeek()).average().orElse(0.0);
            double prey = cells.stream().mapToDouble(o -> o.genome.preySeek()).average().orElse(0.0);
            double avoid = cells.stream().mapToDouble(o -> o.genome.threatAvoid()).average().orElse(0.0);
            double radius = cells.stream().mapToDouble(o -> o.genome.radiusRange()).average().orElse(0.0);
            double mutate = cells.stream().mapToDouble(o -> o.genome.mutationRate()).average().orElse(0.0);
            double fitness = cells.stream().mapToDouble(o -> o.value("fitness")).average().orElse(0.0);
            long local = cells.stream().filter(o -> o.genome.localSense() >= 0.35).count();
            long row = cells.stream().filter(o -> o.genome.rowRange() >= 1.0).count();
            long column = cells.stream().filter(o -> o.genome.columnRange() >= 1.0).count();
            long radial = cells.stream().filter(o -> o.genome.radiusRange() >= 1.0).count();
            long diversity = cells.stream().map(o -> o.genome).distinct().count();
            return String.format(Locale.ROOT,
                    "GENOME n=%d unique=%d | Sensor L/R/C/D=%d/%d/%d/%d | mean R=%.1f food=%.2f prey=%.2f avoid=%.2f mut=%.1f%% fit=%.2f",
                    cells.size(), diversity, local, row, column, radial, radius, food, prey, avoid, mutate * 100.0, fitness);
        }

        void recordPopulationSample() {
            if (!evolutionMode) return;
            int[] sample = new int[TEAM_COUNT + 1];
            sample[0] = tick;
            for (GameObject object : objects) {
                if (!object.alive || !object.type.equals("CREATURE")) continue;
                int team = (int) object.value("team");
                if (team >= 0 && team < TEAM_COUNT) sample[team + 1]++;
            }
            populationHistory.add(sample);
            if (populationHistory.size() > 240) populationHistory.remove(0);
        }

        void reset() {
            if (evolutionMode) resetEvolution();
            else resetBoulder();
        }

        private void resetBoulder() {
            objects.clear();
            objectsByCell.clear();
            objectsByChunk.clear();
            objectsById.clear();
            typeCounts.clear();
            dormantChunkObjects.clear();
            loadedChunkKeys.clear();
            proceduralChunkKeys.clear();
            queuedActions.clear();
            humanControlledIds.clear();
            populationHistory.clear();
            eventLog.clear();
            environmentRandom.setSeed(seed ^ 0x51A7E5L);
            births = level2UnitsProduced = deaths = starvationDeaths = combatDeaths = foodCollected = foodSpawned = predationKills = 0;
            tick = 0;
            score = 0;
            gemsCollected = 0;
            economyGemsCollected = 0;
            gameOver = false;
            won = false;
            randomEnemyDecision = false;
            nextId = 1;
            message = "Sammle Edelsteine, interagiere mit Objekten und erreiche den Ausgang.";
            Random random = new Random(seed);

            // Boundary walls and diggable soil are ordinary GameObjects too.
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    boolean border = x == 0 || y == 0 || x == width - 1 || y == height - 1;
                    if (border) addObject(object("wall", "WALL", "Grenze", "■", new Color(82, 100, 118), x, y, true, 0, new IdleController()));
                    else if (random.nextDouble() < 0.34) addObject(object("dirt", "DIRT", "Erde", "▪", new Color(139, 88, 53), x, y, true, 0, new IdleController()));
                }
            }

            GameObject player = objectWithStats("player", "PLAYER", "Spieler", "●", new Color(255, 213, 74),
                    1, 1, true, 100, new IdleController(), 100, 100);
            humanControlledIds.add("player");
            player.set("motivation", 85.0);
            player.set("cooperation", 65.0);
            player.set("stress", 5.0);
            player.set("inventoryGems", 0.0);
            player.set("attackDamage", 1.0);
            addObject(player);
            clearCell(1, 1);

            for (int i = 0; i < 27; i++) {
                int[] p = randomFreeCell(random, 2, width - 3, 2, height - 3);
                if (p != null) addObject(object("rock", "ROCK", "Felsen", "●", new Color(160, 174, 190), p[0], p[1], true, 70, new GravityController()));
            }
            for (int i = 0; i < 15; i++) {
                int[] p = randomFreeCell(random, 2, width - 3, 2, height - 3);
                if (p != null) addObject(object("gem", "GEM", "Edelstein", "◆", new Color(40, 205, 220), p[0], p[1], false, 5, new IdleController()));
            }
            clearCell(1, 2); clearCell(1, 3); clearCell(2, 1); clearCell(3, 1); clearCell(4, 1);
            clearCell(width - 2, height - 2);
            addObject(object("exit", "EXIT", "Ausgang", "▣", new Color(72, 176, 104),
                    width - 2, height - 2, false, 1, new IdleController()));
            clearCell(width - 3, 1);
            GameObject initialHunter = object("hunter", "HUNTER", "Hybrid-Verfolger", "◆",
                    new Color(234, 85, 93), width - 3, 1, true, 60, new HybridHunterController(6));
            initialHunter.set("team", 1.0);
            initialHunter.set("hp", 3.0);
            initialHunter.set("maxHp", 3.0);
            addObject(initialHunter);
            message = "Szenario bereit: 49 feste Aktionen je Objekt. Q/E wechseln die 12 Modi. C=BUILD_DEPOT, X=DEPOSIT, Z=PRODUCE.";
        }

        private void resetEvolution() {
            objects.clear();
            objectsByCell.clear();
            objectsByChunk.clear();
            objectsById.clear();
            typeCounts.clear();
            dormantChunkObjects.clear();
            loadedChunkKeys.clear();
            proceduralChunkKeys.clear();
            queuedActions.clear();
            humanControlledIds.clear();
            populationHistory.clear();
            eventLog.clear();
            environmentRandom.setSeed(seed ^ 0x51A7E5L);
            tick = score = gemsCollected = economyGemsCollected = births = level2UnitsProduced = deaths = starvationDeaths = combatDeaths = foodCollected = foodSpawned = predationKills = 0;
            fruitsProduced = fruitsHarvested = habitatCareActions = 0;
            seasonIndex = 0;
            averageSoilMoisture = 0.0;
            gameOver = false;
            won = false;
            blueLineageChallengeEnabled = false;
            randomEnemyDecision = false;
            nextId = 1;
            message = "OFFENE BIOSPHÄRE: Sechs Völker bauen ihre Siedlungen, sammeln Nahrung und Kristalle, liefern Ressourcen und entwickeln sich weiter.";
            Random random = new Random(seed);

            // Larger arena: walls are ordinary objects; open cells form the ecosystem.
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    if (x > 0 && y > 0 && x < width - 1 && y < height - 1
                            && random.nextDouble() < 0.035) {
                        addObject(object("dirt", "DIRT", "Felsboden", "▪", new Color(91, 76, 63),
                                x, y, true, 0, new IdleController()));
                    }
                }
            }

            Color[] teamColors = TEAM_PALETTE;
            resetTeamRelations();
            int[][] zones = {
                    {6, 6}, {width / 2, 6}, {width - 7, 6},
                    {6, height - 7}, {width / 2, height - 7}, {width - 7, height - 7}
            };
            for (int team = 0; team < teamColors.length; team++) {
                for (int i = 0; i < START_UNITS_PER_TEAM; i++) {
                    int[] pos = randomFreeCell(random,
                            Math.max(1, zones[team][0] - 3), Math.min(width - 2, zones[team][0] + 3),
                            Math.max(1, zones[team][1] - 3), Math.min(height - 2, zones[team][1] + 3));
                    if (pos == null) continue;
                    GameObject cell = createCreature("cell", "CREATURE", "Zelle Team " + (team + 1),
                            teamColors[team], pos[0], pos[1], team, 0, "", random,
                            i == 0 ? 30.0 : 10.0); // one reserve-funded founding specialist per team
                    if (i == 1) cell.set("dietPreference", 0.62); // a deliberate founding carnivore
                    else if (i == 2) cell.set("dietPreference", -0.48); // a plant specialist
                    cell.set("ecologyRole", initialEcologyRole(cell));
                    addObject(cell);
                }
            }
            // Spawn 960 shared starting resources, plus a fair 18-resource local starter patch per team.
            spawnFood(960);
            for (int team = 0; team < zones.length; team++) {
                spawnFoodPatch(zones[team][0], zones[team][1], 18, 14, random);
                spawnGemPatch(zones[team][0], zones[team][1], 14, 18, random);
            }
            spawnStarterHabitat();
            spawnDiverseStarterEcology(random);
            markStarterChunks();
            recordPopulationSample();
            message = "LEVEL 1 – BLAUE LINIE: 12 lebende blaue Units UND mindestens eine lebende blaue Gen-8-Unit. Blaue Auslöschung = Niederlage.";
        }

        private GameObject createCreature(String prefix, String type, String name, Color color,
                                          int x, int y, int team, int generation, String parentId,
                                          Random random, double energy) {
            GameObject cell = object(prefix, type, name, "●", color, x, y, true, 40, new EvolutionController());
            cell.parentId = parentId == null ? "" : parentId;
            cell.set("team", team);
            cell.set("teamColorR", color.getRed()); cell.set("teamColorG", color.getGreen());
            cell.set("teamColorB", color.getBlue()); cell.set("teamNameCode", team);
            cell.set("dietPreference", random.nextDouble() * 1.44 - 0.72);
            cell.set("plantIntake", 0.05); cell.set("preyIntake", 0.05);
            cell.set("generation", generation);
            cell.set("energy", energy);
            cell.set("hp", 3.0);
            cell.set("maxHp", 3.0);
            cell.set("metabolism", 0.035 + random.nextDouble() * 0.025);
            cell.set("aggression", 0.25 + random.nextDouble() * 0.65);
            cell.set("foodEfficiency", 0.85 + random.nextDouble() * 0.30);
            cell.set("attackDamage", 0.8 + random.nextDouble() * 0.9);
            cell.set("reproductionThreshold", 12.0 + random.nextDouble() * 2.0);
            cell.set("mutationRate", 0.10);
            cell.genome = Genome.random(random);
            cell.set("visionRange", cell.genome.radiusRange());
            cell.set("food", energy);
            cell.set("age", 0.0);
            cell.set("ecologyRole", initialEcologyRole(cell));
            cell.set("kills", 0.0);
            cell.decisionAlgorithm = new AdaptiveSoftmaxDecisionAlgorithm(0.03, 0.55,
                    seed ^ cell.id.hashCode() ^ (long) x * 31L ^ y);
            return cell;
        }

        void spawnFood(int amount) {
            Random random = evolutionMode ? environmentRandom : new Random(seed + tick + amount);
            int spawned = 0;
            for (int i = 0; i < amount; i++) {
                if (evolutionMode && countType("FOOD") >= MAX_FOOD) break;
                int[] pos = randomFreeCell(random, 1, width - 2, 1, height - 2);
                if (pos == null) break;
                GameObject food = object("food", "FOOD", "Nahrung", "✦", new Color(105, 230, 120),
                        pos[0], pos[1], false, 1, new IdleController());
                food.set("stack", 1.0);
                food.set("foodValue", 3.5);
                addObject(food);
                spawned++;
            }
            foodSpawned += spawned;
            if (spawned > 0) message = "Nahrung erzeugt: +" + spawned + " Ressourcen.";
        }

        private void spawnFoodPatch(int centerX, int centerY, int amount, int radius, Random random) {
            for (int i = 0; i < amount && countType("FOOD") < MAX_FOOD; i++) {
                int[] pos = randomFreeCell(random,
                        Math.max(1, centerX - radius), Math.min(width - 2, centerX + radius),
                        Math.max(1, centerY - radius), Math.min(height - 2, centerY + radius));
                if (pos == null) break;
                GameObject food = object("food", "FOOD", "Nahrung", "✦", new Color(105, 230, 120),
                        pos[0], pos[1], false, 1, new IdleController());
                food.set("stack", 1.0);
                food.set("foodValue", 3.5);
                addObject(food);
                foodSpawned++;
            }
        }

        /** Each team receives a nearby crystal vein so settlement logistics can start immediately. */
        private void spawnGemPatch(int centerX, int centerY, int amount, int radius, Random random) {
            for (int i = 0; i < amount; i++) {
                int[] pos = randomFreeCell(random,
                        Math.max(1, centerX - radius), Math.min(width - 2, centerX + radius),
                        Math.max(1, centerY - radius), Math.min(height - 2, centerY + radius));
                if (pos == null) break;
                GameObject gem = object("gem-vein", "GEM", "Edelsteinkristall", "◆",
                        new Color(48, 210, 232), pos[0], pos[1], false, 5, new IdleController());
                gem.set("stack", 1.0);
                gem.set("resourceKind", 1.0);
                addObject(gem);
            }
        }

        private void regenerateFood() {
            if (!evolutionMode || countType("FOOD") >= MAX_FOOD) return;
            // Five independent attempts per tick maintain a broad stochastic food field.
            for (int i = 0; i < 5; i++) {
                if (environmentRandom.nextDouble() < 0.38) spawnFood(1);
                if (countType("FOOD") >= MAX_FOOD) break;
            }
        }

        private void spawnStarterHabitat() {
            int centreX = width / 2;
            int centreY = height / 2;
            for (int radius = 0; radius <= 14; radius++) {
                for (int dy = -radius; dy <= radius; dy++) {
                    for (int dx = -radius; dx <= radius; dx++) {
                        if (Math.abs(dx) + Math.abs(dy) != radius) continue;
                        int wx = centreX + dx, wy = centreY + dy;
                        if (!inside(wx, wy) || !objectsAt(wx, wy).isEmpty()) continue;
                        for (Direction direction : Direction.values()) {
                            int sx = wx + direction.dx, sy = wy + direction.dy;
                            if (!inside(sx, sy) || !objectsAt(sx, sy).isEmpty()) continue;
                            GameObject water = object("habitat-water", "WATER", "Wasserquelle", "≈",
                                    new Color(65, 165, 235), wx, wy, false, 1, new IdleController());
                            water.set("moisture", 10.0);
                            addObject(water);
                            GameObject seed = object("habitat-seed", "SEED", "Startkeimling", "♧",
                                    new Color(208, 168, 93), sx, sy, false, 1, new IdleController());
                            seed.set("growth", 0.0);
                            seed.set("age", 0.0);
                            seed.set("soilMoisture", 0.78);
                            seed.set("soilNutrients", 0.85);
                            addObject(seed);
                            message = "EVOLUTION QUEST: Wasserquelle und Keimling sind in der Startregion. "
                                    + "E pflegt einen benachbarten Samen; AUTO lässt die KI mitspielen.";
                            return;
                        }
                    }
                }
            }
            message = "EVOLUTION: Kein freies Feld für das Start-Habitat gefunden.";
        }

        private boolean hasAdjacentHabitatType(GameObject source, String type) {
            for (Direction direction : Direction.values()) {
                if (objectsAt(source.x + direction.dx, source.y + direction.dy).stream()
                        .anyMatch(object -> object.type.equals(type))) return true;
            }
            return false;
        }

        private void spawnDiverseStarterEcology(Random random) {
            int centreX = width / 2;
            int centreY = height / 2;
            for (int species = 0; species < HABITAT_SPECIES_NAMES.length; species++) {
                int[] position = randomFreeCell(random,
                        Math.max(2, centreX - 24), Math.min(width - 3, centreX + 24),
                        Math.max(2, centreY - 18), Math.min(height - 3, centreY + 18));
                if (position == null) continue;
                boolean mature = species >= 2;
                GameObject flora = object("starter-flora", mature ? "TREE" : "PLANT",
                        HABITAT_SPECIES_NAMES[species], HABITAT_SPECIES_GLYPHS[species],
                        HABITAT_SPECIES_COLORS[species], position[0], position[1],
                        false, 1, new IdleController());
                flora.set("species", species);
                flora.set("biome", 0.0);
                flora.set("age", mature ? HABITAT_MATURITY_TICKS[species] : random.nextInt(4));
                flora.set("fruitTimer", mature ? random.nextInt(HABITAT_FRUIT_INTERVALS[species]) : 0.0);
                flora.set("soilMoisture", BIOME_MOISTURE[0]);
                flora.set("soilNutrients", 0.85);
                addObject(flora);
            }
            message = "START-HABITAT: Sechs Pflanzenarten sind vorhanden. Erkunde weitere Biome und beobachte ihre Anpassung.";
        }

        private static int biomeIndex(GameObject object) {
            return Math.max(0, Math.min(BIOME_MOISTURE.length - 1,
                    (int) Math.round(object.value("biome"))));
        }

        private double moistureNeed(GameObject object) {
            return SPECIES_MOISTURE_NEED[speciesIndex(object)];
        }

        private void updateSeasonalClimate() {
            seasonIndex = Math.floorMod(tick / SEASON_LENGTH_TICKS, SEASON_NAMES.length);
            if (tick % CLIMATE_UPDATE_INTERVAL != 0) return;
            double moistureTotal = 0.0;
            int moistureSamples = 0;
            for (GameObject object : objects) {
                if (!object.alive || !Set.of("SEED", "PLANT", "TREE").contains(object.type)) continue;
                int biome = biomeIndex(object);
                double baseline = BIOME_MOISTURE[biome];
                double previous = object.value("soilMoisture");
                if (previous <= 0.0) previous = baseline;
                boolean nearWater = hasAdjacentHabitatType(object, "WATER");
                double rainfall = baseline * SEASON_RAIN[seasonIndex] * 0.26;
                double waterRecharge = nearWater ? 0.16 : 0.0;
                double moisture = clamp(previous * 0.72 + rainfall + waterRecharge, 0.0, 1.0);
                double nutrients = object.value("soilNutrients");
                if (nutrients <= 0.0) nutrients = 0.75;
                double nutrientUse = object.type.equals("TREE") ? 0.0022
                        : object.type.equals("PLANT") ? 0.0012 : 0.0003;
                nutrients = clamp(nutrients + 0.0010 - nutrientUse, 0.05, 1.0);
                object.set("soilMoisture", moisture);
                object.set("soilNutrients", nutrients);
                moistureTotal += moisture;
                moistureSamples++;
            }
            averageSoilMoisture = moistureSamples == 0 ? 0.0 : moistureTotal / moistureSamples;
        }

        private void updateHabitatLifeCycle() {
            for (GameObject object : new ArrayList<>(objects)) {
                if (!object.alive) continue;
                int species = speciesIndex(object);
                double moisture = object.value("soilMoisture");
                if (moisture <= 0.0) moisture = BIOME_MOISTURE[biomeIndex(object)];
                double moistureFactor = clamp((moisture - 0.08) / 0.62, 0.20, 1.0);
                if (object.type.equals("SEED")) {
                    if (moisture >= moistureNeed(object)) {
                        double wetTicks = object.value("wetTicks") + 1.0;
                        if (wetTicks >= HABITAT_GERMINATION_TICKS[species]) {
                            object.set("growth", Math.min(3.0, object.value("growth") + 1.0));
                            wetTicks = 0.0;
                        }
                        object.set("wetTicks", wetTicks);
                    }
                    if (object.value("growth") >= 3.0) {
                        int x = object.x, y = object.y;
                        removeObject(object);
                        GameObject plant = this.object("habitat-plant", "PLANT",
                                HABITAT_SPECIES_NAMES[species], HABITAT_SPECIES_GLYPHS[species],
                                HABITAT_SPECIES_COLORS[species], x, y, false, 1, new IdleController());
                        plant.set("species", species);
                        plant.set("biome", object.value("biome"));
                        plant.set("soilMoisture", object.value("soilMoisture"));
                        plant.set("soilNutrients", object.value("soilNutrients") > 0.0
                                ? object.value("soilNutrients") : 0.75);
                        plant.set("age", 0.0);
                        plant.set("fruitTimer", 0.0);
                        addObject(plant);
                        message = "HABITAT: " + HABITAT_SPECIES_NAMES[species] + " ist gekeimt!";
                    }
                } else if (object.type.equals("PLANT")) {
                    double growthRate = SEASON_GROWTH[seasonIndex] * moistureFactor;
                    object.set("age", object.value("age") + growthRate);
                    if (object.value("age") >= HABITAT_MATURITY_TICKS[species]) {
                        int x = object.x, y = object.y;
                        removeObject(object);
                        GameObject tree = this.object("habitat-tree", "TREE",
                                HABITAT_SPECIES_NAMES[species], HABITAT_SPECIES_GLYPHS[species],
                                HABITAT_SPECIES_COLORS[species], x, y, false, 1, new IdleController());
                        tree.set("species", species);
                        tree.set("biome", object.value("biome"));
                        tree.set("soilMoisture", object.value("soilMoisture"));
                        tree.set("soilNutrients", object.value("soilNutrients"));
                        tree.set("age", 0.0);
                        tree.set("fruitTimer", 0.0);
                        addObject(tree);
                        message = "HABITAT: " + HABITAT_SPECIES_NAMES[species] + " ist ausgewachsen.";
                    }
                } else if (object.type.equals("TREE")) {
                    double growthRate = SEASON_GROWTH[seasonIndex] * moistureFactor;
                    object.set("age", object.value("age") + growthRate);
                    object.set("fruitTimer", object.value("fruitTimer") + growthRate);
                    if (object.value("soilNutrients") < 0.15) continue;
                    if (object.value("fruitTimer") >= HABITAT_FRUIT_INTERVALS[species]) {
                        object.set("fruitTimer", 0.0);
                        spawnTreeFruit(object);
                    }
                }
            }
        }

        private void spawnTreeFruit(GameObject tree) {
            if (countType("FOOD") >= MAX_FOOD) return;
            int species = speciesIndex(tree);
            for (Direction direction : Direction.values()) {
                int x = tree.x + direction.dx, y = tree.y + direction.dy;
                if (!inside(x, y) || !objectsAt(x, y).isEmpty()) continue;
                GameObject fruit = object("tree-fruit", "FOOD",
                        "Frucht: " + HABITAT_SPECIES_NAMES[species], "✿",
                        HABITAT_SPECIES_COLORS[species], x, y, false, 1, new IdleController());
                fruit.set("stack", 1.0);
                fruit.set("foodValue", HABITAT_FRUIT_VALUES[species]
                        * (0.70 + 0.30 * clamp(tree.value("soilNutrients"), 0.0, 1.0)));
                fruit.set("plantFruit", 1.0);
                fruit.set("species", species);
                fruit.set("soilNutrients", tree.value("soilNutrients"));
                addObject(fruit);
                fruitsProduced++;
                return;
            }
        }

        private int initialEcologyRole(GameObject cell) {
            double diet = cell.value("dietPreference");
            Genome genes = cell.genome == null ? Genome.defaults() : cell.genome;
            if (diet <= -0.55) return 1;
            if (diet >= 0.30) return 3;
            if (genes.exploration() > Math.max(genes.foodSeek(), genes.preySeek()) + 0.15) return 4;
            if (genes.foodSeek() >= genes.preySeek()) return 0;
            return 2;
        }
        private void adaptEcologicalRole(GameObject cell) {
            double plant = cell.value("plantIntake") * 0.985;
            double prey = cell.value("preyIntake") * 0.985;
            cell.set("plantIntake", plant); cell.set("preyIntake", prey);
            double signal = (prey - plant) / (plant + prey + 0.50);
            cell.set("dietPreference", clamp(cell.value("dietPreference") * 0.975 + signal * 0.025, -1.0, 1.0));
            int nextRole = initialEcologyRole(cell);
            if ((int) Math.round(cell.value("ecologyRole")) != nextRole) {
                cell.set("roleChanges", cell.value("roleChanges") + 1.0);
                cell.set("ecologyRole", nextRole);
            }
        }
        private void updateEvolutionLifeCycle() {
            if (!evolutionMode) return;
            for (GameObject cell : new ArrayList<>(objects)) {
                if (!cell.alive || !cell.type.equals("CREATURE")) continue;
                cell.set("age", cell.value("age") + 1.0);
                adaptEcologicalRole(cell);
                // A small survival contribution makes sustained viability measurable.
                cell.set("fitness", cell.value("fitness") + 0.01 + Math.max(0.0, cell.value("energy")) * 0.0005);
                double upkeep = cell.value("metabolism");
                cell.set("energy", cell.value("energy") - upkeep);
                cell.set("food", cell.value("energy"));
                if (cell.value("energy") <= 0.0) {
                    logEvent("STARVATION", cell.id + " [Team " + ((int) cell.value("team") + 1)
                            + ", Gen " + (int) cell.value("generation") + "] verhungert bei ("
                            + cell.x + "," + cell.y + "); Energie=" + cell.value("energy"));
                    removeObject(cell);
                    deaths++;
                    starvationDeaths++;
                }
            }
        }

        private void evaluateBlueLevelOutcome() {
            if (!evolutionMode || gameOver || !blueLineageChallengeEnabled) return;
            int bluePopulation = teamPopulationCount(0);
            int blueGeneration = teamMaxGeneration(0);
            if (bluePopulation >= 12 && blueGeneration >= 8) {
                gameOver = true;
                won = true;
                message = "SIEG! Blaue Linie stabilisiert: mindestens 12 lebende Units und Generation 8 erreicht.";
            } else if (bluePopulation == 0) {
                gameOver = true;
                won = false;
                message = "NIEDERLAGE: Die blaue Linie ist ausgestorben. Neustart (R) für einen neuen Versuch.";
            }
        }

        private String divide(GameObject parent, Direction direction) {
            if (!evolutionMode || !parent.type.equals("CREATURE")) return "REPRODUCE: Nur Zellen können sich teilen.";
            if (creatureCount() >= MAX_EVOLUTION_POPULATION) return "REPRODUCE: Populationslimit von " + MAX_EVOLUTION_POPULATION + " erreicht.";
            double threshold = parent.value("reproductionThreshold");
            if (parent.value("energy") < threshold * CREATURE_REPRODUCTION_RESERVE_MULTIPLIER)
                return "REPRODUCE: Teilung benötigt 1,6× Schwellenenergie als Sicherheitsreserve.";
            int x = parent.x + direction.dx;
            int y = parent.y + direction.dy;
            if (!isCompletelyEmpty(x, y, parent.id)) return "REPRODUCE: Nachbarfeld ist nicht frei.";

            double transfer = threshold * CREATURE_OFFSPRING_TRANSFER_FRACTION;
            parent.set("energy", parent.value("energy") - transfer);
            parent.set("food", parent.value("energy"));
            Random mutationRandom = environmentRandom;
            double mutationRate = clamp(parent.value("mutationRate"), 0.0, 1.0);
            GameObject child = object("cell", "CREATURE", parent.name + " – Nachkomme", "●", parent.color,
                    x, y, true, 40, new EvolutionController());
            child.parentId = parent.id;
            int team = (int) parent.value("team");
            int generation = (int) parent.value("generation") + 1;
            child.set("team", team);
            child.set("teamColorR", parent.color.getRed()); child.set("teamColorG", parent.color.getGreen());
            child.set("teamColorB", parent.color.getBlue()); child.set("teamNameCode", team);
            child.set("dietPreference", mutate(parent.value("dietPreference"), 0.10, -1.0, 1.0,
                    mutationRate, mutationRandom));
            child.set("plantIntake", parent.value("plantIntake") * 0.50);
            child.set("preyIntake", parent.value("preyIntake") * 0.50);
            child.set("generation", generation);
            child.set("unitLevel", parent.value("unitLevel"));
            child.set("energy", transfer);
            child.set("food", transfer);
            double inheritedLevel = Math.max(1.0, parent.value("unitLevel"));
            child.set("hp", inheritedLevel >= 2.0 ? 9.0 : 3.0);
            child.set("maxHp", inheritedLevel >= 2.0 ? 9.0 : 3.0);
            child.set("age", 0.0);
            child.set("kills", 0.0);
            child.set("mutationRate", parent.value("mutationRate"));
            Genome parentGenome = parent.genome == null ? Genome.defaults() : parent.genome;
            GenomeMutation genomeMutation = parentGenome.mutate(mutationRandom, mutationPressure);
            child.genome = genomeMutation.genome();
            child.mutationEvents = parent.mutationEvents + genomeMutation.mutationCount();
            child.lastMutationSummary = genomeMutation.summary();
            child.set("mutationCount", genomeMutation.mutationCount());
            child.set("fitness", 0.0);
            child.set("visionRange", child.genome.radiusRange());
            child.set("metabolism", mutate(parent.value("metabolism"), 0.008, 0.012, 0.10, mutationRate, mutationRandom));
            child.set("aggression", mutate(parent.value("aggression"), 0.08, 0.0, 1.0, mutationRate, mutationRandom));
            child.set("foodEfficiency", mutate(parent.value("foodEfficiency"), 0.05, 0.65, 1.45, mutationRate, mutationRandom));
            child.set("attackDamage", mutate(parent.value("attackDamage"), 0.18, 0.4,
                    inheritedLevel >= 2.0 ? 4.5 : 2.5, mutationRate, mutationRandom));
            child.set("reproductionThreshold", mutate(parent.value("reproductionThreshold"), 0.8,
                    inheritedLevel >= 2.0 ? 14.0 : 8.0, inheritedLevel >= 2.0 ? 24.0 : 18.0,
                    mutationRate, mutationRandom));
            child.set("visionRange", Math.rint(mutate(parent.value("visionRange"), 1.0, 3.0, 14.0, mutationRate, mutationRandom)));
            child.set("ecologyRole", initialEcologyRole(child));
            child.decisionAlgorithm = new AdaptiveSoftmaxDecisionAlgorithm(0.03, 0.55,
                    seed ^ child.id.hashCode() ^ tick);
            addObject(child);
            births++;
            parent.set("fitness", parent.value("fitness") + 1.0);
            message = String.format(Locale.ROOT,
                    "ZELLTEILUNG: %s → %s | Team %d | Gen %d | %d Gen-Mutationen [%s] | Sensor %s | Policy %s",
                    parent.id, child.id, team + 1, generation, genomeMutation.mutationCount(),
                    genomeMutation.summary(), child.genome.sensorMode(), child.genome.operationMode());
            return message;
        }

        private double mutate(double value, double magnitude, double min, double max,
                              double mutationRate, Random random) {
            if (random.nextDouble() >= mutationRate) return value;
            return clamp(value + (random.nextDouble() * 2.0 - 1.0) * magnitude, min, max);
        }

        private int[] randomFreeCell(Random random, int minX, int maxX, int minY, int maxY) {
            for (int attempt = 0; attempt < 300; attempt++) {
                int x = minX + random.nextInt(Math.max(1, maxX - minX + 1));
                int y = minY + random.nextInt(Math.max(1, maxY - minY + 1));
                if (objectsAt(x, y).isEmpty()) return new int[]{x, y};
            }
            return null;
        }

        private void clearCell(int x, int y) {
            for (GameObject object : objectsAt(x, y)) {
                if ("DIRT".equals(object.type) || "ROCK".equals(object.type) || "GEM".equals(object.type))
                    removeObject(object);
            }
        }

        private GameObject object(String idPrefix, String type, String name, String glyph, Color color,
                                  int x, int y, boolean blocks, int initiative, ObjectController controller) {
            String id = idPrefix + "-" + String.format(Locale.ROOT, "%04d", nextId++);
            GameObject created = new GameObject(id, type, name, glyph, color, x, y, blocks, initiative, controller);
            if (type.equals("HUNTER") || type.equals("WANDERER")) created.decisionAlgorithm = newEnemyAlgorithm(created);
            return created;
        }

        private GameObject objectWithStats(String id, String type, String name, String glyph, Color color,
                                           int x, int y, boolean blocks, int initiative,
                                           ObjectController controller, double hp, double energy) {
            GameObject object = new GameObject(id, type, name, glyph, color, x, y, blocks, initiative, controller);
            object.set("hp", hp);
            object.set("maxHp", hp);
            object.set("energy", energy);
            return object;
        }

        private DecisionAlgorithm newEnemyAlgorithm(GameObject object) {
            long objectSeed = seed ^ object.id.hashCode() ^ tick;
            return randomEnemyDecision
                    ? new RandomLegalDecisionAlgorithm(objectSeed)
                    : new AdaptiveSoftmaxDecisionAlgorithm(0.10, 0.80, objectSeed);
        }

        void addObject(GameObject object) {
            if (objectsById.containsKey(object.id)) throw new IllegalArgumentException("Duplicate GameObject id: " + object.id);
            if (!inside(object.x, object.y)) throw new IllegalArgumentException("Object outside world: " + object.id);
            objects.add(object);
            object.syncPosition();
            objectsById.put(object.id, object);
            typeCounts.merge(object.type, 1, Integer::sum);
            addActiveSpatialIndexes(object);
        }

        GameObject getObject(String id) {
            GameObject object = objectsById.get(id);
            return object != null && object.alive ? object : null;
        }

        List<GameObject> objectsAt(int x, int y) {
            List<GameObject> found = new ArrayList<>(objectsByCell.getOrDefault(spatialCellKey(x, y), List.of()));
            long chunk = chunkKey(Math.floorDiv(x, INFINITY_CHUNK_SIZE),
                    Math.floorDiv(y, INFINITY_CHUNK_SIZE));
            for (GameObject object : dormantChunkObjects.getOrDefault(chunk, List.of())) {
                if (object.alive && object.x == x && object.y == y) found.add(object);
            }
            return found;
        }

        boolean isBlocked(int x, int y, String ignoreId) {
            if (!inside(x, y)) return true;
            for (GameObject object : objectsAt(x, y)) {
                if (object.alive && object.blocksMovement && !object.id.equals(ignoreId)) return true;
            }
            return false;
        }

        boolean isCompletelyEmpty(int x, int y, String ignoreId) {
            if (!inside(x, y)) return false;
            for (GameObject object : objectsAt(x, y)) {
                if (object.alive && !object.id.equals(ignoreId)) return false;
            }
            return true;
        }

        boolean inside(int x, int y) {
            if (!evolutionMode) return x >= 0 && y >= 0 && x < width && y < height;
            return Math.abs((long) x) <= MAX_WORLD_COORDINATE
                    && Math.abs((long) y) <= MAX_WORLD_COORDINATE;
        }

        void submitAction(String objectId, GameAction action) {
            if (getObject(objectId) == null) return;
            queuedActions.put(objectId, Objects.requireNonNull(action));
        }

        void setHumanControlled(String objectId, boolean humanControlled) {
            if (getObject(objectId) == null) return;
            if (humanControlled) humanControlledIds.add(objectId);
            else humanControlledIds.remove(objectId);
        }

        boolean isHumanControlled(String objectId) {
            return humanControlledIds.contains(objectId) && getObject(objectId) != null;
        }

        WorldSnapshot snapshot() {
            List<ObjectView> views = new ArrayList<>();
            for (GameObject object : objects) {
                if (!object.alive) continue;
                Map<String, Double> visibleVariables = new LinkedHashMap<>(object.variables);
                int team = (int) object.value("team");
                if (isTeamEntity(object)) {
                    Color identity = teamColor(team);
                    visibleVariables.put("teamColorR", (double) identity.getRed());
                    visibleVariables.put("teamColorG", (double) identity.getGreen());
                    visibleVariables.put("teamColorB", (double) identity.getBlue());
                    visibleVariables.put("teamNameCode", (double) team);
                }
                views.add(new ObjectView(object.id, object.type, object.name, object.x, object.y,
                        object.blocksMovement, object.alive, object.value("hp"),
                        Collections.unmodifiableMap(visibleVariables),
                        Collections.unmodifiableSet(EnumSet.copyOf(object.capabilities)),
                        Collections.unmodifiableMap(new LinkedHashMap<>(object.learnedActionValues)),
                        object.genome, object.mutationEvents));
            }
            return new WorldSnapshot(width, height, tick, views);
        }

        private boolean isTeamEntity(GameObject object) {
            return object.type.equals("CREATURE") || object.type.equals("BUILDING")
                    || object.type.equals("DEPOT") || object.type.equals("HUNTER") || object.type.equals("WANDERER")
                    || object.type.equals("BRUISER") || object.type.equals("PLAYER");
        }

        DecisionContext decisionContext(GameObject object, WorldSnapshot snapshot) {
            ObjectView self = snapshot.get(object.id);
            if (self == null) throw new IllegalArgumentException("Object is absent from snapshot: " + object.id);
            List<GameAction> all = GameAction.allActionOptions();
            List<GameAction> legal = new ArrayList<>();
            for (GameAction action : all) {
                if (action.kind() == ActionKind.WAIT) {
                    legal.add(action);
                } else if (action.kind() == ActionKind.MOVE) {
                    int nx = self.x() + action.direction().dx;
                    int ny = self.y() + action.direction().dy;
                    if (self.has(Capability.MOVE) && !snapshot.isBlocked(nx, ny, self.id())) legal.add(action);
                } else {
                    int nx = self.x() + action.direction().dx;
                    int ny = self.y() + action.direction().dy;
                    List<ObjectView> nearby = snapshot.at(nx, ny);
                    ObjectView target = nearby.stream()
                            .max(Comparator.comparing(ObjectView::blocksMovement)).orElse(null);
                    String targetType = target == null ? "EMPTY" : target.type();
                    InteractionKey key = new InteractionKey(self.type(), targetType, action.interactionType());
                    boolean hasRule = interactionRules.containsKey(key)
                            || interactionRules.containsKey(new InteractionKey("*", targetType, action.interactionType()))
                            || interactionRules.containsKey(new InteractionKey("*", "*", action.interactionType()));
                    if (hasRule && isInteractionAvailable(snapshot, self, target, nx, ny,
                                    action.direction(), action.interactionType())) {
                        legal.add(action);
                    }
                }
            }
            Genome genome = object.type.equals("CREATURE") && object.genome != null ? object.genome : null;
            int visionRadius = genome == null
                    ? (int) Math.max(1.0, Math.min(64.0, self.value("visionRange")))
                    : (int) Math.max(1.0, Math.min(64.0, Math.max(Math.max(genome.radiusRange(), genome.rowRange()), genome.columnRange())));
            // Query only the cells covered by this genome's sensor geometry. This avoids
            // scanning every wall, terrain tile and resource for every living cell each tick.
            Map<String, ObjectView> candidates = new LinkedHashMap<>();
            if (genome == null) {
                snapshot.addManhattan(self.x(), self.y(), visionRadius, candidates);
            } else {
                if (genome.localSense() >= 0.35) {
                    for (Direction direction : Direction.values())
                        snapshot.addCell(self.x() + direction.dx, self.y() + direction.dy, candidates);
                    snapshot.addCell(self.x(), self.y(), candidates);
                }
                int rowRange = (int) Math.floor(genome.rowRange());
                if (rowRange >= 1) {
                    for (int x = Math.max(-MAX_WORLD_COORDINATE, self.x() - rowRange);
                         x <= Math.min(MAX_WORLD_COORDINATE, self.x() + rowRange); x++)
                        snapshot.addCell(x, self.y(), candidates);
                }
                int columnRange = (int) Math.floor(genome.columnRange());
                if (columnRange >= 1) {
                    for (int y = Math.max(-MAX_WORLD_COORDINATE, self.y() - columnRange);
                         y <= Math.min(MAX_WORLD_COORDINATE, self.y() + columnRange); y++)
                        snapshot.addCell(self.x(), y, candidates);
                }
                int radialRange = (int) Math.floor(genome.radiusRange());
                if (radialRange >= 1) snapshot.addManhattan(self.x(), self.y(), radialRange, candidates);
            }
            List<ObjectView> visible = new ArrayList<>();
            for (ObjectView view : candidates.values()) {
                if (view.id().equals(self.id())) continue;
                boolean sensed = true;
                if (genome != null && (view.type().equals("CREATURE") || view.type().equals("HUNTER")
                        || view.type().equals("WANDERER"))) {
                    sensed = stableSample(seed, tick, object.id, view.id(), 1) <= genome.unitSampling();
                }
                if (sensed && genome != null && genome.sensorNoise() > 0.0) {
                    sensed = stableSample(seed, tick, object.id, view.id(), 2) >= genome.sensorNoise();
                }
                if (sensed) {
                    Map<String, Double> perceivedVariables = new LinkedHashMap<>(view.variables());
                    if (isTeamEntity(object) && view.value("teamNameCode") >= 0.0) {
                        double relation = teamRelation((int) self.value("team"), (int) view.value("team"));
                        perceivedVariables.put("relationToObserver", relation);
                        perceivedVariables.put("relationshipCode", relation >= 0.45 ? 1.0
                                : relation <= -0.35 ? -1.0 : 0.0);
                    }
                    visible.add(new ObjectView(view.id(), view.type(), view.name(), view.x(), view.y(),
                            view.blocksMovement(), view.alive(), view.hp(),
                            Collections.unmodifiableMap(perceivedVariables), view.capabilities(),
                            view.learnedActionValues(), view.genome(), view.mutationEvents()));
                }
            }
            object.lastPerceivedCount = visible.size();
            Perception perception = new Perception(self, visible, snapshot.width, snapshot.height, visionRadius);
            return new DecisionContext(perception, self, all, legal);
        }

        private static double stableSample(long seed, int tick, String actorId, String targetId, int channel) {
            long value = seed ^ ((long) tick * 0x9E3779B97F4A7C15L)
                    ^ ((long) actorId.hashCode() << 32) ^ targetId.hashCode() ^ (channel * 0xC2B2AE3D27D4EB4FL);
            value ^= value >>> 30;
            value *= 0xBF58476D1CE4E5B9L;
            value ^= value >>> 27;
            value *= 0x94D049BB133111EBL;
            value ^= value >>> 31;
            return (value >>> 11) * 0x1.0p-53;
        }

        private boolean hasNearbyTeamBuilding(WorldSnapshot snapshot, ObjectView actor, int radius) {
            for (ObjectView candidate : snapshot.objects) {
                if (!candidate.alive() || !candidate.type().equals("BUILDING")
                        || candidate.value("team") != actor.value("team")) continue;
                int distance = Math.abs(actor.x() - candidate.x()) + Math.abs(actor.y() - candidate.y());
                if (distance <= radius) return true;
            }
            return false;
        }

        private boolean creatureBuildAllowed(WorldSnapshot snapshot, ObjectView actor) {
            if (!evolutionMode || !actor.type().equals("CREATURE")) return true;
            double requiredEnergy = actor.value("reproductionThreshold")
                    + CREATURE_BUILD_ENERGY_COST + CREATURE_BUILD_EXTRA_RESERVE;
            return actor.value("energy") >= requiredEnergy
                    && actor.value("structuresBuilt") < 1.0
                    && !hasNearbyTeamBuilding(snapshot, actor, TEAM_BUILDING_PROTECTION_RADIUS);
        }

        private boolean isInteractionAvailable(WorldSnapshot snapshot, ObjectView actor, ObjectView target,
                                               int tx, int ty, Direction direction, InteractionType type) {
            if (!inside(tx, ty)) return false;
            String targetType = target == null ? "EMPTY" : target.type();
            return switch (type) {
                case DIG -> actor.has(Capability.DIG) && target != null && target.has(Capability.DIGGABLE);
                case PUSH -> actor.has(Capability.PUSH) && target != null && target.has(Capability.PUSHABLE)
                        && snapshot.at(tx + direction.dx, ty + direction.dy).isEmpty()
                        && !snapshot.isBlocked(tx + direction.dx, ty + direction.dy, target.id());
                case ATTACK -> (actor.has(Capability.ATTACK) && target != null
                        && target.has(Capability.ATTACKABLE) && target.hp() > 0.0
                        && !(target.type().equals("BUILDING")
                             && actor.value("team") == target.value("team"))
                        && !(actor.type().equals("CREATURE") && target.type().equals("CREATURE")
                             && (actor.value("team") == target.value("team")
                                 || (evolutionMode && teamRelation((int) actor.value("team"),
                                         (int) target.value("team")) >= 0.45))))
                        || (actor.type().equals("ROCK") && actor.has(Capability.FALLS)
                        && target != null && target.type().equals("PLAYER"));
                case COLLECT -> actor.has(Capability.COLLECT) && target != null
                        && target.has(Capability.COLLECTABLE)
                        && (!target.type().equals("GEM") || target.value("stack") > 0.0);
                case DROP -> actor.has(Capability.DROP) && actor.value("inventoryGems") >= 1.0
                        && (target == null || (target.type().equals("GEM") && target.value("stack") < 9.0));
                case BUILD -> actor.has(Capability.BUILD)
                        && (actor.type().equals("CREATURE")
                            ? creatureBuildAllowed(snapshot, actor)
                            : actor.value("inventoryGems") >= STANDARD_BUILD_GEM_COST)
                        && target == null && snapshot.at(tx, ty).isEmpty();
                case BUILD_DEPOT -> actor.has(Capability.BUILD) && actor.value("inventoryGems") >= 3.0
                        && (target == null || target.type().equals("DIRT"))
                        && snapshot.at(tx, ty).stream().allMatch(v -> v.type().equals("DIRT"));
                case DEPOSIT -> actor.has(Capability.DEPOSIT) && target != null
                        && ((target.type().equals("BUILDING")
                                && actor.value("team") == target.value("team")
                                && actor.value("inventoryResources") >= 1.0
                                && target.value("storedResources") < target.value("resourceCapacity"))
                            || (target.type().equals("DEPOT")
                                && actor.value("team") == target.value("team")
                                && actor.value("inventoryGems") >= 1.0
                                && target.value("storedGems") < target.value("storageCapacity")));
                case PRODUCE -> actor.has(Capability.PRODUCE)
                        && ((actor.type().equals("BUILDING") && target == null
                                && actor.value("storedResources") >= LEVEL2_PRODUCTION_COST
                                && snapshot.at(tx, ty).isEmpty())
                            || (target != null && target.type().equals("DEPOT")
                                && actor.value("team") == target.value("team")
                                && target.value("storedGems") >= 8.0));
                case USE -> interactionRules.containsKey(new InteractionKey(actor.type(), targetType, type));
                case REPRODUCE -> actor.has(Capability.REPRODUCE)
                        && ((actor.type().equals("CREATURE")
                                && actor.value("energy") >= actor.value("reproductionThreshold")
                                   * CREATURE_REPRODUCTION_RESERVE_MULTIPLIER)
                            || (actor.type().equals("BUILDING")
                                && actor.value("storedResources") >= BUILDING_SPLIT_THRESHOLD))
                        && target == null && snapshot.at(tx, ty).isEmpty();
            };
        }

        void setEnemyDecisionAlgorithm(boolean randomLegal) {
            randomEnemyDecision = randomLegal;
            for (GameObject object : objects) {
                if (object.type.equals("HUNTER") || object.type.equals("WANDERER")) {
                    object.decisionAlgorithm = newEnemyAlgorithm(object);
                }
            }
        }

        void tick() {
            if (gameOver) return;
            if (evolutionMode) {
                for (GameObject creature : new ArrayList<>(objects)) {
                    if (creature.alive && creature.type.equals("CREATURE")
                            && !isStarterRegion(creature.x, creature.y)) {
                        ensureChunksAround(creature.x - 8, creature.y - 8,
                                creature.x + 8, creature.y + 8);
                    }
                }
                regenerateFood();
            }
            WorldSnapshot snapshot = snapshot();
            Map<String, GameAction> manual = new LinkedHashMap<>(queuedActions);
            queuedActions.clear();
            List<PlannedAction> planned = new ArrayList<>();

            // PLAN: all controllers see exactly the same immutable snapshot.
            for (GameObject object : objects) {
                if (!object.alive) continue;
                ObjectView self = snapshot.get(object.id);
                if (self == null) continue;
                GameAction action = manual.get(object.id);
                boolean humanOverride = action != null;
                // HUMAN mode is exclusive: no manual input means WAIT, never an AI fallback.
                if (action == null && humanControlledIds.contains(object.id)) continue;
                // Run infrastructure policy before idle-controller filtering.
                if (action == null) action = strategicInfrastructureAction(object, snapshot);
                if (action == null && object.controller instanceof IdleController) continue;
                if (action == null) {
                    DecisionContext context = decisionContext(object, snapshot);
                    ActionEvaluator evaluator = evolutionMode && object.type.equals("CREATURE")
                            ? new EvolutionActionEvaluator(context)
                            : new ControllerPreferenceEvaluator(object.controller, context);
                    DecisionAlgorithm algorithm = object.decisionAlgorithm == null
                            ? new GreedyDecisionAlgorithm() : object.decisionAlgorithm;
                    action = algorithm.chooseAction(context, evaluator);
                }
                if (action == null || !GameAction.allActionOptions().contains(action)) action = GameAction.waitAction();
                int priority = object.initiative + (humanOverride ? 10_000 : 0);
                planned.add(new PlannedAction(object.id, action, priority, object.x, object.y, humanOverride));
            }

            // RESOLVE: deterministic order. Every action is revalidated against the live state.
            planned.sort(Comparator.comparingInt(PlannedAction::priority).reversed()
                    .thenComparing(PlannedAction::objectId));
            int changed = 0;
            for (PlannedAction intent : planned) {
                GameObject actor = getObject(intent.objectId());
                if (actor == null || gameOver) continue;
                // A prior action may have pushed or otherwise displaced this object.
                // Its old snapshot intent is stale and must not cause a second action this tick.
                if (actor.x != intent.startX() || actor.y != intent.startY()) continue;
                double scoreBefore = actor.value("score");
                double hpBefore = actor.value("hp");
                boolean resolved = resolve(actor, intent.action(), intent.humanOverride());
                double reward = actionReward(intent.action(), resolved, actor, scoreBefore, hpBefore);
                actor.learn(intent.action(), reward);
                if (actor.type.equals("CREATURE")) actor.set("fitness", actor.value("fitness") + Math.max(-0.05, reward) * 0.08);
                if (resolved) changed++;
            }
            tick++;
            if (evolutionMode) {
                updateSeasonalClimate();
                updateEvolutionLifeCycle();
                updateHabitatLifeCycle();
                evaluateBlueLevelOutcome();
                recordPopulationSample();
            }
            if (changed == 0 && !gameOver && !evolutionMode) message = "Tick " + tick + ": keine gültige Aktion ausgeführt.";
        }

        private boolean resolve(GameObject actor, GameAction action, boolean manualOverride) {
            return switch (action.kind()) {
                case WAIT -> {
                    if (manualOverride) message = actor.name + " wartet einen Tick.";
                    yield true;
                }
                case MOVE -> move(actor, action.direction());
                case INTERACT -> interact(actor, action.direction(), action.interactionType());
            };
        }

        private boolean move(GameObject actor, Direction direction) {
            int nx = actor.x + direction.dx;
            int ny = actor.y + direction.dy;
            if (isBlocked(nx, ny, actor.id)) return false;
            int oldX = actor.x;
            int oldY = actor.y;
            relocateObject(actor, nx, ny);
            String enterMessage = applyEnterRules(actor);
            if (actor.type.equals("PLAYER")) {
                actor.set("energy", clamp(actor.value("energy") - 0.2, 0, 100));
                actor.set("stress", clamp(actor.value("stress") + 0.1, 0, 100));
            } else if (actor.type.equals("CREATURE")) {
                actor.set("energy", Math.max(0.0, actor.value("energy") - 0.045));
                actor.set("food", actor.value("energy"));
            }
            if (gameOver) {
                if (enterMessage != null) message = enterMessage;
                return true;
            }
            message = enterMessage != null ? enterMessage
                    : actor.name + " bewegt sich " + direction + " von (" + oldX + "," + oldY + ") nach (" + nx + "," + ny + ").";
            return true;
        }

        private String applyEnterRules(GameObject actor) {
            String feedback = null;
            for (GameObject target : new ArrayList<>(objectsAt(actor.x, actor.y))) {
                if (target == actor) continue;
                if (actor.type.equals("PLAYER") && target.type.equals("GEM")) {
                    collectGem(actor, target);
                    feedback = "Edelstein beim Betreten gesammelt: +10 Punkte.";
                } else if (actor.type.equals("CREATURE") && target.type.equals("FOOD")) {
                    collectFood(actor, target);
                    feedback = "Nahrung beim Betreten aufgenommen.";
                } else if (actor.type.equals("PLAYER") && target.type.equals("EXIT")) {
                    feedback = checkExit(actor);
                } else if (actor.type.equals("ROCK") && target.type.equals("GEM")) {
                    removeObject(target);
                }
            }
            return feedback;
        }

        private GameObject adjacentTarget(GameObject actor, Direction direction) {
            return firstInteractableAt(actor.x + direction.dx, actor.y + direction.dy, actor.id);
        }

        private boolean drop(GameObject actor, Direction direction) {
            int x = actor.x + direction.dx;
            int y = actor.y + direction.dy;
            int inventory = (int) actor.value("inventoryGems");
            if (inventory <= 0) {
                message = "ABLEGEN: Das Inventar enthält keine Edelsteine.";
                return false;
            }
            if (!inside(x, y) || isBlocked(x, y, actor.id)) {
                message = "ABLEGEN: Das Nachbarfeld ist blockiert.";
                return false;
            }
            GameObject stack = null;
            for (GameObject object : objectsAt(x, y)) {
                if (object.type.equals("GEM")) { stack = object; break; }
                if (!object.id.equals(actor.id)) {
                    message = "ABLEGEN: Das Zielfeld ist nicht frei.";
                    return false;
                }
            }
            if (stack != null) {
                if (stack.value("stack") >= 9.0) {
                    message = "ABLEGEN: Auf diesem Feld liegen bereits maximal 9 Ressourcen.";
                    return false;
                }
                stack.set("stack", stack.value("stack") + 1.0);
            } else {
                GameObject gem = object("gem", "GEM", "Edelstein", "◆", new Color(40, 205, 220),
                        x, y, false, 5, new IdleController());
                addObject(gem);
            }
            actor.set("inventoryGems", inventory - 1.0);
            message = actor.name + " legt einen Edelstein Richtung " + direction + " ab.";
            return true;
        }

        private boolean hasNearbyTeamBuilding(GameObject actor, int radius) {
            for (GameObject candidate : objects) {
                if (!candidate.alive || !candidate.type.equals("BUILDING")
                        || candidate.value("team") != actor.value("team")) continue;
                int distance = Math.abs(actor.x - candidate.x) + Math.abs(actor.y - candidate.y);
                if (distance <= radius) return true;
            }
            return false;
        }

        String buildFailure(GameObject actor, Direction direction) {
            if (actor == null || !actor.has(Capability.BUILD))
                return "BUILD NICHT MÖGLICH: Unit besitzt keine BUILD-Fähigkeit.";
            int x = actor.x + direction.dx;
            int y = actor.y + direction.dy;
            if (!inside(x, y)) return "BUILD NICHT MÖGLICH: Zielfeld liegt außerhalb der Karte.";
            if (actor.type.equals("CREATURE") && evolutionMode) {
                double requiredEnergy = actor.value("reproductionThreshold")
                        + CREATURE_BUILD_ENERGY_COST + CREATURE_BUILD_EXTRA_RESERVE;
                if (actor.value("energy") < requiredEnergy)
                    return String.format(Locale.ROOT,
                            "BUILD NICHT MÖGLICH: Sicherheitsreserve %.1f Energie erforderlich, vorhanden %.1f.",
                            requiredEnergy, actor.value("energy"));
                if (actor.value("structuresBuilt") >= 1.0)
                    return "BUILD NICHT MÖGLICH: Diese Unit hat bereits eine Zitadelle gebaut.";
                if (hasNearbyTeamBuilding(actor, TEAM_BUILDING_PROTECTION_RADIUS))
                    return "BUILD NICHT MÖGLICH: Eine eigene Team-Zitadelle ist bereits in der Nähe.";
            } else if (actor.type.equals("CREATURE")) {
                if (actor.value("energy") < CREATURE_BUILD_ENERGY_COST)
                    return String.format(Locale.ROOT,
                            "BUILD NICHT MÖGLICH: Benötigt %.1f Energie, vorhanden %.1f.",
                            CREATURE_BUILD_ENERGY_COST, actor.value("energy"));
            } else if (actor.value("inventoryGems") < STANDARD_BUILD_GEM_COST) {
                return String.format(Locale.ROOT,
                        "BUILD NICHT MÖGLICH: Benötigt %.0f Edelsteine, vorhanden %.0f.",
                        STANDARD_BUILD_GEM_COST, actor.value("inventoryGems"));
            }
            if (!isCompletelyEmpty(x, y, actor.id))
                return "BUILD NICHT MÖGLICH: Das Nachbarfeld ist belegt.";
            return null;
        }

        private String build(GameObject actor, Direction direction) {
            String failure = buildFailure(actor, direction);
            if (failure != null) return failure;
            int x = actor.x + direction.dx;
            int y = actor.y + direction.dy;
            if (actor.type.equals("CREATURE")) {
                actor.set("energy", actor.value("energy") - CREATURE_BUILD_ENERGY_COST);
                actor.set("food", actor.value("energy"));
            } else {
                actor.set("inventoryGems", actor.value("inventoryGems") - STANDARD_BUILD_GEM_COST);
            }
            actor.set("structuresBuilt", actor.value("structuresBuilt") + 1.0);
            Color buildingColor = actor.type.equals("CREATURE")
                    ? actor.color : new Color(190, 150, 75);
            GameObject building = object("building", "BUILDING", "Team-Zitadelle", "▤",
                    buildingColor, x, y, true, 0, new BuildingController());
            building.parentId = actor.id;
            building.set("team", actor.value("team"));
            building.set("generation", actor.value("generation") + 1.0);
            building.set("buildingLevel", 1.0);
            building.set("storedResources", 0.0);
            building.set("resourceCapacity", BUILDING_STORAGE_CAPACITY);
            building.set("hp", 45.0);
            building.set("maxHp", 45.0);
            addObject(building);
            String cost = actor.type.equals("CREATURE")
                    ? String.format(Locale.ROOT, "%.1f Energie", CREATURE_BUILD_ENERGY_COST)
                    : String.format(Locale.ROOT, "%.0f Edelsteine", STANDARD_BUILD_GEM_COST);
            return "BUILD: " + actor.name + " errichtet ein unbewegliches Gebäude (Kosten: " + cost + ").";
        }

        String depotBuildFailure(GameObject actor, Direction direction) {
            int x = actor.x + direction.dx;
            int y = actor.y + direction.dy;
            if (!actor.has(Capability.BUILD)) return "DEPOTBAU NICHT MÖGLICH: Unit hat keine BUILD-Fähigkeit.";
            if (actor.value("inventoryGems") < 3.0)
                return "DEPOTBAU NICHT MÖGLICH: Benötigt 3 Edelsteine, vorhanden "
                        + (int) actor.value("inventoryGems") + ".";
            if (!inside(x, y)) return "DEPOTBAU NICHT MÖGLICH: Zielfeld liegt außerhalb der Karte.";
            List<GameObject> occupants = objectsAt(x, y);
            if (occupants.stream().anyMatch(o -> !o.id.equals(actor.id) && !o.type.equals("DIRT")))
                return "DEPOTBAU NICHT MÖGLICH: Zielfeld ist durch Fels, Einheit oder Gebäude blockiert.";
            return null;
        }

        private String buildDepot(GameObject actor, Direction direction) {
            int x = actor.x + direction.dx;
            int y = actor.y + direction.dy;
            String failure = depotBuildFailure(actor, direction);
            if (failure != null) return failure;
            List<GameObject> occupants = objectsAt(x, y);
            for (GameObject occupant : occupants) {
                if (occupant.type.equals("DIRT")) removeObject(occupant);
            }
            actor.set("inventoryGems", actor.value("inventoryGems") - 3.0);
            GameObject depot = object("depot", "DEPOT", "Lager-Kaserne", "▣",
                    new Color(205, 160, 75), x, y, true, 0, new IdleController());
            depot.set("hp", 70.0);
            depot.set("maxHp", 70.0);
            depot.set("storedGems", 0.0);
            depot.set("storageCapacity", 20.0);
            depot.set("team", actor.value("team"));
            addObject(depot);
            return "BUILD_DEPOT: Lager-Kaserne errichtet (3 Kosten, 20 Lagerplätze, 70 HP).";
        }

        private String depositResource(GameObject actor, GameObject depot) {
            if (depot == null) return "DEPOSIT: Kein Lager in Reichweite.";
            if (depot.type.equals("BUILDING")) {
                if (actor.value("team") != depot.value("team"))
                    return "DEPOSIT: Nur Einheiten des eigenen Teams dürfen hier einlagern.";
                if (actor.value("inventoryResources") < 1.0)
                    return "DEPOSIT: Keine Biomasse im Inventar.";
                if (depot.value("storedResources") >= depot.value("resourceCapacity"))
                    return "DEPOSIT: Team-Zitadelle ist voll.";
                actor.set("inventoryResources", actor.value("inventoryResources") - 1.0);
                depot.set("storedResources", depot.value("storedResources") + 1.0);
                depot.set("resourcesDelivered", depot.value("resourcesDelivered") + 1.0);
                return String.format(Locale.ROOT, "DEPOSIT: Biomasse eingelagert (%d/%.0f).",
                        (int) depot.value("storedResources"), depot.value("resourceCapacity"));
            }
            if (!depot.type.equals("DEPOT")) return "DEPOSIT: Ziel ist kein Lager.";
            if (actor.value("team") != depot.value("team")) return "DEPOSIT: Fremdes Teamlager – Zugriff verweigert.";
            if (actor.value("inventoryGems") < 1.0) return "DEPOSIT: Kein Edelstein im Inventar.";
            if (depot.value("storedGems") >= depot.value("storageCapacity"))
                return "DEPOSIT: Lager ist voll.";
            actor.set("inventoryGems", actor.value("inventoryGems") - 1.0);
            depot.set("storedGems", depot.value("storedGems") + 1.0);
            return String.format(Locale.ROOT, "DEPOSIT: 1 Edelstein eingelagert (%d/%d).",
                    (int) depot.value("storedGems"), (int) depot.value("storageCapacity"));
        }

        private String produceBruiser(GameObject actor, GameObject depot) {
            if (depot == null || !depot.type.equals("DEPOT")) return "PRODUCE: Keine Lager-Kaserne ausgewählt.";
            if (depot.value("storedGems") < 8.0) return "PRODUCE: Benötigt 8 eingelagerte Edelsteine.";
            int[] pos = findSpawnNear(depot.x, depot.y);
            if (pos == null) return "PRODUCE: Kein freies Feld in der Nähe der Kaserne.";
            depot.set("storedGems", depot.value("storedGems") - 8.0);
            GameObject unit = object("bruiser", "BRUISER", "Schwerer Wächter", "◆",
                    new Color(245, 190, 65), pos[0], pos[1], true, 75, new GuardController());
            unit.set("team", depot.value("team"));
            unit.set("hp", 60.0);
            unit.set("maxHp", 60.0);
            unit.set("attackDamage", 14.0);
            unit.set("visionRange", 10.0);
            unit.set("attackable", 1.0);
            addObject(unit);
            unit.decisionAlgorithm = new AdaptiveSoftmaxDecisionAlgorithm(0.08, 0.55, seed + nextId * 31L);
            return "PRODUCE: Schwerer Wächter ausgebildet (60 HP, 14 Schaden; Kosten: 8 Lagerressourcen).";
        }

        private String produceLevel2Unit(GameObject building, Direction direction) {
            if (building == null || !building.type.equals("BUILDING"))
                return "PRODUCE: Nur Team-Zitadellen können Level-2-Units erzeugen.";
            if (building.value("storedResources") < LEVEL2_PRODUCTION_COST)
                return "PRODUCE: 12 eingelagerte Ressourcen erforderlich.";
            int x = building.x + direction.dx, y = building.y + direction.dy;
            if (!isCompletelyEmpty(x, y, building.id))
                return "PRODUCE: Nachbarfeld ist nicht frei.";
            if (creatureCount() >= MAX_EVOLUTION_POPULATION)
                return "PRODUCE: Populationslimit erreicht.";
            building.set("storedResources", building.value("storedResources") - LEVEL2_PRODUCTION_COST);
            Random genetics = new Random(seed ^ building.id.hashCode() ^ tick ^ nextId);
            GameObject unit = createCreature("elite", "CREATURE", "Level-2-Unit",
                    building.color, x, y, (int) building.value("team"),
                    (int) building.value("generation") + 1, building.id, genetics, 18.0);
            unit.set("unitLevel", 2.0);
            unit.set("hp", 9.0);
            unit.set("maxHp", 9.0);
            unit.set("attackDamage", 3.0);
            unit.set("visionRange", 12.0);
            unit.set("metabolism", 0.05);
            unit.set("foodEfficiency", 1.20);
            unit.set("aggression", 0.70);
            unit.set("reproductionThreshold", 17.0);
            unit.genome = new Genome(0.95, 10.0, 10.0, 12.0, 0.95, 0.02,
                    1.35, 1.20, 1.35, 1.20, 0.35, 0.08);
            unit.decisionAlgorithm = new AdaptiveSoftmaxDecisionAlgorithm(0.04, 0.55,
                    seed ^ unit.id.hashCode() ^ tick);
            addObject(unit);
            level2UnitsProduced++;
            building.set("eliteUnitsProduced", building.value("eliteUnitsProduced") + 1.0);
            return "LEVEL-UP: Team " + ((int) building.value("team") + 1)
                    + " erzeugt Level 2 (9 HP, 3 Schaden; 12 Ressourcen).";
        }

        private String divideBuilding(GameObject parent, Direction direction) {
            if (!evolutionMode || parent == null || !parent.type.equals("BUILDING"))
                return "REPRODUCE: Nur Team-Zitadellen können sich teilen.";
            if (countType("BUILDING") >= 240)
                return "REPRODUCE: Zitadellen-Limit erreicht.";
            double stored = parent.value("storedResources");
            if (stored < BUILDING_SPLIT_THRESHOLD)
                return "REPRODUCE: 24 Ressourcen für die Teilung erforderlich.";
            int x = parent.x + direction.dx, y = parent.y + direction.dy;
            if (!isCompletelyEmpty(x, y, parent.id))
                return "REPRODUCE: Nachbarfeld ist nicht frei.";
            double transfer = stored * 0.5;
            parent.set("storedResources", stored - transfer);
            GameObject child = object("building", "BUILDING", "Tochter-Zitadelle", "▤",
                    parent.color, x, y, true, 0, new BuildingController());
            child.parentId = parent.id;
            child.set("team", parent.value("team"));
            child.set("generation", parent.value("generation") + 1.0);
            child.set("buildingLevel", parent.value("buildingLevel") + 1.0);
            child.set("storedResources", transfer);
            child.set("resourceCapacity", parent.value("resourceCapacity"));
            child.set("buildingDivisions", parent.value("buildingDivisions"));
            child.set("eliteUnitsProduced", parent.value("eliteUnitsProduced"));
            child.set("hp", 45.0);
            child.set("maxHp", 45.0);
            addObject(child);
            parent.set("buildingDivisions", parent.value("buildingDivisions") + 1.0);
            return String.format(Locale.ROOT, "ZITADELLEN-TEILUNG: Team %d | Lager geteilt: %.0f/%.0f.",
                    (int) parent.value("team") + 1, transfer, transfer);
        }

        private GameAction strategicInfrastructureAction(GameObject actor, WorldSnapshot snapshot) {
            if (actor.type.equals("BUILDING")) return null;
            if (!actor.has(Capability.BUILD) && !actor.has(Capability.DEPOSIT)) return null;
            DecisionContext context = decisionContext(actor, snapshot);
            ObjectView self = context.self();
            if (evolutionMode && actor.type.equals("CREATURE")) {
                GameAction ecological = strategicEvolutionAction(context, snapshot);
                if (ecological != null) return ecological;
            }

            // Biomass gathered as food returns to the team's living citadel.
            if (actor.type.equals("CREATURE") && actor.value("inventoryResources") >= 1.0) {
                for (Direction d : Direction.values()) {
                    ObjectView target = context.perception().at(self.x() + d.dx, self.y() + d.dy)
                            .stream().filter(v -> v.type().equals("BUILDING")
                                    && actor.value("team") == v.value("team")).findFirst().orElse(null);
                    if (target != null && context.legalOptions().contains(
                            GameAction.interact(d, InteractionType.DEPOSIT)))
                        return GameAction.interact(d, InteractionType.DEPOSIT);
                }
            }

            // Production at a stocked friendly depot has priority over another delivery.
            for (Direction d : Direction.values()) {
                ObjectView target = context.perception().at(self.x() + d.dx, self.y() + d.dy)
                        .stream().filter(v -> v.type().equals("DEPOT")
                                && v.value("team") == self.value("team")).findFirst().orElse(null);
                if (target != null && target.value("storedGems") >= 8.0
                        && context.legalOptions().contains(GameAction.interact(d, InteractionType.PRODUCE)))
                    return GameAction.interact(d, InteractionType.PRODUCE);
            }

            // Gem couriers deliver to their nearest friendly depot, even outside the sensor radius.
            if (actor.value("inventoryGems") >= 1.0) {
                ObjectView nearestDepot = snapshot.objects.stream()
                        .filter(v -> v.alive() && v.type().equals("DEPOT")
                                && v.value("team") == self.value("team")
                                && v.value("storedGems") < v.value("storageCapacity"))
                        .min(Comparator.comparingInt(v -> Math.abs(self.x() - v.x())
                                + Math.abs(self.y() - v.y()))).orElse(null);
                if (nearestDepot != null) {
                    for (Direction d : Direction.values()) {
                        ObjectView adjacent = context.perception().at(self.x() + d.dx, self.y() + d.dy)
                                .stream().filter(v -> v.id().equals(nearestDepot.id())).findFirst().orElse(null);
                        if (adjacent != null && context.legalOptions().contains(
                                GameAction.interact(d, InteractionType.DEPOSIT)))
                            return GameAction.interact(d, InteractionType.DEPOSIT);
                    }
                    GameAction route = stepToward(context, nearestDepot);
                    if (route != null) return route;
                }
            }

            // Build the first outpost when the carrier has enough crystals and no team depot is available.
            boolean hasAvailableTeamDepot = snapshot.objects.stream().anyMatch(v -> v.alive()
                    && v.type().equals("DEPOT") && v.value("team") == self.value("team")
                    && v.value("storedGems") < v.value("storageCapacity"));
            if (actor.value("inventoryGems") >= 3.0 && actor.has(Capability.BUILD)
                    && !hasAvailableTeamDepot) {
                for (Direction d : Direction.values()) {
                    GameAction build = GameAction.interact(d, InteractionType.BUILD_DEPOT);
                    int tx = self.x() + d.dx, ty = self.y() + d.dy;
                    if (context.legalOptions().contains(build) && snapshot.at(tx, ty).isEmpty()) return build;
                }
                for (Direction d : Direction.values()) {
                    GameAction build = GameAction.interact(d, InteractionType.BUILD_DEPOT);
                    if (context.legalOptions().contains(build)) return build;
                }
            }

            // Resource seekers travel toward a crystal vein instead of waiting for adjacency.
            if (actor.value("inventoryGems") < 3.0) {
                ObjectView nearestGem = snapshot.objects.stream()
                        .filter(v -> v.alive() && v.type().equals("GEM") && v.value("stack") > 0.0)
                        .min(Comparator.comparingInt(v -> Math.abs(self.x() - v.x())
                                + Math.abs(self.y() - v.y()))).orElse(null);
                if (nearestGem != null) {
                    for (Direction d : Direction.values()) {
                        ObjectView adjacent = context.perception().at(self.x() + d.dx, self.y() + d.dy)
                                .stream().filter(v -> v.id().equals(nearestGem.id())).findFirst().orElse(null);
                        if (adjacent != null && context.legalOptions().contains(
                                GameAction.interact(d, InteractionType.COLLECT)))
                            return GameAction.interact(d, InteractionType.COLLECT);
                    }
                    GameAction route = stepToward(context, nearestGem);
                    if (route != null) return route;
                }
            }

            // Existing Boulder Dash Depot interactions remain available in the non-evolution scenario too.
            for (Direction d : Direction.values()) {
                ObjectView target = context.perception().at(self.x() + d.dx, self.y() + d.dy)
                        .stream().filter(v -> v.type().equals("DEPOT")
                                && v.value("team") == self.value("team")).findFirst().orElse(null);
                if (target != null && context.legalOptions().contains(GameAction.interact(d, InteractionType.DEPOSIT)))
                    return GameAction.interact(d, InteractionType.DEPOSIT);
            }
            for (Direction d : Direction.values()) {
                ObjectView target = context.perception().at(self.x() + d.dx, self.y() + d.dy)
                        .stream().filter(v -> v.type().equals("GEM")).findFirst().orElse(null);
                if (target != null && context.legalOptions().contains(GameAction.interact(d, InteractionType.COLLECT)))
                    return GameAction.interact(d, InteractionType.COLLECT);
            }
            if (!actor.type.equals("CREATURE") && actor.value("structuresBuilt") < 1.0
                    && actor.has(Capability.BUILD)
                    && actor.value("inventoryGems") >= STANDARD_BUILD_GEM_COST) {
                for (Direction d : Direction.values()) {
                    GameAction build = GameAction.interact(d, InteractionType.BUILD);
                    if (context.legalOptions().contains(build)) return build;
                }
            }
            return null;
        }

        /** Legal Manhattan routing: use local pathfinding when visible, then a safe greedy fallback. */
        private GameAction stepToward(DecisionContext context, ObjectView goal) {
            if (goal == null) return null;
            ObjectView self = context.self();
            int before = Math.abs(self.x() - goal.x()) + Math.abs(self.y() - goal.y());
            if (before <= 1) return null;
            if (context.perception().visibleObjects().stream().anyMatch(v -> v.id().equals(goal.id()))) {
                Direction path = HybridHunterController.findPathStep(context.perception(), self, goal);
                GameAction move = path == null ? null : GameAction.move(path);
                if (move != null && context.legalOptions().contains(move)) return move;
            }
            List<Direction> candidates = new ArrayList<>(List.of(Direction.values()));
            candidates.sort(Comparator.comparingInt(direction -> Math.abs(self.x() + direction.dx - goal.x())
                    + Math.abs(self.y() + direction.dy - goal.y())));
            for (Direction direction : candidates) {
                GameAction move = GameAction.move(direction);
                int after = Math.abs(self.x() + direction.dx - goal.x())
                        + Math.abs(self.y() + direction.dy - goal.y());
                if (after < before && context.legalOptions().contains(move)) return move;
            }
            return null;
        }

        private GameAction strategicEvolutionAction(DecisionContext context, WorldSnapshot snapshot) {
            Perception perception = context.perception();
            ObjectView self = context.self();

            // 1) Never walk past food on the current frontier.
            for (Direction direction : Direction.values()) {
                boolean foodHere = perception.at(self.x() + direction.dx, self.y() + direction.dy)
                        .stream().anyMatch(object -> object.type().equals("FOOD"));
                GameAction collect = GameAction.interact(direction, InteractionType.COLLECT);
                if (foodHere && context.legalOptions().contains(collect)) return collect;
            }

            double threshold = Math.max(1.0, self.value("reproductionThreshold"));
            double energyRatio = self.value("energy") / threshold;
            ObjectView nearestFood = perception.visibleObjects().stream()
                    .filter(object -> object.type().equals("FOOD"))
                    .min(Comparator.comparingInt(object ->
                            Math.abs(self.x() - object.x()) + Math.abs(self.y() - object.y())))
                    .orElse(null);

            // 2) Hunger is a hard strategic priority, not merely a small scoring bonus.
            if (energyRatio < 0.90 && nearestFood != null) {
                Direction step = HybridHunterController.findPathStep(perception, self, nearestFood);
                GameAction move = step == null ? null : GameAction.move(step);
                if (move != null && context.legalOptions().contains(move)) return move;
            }

            // HABITAT QUEST: seed care follows urgent food needs rather than replacing them.
            for (Direction direction : Direction.values()) {
                boolean seedHere = perception.at(self.x() + direction.dx, self.y() + direction.dy)
                        .stream().anyMatch(object -> object.type().equals("SEED"));
                GameAction care = GameAction.interact(direction, InteractionType.USE);
                if (seedHere && context.legalOptions().contains(care) && energyRatio >= 0.55) return care;
            }
            // Long-distance habitat errands must not replace the primary gather -> store -> produce loop.
            // 3) Found a team citadel when none exists nearby and the cell can afford the
            // build cost plus both reproduction and safety reserves. The resolver rechecks
            // the live world, so simultaneous founders cannot all place duplicate nearby sites.
            if (!hasNearbyTeamBuilding(snapshot, self, TEAM_BUILDING_PROTECTION_RADIUS)
                    && self.value("structuresBuilt") < 1.0
                    && context.legalOptions().stream().anyMatch(action ->
                            action.kind() == ActionKind.INTERACT
                                    && action.interactionType() == InteractionType.BUILD)) {
                for (Direction direction : Direction.values()) {
                    GameAction build = GameAction.interact(direction, InteractionType.BUILD);
                    if (context.legalOptions().contains(build)) return build;
                }
            }

            // 4) Once energy is stable, send carried biomass to the nearest visible team citadel.
            if (self.value("inventoryResources") >= 1.0 && energyRatio >= 0.65) {
                ObjectView nearestBuilding = perception.visibleObjects().stream()
                        .filter(object -> object.type().equals("BUILDING")
                                && object.value("team") == self.value("team")
                                && object.value("storedResources") < object.value("resourceCapacity"))
                        .min(Comparator.comparingInt(object ->
                                Math.abs(self.x() - object.x()) + Math.abs(self.y() - object.y())))
                        .orElse(null);
                if (nearestBuilding != null) {
                    Direction step = HybridHunterController.findPathStep(perception, self, nearestBuilding);
                    GameAction move = step == null ? null : GameAction.move(step);
                    if (move != null && context.legalOptions().contains(move)) return move;
                }
            }
            return null;
        }

        private boolean interact(GameObject actor, Direction direction, InteractionType type) {
            int tx = actor.x + direction.dx;
            int ty = actor.y + direction.dy;
            GameObject target = firstInteractableAt(tx, ty, actor.id);
            String targetType = target == null ? "EMPTY" : target.type;
            InteractionRule rule = interactionRules.get(new InteractionKey(actor.type, targetType, type));
            if (rule == null) rule = interactionRules.get(new InteractionKey("*", targetType, type));
            if (rule == null) rule = interactionRules.get(new InteractionKey("*", "*", type));
            if (rule == null) {
                message = type + ": " + actor.name + " kann diese Aktion Richtung " + direction + " hier nicht ausführen.";
                return false;
            }
            String result = rule.apply(this, actor, target, direction);
            if (result != null && !result.isBlank()) message = result;
            return true;
        }

        private GameObject firstInteractableAt(int x, int y, String ignoreId) {
            GameObject best = null;
            for (GameObject object : objects) {
                if (!object.alive || object.id.equals(ignoreId) || object.x != x || object.y != y) continue;
                if (best == null || (object.blocksMovement && !best.blocksMovement)) best = object;
            }
            return best;
        }

        void registerInteractionRule(String actorType, String targetType, InteractionType type, InteractionRule rule) {
            interactionRules.put(new InteractionKey(Objects.requireNonNull(actorType),
                    Objects.requireNonNull(targetType), Objects.requireNonNull(type)), Objects.requireNonNull(rule));
        }

        /** Generic custom-interaction convenience; specific game rules should name their type. */
        void registerInteractionRule(String actorType, String targetType, InteractionRule rule) {
            registerInteractionRule(actorType, targetType, InteractionType.USE, rule);
        }

        private void registerDefaultRules() {
            // Generic rules are keyed by target capability/type, not by one special player class.
            registerInteractionRule("*", "*", InteractionType.DIG, (w, actor, target, direction) -> {
                if (target == null || !target.has(Capability.DIGGABLE)) return "DIG: Ziel ist nicht abtragbar.";
                w.removeObject(target);
                w.score += 1;
                actor.set("score", actor.value("score") + 1);
                return "DIG: " + target.name + " wurde Richtung " + direction + " abgetragen (+1).";
            });
            registerInteractionRule("*", "*", InteractionType.PUSH, (w, actor, target, direction) -> {
                if (target == null || !target.has(Capability.PUSHABLE)) return "PUSH: Ziel ist nicht verschiebbar.";
                int beyondX = target.x + direction.dx;
                int beyondY = target.y + direction.dy;
                if (!w.isCompletelyEmpty(beyondX, beyondY, target.id)) return "PUSH: Feld hinter dem Objekt ist blockiert.";
                int oldX = target.x, oldY = target.y;
                w.relocateObject(target, beyondX, beyondY);
                w.relocateObject(actor, oldX, oldY);
                return "PUSH: " + target.name + " verschoben; " + actor.name + " rückt auf das alte Feld.";
            });
            registerInteractionRule("*", "*", InteractionType.ATTACK, (w, actor, target, direction) -> {
                if (target == null) return "ATTACK: Kein Ziel im Nachbarfeld.";
                if (actor.type.equals("ROCK") && actor.has(Capability.FALLS) && target.type.equals("PLAYER")) {
                    double hpBefore = target.value("hp");
                    target.set("hp", 0.0);
                    w.logEvent("COLLISION", actor.id + " bei (" + actor.x + "," + actor.y + ") trifft "
                            + target.id + " bei (" + target.x + "," + target.y + "); HP " + hpBefore + " -> 0");
                    w.gameOver = true;
                    w.won = false;
                    return "COLLISION: Ein fallender Felsen trifft den Spieler.";
                }
                if (!target.has(Capability.ATTACKABLE)) return "ATTACK: Ziel ist nicht angreifbar.";
                if (target.type.equals("PLAYER")) return w.enemyAttack(actor, target);
                return w.damageTarget(actor, target);
            });
            registerInteractionRule("*", "*", InteractionType.COLLECT, (w, actor, target, direction) -> {
                if (target == null || !target.has(Capability.COLLECTABLE)) return "COLLECT: Ziel ist nicht sammelbar.";
                if (target.type.equals("GEM")) {
                    w.collectGem(actor, target);
                    return "COLLECT: Edelstein aufgenommen (+10 Punkte).";
                }
                if (target.type.equals("FOOD")) {
                    w.collectFood(actor, target);
                    return "COLLECT: Nahrung aufgenommen.";
                }
                w.removeObject(target);
                actor.set("inventoryGems", actor.value("inventoryGems") + 1.0);
                return "COLLECT: " + target.name + " aufgenommen.";
            });
            registerInteractionRule("*", "EMPTY", InteractionType.DROP, (w, actor, target, direction) -> w.drop(actor, direction)
                    ? "DROP: Ressource auf dem Nachbarfeld abgelegt."
                    : "DROP: Ablegen nicht möglich.");
            registerInteractionRule("*", "GEM", InteractionType.DROP, (w, actor, target, direction) -> w.dropIntoStack(actor, target));
            registerInteractionRule("*", "EMPTY", InteractionType.BUILD, (w, actor, target, direction) -> w.build(actor, direction));
            registerInteractionRule("*", "EMPTY", InteractionType.BUILD_DEPOT,
                    (w, actor, target, direction) -> w.buildDepot(actor, direction));
            registerInteractionRule("*", "DIRT", InteractionType.BUILD_DEPOT,
                    (w, actor, target, direction) -> w.buildDepot(actor, direction));
            registerInteractionRule("*", "DEPOT", InteractionType.DEPOSIT,
                    (w, actor, target, direction) -> w.depositResource(actor, target));
            registerInteractionRule("*", "BUILDING", InteractionType.DEPOSIT,
                    (w, actor, target, direction) -> w.depositResource(actor, target));
            registerInteractionRule("*", "DEPOT", InteractionType.PRODUCE,
                    (w, actor, target, direction) -> w.produceBruiser(actor, target));
            registerInteractionRule("BUILDING", "EMPTY", InteractionType.PRODUCE,
                    (w, actor, target, direction) -> w.produceLevel2Unit(actor, direction));
            registerInteractionRule("BUILDING", "EMPTY", InteractionType.REPRODUCE,
                    (w, actor, target, direction) -> w.divideBuilding(actor, direction));
            registerInteractionRule("PLAYER", "EXIT", InteractionType.USE, (w, actor, target, direction) -> w.checkExit(actor));
            registerInteractionRule("CREATURE", "EMPTY", InteractionType.REPRODUCE,
                    (w, actor, target, direction) -> w.divide(actor, direction));
            registerInteractionRule("CREATURE", "SEED", InteractionType.USE, (w, actor, target, direction) -> {
                target.set("growth", Math.min(3.0, target.value("growth") + 2.0));
                w.habitatCareActions++;
                actor.set("energy", Math.max(0.0, actor.value("energy") - 0.15));
                return "HABITAT: " + actor.name + " pflegt " + target.name
                        + " – Wachstum " + (int) target.value("growth") + "/3.";
            });
            registerInteractionRule("CREATURE", "WATER", InteractionType.USE, (w, actor, target, direction) -> {
                target.set("moisture", Math.min(20.0, target.value("moisture") + 1.0));
                int supported = 0;
                for (GameObject seed : w.objects) {
                    if (seed.alive && seed.type.equals("SEED")
                            && Math.abs(seed.x - target.x) + Math.abs(seed.y - target.y) == 1) {
                        seed.set("growth", Math.min(3.0, seed.value("growth") + 1.0));
                        supported++;
                    }
                }
                w.habitatCareActions++;
                return "WASSER: " + supported + " benachbarte Keimlinge erhalten zusätzliche Feuchtigkeit.";
            });
        }

        private double actionReward(GameAction action, boolean success, GameObject actor,
                                    double scoreBefore, double hpBefore) {
            if (!success) return -0.20;
            double scoreGain = actor.value("score") - scoreBefore;
            double hpChange = hpBefore - actor.value("hp");
            double base = switch (action.kind()) {
                case WAIT -> 0.0;
                case MOVE -> 0.05;
                case INTERACT -> switch (action.interactionType()) {
                    case DIG -> 0.20;
                    case PUSH -> 0.15;
                    case ATTACK -> 0.30;
                    case COLLECT -> 0.80;
                    case DROP -> 0.05;
                    case BUILD -> 0.25;
                    case BUILD_DEPOT -> 0.35;
                    case DEPOSIT -> 0.30;
                    case PRODUCE -> 0.65;
                    case USE -> 0.10;
                    case REPRODUCE -> 0.45;
                };
            };
            return base + Math.max(0.0, scoreGain) * 0.05 - Math.max(0.0, hpChange) * 0.02;
        }

        private String damageTarget(GameObject actor, GameObject target) {
            double damage = Math.max(0.0, actor.value("attackDamage"));
            double hpBefore = target.value("hp");
            if (evolutionMode && actor.type.equals("CREATURE") && target.type.equals("CREATURE")
                    && actor.value("team") != target.value("team"))
                adjustTeamRelation((int) actor.value("team"), (int) target.value("team"), -0.012);
            target.set("hp", Math.max(0.0, hpBefore - damage));
            logEvent("DAMAGE", actor.id + " [" + actor.type + "] bei (" + actor.x + "," + actor.y
                    + ") attackiert " + target.id + " [" + target.type + "] bei (" + target.x + "," + target.y
                    + "); Schaden=" + damage + "; HP " + hpBefore + " -> " + target.value("hp"));
            if (target.value("hp") <= 0.0) {
                logEvent("DEATH", target.id + " [" + target.type + "] durch Angriff von " + actor.id
                        + " entfernt; Position (" + target.x + "," + target.y + ")");
                if (evolutionMode && target.type.equals("CREATURE")) {
                    deaths++;
                    combatDeaths++;
                    if (actor.type.equals("CREATURE")) {
                        actor.set("preyIntake", actor.value("preyIntake")
                                + 1.0 + Math.max(0.0, target.value("energy")) * 0.10);
                        adjustTeamRelation((int) actor.value("team"), (int) target.value("team"), -0.035);
                        double biomass = 2.0 + Math.max(0.0, target.value("energy")) * 0.45;
                        actor.set("energy", actor.value("energy") + biomass);
                        actor.set("food", actor.value("energy"));
                        actor.set("kills", actor.value("kills") + 1.0);
                        actor.set("fitness", actor.value("fitness") + 2.0);
                        predationKills++;
                    }
                }
                removeObject(target);
                score += 25;
                return "INTERACT → ATTACK: " + target.name + " besiegt (+25 Punkte / ggf. Biomasse).";
            }
            return "INTERACT → ATTACK: " + target.name + " erhält "
                    + String.format(Locale.ROOT, "%.0f", damage) + " Schaden; HP="
                    + String.format(Locale.ROOT, "%.0f", target.value("hp")) + ".";
        }

        private String enemyAttack(GameObject actor, GameObject player) {
            double damage = Math.max(0.0, actor.value("attackDamage"));
            double hpBefore = player.value("hp");
            player.set("hp", Math.max(0.0, hpBefore - damage));
            logEvent("DAMAGE", actor.id + " [" + actor.type + "] bei (" + actor.x + "," + actor.y
                    + ") attackiert " + player.id + " [" + player.type + "] bei (" + player.x + "," + player.y
                    + "); Schaden=" + damage + "; HP " + hpBefore + " -> " + player.value("hp"));
            if (player.value("hp") <= 0.0) {
                gameOver = true;
                won = false;
                return "INTERACT → ATTACK: " + actor.name + " hat den Spieler besiegt.";
            }
            return "INTERACT → ATTACK: " + actor.name + " greift an. Spieler-HP="
                    + String.format(Locale.ROOT, "%.0f", player.value("hp")) + ".";
        }

        private String dropIntoStack(GameObject actor, GameObject stack) {
            if (stack.value("stack") >= 9.0) return "INTERACT → DROP: Ressourcenstapel ist voll (9).";
            stack.set("stack", stack.value("stack") + 1.0);
            actor.set("inventoryGems", actor.value("inventoryGems") - 1.0);
            return "INTERACT → DROP: Ressource zum vorhandenen Stapel gelegt.";
        }

        private String checkExit(GameObject actor) {
            if (gemsCollected >= gemsRequired) {
                gameOver = true;
                won = true;
                return "QUEST ERFOLGREICH! Ausgang erreicht – " + score + " Punkte.";
            }
            return "Ausgang noch verschlossen: " + gemsCollected + "/" + gemsRequired + " Edelsteine.";
        }

        private void collectGem(GameObject actor, GameObject gem) {
            double stack = Math.max(1.0, gem.value("stack"));
            if (stack > 1.0) gem.set("stack", stack - 1.0);
            else removeObject(gem);
            int inventory = (int) actor.value("inventoryGems") + 1;
            actor.set("inventoryGems", inventory);
            economyGemsCollected++;
            if ("PLAYER".equals(actor.type)) gemsCollected++;
            score += 10;
            actor.set("score", actor.value("score") + 10);
            actor.set("motivation", clamp(actor.value("motivation") + 2.0, 0, 100));
        }

        private void collectFood(GameObject actor, GameObject food) {
            if (food.value("plantFruit") > 0.0) fruitsHarvested++;
            double energy = Math.max(0.1, food.value("foodValue")) * Math.max(0.1, actor.value("foodEfficiency"));
            actor.set("plantIntake", actor.value("plantIntake") + energy);
            actor.set("energy", actor.value("energy") + energy);
            actor.set("food", actor.value("energy"));
            // One abstract biomass token per food item is carried to the team's citadel.
            actor.set("inventoryResources", Math.min(12.0, actor.value("inventoryResources") + 1.0));
            foodCollected++;
            removeObject(food);
        }

        private void removeObject(GameObject object) {
            if (!object.alive) return;
            object.alive = false;
            if (objects.remove(object)) {
                removeActiveSpatialIndexes(object);
            } else {
                long chunk = chunkKey(Math.floorDiv(object.x, INFINITY_CHUNK_SIZE),
                        Math.floorDiv(object.y, INFINITY_CHUNK_SIZE));
                List<GameObject> sleeping = dormantChunkObjects.get(chunk);
                if (sleeping != null) {
                    sleeping.remove(object);
                    if (sleeping.isEmpty()) dormantChunkObjects.remove(chunk);
                }
            }
            objectsById.remove(object.id);
            typeCounts.computeIfPresent(object.type, (type, count) -> count <= 1 ? null : count - 1);
            queuedActions.remove(object.id);
        }

        void spawnHunter() {
            int[] pos = findSpawnNear(width - 3, height - 3);
            if (pos == null) { message = "Kein freier Platz für einen neuen Gegner."; return; }
            addObject(object("hunter", "HUNTER", "Hybrid-Verfolger", "◆", new Color(234, 85, 93),
                    pos[0], pos[1], true, 60, new HybridHunterController(6)));
            GameObject spawned = objects.get(objects.size() - 1);
            spawned.decisionAlgorithm = newEnemyAlgorithm(spawned);
            spawned.set("team", 1.0);
            spawned.set("hp", 3); spawned.set("maxHp", 3);
            spawned.set("attackable", 1); spawned.set("attackDamage", 20);
            message = "Neuer Hybrid-Verfolger erzeugt: " + spawned.id;
        }

        void spawnWanderer() {
            int[] pos = findSpawnNear(width / 2, height / 2);
            if (pos == null) { message = "Kein freier Platz für einen Wanderer."; return; }
            GameObject spawned = object("wanderer", "WANDERER", "Wanderer", "○", new Color(190, 130, 240),
                    pos[0], pos[1], true, 35, new WanderController(seed + nextId));
            spawned.decisionAlgorithm = newEnemyAlgorithm(spawned);
            spawned.set("team", 1.0);
            addObject(spawned);
            message = "Neuer Wanderer erzeugt.";
        }

        private int[] findSpawnNear(int centerX, int centerY) {
            int maxRadius = evolutionMode ? 12 : Math.max(width, height);
            for (int radius = 0; radius <= maxRadius; radius++) {
                for (int dy = -radius; dy <= radius; dy++) {
                    int dxAbs = radius - Math.abs(dy);
                    int[] dxValues = dxAbs == 0 ? new int[]{0} : new int[]{-dxAbs, dxAbs};
                    for (int dx : dxValues) {
                        long lx = (long) centerX + dx, ly = (long) centerY + dy;
                        if (lx < Integer.MIN_VALUE || lx > Integer.MAX_VALUE
                                || ly < Integer.MIN_VALUE || ly > Integer.MAX_VALUE) continue;
                        int x = (int) lx, y = (int) ly;
                        if (isCompletelyEmpty(x, y, "")) return new int[]{x, y};
                    }
                }
            }
            return null;
        }

        private static double clamp(double value, double min, double max) {
            return Math.max(min, Math.min(max, value));
        }

        private record PlannedAction(String objectId, GameAction action, int priority,
                                     int startX, int startY, boolean humanOverride) { }
    }

    // ---------------------------------------------------------------------
    // 3) Replaceable object behaviours / strategies
    // ---------------------------------------------------------------------

    /** Team citadels alternate replication and elite production as biomass is delivered. */
    static final class BuildingController implements ObjectController {
        @Override public GameAction chooseAction(Perception perception) {
            ObjectView self = perception.self();
            double stored = self.value("storedResources");
            boolean splitDue = self.value("buildingDivisions") <= self.value("eliteUnitsProduced");
            if (stored >= BUILDING_SPLIT_THRESHOLD && splitDue) {
                for (Direction direction : Direction.values()) {
                    int x = self.x() + direction.dx, y = self.y() + direction.dy;
                    if (perception.isVisible(x, y) && perception.at(x, y).isEmpty())
                        return GameAction.interact(direction, InteractionType.REPRODUCE);
                }
            }
            if (stored >= LEVEL2_PRODUCTION_COST) {
                for (Direction direction : Direction.values()) {
                    int x = self.x() + direction.dx, y = self.y() + direction.dy;
                    if (perception.isVisible(x, y) && perception.at(x, y).isEmpty())
                        return GameAction.interact(direction, InteractionType.PRODUCE);
                }
            }
            return GameAction.waitAction();
        }
        @Override public String name() { return "TEAM_CITADEL_CONTROLLER"; }
    }

    /** Autonomous cell policy. The evaluator adds state-dependent scoring and learned action values. */
    static final class EvolutionController implements ObjectController {
        @Override public GameAction chooseAction(Perception perception) {
            ObjectView self = perception.self();
            for (Direction direction : Direction.values()) {
                for (ObjectView target : perception.at(self.x() + direction.dx, self.y() + direction.dy)) {
                    if (target.type().equals("FOOD"))
                        return GameAction.interact(direction, InteractionType.COLLECT);
                    if (target.type().equals("CREATURE") && target.value("team") != self.value("team")
                            && self.value("aggression") > 0.45)
                        return GameAction.interact(direction, InteractionType.ATTACK);
                }
            }
            if (self.value("energy") >= self.value("reproductionThreshold")
                    * CREATURE_REPRODUCTION_RESERVE_MULTIPLIER) {
                for (Direction direction : Direction.values()) {
                    int x = self.x() + direction.dx, y = self.y() + direction.dy;
                    if (perception.at(x, y).isEmpty() && perception.isVisible(x, y))
                        return GameAction.interact(direction, InteractionType.REPRODUCE);
                }
            }
            return GameAction.waitAction();
        }
        @Override public String name() { return "EVOLUTION_CELL_POLICY"; }
    }

    /**
     * Situation-aware scorer: food seeking, predation and reproduction compete in one fixed action set.
     * All probability mass remains on legal actions; learned Q-values are added by the selector.
     */
    /**
     * Genetic INPUT-OPERATION-OUTPUT evaluator. Perception is already filtered by the
     * inherited sensor genes. Operation genes weight food-seeking, prey-seeking, threat
     * avoidance, reproduction and exploration. The resulting action is still selected only
     * from the shared, validated legal action list.
     */
    static final class EvolutionActionEvaluator implements ActionEvaluator {
        private final DecisionContext context;
        private final ObjectView self;
        private final Genome genes;
        private final ObjectView nearestFood;
        private final ObjectView nearestEnemy;
        private final ObjectView nearestBuilding;
        private final GameAction controllerRecommendation;

        EvolutionActionEvaluator(DecisionContext context) {
            this.context = context;
            this.self = context.self();
            this.genes = self.genome() == null ? Genome.defaults() : self.genome();
            this.controllerRecommendation = new EvolutionController().chooseAction(context.perception());
            this.nearestFood = context.perception().visibleObjects().stream()
                    .filter(o -> o.type().equals("FOOD"))
                    .min(Comparator.comparingInt(o -> manhattan(self.x(), self.y(), o.x(), o.y())))
                    .orElse(null);
            this.nearestEnemy = context.perception().visibleObjects().stream()
                    .filter(o -> o.type().equals("CREATURE") && o.value("team") != self.value("team")
                            && o.value("relationToObserver") < 0.45)
                    .min(Comparator.comparingInt(o -> manhattan(self.x(), self.y(), o.x(), o.y())))
                    .orElse(null);
            this.nearestBuilding = context.perception().visibleObjects().stream()
                    .filter(o -> o.type().equals("BUILDING") && o.value("team") == self.value("team"))
                    .min(Comparator.comparingInt(o -> manhattan(self.x(), self.y(), o.x(), o.y())))
                    .orElse(null);
        }

        @Override public double score(DecisionContext ignored, GameAction action) {
            double energy = self.value("energy");
            double threshold = Math.max(1.0, self.value("reproductionThreshold"));
            double hunger = 1.0 - Math.min(1.0, energy / threshold);
            double selfPower = self.hp() + self.value("attackDamage") * 1.5 + energy * 0.03;
            int role = Math.max(0, Math.min(4, (int) Math.round(self.value("ecologyRole"))));
            double foodRoleMultiplier = role == 0 || role == 1 ? 1.20
                    : role == 3 ? 0.78 : role == 4 ? 0.92 : 1.0;
            double preyRoleMultiplier = role == 3 ? 1.45
                    : role == 1 ? 0.48 : role == 4 ? 0.82 : 1.0;
            double score = 0.0;

            if (action.kind() == ActionKind.WAIT) {
                score = 0.02 + (controllerRecommendation.equals(action) ? 0.08 : 0.0);
                return score;
            }

            if (action.kind() == ActionKind.MOVE) {
                int nx = self.x() + action.direction().dx;
                int ny = self.y() + action.direction().dy;
                score = genes.exploration() * openNeighbourBonus(nx, ny) * 0.10;
                if (nearestFood != null) {
                    int before = manhattan(self.x(), self.y(), nearestFood.x(), nearestFood.y());
                    int after = manhattan(nx, ny, nearestFood.x(), nearestFood.y());
                    score += (before - after) * genes.foodSeek() * (0.22 + 0.72 * hunger)
                            * foodRoleMultiplier;
                }
                if (self.value("inventoryResources") > 0.0 && nearestBuilding != null) {
                    int before = manhattan(self.x(), self.y(), nearestBuilding.x(), nearestBuilding.y());
                    int after = manhattan(nx, ny, nearestBuilding.x(), nearestBuilding.y());
                    double delivery = 0.48 + Math.min(0.55, self.value("inventoryResources") * 0.08);
                    if (hunger > 0.65) delivery *= 0.45;
                    score += (before - after) * delivery;
                }
                if (nearestEnemy != null) {
                    int before = manhattan(self.x(), self.y(), nearestEnemy.x(), nearestEnemy.y());
                    int after = manhattan(nx, ny, nearestEnemy.x(), nearestEnemy.y());
                    double enemyPower = nearestEnemy.hp() + nearestEnemy.value("attackDamage") * 1.5
                            + nearestEnemy.value("energy") * 0.03;
                    if (selfPower >= enemyPower * 1.08) {
                        double hostility = Math.max(0.0, -nearestEnemy.value("relationToObserver"));
                        score += (before - after) * genes.preySeek() * 0.16
                                * preyRoleMultiplier * (1.0 + hostility);
                    } else {
                        score += (after - before) * genes.threatAvoid() * 0.20;
                    }
                }
                if (controllerRecommendation.equals(action)) score += 0.10;
                return score;
            }

            ObjectView target = context.perception().at(self.x() + action.direction().dx,
                    self.y() + action.direction().dy).stream().findFirst().orElse(null);
            switch (action.interactionType()) {
                case COLLECT -> {
                    if (target != null && target.type().equals("FOOD"))
                        score = 1.15 + genes.foodSeek() * self.value("foodEfficiency")
                                * (0.65 + 1.05 * hunger) * foodRoleMultiplier;
                }
                case DEPOSIT -> {
                    if (target != null && target.type().equals("BUILDING")
                            && target.value("team") == self.value("team")
                            && self.value("inventoryResources") >= 1.0)
                        score = hunger > 0.70 ? 0.40
                                : 1.20 + Math.min(0.45, self.value("inventoryResources") * 0.05);
                }
                case ATTACK -> {
                    if (target != null && target.type().equals("CREATURE")
                            && target.value("team") != self.value("team")
                            && target.value("relationToObserver") < 0.45) {
                        double targetPower = target.hp() + target.value("attackDamage") * 1.5
                                + target.value("energy") * 0.03;
                        double relative = selfPower - targetPower;
                        double hostility = Math.max(0.0, -target.value("relationToObserver"));
                        score = genes.preySeek() * (0.35 + self.value("aggression") * 0.55)
                                * preyRoleMultiplier * (1.0 + hostility);
                        if (relative >= 0.0) score += 0.55 + Math.min(0.8, relative * 0.08);
                        else score -= genes.threatAvoid() * Math.min(1.0, Math.abs(relative) * 0.08);
                        if (target.hp() <= self.value("attackDamage")) score += 0.75;
                    }
                }
                case REPRODUCE -> {
                    if (energy >= threshold * CREATURE_REPRODUCTION_RESERVE_MULTIPLIER) {
                        double surplus = Math.max(0.0,
                                energy / (threshold * CREATURE_REPRODUCTION_RESERVE_MULTIPLIER) - 1.0);
                        score = 1.45 + genes.reproductionDrive() * 0.35 + Math.min(0.45, surplus * 0.22);
                    }
                }
                case BUILD -> {
                    boolean safeReserve = energy >= threshold + CREATURE_BUILD_ENERGY_COST + 7.0;
                    boolean urgentFood = nearestFood != null
                            && manhattan(self.x(), self.y(), nearestFood.x(), nearestFood.y()) <= 3
                            && hunger > 0.10;
                    boolean alreadyServed = nearestBuilding != null
                            && manhattan(self.x(), self.y(), nearestBuilding.x(), nearestBuilding.y()) <= 12;
                    if (safeReserve && !urgentFood && !alreadyServed
                            && self.value("inventoryResources") < 2.0
                            && self.value("structuresBuilt") < 1.0)
                        score = 0.04 + genes.exploration() * 0.025;
                }
                case USE -> score = genes.exploration() * 0.02;
                default -> score = -0.12;
            }
            if (controllerRecommendation.equals(action)) score += 0.12;
            return score;
        }

        private double openNeighbourBonus(int x, int y) {
            int open = 0;
            for (Direction direction : Direction.values()) {
                int nx = x + direction.dx, ny = y + direction.dy;
                if (context.perception().isVisible(nx, ny) && context.perception().at(nx, ny).isEmpty()) open++;
            }
            return open / 4.0;
        }

        @Override public String name() { return "GENETIC_IOO_EVALUATOR"; }

        private static int manhattan(int x1, int y1, int x2, int y2) {
            return Math.abs(x1 - x2) + Math.abs(y1 - y2);
        }
    }

    /** Converts a current rule-based controller's preference into a numeric score over the canonical action options. */
    static final class ControllerPreferenceEvaluator implements ActionEvaluator {
        private final GameAction preferred;
        private final String sourceName;

        ControllerPreferenceEvaluator(ObjectController controller, DecisionContext context) {
            this.preferred = controller == null ? GameAction.waitAction()
                    : Objects.requireNonNullElse(controller.chooseAction(context.perception()), GameAction.waitAction());
            this.sourceName = controller == null ? "DEFAULT_WAIT" : controller.name();
        }

        @Override public double score(DecisionContext context, GameAction action) {
            return preferred.equals(action) ? 1.0 : 0.0;
        }
        @Override public String name() { return "PREFERENCE(" + sourceName + ")"; }
    }

    /** Chooses the highest-scoring legal option; ties keep canonical action ordering. */
    static final class GreedyDecisionAlgorithm implements DecisionAlgorithm {
        @Override public GameAction chooseAction(DecisionContext context, ActionEvaluator evaluator) {
            GameAction best = GameAction.waitAction();
            double bestScore = Double.NEGATIVE_INFINITY;
            List<GameAction> candidates = context.legalOptions().isEmpty()
                    ? List.of(GameAction.waitAction()) : context.legalOptions();
            for (GameAction action : candidates) {
                double score = evaluator.score(context, action);
                if (Double.isNaN(score)) continue;
                if (score > bestScore) {
                    bestScore = score;
                    best = action;
                }
            }
            return best;
        }
        @Override public String name() { return "GREEDY_POLICY"; }
    }

    /** Uniform random baseline over currently legal actions, useful as an AI comparison baseline. */
    static final class RandomLegalDecisionAlgorithm implements DecisionAlgorithm {
        private final Random random;
        RandomLegalDecisionAlgorithm(long seed) { random = new Random(seed); }

        @Override public GameAction chooseAction(DecisionContext context, ActionEvaluator evaluator) {
            List<GameAction> candidates = context.legalOptions().isEmpty()
                    ? List.of(GameAction.waitAction()) : context.legalOptions();
            return candidates.get(random.nextInt(candidates.size()));
        }
        @Override public String name() { return "RANDOM_LEGAL"; }
    }

    /** Epsilon-greedy baseline: exploit the evaluator most of the time, otherwise explore a legal option. */
    static final class EpsilonGreedyDecisionAlgorithm implements DecisionAlgorithm {
        private final double epsilon;
        private final Random random;
        private final GreedyDecisionAlgorithm greedy = new GreedyDecisionAlgorithm();
        private final RandomLegalDecisionAlgorithm exploratory;

        EpsilonGreedyDecisionAlgorithm(double epsilon, long seed) {
            if (!Double.isFinite(epsilon) || epsilon < 0.0 || epsilon > 1.0)
                throw new IllegalArgumentException("epsilon must be between 0 and 1");
            this.epsilon = epsilon;
            this.random = new Random(seed);
            this.exploratory = new RandomLegalDecisionAlgorithm(seed ^ 0x9E3779B97F4A7C15L);
        }

        @Override public GameAction chooseAction(DecisionContext context, ActionEvaluator evaluator) {
            return random.nextDouble() < epsilon
                    ? exploratory.chooseAction(context, evaluator)
                    : greedy.chooseAction(context, evaluator);
        }
        @Override public String name() { return String.format(Locale.ROOT, "EPSILON_GREEDY(%.2f)", epsilon); }
    }

    /**
     * Adaptive softmax selector. Controller scores and learned action values form logits.
     * epsilon reserves a non-zero probability for every currently legal action.
     */
    static final class AdaptiveSoftmaxDecisionAlgorithm implements DecisionAlgorithm {
        private final double epsilon;
        private final double temperature;
        private final Random random;

        AdaptiveSoftmaxDecisionAlgorithm(double epsilon, double temperature, long seed) {
            if (!Double.isFinite(epsilon) || epsilon <= 0.0 || epsilon > 1.0)
                throw new IllegalArgumentException("epsilon must be in (0,1]");
            if (!Double.isFinite(temperature) || temperature <= 0.0)
                throw new IllegalArgumentException("temperature must be positive");
            this.epsilon = epsilon;
            this.temperature = temperature;
            this.random = new Random(seed);
        }

        Map<GameAction, Double> probabilities(DecisionContext context, ActionEvaluator evaluator) {
            List<GameAction> candidates = context.legalOptions().isEmpty()
                    ? List.of(GameAction.waitAction()) : context.legalOptions();
            double[] logits = new double[candidates.size()];
            double max = Double.NEGATIVE_INFINITY;
            for (int i = 0; i < candidates.size(); i++) {
                GameAction action = candidates.get(i);
                double preference = evaluator.score(context, action);
                double learned = context.self().learnedActionValues().getOrDefault(action.key(), 0.0);
                double logit = (preference + learned) / temperature;
                if (!Double.isFinite(logit)) logit = -50.0;
                logits[i] = logit;
                max = Math.max(max, logit);
            }
            double sum = 0.0;
            double[] softmax = new double[logits.length];
            for (int i = 0; i < logits.length; i++) {
                softmax[i] = Math.exp(Math.max(-60.0, logits[i] - max));
                sum += softmax[i];
            }
            Map<GameAction, Double> result = new LinkedHashMap<>();
            for (int i = 0; i < candidates.size(); i++) {
                double probability = epsilon / candidates.size() + (1.0 - epsilon) * softmax[i] / sum;
                result.put(candidates.get(i), probability);
            }
            return Collections.unmodifiableMap(result);
        }

        @Override public GameAction chooseAction(DecisionContext context, ActionEvaluator evaluator) {
            Map<GameAction, Double> p = probabilities(context, evaluator);
            double sample = random.nextDouble();
            double cumulative = 0.0;
            for (Map.Entry<GameAction, Double> entry : p.entrySet()) {
                cumulative += entry.getValue();
                if (sample <= cumulative) return entry.getKey();
            }
            return p.keySet().stream().reduce((first, second) -> second).orElse(GameAction.waitAction());
        }
        @Override public String name() {
            return String.format(Locale.ROOT, "ADAPTIVE_SOFTMAX(e=%.2f,T=%.2f)", epsilon, temperature);
        }
    }

    static final class IdleController implements ObjectController {
        @Override public GameAction chooseAction(Perception perception) {
            return GameAction.waitAction();
        }
        @Override public String name() { return "IDLE"; }
    }

    static final class GravityController implements ObjectController {
        @Override public GameAction chooseAction(Perception perception) {
            ObjectView self = perception.self();
            int belowX = self.x();
            int belowY = self.y() + 1;
            for (ObjectView object : perception.at(belowX, belowY)) {
                if (object.type().equals("PLAYER")) return GameAction.interact(Direction.DOWN, InteractionType.ATTACK);
            }
            if (!perception.isBlocked(belowX, belowY, self.id())) return GameAction.move(Direction.DOWN);
            return GameAction.waitAction();
        }
        @Override public String name() { return "GRAVITY_DOWN"; }
    }

    static final class WanderController implements ObjectController {
        private final Random random;
        WanderController(long seed) { random = new Random(seed); }
        @Override public GameAction chooseAction(Perception perception) {
            ObjectView self = perception.self();
            // Adjacent player: select the explicit directional ATTACK interaction.
            for (Direction direction : Direction.values()) {
                for (ObjectView target : perception.at(self.x() + direction.dx, self.y() + direction.dy)) {
                    if (target.type().equals("PLAYER")) return GameAction.interact(direction, InteractionType.ATTACK);
                }
            }
            Direction[] directions = Direction.values();
            int start = random.nextInt(directions.length);
            for (int i = 0; i < directions.length; i++) {
                Direction d = directions[(start + i) % directions.length];
                if (!perception.isBlocked(self.x() + d.dx, self.y() + d.dy, self.id())) return GameAction.move(d);
            }
            return GameAction.waitAction();
        }
        @Override public String name() { return "RANDOM_MOVE_THEN_INTERACT_ATTACK"; }
    }

    /** Team-aware controller for produced heavy units: attack hostiles, otherwise close distance. */
    static final class GuardController implements ObjectController {
        @Override public GameAction chooseAction(Perception perception) {
            ObjectView self = perception.self();
            ObjectView nearest = null;
            int best = Integer.MAX_VALUE;
            for (Direction d : Direction.values()) {
                for (ObjectView target : perception.at(self.x() + d.dx, self.y() + d.dy)) {
                    if (hostile(self, target) && target.has(Capability.ATTACKABLE))
                        return GameAction.interact(d, InteractionType.ATTACK);
                }
            }
            for (ObjectView target : perception.visibleObjects()) {
                if (!hostile(self, target) || !target.has(Capability.ATTACKABLE)) continue;
                int distance = Math.abs(self.x() - target.x()) + Math.abs(self.y() - target.y());
                if (distance < best) { best = distance; nearest = target; }
            }
            if (nearest == null) return GameAction.waitAction();
            Direction bestDirection = null;
            int bestDistance = best;
            for (Direction d : Direction.values()) {
                int nx = self.x() + d.dx, ny = self.y() + d.dy;
                if (perception.isBlocked(nx, ny, self.id())) continue;
                int distance = Math.abs(nx - nearest.x()) + Math.abs(ny - nearest.y());
                if (distance < bestDistance) { bestDistance = distance; bestDirection = d; }
            }
            return bestDirection == null ? GameAction.waitAction() : GameAction.move(bestDirection);
        }
        private boolean hostile(ObjectView self, ObjectView other) {
            return !self.id().equals(other.id()) && other.alive()
                    && self.value("team") != other.value("team")
                    && (other.type().equals("PLAYER") || other.type().equals("HUNTER")
                        || other.type().equals("WANDERER") || other.type().equals("BRUISER")
                        || other.type().equals("CREATURE"));
        }
        @Override public String name() { return "TEAM_AWARE_GUARD"; }
    }

    /** Patrols until the player enters the detection radius, then chases and attacks. */
    static final class HybridHunterController implements ObjectController {
        private final int detectionRadius;
        private int patrolIndex;
        private static final Direction[] PATROL = {Direction.RIGHT, Direction.DOWN, Direction.LEFT, Direction.UP};

        HybridHunterController(int detectionRadius) { this.detectionRadius = detectionRadius; }

        @Override public GameAction chooseAction(Perception perception) {
            ObjectView self = perception.self();
            ObjectView player = null;
            int bestDistance = Integer.MAX_VALUE;
            for (ObjectView object : perception.visibleObjects()) {
                if (!object.alive() || !object.type().equals("PLAYER")) continue;
                int distance = manhattan(self.x(), self.y(), object.x(), object.y());
                if (distance < bestDistance) { bestDistance = distance; player = object; }
            }
            if (player != null && bestDistance <= detectionRadius) {
                if (bestDistance == 1) return GameAction.interact(directionTo(self.x(), self.y(), player.x(), player.y()), InteractionType.ATTACK);
                Direction step = findPathStep(perception, self, player);
                if (step != null) return GameAction.move(step);
            }
            for (int i = 0; i < PATROL.length; i++) {
                Direction d = PATROL[(patrolIndex + i) % PATROL.length];
                if (!perception.isBlocked(self.x() + d.dx, self.y() + d.dy, self.id())) {
                    patrolIndex = (patrolIndex + i + 1) % PATROL.length;
                    return GameAction.move(d);
                }
            }
            return GameAction.waitAction();
        }

        private static Direction findPathStep(Perception perception, ObjectView start, ObjectView target) {
            record Node(int x, int y, Direction first) { }
            Queue<Node> queue = new ArrayDeque<>();
            Set<Long> visited = new HashSet<>();
            queue.add(new Node(start.x(), start.y(), null));
            visited.add(key(start.x(), start.y()));
            Direction[] order = {Direction.UP, Direction.RIGHT, Direction.DOWN, Direction.LEFT};
            while (!queue.isEmpty()) {
                Node node = queue.remove();
                if (manhattan(node.x(), node.y(), target.x(), target.y()) == 1) return node.first();
                for (Direction d : order) {
                    int nx = node.x() + d.dx;
                    int ny = node.y() + d.dy;
                    long key = key(nx, ny);
                    if (visited.contains(key) || !perception.isVisible(nx, ny)
                            || perception.isBlocked(nx, ny, start.id())) continue;
                    visited.add(key);
                    Direction first = node.first() == null ? d : node.first();
                    queue.add(new Node(nx, ny, first));
                }
            }
            return null;
        }

        private static long key(int x, int y) { return (((long) x) << 32) ^ (y & 0xffffffffL); }
        private static int manhattan(int x1, int y1, int x2, int y2) { return Math.abs(x1 - x2) + Math.abs(y1 - y2); }
        private static Direction directionTo(int x1, int y1, int x2, int y2) {
            for (Direction d : Direction.values()) if (x1 + d.dx == x2 && y1 + d.dy == y2) return d;
            return Direction.UP;
        }
        @Override public String name() { return "HYBRID_PATROL_CHASE"; }
    }

    // ---------------------------------------------------------------------
    // 4) Infinity-style camera and generic object renderer
    // ---------------------------------------------------------------------

    static final class WorldCanvas extends JPanel {
        private static final long serialVersionUID = 1L;
        private static final double MIN_ZOOM = 0.15;
        private static final double MAX_ZOOM = 300.0;
        private final transient GameWorld world;
        private double cameraX;
        private double cameraY;
        private double zoom = 28.0;
        private boolean panning;
        private boolean paused;
        private int lastMouseX;
        private int lastMouseY;
        private String selectedObjectId = "player";
        private ActionMode actionMode = ActionMode.MOVE;
        private boolean playerMode;
        private int followTeam = -1;
        private boolean adaptiveTeamZoom = true;

        WorldCanvas(GameWorld world) {
            this.world = world;
            cameraX = world.width / 2.0;
            cameraY = world.height / 2.0;
            setPreferredSize(new Dimension(1120, 700));
            setBackground(new Color(7, 12, 19));
            setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mousePressed(MouseEvent e) {
                    requestFocusInWindow();
                    if (SwingUtilities.isRightMouseButton(e) || SwingUtilities.isMiddleMouseButton(e)) {
                        panning = true;
                        lastMouseX = e.getX();
                        lastMouseY = e.getY();
                        setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
                    } else if (SwingUtilities.isLeftMouseButton(e)) {
                        int worldX = (int) Math.floor(screenToWorldX(e.getX()));
                        int worldY = (int) Math.floor(screenToWorldY(e.getY()));
                        Window window = SwingUtilities.getWindowAncestor(WorldCanvas.this);
                        boolean placed = false;
                        if (window instanceof MatrixgameUniversalGridLab_v13_0 lab
                                && lab.habitatBrush != HabitatBrush.SELECT && world.evolutionMode
                                && world.inside(worldX, worldY) && world.objectsAt(worldX, worldY).isEmpty()) {
                            lab.placeHabitatObject(worldX, worldY);
                            placed = true;
                        }
                        if (!placed) {
                            GameObject object = findObjectAtScreen(e.getX(), e.getY());
                            if (object != null) {
                                selectedObjectId = object.id;
                                thisSelectCallback(object.id);
                            }
                        }
                    }
                }
                @Override public void mouseReleased(MouseEvent e) {
                    // Swing may expose a different button mask on release; end any active drag.
                    if (panning) {
                        panning = false;
                        setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
                    }
                }
            });
            addMouseMotionListener(new MouseMotionAdapter() {
                @Override public void mouseDragged(MouseEvent e) {
                    if (!panning) return;
                    panByPixels(e.getX() - lastMouseX, e.getY() - lastMouseY);
                    lastMouseX = e.getX();
                    lastMouseY = e.getY();
                }
            });
            addMouseWheelListener(this::zoomAtCursor);
        }

        private void thisSelectCallback(String id) {
            Window window = SwingUtilities.getWindowAncestor(this);
            if (window instanceof MatrixgameUniversalGridLab_v13_0 lab) lab.selectObject(id);
        }

        void setSelectedObjectId(String id) { selectedObjectId = id; }
        void setPaused(boolean paused) { this.paused = paused; }
        void setActionMode(ActionMode mode) { actionMode = mode; repaint(); }
        void setPlayerMode(boolean enabled) { playerMode = enabled; repaint(); }

        void resetCamera() {
            fitWorld();
        }

        /** Moves only the camera in world-cell units; simulation entities remain untouched. */
        void panByCells(double dx, double dy) {
            if (!Double.isFinite(dx) || !Double.isFinite(dy)) return;
            followTeam = -1;
            cameraX += dx;
            cameraY += dy;
            repaint();
        }

        /** Pixel-accurate drag navigation at every zoom level; manual drag releases auto-follow. */
        void panByPixels(double dx, double dy) {
            if (!Double.isFinite(dx) || !Double.isFinite(dy) || !Double.isFinite(zoom) || zoom <= 0.0) return;
            followTeam = -1;
            cameraX -= dx / zoom;
            cameraY -= dy / zoom;
            repaint();
        }

        void focusOnTeam(int team) {
            if (!world.evolutionMode || team < 0 || team >= TEAM_COUNT) return;
            followTeam = team;
            adaptiveTeamZoom = true;
            updateCameraFollow(true);
        }

        void updateCameraFollow() {
            updateCameraFollow(false);
        }

        private void updateCameraFollow(boolean immediate) {
            if (followTeam < 0 || !world.evolutionMode) return;
            int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE;
            int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE;
            int seen = 0;
            for (GameObject object : world.objects) {
                if (!object.alive || (int) object.value("team") != followTeam
                        || !Set.of("CREATURE", "BUILDING", "DEPOT", "BRUISER").contains(object.type)) continue;
                minX = Math.min(minX, object.x);
                minY = Math.min(minY, object.y);
                maxX = Math.max(maxX, object.x);
                maxY = Math.max(maxY, object.y);
                seen++;
            }
            if (seen == 0) {
                for (int offset = 1; offset <= TEAM_COUNT; offset++) {
                    int candidate = Math.floorMod(followTeam + offset, TEAM_COUNT);
                    boolean alive = world.objects.stream().anyMatch(object -> object.alive
                            && (int) object.value("team") == candidate
                            && Set.of("CREATURE", "BUILDING", "DEPOT", "BRUISER").contains(object.type));
                    if (alive) {
                        followTeam = candidate;
                        updateCameraFollow(true);
                        return;
                    }
                }
                followTeam = -1;
                return;
            }
            double targetX = (minX + (double) maxX) / 2.0 + 0.5;
            double targetY = (minY + (double) maxY) / 2.0 + 0.5;
            double padding = 28.0;
            int viewportWidth = getWidth() > 0 ? getWidth() : getPreferredSize().width;
            int viewportHeight = getHeight() > 0 ? getHeight() : getPreferredSize().height;
            double targetZoom = Math.min((viewportWidth - 80.0) / (maxX - (double) minX + padding),
                    (viewportHeight - 80.0) / (maxY - (double) minY + padding));
            targetZoom = Math.max(3.8, Math.min(11.5, targetZoom));
            if (immediate) {
                cameraX = targetX;
                cameraY = targetY;
                zoom = targetZoom;
            } else {
                cameraX += (targetX - cameraX) * 0.22;
                cameraY += (targetY - cameraY) * 0.22;
                if (adaptiveTeamZoom) zoom += (targetZoom - zoom) * 0.10;
            }
            repaint();
        }

        /** Zooms around the viewport centre while respecting the established zoom limits. */
        void zoomBy(double factor) {
            if (!Double.isFinite(factor) || factor <= 0.0) return;
            adaptiveTeamZoom = false;
            zoom = Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, zoom * factor));
            repaint();
        }

        /** Fits the complete finite simulation region into the viewport. The camera never changes world coordinates. */
        void fitWorld() {
            followTeam = -1;
            adaptiveTeamZoom = false;
            cameraX = world.width / 2.0;
            cameraY = world.height / 2.0;
            int viewportWidth = getWidth() > 0 ? getWidth() : getPreferredSize().width;
            int viewportHeight = getHeight() > 0 ? getHeight() : getPreferredSize().height;
            double fitX = (viewportWidth - 48.0) / world.width;
            double fitY = (viewportHeight - 48.0) / world.height;
            zoom = Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, Math.min(fitX, fitY)));
            repaint();
        }

        void focusOnWorldPoint(double x, double y, double requestedZoom) {
            if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(requestedZoom)) return;
            followTeam = -1;
            adaptiveTeamZoom = false;
            cameraX = x;
            cameraY = y;
            zoom = Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, requestedZoom));
            repaint();
        }

        private void zoomAtCursor(MouseWheelEvent e) {
            zoomAtScreenPoint(e.getX(), e.getY(), Math.pow(1.12, -e.getPreciseWheelRotation()));
        }

        /** Cursor-anchored zoom: the world point beneath the mouse remains stationary. */
        void zoomAtScreenPoint(int screenX, int screenY, double factor) {
            if (!Double.isFinite(factor) || factor <= 0.0) return;
            adaptiveTeamZoom = false;
            double beforeX = screenToWorldX(screenX);
            double beforeY = screenToWorldY(screenY);
            zoom = Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, zoom * factor));
            cameraX = beforeX - (screenX - getWidth() / 2.0) / zoom;
            cameraY = beforeY - (screenY - getHeight() / 2.0) / zoom;
            repaint();
        }

        private double screenToWorldX(int screenX) {
            return cameraX + (screenX - getWidth() / 2.0) / zoom;
        }
        private double screenToWorldY(int screenY) {
            return cameraY + (screenY - getHeight() / 2.0) / zoom;
        }
        private int worldToScreenX(double worldX) {
            return (int) Math.round(getWidth() / 2.0 + (worldX - cameraX) * zoom);
        }
        private int worldToScreenY(double worldY) {
            return (int) Math.round(getHeight() / 2.0 + (worldY - cameraY) * zoom);
        }

        private GameObject findObjectAtScreen(int sx, int sy) {
            int cellX = (int) Math.floor(screenToWorldX(sx));
            int cellY = (int) Math.floor(screenToWorldY(sy));
            List<GameObject> at = world.objectsAt(cellX, cellY);
            if (at.isEmpty()) return null;
            // Prefer non-terrain / interactive entities over dirt and boundary tiles.
            for (int i = at.size() - 1; i >= 0; i--) {
                GameObject object = at.get(i);
                if (!object.type.equals("DIRT") && !object.type.equals("WALL")) return object;
            }
            return at.get(at.size() - 1);
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            ensureVisibleChunks();
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            drawInfiniteFrontier(g2);
            drawGrid(g2);
            drawWorldObjects(g2);
            drawOverlay(g2);
            if (world.evolutionMode) drawEvolutionChart(g2);
            g2.dispose();
        }

        static int frontierBiomeIndex(long seed, int chunkX, int chunkY) {
            long z = seed ^ ((long) chunkX * 0x9E3779B97F4A7C15L)
                    ^ ((long) chunkY * 0xC2B2AE3D27D4EB4FL);
            z ^= z >>> 30; z *= 0xBF58476D1CE4E5B9L; z ^= z >>> 27;
            z *= 0x94D049BB133111EBL; z ^= z >>> 31;
            return (int) Math.floorMod(z, 5L);
        }

        private void fillFrontierRect(Graphics2D g2, int left, int top, int right, int bottom, Color color) {
            if (right <= left || bottom <= top) return;
            int sx = worldToScreenX(left), sy = worldToScreenY(top);
            int ex = worldToScreenX(right), ey = worldToScreenY(bottom);
            g2.setColor(color);
            g2.fillRect(Math.min(sx, ex), Math.min(sy, ey),
                    Math.max(1, Math.abs(ex - sx)), Math.max(1, Math.abs(ey - sy)));
        }

        /** Infinite visual frontier: chunks are generated on demand; entity simulation remains bounded. */
        private int safeWorldCell(double coordinate) {
            if (!Double.isFinite(coordinate)) return 0;
            return (int) Math.max(-MAX_WORLD_COORDINATE,
                    Math.min(MAX_WORLD_COORDINATE, Math.floor(coordinate)));
        }

        private void ensureVisibleChunks() {
            if (!world.evolutionMode) return;
            int left = safeWorldCell(screenToWorldX(0));
            int right = safeWorldCell(screenToWorldX(getWidth()));
            int top = safeWorldCell(screenToWorldY(0));
            int bottom = safeWorldCell(screenToWorldY(getHeight()));
            world.ensureChunksAround(left, top, right, bottom);
            world.trimInactiveChunks(left, top, right, bottom);
        }

        private void drawInfiniteFrontier(Graphics2D g2) {
            int left = safeWorldCell(screenToWorldX(0));
            int right = safeWorldCell(screenToWorldX(getWidth()));
            int top = safeWorldCell(screenToWorldY(0));
            int bottom = safeWorldCell(screenToWorldY(getHeight()));
            int firstX = Math.floorDiv(Math.min(left, right), INFINITY_CHUNK_SIZE);
            int lastX = Math.floorDiv(Math.max(left, right), INFINITY_CHUNK_SIZE);
            int firstY = Math.floorDiv(Math.min(top, bottom), INFINITY_CHUNK_SIZE);
            int lastY = Math.floorDiv(Math.max(top, bottom), INFINITY_CHUNK_SIZE);
            Color[] biomes = {new Color(18, 45, 54), new Color(20, 50, 37),
                    new Color(27, 55, 55), new Color(53, 48, 36), new Color(55, 45, 33)};
            for (int cy = firstY; cy <= lastY; cy++) for (int cx = firstX; cx <= lastX; cx++) {
                int x0 = cx * INFINITY_CHUNK_SIZE, y0 = cy * INFINITY_CHUNK_SIZE;
                int x1 = x0 + INFINITY_CHUNK_SIZE, y1 = y0 + INFINITY_CHUNK_SIZE;
                int biomeIndex = frontierBiomeIndex(world.seed, cx, cy);
                fillFrontierRect(g2, x0, y0, x1, y1, biomes[biomeIndex]);
                if (zoom >= 2.0) {
                    g2.setColor(new Color(180, 215, 205, 55));
                    g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                            10.0f, new float[]{3.0f, 5.0f}, 0.0f));
                    g2.drawRect(worldToScreenX(x0), worldToScreenY(y0),
                            Math.max(1, worldToScreenX(x1) - worldToScreenX(x0)),
                            Math.max(1, worldToScreenY(y1) - worldToScreenY(y0)));
                    if (zoom >= 4.0) {
                        g2.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 9));
                        g2.drawString(BIOME_NAMES[biomeIndex] + "  " + cx + ":" + cy,
                                worldToScreenX(x0) + 4, worldToScreenY(y0) + 12);
                    }
                }
            }
        }

        private void drawGrid(Graphics2D g2) {
            int left = (int) Math.floor(screenToWorldX(0)) - 1;
            int right = (int) Math.ceil(screenToWorldX(getWidth())) + 1;
            int top = (int) Math.floor(screenToWorldY(0)) - 1;
            int bottom = (int) Math.ceil(screenToWorldY(getHeight())) + 1;
            int step = zoom < 2.0 ? 10 : zoom < 7.0 ? 5 : 1;
            g2.setColor(new Color(28, 40, 53));
            g2.setStroke(new BasicStroke(1f));
            for (int x = Math.floorDiv(left, step) * step; x <= right; x += step) {
                int sx = worldToScreenX(x);
                g2.drawLine(sx, 0, sx, getHeight());
            }
            for (int y = Math.floorDiv(top, step) * step; y <= bottom; y += step) {
                int sy = worldToScreenY(y);
                g2.drawLine(0, sy, getWidth(), sy);
            }
            // No outer playfield rectangle: signed chunks continue in every direction.
        }

        private void drawWorldObjects(Graphics2D g2) {
            int minX = safeWorldCell(screenToWorldX(0)) - 2;
            int maxX = safeWorldCell(screenToWorldX(getWidth())) + 2;
            int minY = safeWorldCell(screenToWorldY(0)) - 2;
            int maxY = safeWorldCell(screenToWorldY(getHeight())) + 2;
            List<GameObject> drawOrder = world.objectsInArea(minX, minY, maxX, maxY);
            drawOrder.sort(Comparator.comparingInt((GameObject o) -> o.y).thenComparingInt(o -> o.x));
            for (GameObject object : drawOrder) {
                if (!object.alive) continue;
                int sx = worldToScreenX(object.x);
                int sy = worldToScreenY(object.y);
                int ex = worldToScreenX(object.x + 1);
                int ey = worldToScreenY(object.y + 1);
                int w = Math.max(1, ex - sx);
                int h = Math.max(1, ey - sy);
                if (ex < 0 || ey < 0 || sx > getWidth() || sy > getHeight()) continue;
                drawObject(g2, object, sx, sy, w, h);
            }
        }

        private void drawEvolutionChart(Graphics2D g2) {
            List<int[]> history = world.populationHistory;
            if (history.size() < 2) return;
            int panelWidth = 360;
            int panelHeight = 112;
            int x = getWidth() - panelWidth - 14;
            int y = 42;
            g2.setColor(new Color(3, 8, 13, 218));
            g2.fillRoundRect(x, y, panelWidth, panelHeight, 10, 10);
            g2.setColor(new Color(95, 125, 150, 190));
            g2.drawRoundRect(x, y, panelWidth, panelHeight, 10, 10);
            g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 10));
            g2.setColor(new Color(210, 225, 238));
            g2.drawString("POPULATION / TEAM", x + 10, y + 15);

            int max = 1;
            for (int[] sample : history) {
                for (int team = 1; team <= TEAM_COUNT; team++) max = Math.max(max, sample[team]);
            }
            int left = x + 10, top = y + 24, graphWidth = panelWidth - 20, graphHeight = 66;
            g2.setColor(new Color(55, 70, 85));
            g2.drawLine(left, top + graphHeight, left + graphWidth, top + graphHeight);
            g2.drawLine(left, top, left, top + graphHeight);
            Color[] colors = {new Color(70, 165, 245), new Color(238, 94, 102),
                    new Color(86, 202, 135), new Color(190, 125, 235),
                    new Color(245, 190, 65), new Color(65, 210, 205)};
            for (int team = 0; team < TEAM_COUNT; team++) {
                g2.setColor(colors[team]);
                for (int i = 1; i < history.size(); i++) {
                    int x1 = left + (i - 1) * graphWidth / Math.max(1, history.size() - 1);
                    int x2 = left + i * graphWidth / Math.max(1, history.size() - 1);
                    int y1 = top + graphHeight - history.get(i - 1)[team + 1] * graphHeight / max;
                    int y2 = top + graphHeight - history.get(i)[team + 1] * graphHeight / max;
                    g2.drawLine(x1, y1, x2, y2);
                }
            }
            g2.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 9));
            int legendY = y + panelHeight - 8;
            int legendX = x + 12;
            for (int team = 0; team < TEAM_COUNT; team++) {
                g2.setColor(colors[team]);
                g2.fillRect(legendX, legendY - 7, 7, 7);
                g2.drawString("T" + (team + 1) + ":" + world.teamPopulationCount(team), legendX + 10, legendY);
                legendX += 55;
            }
        }

        private void drawObject(Graphics2D g2, GameObject object, int x, int y, int w, int h) {
            if (zoom < 5.2) {
                int markerSize = Math.max(3, Math.min(7, (int) Math.ceil(zoom * 1.15)));
                int cx = x + w / 2, cy = y + h / 2;
                if (object.type.equals("CREATURE") || object.type.equals("HUNTER")
                        || object.type.equals("WANDERER") || object.type.equals("BRUISER")) {
                    g2.setColor(object.color);
                    if (object.type.equals("BRUISER")) {
                        g2.fillRect(cx - markerSize / 2, cy - markerSize / 2, markerSize, markerSize);
                    } else {
                        g2.fillOval(cx - markerSize / 2, cy - markerSize / 2, markerSize, markerSize);
                    }
                    g2.setColor(new Color(8, 18, 24, 220));
                    g2.drawOval(cx - markerSize / 2, cy - markerSize / 2, markerSize, markerSize);
                    if (object.value("unitLevel") >= 2.0) {
                        g2.setColor(new Color(255, 238, 150));
                        g2.drawOval(cx - markerSize / 2 - 1, cy - markerSize / 2 - 1,
                                markerSize + 2, markerSize + 2);
                    }
                } else if (object.type.equals("GEM")) {
                    g2.setColor(new Color(100, 242, 255));
                    int r = markerSize / 2 + 1;
                    g2.fillPolygon(new int[]{cx, cx + r, cx, cx - r},
                            new int[]{cy - r, cy, cy + r, cy}, 4);
                } else if (object.type.equals("WATER")) {
                    g2.setColor(new Color(75, 190, 255));
                    g2.fillOval(cx - markerSize / 2, cy - markerSize / 2, markerSize, markerSize);
                } else if (object.type.equals("FOOD")) {
                    g2.setColor(new Color(155, 245, 105));
                    g2.fillOval(cx - markerSize / 2, cy - markerSize / 2, markerSize, markerSize);
                } else if (object.type.equals("SEED")) {
                    g2.setColor(new Color(238, 197, 105));
                    g2.fillOval(cx - markerSize / 2, cy - markerSize / 2, markerSize, markerSize);
                } else if (object.type.equals("PLANT") || object.type.equals("TREE")) {
                    g2.setColor(object.color);
                    g2.fillOval(cx - markerSize / 2, cy - markerSize / 2, markerSize, markerSize);
                    g2.setColor(new Color(35, 75, 43));
                    g2.drawOval(cx - markerSize / 2, cy - markerSize / 2, markerSize, markerSize);
                } else if (object.type.equals("BUILDING") || object.type.equals("DEPOT")) {
                    g2.setColor(object.color);
                    g2.fillRect(cx - markerSize / 2, cy - markerSize / 2, markerSize, markerSize);
                    g2.setColor(Color.WHITE);
                    g2.drawRect(cx - markerSize / 2, cy - markerSize / 2, markerSize, markerSize);
                }
                if (object.id.equals(selectedObjectId)) {
                    g2.setColor(Color.WHITE);
                    g2.drawOval(cx - markerSize / 2 - 2, cy - markerSize / 2 - 2,
                            markerSize + 4, markerSize + 4);
                }
                return;
            }
            int inset = Math.max(1, (int) Math.round(zoom * 0.07));
            int ix = x + inset, iy = y + inset;
            int iw = Math.max(1, w - inset * 2), ih = Math.max(1, h - inset * 2);
            if (object.type.equals("DIRT")) {
                g2.setColor(object.color);
                g2.fillRect(ix, iy, iw, ih);
                g2.setColor(new Color(176, 124, 82));
                if (iw > 9 && ih > 5) g2.drawLine(ix + 2, iy + ih / 2, ix + iw - 2, iy + ih / 2);
            } else if (object.type.equals("WALL")) {
                g2.setColor(object.color);
                g2.fillRect(ix, iy, iw, ih);
                g2.setColor(new Color(120, 143, 163));
                if (iw > 8 && ih > 8) g2.drawRect(ix + 2, iy + 2, iw - 4, ih - 4);
            } else if (object.type.equals("ROCK")) {
                g2.setColor(object.color);
                g2.fillOval(ix + 1, iy + 1, Math.max(1, iw - 2), Math.max(1, ih - 2));
                g2.setColor(new Color(220, 230, 239));
                if (iw > 9) g2.drawOval(ix + iw / 4, iy + ih / 4, Math.max(2, iw / 2), Math.max(2, ih / 2));
            } else if (object.type.equals("GEM")) {
                g2.setColor(object.color);
                int[] xs = {x + w / 2, x + w * 4 / 5, x + w / 2, x + w / 5};
                int[] ys = {y + h / 6, y + h / 2, y + h * 5 / 6, y + h / 2};
                g2.fillPolygon(xs, ys, 4);
                int stack = (int) object.value("stack");
                if (stack > 1 && w > 14 && h > 14) {
                    g2.setColor(Color.WHITE);
                    g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, Math.max(10, Math.min(16, w / 2))));
                    g2.drawString(Integer.toString(stack), x + w - 12, y + 13);
                }
            } else if (object.type.equals("FOOD")) {
                if (object.value("plantFruit") > 0.0) {
                    g2.setColor(new Color(242, 170, 72));
                    g2.fillOval(ix, iy, iw, ih);
                    g2.setColor(new Color(255, 232, 175));
                    if (iw > 8) g2.drawOval(ix + iw / 4, iy + ih / 4, Math.max(2, iw / 2), Math.max(2, ih / 2));
                } else {
                    g2.setColor(object.color);
                    int cx = x + w / 2, cy = y + h / 2;
                    int r = Math.max(2, Math.min(w, h) / 4);
                    int[] xs = {cx, cx + r, cx, cx - r};
                    int[] ys = {cy - r, cy, cy + r, cy};
                    g2.fillPolygon(xs, ys, 4);
                    if (w > 15 && h > 15) {
                        g2.setColor(new Color(220, 255, 220));
                        g2.drawOval(cx - 1, cy - 1, 2, 2);
                    }
                }
            } else if (object.type.equals("WATER")) {
                g2.setColor(new Color(35, 122, 205, 235));
                g2.fillOval(ix, iy, iw, ih);
                g2.setColor(new Color(174, 231, 255));
                if (iw > 10) g2.drawArc(ix + iw / 5, iy + ih / 3, Math.max(2, iw * 3 / 5), Math.max(2, ih / 3), 0, 180);
            } else if (object.type.equals("SEED")) {
                g2.setColor(object.color);
                g2.fillOval(x + w / 3, y + h / 3, Math.max(3, w / 3), Math.max(3, h / 3));
                g2.setColor(new Color(128, 202, 106));
                g2.drawLine(x + w / 2, y + h / 2, x + w * 2 / 3, y + h / 4);
            } else if (object.type.equals("PLANT")) {
                int mid = x + w / 2;
                g2.setColor(new Color(105, 78, 49));
                g2.fillRect(mid - Math.max(1, w / 12), y + h / 2, Math.max(2, w / 6), Math.max(2, h / 2));
                g2.setColor(object.color);
                int leaf = Math.max(4, Math.min(w, h) / 2);
                int species = Math.max(0, Math.min(5, (int) object.value("species")));
                if (species == 0) {
                    for (int petal = 0; petal < 5; petal++) {
                        double angle = petal * Math.PI * 2.0 / 5.0;
                        int px = mid + (int) (Math.cos(angle) * leaf / 3.0);
                        int py = y + h / 3 + (int) (Math.sin(angle) * leaf / 3.0);
                        g2.fillOval(px - Math.max(2, leaf / 4), py - Math.max(2, leaf / 4),
                                Math.max(4, leaf / 2), Math.max(4, leaf / 2));
                    }
                } else if (species == 4) {
                    g2.fillRoundRect(mid - Math.max(2, leaf / 5), y + h / 5,
                            Math.max(4, leaf * 2 / 5), Math.max(4, h * 2 / 3), 8, 8);
                    g2.drawLine(mid - leaf / 4, y + h / 2, mid - leaf / 2, y + h / 3);
                    g2.drawLine(mid + leaf / 4, y + h / 2, mid + leaf / 2, y + h / 3);
                } else {
                    g2.fillOval(mid - leaf / 2, y + h / 8, leaf, leaf);
                    if (species == 1 || species == 5) {
                        g2.drawLine(mid, y + h / 3, mid - leaf / 2, y + h / 10);
                        g2.drawLine(mid, y + h / 3, mid + leaf / 2, y + h / 10);
                    }
                }
            } else if (object.type.equals("TREE")) {
                int mid = x + w / 2;
                g2.setColor(new Color(105, 78, 49));
                g2.fillRect(mid - Math.max(1, w / 10), y + h / 2, Math.max(2, w / 5), Math.max(2, h / 2));
                g2.setColor(object.color);
                int crown = Math.max(5, Math.min(w, h) * 3 / 4);
                int species = Math.max(0, Math.min(5, (int) object.value("species")));
                if (species == 4) {
                    g2.fillRoundRect(mid - Math.max(2, crown / 5), y + h / 8,
                            Math.max(4, crown * 2 / 5), Math.max(5, h * 4 / 5), 10, 10);
                    g2.drawLine(mid - crown / 5, y + h / 3, mid - crown / 2, y + h / 4);
                    g2.drawLine(mid + crown / 5, y + h / 2, mid + crown / 2, y + h / 3);
                } else {
                    g2.fillOval(mid - crown / 2, y + h / 10, crown, crown);
                    if (w > 15) {
                        g2.fillOval(mid - crown * 3 / 4, y + h / 3, crown / 2, crown / 2);
                        g2.fillOval(mid + crown / 4, y + h / 4, crown / 2, crown / 2);
                    }
                    if (species == 0) {
                        g2.setColor(new Color(248, 215, 105));
                        g2.fillOval(mid - crown / 8, y + h / 4,
                                Math.max(3, crown / 4), Math.max(3, crown / 4));
                    }
                }
            } else if (object.type.equals("EXIT")) {
                g2.setColor(object.color);
                g2.fillRoundRect(ix, iy, iw, ih, Math.max(3, iw / 4), Math.max(3, ih / 4));
                g2.setColor(Color.WHITE);
                if (iw > 9 && ih > 9) g2.drawRect(ix + iw / 4, iy + ih / 6, iw / 2, ih * 2 / 3);
            } else if (object.type.equals("BUILDING")) {
                g2.setColor(object.color);
                g2.fillRect(ix, iy, iw, ih);
                g2.setColor(new Color(65, 45, 25));
                if (iw > 12 && ih > 12) {
                    g2.drawRect(ix + iw / 5, iy + ih / 5, iw * 3 / 5, ih * 3 / 5);
                    g2.drawLine(ix + iw / 2, iy + ih / 5, ix + iw / 2, iy + ih * 4 / 5);
                }
                if (iw > 22 && ih > 22) {
                    g2.setColor(Color.WHITE);
                    g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, Math.max(9, Math.min(12, iw / 4))));
                    g2.drawString(Integer.toString((int) object.value("storedResources")), ix + 2, iy + ih - 3);
                }
            } else if (object.type.equals("DEPOT")) {
                g2.setColor(object.color);
                g2.fillRoundRect(ix, iy, iw, ih, Math.max(3, iw / 5), Math.max(3, ih / 5));
                g2.setColor(new Color(45, 35, 24));
                if (iw > 12 && ih > 12) {
                    g2.drawRect(ix + iw / 5, iy + ih / 5, iw * 3 / 5, ih * 3 / 5);
                    g2.drawString(Integer.toString((int) object.value("storedGems")),
                            ix + 2, iy + ih - 3);
                }
            } else if (object.type.equals("BRUISER")) {
                g2.setColor(object.color);
                g2.fillRect(ix + 1, iy + 1, Math.max(1, iw - 2), Math.max(1, ih - 2));
                g2.setColor(Color.WHITE);
                if (iw > 12 && ih > 12) g2.drawOval(ix + iw / 4, iy + ih / 4, iw / 2, ih / 2);
            } else if (object.type.equals("PLAYER")) {
                g2.setColor(object.color);
                g2.fillOval(ix + 1, iy + 1, Math.max(1, iw - 2), Math.max(1, ih - 2));
                g2.setColor(Color.BLACK);
                if (iw > 10) g2.drawOval(ix + iw / 4, iy + ih / 4, iw / 2, ih / 2);
            } else if (object.type.equals("CREATURE")) {
                int role = Math.max(0, Math.min(4, (int) Math.round(object.value("ecologyRole"))));
                g2.setColor(object.color);
                if (role == 1) g2.fillRect(ix + 2, iy + 2, Math.max(1, iw - 4), Math.max(1, ih - 4));
                else if (role == 3) {
                    int cx = ix + iw / 2, cy = iy + ih / 2, radius = Math.max(2, Math.min(iw, ih) / 2 - 2);
                    g2.fillPolygon(new int[]{cx, cx + radius, cx, cx - radius},
                            new int[]{cy - radius, cy, cy + radius, cy}, 4);
                } else if (role == 4) {
                    int cx = ix + iw / 2;
                    g2.fillPolygon(new int[]{cx, ix + iw - 2, ix + 2},
                            new int[]{iy + 2, iy + ih - 2, iy + ih - 2}, 3);
                } else g2.fillOval(ix + 1, iy + 1, Math.max(1, iw - 2), Math.max(1, ih - 2));
                if (object.value("unitLevel") >= 2.0) {
                    g2.setColor(new Color(255, 238, 150));
                    g2.setStroke(new BasicStroke(Math.max(1.2f, (float) (zoom * 0.09))));
                    g2.drawOval(ix + 1, iy + 1, Math.max(1, iw - 2), Math.max(1, ih - 2));
                }
                g2.setColor(new Color(12, 18, 25));
                if (iw > 10) {
                    g2.fillOval(ix + iw / 4, iy + ih / 3, Math.max(2, iw / 8), Math.max(2, ih / 8));
                    g2.fillOval(ix + iw * 5 / 8, iy + ih / 3, Math.max(2, iw / 8), Math.max(2, ih / 8));
                }
                if (iw > 24) {
                    g2.setColor(Color.WHITE);
                    g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 9));
                    String label = object.value("unitLevel") >= 2.0 ? "L2" : "G" + (int) object.value("generation");
                    g2.drawString(label, ix + 2, iy + ih - 3);
                } else if (iw > 12 && ih > 12) {
                    g2.setColor(new Color(8, 15, 22));
                    g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, Math.max(8, Math.min(11, iw / 2))));
                    g2.drawString(new String[]{"G", "H", "O", "C", "S"}[role],
                            ix + Math.max(1, iw / 3), iy + ih - Math.max(2, ih / 5));
                }
            } else if (object.type.equals("HUNTER")) {
                g2.setColor(object.color);
                g2.fillOval(ix + 1, iy + 1, Math.max(1, iw - 2), Math.max(1, ih - 2));
                g2.setColor(Color.WHITE);
                if (iw > 10) {
                    g2.fillOval(ix + iw / 4, iy + ih / 3, Math.max(2, iw / 7), Math.max(2, ih / 7));
                    g2.fillOval(ix + iw * 3 / 5, iy + ih / 3, Math.max(2, iw / 7), Math.max(2, ih / 7));
                }
            } else {
                g2.setColor(object.color);
                g2.fillOval(ix + 1, iy + 1, Math.max(1, iw - 2), Math.max(1, ih - 2));
            }

            if (object.id.equals(selectedObjectId)) {
                g2.setColor(new Color(255, 255, 255, 220));
                g2.setStroke(new BasicStroke(Math.max(1f, (float) (zoom * 0.04))));
                g2.drawRect(x + 1, y + 1, Math.max(1, w - 2), Math.max(1, h - 2));
            }
        }

        private void drawOverlay(Graphics2D g2) {
            // Keep the canvas HUD above the playfield so that it never hides GameObjects.
            g2.setColor(new Color(3, 8, 13, 225));
            g2.fillRoundRect(10, 5, Math.min(getWidth() - 20, 1100), 144, 9, 9);
            g2.setColor(new Color(100, 235, 190));
            g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 11));
            g2.drawString("MATRIXGAME UNIVERSAL GRID LAB v0.13.3 | EVOLUTION QUEST v6", 20, 21);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 10));
            String modeStats = world.evolutionMode
                    ? String.format(Locale.ROOT, "Pop:%d +%d -%d | Chunks:%d active/%d parked",
                            world.creatureCount(), world.births, world.deaths,
                            world.activeChunkCount(), world.dormantChunkCount())
                    : String.format(Locale.ROOT, "Objects:%d", world.objects.size());
            int cameraChunkX = (int) Math.floor(cameraX / INFINITY_CHUNK_SIZE);
            int cameraChunkY = (int) Math.floor(cameraY / INFINITY_CHUNK_SIZE);
            int cameraBiome = frontierBiomeIndex(world.seed, cameraChunkX, cameraChunkY);
            g2.drawString(String.format(Locale.ROOT,
                    "%s | %s | Tick:%d | %s | Chunk:%d,%d %s | Zoom:%.2fx",
                    world.evolutionMode ? "EVOLUTION" : (playerMode ? "PLAYER" : "EDITOR"),
                    actionMode.label, world.tick, modeStats, cameraChunkX, cameraChunkY,
                    BIOME_NAMES[cameraBiome], zoom), 20, 38);
            g2.setColor(new Color(190, 205, 218));
            g2.drawString("INFINITY CANVAS · keine Spielfeldgrenze · signierte Koordinaten · Rechtsziehen = reisen",
                    20, 53);
            g2.setColor(new Color(155, 195, 220));
            g2.drawString("TEAMS: 1 AZUR  2 KORALLE  3 JADE  4 VIOLETT  5 AMBER  6 CYAN"
                    + " | Rollen: G Gatherer H Herbivore O Omnivore C Carnivore S Scout", 20, 68);
            if (world.evolutionMode) {
                g2.setColor(new Color(150, 225, 175));
                g2.drawString("BIODIVERSITÄT: " + world.habitatSpeciesDiversity() + "/6 Arten | Wasser "
                        + world.countType("WATER") + " | Samen " + world.countType("SEED")
                        + " | Pflanzen " + world.countType("PLANT") + " | Bäume " + world.countType("TREE")
                        + " | Früchte " + world.fruitsProduced + "/" + world.fruitsHarvested
                        + " | Flourishing-Modell " + String.format(Locale.ROOT, "%.1f", collectiveFlourishingIndex(world)),
                        20, 83);
                g2.setColor(new Color(190, 218, 234));
                g2.drawString("KLIMA: " + world.currentSeasonName()
                        + " | Ø aktive Bodenfeuchte " + String.format(Locale.ROOT, "%.2f", world.averageSoilMoisture)
                        + " | aktive Chunks " + world.activeChunkCount()
                        + " | ruhende Chunks " + world.dormantChunkCount(), 20, 98);
                g2.setColor(new Color(245, 210, 135));
                g2.drawString("ÖKONOMIE: " + world.economyHudSummary(), 20, 113);
                g2.setColor(new Color(185, 218, 245));
                g2.drawString("LEBEN: " + world.ecologyRoleSummary()
                        + " | Teams: " + world.teamPopulationSummary()
                        + (world.blueLineageChallengeEnabled ? " | BLAUE QUEST AKTIV" : " | OFFENE BIOSPHÄRE"), 20, 128);
            }
        }
    }

    // ---------------------------------------------------------------------
    // 5) Deterministic headless tests
    // ---------------------------------------------------------------------

    private static void runSelfTests() {
        int passed = 0;

        // The Evolution world is an active signed-coordinate chunk world.
        GameWorld infiniteWorldA = GameWorld.createEvolutionScenario(515151L, 80, 60);
        int chunksBefore = infiniteWorldA.loadedChunkCount();
        check(infiniteWorldA.inside(-1, -1) && infiniteWorldA.inside(80, 60)
                        && infiniteWorldA.inside(250_000, -300_000),
                "Evolution coordinates must remain valid beyond every side of the starter area"); passed++;
        int generatedA = infiniteWorldA.ensureChunksAround(-130, -70, -65, -1);
        check(generatedA > 0 && infiniteWorldA.proceduralChunkCount() > 0
                        && infiniteWorldA.loadedChunkCount() > chunksBefore,
                "Exploring negative coordinates must load real procedural chunks"); passed++;
        check(infiniteWorldA.objects.stream().anyMatch(object -> object.alive
                        && object.x < 0 && object.y < 0
                        && Set.of("WATER", "SEED", "PLANT", "TREE").contains(object.type)),
                "Generated signed chunks must contain active habitat entities, not only painted scenery"); passed++;
        GameWorld infiniteWorldB = GameWorld.createEvolutionScenario(515151L, 80, 60);
        infiniteWorldB.ensureChunksAround(-130, -70, -65, -1);
        List<String> chunkSignatureA = infiniteWorldA.objects.stream()
                .filter(object -> object.alive && object.x < 0 && object.y < 0)
                .map(object -> object.type + ":" + object.x + ":" + object.y + ":"
                        + (int) object.value("species") + ":" + object.name).sorted().toList();
        List<String> chunkSignatureB = infiniteWorldB.objects.stream()
                .filter(object -> object.alive && object.x < 0 && object.y < 0)
                .map(object -> object.type + ":" + object.x + ":" + object.y + ":"
                        + (int) object.value("species") + ":" + object.name).sorted().toList();
        check(chunkSignatureA.equals(chunkSignatureB),
                "The same world seed must recreate the same unexplored chunk ecology deterministically"); passed++;
        check(infiniteWorldA.habitatSpeciesDiversity() == HABITAT_SPECIES_NAMES.length,
                "The starter habitat must expose all six distinct plant species"); passed++;
        boolean foundChunkCrossing = false;
        for (int y = -120; y < -1 && !foundChunkCrossing; y++) {
            int x = -65;
            if (infiniteWorldA.objectsAt(x, y).isEmpty()
                    && infiniteWorldA.objectsAt(x + 1, y).isEmpty()) {
                GameObject traveller = infiniteWorldA.object("chunk-traveller", "PLAYER",
                        "Chunk-Reisender", "●", Color.YELLOW, x, y, true, 100, new IdleController());
                infiniteWorldA.addObject(traveller);
                foundChunkCrossing = infiniteWorldA.move(traveller, Direction.RIGHT)
                        && traveller.x == -64 && traveller.y == y;
                break;
            }
        }
        check(foundChunkCrossing,
                "A unit must cross the negative chunk seam without hitting an invisible map wall"); passed++;

        // Crystal brush backing: place an eight-crystal stack into the active GameWorld.
        GameWorld crystalWorld = emptyWorld(40, 28);
        crystalWorld.evolutionMode = true;
        int[] crystalCell = null;
        for (int y = 2; y < crystalWorld.height - 2 && crystalCell == null; y++) {
            for (int x = 2; x < crystalWorld.width - 2; x++) {
                if (crystalWorld.objectsAt(x, y).isEmpty()) {
                    crystalCell = new int[]{x, y};
                    break;
                }
            }
        }
        check(crystalCell != null, "Crystal brush test must find a free world cell"); passed++;
        GameObject placedCrystal = crystalWorld.placeCrystal(crystalCell[0], crystalCell[1], 8);
        check(placedCrystal != null && placedCrystal.type.equals("GEM")
                        && placedCrystal.value("stack") == 8.0
                        && crystalWorld.objectsAt(crystalCell[0], crystalCell[1]).contains(placedCrystal)
                        && crystalWorld.countType("GEM") > 0,
                "Crystal placement must create a visible, collectable eight-unit GEM stack"); passed++;
        check(crystalWorld.placeCrystal(crystalCell[0], crystalCell[1], 8) == null,
                "Crystal placement must reject occupied cells without duplicating resources"); passed++;

        // Performance indexes must stay coherent when adding, moving and removing GameObjects.
        check(infiniteWorldA.spatialIndexesConsistent(),
                "Spatial cell/chunk/ID/type indexes must match the initial world"); passed++;
        GameObject indexedTraveller = infiniteWorldA.objects.stream()
                .filter(object -> object.type.equals("CREATURE")).findFirst().orElseThrow();
        int oldIndexedX = indexedTraveller.x, oldIndexedY = indexedTraveller.y;
        check(infiniteWorldA.objectsAt(oldIndexedX, oldIndexedY).contains(indexedTraveller),
                "Cell index must find the exact GameObject at its current position"); passed++;
        infiniteWorldA.relocateObject(indexedTraveller, oldIndexedX - 1, oldIndexedY);
        check(infiniteWorldA.spatialIndexesConsistent()
                        && !infiniteWorldA.objectsAt(oldIndexedX, oldIndexedY).contains(indexedTraveller)
                        && infiniteWorldA.objectsAt(oldIndexedX - 1, oldIndexedY).contains(indexedTraveller),
                "Moving an object must update all spatial indexes atomically"); passed++;
        GameObject parkedFlora = infiniteWorldA.objects.stream()
                .filter(object -> object.x < -1 && object.y < -1
                        && (object.type.equals("PLANT") || object.type.equals("TREE")))
                .findFirst().orElseThrow();
        parkedFlora.set("age", 42.0);
        int parkedX = parkedFlora.x, parkedY = parkedFlora.y;
        int parked = infiniteWorldA.trimInactiveChunks(0, 0, 79, 59);
        check(parked > 0 && infiniteWorldA.dormantChunkCount() > 0
                        && !infiniteWorldA.objects.contains(parkedFlora)
                        && infiniteWorldA.objectsAt(parkedX, parkedY).contains(parkedFlora),
                "Off-screen ecology without active agents must sleep while remaining addressable"); passed++;
        check(infiniteWorldA.spatialIndexesConsistent(),
                "ID and type indexes must include dormant objects while active spatial indexes exclude them"); passed++;
        infiniteWorldA.ensureChunksAround(parkedX, parkedY, parkedX, parkedY);
        check(infiniteWorldA.objects.contains(parkedFlora) && parkedFlora.value("age") == 42.0
                        && infiniteWorldA.spatialIndexesConsistent(),
                "Revisiting a chunk must wake the same entities and retain their modified state"); passed++;

        // Seasonal climate modifies moisture; dry summer conditions should be measurably drier than spring.
        GameWorld climateWorld = GameWorld.createEvolutionScenario(616161L, 80, 60);
        GameObject climatePlant = climateWorld.objects.stream()
                .filter(object -> object.type.equals("PLANT") || object.type.equals("TREE"))
                .findFirst().orElseThrow();
        climatePlant.set("biome", 2.0);
        climatePlant.set("soilMoisture", 0.90);
        climateWorld.tick = 0;
        climateWorld.updateSeasonalClimate();
        double springMoisture = climatePlant.value("soilMoisture");
        climateWorld.tick = SEASON_LENGTH_TICKS;
        climateWorld.updateSeasonalClimate();
        double summerMoisture = climatePlant.value("soilMoisture");
        check(climateWorld.seasonIndex == 1 && "Sommer".equals(climateWorld.currentSeasonName())
                        && summerMoisture < springMoisture,
                "Seasonal climate must shift to summer and lower soil moisture in the wetland fixture"); passed++;
        check(climateWorld.averageSoilMoisture >= 0.0 && climateWorld.averageSoilMoisture <= 1.0,
                "Climate HUD average moisture must remain normalized"); passed++;

        MinimaxDemo minimaxFixture = minimaxDemo();
        check(minimaxFixture.value() == 3,
                "Minimax and alpha-beta must preserve the best guaranteed branch value"); passed++;
        check(minimaxFixture.prunedLeaves() > 0
                        && minimaxFixture.evaluatedLeaves() < minimaxFixture.totalLeaves(),
                "Alpha-beta must prune at least one teaching-tree leaf"); passed++;

        // Unit Fight adapter projects existing GameObjects into a separate tactical copy.
        GameWorld adapterWorld = emptyWorld(8, 8);
        GameObject adapterUnit = adapterWorld.getObject("player");
        adapterUnit.set("team", 1.0);
        adapterUnit.set("hp", 2.0);
        adapterUnit.set("maxHp", 5.0);
        adapterUnit.set("attackDamage", 3.0);
        adapterUnit.set("armor", 0.5);
        adapterUnit.set("energy", 7.0);
        UnitFightProfile adapted = UnitFightProfile.from(adapterUnit);
        check(adapted.team() == 1 && adapted.hp() == 2.0 && adapted.maxHp() == 5.0
                        && adapted.attackDamage() == 3.0 && adapted.armor() == 0.5 && adapted.energy() == 7.0,
                "Unit Fight adapter must preserve team, health, attack, armor and energy values"); passed++;
        List<UnitFightProfile> tacticalFixture = List.of(
                new UnitFightProfile("t0-a", 0, 6.0, 6.0, 2.2, 0.2, 10.0),
                new UnitFightProfile("t0-b", 0, 5.0, 5.0, 1.8, 0.3, 8.0),
                new UnitFightProfile("t1-a", 1, 5.5, 5.5, 2.0, 0.1, 9.0),
                new UnitFightProfile("t1-b", 1, 5.0, 5.0, 1.7, 0.2, 8.0));
        UnitFightResult tacticalResult = simulateUnitFightArena(tacticalFixture, 12);
        check(tacticalResult.rounds() > 0 && tacticalResult.rounds() <= 12
                        && tacticalResult.events().size() == tacticalResult.rounds(),
                "Unit Fight arena must execute a bounded and fully logged tactical sequence"); passed++;
        check(tacticalResult.survivorsTeam0() + tacticalResult.survivorsTeam1() <= tacticalFixture.size()
                        && tacticalResult.collectiveSurvivalScore() >= 0.0
                        && tacticalResult.collectiveSurvivalScore() <= 100.0,
                "Unit Fight must report bounded survivors separately from shared survival quality"); passed++;

        // Camera navigation must not mutate simulation coordinates or entity state.
        GameWorld cameraWorld = emptyWorld(10, 10);
        GameObject cameraPlayer = cameraWorld.getObject("player");
        int entityXBeforeCameraMove = cameraPlayer.x;
        int entityYBeforeCameraMove = cameraPlayer.y;
        WorldCanvas cameraProbe = new WorldCanvas(cameraWorld);
        double cameraXBefore = cameraProbe.cameraX;
        double cameraYBefore = cameraProbe.cameraY;
        cameraProbe.panByCells(3.0, -2.0);
        check(cameraProbe.cameraX == cameraXBefore + 3.0
                        && cameraProbe.cameraY == cameraYBefore - 2.0
                        && cameraPlayer.x == entityXBeforeCameraMove
                        && cameraPlayer.y == entityYBeforeCameraMove,
                "Camera panning must move only the view, never simulation entities"); passed++;

        double zoomBefore = cameraProbe.zoom;
        cameraProbe.zoomBy(1.12);
        check(Math.abs(cameraProbe.zoom - zoomBefore * 1.12) < 1.0e-9,
                "Keyboard zoom must apply its requested positive factor"); passed++;

        cameraProbe.setSize(800, 600);
        double anchorWorldX = cameraProbe.screenToWorldX(180);
        double anchorWorldY = cameraProbe.screenToWorldY(220);
        cameraProbe.zoomAtScreenPoint(180, 220, 2.0);
        check(Math.abs(cameraProbe.screenToWorldX(180) - anchorWorldX) < 1.0e-9
                        && Math.abs(cameraProbe.screenToWorldY(220) - anchorWorldY) < 1.0e-9,
                "Cursor-anchored zoom must keep the pointed world position under the mouse"); passed++;

        cameraProbe.zoom = 120.0;
        double highZoomCameraX = cameraProbe.cameraX;
        double highZoomCameraY = cameraProbe.cameraY;
        int highZoomScreenX = cameraProbe.worldToScreenX(cameraPlayer.x);
        int highZoomScreenY = cameraProbe.worldToScreenY(cameraPlayer.y);
        cameraProbe.panByPixels(240.0, -120.0);
        check(Math.abs(cameraProbe.cameraX - (highZoomCameraX - 2.0)) < 1.0e-9
                        && Math.abs(cameraProbe.cameraY - (highZoomCameraY + 1.0)) < 1.0e-9
                        && cameraProbe.worldToScreenX(cameraPlayer.x) == highZoomScreenX + 240
                        && cameraProbe.worldToScreenY(cameraPlayer.y) == highZoomScreenY - 120
                        && cameraPlayer.x == entityXBeforeCameraMove
                        && cameraPlayer.y == entityYBeforeCameraMove,
                "Right-drag pixel navigation must remain exact at 120x zoom without moving entities"); passed++;

        double zoomAfterValidChange = cameraProbe.zoom;
        double cameraXAfterValidMove = cameraProbe.cameraX;
        cameraProbe.zoomBy(Double.NaN);
        cameraProbe.panByCells(Double.POSITIVE_INFINITY, 1.0);
        check(cameraProbe.zoom == zoomAfterValidChange && cameraProbe.cameraX == cameraXAfterValidMove,
                "Non-finite camera input must be ignored safely"); passed++;

        cameraProbe.zoomBy(1.0e9);
        check(cameraProbe.zoom == WorldCanvas.MAX_ZOOM,
                "Camera zoom must respect the established maximum"); passed++;
        cameraProbe.zoomBy(1.0e-9);
        check(cameraProbe.zoom == WorldCanvas.MIN_ZOOM,
                "Camera zoom must respect the established minimum"); passed++;

        GameWorld followWorld = emptyWorld(80, 60);
        GameObject followA = followWorld.object("follow-a", "CREATURE", "Team 3 A", "●",
                Color.GREEN, 10, 12, true, 40, new EvolutionController());
        followA.set("team", 2.0);
        GameObject followB = followWorld.object("follow-b", "CREATURE", "Team 3 B", "●",
                Color.GREEN, 14, 16, true, 40, new EvolutionController());
        followB.set("team", 2.0);
        followWorld.evolutionMode = true;
        followWorld.addObject(followA);
        followWorld.addObject(followB);
        WorldCanvas followProbe = new WorldCanvas(followWorld);
        followProbe.setSize(800, 600);
        followProbe.focusOnTeam(2);
        check(followProbe.followTeam == 2 && Math.abs(followProbe.cameraX - 12.5) < 1.0e-9
                        && Math.abs(followProbe.cameraY - 14.5) < 1.0e-9
                        && followProbe.zoom >= 3.8 && followProbe.zoom <= 11.5,
                "Team focus must centre the camera on that team's active units at a readable zoom"); passed++;
        followWorld.relocateObject(followA, 25, 30);
        followWorld.relocateObject(followB, 29, 34);
        double previousFollowX = followProbe.cameraX;
        followProbe.updateCameraFollow();
        check(followProbe.cameraX > previousFollowX && followProbe.followTeam == 2,
                "Team follow must keep the active settlement in view after its units move"); passed++;
        followProbe.fitWorld();
        check(followProbe.followTeam == -1,
                "World overview must release team follow so the user can freely explore"); passed++;

        List<GameAction> catalog = GameAction.allActionOptions();
        check(catalog.size() == 49, "Action catalog must contain 1 WAIT + 4 MOVE + 44 typed interactions"); passed++;
        check(catalog.contains(GameAction.waitAction())
                        && catalog.contains(GameAction.move(Direction.UP))
                        && catalog.contains(GameAction.interact(Direction.LEFT, InteractionType.DIG))
                        && catalog.contains(GameAction.interact(Direction.DOWN, InteractionType.BUILD)),
                "Catalog must include WAIT, MOVE and every directional interaction family"); passed++;

        // HUMAN mode must suppress the unit's AI controller when no manual action is queued.
        GameWorld controlWorld = emptyWorld(10, 10);
        final int[] aiCalls = {0};
        GameObject controlled = controlWorld.object("test-unit", "TEST_UNIT", "Test Unit", "U", Color.CYAN,
                4, 4, true, 50, new ObjectController() {
                    @Override public GameAction chooseAction(Perception perception) {
                        aiCalls[0]++;
                        return GameAction.move(Direction.RIGHT);
                    }
                    @Override public String name() { return "COUNTING_TEST_CONTROLLER"; }
                });
        controlWorld.addObject(controlled);
        controlWorld.setHumanControlled(controlled.id, true);
        controlWorld.tick();
        check(aiCalls[0] == 0 && controlled.x == 4,
                "A human-controlled unit must not run its AI when no manual action is queued"); passed++;
        controlWorld.submitAction(controlled.id, GameAction.move(Direction.LEFT));
        controlWorld.tick();
        check(aiCalls[0] == 0 && controlled.x == 3,
                "A human-controlled unit must execute the human action without AI interference"); passed++;
        controlWorld.setHumanControlled(controlled.id, false);
        controlWorld.tick();
        check(aiCalls[0] > 0, "Switching back to AI must restore its controller"); passed++;

        // Direction and MOVE remain exactly one adjacent cell.
        GameWorld world = emptyWorld(10, 10);
        GameObject player = world.getObject("player");
        int startX = player.x, startY = player.y;
        world.submitAction(player.id, GameAction.move(Direction.RIGHT)); world.tick();
        check(player.x == startX + 1 && player.y == startY, "MOVE(RIGHT) must change only gridX by one"); passed++;

        // DIG requires both actor capability and a diggable target.
        world = emptyWorld(10, 10); player = world.getObject("player");
        GameObject dirt = world.object("dirt", "DIRT", "Dirt", "▪", Color.ORANGE,
                player.x + 1, player.y, true, 0, new IdleController()); world.addObject(dirt);
        DecisionContext digContext = world.decisionContext(player, world.snapshot());
        check(digContext.legalOptions().contains(GameAction.interact(Direction.RIGHT, InteractionType.DIG)),
                "PLAYER must receive DIG when adjacent to DIGGABLE dirt"); passed++;
        world.submitAction(player.id, GameAction.interact(Direction.RIGHT, InteractionType.DIG)); world.tick();
        check(world.getObject(dirt.id) == null, "DIG must remove the targeted dirt object"); passed++;

        // PUSH moves the rock one cell and advances the pusher into its former cell.
        world = emptyWorld(11, 9); player = world.getObject("player");
        int px = player.x, py = player.y;
        GameObject rock = world.object("rock", "ROCK", "Rock", "●", Color.GRAY,
                px + 1, py, true, 70, new GravityController()); world.addObject(rock);
        world.submitAction(player.id, GameAction.interact(Direction.RIGHT, InteractionType.PUSH)); world.tick();
        check(player.x == px + 1 && rock.x == px + 2 && rock.y == py,
                "PUSH must shift the rock and move the player into the old rock cell"); passed++;

        // Collect, stack, drop and build are separate actions.
        world = emptyWorld(11, 9); player = world.getObject("player");
        GameObject gem = world.object("gem", "GEM", "Gem", "◆", Color.CYAN,
                player.x + 1, player.y, false, 5, new IdleController()); world.addObject(gem);
        world.submitAction(player.id, GameAction.interact(Direction.RIGHT, InteractionType.COLLECT)); world.tick();
        check(player.value("inventoryGems") == 1 && world.getObject(gem.id) == null,
                "COLLECT must transfer one gem to inventory"); passed++;

        // Collect a second gem to fund BUILD.
        gem = world.object("gem", "GEM", "Gem 2", "◆", Color.CYAN,
                player.x, player.y - 1, false, 5, new IdleController()); world.addObject(gem);
        world.submitAction(player.id, GameAction.interact(Direction.UP, InteractionType.COLLECT)); world.tick();
        check(player.value("inventoryGems") == 2, "COLLECT must support repeated collection"); passed++;
        gem = world.object("gem", "GEM", "Gem 3", "◆", Color.CYAN,
                player.x - 1, player.y, false, 5, new IdleController()); world.addObject(gem);
        world.submitAction(player.id, GameAction.interact(Direction.LEFT, InteractionType.COLLECT)); world.tick();
        check(player.value("inventoryGems") == 3, "A third collection should fund both DROP and BUILD"); passed++;

        world.submitAction(player.id, GameAction.interact(Direction.RIGHT, InteractionType.DROP)); world.tick();
        check(player.value("inventoryGems") == 2
                        && world.objectsAt(player.x + 1, player.y).stream().anyMatch(o -> o.type.equals("GEM")),
                "DROP must create a gem on an empty adjacent cell"); passed++;

        world.submitAction(player.id, GameAction.interact(Direction.DOWN, InteractionType.BUILD)); world.tick();
        check(player.value("inventoryGems") == 0
                        && world.objectsAt(player.x, player.y + 1).stream().anyMatch(o -> o.type.equals("BUILDING")),
                "BUILD must consume two gems and create a blocking building"); passed++;

        // Evolution cells build with energy in all four cardinal directions.
        world = emptyWorld(15, 13);
        GameObject cellBuilder = world.object("cell-builder", "CREATURE", "Baumeister-Zelle",
                "●", Color.BLUE, 5, 5, true, 40, new IdleController());
        cellBuilder.set("energy", 24.0);
        cellBuilder.set("reproductionThreshold", 12.0);
        cellBuilder.set("team", 0.0);
        world.addObject(cellBuilder);
        DecisionContext buildContext = world.decisionContext(cellBuilder, world.snapshot());
        for (Direction direction : Direction.values()) {
            check(buildContext.legalOptions().contains(GameAction.interact(direction, InteractionType.BUILD)),
                    "Evolution cell must have a legal BUILD action in direction " + direction); passed++;
        }
        for (Direction direction : Direction.values()) {
            int bx = cellBuilder.x + direction.dx, by = cellBuilder.y + direction.dy;
            world.submitAction(cellBuilder.id, GameAction.interact(direction, InteractionType.BUILD));
            world.tick();
            GameObject placed = world.objectsAt(bx, by).stream()
                    .filter(o -> o.type.equals("BUILDING")).findFirst().orElseThrow();
            check(placed.blocksMovement && !placed.has(Capability.PUSHABLE)
                            && placed.parentId.equals(cellBuilder.id)
                            && placed.value("team") == cellBuilder.value("team"),
                    "Building must be a stationary structure with owner/team provenance"); passed++;
        }
        check(Math.abs(cellBuilder.value("energy")) < 1.0e-9
                        && cellBuilder.value("inventoryGems") == 0.0
                        && cellBuilder.value("structuresBuilt") == 4.0,
                "Four evolution builds must consume exactly 24 energy and no gems"); passed++;
        world = emptyWorld(12, 10);
        GameObject reserveTestUnit = world.object("poor-builder", "CREATURE", "Energiearme Zelle",
                "●", Color.CYAN, 8, 5, true, 40, new IdleController());
        reserveTestUnit.set("energy", CREATURE_BUILD_ENERGY_COST - 0.1);
        world.addObject(reserveTestUnit);
        check(world.buildFailure(reserveTestUnit, Direction.UP).contains("Energie"),
                "BUILD must explain insufficient evolution energy before accepting an action"); passed++;

        GameObject boundaryPlayer = world.getObject("player");
        boundaryPlayer.x = 1; boundaryPlayer.y = 1; boundaryPlayer.syncPosition();
        DecisionContext boundaryContext = world.decisionContext(boundaryPlayer, world.snapshot());
        check(!boundaryContext.legalOptions().contains(GameAction.interact(Direction.LEFT, InteractionType.DROP))
                        && !boundaryContext.legalOptions().contains(GameAction.interact(Direction.UP, InteractionType.BUILD)),
                "DROP and BUILD must be filtered at world boundaries"); passed++;

        // Resource outpost: build, deposit and produce a stronger team-aware unit.
        world = emptyWorld(14, 12); player = world.getObject("player");
        player.set("inventoryGems", 3.0);
        Direction depotDirection = Direction.RIGHT;
        world.submitAction(player.id, GameAction.interact(depotDirection, InteractionType.BUILD_DEPOT));
        world.tick();
        GameObject depot = world.objectsAt(player.x + 1, player.y).stream()
                .filter(o -> o.type.equals("DEPOT")).findFirst().orElseThrow();
        check(player.value("inventoryGems") == 0.0 && depot.value("hp") == 70.0
                        && depot.value("storageCapacity") == 20.0,
                "BUILD_DEPOT must spend three gems and create a durable 20-slot resource outpost"); passed++;

        // Depot construction may replace ordinary diggable dirt, so the player need not DIG first.
        world = emptyWorld(14, 12); player = world.getObject("player");
        player.set("inventoryGems", 3.0);
        GameObject buildDirt = world.object("dirt", "DIRT", "Baugrund", "▪", Color.ORANGE,
                player.x + 1, player.y, true, 0, new IdleController());
        world.addObject(buildDirt);
        DecisionContext dirtBuildContext = world.decisionContext(player, world.snapshot());
        check(dirtBuildContext.legalOptions().contains(
                        GameAction.interact(Direction.RIGHT, InteractionType.BUILD_DEPOT)),
                "BUILD_DEPOT must be legal on an adjacent DIRT tile when the player has three gems"); passed++;
        world.submitAction(player.id, GameAction.interact(Direction.RIGHT, InteractionType.BUILD_DEPOT));
        world.tick();
        GameObject dirtDepot = world.objectsAt(player.x + 1, player.y).stream()
                .filter(o -> o.type.equals("DEPOT")).findFirst().orElseThrow();
        check(world.getObject(buildDirt.id) == null && dirtDepot.value("hp") == 70.0
                        && player.value("inventoryGems") == 0.0,
                "BUILD_DEPOT must replace adjacent ordinary dirt and visibly place the depot"); passed++;

        // Idle standard units must still run the shared infrastructure policy.
        world = emptyWorld(14, 12);
        GameObject idleBuilder = world.object("idle-builder", "HUNTER", "Bau-Unit", "◆",
                Color.ORANGE, 6, 6, true, 10, new IdleController());
        idleBuilder.set("inventoryGems", 3.0);
        world.addObject(idleBuilder);
        world.tick();
        check(world.objectsAt(6, 5).stream().anyMatch(o -> o.type.equals("DEPOT"))
                        || world.objectsAt(7, 6).stream().anyMatch(o -> o.type.equals("DEPOT"))
                        || world.objectsAt(6, 7).stream().anyMatch(o -> o.type.equals("DEPOT"))
                        || world.objectsAt(5, 6).stream().anyMatch(o -> o.type.equals("DEPOT")),
                "An idle standard AI unit with three gems must autonomously construct an adjacent depot"); passed++;
        player = world.getObject("player"); // Rebind to the newly created test world.
        depot = world.object("deposit-test-depot", "DEPOT", "Test-Outpost", "▤",
                new Color(150, 145, 125), player.x + 1, player.y, true, 0, new IdleController());
        depot.set("storedGems", 0.0);
        depot.set("storageCapacity", 20.0);
        world.addObject(depot);
        player.set("inventoryGems", 8.0);
        for (int i = 0; i < 8; i++) {
            world.submitAction(player.id, GameAction.interact(Direction.RIGHT, InteractionType.DEPOSIT));
            world.tick();
        }
        check(player.value("inventoryGems") == 0.0 && depot.value("storedGems") == 8.0,
                "DEPOSIT must transfer carried resources into the adjacent outpost"); passed++;
        world.submitAction(player.id, GameAction.interact(Direction.RIGHT, InteractionType.PRODUCE));
        world.tick();
        GameObject bruiser = world.objects.stream().filter(o -> o.type.equals("BRUISER")).findFirst().orElseThrow();
        check(depot.value("storedGems") == 0.0 && bruiser.value("hp") == 60.0
                        && bruiser.value("attackDamage") == 14.0
                        && (int) bruiser.value("team") == (int) player.value("team"),
                "PRODUCE must spend eight stored gems and create a stronger allied unit"); passed++;
        check(GameAction.allActionOptions().size() == 49
                        && world.decisionContext(bruiser, world.snapshot()).actionSpace().size() == 49,
                "Every mobile unit must share the expanded 49-option action vocabulary"); passed++;

        // GEM stack can be incremented up to nine through DROP.
        world = emptyWorld(11, 9); player = world.getObject("player"); player.set("inventoryGems", 1);
        gem = world.object("gem", "GEM", "Gem stack", "◆", Color.CYAN,
                player.x + 1, player.y, false, 5, new IdleController()); gem.set("stack", 3); world.addObject(gem);
        world.submitAction(player.id, GameAction.interact(Direction.RIGHT, InteractionType.DROP)); world.tick();
        check(gem.value("stack") == 4 && player.value("inventoryGems") == 0,
                "DROP into a gem stack must increment stack size and consume one item"); passed++;

        // ATTACK deals damage and removes defeated enemy.
        world = emptyWorld(10, 10); player = world.getObject("player");
        GameObject enemy = world.object("hunter", "HUNTER", "Enemy", "◆", Color.RED,
                player.x + 1, player.y, true, 30, new IdleController());
        enemy.set("hp", 2); enemy.set("maxHp", 2); player.set("attackDamage", 2); world.addObject(enemy);
        world.submitAction(player.id, GameAction.interact(Direction.RIGHT, InteractionType.ATTACK)); world.tick();
        check(world.getObject(enemy.id) == null, "ATTACK must remove a defeated attackable target"); passed++;

        // USE remains an extension point for custom object-pair rules.
        world = emptyWorld(10, 10); player = world.getObject("player");
        GameObject switchObject = world.object("switch", "SWITCH", "Switch", "S", Color.GREEN,
                player.x + 1, player.y, false, 0, new IdleController()); world.addObject(switchObject);
        final boolean[] triggered = {false};
        world.registerInteractionRule("PLAYER", "SWITCH", InteractionType.USE,
                (w, a, t, d) -> { triggered[0] = true; return "Switch activated"; });
        world.submitAction(player.id, GameAction.interact(Direction.RIGHT, InteractionType.USE)); world.tick();
        check(triggered[0], "USE must support custom registered interaction rules"); passed++;

        // Capability mask filters illegal actions. A rock cannot DIG, a player can.
        world = emptyWorld(10, 10); player = world.getObject("player");
        GameObject capabilityRock = world.object("rock", "ROCK", "Rock", "●", Color.GRAY,
                2, 2, true, 70, new GravityController()); world.addObject(capabilityRock);
        DecisionContext rockContext = world.decisionContext(capabilityRock, world.snapshot());
        check(!rockContext.legalOptions().contains(GameAction.interact(Direction.RIGHT, InteractionType.DIG))
                        && capabilityRock.has(Capability.FALLS) && capabilityRock.has(Capability.PUSHABLE),
                "Object capabilities must filter action families"); passed++;
        GameObject modifiable = world.object("drone", "DRONE", "Configurable object", "D", Color.PINK,
                2, 3, true, 10, new IdleController());
        modifiable.grantCapability(Capability.MOVE);
        modifiable.grantCapability(Capability.DIG);
        world.addObject(modifiable);
        GameObject nearbyDirt = world.object("dirt", "DIRT", "Drone dirt", "▪", Color.ORANGE,
                3, 3, true, 0, new IdleController()); world.addObject(nearbyDirt);
        DecisionContext configurableContext = world.decisionContext(modifiable, world.snapshot());
        check(configurableContext.legalOptions().contains(GameAction.move(Direction.DOWN))
                        && configurableContext.legalOptions().contains(GameAction.interact(Direction.RIGHT, InteractionType.DIG)),
                "Granting capabilities must add corresponding legal actions to an arbitrary object"); passed++;
        modifiable.revokeCapability(Capability.DIG);
        check(!world.decisionContext(modifiable, world.snapshot()).legalOptions()
                        .contains(GameAction.interact(Direction.RIGHT, InteractionType.DIG)),
                "Revoking a capability must remove that action from the legal set"); passed++;

        // Gravity and hunter use their typed actions.
        world = emptyWorld(10, 10); player = world.getObject("player");
        rock = world.object("rock", "ROCK", "Falling rock", "●", Color.GRAY,
                4, 2, true, 70, new GravityController()); world.addObject(rock);
        world.tick();
        check(rock.y == 3, "Gravity controller must choose MOVE(DOWN) when free"); passed++;

        world = emptyWorld(10, 10); player = world.getObject("player");
        player.x = 4; player.y = 4; player.syncPosition();
        enemy = world.object("hunter", "HUNTER", "Hunter", "◆", Color.RED,
                5, 4, true, 60, new HybridHunterController(8));
        enemy.decisionAlgorithm = new GreedyDecisionAlgorithm();
        enemy.set("attackDamage", 7); world.addObject(enemy);
        world.tick();
        check(player.value("hp") == 93 && enemy.x == 5 && enemy.y == 4,
                "Adjacent hunter must choose typed INTERACT(ATTACK) without moving"); passed++;
        check(world.eventLog.stream().anyMatch(entry -> entry.contains("[DAMAGE]")
                        && entry.contains("hunter") && entry.contains("player") && entry.contains("HP 100.0 -> 93.0")),
                "Combat damage must record attacker, target, coordinates, amount and HP transition"); passed++;

        // Perception contains a frozen world snapshot and legal actions from the same action vocabulary.
        world = emptyWorld(10, 10); player = world.getObject("player");
        DecisionContext context = world.decisionContext(player, world.snapshot());
        check(context.actionSpace().size() == GameAction.ACTION_SPACE_SIZE && context.actionSpace().containsAll(context.legalOptions())
                        && context.legalOptions().contains(GameAction.waitAction()),
                "DecisionContext must expose canonical actions and a legal subset"); passed++;

        // Perception is local and configurable rather than an omniscient world dump.
        GameObject remoteGem = world.object("gem", "GEM", "Remote gem", "◆", Color.CYAN,
                player.x + 4, player.y, false, 5, new IdleController());
        world.addObject(remoteGem);
        player.set("visionRange", 2.0);
        DecisionContext narrowView = world.decisionContext(player, world.snapshot());
        check(narrowView.perception().visibleObjects().stream().noneMatch(o -> o.id().equals(remoteGem.id)),
                "Objects beyond visionRange must not be visible to the controller"); passed++;
        player.set("visionRange", 6.0);
        DecisionContext wideView = world.decisionContext(player, world.snapshot());
        check(wideView.perception().visibleObjects().stream().anyMatch(o -> o.id().equals(remoteGem.id)),
                "Increasing visionRange must expand the controller perception"); passed++;

        // Adaptive softmax: every legal action keeps a positive probability and total mass is one.
        AdaptiveSoftmaxDecisionAlgorithm adaptive = new AdaptiveSoftmaxDecisionAlgorithm(0.12, 0.75, 42L);
        ActionEvaluator neutral = new ActionEvaluator() {
            @Override public double score(DecisionContext c, GameAction a) { return 0.0; }
            @Override public String name() { return "NEUTRAL_TEST"; }
        };
        Map<GameAction, Double> probabilities = adaptive.probabilities(context, neutral);
        double probabilitySum = probabilities.values().stream().mapToDouble(Double::doubleValue).sum();
        check(probabilities.keySet().containsAll(context.legalOptions())
                        && probabilities.values().stream().allMatch(v -> v > 0.0)
                        && Math.abs(probabilitySum - 1.0) < 1e-9,
                "Adaptive softmax must assign positive normalized probability to every legal move"); passed++;

        // Learning update changes Q-values; repeated positive outcomes increase the preference.
        GameAction learnAction = context.legalOptions().stream().filter(a -> a.kind() == ActionKind.MOVE)
                .findFirst().orElseThrow();
        double beforeQ = player.learnedActionValues.getOrDefault(learnAction.key(), 0.0);
        player.learn(learnAction, 1.0);
        double afterFirst = player.learnedActionValues.get(learnAction.key());
        player.learn(learnAction, 1.0);
        double afterSecond = player.learnedActionValues.get(learnAction.key());
        check(afterFirst > beforeQ && afterSecond > afterFirst,
                "Positive action feedback must gradually increase learned action value"); passed++;

        // A positively reinforced legal action becomes more probable than before learning.
        DecisionContext beforeLearningContext = world.decisionContext(player, world.snapshot());
        GameAction reinforced = beforeLearningContext.legalOptions().stream()
                .filter(a -> a.kind() == ActionKind.MOVE).findFirst().orElseThrow();
        double probabilityBefore = adaptive.probabilities(beforeLearningContext, neutral).get(reinforced);
        player.learn(reinforced, 2.0);
        player.learn(reinforced, 2.0);
        DecisionContext afterLearningContext = world.decisionContext(player, world.snapshot());
        double probabilityAfter = adaptive.probabilities(afterLearningContext, neutral).get(reinforced);
        check(probabilityAfter > probabilityBefore,
                "A positive reward must increase the selected action's future probability"); passed++;

        // The adaptive selector respects the legal subset across repeated choices.
        context = world.decisionContext(player, world.snapshot());
        for (int i = 0; i < 100; i++) {
            GameAction selected = adaptive.chooseAction(context, neutral);
            check(context.legalOptions().contains(selected), "Adaptive selector must never choose an illegal action");
        }
        passed++;

        // Epsilon-greedy and random baselines still operate on the legal subset.
        RandomLegalDecisionAlgorithm randomA = new RandomLegalDecisionAlgorithm(90210L);
        RandomLegalDecisionAlgorithm randomB = new RandomLegalDecisionAlgorithm(90210L);
        EpsilonGreedyDecisionAlgorithm epsilon = new EpsilonGreedyDecisionAlgorithm(0.30, 123L);
        for (int i = 0; i < 50; i++) {
            GameAction a = randomA.chooseAction(context, neutral);
            GameAction b = randomB.chooseAction(context, neutral);
            check(context.legalOptions().contains(a) && a.equals(b), "Seeded random baseline must be reproducible and legal");
            check(context.legalOptions().contains(epsilon.chooseAction(context, neutral)), "Epsilon-greedy must choose legal actions");
        }
        passed++;

        // Every object receives at most one effective action in a tick even when displaced by PUSH.
        world = emptyWorld(12, 9); player = world.getObject("player");
        int actorX = player.x, actorY = player.y;
        rock = world.object("rock", "ROCK", "Push then stale plan", "●", Color.GRAY,
                actorX + 1, actorY, true, 80, new GravityController()); world.addObject(rock);
        GameObject rockBelow = world.object("rock", "ROCK", "Lower rock", "●", Color.GRAY,
                actorX + 2, actorY + 1, true, 70, new IdleController()); world.addObject(rockBelow);
        world.submitAction(player.id, GameAction.interact(Direction.RIGHT, InteractionType.PUSH));
        int beforeTick = world.tick;
        world.tick();
        check(world.tick == beforeTick + 1 && player.x == actorX + 1 && rock.x == actorX + 2,
                "PUSH resolution must commit only one player action and invalidate stale displaced-object intents"); passed++;

        // Reproducible long run and object invariants.
        world = GameWorld.createBoulderScenario(77123L, 24, 18);
        Random commands = new Random(77123L);
        for (int i = 0; i < 180 && !world.gameOver; i++) {
            Direction direction = Direction.values()[commands.nextInt(Direction.values().length)];
            ActionMode mode = ActionMode.values()[commands.nextInt(ActionMode.values().length)];
            world.submitAction("player", GameAction.fromMode(mode, direction));
            world.tick();
            Set<Long> occupiedBlockingCells = new HashSet<>();
            for (GameObject object : world.objects) {
                check(world.inside(object.x, object.y), "Every object must remain within world bounds: " + object.id);
                check(object.value("gridX") == object.x && object.value("gridY") == object.y,
                        "Grid variables must track object position: " + object.id);
                if (object.blocksMovement) {
                    long posKey = (((long) object.x) << 32) ^ (object.y & 0xffffffffL);
                    check(occupiedBlockingCells.add(posKey), "Blocking objects may not overlap: " + object.id);
                }
            }
        }
        passed++;

        // Evolution scenario: food regeneration, division, mutation inheritance and predation biomass.
        world = GameWorld.createEvolutionScenario(334455L, 40, 28);
        check(world.creatureCount() == 24 && world.countType("FOOD") > 0
                        && world.teamPopulationSummary().contains("T6:4"),
                "Evolution scenario must start with six teams and food resources"); passed++;
        check(world.blueLineageObjective().contains("Pop 4/12")
                        && world.blueLineageObjective().contains("Generation 0/8"),
                "Blue lineage level objective must expose population and generation progress"); passed++;
        check(GameAction.allActionOptions().size() == 49
                        && GameAction.allActionOptions().contains(GameAction.interact(Direction.RIGHT, InteractionType.REPRODUCE)),
                "The universal action vocabulary must include REPRODUCE in all four directions"); passed++;

        GameObject parent = world.objects.stream().filter(o -> o.type.equals("CREATURE")).findFirst().orElseThrow();
        parent.set("energy", 30.0);
        parent.set("reproductionThreshold", 10.0);
        // Isolate the reproduction unit from the deliberately dense ecosystem.
        // This keeps the regression about the reproduction rule, not spawn density.
        world.objects.removeIf(object -> object != parent);
        parent.x = world.width / 2;
        parent.y = world.height / 2;
        world.rebuildSpatialIndexes();
        int initialPop = world.creatureCount();
        Direction reproduceDirection = Direction.RIGHT;
        if (!world.isCompletelyEmpty(parent.x + reproduceDirection.dx,
                parent.y + reproduceDirection.dy, parent.id))
            throw new AssertionError("Isolated reproduction test must have an empty adjacent cell");
        world.submitAction(parent.id, GameAction.interact(reproduceDirection, InteractionType.REPRODUCE));
        world.tick();
        check(world.creatureCount() == initialPop + 1 && world.births == 1,
                "REPRODUCE must create exactly one offspring in an adjacent empty cell"); passed++;
        GameObject child = world.objects.stream().filter(o -> o.type.equals("CREATURE") && o.parentId.equals(parent.id))
                .findFirst().orElseThrow();
        check(child.value("team") == parent.value("team")
                        && child.value("generation") == parent.value("generation") + 1
                        && child.color.equals(parent.color) && child.value("energy") > 0.0,
                "Offspring must inherit team/color, increment generation and receive transferred energy"); passed++;
        check(child.value("metabolism") >= 0.01 && child.value("metabolism") <= 0.12
                        && child.value("aggression") >= 0.0 && child.value("aggression") <= 1.0
                        && child.value("foodEfficiency") >= 0.65 && child.value("foodEfficiency") <= 1.45,
                "Mutated traits must remain inside defined biological bounds"); passed++;
        check(child.genome != null && parent.genome != null
                        && child.genome.foodSeek() >= 0.0 && child.genome.foodSeek() <= 2.5
                        && child.genome.threatAvoid() >= 0.0 && child.genome.threatAvoid() <= 2.5
                        && child.genome.mutationRate() >= 0.01 && child.genome.mutationRate() <= 0.35,
                "Offspring must receive a bounded heritable INPUT/OPERATION genome"); passed++;
        check(child.mutationEvents == parent.mutationEvents + child.value("mutationCount")
                        && child.lastMutationSummary != null,
                "Every changed gene must be counted and recorded in the offspring lineage"); passed++;
        check(child.color.equals(parent.color) && child.value("team") == parent.value("team"),
                "Team and colour are stable inherited identity traits"); passed++;
        // The isolated parent and its offspring already count as two living team units.
        // Add ten further lineage fixtures to reach the documented 12-unit objective.
        for (int i = 0; i < 10; i++) {
            GameObject lineage = world.object("goal", "CREATURE", "Goal lineage", "●", Color.BLUE,
                    2 + i, 2, true, 40, new EvolutionController());
            lineage.set("team", 0);
            lineage.set("generation", 8);
            world.addObject(lineage);
        }
        check(world.teamPopulationCount(0) >= 12 && world.teamMaxGeneration(0) >= 8
                        && world.blueLineageObjective().startsWith("ZIEL ERREICHT"),
                "Blue lineage objective must complete at 12 living team units and generation 8"); passed++;

        // Blue level outcome: simultaneous target completion wins; extinction loses.
        world = GameWorld.createEvolutionScenario(445566L, 40, 28);
        for (GameObject creature : new ArrayList<>(world.objects))
            if (creature.type.equals("CREATURE") && (int) creature.value("team") == 0) world.removeObject(creature);
        world.evaluateBlueLevelOutcome();
        check(!world.gameOver,
                "The default six-team sandbox must continue when one lineage becomes extinct");
        world.blueLineageChallengeEnabled = true;
        world.evaluateBlueLevelOutcome();
        check(world.gameOver && !world.won && world.message.contains("NIEDERLAGE"),
                "Optional Blue-lineage challenge must end on blue-line extinction"); passed++;

        GameWorld openVictoryWorld = GameWorld.createEvolutionScenario(445567L, 48, 32);
        for (GameObject creature : new ArrayList<>(openVictoryWorld.objects)) {
            if (creature.type.equals("CREATURE") && (int) creature.value("team") == 0)
                creature.set("generation", 8.0);
        }
        while (openVictoryWorld.teamPopulationCount(0) < 12) {
            int x = 10 + openVictoryWorld.teamPopulationCount(0) * 2;
            GameObject lineage = openVictoryWorld.object("sandbox-line", "CREATURE", "Sandbox lineage", "●",
                    TEAM_PALETTE[0], x, 20, true, 40, new EvolutionController());
            lineage.set("team", 0);
            lineage.set("generation", 8);
            lineage.set("energy", 40);
            lineage.genome = Genome.defaults();
            openVictoryWorld.addObject(lineage);
        }
        openVictoryWorld.evaluateBlueLevelOutcome();
        check(!openVictoryWorld.gameOver,
                "Reaching the blue lineage goal must not stop the default open six-team sandbox"); passed++;

        // Genome sensor modalities: same-row and same-column targets are detected even outside a small radial field.
        world = emptyWorld(28, 20);
        GameObject sensor = world.object("sensor", "CREATURE", "Sensorzelle", "●", Color.CYAN, 8, 8, true, 40, new EvolutionController());
        sensor.genome = new Genome(0.0, 8.0, 8.0, 0.0, 1.0, 0.0,
                1.0, 1.0, 1.0, 1.0, 0.5, 0.10);
        sensor.set("team", 0);
        GameObject rowTarget = world.object("row", "FOOD", "Reihenziel", "✦", Color.GREEN, 14, 8, false, 1, new IdleController());
        GameObject columnTarget = world.object("column", "FOOD", "Spaltenziel", "✦", Color.GREEN, 8, 14, false, 1, new IdleController());
        GameObject diagonalTarget = world.object("diagonal", "FOOD", "Diagonalziel", "✦", Color.GREEN, 12, 12, false, 1, new IdleController());
        world.addObject(sensor); world.addObject(rowTarget); world.addObject(columnTarget); world.addObject(diagonalTarget);
        Perception rowColumnPerception = world.decisionContext(sensor, world.snapshot()).perception();
        check(rowColumnPerception.visibleObjects().stream().anyMatch(o -> o.id().equals(rowTarget.id))
                        && rowColumnPerception.visibleObjects().stream().anyMatch(o -> o.id().equals(columnTarget.id))
                        && rowColumnPerception.visibleObjects().stream().noneMatch(o -> o.id().equals(diagonalTarget.id)),
                "Inherited row/column sensor genes must define the observed input field"); passed++;

        // A radial sensor gene extends input coverage.
        sensor.genome = new Genome(0.0, 0.0, 0.0, 8.0, 1.0, 0.0,
                1.0, 1.0, 1.0, 1.0, 0.5, 0.10);
        Perception radialPerception = world.decisionContext(sensor, world.snapshot()).perception();
        check(radialPerception.visibleObjects().stream().anyMatch(o -> o.id().equals(diagonalTarget.id)),
                "Radial sensor gene must detect objects inside its Manhattan radius"); passed++;

        // Genetic operation weights must change scores, while the shared legal action interface remains unchanged.
        sensor.genome = new Genome(1.0, 8.0, 8.0, 8.0, 1.0, 0.0,
                2.2, 0.1, 0.1, 0.3, 0.2, 0.10);
        GameObject foodAdjacent = world.object("food-near", "FOOD", "Nahes Futter", "✦", Color.GREEN, 8, 9, false, 1, new IdleController());
        world.addObject(foodAdjacent);
        DecisionContext geneContext = world.decisionContext(sensor, world.snapshot());
        EvolutionActionEvaluator geneEvaluator = new EvolutionActionEvaluator(geneContext);
        double collectScore = geneEvaluator.score(geneContext, GameAction.interact(Direction.DOWN, InteractionType.COLLECT));
        double waitScore = geneEvaluator.score(geneContext, GameAction.waitAction());
        check(collectScore > waitScore && geneContext.actionSpace().size() == GameAction.ACTION_SPACE_SIZE,
                "Food-seeking operation gene must raise COLLECT preference without changing the action vocabulary"); passed++;
        AdaptiveSoftmaxDecisionAlgorithm geneSelector = new AdaptiveSoftmaxDecisionAlgorithm(0.16, 0.72, 556677L);
        Map<GameAction, Double> geneProbabilities = geneSelector.probabilities(geneContext, geneEvaluator);
        double geneProbabilitySum = geneProbabilities.values().stream().mapToDouble(Double::doubleValue).sum();
        check(geneProbabilities.size() == geneContext.legalOptions().size()
                        && geneProbabilities.values().stream().allMatch(probability -> probability > 0.0)
                        && Math.abs(geneProbabilitySum - 1.0) < 1.0e-9
                        && geneProbabilities.get(GameAction.interact(Direction.DOWN, InteractionType.COLLECT))
                           > geneProbabilities.get(GameAction.waitAction()),
                "Genetic operation weights must shift a normalized positive distribution over legal outputs"); passed++;

        GenomeMutation forcedGenomeMutation = Genome.defaults().mutate(new Random(881122L), 100.0);
        check(forcedGenomeMutation.mutationCount() > 0
                        && forcedGenomeMutation.genome().foodSeek() >= 0.0
                        && forcedGenomeMutation.genome().foodSeek() <= 2.5
                        && forcedGenomeMutation.genome().sensorNoise() <= 0.45,
                "Genome mutation must alter and clamp inherited sensor and operation genes"); passed++;

        // A cell can collect nearby food and convert it into energy and biomass cargo.
        // Use an isolated deterministic fixture instead of a crowded six-team start state.
        world = emptyWorld(24, 18);
        GameObject feeder = world.object("food-feeder", "CREATURE", "Testzelle", "●",
                Color.CYAN, 8, 8, true, 40, new EvolutionController());
        feeder.set("energy", 10.0);
        feeder.set("team", 0.0);
        world.addObject(feeder);
        GameObject foodItem = world.object("food", "FOOD", "Food test", "✦",
                new Color(90, 220, 110), 8, 7, false, 1, new IdleController());
        foodItem.set("foodValue", 5.0);
        world.addObject(foodItem);
        double energyBeforeFood = feeder.value("energy");
        world.submitAction(feeder.id, GameAction.interact(Direction.UP, InteractionType.COLLECT));
        world.tick();
        check(world.getObject(foodItem.id) == null && feeder.value("energy") > energyBeforeFood
                        && feeder.value("inventoryResources") == 1.0,
                "COLLECT must feed a cell and add one biomass token"); passed++;

        world = emptyWorld(16, 12);
        GameObject courier = world.object("courier", "CREATURE", "Kurier", "●", Color.BLUE,
                5, 5, true, 40, new EvolutionController());
        courier.set("team", 2.0);
        courier.set("inventoryResources", 3.0);
        GameObject citadel = world.object("citadel", "BUILDING", "Team-Zitadelle", "▤",
                Color.BLUE, 6, 5, true, 0, new BuildingController());
        citadel.set("team", 2.0);
        citadel.set("storedResources", 0.0);
        citadel.set("resourceCapacity", BUILDING_STORAGE_CAPACITY);
        world.addObject(courier); world.addObject(citadel);
        DecisionContext courierContext = world.decisionContext(courier, world.snapshot());
        check(courierContext.legalOptions().contains(GameAction.interact(Direction.RIGHT, InteractionType.DEPOSIT)),
                "Same-team courier can deposit biomass into its citadel"); passed++;
        world.submitAction(courier.id, GameAction.interact(Direction.RIGHT, InteractionType.DEPOSIT));
        world.tick();
        check(courier.value("inventoryResources") == 2.0 && citadel.value("storedResources") == 1.0,
                "DEPOSIT transfers exactly one biomass token from unit to building"); passed++;

        world = emptyWorld(16, 12);
        world.evolutionMode = true;
        GameObject splitBase = world.object("split-citadel", "BUILDING", "Team-Zitadelle", "▤",
                Color.GREEN, 7, 6, true, 0, new BuildingController());
        splitBase.set("team", 3.0);
        splitBase.set("storedResources", BUILDING_SPLIT_THRESHOLD);
        splitBase.set("resourceCapacity", BUILDING_STORAGE_CAPACITY);
        world.addObject(splitBase);
        DecisionContext splitContext = world.decisionContext(splitBase, world.snapshot());
        GameAction splitAction = GameAction.interact(Direction.UP, InteractionType.REPRODUCE);
        check(splitContext.legalOptions().contains(splitAction),
                "Citadel with 24 resources has a legal split action"); passed++;
        world.submitAction(splitBase.id, splitAction);
        world.tick();
        GameObject daughter = world.objects.stream()
                .filter(o -> o.type.equals("BUILDING") && o.parentId.equals(splitBase.id))
                .findFirst().orElseThrow();
        check(splitBase.value("storedResources") == 12.0
                        && daughter.value("storedResources") == 12.0
                        && daughter.value("team") == splitBase.value("team"),
                "Citadel division conserves resources and inherits team identity"); passed++;

        world = emptyWorld(16, 12);
        GameObject factory = world.object("factory", "BUILDING", "Team-Zitadelle", "▤",
                Color.ORANGE, 5, 5, true, 0, new BuildingController());
        factory.set("team", 4.0);
        factory.set("generation", 1.0);
        factory.set("storedResources", LEVEL2_PRODUCTION_COST);
        factory.set("resourceCapacity", BUILDING_STORAGE_CAPACITY);
        world.addObject(factory);
        DecisionContext factoryContext = world.decisionContext(factory, world.snapshot());
        GameAction produceAction = GameAction.interact(Direction.RIGHT, InteractionType.PRODUCE);
        check(factoryContext.legalOptions().contains(produceAction),
                "Citadel with 12 resources has a legal Level-2 production action"); passed++;
        world.submitAction(factory.id, produceAction);
        world.tick();
        GameObject level2Unit = world.objects.stream()
                .filter(o -> o.type.equals("CREATURE") && o.parentId.equals(factory.id))
                .findFirst().orElseThrow();
        check(level2Unit.value("unitLevel") == 2.0 && level2Unit.value("team") == 4.0
                        && level2Unit.value("hp") == 9.0 && level2Unit.value("attackDamage") == 3.0
                        && level2Unit.color.equals(factory.color)
                        && factory.value("storedResources") == 0.0,
                "Citadel produces a stronger Level-2 unit of the same team and colour"); passed++;

        world = emptyWorld(18, 14);
        GameObject survivor = world.object("survivor", "CREATURE", "Überlebende Zelle", "●",
                Color.CYAN, 7, 7, true, 40, new EvolutionController());
        survivor.set("team", 0.0);
        survivor.set("energy", 22.0);
        survivor.set("reproductionThreshold", 12.0);
        survivor.set("structuresBuilt", 0.0);
        survivor.genome = Genome.defaults();
        GameObject urgentFood = world.object("urgent-food", "FOOD", "Nahrung", "✦",
                Color.GREEN, 7, 6, false, 1, new IdleController());
        world.addObject(survivor); world.addObject(urgentFood);
        DecisionContext survivalContext = world.decisionContext(survivor, world.snapshot());
        EvolutionActionEvaluator survivalEvaluator = new EvolutionActionEvaluator(survivalContext);
        GameAction optionalBuild = GameAction.interact(Direction.RIGHT, InteractionType.BUILD);
        GameAction survivalReproduce = GameAction.interact(Direction.DOWN, InteractionType.REPRODUCE);
        check(survivalContext.legalOptions().contains(survivalReproduce)
                        && survivalEvaluator.score(survivalContext, survivalReproduce)
                           > survivalEvaluator.score(survivalContext, optionalBuild),
                "Survival/reproduction must outrank optional construction"); passed++;

        // Friendly buildings are protected: a cell cannot select ATTACK against its own citadel.
        world = emptyWorld(16, 12);
        GameObject guardian = world.object("guardian", "CREATURE", "Teamwache", "●",
                Color.BLUE, 5, 5, true, 40, new EvolutionController());
        guardian.set("team", 2.0);
        GameObject friendlyCitadel = world.object("friendly-citadel", "BUILDING", "Eigene Zitadelle",
                "▤", Color.BLUE, 6, 5, true, 0, new BuildingController());
        friendlyCitadel.set("team", 2.0);
        world.addObject(guardian); world.addObject(friendlyCitadel);
        DecisionContext protectedContext = world.decisionContext(guardian, world.snapshot());
        check(!protectedContext.legalOptions().contains(
                        GameAction.interact(Direction.RIGHT, InteractionType.ATTACK)),
                "A creature must never attack a same-team building"); passed++;

        // Unfunded creatures cannot spend their survival reserve on random construction.
        world = emptyWorld(16, 12);
        world.evolutionMode = true;
        GameObject hungryReserveFixture = world.object("poor-builder", "CREATURE", "Hungrige Zelle",
                "●", Color.CYAN, 5, 5, true, 40, new EvolutionController());
        hungryReserveFixture.set("team", 0.0);
        hungryReserveFixture.set("energy", 8.0);
        hungryReserveFixture.set("reproductionThreshold", 12.0);
        world.addObject(hungryReserveFixture);
        DecisionContext poorBuildContext = world.decisionContext(hungryReserveFixture, world.snapshot());
        check(!poorBuildContext.legalOptions().contains(
                        GameAction.interact(Direction.RIGHT, InteractionType.BUILD)),
                "A hungry cell cannot legally build before preserving its safety reserve"); passed++;

        // Creature division requires surplus energy for both parent and offspring.
        GameAction divideAction = GameAction.interact(Direction.RIGHT, InteractionType.REPRODUCE);
        check(!poorBuildContext.legalOptions().contains(divideAction),
                "A cell at its basic reproduction threshold cannot divide yet"); passed++;
        hungryReserveFixture.set("energy", 20.0);
        DecisionContext fundedContext = world.decisionContext(hungryReserveFixture, world.snapshot());
        check(fundedContext.legalOptions().contains(divideAction),
                "A cell with 1.6x threshold energy may divide when a free neighbour exists"); passed++;

        // A well-fed cell establishes the first team citadel, even while carrying biomass.
        world = emptyWorld(18, 14);
        world.evolutionMode = true;
        GameObject founder = world.object("founder", "CREATURE", "Zitadellengründer",
                "●", Color.BLUE, 5, 5, true, 40, new EvolutionController());
        founder.set("team", 0.0);
        founder.set("energy", 30.0);
        founder.set("reproductionThreshold", 12.0);
        founder.set("inventoryResources", 2.0);
        founder.genome = Genome.defaults();
        world.addObject(founder);
        GameAction foundingPlan = world.strategicInfrastructureAction(founder, world.snapshot());
        check(foundingPlan != null && foundingPlan.kind() == ActionKind.INTERACT
                        && foundingPlan.interactionType() == InteractionType.BUILD,
                "A funded team cell founds its first citadel before optional exploration"); passed++;
        world.submitAction(founder.id, foundingPlan);
        world.tick();
        check(world.countType("BUILDING") == 1 && founder.value("structuresBuilt") == 1.0,
                "The first funded team cell successfully establishes one citadel"); passed++;

        // Hungry cells use a visible food target instead of spending a turn on optional actions.
        world = emptyWorld(18, 14);
        world.evolutionMode = true;
        GameObject hungry = world.object("hungry", "CREATURE", "Hungrige Zelle", "●",
                Color.CYAN, 5, 5, true, 40, new EvolutionController());
        hungry.set("team", 1.0);
        hungry.set("energy", 3.0);
        hungry.set("reproductionThreshold", 12.0);
        hungry.genome = Genome.defaults();
        world.addObject(hungry);
        GameObject foodTarget = world.object("food-target", "FOOD", "Nahrung", "✦",
                Color.GREEN, 8, 5, false, 1, new IdleController());
        world.addObject(foodTarget);
        GameAction foodPlan = world.strategicInfrastructureAction(hungry, world.snapshot());
        check(foodPlan != null && foodPlan.equals(GameAction.move(Direction.RIGHT)),
                "A hungry cell follows a visible food route before optional actions"); passed++;

        // A fed courier moves toward its own citadel instead of wandering with carried biomass.
        world = emptyWorld(18, 14);
        world.evolutionMode = true;
        GameObject courierPlanUnit = world.object("courier-plan", "CREATURE", "Biomassekurier",
                "●", Color.BLUE, 5, 5, true, 40, new EvolutionController());
        courierPlanUnit.set("team", 2.0);
        courierPlanUnit.set("energy", 20.0);
        courierPlanUnit.set("reproductionThreshold", 12.0);
        courierPlanUnit.set("inventoryResources", 3.0);
        courierPlanUnit.genome = Genome.defaults();
        world.addObject(courierPlanUnit);
        GameObject destinationCitadel = world.object("destination-citadel", "BUILDING", "Team-Zitadelle",
                "▤", Color.BLUE, 8, 5, true, 0, new BuildingController());
        destinationCitadel.set("team", 2.0);
        destinationCitadel.set("storedResources", 0.0);
        destinationCitadel.set("resourceCapacity", BUILDING_STORAGE_CAPACITY);
        world.addObject(destinationCitadel);
        GameAction deliveryPlan = world.strategicInfrastructureAction(courierPlanUnit, world.snapshot());
        check(deliveryPlan != null && deliveryPlan.equals(GameAction.move(Direction.RIGHT)),
                "A fed courier routes biomass toward the nearest visible same-team citadel"); passed++;

        // Team identity, colour and observer-relative diplomacy are part of perception INPUT.
        world = GameWorld.createEvolutionScenario(778811L, 48, 32);
        GameObject observer = world.objects.stream().filter(o -> o.type.equals("CREATURE")
                && (int) o.value("team") == 0).findFirst().orElseThrow();
        observer.genome = new Genome(1.0, 0.0, 0.0, 8.0, 1.0, 0.0,
                1.0, 1.0, 1.0, 1.0, 0.5, 0.10);
        GameObject rivalProbe = world.object("rival-probe", "CREATURE", "Rivalprobe", "●",
                TEAM_PALETTE[1], observer.x + 1, observer.y, true, 40, new EvolutionController());
        rivalProbe.set("team", 1.0);
        world.addObject(rivalProbe);
        DecisionContext identityContext = world.decisionContext(observer, world.snapshot());
        ObjectView sensedRival = identityContext.perception().visibleObjects().stream()
                .filter(o -> o.id().equals(rivalProbe.id)).findFirst().orElseThrow();
        check(sensedRival.value("teamNameCode") == 1.0
                        && sensedRival.value("teamColorR") == TEAM_PALETTE[1].getRed()
                        && sensedRival.value("teamColorG") == TEAM_PALETTE[1].getGreen()
                        && sensedRival.value("teamColorB") == TEAM_PALETTE[1].getBlue()
                        && sensedRival.value("relationToObserver") == world.teamRelation(0, 1),
                "INPUT must expose team identity, RGB colour and observer-relative diplomacy"); passed++;
        double relationBefore = world.teamRelation(0, 1);
        world.adjustTeamRelation(0, 1, -0.20);
        check(world.teamRelation(0, 1) < relationBefore
                        && world.teamRelation(1, 0) == world.teamRelation(0, 1),
                "Rivalry must adapt symmetrically as conflict accumulates"); passed++;

        // A unit perceives the relationship class and will not attack an allied team member.
        world.adjustTeamRelation(0, 1, 1.20);
        DecisionContext allyContext = world.decisionContext(observer, world.snapshot());
        check(!allyContext.legalOptions().contains(
                        GameAction.interact(Direction.RIGHT, InteractionType.ATTACK)),
                "A positive team alliance must remove attacks against allied creatures from legal INPUT"); passed++;

        // Ecological roles change from a rolling, heritable food/prey intake trace.
        GameObject ecologyProbe = world.object("ecology-probe", "CREATURE", "Ökologietest",
                "●", TEAM_PALETTE[0], 10, 10, true, 40, new EvolutionController());
        ecologyProbe.set("team", 0.0);
        ecologyProbe.genome = Genome.defaults();
        ecologyProbe.set("dietPreference", -0.95);
        ecologyProbe.set("plantIntake", 8.0);
        world.adaptEcologicalRole(ecologyProbe);
        check((int) ecologyProbe.value("ecologyRole") == 1
                        && ecologyProbe.value("dietPreference") >= -1.0
                        && ecologyProbe.value("dietPreference") <= 1.0,
                "Plant intake must adapt an individual into a bounded herbivore role"); passed++;
        ecologyProbe.set("dietPreference", 0.95);
        ecologyProbe.set("preyIntake", 8.0);
        ecologyProbe.set("plantIntake", 0.0);
        world.adaptEcologicalRole(ecologyProbe);
        check((int) ecologyProbe.value("ecologyRole") == 3,
                "Predation intake must adapt an individual into a carnivore role"); passed++;
        ecologyProbe.genome = new Genome(0.5, 4, 4, 6, 0.8, 0.02,
                0.2, 0.2, 0.8, 0.5, 1.4, 0.10);
        ecologyProbe.set("dietPreference", 0.0);
        ecologyProbe.set("plantIntake", 1.0);
        ecologyProbe.set("preyIntake", 1.0);
        world.adaptEcologicalRole(ecologyProbe);
        check((int) ecologyProbe.value("ecologyRole") == 4,
                "Exploration-dominant neutral diet must form a scout role"); passed++;

        // Procedural Infinity chunks are deterministic for negative and positive coordinates.
        int biomeA = WorldCanvas.frontierBiomeIndex(9911L, -4, 7);
        int biomeB = WorldCanvas.frontierBiomeIndex(9911L, -4, 7);
        int biomeC = WorldCanvas.frontierBiomeIndex(9911L, 4, -7);
        check(biomeA == biomeB && biomeA >= 0 && biomeA < 5 && biomeC >= 0 && biomeC < 5,
                "Procedural frontier biomes must be deterministic on both sides of world origin"); passed++;
        WorldCanvas infinityProbe = new WorldCanvas(world);
        infinityProbe.panByCells(-50_000.0, 75_000.0);
        check(infinityProbe.cameraX < 0 && infinityProbe.cameraY > world.height,
                "Infinity camera must pan far beyond the active simulation region without clamping"); passed++;

        // Mutation probability is a trait and can be tested independently with a forced mutation rate.
        double forcedMutation = world.mutate(0.5, 0.2, 0.0, 1.0, 1.0, new Random(1122L));
        check(forcedMutation != 0.5 && forcedMutation >= 0.0 && forcedMutation <= 1.0,
                "A mutation rate of one must produce a bounded trait mutation"); passed++;

        // Starvation removes a cell whose energy reserve falls below zero after upkeep.
        GameObject starving = world.objects.stream().filter(o -> o.type.equals("CREATURE")).findFirst().orElseThrow();
        starving.set("energy", 0.001);
        starving.set("metabolism", 0.05);
        String starvingId = starving.id;
        int deathsBeforeStarvation = world.deaths;
        world.evolutionMode = true; // Enable the evolution life-cycle/upkeep during this isolated starvation test.
        world.submitAction(starvingId, GameAction.waitAction());
        world.tick();
        check(world.getObject(starvingId) == null && world.deaths == deathsBeforeStarvation + 1,
                "A cell whose energy reaches zero must die and increment the death counter"); passed++;

        // Predation transfers biomass only after the target is defeated.
        world = GameWorld.createEvolutionScenario(99881L, 24, 18);
        GameObject predator = world.objects.stream().filter(o -> o.type.equals("CREATURE")).findFirst().orElseThrow();
        GameObject prey = world.objects.stream().filter(o -> o.type.equals("CREATURE")
                && o.value("team") != predator.value("team")).findFirst().orElseThrow();
        for (GameObject object : world.objects) if (object.type.equals("CREATURE") && object != predator && object != prey) object.alive = false;
        world.objects.removeIf(o -> !o.alive);
        predator.x = 8; predator.y = 8; predator.syncPosition();
        prey.x = 9; prey.y = 8; prey.syncPosition();
        world.rebuildSpatialIndexes();
        predator.set("attackDamage", 5.0); prey.set("hp", 1.0); prey.set("energy", 4.0);
        double beforeBiomass = predator.value("energy");
        world.submitAction(predator.id, GameAction.interact(Direction.RIGHT, InteractionType.ATTACK));
        world.tick();
        check(world.getObject(prey.id) == null && predator.value("energy") > beforeBiomass
                        && world.predationKills == 1 && world.deaths == 1,
                "Successful predation must remove prey, count the death and transfer biomass energy"); passed++;

        world = GameWorld.createEvolutionScenario(1177L, 30, 22);
        int foodBefore = world.countType("FOOD");
        world.environmentRandom.setSeed(123456789L);
        for (int i = 0; i < 30; i++) world.tick();
        check(world.tick == 30 && world.foodSpawned > foodBefore
                        && world.populationHistory.size() == 31,
                "Evolution must regenerate resources stochastically and record each population snapshot"); passed++;
        check(world.objects.stream().filter(o -> o.type.equals("CREATURE"))
                        .allMatch(o -> o.value("energy") >= 0.0 && o.value("metabolism") > 0.0),
                "Surviving cells must retain non-negative energy and positive metabolism"); passed++;

        // The headless HTML report must contain an interactive canvas and embedded population data.
        GameWorld reportWorld = GameWorld.createEvolutionScenario(4242L, 24, 18);
        for (int i = 0; i < 3; i++) reportWorld.tick();
        String reportHtml = buildSimulationHtmlReport(reportWorld, 3, 4242L);
        check(reportHtml.contains("<canvas id=\"world\"")
                        && reportHtml.contains("Populationsentwicklung")
                        && !reportHtml.contains("ENTITY_DATA")
                        && !reportHtml.contains("HISTORY_DATA"),
                "Headless report must embed a Canvas map and population history without template placeholders"); passed++;

        // The classic Boulder Dash mode remains available on the same universal engine.
        world = GameWorld.createBoulderScenario(54321L, 32, 22);
        check(world.getObject("player") != null && world.creatureCount() == 0
                        && GameAction.allActionOptions().size() == 49,
                "Switching back to Boulder Dash must preserve the player scenario and 49-action grammar"); passed++;

        // Expanded world baseline: dimensions, resource field and camera-independent world bounds.
        world = GameWorld.createEvolutionScenario(20261116L, 160, 100);
        check(world.width == 160 && world.height == 100 && world.creatureCount() == 24
                        && world.countType("FOOD") == 1068,
                "Expanded 160x100 evolution world must initialize six teams and a larger food field"); passed++;
        check(world.objects.stream().noneMatch(o -> o.type.equals("WALL")
                        && (o.x == 0 || o.y == 0 || o.x == 159 || o.y == 99)),
                "Expanded Evolution view must not show a solid stone perimeter"); passed++;
        check(world.countType("WATER") == 1 && world.countType("SEED") == 1,
                "Expanded Evolution world must initialize its live starter habitat"); passed++;
        WorldSnapshot indexed = world.snapshot();
        GameObject foodProbe = world.objects.stream().filter(o -> o.type.equals("FOOD")).findFirst().orElseThrow();
        check(indexed.at(foodProbe.x, foodProbe.y).stream().anyMatch(v -> v.id().equals(foodProbe.id))
                        && !indexed.isBlocked(foodProbe.x, foodProbe.y, ""),
                "Snapshot spatial index must return the exact objects at a cell and preserve non-blocking resources"); passed++;

        // Bounded ecosystem run: validate that spontaneous evolution really occurs over time.
        world = GameWorld.createEvolutionScenario(20261116L, 60, 40);
        int initialPopulation = world.creatureCount();
        for (int i = 0; i < 120; i++) world.tick();
        check(world.tick == 120 && world.births > 0 && world.creatureCount() > 0
                        && world.populationHistory.size() == 121,
                "A reproducible 120-tick ecosystem run must produce offspring and population history"); passed++;
        check(initialPopulation + world.births + world.level2UnitsProduced
                        == world.creatureCount() + world.deaths
                        && world.deaths == world.starvationDeaths + world.predationKills,
                "Population accounting must include cell births, citadel-produced Level-2 units and all registered death causes"); passed++;
        check(world.objects.stream().filter(o -> o.type.equals("CREATURE"))
                        .allMatch(o -> o.genome != null && o.genome.sensorMode() != null && o.mutationEvents >= 0),
                "Every living evolved cell must carry an inspectable genome and lineage mutation count"); passed++;
        check(world.genomePopulationSummary().contains("GENOME n="),
                "Population-level genetic statistics must be available for live inspection"); passed++;

        // Habitat ecology is connected to the same GameWorld tick and food resolver.
        GameWorld habitatTest = GameWorld.createEvolutionScenario(9191L, 80, 60);
        check(habitatTest.countType("WATER") == 1 && habitatTest.countType("SEED") == 1,
                "Fresh Evolution Quest worlds must contain a real water source and seed"); passed++;
        GameObject habitatSeed = habitatTest.objects.stream()
                .filter(object -> object.type.equals("SEED")).findFirst().orElseThrow();
        int starterSeedX = habitatSeed.x, starterSeedY = habitatSeed.y;
        check(habitatTest.objects.stream().filter(object -> object.type.equals("WATER"))
                        .anyMatch(water -> Math.abs(water.x - habitatSeed.x)
                                + Math.abs(water.y - habitatSeed.y) == 1),
                "Starter seed must be adjacent to water"); passed++;
        for (int i = 0; i < 12; i++) habitatTest.tick();
        check(habitatTest.objectsAt(starterSeedX, starterSeedY).stream()
                        .anyMatch(object -> object.type.equals("PLANT") || object.type.equals("TREE")),
                "Watered starter seed must germinate at its original cell through the shared tick"); passed++;
        for (int i = 0; i < 12; i++) habitatTest.tick();
        check(habitatTest.objectsAt(starterSeedX, starterSeedY).stream()
                        .anyMatch(object -> object.type.equals("TREE")) && habitatTest.fruitsProduced >= 1,
                "The same species plant must mature into a fruiting tree in the shared world"); passed++;
        GameObject fruitCollector = habitatTest.objects.stream()
                .filter(object -> object.alive && object.type.equals("CREATURE")).findFirst().orElseThrow();
        GameObject testFruit = habitatTest.object("quest-test-fruit", "FOOD", "Quest fruit", "✿",
                new Color(242, 170, 72), fruitCollector.x + 1, fruitCollector.y,
                false, 1, new IdleController());
        testFruit.set("foodValue", 5.0);
        testFruit.set("plantFruit", 1.0);
        habitatTest.addObject(testFruit);
        int fruitsBeforeHarvest = habitatTest.fruitsHarvested;
        habitatTest.collectFood(fruitCollector, testFruit);
        check(habitatTest.fruitsHarvested == fruitsBeforeHarvest + 1
                        && habitatTest.getObject(testFruit.id) == null,
                "The established food-collection resolver must count and harvest tree fruit"); passed++;

        // The existing agent strategy must choose the explicit seed-care action when adjacent.
        GameWorld agentHabitat = GameWorld.createEvolutionScenario(9292L, 80, 60);
        int[] agentPosition = null;
        int[][] directions = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int y = 8; y < agentHabitat.height - 8 && agentPosition == null; y++) {
            for (int x = 8; x < agentHabitat.width - 8 && agentPosition == null; x++) {
                if (!agentHabitat.objectsAt(x, y).isEmpty()) continue;
                boolean isolatedCross = true;
                for (int[] direction : directions) {
                    if (!agentHabitat.objectsAt(x + direction[0], y + direction[1]).isEmpty()) {
                        isolatedCross = false;
                        break;
                    }
                }
                if (isolatedCross) agentPosition = new int[]{x, y};
            }
        }
        check(agentPosition != null, "Agent-care test fixture must find an isolated cross of five free cells"); passed++;
        GameObject questAgent = agentHabitat.object("quest-agent", "CREATURE", "Quest Agent", "●",
                new Color(70, 165, 245), agentPosition[0], agentPosition[1], true, 40, new EvolutionController());
        questAgent.set("team", 0.0);
        questAgent.set("energy", 40.0);
        questAgent.set("reproductionThreshold", 12.0);
        questAgent.genome = new Genome(1.0, 6.0, 6.0, 8.0, 1.0, 0.0,
                1.0, 0.8, 0.9, 1.0, 0.35, 0.10);
        agentHabitat.addObject(questAgent);
        Direction seedDirection = Direction.RIGHT;
        GameObject adjacentSeed = agentHabitat.object("quest-seed", "SEED", "Adjacent seed", "♧",
                new Color(208, 168, 93), agentPosition[0] + 1,
                agentPosition[1], false, 1, new IdleController());
        adjacentSeed.set("growth", 0.0);
        agentHabitat.addObject(adjacentSeed);
        WorldSnapshot agentSnapshot = agentHabitat.snapshot();
        DecisionContext agentContext = agentHabitat.decisionContext(questAgent, agentSnapshot);
        GameAction agentCare = agentHabitat.strategicEvolutionAction(agentContext, agentSnapshot);
        check(GameAction.interact(seedDirection, InteractionType.USE).equals(agentCare),
                "Evolution AI must select CARE for a directly adjacent seed"); passed++;

        // Regression for the enlarged 320x200 interactive seed and Tick-306 run.
        world = GameWorld.createEvolutionScenario(SEED, DEFAULT_WORLD_WIDTH, DEFAULT_WORLD_HEIGHT);
        for (int i = 0; i < 306 && !world.gameOver; i++) world.tick();
        int regressionLevel2 = (int) world.objects.stream()
                .filter(o -> o.type.equals("CREATURE") && o.value("unitLevel") >= 2.0).count();
        int regressionBuildings = world.countType("BUILDING");
        int teamsWithCitadel = 0;
        List<String> citadelsByTeam = new ArrayList<>();
        for (int team = 0; team < TEAM_COUNT; team++) {
            final int teamId = team;
            long count = world.objects.stream()
                    .filter(object -> object.type.equals("BUILDING")
                            && (int) object.value("team") == teamId).count();
            if (count > 0) teamsWithCitadel++;
            citadelsByTeam.add("T" + (team + 1) + ":" + count);
        }
        System.out.printf(Locale.ROOT,
                "REGRESSION 306: tick=%d | %s | population=%d | births=%d | deaths=%d (starvation=%d, combat=%d) | food=%d | citadels=%d | teamsWithCitadel=%d | depots=%d | crystals=%d | storedGems=%d | heavyUnits=%d | %s | level2Live=%d | level2Produced=%d%n",
                world.tick, world.teamPopulationSummary(), world.creatureCount(), world.births,
                world.deaths, world.starvationDeaths, world.combatDeaths, world.foodCollected,
                regressionBuildings, teamsWithCitadel, world.countType("DEPOT"),
                world.economyGemsCollected, world.totalStoredGems(), world.countType("BRUISER"),
                String.join(" ", citadelsByTeam), regressionLevel2, world.level2UnitsProduced);
        check(world.teamPopulationCount(0) > 0 && world.creatureCount() > 0
                        && world.births > 0 && world.foodCollected > 0
                        && teamsWithCitadel == TEAM_COUNT && world.level2UnitsProduced > 0,
                "The default 320x200 seed must retain the blue lineage, collect food and reproduce through Tick 306"); passed++;
        check(world.economyGemsCollected > 0 && world.countType("DEPOT") > 0
                        && world.totalStoredGems() > 0 && world.countType("BRUISER") > 0,
                "Autonomous teams must collect crystals, build depots, store gems and produce heavy units"); passed++;
        check(world.deaths == world.starvationDeaths + world.combatDeaths
                        && world.combatDeaths >= world.predationKills
                        && world.creatureCount() + world.deaths
                                == 24 + world.births + world.level2UnitsProduced,
                "The 306-tick run must balance starvation, all combat deaths, births and factory production"); passed++;

        System.out.println("Matrixgame Universal Grid Lab v0.13.3 / Evolution Quest v6 self-test: " + passed + " checks passed.");
        System.out.println("PASS: open sandbox, optional blue-lineage quest, crystal brush, six-team camera follow, visible low-zoom life markers, biosphere and colony economy.");
    }

    private static GameWorld emptyWorld(int width, int height) {
        GameWorld world = new GameWorld(1L, width, height);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (x == 0 || y == 0 || x == width - 1 || y == height - 1) {
                    world.addObject(world.object("wall", "WALL", "Boundary", "■", Color.GRAY,
                            x, y, true, 0, new IdleController()));
                }
            }
        }
        world.addObject(world.objectWithStats("player", "PLAYER", "Player", "●", Color.YELLOW,
                width / 2, height / 2, true, 100, new IdleController(), 100, 100));
        return world;
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError("SELF-TEST FAILED: " + message);
    }
}
