package ordner1;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Random;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Read-only-by-default research map and forecast ledger for the Matrixgame Canvas. */
public final class ResearchWorkspace {
    private static final double G_SI = 6.67430e-11;
    private static final String ARON_URL =
            "https://gitlab.hefdi.de/aron.spang_stud.tu-darmstadt.de/geodesic_observer";
    private static final String MATRIX_CORE_URL =
            "https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/tree/main/matrixgame-core/matrixgame-core";
    private static final String ARENA_RESULTS_URL =
            "https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/blob/main/matrixgame-core/matrixgame-core/results/ARENA.md";
    private static final String GOOGLE_RANKING_URL =
            "https://developers.google.com/search/docs/ranking/ranking-systems-guide";

    static final class Node {
        final String id;
        String title;
        final int layer;
        String kind;
        String evidence;
        String implementationStatus;
        String summary;
        String equation;
        String unit;
        String source;
        double x;
        double y;
        final List<Forecast> forecasts = new ArrayList<Forecast>();

        Node(String id, String title, int layer, String kind, String evidence,
                String implementationStatus, String summary, String equation, String unit,
                String source, double x, double y) {
            this.id = id;
            this.title = title;
            this.layer = layer;
            this.kind = kind;
            this.evidence = evidence;
            this.implementationStatus = implementationStatus;
            this.summary = summary;
            this.equation = equation;
            this.unit = unit;
            this.source = source;
            this.x = x;
            this.y = y;
        }
    }

    static final class Forecast {
        final String id;
        final String target;
        final String dueDate;
        final String method;
        final String modelVersion;
        final String seed;
        final String probabilityBasis;
        final double probability;
        Boolean outcome;

        Forecast(String id, String target, String dueDate, String method, String modelVersion,
                String seed, String probabilityBasis, double probability) {
            this.id = id;
            this.target = target;
            this.dueDate = dueDate;
            this.method = method;
            this.modelVersion = modelVersion;
            this.seed = seed;
            this.probabilityBasis = probabilityBasis;
            this.probability = probability;
        }

        double brierScore() {
            if (outcome == null) throw new IllegalStateException("Forecast has no observed outcome.");
            double observed = outcome.booleanValue() ? 1.0 : 0.0;
            double error = probability - observed;
            return error * error;
        }
    }

    static final class Edge {
        final String from;
        final String to;
        final String label;
        Edge(String from, String to, String label) {
            this.from = from;
            this.to = to;
            this.label = label;
        }
    }

    static final class SimulationRun {
        final long seed;
        final int samples;
        final double massKg;
        final double massUncertaintyPercent;
        final double radiusM;
        final double radiusUncertaintyPercent;
        final String inputSource;
        final double mean;
        final double q05;
        final double median;
        final double q95;
        final int[] histogram;

        SimulationRun(long seed, int samples, double massKg, double massUncertaintyPercent,
                double radiusM, double radiusUncertaintyPercent, String inputSource, double[] values) {
            this.seed = seed;
            this.samples = samples;
            this.massKg = massKg;
            this.massUncertaintyPercent = massUncertaintyPercent;
            this.radiusM = radiusM;
            this.radiusUncertaintyPercent = radiusUncertaintyPercent;
            this.inputSource = inputSource;
            double sum = 0.0;
            for (double value : values) sum += value;
            this.mean = sum / values.length;
            double[] sorted = values.clone();
            Arrays.sort(sorted);
            this.q05 = quantile(sorted, 0.05);
            this.median = quantile(sorted, 0.50);
            this.q95 = quantile(sorted, 0.95);
            this.histogram = makeHistogram(sorted, 12);
        }

        private static double quantile(double[] sorted, double p) {
            int index = Math.min(sorted.length - 1, Math.max(0, (int) Math.floor(p * (sorted.length - 1))));
            return sorted[index];
        }

        private static int[] makeHistogram(double[] sorted, int bins) {
            int[] counts = new int[bins];
            double lo = sorted[0], hi = sorted[sorted.length - 1];
            if (hi == lo) { counts[bins / 2] = sorted.length; return counts; }
            for (double value : sorted) {
                int b = (int) ((value - lo) / (hi - lo) * bins);
                counts[Math.min(bins - 1, Math.max(0, b))]++;
            }
            return counts;
        }
    }

    private final List<Node> nodes = new ArrayList<Node>();
    private final List<Edge> edges = new ArrayList<Edge>();
    private final List<SimulationRun> simulationRuns = new ArrayList<SimulationRun>();
    private final ResearchCanvas canvas = new ResearchCanvas();
    private final JTextArea inspector = new JTextArea();
    private Node selected;
    private int nextId = 1;

    private ResearchWorkspace() {
        seedExamples();
        selected = find("layer-2");
        inspector.setEditable(false);
        inspector.setLineWrap(true);
        inspector.setWrapStyleWord(true);
        inspector.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        updateInspector();
    }

    public static void open() {
        if (SwingUtilities.isEventDispatchThread()) new ResearchWorkspace().show();
        else SwingUtilities.invokeLater(new Runnable() {
            public void run() { new ResearchWorkspace().show(); }
        });
    }

    /** Standalone Eclipse entry point for the research canvas. */
    public static void main(String[] args) {
        Locale.setDefault(Locale.ROOT);
        if (java.awt.GraphicsEnvironment.isHeadless()) {
            System.err.println("Matrixgame Research Canvas needs a graphical desktop session.");
            return;
        }
        System.out.println("Matrixgame Research Canvas 0.4.9 starting.");
        System.out.println("Showing the research graph, gentle routine, quest planner and physics baselines.");
        SwingUtilities.invokeLater(new Runnable() {
            public void run() { new ResearchWorkspace().show(); }
        });
    }

    private void show() {
        JFrame frame = new JFrame("Matrixgame · Research Canvas");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLayout(new BorderLayout(8, 8));
        frame.add(canvas, BorderLayout.CENTER);

        JPanel side = new JPanel(new BorderLayout(4, 4));
        side.setPreferredSize(new Dimension(340, 0));
        JLabel legend = new JLabel("  FACT · MODEL · HYPOTHESIS · OPEN");
        side.add(legend, BorderLayout.NORTH);
        side.add(new JScrollPane(inspector), BorderLayout.CENTER);

        JPanel actions = new JPanel(new java.awt.GridLayout(0, 1, 4, 4));
        JButton cosmic = new JButton("COSMIC MOTION · Bezugssysteme");
        cosmic.addActionListener(e -> focusReferenceFrames());
        actions.add(cosmic);
        JButton add = new JButton("Aussage / Frage hinzufügen");
        add.addActionListener(e -> addNode());
        JButton forecast = new JButton("Prognose für Auswahl erfassen");
        forecast.addActionListener(e -> addForecast());
        JButton simulate = new JButton("Newton-Unsicherheitslauf");
        simulate.addActionListener(e -> runBaselineSimulation(frame));
        JButton outcome = new JButton("Prognose-Ergebnis eintragen");
        outcome.addActionListener(e -> resolveForecast());
        JButton export = new JButton("JSONL exportieren …");
        export.addActionListener(e -> exportJsonl(frame));
        actions.add(add);
        actions.add(simulate);
        actions.add(forecast);
        actions.add(outcome);
        actions.add(export);
        actions.add(new JLabel("  Zoom: Mausrad · Verschieben: ziehen · Auswahl: Klick"));
        side.add(actions, BorderLayout.SOUTH);
        frame.add(side, BorderLayout.EAST);
        frame.setSize(1380, 850);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void seedExamples() {
        nodes.add(new Node("layer-0", "Layer 0 · Boolescher Substrat", 0, "MODEL", "E4_FORMALIZED_SCOPE_LIMITED", "N/A",
                "Walsh-Harmonische und Rauschstabilität bilden laut Projekt den mathematischen Ausgangspunkt. "
                + "Ein Lean-Beweis bestätigt Folgerungen aus den formalisierten Definitionen, nicht deren physikalische Vollständigkeit.",
                "H_N, μ", "dimensionslos", ARON_URL, 130, 120));
        nodes.add(new Node("layer-1", "Layer 1 · Quantenkinematik", 1, "MODEL", "E4_FORMALIZED_SCOPE_LIMITED", "N/A",
                "Projektbereich zu Born-Regel, unitärer Dynamik, Entropie und Beobachtern. "
                + "Einzelne Aussagen brauchen für die fachliche Prüfung genaue Definitionen und Deklarationsreferenzen.",
                "p = |ψ|²", "dimensionslos", ARON_URL, 440, 120));
        nodes.add(new Node("layer-2", "Layer 2 · Raumzeit / Gravitation", 2, "MODEL", "E4_FORMALIZED_SCOPE_LIMITED", "N/A",
                "Projektbereich zu Kausalgraphen, ADM-Variablen, Spin-2-Moden und Horizontargumenten.",
                "d = 3; dim(T_TT) = 2", "dimensionslos", ARON_URL, 750, 120));
        nodes.add(new Node("layer-3", "Layer 3 · Spin-2-Gittermodell", 3, "MODEL", "E4_FORMALIZED_SCOPE_LIMITED", "N/A",
                "Projektbereich zu diskreter Gitterstruktur und Gravitationsmoden. Physikalische Gültigkeit bleibt eine separate Frage.",
                "Z³ / Spin-2", "dimensionslos", ARON_URL, 1060, 120));
        nodes.add(new Node("newton-baseline", "Beispiel · Punktmassen-Gravitationsfeld", 2, "MODEL", "E0_UNASSESSED", "PLANNED",
                "Baseline unter Newtonscher Punktmassen-Näherung: Beschleunigung einer Testmasse im Feld einer Zentralmasse. "
                + "Es ist keine Bahnsimulation und kein neuer Messwert. "
                + "Das inverse Quadrat folgt nur unter spezifizierten Geometrie- und Flussannahmen.",
                "a = G·M / r²", "m/s²", "MathWorld; OpenStax Gauss's law", 750, 390));
        nodes.add(new Node("electron-sixth", "Offene Hypothese · sechstel Elektronenmasse", -1, "HYPOTHESIS", "E0_UNASSESSED", "N/A",
                "Idee aus der Formelsammlung. Es fehlen eine eindeutige quantitative Definition, unabhängige Evidenz und "
                + "vorab festgelegte Messvorhersagen. Nicht als bestätigte Physik interpretieren.",
                "Vorhersage noch zu definieren", "—", "Formelsammlung (lokale Quelle)", 1060, 390));
        nodes.add(new Node("gentle-routine-app", "Sanfte Routinen · lokal und freiwillig", 1, "MODEL",
                "E1_SOURCE_LINKED", "VERIFIED",
                "Kleine Schritte mit sichtbarem Fertig-Kriterium, optionaler Zeitbox, stiller Pause und neutralem Skip. "
                + "Keine Streaks, Töne, Pop-ups, Push-Mitteilungen oder automatischen Nachrichten. "
                + "Routine-Text bleibt lokal; Empfehlungen starten nichts von selbst.",
                "wählen → beginnen → pausieren / erledigen / überspringen", "lokale Routineaufgabe",
                MATRIX_CORE_URL, 440, 390));
        nodes.add(new Node("radial-flux-dimension-baseline", "Physik · radialer Fluss nach Dimension", 2, "MODEL",
                "E1_SOURCE_LINKED", "VERIFIED",
                "Unter Kugelsymmetrie und erhaltenem Fluss skaliert die Flussdichte als r^(1-d). "
                + "Für d=3 ergibt sich 1/r². Das prüft die bedingte Baseline, nicht die Raumdimension der Natur.",
                "I(λr)/I(r) = λ^(1-d)", "dimensionsloses Verhältnis",
                "https://mathworld.wolfram.com/InverseSquareLaw.html", 130, 1130));
        nodes.add(new Node("cube-cell-counts", "Geometrie · 2³ und 3³ Zählung", 1, "MODEL",
                "E3_REPRODUCED", "VERIFIED",
                "Zwei bzw. drei Unterteilungen je Würfelachse ergeben 8 bzw. 27 Zellen. "
                + "Das sind Zählidentitäten und liefern ohne zusätzliche Modellvorhersage keinen physikalischen Beleg.",
                "2³ = 8; 3³ = 27", "Zellen pro Würfel", MATRIX_CORE_URL, 440, 1130));
        nodes.add(new Node("nist-electron-mass", "Referenz · Elektronenmasse CODATA 2022", 1, "FACT",
                "E1_SOURCE_LINKED", "N/A",
                "NIST tabelliert die CODATA-2022 Elektronenmasse. Sie ist eine Referenz für einen später exakt definierten Vorschlag.",
                "9.1093837139(28) × 10⁻³¹", "kg",
                "https://physics.nist.gov/cgi-bin/cuu/Value?me%7Csearch_for=mass+of+electron", 750, 1130));
        edges.add(new Edge("layer-0", "layer-1", "Core-Abhängigkeit laut Projekt"));
        edges.add(new Edge("layer-1", "layer-2", "Core-Abhängigkeit laut Projekt"));
        edges.add(new Edge("layer-2", "layer-3", "Core-Abhängigkeit laut Projekt"));
        edges.add(new Edge("layer-2", "newton-baseline", "Beispiel / Vergleich"));
        edges.add(new Edge("layer-3", "electron-sixth", "offene Forschungsfrage"));
        edges.add(new Edge("project-planner", "gentle-routine-app", "Projektquest wird zum freiwilligen nächsten Schritt"));
        edges.add(new Edge("newton-baseline", "radial-flux-dimension-baseline", "Annahmen und Dimensionsvergleich"));
        edges.add(new Edge("radial-flux-dimension-baseline", "cube-cell-counts", "getrennte Geometrie-Identität"));
        edges.add(new Edge("electron-sixth", "nist-electron-mass", "Vergleich erst nach genauer Definition"));

        nodes.add(new Node("matrix-core-loop", "Matrix Core · Allmende-Produktionsloop", 1, "MODEL",
                "E3_REPRODUCED", "VERIFIED",
                "Vorhandener Modellzyklus: wahrnehmen → entscheiden → ernten → Bestand regeneriert → Feedback/Lernen. "
                + "Die Resource-Klasse begrenzt den Bestand und nutzt logistisches Nachwachsen mit Seed-Rauschen. "
                + "Gilt als Befund nur innerhalb des angegebenen Simulationsmodells.",
                "s' = clamp(s−h + r·(s−h)·(1−(s−h)/K)·(1+ε), 0, K)",
                "Modellbestand / Tick", MATRIX_CORE_URL, 130, 660));
        nodes.add(new Node("nmaxmax-agent", "Kollektiv · N-Max-Max-Agent", 1, "MODEL",
                "E3_REPRODUCED", "VERIFIED",
                "Agent-Nutzen kombiniert kurzfristige Ernte, kollektive Regeneration, Resilienz und Risiko. "
                + "Gewichte sind veränderbare Modellparameter, keine Naturkonstanten; kein direkter Schluss auf Menschen.",
                "Ertrag + Regeneration + Puffer − Risiko", "Modell-Nutzenscore", MATRIX_CORE_URL, 440, 660));
        nodes.add(new Node("arena-results", "Experimente · Allmende-Arena", 1, "MODEL",
                "E3_REPRODUCED", "VERIFIED",
                "200 feste Seeds: die homogene N-Max-Max-Population schlägt Greedy in diesen Modellläufen. "
                + "Die gemischte 5/5-Hypothese ist widerlegt; Reziprozität erzielt in E4 höhere Modell-Wohlfahrt. "
                + "Das sind reproduzierte Modellergebnisse, keine Aussagen über reale Gesellschaften.",
                "E1–E5 · n=200 Seeds", "modellbezogen", ARENA_RESULTS_URL, 750, 660));
        nodes.add(new Node("personal-habitat-loop", "Arbeit · Geld · Habitat", -1, "OPEN",
                "E0_UNASSESSED", "PLANNED",
                "Geplanter privater Szenarioplaner für Zeit, Aufgaben, Einkommen, Material, Energie, Wasser und Nahrung. "
                + "Noch nicht implementiert; reale Umrechnungen benötigen Quellen, Einheiten und nutzerspezifische Eingaben.",
                "Bestand(t+1)=Bestand(t)+Zufluss−Abfluss", "getrennte Einheiten", "offenes Vorhaben", 1060, 660));
        nodes.add(new Node("software-engineering-loop", "Vorlesung · Realisierungsprozess", -1, "MODEL",
                "E1_SOURCE_LINKED", "PLANNED",
                "Vorlesungsfolien: messbarer Nutzen und Grenzen, Risiko, Ressourcen, Arbeitspakete, Abhängigkeiten und Monitoring. "
                + "User Stories erhalten vor oder gleichzeitig mit der Umsetzung prüfbare Akzeptanztests; CI baut und testet Änderungen.",
                "Anforderung → Arbeitspaket → Akzeptanztest", "Projektstruktur", "GesammteVorlesung.pdf: Seiten 51–52, 73, 78, 114–115, 156, 261", 130, 930));
        nodes.add(new Node("research-link-graph", "Forschung · Quellen-Linkgraph", -1, "MODEL",
                "E1_SOURCE_LINKED", "PLANNED",
                "Link-Zentralität nach PageRank-Idee kann Quellen für weitere Prüfung priorisieren. "
                + "Relevanz, Provenienz, Aktualität und Gegenbelege bleiben getrennte Merkmale; Popularität ist kein Wahrheitsbeleg.",
                "Linkgraph + Relevanz + Provenienz", "Quellenrang, keine Wahrheitswahrscheinlichkeit", GOOGLE_RANKING_URL, 440, 930));
        nodes.add(new Node("project-planner", "Quest Planner · Story → Test → Prognose", 1, "MODEL",
                "E1_SOURCE_LINKED", "VERIFIED",
                "ProjectPlanner bildet User Story, kausale Input/Operation/Output-Schritte, Akzeptanztests, Zeitbox und "
                + "revidierbare Fertigstellungsprognose ab. V-Modell, Wasserfall und Iteration sind sichtbare Prozessprofile. "
                + "Öffentliche Beispiele sind synthetisch; persönliche Pläne bleiben lokal.",
                "Wertpunkte × P / Aufwandstunden", "erwartete Punkte/Stunde", MATRIX_CORE_URL, 130, 390));
        nodes.add(new Node("quest-discovery-agent", "Agent · öffentliche Quelle → Quest", -1, "MODEL",
                "E1_SOURCE_LINKED", "PLANNED",
                "Wöchentlicher, reproduzierbarer Discovery-Lauf: allowlistete Projektdokumente, öffentliche Repo-Issues "
                + "und arXiv-Metadaten werden zu verlinkten Vorschlägen. Akzeptanztest, Zeitbox und Erfolgsprognose "
                + "bleiben offen für Review; der Lauf schreibt keinen Anwendungscode und liest keine privaten Chats.",
                "GitHub + arXiv → Quests → ProjectPlanner", "Quelle, Evidenz, späterer Test", 
                "https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/blob/main/matrixgame-core/matrixgame-core/quest-agent/README.md", 440, 390));

        edges.add(new Edge("layer-0", "matrix-core-loop", "zweiter ausführbarer Projektkern"));
        edges.add(new Edge("matrix-core-loop", "nmaxmax-agent", "Agentenregel im Ressourcenzyklus"));
        edges.add(new Edge("nmaxmax-agent", "arena-results", "in wiederholten Modellläufen geprüft"));
        edges.add(new Edge("arena-results", "personal-habitat-loop", "Übertragung offen; neue Daten nötig"));
        edges.add(new Edge("software-engineering-loop", "personal-habitat-loop", "messbare Anforderungen und Akzeptanztests"));
        edges.add(new Edge("software-engineering-loop", "project-planner", "User Story und passender Testprozess"));
        edges.add(new Edge("matrix-core-loop", "project-planner", "Input → Operation → Output und Feedback"));
        edges.add(new Edge("project-planner", "personal-habitat-loop", "wiederverwendbares Schema; persönliche Daten lokal"));
        edges.add(new Edge("research-link-graph", "matrix-core-loop", "Quellen finden und verknüpfen"));
        edges.add(new Edge("research-link-graph", "quest-discovery-agent", "kuratierte Quellen und Metadaten"));
        edges.add(new Edge("quest-discovery-agent", "project-planner", "Review, Akzeptanztest, Zeitbox, Prognose"));
        edges.add(new Edge("project-planner", "quest-discovery-agent", "gemessene Ergebnisse verbessern spätere Zyklen"));

        // COSMIC MOTION: source-linked reference frame cards, connected in zoomable sequence.
        double darmstadtSpeed = CosmicReferenceFrameModel.DARMSTADT_SURFACE_ROTATION_KM_S;
        nodes.add(new Node("cosmic-local-enu", "COSMIC 1 · Lokaler Beobachter / ENU", 1, "MODEL",
                "E1_SOURCE_LINKED", "VERIFIED",
                "Lokaler Tangentialrahmen East-North-Up. Für den öffentlichen Darmstadt-Stadtbezug "
                + "berechnet das WGS84-Modell bei 49.87055556° Breite und angenommener Höhe 0 m "
                + "eine ostwärtige Rotationsgeschwindigkeit von " + number(darmstadtSpeed)
                + " km/s. Kein persönlicher GPS-Punkt und keine Messung.",
                "v = ω · (N(φ)+h) · cos(φ)", "km/s; ENU; Höhe m",
                "https://ungegn.un.org/dashboard/cities/details?id=729", 130, 1470));
        nodes.add(new Node("cosmic-itrs", "COSMIC 2 · ITRS / ITRF", 1, "FACT",
                "E1_SOURCE_LINKED", "N/A",
                "International Terrestrial Reference System: Ursprung im Erdschwerpunkt, "
                + "erdgebundene Achsen. ITRF ist die praktische Realisierung aus geodätischen Stationen. "
                + "Die Achsen rotieren mit der Erde.",
                "ITRS ↔ ICRS via Earth Orientation Parameters", "Erdkoordinaten / Zeit",
                "https://www.iers.org/iers/en/dataproducts/itrs/itrs", 440, 1470));
        nodes.add(new Node("cosmic-gcrs", "COSMIC 3 · GCRS", 1, "FACT",
                "E1_SOURCE_LINKED", "N/A",
                "Geocentric Celestial Reference System mit Ursprung im Erdschwerpunkt. "
                + "Es ist kinematisch nicht mit der Erde mitrotierend, sondern relativ zum BCRS ausgerichtet. "
                + "Die Umrechnung aus ITRS ist zeitabhängig und berücksichtigt Erdorientierung.",
                "[GCRS] = Q(t) R(t) W(t) [ITRS]", "zeitabhängige Koordinatentransformation",
                "https://iers-conventions.obspm.fr/content/chapter5/icc5.pdf", 750, 1470));
        nodes.add(new Node("cosmic-bcrs", "COSMIC 4 · BCRS / Sonnensystem-Baryzentrum", 1, "FACT",
                "E1_SOURCE_LINKED", "N/A",
                "Der Ursprung ist das Baryzentrum des Sonnensystems, nicht schlicht der Sonnenmittelpunkt. "
                + "NASA gibt 29.78 km/s mittlere heliozentrische Erdumlaufgeschwindigkeit an; "
                + "für einen exakten baryzentrischen Geschwindigkeitsvektor zu einem Datum brauchen wir JPL-Horizons-Ephemeriden.",
                "v_Erde,heliozentrisch ≈ 29.78 (29.29–30.29)", "km/s; mittlerer Skalarwert",
                "https://ssd.jpl.nasa.gov/horizons/manual.html | https://nssdc.gsfc.nasa.gov/planetary/factsheet/earthfact.html",
                1060, 1470));
        nodes.add(new Node("cosmic-galactocentric", "COSMIC 5 · Galaktozentrisches System", 1, "FACT",
                "E1_SOURCE_LINKED", "N/A",
                "Gaia-DR3-Auswertung 2026: mittlere lokale Rotation V0 = 228 ± 4 km/s; "
                + "Kreisgeschwindigkeit Vc = 234 ± 4 km/s am Sonnenradius. "
                + "Solare pekuliare Komponenten (U,V,W) = (10.5,14.5,7.33) km/s separat berichtet. "
                + "Die Größen sind nicht austauschbar und benötigen die Quellenkonvention.",
                "V0 = 228 ± 4; Vc = 234 ± 4; (U,V,W) separat", "km/s; Komponenten / Fehler",
                "https://doi.org/10.3390/galaxies14060101", 1370, 1470));
        nodes.add(new Node("cosmic-cmb", "COSMIC 6 · CMB-Dipol / kosmologischer Vergleich", 1, "FACT",
                "E1_SOURCE_LINKED", "N/A",
                "PDG 2024: Sonnensystem-Geschwindigkeit relativ zum CMB 369.82 ± 0.11 km/s "
                + "in Richtung Galactic (l,b) = (264.021°, 48.253°). Das ist das operationale "
                + "Dipol-Isotropie-System der CMB, kein nachgewiesener absoluter Ruhepunkt des Universums.",
                "v_SSB/CMB = 369.82 ± 0.11; l=264.021°; b=48.253°", "km/s; galaktische Richtung",
                "https://pdg.lbl.gov/2024/reviews/rpp2024-rev-astrophysical-constants.pdf", 1680, 1470));
        nodes.add(new Node("cosmic-transform-pipeline", "COSMIC · Transformations- und Zeitdienst", -1, "OPEN",
                "E1_SOURCE_LINKED", "PLANNED",
                "Nächste technische Schicht: IERS-EOP für Q/R/W, JPL-Horizons-State-Vektoren, "
                + "ICRS↔Galactic-Rotation, Galaktzentrum-Konvention, gemeinsamer Epoch-Zeitstempel "
                + "und Unsicherheitsfortpflanzung. Erst danach dürfen Vektoren kombiniert werden.",
                "state(frame A,t) → transform(A→B,t) → state(frame B,t)", "Position m; Geschwindigkeit km/s; Zeit",
                "https://iers-conventions.obspm.fr/content/chapter5/icc5.pdf | https://ssd.jpl.nasa.gov/horizons/manual.html",
                130, 1780));
        nodes.add(new Node("collective-mentor-quest", "KOLLEKTIV · 15-Minuten-Forschungskaffee", -1, "MODEL",
                "E0_UNASSESSED", "PLANNED",
                "Freiwillige Einstiegsquest für einen neuen Menschen im Kollektiv: gemeinsam genau eine "
                + "Frage prüfen. Mögliche Rollen: mathematische Plausibilitätsprüfung, Einheiten und Vektoren, "
                + "VWL-Ressourcenmodelle, Quellenkritik oder Visualisierung. Kein Coding und kein GitHub-Konto "
                + "erforderlich. Die Person entscheidet selbst, ob sie weiter mitmachen möchte; private Daten bleiben privat.",
                "eine Frage → ein Review → eine Verbesserung / offene Frage", "15 Minuten als Start-Zeitbox",
                "COLLECTIVE_RESEARCH_ONBOARDING_QUEST_V0_1.md", 750, 1780));

        edges.add(new Edge("cosmic-local-enu", "cosmic-itrs", "lokale Achsen auf Erdrotation beziehen"));
        edges.add(new Edge("cosmic-itrs", "cosmic-gcrs", "IERS: Q(t) R(t) W(t)"));
        edges.add(new Edge("cosmic-gcrs", "cosmic-bcrs", "geozentrisch → baryzentrisch"));
        edges.add(new Edge("cosmic-bcrs", "cosmic-galactocentric", "Sonnensystem → Milchstraße"));
        edges.add(new Edge("cosmic-galactocentric", "cosmic-cmb", "Galaxis → CMB-Dipolrahmen"));
        edges.add(new Edge("cosmic-transform-pipeline", "cosmic-itrs", "EOP / Erdorientierung"));
        edges.add(new Edge("cosmic-transform-pipeline", "cosmic-bcrs", "JPL-Ephemeriden"));
        edges.add(new Edge("cosmic-transform-pipeline", "cosmic-galactocentric", "Galaktische Achsen und Ursprung"));
        edges.add(new Edge("cosmic-transform-pipeline", "cosmic-cmb", "Dipolvektor / gemeinsamer Epoch"));
        edges.add(new Edge("matrix-core-loop", "collective-mentor-quest", "gemeinsam beobachten und prüfen"));
        edges.add(new Edge("project-planner", "collective-mentor-quest", "kleine User Story mit Akzeptanzkriterium"));
    }

    private void focusReferenceFrames() {
        selected = find("cosmic-local-enu");
        if (selected != null) {
            updateInspector();
            canvas.centerOn(selected);
        }
    }

    private Node find(String id) {
        for (Node node : nodes) if (node.id.equals(id)) return node;
        return null;
    }

    private void addNode() {
        JTextField title = new JTextField();
        JComboBox<String> kind = new JComboBox<String>(new String[] { "OPEN", "HYPOTHESIS", "MODEL", "FACT" });
        JTextArea summary = new JTextArea(5, 28);
        JTextField equation = new JTextField();
        JTextField unit = new JTextField();
        JTextField source = new JTextField();
        JComboBox<String> evidence = new JComboBox<String>(new String[] {
                "E0_UNASSESSED", "E1_SOURCE_LINKED", "E2_CORROBORATED", "E3_REPRODUCED", "E4_REVIEWED_OR_FORMALIZED" });
        JComboBox<String> implementation = new JComboBox<String>(new String[] {
                "N/A", "PLANNED", "PROTOTYPE", "IMPLEMENTED", "TESTED", "VERIFIED" });
        JPanel form = new JPanel(new java.awt.GridLayout(0, 1, 3, 3));
        form.add(new JLabel("Titel")); form.add(title);
        form.add(new JLabel("Status (FACT nur mit klarer Quelle)")); form.add(kind);
        form.add(new JLabel("Zusammenfassung / Annahmen")); form.add(new JScrollPane(summary));
        form.add(new JLabel("Gleichung (optional)")); form.add(equation);
        form.add(new JLabel("Einheit (optional)")); form.add(unit);
        form.add(new JLabel("Quelle / Fundstelle")); form.add(source);
        form.add(new JLabel("Beleglage (prüfbar, getrennt vom Claim-Status)")); form.add(evidence);
        form.add(new JLabel("Software-Implementierung (optional)")); form.add(implementation);
        int answer = JOptionPane.showConfirmDialog(null, form, "Forschungsnode", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION || title.getText().trim().isEmpty()) return;
        if ("FACT".equals(kind.getSelectedItem()) && source.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "FACT benötigt mindestens eine konkrete Quelle / Fundstelle.",
                    "Quelle erforderlich", JOptionPane.WARNING_MESSAGE);
            return;
        }
        double x = 170 + (nodes.size() % 3) * 280;
        double y = 650 + (nodes.size() / 3) * 180;
        Node node = new Node("contribution-" + nextId++, title.getText().trim(), -1,
                (String) kind.getSelectedItem(), (String) evidence.getSelectedItem(),
                (String) implementation.getSelectedItem(), summary.getText().trim(),
                equation.getText().trim(), unit.getText().trim(), source.getText().trim(), x, y);
        nodes.add(node);
        selected = node;
        updateInspector();
        canvas.repaint();
    }

    private void addForecast() {
        if (selected == null) return;
        JTextField target = new JTextField();
        JTextField probability = new JTextField();
        JTextField due = new JTextField(LocalDate.now().plusMonths(1).toString());
        JTextField modelVersion = new JTextField(selected.id + "@local");
        JTextField seed = new JTextField();
        JComboBox<String> basis = new JComboBox<String>(new String[] {
                "SUBJECTIVE_ESTIMATE", "MODEL_OUTPUT_MANUAL_ENTRY" });
        JTextArea method = new JTextArea(4, 28);
        JPanel form = new JPanel(new java.awt.GridLayout(0, 1, 3, 3));
        form.add(new JLabel("Was genau wird bis zum Datum als wahr/falsch gewertet?")); form.add(target);
        form.add(new JLabel("Manuell eingetragene Wahrscheinlichkeit (0 bis 1; zunächst unkalibriert)")); form.add(probability);
        form.add(new JLabel("Prüfdatum ISO (JJJJ-MM-TT)")); form.add(due);
        form.add(new JLabel("Prognosebasis")); form.add(basis);
        form.add(new JLabel("Modellversion / Referenz")); form.add(modelVersion);
        form.add(new JLabel("Seed (optional)")); form.add(seed);
        form.add(new JLabel("Methode und Annahmen")); form.add(new JScrollPane(method));
        int answer = JOptionPane.showConfirmDialog(null, form, "Prognose erfassen", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) return;
        try {
            double p = Double.parseDouble(probability.getText().trim());
            if (!validProbability(p) || target.getText().trim().isEmpty() || !validDueDate(due.getText().trim())
                    || modelVersion.getText().trim().isEmpty())
                throw new IllegalArgumentException("p muss 0–1 sein; Ziel, gültiges ISO-Datum und Modellreferenz sind erforderlich.");
            selected.forecasts.add(new Forecast("forecast-" + nextId++, target.getText().trim(),
                    due.getText().trim(), method.getText().trim(), modelVersion.getText().trim(), seed.getText().trim(),
                    (String) basis.getSelectedItem(), p));
            updateInspector();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(null, "Ungültige Prognose: " + ex.getMessage(), "Eingabefehler",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void runBaselineSimulation(JFrame parent) {
        if (selected == null || !"newton-baseline".equals(selected.id)) {
            JOptionPane.showMessageDialog(parent, "Wähle zuerst den Newton-Baseline-Knoten aus.");
            return;
        }
        JTextField mass = new JTextField("5.9722e24");
        JTextField massUncertainty = new JTextField("0.1");
        JTextField radius = new JTextField("6.371e6");
        JTextField radiusUncertainty = new JTextField("0.1");
        JTextField samples = new JTextField("5000");
        JTextField seed = new JTextField("42");
        JTextField source = new JTextField("Demo-Eingaben; Primärquelle noch zu ergänzen");
        JPanel form = new JPanel(new java.awt.GridLayout(0, 1, 3, 3));
        form.add(new JLabel("Masse M in kg (Demo: Erde; eigene Quelle für echte Nutzung ergänzen)")); form.add(mass);
        form.add(new JLabel("Uniformer Eingabebereich für M in % um den Mittelwert (0–49)")); form.add(massUncertainty);
        form.add(new JLabel("Abstand r in m (Demo: Erdradius)")); form.add(radius);
        form.add(new JLabel("Uniformer Eingabebereich für r in % um den Mittelwert (0–49)")); form.add(radiusUncertainty);
        form.add(new JLabel("Anzahl Stichproben (100–100000)")); form.add(samples);
        form.add(new JLabel("Reproduzierbarer Zufalls-Seed")); form.add(seed);
        form.add(new JLabel("Eingabequelle / Herkunft")); form.add(source);
        form.add(new JLabel("Modell: a = G·M/r², G=6.67430e-11 SI; unabhängige uniforme Eingabebereiche, keine Messfehlerdaten."));
        if (JOptionPane.showConfirmDialog(parent, form, "Monte-Carlo-Modelllauf", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        try {
            double m = Double.parseDouble(mass.getText().trim());
            double um = Double.parseDouble(massUncertainty.getText().trim());
            double r = Double.parseDouble(radius.getText().trim());
            double ur = Double.parseDouble(radiusUncertainty.getText().trim());
            int n = Integer.parseInt(samples.getText().trim());
            long runSeed = Long.parseLong(seed.getText().trim());
            if (source.getText().trim().isEmpty()) throw new IllegalArgumentException("Eingabequelle ist erforderlich.");
            SimulationRun run = simulateGravity(m, um, r, ur, n, runSeed, source.getText().trim());
            simulationRuns.clear();
            simulationRuns.add(run);
            updateInspector();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(parent, "Ungültige Modellparameter: " + ex.getMessage(), "Eingabefehler",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    static SimulationRun simulateGravity(double massKg, double massUncertaintyPercent,
            double radiusM, double radiusUncertaintyPercent, int samples, long seed, String inputSource) {
        if (!Double.isFinite(massKg) || massKg <= 0.0 || !Double.isFinite(radiusM) || radiusM <= 0.0)
            throw new IllegalArgumentException("Masse und Abstand müssen endlich und positiv sein.");
        if (!Double.isFinite(massUncertaintyPercent) || massUncertaintyPercent < 0.0 || massUncertaintyPercent >= 50.0
                || !Double.isFinite(radiusUncertaintyPercent) || radiusUncertaintyPercent < 0.0 || radiusUncertaintyPercent >= 50.0)
            throw new IllegalArgumentException("Eingangsvariation muss jeweils zwischen 0 und 50 Prozent liegen.");
        if (samples < 100 || samples > 100000) throw new IllegalArgumentException("Stichprobenzahl muss zwischen 100 und 100000 liegen.");
        if (inputSource == null || inputSource.trim().isEmpty()) throw new IllegalArgumentException("Input provenance is required.");
        Random random = new Random(seed);
        double[] values = new double[samples];
        for (int i = 0; i < samples; i++) {
            double m = massKg * (1.0 + uniformPercent(random, massUncertaintyPercent));
            double r = radiusM * (1.0 + uniformPercent(random, radiusUncertaintyPercent));
            values[i] = G_SI * m / (r * r);
        }
        return new SimulationRun(seed, samples, massKg, massUncertaintyPercent, radiusM,
                radiusUncertaintyPercent, inputSource.trim(), values);
    }

    private static double uniformPercent(Random random, double percent) {
        return (random.nextDouble() * 2.0 - 1.0) * percent / 100.0;
    }

    private static boolean newtonDimensionsMatch() {
        // [mass, length, time]; G=(-1,3,-2), M=(1,0,0), r^-2=(0,-2,0).
        int[] gravity = new int[] { -1, 3, -2 };
        int[] mass = new int[] { 1, 0, 0 };
        int[] inverseRadiusSquared = new int[] { 0, -2, 0 };
        int[] result = new int[3];
        for (int i = 0; i < 3; i++) result[i] = gravity[i] + mass[i] + inverseRadiusSquared[i];
        return Arrays.equals(result, new int[] { 0, 1, -2 }); // m/s^2
    }

    private void resolveForecast() {
        if (selected == null) return;
        List<Forecast> pending = new ArrayList<Forecast>();
        for (Forecast f : selected.forecasts) if (f.outcome == null) pending.add(f);
        if (pending.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Für die Auswahl gibt es keine offenen Prognosen.");
            return;
        }
        JComboBox<Forecast> forecasts = new JComboBox<Forecast>(pending.toArray(new Forecast[pending.size()]));
        forecasts.setRenderer(new javax.swing.DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;
            public java.awt.Component getListCellRendererComponent(javax.swing.JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Forecast) {
                    Forecast f = (Forecast) value;
                    setText(f.target + " · p=" + f.probability + " · " + f.dueDate);
                }
                return this;
            }
        });
        JComboBox<String> outcome = new JComboBox<String>(new String[] { "eingetreten / Ja", "nicht eingetreten / Nein" });
        JPanel form = new JPanel(new java.awt.GridLayout(0, 1, 4, 4));
        form.add(new JLabel("Vorherige Prognose auswählen")); form.add(forecasts);
        form.add(new JLabel("Beobachtetes Ergebnis")); form.add(outcome);
        if (JOptionPane.showConfirmDialog(null, form, "Ergebnis erfassen", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            Forecast f = (Forecast) forecasts.getSelectedItem();
            f.outcome = Boolean.valueOf(outcome.getSelectedIndex() == 0);
            updateInspector();
        }
    }

    private void exportJsonl(JFrame parent) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("matrixgame-research.jsonl"));
        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) return;
        Path path = chooser.getSelectedFile().toPath();
        try (BufferedWriter out = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            for (Node node : nodes) {
                out.write("{\"type\":\"research_node\",\"id\":" + quote(node.id)
                        + ",\"title\":" + quote(node.title)
                        + ",\"layer\":" + node.layer
                        + ",\"claim_status\":" + quote(node.kind)
                        + ",\"evidence_status\":" + quote(node.evidence)
                        + ",\"implementation_status\":" + quote(node.implementationStatus)
                        + ",\"summary\":" + quote(node.summary)
                        + ",\"equation\":" + quote(node.equation)
                        + ",\"unit\":" + quote(node.unit)
                        + ",\"source\":" + quote(node.source) + "}");
                out.newLine();
                for (Forecast f : node.forecasts) {
                    String outcome = f.outcome == null ? "null" : f.outcome.toString();
                    String score = f.outcome == null ? "null" : number(f.brierScore());
                    out.write("{\"type\":\"forecast\",\"id\":" + quote(f.id)
                            + ",\"node_id\":" + quote(node.id)
                            + ",\"target\":" + quote(f.target)
                            + ",\"due_date\":" + quote(f.dueDate)
                            + ",\"method\":" + quote(f.method)
                            + ",\"model_version\":" + quote(f.modelVersion)
                            + ",\"seed\":" + quote(f.seed)
                            + ",\"probability_basis\":" + quote(f.probabilityBasis)
                            + ",\"probability\":" + number(f.probability)
                            + ",\"calibration_status\":" + quote("UNCALIBRATED")
                            + ",\"outcome\":" + outcome + ",\"brier_score\":" + score + "}");
                    out.newLine();
                }
            }
            for (SimulationRun run : simulationRuns) {
                StringBuilder bins = new StringBuilder("[");
                for (int i = 0; i < run.histogram.length; i++) {
                    if (i > 0) bins.append(',');
                    bins.append(run.histogram[i]);
                }
                bins.append(']');
                out.write("{\"type\":\"simulation_run\",\"model_id\":\"newton-baseline\",\"model_version\":\"gravity-uniform-input-v1\""
                        + ",\"seed\":" + run.seed + ",\"samples\":" + run.samples
                        + ",\"mass_kg\":" + number(run.massKg)
                        + ",\"mass_uniform_input_range_percent\":" + number(run.massUncertaintyPercent)
                        + ",\"radius_m\":" + number(run.radiusM)
                        + ",\"radius_uniform_input_range_percent\":" + number(run.radiusUncertaintyPercent)
                        + ",\"input_source\":" + quote(run.inputSource)
                        + ",\"g_si\":" + number(G_SI) + ",\"g_source\":\"CODATA citation not attached\""
                        + ",\"assumption\":\"independent uniform input ranges; Newton point-mass field; not empirical validation\""
                        + ",\"unit\":\"m/s^2\",\"mean\":" + number(run.mean)
                        + ",\"q05\":" + number(run.q05) + ",\"median\":" + number(run.median)
                        + ",\"q95\":" + number(run.q95) + ",\"histogram_counts\":" + bins + "}");
                out.newLine();
            }
            for (Edge edge : edges) {
                out.write("{\"type\":\"research_edge\",\"from\":" + quote(edge.from)
                        + ",\"to\":" + quote(edge.to) + ",\"label\":" + quote(edge.label) + "}");
                out.newLine();
            }
            JOptionPane.showMessageDialog(parent, "Forschungsgraph exportiert nach:\n" + path);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(parent, "Export fehlgeschlagen: " + ex.getMessage(), "Dateifehler",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String quote(String value) {
        StringBuilder out = new StringBuilder("\"");
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '"' || c == '\\') out.append('\\').append(c);
            else if (c == '\n') out.append("\\n");
            else if (c == '\r') out.append("\\r");
            else if (c == '\t') out.append("\\t");
            else if (c < 0x20) out.append(String.format(Locale.ROOT, "\\u%04x", (int) c));
            else out.append(c);
        }
        return out.append('"').toString();
    }

    private static String number(double value) { return String.format(Locale.ROOT, "%.12g", value); }
    private static boolean validProbability(double p) { return !Double.isNaN(p) && !Double.isInfinite(p) && p >= 0.0 && p <= 1.0; }
    private static boolean validDueDate(String value) {
        try { LocalDate.parse(value); return true; }
        catch (DateTimeParseException ex) { return false; }
    }

    private void updateInspector() {
        if (selected == null) { inspector.setText("Wähle einen Knoten aus."); return; }
        StringBuilder text = new StringBuilder();
        text.append(selected.title).append("\n\n")
            .append("ID: ").append(selected.id).append("\n")
            .append("Status: ").append(selected.kind).append("\n")
            .append("Beleglage: ").append(selected.evidence).append("\n")
            .append("Software-Implementierung: ").append(selected.implementationStatus).append("\n")
            .append("Schicht: ").append(selected.layer < 0 ? "offen / projektübergreifend" : selected.layer).append("\n\n")
            .append(selected.summary).append("\n\n")
            .append("Gleichung: ").append(selected.equation).append("\n")
            .append("Einheit: ").append(selected.unit).append("\n")
            .append("Quelle: ").append(selected.source).append("\n\n")
            .append("Prognosen: ").append(selected.forecasts.size()).append("\n");
        int resolved = 0;
        double score = 0.0;
        for (Forecast f : selected.forecasts) {
            text.append("• ").append(f.target).append("\n  p=").append(f.probability)
                .append("; Basis: ").append(f.probabilityBasis)
                .append("; Modell: ").append(f.modelVersion)
                .append("; Prüfung: ").append(f.dueDate).append("; ");
            if (f.outcome == null) text.append("OFFEN / UNKALIBRIERT\n");
            else {
                double brier = f.brierScore();
                score += brier;
                resolved++;
                text.append("Ergebnis=").append(f.outcome ? "Ja" : "Nein")
                    .append("; Brier=").append(number(brier)).append("\n");
            }
        }
        if (resolved > 0) text.append("\nMittlerer Brier-Score (nur aufgelöste Fälle, keine Kalibrierungsaussage bei kleiner Stichprobe): ")
                .append(number(score / resolved)).append("\n");
        if ("newton-baseline".equals(selected.id) && !simulationRuns.isEmpty()) {
            SimulationRun run = simulationRuns.get(simulationRuns.size() - 1);
            text.append("\nModellverteilung (Monte Carlo, Seed ").append(run.seed).append(", n=")
                .append(run.samples).append("): independent uniform input ranges\n")
                .append("M uniform range: ").append(number(run.massKg)).append(" kg ± ").append(run.massUncertaintyPercent).append("%\n")
                .append("r uniform range: ").append(number(run.radiusM)).append(" m ± ").append(run.radiusUncertaintyPercent).append("%\n")
                .append("Eingabequelle: ").append(run.inputSource).append("\n")
                .append("a mean = ").append(number(run.mean)).append(" m/s²\n")
                .append("5–95% band = [").append(number(run.q05)).append(", ").append(number(run.q95)).append("] m/s²\n")
                .append("Das Band folgt nur aus diesen Modellannahmen; es ist keine Wahrscheinlichkeit, dass das Modell wahr ist.\n");
        }
        text.append("\nWahrscheinlichkeit ist zunächst eine dokumentierte Einschätzung, kein empirisch kalibrierter Wert.");
        inspector.setText(text.toString());
        inspector.setCaretPosition(0);
        canvas.repaint();
    }

    private final class ResearchCanvas extends JPanel {
        private static final long serialVersionUID = 1L;
        private double cameraX = 710;
        private double cameraY = 350;
        private double zoom = 0.85;
        private Point last;
        private boolean moved;

        ResearchCanvas() {
            setBackground(new Color(14, 18, 24));
            setPreferredSize(new Dimension(1000, 750));
            setToolTipText("Canvas: Klick wählt einen Knoten; Mausrad zoomt; Ziehen verschiebt die Ansicht.");
            addMouseListener(new MouseAdapter() {
                public void mousePressed(MouseEvent e) { last = e.getPoint(); moved = false; }
                public void mouseReleased(MouseEvent e) {
                    if (!moved && SwingUtilities.isLeftMouseButton(e)) {
                        Node hit = hit(e.getX(), e.getY());
                        if (hit != null) { selected = hit; updateInspector(); }
                    }
                    last = null;
                }
            });
            addMouseMotionListener(new MouseAdapter() {
                public void mouseDragged(MouseEvent e) {
                    if (last == null) return;
                    int dx = e.getX() - last.x, dy = e.getY() - last.y;
                    if (Math.abs(dx) + Math.abs(dy) > 2) moved = true;
                    cameraX -= dx / zoom;
                    cameraY -= dy / zoom;
                    last = e.getPoint();
                    repaint();
                }
            });
            addMouseWheelListener(new MouseWheelListener() {
                public void mouseWheelMoved(MouseWheelEvent e) {
                    double oldZoom = zoom;
                    double wx = cameraX + (e.getX() - getWidth() / 2.0) / oldZoom;
                    double wy = cameraY + (e.getY() - getHeight() / 2.0) / oldZoom;
                    zoom = Math.max(0.25, Math.min(2.5, zoom * Math.pow(1.15, -e.getWheelRotation())));
                    cameraX = wx - (e.getX() - getWidth() / 2.0) / zoom;
                    cameraY = wy - (e.getY() - getHeight() / 2.0) / zoom;
                    repaint();
                }
            });
        }

        private int sx(double x) { return (int) Math.round(getWidth() / 2.0 + (x - cameraX) * zoom); }
        private int sy(double y) { return (int) Math.round(getHeight() / 2.0 + (y - cameraY) * zoom); }
        private int nodeHeight(Node node) {
            return "newton-baseline".equals(node.id) && !simulationRuns.isEmpty() ? 214 : 126;
        }
        void centerOn(Node node) {
            // Frame all six cards on entry; normal wheel zoom and panning remain available.
            cameraX = 1030;
            cameraY = 1533;
            zoom = 0.52;
            repaint();
        }

        private Node hit(int px, int py) {
            for (int i = nodes.size() - 1; i >= 0; i--) {
                Node node = nodes.get(i);
                int x = sx(node.x), y = sy(node.y);
                if (px >= x && px <= x + (int) (250 * zoom) && py >= y && py <= y + (int) (nodeHeight(node) * zoom)) return node;
            }
            return null;
        }

        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            drawGrid(g);
            for (Edge edge : edges) drawEdge(g, edge);
            for (Node node : nodes) drawNode(g, node);
            g.setColor(new Color(195, 205, 220));
            g.drawString("Forschungsgraph · Pfeile zeigen Projektabhängigkeit oder ausdrücklich etikettierte Verbindungen", 14, 22);
        }

        private void drawGrid(Graphics2D g) {
            g.setColor(new Color(28, 35, 46));
            int spacing = Math.max(24, (int) (60 * zoom));
            for (int x = Math.floorMod((int) (getWidth() / 2.0 - cameraX * zoom), spacing); x < getWidth(); x += spacing)
                g.drawLine(x, 0, x, getHeight());
            for (int y = Math.floorMod((int) (getHeight() / 2.0 - cameraY * zoom), spacing); y < getHeight(); y += spacing)
                g.drawLine(0, y, getWidth(), y);
        }

        private void drawEdge(Graphics2D g, Edge edge) {
            Node a = find(edge.from), b = find(edge.to);
            if (a == null || b == null) return;
            int x1 = sx(a.x + 250), y1 = sy(a.y + 63);
            int x2 = sx(b.x), y2 = sy(b.y + 63);
            g.setColor(new Color(110, 135, 165));
            g.setStroke(new BasicStroke(1.5f));
            g.drawLine(x1, y1, x2, y2);
            g.setColor(new Color(165, 180, 198));
            g.drawString(edge.label, (x1 + x2) / 2, (y1 + y2) / 2 - 5);
        }

        private void drawNode(Graphics2D g, Node node) {
            int x = sx(node.x), y = sy(node.y), w = (int) (250 * zoom), h = (int) (nodeHeight(node) * zoom);
            Color fill = node.kind.equals("HYPOTHESIS") ? new Color(100, 68, 34)
                    : node.kind.equals("OPEN") ? new Color(68, 68, 78)
                    : node.kind.equals("FACT") ? new Color(35, 88, 65) : new Color(37, 67, 95);
            g.setColor(fill);
            g.fillRoundRect(x, y, w, h, 14, 14);
            g.setColor(node == selected ? new Color(255, 220, 105) : new Color(130, 155, 180));
            g.setStroke(new BasicStroke(node == selected ? 2.5f : 1.2f));
            g.drawRoundRect(x, y, w, h, 14, 14);
            if (zoom >= 0.48) {
                g.setColor(Color.WHITE);
                g.setFont(getFont().deriveFont(Font.BOLD, Math.max(11f, (float) (13 * zoom))));
                g.drawString(clip(node.title, Math.max(16, (int) (35 * zoom))), x + 10, y + 22);
                g.setFont(getFont().deriveFont(Font.PLAIN, Math.max(10f, (float) (11 * zoom))));
                g.setColor(new Color(224, 229, 235));
                g.drawString(node.kind + " · " + node.evidence, x + 10, y + 43);
                g.drawString(clip(node.equation, Math.max(16, (int) (35 * zoom))), x + 10, y + 63);
                g.drawString("Prognosen: " + node.forecasts.size(), x + 10, y + 83);
                if ("newton-baseline".equals(node.id) && !simulationRuns.isEmpty() && zoom >= 0.65) {
                    SimulationRun run = simulationRuns.get(simulationRuns.size() - 1);
                    int chartX = x + 12;
                    int chartY = y + (int) (112 * zoom);
                    int chartW = Math.max(60, w - 24);
                    int chartH = Math.max(22, (int) (58 * zoom));
                    int max = 1;
                    for (int count : run.histogram) max = Math.max(max, count);
                    g.setColor(new Color(80, 175, 205));
                    for (int i = 0; i < run.histogram.length; i++) {
                        int barW = Math.max(2, chartW / run.histogram.length - 2);
                        int barH = (int) ((chartH - 12) * run.histogram[i] / (double) max);
                        int bx = chartX + i * chartW / run.histogram.length;
                        g.fillRect(bx, chartY + chartH - barH, barW, barH);
                    }
                    g.setColor(new Color(225, 232, 240));
                    g.drawString("a [m/s²] · mean " + number(run.mean), chartX, chartY + chartH + 14);
                }
            }
        }

        private String clip(String value, int max) {
            if (value.length() <= max) return value;
            return value.substring(0, Math.max(1, max - 1)) + "…";
        }
    }

    static List<String> selfTests() {
        List<String> results = new ArrayList<String>();
        results.add(test(validProbability(0.0) && validProbability(1.0) && validProbability(0.5)
                && !validProbability(-0.01) && !validProbability(1.01) && !validProbability(Double.NaN),
                "Research forecast probability validation"));
        Forecast yes = new Forecast("t1", "event", "2027-01-31", "method", "m1", "42", "MODEL_OUTPUT_MANUAL_ENTRY", 0.9);
        yes.outcome = Boolean.TRUE;
        Forecast no = new Forecast("t2", "event", "2027-01-31", "method", "m1", "42", "MODEL_OUTPUT_MANUAL_ENTRY", 0.9);
        no.outcome = Boolean.FALSE;
        results.add(test(Math.abs(yes.brierScore() - 0.01) < 1e-12 && Math.abs(no.brierScore() - 0.81) < 1e-12,
                "Research Brier score resolved outcomes"));
        Forecast pending = new Forecast("t3", "event", "2027-01-31", "method", "m1", "", "SUBJECTIVE_ESTIMATE", 0.4);
        boolean pendingRejected = false;
        try { pending.brierScore(); } catch (IllegalStateException expected) { pendingRejected = true; }
        results.add(test(pendingRejected, "Research unresolved forecasts have no score"));
        results.add(test(validDueDate("2027-01-31") && !validDueDate("2027-02-31"),
                "Research forecast dates use valid ISO calendar dates"));
        results.add(test(newtonDimensionsMatch(), "Newton gravity dimensional check gives m/s^2"));
        ResearchWorkspace seeded = new ResearchWorkspace();
        Node routine = seeded.find("gentle-routine-app");
        Node dimension = seeded.find("radial-flux-dimension-baseline");
        Node cubeCounts = seeded.find("cube-cell-counts");
        Node electron = seeded.find("electron-sixth");
        Node nistMass = seeded.find("nist-electron-mass");
        results.add(test(routine != null && routine.summary.contains("Keine Streaks")
                && routine.summary.contains("lokal"), "Research graph shows user-controlled local routine"));
        results.add(test(dimension != null && dimension.equation.contains("1-d")
                && dimension.summary.contains("nicht die Raumdimension"), "Research graph states conditional dimension law"));
        results.add(test(cubeCounts != null && cubeCounts.equation.contains("2³ = 8")
                && cubeCounts.summary.contains("keinen physikalischen Beleg"), "Research graph keeps cube counts out of physical evidence"));
        results.add(test(electron != null && "HYPOTHESIS".equals(electron.kind)
                && nistMass != null && "FACT".equals(nistMass.kind), "Research graph keeps electron proposal separate from NIST reference"));
        Node agent = seeded.find("quest-discovery-agent");
        results.add(test(agent != null && agent.summary.contains("öffentliche Repo-Issues")
                && agent.summary.contains("keine privaten Chats"), "Research graph shows public-source quest discovery scope"));
        Node localFrame = seeded.find("cosmic-local-enu");
        Node itrsFrame = seeded.find("cosmic-itrs");
        Node gcrsFrame = seeded.find("cosmic-gcrs");
        Node baryFrame = seeded.find("cosmic-bcrs");
        Node galacticFrame = seeded.find("cosmic-galactocentric");
        Node cmbFrame = seeded.find("cosmic-cmb");
        Node transformFrame = seeded.find("cosmic-transform-pipeline");
        Node mentorQuest = seeded.find("collective-mentor-quest");
        results.add(test(localFrame != null && localFrame.summary.contains("WGS84")
                && itrsFrame != null && gcrsFrame != null && baryFrame != null
                && galacticFrame != null && cmbFrame != null,
                "Research graph includes the six source-linked cosmic reference frames"));
        results.add(test(transformFrame != null && transformFrame.implementationStatus.equals("PLANNED")
                && transformFrame.summary.contains("JPL-Horizons"),
                "Research graph keeps full ephemeris/transform service explicitly planned"));
        results.add(test(mentorQuest != null && mentorQuest.summary.contains("VWL-Ressourcenmodelle")
                && mentorQuest.summary.contains("entscheidet selbst"),
                "Research graph includes voluntary multidisciplinary onboarding quest"));
        SimulationRun sim1 = simulateGravity(5.9722e24, 0.1, 6.371e6, 0.1, 1000, 42, "test source");
        SimulationRun sim2 = simulateGravity(5.9722e24, 0.1, 6.371e6, 0.1, 1000, 42, "test source");
        results.add(test(sim1.mean == sim2.mean && Arrays.equals(sim1.histogram, sim2.histogram),
                "Research Monte-Carlo run reproduces from its seed"));
        results.add(test(sim1.q05 <= sim1.median && sim1.median <= sim1.q95,
                "Research Monte-Carlo quantiles are ordered"));
        boolean invalidModelRejected = false;
        try { simulateGravity(1.0, 1.0, 1.0, 50.0, 99, 1, "test source"); }
        catch (IllegalArgumentException expected) { invalidModelRejected = true; }
        results.add(test(invalidModelRejected, "Research Monte-Carlo rejects invalid inputs"));
        results.add(test("\"quote\\\" and\\nline\"".equals(quote("quote\" and\nline")),
                "Research JSONL string escaping"));
        return results;
    }

    private static String test(boolean ok, String name) { return (ok ? "PASS" : "FAIL") + " - " + name; }
}
