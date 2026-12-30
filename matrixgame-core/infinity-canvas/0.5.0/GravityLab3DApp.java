package ordner1;

import de.matrixgame.gravity.AdaptiveGravityIntegrator;
import de.matrixgame.gravity.GravityConfig;
import de.matrixgame.gravity.GravityDiagnostics;
import de.matrixgame.gravity.GravityLab51Scenario;
import de.matrixgame.gravity.GravityLabStepper;
import de.matrixgame.gravity.GravitySnapshotJson;
import de.matrixgame.gravity.GravityState;
import de.matrixgame.gravity.MassPoint;
import de.matrixgame.gravity.Vec3;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * Java Swing 3D projection of the Matrixgame 51-core / six-satellite MODEL.
 * Camera zoom and projection are read-only rendering operations.
 */
public final class GravityLab3DApp extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final Color BG = new Color(10, 14, 24);
    private static final Color XY = new Color(75, 170, 255);
    private static final Color YZ = new Color(100, 225, 160);
    private static final Color ZX = new Color(240, 180, 90);

    private final GravityConfig gravity = new GravityConfig(GravityLab51Scenario.G_MODEL, 0.0);
    private final AdaptiveGravityIntegrator.Options options =
            new AdaptiveGravityIntegrator.Options(
                    1e-10, 2e-9, 1e-10, 2e-9,
                    1e-9, 0.02, 0.85, 0.2, 2.0, 50);

    private final JComboBox<String> projection =
            new JComboBox<String>(new String[] {"XY", "XZ", "YZ"});
    private final JSpinner satelliteMassField = new JSpinner(new SpinnerNumberModel(
            GravityLab51Scenario.RESIDUAL_PER_SATELLITE, 1e-6, 1000.0, 0.001));
    private final JSpinner orbitRadiusField = new JSpinner(new SpinnerNumberModel(
            GravityLab51Scenario.ORBIT_RADIUS, 2.5, 20.0, 0.1));
    private final JSpinner moduleEdgeField = new JSpinner(new SpinnerNumberModel(
            GravityLab51Scenario.MODULE_EDGE, 0.05, 0.5, 0.01));
    private final JSpinner speedFactorField = new JSpinner(new SpinnerNumberModel(
            1.0, 0.1, 3.0, 0.05));
    private final JLabel status = new JLabel();
    private final JLabel detail = new JLabel();
    private final GravityCanvas canvas = new GravityCanvas();
    private final Timer timer;

    private GravityState state;
    private double proposedDt = 0.002;
    private double lastError;
    private double initialEnergy;
    private int acceptedSteps;
    private int rejectedSteps;
    private int stepsPerFrame = 3;
    private double minAcceptedDt = Double.POSITIVE_INFINITY;
    private double maxAcceptedDt = 0.0;
    private boolean paused;
    private String failure;
    private final List<GravityState> frames = new ArrayList<GravityState>();

    public GravityLab3DApp() {
        super("Matrixgame Infinity Canvas · Adaptive Gravity Lab 3D · MODEL 0.2");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        setMinimumSize(new Dimension(980, 680));

        JPanel controls = new JPanel(new BorderLayout());
        JPanel parameterControls = new JPanel();
        parameterControls.add(new JLabel("Projektion:"));
        parameterControls.add(projection);
        parameterControls.add(new JLabel("Orbit-Radius R:"));
        parameterControls.add(orbitRadiusField);
        parameterControls.add(new JLabel("Geschwindigkeit v/v_circ:"));
        parameterControls.add(speedFactorField);
        parameterControls.add(new JLabel("Modulkante a:"));
        parameterControls.add(moduleEdgeField);
        parameterControls.add(new JLabel("Satellitenmasse [m_e]:"));
        parameterControls.add(satelliteMassField);

        JPanel actionControls = new JPanel();
        JButton residualMassButton = new JButton("Massenrest / 6");
        residualMassButton.addActionListener(e ->
                satelliteMassField.setValue(GravityLab51Scenario.RESIDUAL_PER_SATELLITE));
        JButton electronMassButton = new JButton("1 m_e je Satellit");
        electronMassButton.addActionListener(e -> satelliteMassField.setValue(1.0));
        JButton pauseButton = new JButton("Pause / Weiter");
        pauseButton.addActionListener(e -> paused = !paused);
        JButton resetButton = new JButton("Reset");
        resetButton.addActionListener(e -> reset());
        JButton slowerButton = new JButton("Weniger Schritte");
        slowerButton.addActionListener(e -> stepsPerFrame = Math.max(1, stepsPerFrame - 1));
        JButton fasterButton = new JButton("Mehr Schritte");
        fasterButton.addActionListener(e -> stepsPerFrame = Math.min(40, stepsPerFrame + 1));
        JButton exportButton = new JButton("JSON-Snapshot exportieren");
        exportButton.addActionListener(e -> exportSnapshot());
        actionControls.add(residualMassButton);
        actionControls.add(electronMassButton);
        actionControls.add(pauseButton);
        actionControls.add(slowerButton);
        actionControls.add(fasterButton);
        actionControls.add(resetButton);
        actionControls.add(exportButton);
        controls.add(parameterControls, BorderLayout.NORTH);
        controls.add(actionControls, BorderLayout.SOUTH);

        projection.addActionListener(e -> canvas.repaint());
        satelliteMassField.addChangeListener(e -> reset());
        orbitRadiusField.addChangeListener(e -> reset());
        speedFactorField.addChangeListener(e -> reset());
        moduleEdgeField.addChangeListener(e -> {
            updateReadout();
            canvas.repaint();
        });

        JPanel footer = new JPanel(new BorderLayout());
        footer.add(status, BorderLayout.NORTH);
        footer.add(detail, BorderLayout.SOUTH);
        status.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        detail.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));

        add(controls, BorderLayout.NORTH);
        add(canvas, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);

        reset();
        timer = new Timer(25, e -> tick());
        timer.start();
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosed(java.awt.event.WindowEvent e) { timer.stop(); }
        });
        setSize(1360, 900);
        setLocationRelativeTo(null);
    }

    public static void open() {
        Runnable action = () -> new GravityLab3DApp().setVisible(true);
        if (SwingUtilities.isEventDispatchThread()) action.run();
        else SwingUtilities.invokeLater(action);
    }

    private void reset() {
        double satelliteMass = spinnerValue(satelliteMassField);
        double orbitRadius = spinnerValue(orbitRadiusField);
        double speedFactor = spinnerValue(speedFactorField);
        state = GravityLab51Scenario.create(satelliteMass, orbitRadius, speedFactor);
        initialEnergy = GravityDiagnostics.measure(state, gravity).totalEnergy();
        proposedDt = options.maxStep();
        acceptedSteps = 0;
        rejectedSteps = 0;
        lastError = 0.0;
        minAcceptedDt = Double.POSITIVE_INFINITY;
        maxAcceptedDt = 0.0;
        failure = null;
        paused = false;
        frames.clear();
        frames.add(state);
        updateReadout();
        canvas.repaint();
    }

    private void tick() {
        if (paused || failure != null) return;
        try {
            for (int i = 0; i < stepsPerFrame; i++) {
                AdaptiveGravityIntegrator.StepResult result = GravityLabStepper.advance(
                        state, gravity, proposedDt, options, 0.035);
                state = result.state();
                proposedDt = result.nextSuggestedDt();
                lastError = result.normalizedError();
                acceptedSteps++;
                rejectedSteps += result.rejectedAttempts();
                minAcceptedDt = Math.min(minAcceptedDt, result.acceptedDt());
                maxAcceptedDt = Math.max(maxAcceptedDt, result.acceptedDt());
                if (acceptedSteps % 10 == 0) {
                    frames.add(state);
                    if (frames.size() > 601) frames.remove(1);
                }
            }
            updateReadout();
            canvas.repaint();
        } catch (RuntimeException ex) {
            failure = ex.getMessage() == null ? ex.getClass().getSimpleName() : ex.getMessage();
            updateReadout();
        }
    }

    private void updateReadout() {
        GravityDiagnostics.Summary d = GravityDiagnostics.measure(state, gravity);
        double energyDrift = initialEnergy == 0.0 ? 0.0
                : (d.totalEnergy() - initialEnergy) / Math.abs(initialEnergy);
        double minDistance = minimumPairDistance(state);
        double minDt = Double.isInfinite(minAcceptedDt) ? 0.0 : minAcceptedDt;
        double satelliteMass = spinnerValue(satelliteMassField);
        String preset;
        if (Math.abs(satelliteMass - GravityLab51Scenario.RESIDUAL_PER_SATELLITE) < 1e-10) {
            preset = "Rest/6 (per Definition bilanziert)";
        } else if (Math.abs(satelliteMass - 1.0) < 1e-12) {
            preset = "1 m_e je Satellit (explorativ)";
        } else {
            preset = "freie Modellmasse (explorativ)";
        }
        status.setText(String.format(Locale.ROOT,
                "t=%.6g  dt_next=%.3g  error=%.3g  accepted=%d  rejected=%d  dt[min,max]=[%.3g, %.3g]",
                state.time(), proposedDt, lastError, acceptedSteps, rejectedSteps,
                minDt, maxAcceptedDt));
        detail.setText(String.format(Locale.ROOT,
                "M=%.9f m_e  m_sat=%.6g  R=%.4g  v/v_circ=%.3g  a=%.3g  |P|=%.3g  |L|=%.6g  ΔE/E₀=%+.3g  r_min=%.4g  %s%s",
                d.totalMass(), satelliteMass, spinnerValue(orbitRadiusField),
                spinnerValue(speedFactorField), spinnerValue(moduleEdgeField),
                d.linearMomentum().norm(), d.angularMomentum().norm(),
                energyDrift, minDistance, preset,
                failure == null ? "" : "  STOP: " + failure));
    }

    private static double spinnerValue(JSpinner spinner) {
        return ((Number) spinner.getValue()).doubleValue();
    }

    private static double minimumPairDistance(GravityState s) {
        double minimum = Double.POSITIVE_INFINITY;
        for (int i = 0; i < s.bodies().size(); i++) {
            for (int j = i + 1; j < s.bodies().size(); j++) {
                double d = s.bodies().get(i).position().subtract(s.bodies().get(j).position()).norm();
                minimum = Math.min(minimum, d);
            }
        }
        return minimum;
    }

    private void exportSnapshot() {
        try {
            double satelliteMass = spinnerValue(satelliteMassField);
            boolean residualPreset =
                    Math.abs(satelliteMass - GravityLab51Scenario.RESIDUAL_PER_SATELLITE) < 1e-10;
            String massDescription = residualPreset
                    ? "Satellite mass is one sixth of the CODATA ratio residual; this is fitted by construction."
                    : "Satellite mass is a user-selected exploratory parameter, not mass-balanced to the proton ratio.";
            String provenance = "MODEL only. 51 module coordinates are a geometric overlay; "
                    + "their mass is represented dynamically by one central 1836 m_e monopole. "
                    + "Six satellites are dynamic point masses in three orthogonal orbital planes. "
                    + massDescription
                    + " Orbit radius, speed multiplier and module edge are user-adjustable. "
                    + "G=1 in arbitrary model units; no SI calibration or empirical validation.";
            String json = GravitySnapshotJson.export(
                    "gravity-51-core-six-satellite-custom-parameters",
                    provenance, frames);
            Files.write(Paths.get("gravity-51-core-six-satellite-run.json"),
                    json.getBytes(StandardCharsets.UTF_8));
            failure = null;
            detail.setText("Snapshot gespeichert: gravity-51-core-six-satellite-run.json");
        } catch (IOException | RuntimeException ex) {
            detail.setText("Export fehlgeschlagen: " + ex.getMessage());
        }
    }

    private final class GravityCanvas extends JPanel {
        private static final long serialVersionUID = 1L;
        private double zoom = 105.0;
        private double panU;
        private double panV;
        private int dragX;
        private int dragY;
        private boolean dragging;

        GravityCanvas() {
            setBackground(BG);
            setFocusable(true);
            MouseAdapter mouse = new MouseAdapter() {
                @Override public void mousePressed(MouseEvent e) {
                    dragging = true; dragX = e.getX(); dragY = e.getY();
                }
                @Override public void mouseReleased(MouseEvent e) { dragging = false; }
                @Override public void mouseDragged(MouseEvent e) {
                    if (!dragging) return;
                    panU -= (e.getX() - dragX) / zoom;
                    panV += (e.getY() - dragY) / zoom;
                    dragX = e.getX(); dragY = e.getY();
                    repaint();
                }
                @Override public void mouseWheelMoved(MouseWheelEvent e) {
                    double before = zoom;
                    zoom = Math.max(12.0, Math.min(1200.0,
                            zoom * Math.pow(1.15, -e.getPreciseWheelRotation())));
                    if (before != zoom) repaint();
                }
            };
            addMouseListener(mouse);
            addMouseMotionListener(mouse);
            addMouseWheelListener(mouse);
        }

        @Override protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            String view = (String) projection.getSelectedItem();
            drawGrid(g);
            drawAxis(g, view);
            drawOrbit(g, "XY", XY);
            drawOrbit(g, "YZ", YZ);
            drawOrbit(g, "ZX", ZX);
            drawCore(g, view);
            drawSatellites(g, view);
            drawLegend(g, view);
            g.dispose();
        }

        private void drawGrid(Graphics2D g) {
            g.setColor(new Color(28, 38, 55));
            for (int k = -10; k <= 10; k++) {
                int a = sx(k), b = sy(k);
                g.drawLine(a, 0, a, getHeight());
                g.drawLine(0, b, getWidth(), b);
            }
            g.setColor(new Color(90, 110, 140));
            g.drawLine(0, sy(0), getWidth(), sy(0));
            g.drawLine(sx(0), 0, sx(0), getHeight());
        }

        private void drawAxis(Graphics2D g, String view) {
            g.setStroke(new BasicStroke(1.8f));
            g.setColor(new Color(255, 100, 100));
            drawVector(g, 3.35, 0, 0, "X");
            g.setColor(new Color(100, 230, 150));
            drawVector(g, 0, 3.35, 0, "Y");
            g.setColor(new Color(100, 165, 255));
            drawVector(g, 0, 0, 3.35, "Z");
            g.setStroke(new BasicStroke(1f));
            g.setColor(new Color(130, 145, 170));
            g.drawString("Projektion " + view + " · Mausrad: Zoom · Ziehen: Pan", 18, 22);
        }

        private void drawVector(Graphics2D g, double x, double y, double z, String label) {
            java.awt.geom.Point2D.Double p = project(x, y, z);
            g.drawLine(sx(0), sy(0), (int) p.x, (int) p.y);
            g.drawString(label, (int) p.x + 5, (int) p.y - 5);
        }

        private void drawOrbit(Graphics2D g, String plane, Color color) {
            g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 95));
            g.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                    1f, new float[] {6f, 5f}, 0f));
            java.awt.geom.Path2D path = new java.awt.geom.Path2D.Double();
            for (int i = 0; i <= 240; i++) {
                double angle = 2.0 * Math.PI * i / 240.0;
                double c = spinnerValue(orbitRadiusField) * Math.cos(angle);
                double s = spinnerValue(orbitRadiusField) * Math.sin(angle);
                double x, y, z;
                if ("XY".equals(plane)) { x = c; y = s; z = 0; }
                else if ("YZ".equals(plane)) { x = 0; y = c; z = s; }
                else { x = s; y = 0; z = c; }
                java.awt.geom.Point2D.Double p = project(x, y, z);
                if (i == 0) path.moveTo(p.x, p.y); else path.lineTo(p.x, p.y);
            }
            g.draw(path);
            g.setStroke(new BasicStroke(1f));
        }

        private void drawCore(Graphics2D g, String view) {
            MassPoint core = state.bodies().get(0);
            java.awt.geom.Point2D.Double centre = project(core.position().x(), core.position().y(), core.position().z());
            double eqRadius = GravityLab51Scenario.equalVolumeSphereRadius(
                    spinnerValue(moduleEdgeField)) * zoom;
            g.setColor(new Color(95, 155, 220, 40));
            g.fillOval((int) (centre.x - eqRadius), (int) (centre.y - eqRadius),
                    (int) (2 * eqRadius), (int) (2 * eqRadius));
            g.setColor(new Color(120, 185, 245, 180));
            g.setStroke(new BasicStroke(1.3f));
            g.drawOval((int) (centre.x - eqRadius), (int) (centre.y - eqRadius),
                    (int) (2 * eqRadius), (int) (2 * eqRadius));

            for (Vec3 offset : GravityLab51Scenario.moduleOffsets(spinnerValue(moduleEdgeField))) {
                java.awt.geom.Point2D.Double p = project(
                        core.position().x() + offset.x(),
                        core.position().y() + offset.y(),
                        core.position().z() + offset.z());
                g.setColor(new Color(185, 205, 230, 190));
                g.fillOval((int) p.x - 3, (int) p.y - 3, 6, 6);
            }
            g.setColor(Color.WHITE);
            g.fillOval((int) centre.x - 5, (int) centre.y - 5, 10, 10);
            g.setColor(new Color(225, 235, 250));
            g.drawString("51 Module · M=1836 m_e (Monopol)", (int) centre.x + 12, (int) centre.y - 12);
        }

        private void drawSatellites(Graphics2D g, String view) {
            for (int i = 1; i < state.bodies().size(); i++) {
                MassPoint body = state.bodies().get(i);
                Color color = i <= 2 ? XY : i <= 4 ? YZ : ZX;
                java.awt.geom.Point2D.Double p = project(
                        body.position().x(), body.position().y(), body.position().z());
                g.setColor(color);
                g.fillOval((int) p.x - 7, (int) p.y - 7, 14, 14);
                g.setColor(Color.WHITE);
                g.drawOval((int) p.x - 7, (int) p.y - 7, 14, 14);
                g.drawString(body.id().replace("sat-", ""), (int) p.x + 10, (int) p.y - 8);
            }
        }

        private void drawLegend(Graphics2D g, String view) {
            g.setColor(new Color(225, 232, 244));
            g.drawString("Orbitalebenen: XY (blau) · YZ (grün) · ZX (orange)", 18, getHeight() - 42);
            g.drawString("51 Modulmarker = Geometrie-Overlay; Gravitation wirkt mit 1836 m_e als Punktmassen-Monopol.",
                    18, getHeight() - 23);
        }

        private java.awt.geom.Point2D.Double project(double x, double y, double z) {
            String view = (String) projection.getSelectedItem();
            double u, v;
            if ("XZ".equals(view)) { u = x; v = z; }
            else if ("YZ".equals(view)) { u = y; v = z; }
            else { u = x; v = y; }
            return new java.awt.geom.Point2D.Double(
                    getWidth() / 2.0 + (u - panU) * zoom,
                    getHeight() / 2.0 - (v - panV) * zoom);
        }

        private int sx(double value) {
            return (int) Math.round(getWidth() / 2.0 + (value - panU) * zoom);
        }

        private int sy(double value) {
            return (int) Math.round(getHeight() / 2.0 - (value - panV) * zoom);
        }
    }

    public static void main(String[] args) {
        Locale.setDefault(Locale.ROOT);
        open();
    }
}
