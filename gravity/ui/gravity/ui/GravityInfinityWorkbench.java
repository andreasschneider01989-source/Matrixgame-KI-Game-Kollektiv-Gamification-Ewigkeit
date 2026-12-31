package de.matrixgame.gravity.ui;

import de.matrixgame.gravity.GravityConfig;
import de.matrixgame.gravity.GravityEngine;
import de.matrixgame.gravity.GravityState;
import de.matrixgame.gravity.MassPoint;
import de.matrixgame.gravity.Vec3;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.LockSupport;
import java.util.function.UnaryOperator;

/**
 * Infinity Zoom workbench for the existing Matrixgame GravityEngine.
 *
 * The model/integrator is not reimplemented here. This class is a UI,
 * command-queue, snapshot and measurement layer around GravityEngine.step().
 * Coordinates and time are local MODEL units unless a scenario explicitly
 * declares physical SI units. Rendering never writes into a physics state.
 *
 * Java 11 compatible; no external UI dependency is required.
 */
public final class GravityInfinityWorkbench {
    private GravityInfinityWorkbench() { }

    public static void main(String[] args) {
        if (args.length > 0 && "--self-test".equals(args[0])) {
            runSelfTests();
            return;
        }
        SwingUtilities.invokeLater(() -> new WorkbenchFrame().setVisible(true));
    }

    private static void runSelfTests() {
        int passed = 0;
        GravityState initial = defaultBinary();
        GravityConfig config = new GravityConfig(1.0, 0.0);
        Vec3[] acceleration = GravityEngine.accelerations(initial.bodies(), config);
        checkClose(acceleration[0].x(), 0.25, 1.0e-14, "left-body acceleration");
        checkClose(acceleration[1].x(), -0.25, 1.0e-14, "right-body acceleration");
        checkClose(acceleration[0].y() + acceleration[1].y(), 0.0, 1.0e-14, "pair-force symmetry");
        passed++;

        GravityState orbit = initial;
        double initialEnergy = twoBodyEnergy(orbit, config);
        for (int i = 0; i < 12566; i++) orbit = GravityEngine.step(orbit, config, 1.0e-3);
        double separation = orbit.bodies().get(1).position().subtract(orbit.bodies().get(0).position()).norm();
        checkClose(separation, 2.0, 2.0e-5, "circular-binary separation after one orbit");
        checkClose(twoBodyEnergy(orbit, config), initialEnergy, 2.0e-8, "velocity-Verlet energy drift");
        passed++;

        GravityConfig closeConfig = new GravityConfig(1.0, 0.0);
        List<MassPoint> closeBodies = new ArrayList<MassPoint>();
        double closeSpeed = Math.sqrt(5.0);
        closeBodies.add(new MassPoint("A", 1.0, new Vec3(-0.05, 0, 0), new Vec3(0, -closeSpeed, 0)));
        closeBodies.add(new MassPoint("B", 1.0, new Vec3( 0.05, 0, 0), new Vec3(0,  closeSpeed, 0)));
        GravityState close = GravityEngine.step(new GravityState(0.0, closeBodies), closeConfig, 1.0e-5);
        if (!Double.isFinite(close.bodies().get(0).velocity().norm())) throw new AssertionError("close circular preset must remain finite");
        GravityConfig nearConfig = new GravityConfig(1.0, 1.0e-5);
        List<MassPoint> nearBodies = new ArrayList<MassPoint>();
        nearBodies.add(new MassPoint("A", 1.0, new Vec3(-0.005, 0, 0), Vec3.ZERO));
        nearBodies.add(new MassPoint("B", 1.0, new Vec3( 0.005, 0, 0), Vec3.ZERO));
        GravityState near = GravityEngine.step(new GravityState(0.0, nearBodies), nearConfig, 1.0e-9);
        if (!Double.isFinite(near.bodies().get(0).velocity().x())) throw new AssertionError("softened close-approach preset must remain finite");
        passed++;

        // The close-approach preset must resolve the softened core well enough
        // to retain energy while the two point masses pass through one another.
        GravityState encounter = new GravityState(0.0, nearBodies);
        double encounterEnergy = softenedTwoBodyEnergy(encounter, nearConfig);
        boolean passedThrough = false;
        for (int i = 0; i < 800000; i++) {
            encounter = GravityEngine.step(encounter, nearConfig, 1.0e-9);
            if (encounter.bodies().get(0).position().x() >= encounter.bodies().get(1).position().x()) passedThrough = true;
        }
        double relativeEnergyDrift = Math.abs(softenedTwoBodyEnergy(encounter, nearConfig) - encounterEnergy)
                / Math.abs(encounterEnergy);
        if (!passedThrough) throw new AssertionError("close-approach preset should pass through the softened centre");
        if (relativeEnergyDrift > 1.0e-8) throw new AssertionError("close-approach energy drift too large: " + relativeEnergyDrift);
        passed++;

        boolean noProgressRejected = false;
        try {
            GravityEngine.step(new GravityState(1.0e16, initial.bodies()), config, 1.0e-3);
        } catch (IllegalArgumentException expected) { noProgressRejected = true; }
        if (!noProgressRejected) throw new AssertionError("non-advancing double clock step must be rejected");
        if (Math.ulp(1.0e16) != 2.0) throw new AssertionError("expected binary64 spacing of 2 at 1e16");
        passed++;

        Axis axis = Axis.X;
        for (int i = 0; i < Axis.values().length; i++) axis = axis.next();
        if (axis != Axis.X) throw new AssertionError("axis cycle must wrap without changing model data");
        double roundTrip = Double.parseDouble(fmt(0.12345678901234566));
        if (Double.doubleToLongBits(roundTrip) != Double.doubleToLongBits(0.12345678901234566))
            throw new AssertionError("17-digit inspector formatting must round-trip");
        passed++;

        System.out.println("Gravity Infinity Workbench self-tests: " + passed + "/6 passed.");
    }

    private static void checkClose(double actual, double expected, double tolerance, String label) {
        if (!Double.isFinite(actual) || Math.abs(actual - expected) > tolerance)
            throw new AssertionError(label + ": expected " + expected + " +/- " + tolerance + ", got " + actual);
    }

    private static double twoBodyEnergy(GravityState state, GravityConfig config) {
        MassPoint a = state.bodies().get(0), b = state.bodies().get(1);
        double kinetic = 0.5 * a.mass() * a.velocity().normSquared()
                + 0.5 * b.mass() * b.velocity().normSquared();
        double r = a.position().subtract(b.position()).norm();
        return kinetic - config.gravitationalConstant() * a.mass() * b.mass() / r;
    }

    private static double softenedTwoBodyEnergy(GravityState state, GravityConfig config) {
        MassPoint a = state.bodies().get(0), b = state.bodies().get(1);
        double kinetic = 0.5 * a.mass() * a.velocity().normSquared()
                + 0.5 * b.mass() * b.velocity().normSquared();
        double r = a.position().subtract(b.position()).norm();
        double effectiveRadius = Math.sqrt(r * r + config.softeningLength() * config.softeningLength());
        return kinetic - config.gravitationalConstant() * a.mass() * b.mass() / effectiveRadius;
    }

    private enum Axis {
        X("x", "position x"), Y("y", "position y"), Z("z", "position z"),
        VX("vx", "velocity x"), VY("vy", "velocity y"), VZ("vz", "velocity z"),
        MASS("mass", "mass"), SPEED("speed", "speed"), ACCEL("|a|", "acceleration magnitude"),
        TIME("time", "simulation time");

        final String shortName;
        final String label;
        Axis(String shortName, String label) { this.shortName = shortName; this.label = label; }
        Axis next() { return values()[(ordinal() + 1) % values().length]; }
    }

    private static final class HistorySample {
        final double time, x, y, z, vx, vy, vz, mass, speed, accel;
        HistorySample(double time, MassPoint body, Vec3 acceleration) {
            this.time = time;
            this.x = body.position().x(); this.y = body.position().y(); this.z = body.position().z();
            this.vx = body.velocity().x(); this.vy = body.velocity().y(); this.vz = body.velocity().z();
            this.mass = body.mass(); this.speed = body.velocity().norm();
            this.accel = acceleration.norm();
        }
        double value(Axis axis) {
            switch (axis) {
                case X: return x; case Y: return y; case Z: return z;
                case VX: return vx; case VY: return vy; case VZ: return vz;
                case MASS: return mass; case SPEED: return speed; case ACCEL: return accel;
                case TIME: return time; default: return Double.NaN;
            }
        }
    }

    private static final class FrameData {
        final GravityState state;
        final Vec3[] accelerations;
        final String selectedId;
        final List<HistorySample> history;
        final long stepsPerSecond;
        final double backlogSeconds;
        final double computeMillis;
        final String error;
        final Vec3 selectedDeltaPosition;
        final Vec3 selectedDeltaVelocity;
        final double gravitationalConstant;
        final double softeningLength;
        final double timeScale;
        final double dt;
        final boolean realTimeMode;

        FrameData(GravityState state, Vec3[] accelerations, String selectedId,
                  List<HistorySample> history, long stepsPerSecond,
                  double backlogSeconds, double computeMillis, String error,
                  Vec3 selectedDeltaPosition, Vec3 selectedDeltaVelocity,
                  double gravitationalConstant, double softeningLength,
                  double timeScale, double dt, boolean realTimeMode) {
            this.state = state; this.accelerations = accelerations;
            this.selectedId = selectedId; this.history = history;
            this.stepsPerSecond = stepsPerSecond; this.backlogSeconds = backlogSeconds;
            this.computeMillis = computeMillis; this.error = error;
            this.selectedDeltaPosition = selectedDeltaPosition;
            this.selectedDeltaVelocity = selectedDeltaVelocity;
            this.gravitationalConstant = gravitationalConstant;
            this.softeningLength = softeningLength;
            this.timeScale = timeScale; this.dt = dt; this.realTimeMode = realTimeMode;
        }
    }

    private static GravityState defaultBinary() {
        // Equal masses, G=1 MODEL units, circular barycentric binary:
        // separation=2, each body orbits at radius=1 and speed=0.5.
        List<MassPoint> bodies = new ArrayList<MassPoint>();
        bodies.add(new MassPoint("A", 1.0, new Vec3(-1.0, 0.0, 0.0), new Vec3(0.0, -0.5, 0.0)));
        bodies.add(new MassPoint("B", 1.0, new Vec3( 1.0, 0.0, 0.0), new Vec3(0.0,  0.5, 0.0)));
        return new GravityState(0.0, bodies);
    }

    private static final class SimulationWorker implements Runnable {
        private final AtomicReference<FrameData> published = new AtomicReference<FrameData>();
        private final ConcurrentLinkedQueue<UnaryOperator<GravityState>> commands = new ConcurrentLinkedQueue<UnaryOperator<GravityState>>();
        private final AtomicInteger manualSteps = new AtomicInteger();
        private final Deque<HistorySample> history = new ArrayDeque<HistorySample>();
        private volatile boolean running = true;
        private volatile boolean playing;
        private volatile boolean realTimeMode = true;
        private volatile double dt = 1.0e-3;
        private volatile double timeScale = 1.0;
        private volatile int maxStepsPerPulse = 512;
        private volatile GravityConfig config = new GravityConfig(1.0, 0.0);
        private volatile String selectedId = "A";
        private volatile String lastError = "";
        private volatile long stepsPerSecond;
        private volatile double backlogSeconds;
        private volatile double computeMillis;
        private String historyOwner = "";
        private Thread thread;

        void start() {
            thread = new Thread(this, "matrixgame-gravity-worker");
            thread.setDaemon(true);
            thread.setPriority(Thread.NORM_PRIORITY);
            thread.start();
        }
        void stop() { running = false; if (thread != null) thread.interrupt(); }
        FrameData frame() { return published.get(); }
        void submit(UnaryOperator<GravityState> command) { commands.add(command); }
        void setPlaying(boolean value) { playing = value; }
        boolean isPlaying() { return playing; }
        void setDt(double value) { if (Double.isFinite(value) && value > 0.0) dt = value; }
        void setTimeScale(double value) { if (Double.isFinite(value) && value > 0.0) timeScale = value; }
        void setMaxStepsPerPulse(int value) { maxStepsPerPulse = Math.max(1, Math.min(100000, value)); }
        void setRealTimeMode(boolean value) { realTimeMode = value; }
        void setConfig(GravityConfig value) { if (value != null) config = value; }
        void setSelectedId(String id) { if (id != null) selectedId = id; }
        void addManualSteps(int count) { manualSteps.addAndGet(Math.max(1, count)); }

        @Override public void run() {
            GravityState state = defaultBinary();
            Vec3[] accelerations = safeAccelerations(state);
            Vec3 lastDeltaPosition = Vec3.ZERO;
            Vec3 lastDeltaVelocity = Vec3.ZERO;
            publish(state, accelerations, 0.0, "", lastDeltaPosition, lastDeltaVelocity);
            long lastNanos = System.nanoTime();
            long statStart = lastNanos;
            long stepsInWindow = 0L;
            long lastHistoryNanos = lastNanos;
            long lastPublishNanos = lastNanos;
            String observedSelectedId = selectedId;
            double accumulator = 0.0;

            while (running) {
                long loopStart = System.nanoTime();
                UnaryOperator<GravityState> command;
                boolean stateChanged = false;
                while ((command = commands.poll()) != null) {
                    try {
                        GravityState beforeCommand = state;
                        state = command.apply(state);
                        if (state.time() < beforeCommand.time()) history.clear();
                        stateChanged = true;
                        lastError = "";
                    } catch (RuntimeException ex) {
                        lastError = "Editor command: " + safeMessage(ex);
                    }
                }

                if (!selectedId.equals(observedSelectedId)) {
                    observedSelectedId = selectedId;
                    history.clear(); historyOwner = observedSelectedId;
                    lastDeltaPosition = Vec3.ZERO; lastDeltaVelocity = Vec3.ZERO;
                    stateChanged = true;
                }
                long now = System.nanoTime();
                double elapsed = Math.max(0.0, Math.min(0.25, (now - lastNanos) * 1.0e-9));
                lastNanos = now;
                if (playing && realTimeMode) accumulator += elapsed * timeScale;

                long batchStart = System.nanoTime();
                int completed = 0;
                int cap = maxStepsPerPulse;
                int requestedManual = manualSteps.getAndSet(0);
                int manualRemaining = requestedManual;
                try {
                    while (completed < cap) {
                        boolean doManual = manualRemaining > 0;
                        boolean doTimed = playing && (realTimeMode ? accumulator >= dt : true);
                        if (!doManual && !doTimed) break;
                        MassPoint beforeSelected = find(state, selectedId);
                        GravityState nextState = GravityEngine.step(state, config, dt);
                        MassPoint afterSelected = find(nextState, selectedId);
                        if (beforeSelected != null && afterSelected != null
                                && beforeSelected.id().equals(afterSelected.id())) {
                            lastDeltaPosition = afterSelected.position().subtract(beforeSelected.position());
                            lastDeltaVelocity = afterSelected.velocity().subtract(beforeSelected.velocity());
                        }
                        state = nextState;
                        if (doManual) manualRemaining--;
                        else if (realTimeMode) accumulator -= dt;
                        completed++;
                        stepsInWindow++;
                    }
                    if (manualRemaining > 0) manualSteps.addAndGet(manualRemaining);
                    backlogSeconds = realTimeMode ? Math.max(0.0, accumulator) : 0.0;
                    boolean manualRequested = requestedManual > 0;
                    boolean publishDue = stateChanged || manualRequested || now - lastPublishNanos >= 16_000_000L;
                    if (publishDue && (completed > 0 || stateChanged)) {
                        accelerations = safeAccelerations(state);
                        if (now - lastHistoryNanos >= 16_000_000L) {
                            appendHistory(state, accelerations);
                            lastHistoryNanos = now;
                        }
                        computeMillis = (System.nanoTime() - batchStart) * 1.0e-6;
                        publish(state, accelerations, computeMillis, lastError, lastDeltaPosition, lastDeltaVelocity);
                        lastPublishNanos = System.nanoTime();
                    }
                } catch (RuntimeException ex) {
                    playing = false;
                    lastError = "Simulation paused: " + safeMessage(ex);
                    publish(state, accelerations, (System.nanoTime() - batchStart) * 1.0e-6, lastError, lastDeltaPosition, lastDeltaVelocity);
                }

                long statNow = System.nanoTime();
                if (statNow - statStart >= 1_000_000_000L) {
                    stepsPerSecond = stepsInWindow;
                    stepsInWindow = 0L;
                    statStart = statNow;
                }
                if (!playing && commands.isEmpty() && manualSteps.get() == 0) {
                    LockSupport.parkNanos(500_000L);
                } else {
                    LockSupport.parkNanos(100_000L);
                }
                if (Thread.interrupted() && !running) break;
            }
        }

        private Vec3[] safeAccelerations(GravityState state) {
            try { return GravityEngine.accelerations(state.bodies(), config); }
            catch (RuntimeException ex) { lastError = "Force calculation: " + safeMessage(ex); return new Vec3[state.bodies().size()]; }
        }

        private void appendHistory(GravityState state, Vec3[] acceleration) {
            if (!selectedId.equals(historyOwner)) {
                history.clear();
                historyOwner = selectedId;
            }
            MassPoint selected = find(state, selectedId);
            if (selected == null) return;
            Vec3 a = accelerationFor(state, acceleration, selectedId);
            history.addLast(new HistorySample(state.time(), selected, a));
            while (history.size() > 6000) history.removeFirst();
        }

        private void publish(GravityState state, Vec3[] acceleration, double millis, String error,
                             Vec3 deltaPosition, Vec3 deltaVelocity) {
            List<HistorySample> copy = new ArrayList<HistorySample>(history);
            GravityConfig c = config;
            published.set(new FrameData(state, acceleration, selectedId,
                    Collections.unmodifiableList(copy), stepsPerSecond,
                    backlogSeconds, millis, error, deltaPosition, deltaVelocity,
                    c.gravitationalConstant(), c.softeningLength(), timeScale, dt, realTimeMode));
        }
    }

    private static MassPoint find(GravityState state, String id) {
        for (MassPoint body : state.bodies()) if (body.id().equals(id)) return body;
        return state.bodies().isEmpty() ? null : state.bodies().get(0);
    }

    private static int indexOf(GravityState state, String id) {
        for (int i = 0; i < state.bodies().size(); i++) if (state.bodies().get(i).id().equals(id)) return i;
        return -1;
    }

    private static Vec3 accelerationFor(GravityState state, Vec3[] values, String id) {
        int index = indexOf(state, id);
        if (index >= 0 && index < values.length && values[index] != null) return values[index];
        return Vec3.ZERO;
    }

    private static String safeMessage(Throwable ex) {
        String message = ex.getMessage();
        return message == null ? ex.getClass().getSimpleName() : message;
    }

    /** Per-body live numeric panel. A changed value cell is briefly highlighted. */
    @SuppressWarnings("serial")
    private static final class BodyReadout {
        private static final String[] KEYS = {"m", "x", "y", "z", "vx", "vy", "vz"};
        private static final long HIGHLIGHT_NANOS = 300_000_000L;
        private static final Color NORMAL_CELL = new Color(245, 247, 250);
        private static final Color CHANGED_CELL = new Color(255, 232, 170);
        final JPanel panel = new JPanel(new BorderLayout(4, 3));
        private final JLabel title;
        private final JLabel[] values = new JLabel[KEYS.length];
        private final String[] previous = new String[KEYS.length];
        private final long[] highlightUntil = new long[KEYS.length];

        BodyReadout(String id) {
            title = new JLabel("Massekugel " + id);
            title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
            title.setBorder(BorderFactory.createEmptyBorder(0, 2, 1, 2));
            panel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(175, 185, 198)),
                    BorderFactory.createEmptyBorder(4, 5, 4, 5)));
            panel.setBackground(new Color(250, 251, 253));
            panel.add(title, BorderLayout.NORTH);

            JPanel grid = new JPanel(new java.awt.GridLayout(KEYS.length, 2, 8, 1));
            grid.setOpaque(false);
            for (int i = 0; i < KEYS.length; i++) {
                JLabel key = new JLabel(KEYS[i]);
                key.setFont(new Font(Font.MONOSPACED, Font.BOLD, 11));
                JLabel value = new JLabel("—");
                value.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
                value.setHorizontalAlignment(SwingConstants.RIGHT);
                value.setOpaque(true);
                value.setBackground(NORMAL_CELL);
                values[i] = value;
                grid.add(key);
                grid.add(value);
            }
            panel.add(grid, BorderLayout.CENTER);
            panel.setAlignmentX(javax.swing.JComponent.LEFT_ALIGNMENT);
            panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 174));
        }

        void update(MassPoint body, boolean selected, long now) {
            title.setText((selected ? "▶ " : "") + "Massekugel " + body.id());
            panel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(selected ? new Color(45, 115, 185) : new Color(175, 185, 198), selected ? 2 : 1),
                    BorderFactory.createEmptyBorder(4, 5, 4, 5)));
            double[] data = {
                    body.mass(), body.position().x(), body.position().y(), body.position().z(),
                    body.velocity().x(), body.velocity().y(), body.velocity().z()
            };
            for (int i = 0; i < data.length; i++) {
                String text = fmt(data[i]);
                if (previous[i] != null && !previous[i].equals(text)) {
                    highlightUntil[i] = now + HIGHLIGHT_NANOS;
                }
                if (!text.equals(previous[i])) {
                    values[i].setText(text);
                    previous[i] = text;
                }
                values[i].setBackground(now < highlightUntil[i] ? CHANGED_CELL : NORMAL_CELL);
            }
        }
    }

    @SuppressWarnings("serial")
    private static final class WorkbenchFrame extends JFrame {
        private final SimulationWorker worker = new SimulationWorker();
        private final SimulationPanel canvas = new SimulationPanel(worker);
        private final JTextField dtField = new JTextField("1.0e-3", 8);
        private final JTextField speedField = new JTextField("1.0", 6);
        private final JTextField gField = new JTextField("1.0", 6);
        private final JTextField softeningField = new JTextField("0.0", 6);
        private final JSpinner batchSpinner = new JSpinner(new SpinnerNumberModel(512, 1, 100000, 1));
        private final JCheckBox realTimeBox = new JCheckBox("Echtzeitmodus", true);
        private final JList<String> bodyList = new JList<String>();
        private final JTextField massField = new JTextField(12);
        private final JTextField xField = new JTextField(12), yField = new JTextField(12), zField = new JTextField(12);
        private final JTextField vxField = new JTextField(12), vyField = new JTextField(12), vzField = new JTextField(12);
        private final JTextArea metrics = new JTextArea(14, 34);
        private final JLabel status = new JLabel("MODEL units | G=1 | Java2D renderer");
        private final JPanel liveCards = new JPanel();
        private final Map<String, BodyReadout> liveReadouts = new LinkedHashMap<String, BodyReadout>();
        private String selectedId = "A";
        private String lastListSignature = "";
        private String lastMetricsText = "";
        private long newBodyNumber = 1L;

        WorkbenchFrame() {
            super("Matrixgame — Gravity Infinity Zoom Workbench");
            setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            setMinimumSize(new Dimension(1280, 760));
            setLayout(new BorderLayout(6, 6));
            add(buildToolbar(), BorderLayout.NORTH);
            add(canvas, BorderLayout.CENTER);
            add(buildInspector(), BorderLayout.EAST);
            add(status, BorderLayout.SOUTH);
            worker.start();
            Timer renderTimer = new Timer(16, e -> {
                FrameData frame = worker.frame();
                if (frame != null) canvas.setFrame(frame);
            });
            renderTimer.setCoalesce(true);
            renderTimer.start();
            // The readout follows the render cadence rather than the old 120 ms UI timer.
            Timer uiTimer = new Timer(16, e -> refreshUi());
            uiTimer.setCoalesce(true);
            uiTimer.start();
            addWindowListener(new java.awt.event.WindowAdapter() {
                @Override public void windowClosed(java.awt.event.WindowEvent e) { renderTimer.stop(); uiTimer.stop(); worker.stop(); }
            });
            refreshUi();
            pack();
            setLocationRelativeTo(null);
            installKeys();
        }

        private JPanel buildToolbar() {
            JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 4));
            bar.setBorder(BorderFactory.createEmptyBorder(3, 3, 3, 3));
            JButton play = new JButton("Play / Pause");
            play.addActionListener(e -> worker.setPlaying(!worker.isPlaying()));
            JButton step1 = new JButton("Step +1"); step1.addActionListener(e -> worker.addManualSteps(1));
            JButton step10 = new JButton("+10"); step10.addActionListener(e -> worker.addManualSteps(10));
            JButton step100 = new JButton("+100"); step100.addActionListener(e -> worker.addManualSteps(100));
            JButton reset = new JButton("Binary r=2"); reset.addActionListener(e -> resetScenario());
            JButton close = new JButton("Close r=0.1"); close.addActionListener(e -> resetCloseOrbit());
            JButton near = new JButton("Near r=0.01"); near.addActionListener(e -> resetNearApproach());
            JButton slower = new JButton("Time /10"); slower.addActionListener(e -> scaleTime(0.1));
            JButton faster = new JButton("Time x10"); faster.addActionListener(e -> scaleTime(10.0));
            JButton dtDown = new JButton("dt /10"); dtDown.addActionListener(e -> scaleDt(0.1));
            JButton dtUp = new JButton("dt x10"); dtUp.addActionListener(e -> scaleDt(10.0));
            JButton fit = new JButton("Fit view"); fit.addActionListener(e -> canvas.fitView());
            JButton xy = new JButton("XY"); xy.addActionListener(e -> canvas.setXY());
            JButton apply = new JButton("Apply clock / physics"); apply.addActionListener(e -> applyControls());

            bar.add(play); bar.add(step1); bar.add(step10); bar.add(step100);
            bar.add(reset); bar.add(close); bar.add(near); bar.add(slower); bar.add(faster);
            bar.add(dtDown); bar.add(dtUp); bar.add(fit); bar.add(xy);
            bar.add(new JLabel("dt:")); bar.add(dtField);
            bar.add(new JLabel("time x:")); bar.add(speedField);
            bar.add(new JLabel("steps/batch:")); bar.add(batchSpinner);
            bar.add(realTimeBox);
            bar.add(new JLabel("G:")); bar.add(gField);
            bar.add(new JLabel("epsilon:")); bar.add(softeningField);
            bar.add(apply);
            return bar;
        }

        private JPanel buildInspector() {
            JPanel panel = new JPanel(new BorderLayout(4, 4));
            panel.setPreferredSize(new Dimension(430, 680));
            panel.setBorder(BorderFactory.createTitledBorder("Massekugeln — Live-Werte und Editor"));

            JPanel content = new JPanel();
            content.setLayout(new javax.swing.BoxLayout(content, javax.swing.BoxLayout.Y_AXIS));

            JPanel liveSection = new JPanel(new BorderLayout(3, 3));
            liveSection.setBorder(BorderFactory.createTitledBorder("Live-Daten — alle Massekugeln"));
            JLabel unitNote = new JLabel("<html>m, x, y, z, vx, vy, vz · 17 signifikante Stellen<br>Einheiten derzeit Modelllänge / Modellzeit, nicht SI (m/s).</html>");
            unitNote.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 10));
            liveSection.add(unitNote, BorderLayout.NORTH);
            liveCards.setLayout(new javax.swing.BoxLayout(liveCards, javax.swing.BoxLayout.Y_AXIS));
            liveSection.add(liveCards, BorderLayout.CENTER);
            liveSection.setAlignmentX(LEFT_ALIGNMENT);
            content.add(liveSection);

            JPanel selection = new JPanel(new BorderLayout(3, 3));
            selection.setBorder(BorderFactory.createTitledBorder("Kugel für den Editor auswählen"));
            bodyList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            bodyList.addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting()) {
                    String value = bodyList.getSelectedValue();
                    if (value != null) {
                        selectedId = value;
                        worker.setSelectedId(selectedId);
                        canvas.setSelected(selectedId);
                        populateEditor();
                    }
                }
            });
            JScrollPane bodyListScroll = new JScrollPane(bodyList);
            bodyListScroll.setPreferredSize(new Dimension(390, 58));
            selection.add(bodyListScroll, BorderLayout.CENTER);
            selection.setAlignmentX(LEFT_ALIGNMENT);
            content.add(selection);

            JPanel fields = new JPanel(new java.awt.GridLayout(0, 2, 4, 3));
            fields.add(new JLabel("Masse")); fields.add(massField);
            fields.add(new JLabel("x")); fields.add(xField);
            fields.add(new JLabel("y")); fields.add(yField);
            fields.add(new JLabel("z")); fields.add(zField);
            fields.add(new JLabel("vx")); fields.add(vxField);
            fields.add(new JLabel("vy")); fields.add(vyField);
            fields.add(new JLabel("vz")); fields.add(vzField);
            JButton applyBody = new JButton("Änderungen übernehmen");
            applyBody.addActionListener(e -> applyBodyEditor());
            JButton addBody = new JButton("Massekugel +"); addBody.addActionListener(e -> addBody());
            JButton removeBody = new JButton("Ausgewählte entfernen"); removeBody.addActionListener(e -> removeBody());
            JPanel edit = new JPanel(new BorderLayout(3, 3));
            edit.setBorder(BorderFactory.createTitledBorder("Ausgewählte Kugel bearbeiten"));
            edit.add(fields, BorderLayout.CENTER);
            JPanel actions = new JPanel(new java.awt.GridLayout(0, 1, 3, 3));
            actions.add(applyBody); actions.add(addBody); actions.add(removeBody);
            edit.add(actions, BorderLayout.SOUTH);
            edit.setAlignmentX(LEFT_ALIGNMENT);
            content.add(edit);

            JPanel lower = new JPanel(new BorderLayout(4, 4));
            lower.setBorder(BorderFactory.createTitledBorder("Detail-Inspektor der ausgewählten Kugel"));
            metrics.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 10));
            metrics.setEditable(false);
            metrics.setLineWrap(false);
            metrics.setWrapStyleWord(false);
            metrics.setBackground(panel.getBackground());
            lower.add(new JScrollPane(metrics), BorderLayout.CENTER);
            lower.setPreferredSize(new Dimension(400, 310));
            lower.setAlignmentX(LEFT_ALIGNMENT);
            content.add(lower);

            JScrollPane all = new JScrollPane(content,
                    JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                    JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
            all.getVerticalScrollBar().setUnitIncrement(18);
            panel.add(all, BorderLayout.CENTER);
            return panel;
        }

        private void refreshLiveReadouts(FrameData frame) {
            List<String> ids = new ArrayList<String>();
            for (MassPoint body : frame.state.bodies()) ids.add(body.id());
            String signature = ids.toString();
            if (!signature.equals(lastListSignature)) {
                lastListSignature = signature;
                liveReadouts.clear();
                liveCards.removeAll();
                for (MassPoint body : frame.state.bodies()) {
                    BodyReadout readout = new BodyReadout(body.id());
                    liveReadouts.put(body.id(), readout);
                    liveCards.add(readout.panel);
                }
                liveCards.revalidate();
                liveCards.repaint();

                bodyList.setListData(ids.toArray(new String[ids.size()]));
                if (!ids.contains(selectedId) && !ids.isEmpty()) {
                    selectedId = ids.get(0);
                    worker.setSelectedId(selectedId);
                    canvas.setSelected(selectedId);
                }
                if (ids.contains(selectedId)) bodyList.setSelectedValue(selectedId, true);
            }

            long now = System.nanoTime();
            for (MassPoint body : frame.state.bodies()) {
                BodyReadout readout = liveReadouts.get(body.id());
                if (readout != null) readout.update(body, body.id().equals(selectedId), now);
            }
        }

        private void applyControls() {
            try {
                double dt = parsePositive(dtField.getText(), "dt");
                double speed = parsePositive(speedField.getText(), "time scale");
                double g = parsePositive(gField.getText(), "G");
                double eps = parseNonNegative(softeningField.getText(), "epsilon");
                worker.setDt(dt); worker.setTimeScale(speed);
                worker.setConfig(new GravityConfig(g, eps));
                worker.setMaxStepsPerPulse(((Number) batchSpinner.getValue()).intValue());
                worker.setRealTimeMode(realTimeBox.isSelected());
                worker.submit(state -> state); // publish changed clock/force controls at the next worker boundary
                status.setText("Controls applied | dt=" + fmt(dt) + " | time scale=" + fmt(speed)
                        + " | G=" + fmt(g) + " | epsilon=" + fmt(eps));
            } catch (RuntimeException ex) {
                status.setText("Eingabefehler: " + safeMessage(ex));
            }
        }

        private void applyBodyEditor() {
            try {
                final String id = selectedId;
                final double mass = parsePositive(massField.getText(), "mass");
                final Vec3 position = new Vec3(parseFinite(xField.getText(), "x"), parseFinite(yField.getText(), "y"), parseFinite(zField.getText(), "z"));
                final Vec3 velocity = new Vec3(parseFinite(vxField.getText(), "vx"), parseFinite(vyField.getText(), "vy"), parseFinite(vzField.getText(), "vz"));
                worker.submit(state -> {
                    List<MassPoint> next = new ArrayList<MassPoint>();
                    for (MassPoint body : state.bodies()) {
                        if (body.id().equals(id)) next.add(new MassPoint(id, mass, position, velocity));
                        else next.add(body);
                    }
                    return state.at(state.time(), next);
                });
                status.setText("Editor command queued for tick boundary: " + id);
            } catch (RuntimeException ex) {
                status.setText("Editor error: " + safeMessage(ex));
            }
        }

        private void addBody() {
            final String id = "P" + (newBodyNumber++);
            worker.submit(state -> {
                List<MassPoint> next = new ArrayList<MassPoint>(state.bodies());
                double x = 0.0, y = 0.0, z = 0.0;
                if (!next.isEmpty()) {
                    MassPoint last = next.get(next.size() - 1);
                    x = last.position().x() + 1.5;
                    y = last.position().y(); z = last.position().z();
                }
                next.add(new MassPoint(id, 1.0, new Vec3(x, y, z), Vec3.ZERO));
                return state.at(state.time(), next);
            });
            selectedId = id; worker.setSelectedId(id); canvas.setSelected(id);
        }

        private void removeBody() {
            final String id = selectedId;
            FrameData current = worker.frame();
            if (current != null) {
                for (MassPoint body : current.state.bodies()) {
                    if (!body.id().equals(id)) { selectedId = body.id(); break; }
                }
                worker.setSelectedId(selectedId);
                canvas.setSelected(selectedId);
            }
            worker.submit(state -> {
                if (state.bodies().size() <= 1) return state;
                List<MassPoint> next = new ArrayList<MassPoint>();
                for (MassPoint body : state.bodies()) if (!body.id().equals(id)) next.add(body);
                return state.at(state.time(), next);
            });
            status.setText("Remove queued: " + id);
        }

        private void resetScenario() {
            worker.setPlaying(false);
            worker.setConfig(new GravityConfig(1.0, 0.0));
            worker.setDt(1.0e-3); worker.setTimeScale(1.0);
            dtField.setText("1.0e-3"); speedField.setText("1.0");
            gField.setText("1.0"); softeningField.setText("0.0");
            worker.submit(state -> defaultBinary());
            selectedId = "A"; worker.setSelectedId("A"); canvas.setSelected("A");
            canvas.setXY();
            status.setText("Binary preset: separation 2, circular, MODEL units, G=1.");
        }

        private void resetCloseOrbit() {
            worker.setPlaying(false);
            final double v = Math.sqrt(5.0); // equal masses, separation 0.1, circular barycentric speeds
            worker.setConfig(new GravityConfig(1.0, 0.0));
            worker.setDt(1.0e-5); worker.setTimeScale(0.02);
            dtField.setText("1.0e-5"); speedField.setText("0.02");
            gField.setText("1.0"); softeningField.setText("0.0");
            worker.submit(state -> {
                List<MassPoint> bodies = new ArrayList<MassPoint>();
                bodies.add(new MassPoint("A", 1.0, new Vec3(-0.05, 0.0, 0.0), new Vec3(0.0, -v, 0.0)));
                bodies.add(new MassPoint("B", 1.0, new Vec3( 0.05, 0.0, 0.0), new Vec3(0.0,  v, 0.0)));
                return new GravityState(0.0, bodies);
            });
            selectedId = "A"; worker.setSelectedId("A"); canvas.setSelected("A"); canvas.setXY();
            status.setText("Close circular binary: r=0.1, dt=1e-5, time scale=0.02, MODEL units.");
        }

        private void resetNearApproach() {
            worker.setPlaying(false);
            worker.setConfig(new GravityConfig(1.0, 1.0e-5));
            worker.setDt(1.0e-9); worker.setTimeScale(1.0e-4);
            dtField.setText("1.0e-9"); speedField.setText("1.0e-4");
            gField.setText("1.0"); softeningField.setText("1.0e-5");
            worker.submit(state -> {
                List<MassPoint> bodies = new ArrayList<MassPoint>();
                bodies.add(new MassPoint("A", 1.0, new Vec3(-0.005, 0.0, 0.0), Vec3.ZERO));
                bodies.add(new MassPoint("B", 1.0, new Vec3( 0.005, 0.0, 0.0), Vec3.ZERO));
                return new GravityState(0.0, bodies);
            });
            selectedId = "A"; worker.setSelectedId("A"); canvas.setSelected("A"); canvas.setXY();
            status.setText("Near-approach preset: softened point-mass model, r=0.01, epsilon=1e-5, dt=1e-9, time scale=1e-4. Use Time /10 to inspect the close passage more slowly.");
        }

        private void scaleDt(double factor) {
            try {
                double current = parsePositive(dtField.getText(), "dt");
                double next = Math.max(1.0e-300, Math.min(1.0e100, current * factor));
                dtField.setText(fmt(next)); worker.setDt(next); worker.submit(state -> state);
                status.setText("Integrator step changed to " + fmt(next) + " model-time units. Check dt / dynamical-time in the inspector.");
            } catch (RuntimeException ex) { status.setText("dt error: " + safeMessage(ex)); }
        }

        private void scaleTime(double factor) {
            try {
                double current = parsePositive(speedField.getText(), "time scale");
                double next = Math.max(1.0e-12, Math.min(1.0e12, current * factor));
                speedField.setText(fmt(next));
                worker.setTimeScale(next);
                worker.submit(state -> state);
                status.setText("Time scale changed to " + fmt(next) + (realTimeBox.isSelected() ? " (real-time accumulator)" : " (FASTEST mode ignores time scale)"));
            } catch (RuntimeException ex) { status.setText("Time scale error: " + safeMessage(ex)); }
        }

        private void refreshUi() {
            FrameData frame = worker.frame();
            if (frame == null) return;
            refreshLiveReadouts(frame);
            String metricsText = buildMetrics(frame);
            if (!metricsText.equals(lastMetricsText)) {
                lastMetricsText = metricsText;
                metrics.setText(metricsText);
            }
            if (frame.error != null && !frame.error.isEmpty()) status.setText(frame.error);
            else status.setText((worker.isPlaying() ? "RUNNING" : "PAUSED")
                    + " | steps/s=" + frame.stepsPerSecond
                    + " | compute/batch=" + fmt(frame.computeMillis) + " ms"
                    + " | backlog=" + fmt(frame.backlogSeconds) + " model-s"
                    + " | time x=" + fmt(frame.timeScale) + " | dt=" + fmt(frame.dt)
                    + " | " + (frame.realTimeMode ? "REALTIME" : "FASTEST")
                    + " | " + frame.state.bodies().size() + " bodies");
        }

        private String buildMetrics(FrameData frame) {
            MassPoint selected = find(frame.state, selectedId);
            if (selected == null) return "No selected body";
            Vec3 a = accelerationFor(frame.state, frame.accelerations, selected.id());
            MassPoint other = null;
            double nearest = Double.POSITIVE_INFINITY;
            for (MassPoint body : frame.state.bodies()) {
                if (body.id().equals(selected.id())) continue;
                double distance = body.position().subtract(selected.position()).norm();
                if (distance < nearest) { nearest = distance; other = body; }
            }
            StringBuilder sb = new StringBuilder();
            sb.append("t = ").append(fmt(frame.state.time())).append("\n");
            sb.append("id = ").append(selected.id()).append("\n");
            sb.append("m = ").append(fmt(selected.mass())).append("\n");
            sb.append("pos = ").append(vec(selected.position())).append("\n");
            sb.append("vel = ").append(vec(selected.velocity())).append("\n");
            sb.append("|v| = ").append(fmt(selected.velocity().norm())).append("\n");
            sb.append("a = ").append(vec(a)).append("\n");
            sb.append("|a| = ").append(fmt(a.norm())).append("\n");
            sb.append("dr/last step = ").append(vec(frame.selectedDeltaPosition)).append("\n");
            sb.append("dv/last step = ").append(vec(frame.selectedDeltaVelocity)).append("\n");
            if (other != null) {
                sb.append("nearest = ").append(other.id()).append("\n");
                sb.append("r = ").append(fmt(nearest)).append("\n");
                sb.append("dr = ").append(vec(other.position().subtract(selected.position()))).append("\n");
                sb.append("dv = ").append(vec(other.velocity().subtract(selected.velocity()))).append("\n");
                double r2 = nearest * nearest + frame.softeningLength * frame.softeningLength;
                if (r2 > 0.0) {
                    double pairForce = frame.gravitationalConstant * selected.mass() * other.mass()
                            * nearest / (r2 * Math.sqrt(r2));
                    double pairPotential = -frame.gravitationalConstant * selected.mass() * other.mass() / Math.sqrt(r2);
                    double dynamicalTime = Math.sqrt(Math.pow(Math.sqrt(r2), 3.0)
                            / (frame.gravitationalConstant * (selected.mass() + other.mass())));
                    sb.append("|F_pair| = ").append(fmt(pairForce)).append("\n");
                    sb.append("U_pair = ").append(fmt(pairPotential)).append("\n");
                    sb.append("tau_pair* = ").append(fmt(dynamicalTime)).append("\n");
                    sb.append("dt/tau* = ").append(fmt(frame.dt / dynamicalTime)).append("\n");
                    sb.append("*heuristic, not error bound\n");
                } else {
                    sb.append("pair force = singular\n");
                }
            }
            double magnitude = Math.max(Math.abs(selected.position().x()), Math.max(Math.abs(selected.position().y()), Math.abs(selected.position().z())));
            sb.append("ulp(pos) = ").append(fmt(Math.ulp(magnitude))).append("\n");
            double timeUlp = Math.ulp(frame.state.time());
            sb.append("ulp(time) = ").append(fmt(timeUlp)).append("\n");
            if (frame.state.time() != 0.0 && timeUlp > 0.0) {
                sb.append("dt / ulp(t) = ").append(fmt(frame.dt / timeUlp)).append("\n");
            } else {
                sb.append("dt / ulp(t) = n/a at local epoch zero\n");
            }
            sb.append("inspector precision: 17 significant digits\n");
            return sb.toString();
        }

        private void populateEditor() {
            FrameData frame = worker.frame();
            if (frame == null) return;
            MassPoint body = find(frame.state, selectedId);
            if (body == null) return;
            massField.setText(fmt(body.mass()));
            xField.setText(fmt(body.position().x())); yField.setText(fmt(body.position().y())); zField.setText(fmt(body.position().z()));
            vxField.setText(fmt(body.velocity().x())); vyField.setText(fmt(body.velocity().y())); vzField.setText(fmt(body.velocity().z()));
        }

        private void installKeys() {
            canvas.getInputMap(JPanel.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("H"), "next-x");
            canvas.getActionMap().put("next-x", new AbstractAction() { @Override public void actionPerformed(java.awt.event.ActionEvent e) { canvas.cycleX(); } });
            canvas.getInputMap(JPanel.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("J"), "next-y");
            canvas.getActionMap().put("next-y", new AbstractAction() { @Override public void actionPerformed(java.awt.event.ActionEvent e) { canvas.cycleY(); } });
            canvas.getInputMap(JPanel.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("SPACE"), "play-pause");
            canvas.getActionMap().put("play-pause", new AbstractAction() { @Override public void actionPerformed(java.awt.event.ActionEvent e) { worker.setPlaying(!worker.isPlaying()); } });
            canvas.getInputMap(JPanel.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("PERIOD"), "step");
            canvas.getActionMap().put("step", new AbstractAction() { @Override public void actionPerformed(java.awt.event.ActionEvent e) { worker.addManualSteps(1); } });
            canvas.getInputMap(JPanel.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("X"), "xy");
            canvas.getActionMap().put("xy", new AbstractAction() { @Override public void actionPerformed(java.awt.event.ActionEvent e) { canvas.setXY(); } });
            canvas.getInputMap(JPanel.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("R"), "fit");
            canvas.getActionMap().put("fit", new AbstractAction() { @Override public void actionPerformed(java.awt.event.ActionEvent e) { canvas.fitView(); } });
        }
    }

    @SuppressWarnings("serial")
    private static final class SimulationPanel extends JPanel {
        private final SimulationWorker worker;
        private volatile FrameData frame;
        private volatile String selectedId = "A";
        private Axis xAxis = Axis.X, yAxis = Axis.Y;
        private double zoom = 180.0;
        private double panX, panY;
        private boolean fitPending = true;
        private int lastMouseX, lastMouseY;
        private boolean panning;
        private long paintCount;
        private long paintWindowStart = System.nanoTime();
        private double fps;

        SimulationPanel(SimulationWorker worker) {
            this.worker = worker;
            setBackground(new Color(8, 12, 19));
            setPreferredSize(new Dimension(920, 680));
            MouseAdapter mouse = new MouseAdapter() {
                @Override public void mousePressed(MouseEvent e) {
                    if (SwingUtilities.isRightMouseButton(e)) {
                        panning = true; lastMouseX = e.getX(); lastMouseY = e.getY();
                    } else if (SwingUtilities.isLeftMouseButton(e)) selectAt(e.getX(), e.getY());
                }
                @Override public void mouseReleased(MouseEvent e) { if (SwingUtilities.isRightMouseButton(e)) panning = false; }
                @Override public void mouseDragged(MouseEvent e) {
                    if (panning) {
                        int dx = e.getX() - lastMouseX, dy = e.getY() - lastMouseY;
                        panX -= dx / zoom; panY += dy / zoom;
                        lastMouseX = e.getX(); lastMouseY = e.getY(); repaint();
                    }
                }
                @Override public void mouseWheelMoved(MouseWheelEvent e) { zoomAt(e.getX(), e.getY(), e.getWheelRotation()); }
            };
            addMouseListener(mouse); addMouseMotionListener(mouse); addMouseWheelListener(mouse);
        }

        void setFrame(FrameData value) { frame = value; repaint(); }
        void setSelected(String id) { selectedId = id; repaint(); }
        void cycleX() { xAxis = xAxis.next(); fitPending = true; repaint(); }
        void cycleY() { yAxis = yAxis.next(); fitPending = true; repaint(); }
        void setXY() { xAxis = Axis.X; yAxis = Axis.Y; fitPending = true; repaint(); }
        void fitView() { fitPending = true; repaint(); }

        private void zoomAt(int sx, int sy, int wheel) {
            double oldZoom = zoom;
            double factor = Math.pow(1.18, -wheel);
            double newZoom = Math.max(1.0e-15, Math.min(1.0e15, oldZoom * factor));
            double beforeX = panX + (sx - getWidth() * 0.5) / oldZoom;
            double beforeY = panY - (sy - getHeight() * 0.5) / oldZoom;
            zoom = newZoom;
            panX = beforeX - (sx - getWidth() * 0.5) / newZoom;
            panY = beforeY + (sy - getHeight() * 0.5) / newZoom;
            repaint();
        }

        private void selectAt(int sx, int sy) {
            FrameData f = frame;
            if (f == null || xAxis == Axis.TIME || yAxis == Axis.TIME) return;
            double best = 14.0 * 14.0;
            String found = null;
            for (int i = 0; i < f.state.bodies().size(); i++) {
                MassPoint body = f.state.bodies().get(i);
                double xv = value(body, f.accelerations, i, xAxis);
                double yv = value(body, f.accelerations, i, yAxis);
                Point2D p = toScreen(xv, yv);
                double dx = p.getX() - sx, dy = p.getY() - sy;
                double d2 = dx * dx + dy * dy;
                if (d2 < best) { best = d2; found = body.id(); }
            }
            if (found != null) { selectedId = found; worker.setSelectedId(found); repaint(); }
        }

        private double value(MassPoint body, Vec3[] accelerations, int index, Axis axis) {
            switch (axis) {
                case X: return body.position().x(); case Y: return body.position().y(); case Z: return body.position().z();
                case VX: return body.velocity().x(); case VY: return body.velocity().y(); case VZ: return body.velocity().z();
                case MASS: return body.mass(); case SPEED: return body.velocity().norm();
                case ACCEL: return index < accelerations.length && accelerations[index] != null ? accelerations[index].norm() : 0.0;
                case TIME: return frame == null ? 0.0 : frame.state.time(); default: return 0.0;
            }
        }

        private Point2D toScreen(double x, double y) {
            return new Point2D.Double(getWidth() * 0.5 + (x - panX) * zoom,
                    getHeight() * 0.5 - (y - panY) * zoom);
        }

        private void autoFit(FrameData f) {
            double minX = Double.POSITIVE_INFINITY, maxX = Double.NEGATIVE_INFINITY;
            double minY = Double.POSITIVE_INFINITY, maxY = Double.NEGATIVE_INFINITY;
            if (xAxis == Axis.TIME || yAxis == Axis.TIME) {
                for (HistorySample h : f.history) {
                    double x = h.value(xAxis), y = h.value(yAxis);
                    minX = Math.min(minX, x); maxX = Math.max(maxX, x);
                    minY = Math.min(minY, y); maxY = Math.max(maxY, y);
                }
            } else {
                for (int i = 0; i < f.state.bodies().size(); i++) {
                    MassPoint b = f.state.bodies().get(i);
                    double x = value(b, f.accelerations, i, xAxis), y = value(b, f.accelerations, i, yAxis);
                    minX = Math.min(minX, x); maxX = Math.max(maxX, x);
                    minY = Math.min(minY, y); maxY = Math.max(maxY, y);
                }
            }
            if (!Double.isFinite(minX) || !Double.isFinite(minY)) { minX = minY = -1; maxX = maxY = 1; }
            double rangeX = Math.max(1.0e-12, maxX - minX), rangeY = Math.max(1.0e-12, maxY - minY);
            panX = minX + rangeX * 0.5; panY = minY + rangeY * 0.5;
            double usableW = Math.max(100, getWidth() - 100), usableH = Math.max(100, getHeight() - 100);
            zoom = Math.max(1.0e-15, Math.min(1.0e15, Math.min(usableW / rangeX, usableH / rangeY) * 0.72));
            fitPending = false;
        }

        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            long start = System.nanoTime();
            FrameData f = frame;
            if (f == null) return;
            Graphics2D g = (Graphics2D) graphics.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (fitPending) autoFit(f);
                drawGrid(g);
                if (xAxis == Axis.TIME || yAxis == Axis.TIME) drawHistory(g, f);
                else drawBodies(g, f);
                drawOverlay(g, f);
            } finally { g.dispose(); }
            paintCount++;
            long now = System.nanoTime();
            if (now - paintWindowStart >= 1_000_000_000L) {
                fps = paintCount * 1.0e9 / (now - paintWindowStart);
                paintCount = 0; paintWindowStart = now;
            }
        }

        private void drawGrid(Graphics2D g) {
            g.setColor(new Color(26, 40, 55));
            g.setStroke(new BasicStroke(1f));
            double worldStep = Math.pow(10.0, Math.floor(Math.log10(80.0 / Math.max(zoom, 1.0e-15))));
            if (!Double.isFinite(worldStep) || worldStep <= 0.0) worldStep = 1.0;
            Point2D origin = toScreen(0.0, 0.0);
            if (origin.getX() > 0 && origin.getX() < getWidth()) g.draw(new Line2D.Double(origin.getX(), 0, origin.getX(), getHeight()));
            if (origin.getY() > 0 && origin.getY() < getHeight()) g.draw(new Line2D.Double(0, origin.getY(), getWidth(), origin.getY()));
            g.setColor(new Color(17, 26, 37));
            double left = panX - getWidth() / (2.0 * zoom), right = panX + getWidth() / (2.0 * zoom);
            double bottom = panY - getHeight() / (2.0 * zoom), top = panY + getHeight() / (2.0 * zoom);
            int lines = 0;
            for (double x = Math.floor(left / worldStep) * worldStep; x <= right && lines < 300; x += worldStep, lines++) {
                double sx = toScreen(x, 0).getX(); g.draw(new Line2D.Double(sx, 0, sx, getHeight()));
            }
            lines = 0;
            for (double y = Math.floor(bottom / worldStep) * worldStep; y <= top && lines < 300; y += worldStep, lines++) {
                double sy = toScreen(0, y).getY(); g.draw(new Line2D.Double(0, sy, getWidth(), sy));
            }
        }

        private void drawBodies(Graphics2D g, FrameData f) {
            for (int i = 0; i < f.state.bodies().size(); i++) {
                MassPoint body = f.state.bodies().get(i);
                double x = value(body, f.accelerations, i, xAxis), y = value(body, f.accelerations, i, yAxis);
                Point2D p = toScreen(x, y);
                if (p.getX() < -40 || p.getY() < -40 || p.getX() > getWidth() + 40 || p.getY() > getHeight() + 40) continue;
                double radius = Math.max(5.0, Math.min(18.0, 6.0 + Math.log10(Math.max(body.mass(), 1.0e-12)) * 2.0));
                boolean selected = body.id().equals(selectedId);
                g.setColor(selected ? new Color(255, 220, 90) : new Color(90, 190, 245));
                g.fill(new Ellipse2D.Double(p.getX() - radius, p.getY() - radius, radius * 2, radius * 2));
                g.setColor(selected ? Color.WHITE : new Color(160, 190, 215));
                g.draw(new Ellipse2D.Double(p.getX() - radius - 2, p.getY() - radius - 2, radius * 2 + 4, radius * 2 + 4));
                g.drawString(body.id() + "  m=" + fmt(body.mass()), (float) p.getX() + 10, (float) p.getY() - 8);
            }
        }

        private void drawHistory(Graphics2D g, FrameData f) {
            if (f.history.size() < 2) return;
            g.setColor(new Color(90, 220, 170));
            g.setStroke(new BasicStroke(1.6f));
            Point2D previous = null;
            for (HistorySample sample : f.history) {
                Point2D point = toScreen(sample.value(xAxis), sample.value(yAxis));
                if (previous != null) g.draw(new Line2D.Double(previous, point));
                previous = point;
            }
            if (previous != null) {
                g.setColor(Color.WHITE);
                g.fill(new Ellipse2D.Double(previous.getX() - 4, previous.getY() - 4, 8, 8));
            }
        }

        private void drawOverlay(Graphics2D g, FrameData f) {
            g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
            g.setColor(new Color(230, 240, 250));
            g.drawString("X: " + xAxis.label + "   Y: " + yAxis.label, 14, 22);
            g.drawString("zoom=" + fmt(zoom) + "   time=" + fmt(f.state.time()) + "   bodies=" + f.state.bodies().size(), 14, 41);
            g.drawString("Wheel: zoom at cursor | Right-drag: pan | H/J: change axis | Space: pause/play | .: single step | X: XY | R: fit", 14, getHeight() - 14);
            g.drawString("Java2D | render ~" + fmt(fps) + " fps | physics " + f.stepsPerSecond + " steps/s | dt=" + fmt(f.dt)
                    + " | time x=" + fmt(f.timeScale) + " | " + (f.realTimeMode ? "REALTIME" : "FASTEST"), 14, 60);
            if (xAxis == Axis.TIME || yAxis == Axis.TIME) g.drawString("TIME PLOT: selected body history (sampled for display; not extra physics steps)", 14, 79);
        }
    }

    private static double parseFinite(String text, String name) {
        double value = Double.parseDouble(text.trim());
        if (!Double.isFinite(value)) throw new IllegalArgumentException(name + " must be finite");
        return value;
    }
    private static double parsePositive(String text, String name) {
        double value = parseFinite(text, name);
        if (value <= 0.0) throw new IllegalArgumentException(name + " must be > 0");
        return value;
    }
    private static double parseNonNegative(String text, String name) {
        double value = parseFinite(text, name);
        if (value < 0.0) throw new IllegalArgumentException(name + " must be >= 0");
        return value;
    }
    private static String fmt(double value) {
        if (!Double.isFinite(value)) return Double.toString(value);
        return String.format(java.util.Locale.ROOT, "%.17g", value);
    }
    private static String vec(Vec3 value) {
        return "(" + fmt(value.x()) + ", " + fmt(value.y()) + ", " + fmt(value.z()) + ")";
    }
}
