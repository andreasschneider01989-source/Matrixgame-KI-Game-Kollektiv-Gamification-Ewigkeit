package de.matrixgame.physics;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Small, testable Newtonian N-body laboratory for the Matrixgame project.
 * Uses SI units: kg, m, s. Fixed-step velocity-Verlet (kick-drift-kick)
 * is the reference integrator; random pair sampling is explicitly experimental.
 */
public final class GravityLaboratory {
    public static final double G_SI = 6.67430e-11;

    public enum PairMode { ALL_PAIRS, RANDOM_SAMPLE }

    public static final class Body {
        private final long id;
        private final String name;
        private final double massKg;
        private final double radiusM;
        private SplitVector3D positionM;
        private Vector3D velocityMPerS;
        private Vector3D spinAngularMomentum;

        public Body(long id, String name, double massKg, double radiusM,
                    Vector3D positionM, Vector3D velocityMPerS) {
            this(id, name, massKg, radiusM, SplitVector3D.of(positionM), velocityMPerS, Vector3D.zero());
        }

        public Body(long id, String name, double massKg, double radiusM,
                    SplitVector3D positionM, Vector3D velocityMPerS) {
            this(id, name, massKg, radiusM, positionM, velocityMPerS, Vector3D.zero());
        }

        private Body(long id, String name, double massKg, double radiusM,
                     SplitVector3D positionM, Vector3D velocityMPerS, Vector3D spin) {
            if (!(massKg > 0.0) || !Double.isFinite(massKg)) throw new IllegalArgumentException("massKg must be finite and > 0");
            if (!(radiusM >= 0.0) || !Double.isFinite(radiusM)) throw new IllegalArgumentException("radiusM must be finite and >= 0");
            if (positionM == null || velocityMPerS == null || !velocityMPerS.isFinite())
                throw new IllegalArgumentException("position and velocity are required; velocity must be finite");
            this.id = id;
            this.name = name == null ? "body-" + id : name;
            this.massKg = massKg;
            this.radiusM = radiusM;
            this.positionM = positionM;
            this.velocityMPerS = velocityMPerS.clone();
            this.spinAngularMomentum = spin == null ? Vector3D.zero() : spin.clone();
        }

        public long getId() { return id; }
        public String getName() { return name; }
        public double getMassKg() { return massKg; }
        public double getRadiusM() { return radiusM; }
        /** Lossy convenience view; use getPrecisePositionM for local physics differences. */
        public Vector3D getPositionM() { return positionM.toVector3D(); }
        public SplitVector3D getPrecisePositionM() { return positionM; }
        public Vector3D getVelocityMPerS() { return velocityMPerS.clone(); }
        public Vector3D getSpinAngularMomentum() { return spinAngularMomentum.clone(); }
    }

    public static final class StepReport {
        private final double timeSeconds;
        private final int bodyCount;
        private final int mergedBodies;
        private final int sampledPairs;
        private final double dissipatedKineticEnergyJ;

        private StepReport(double timeSeconds, int bodyCount, int mergedBodies,
                           int sampledPairs, double dissipatedKineticEnergyJ) {
            this.timeSeconds = timeSeconds;
            this.bodyCount = bodyCount;
            this.mergedBodies = mergedBodies;
            this.sampledPairs = sampledPairs;
            this.dissipatedKineticEnergyJ = dissipatedKineticEnergyJ;
        }
        public double getTimeSeconds() { return timeSeconds; }
        public int getBodyCount() { return bodyCount; }
        public int getMergedBodies() { return mergedBodies; }
        public int getSampledPairs() { return sampledPairs; }
        public double getDissipatedKineticEnergyJ() { return dissipatedKineticEnergyJ; }
    }

    public static final class AdaptiveAdvanceReport {
        private final int acceptedSteps;
        private final int rejectedSteps;
        private final double minimumAcceptedStepSeconds;
        private final double maximumAcceptedStepSeconds;
        private final SimulationTime finalTime;

        private AdaptiveAdvanceReport(int acceptedSteps, int rejectedSteps,
                                      double minimumAcceptedStepSeconds,
                                      double maximumAcceptedStepSeconds,
                                      SimulationTime finalTime) {
            this.acceptedSteps = acceptedSteps;
            this.rejectedSteps = rejectedSteps;
            this.minimumAcceptedStepSeconds = minimumAcceptedStepSeconds;
            this.maximumAcceptedStepSeconds = maximumAcceptedStepSeconds;
            this.finalTime = finalTime;
        }
        public int getAcceptedSteps() { return acceptedSteps; }
        public int getRejectedSteps() { return rejectedSteps; }
        public double getMinimumAcceptedStepSeconds() { return minimumAcceptedStepSeconds; }
        public double getMaximumAcceptedStepSeconds() { return maximumAcceptedStepSeconds; }
        public SimulationTime getFinalTime() { return finalTime; }
    }

    private static final class PairSelection {
        final boolean all;
        final int[] first;
        final int[] second;
        final double forceScale;
        final int selectedCount;
        PairSelection(boolean all, int[] first, int[] second, double forceScale, int selectedCount) {
            this.all = all; this.first = first; this.second = second; this.forceScale = forceScale; this.selectedCount = selectedCount;
        }
        int size() { return selectedCount; }
    }

    public static final class Simulation {
        private final double gravitationalConstant;
        private final PairMode pairMode;
        private final int randomPairsPerStep;
        private final boolean mergeOnContact;
        private final Random random;
        private final List<Body> bodies = new ArrayList<>();
        private SimulationTime simulationTime = new SimulationTime();
        private double lastMergeDissipationJ;

        public Simulation(double gravitationalConstant, PairMode pairMode,
                          int randomPairsPerStep, long seed, boolean mergeOnContact) {
            if (!(gravitationalConstant >= 0.0) || !Double.isFinite(gravitationalConstant))
                throw new IllegalArgumentException("G must be finite and >= 0");
            if (pairMode == null) throw new IllegalArgumentException("pairMode is required");
            if (randomPairsPerStep < 1) throw new IllegalArgumentException("randomPairsPerStep must be >= 1");
            this.gravitationalConstant = gravitationalConstant;
            this.pairMode = pairMode;
            this.randomPairsPerStep = randomPairsPerStep;
            this.random = new Random(seed);
            this.mergeOnContact = mergeOnContact;
        }

        public void addBody(Body body) {
            if (body == null) throw new IllegalArgumentException("body is required");
            for (Body existing : bodies) if (existing.id == body.id) throw new IllegalArgumentException("duplicate body id: " + body.id);
            bodies.add(body);
        }

        public List<Body> getBodies() { return Collections.unmodifiableList(new ArrayList<>(bodies)); }
        /** Display conversion; use getSimulationTime() for precision-sensitive scheduling. */
        public double getTimeSeconds() { return simulationTime.toDoubleSeconds(); }
        public SimulationTime getSimulationTime() { return simulationTime; }
        public PairMode getPairMode() { return pairMode; }

        /** One physical integration step. dt is simulated time in seconds, not a GUI frame count. */
        public StepReport step(double dtSeconds) {
            if (!(dtSeconds > 0.0) || !Double.isFinite(dtSeconds)) throw new IllegalArgumentException("dtSeconds must be finite and > 0");
            SimulationTime nextTime = simulationTime.plusSeconds(dtSeconds);
            if (nextTime.compareTo(simulationTime) <= 0) {
                throw new IllegalArgumentException("dt is below the representable split-time resolution");
            }
            if (bodies.size() < 2) {
                simulationTime = nextTime;
                return new StepReport(simulationTime.toDoubleSeconds(), bodies.size(), 0, 0, 0.0);
            }

            PairSelection pairs = selectPairs();
            Vector3D[] a0 = accelerations(pairs);
            Vector3D[] halfVelocity = new Vector3D[bodies.size()];

            // Kick 1/2 + drift: q(t+h) = q(t) + [v(t)+a(t)h/2]h
            for (int i = 0; i < bodies.size(); i++) {
                Body b = bodies.get(i);
                halfVelocity[i] = b.velocityMPerS.add(a0[i].scale(0.5 * dtSeconds));
                b.positionM = b.positionM.add(halfVelocity[i].scale(dtSeconds));
            }

            // Re-evaluate the same pair set at the new positions, then kick 1/2.
            Vector3D[] a1 = accelerations(pairs);
            for (int i = 0; i < bodies.size(); i++) {
                Body b = bodies.get(i);
                b.velocityMPerS = halfVelocity[i].add(a1[i].scale(0.5 * dtSeconds));
            }

            lastMergeDissipationJ = 0.0;
            int merged = mergeContacts(pairs);
            simulationTime = nextTime;
            return new StepReport(simulationTime.toDoubleSeconds(), bodies.size(), merged, pairs.size(), lastMergeDissipationJ);
        }

        /** Advance by a requested physical duration using fixed-size substeps plus a final remainder. */
        public void advanceFor(double durationSeconds, double fixedStepSeconds) {
            if (!(durationSeconds >= 0.0) || !Double.isFinite(durationSeconds)) throw new IllegalArgumentException("durationSeconds must be finite and >= 0");
            if (!(fixedStepSeconds > 0.0) || !Double.isFinite(fixedStepSeconds)) throw new IllegalArgumentException("fixedStepSeconds must be finite and > 0");
            double remaining = durationSeconds;
            while (remaining > 0.0) {
                double h = Math.min(remaining, fixedStepSeconds);
                step(h);
                remaining -= h;
                if (remaining < Math.ulp(durationSeconds) * 2.0) remaining = 0.0;
            }
        }

        /**
         * Conservative fixed-step suggestion based on the shortest pair dynamical timescale.
         * Heuristic only; validate by repeating a run with dt/2 and dt/4.
         */
        /**
         * Adaptive step-doubling for deterministic ALL_PAIRS runs without mergers.
         * Each trial compares one full step with two half steps; the fine state is
         * accepted when the estimated local error is within the controller tolerances.
         *
         * Random pair sampling is intentionally excluded because sampling noise
         * would contaminate the truncation-error estimate. Contact mergers are also
         * excluded because collision events are discontinuities for this estimator.
         */
        public AdaptiveAdvanceReport advanceAdaptive(double durationSeconds,
                                                     double initialStepSeconds,
                                                     AdaptiveStepController controller) {
            if (!(durationSeconds >= 0.0) || !Double.isFinite(durationSeconds)) {
                throw new IllegalArgumentException("durationSeconds must be finite and >= 0");
            }
            if (!(initialStepSeconds > 0.0) || !Double.isFinite(initialStepSeconds)) {
                throw new IllegalArgumentException("initialStepSeconds must be finite and > 0");
            }
            if (controller == null) throw new IllegalArgumentException("controller is required");
            if (pairMode != PairMode.ALL_PAIRS || mergeOnContact) {
                throw new IllegalStateException("adaptive step-doubling currently requires ALL_PAIRS and mergeOnContact=false");
            }
            if (durationSeconds == 0.0) {
                return new AdaptiveAdvanceReport(0, 0, 0.0, 0.0, simulationTime);
            }

            int accepted = 0;
            int rejected = 0;
            double minAccepted = Double.POSITIVE_INFINITY;
            double maxAccepted = 0.0;
            double remaining = durationSeconds;
            double proposedStep = Math.max(controller.getMinimumStepSeconds(),
                Math.min(controller.getMaximumStepSeconds(), initialStepSeconds));

            while (remaining > 0.0) {
                double h = Math.min(remaining, proposedStep);
                if (!(h > 0.0)) throw new ArithmeticException("adaptive step underflow");
                double half = h * 0.5;
                if (!(half > 0.0) || half == h) {
                    throw new ArithmeticException("step is too small to split into two representable half-steps");
                }

                Simulation coarse = copyForAdaptiveTrial();
                coarse.step(h);

                Simulation fine = copyForAdaptiveTrial();
                fine.step(half);
                fine.step(h - half);

                double errorRatio = estimateErrorRatio(coarse, fine, controller);
                boolean acceptedTrial = controller.accepts(errorRatio);
                if (acceptedTrial) {
                    adoptAdaptiveTrial(fine);
                    accepted++;
                    minAccepted = Math.min(minAccepted, h);
                    maxAccepted = Math.max(maxAccepted, h);
                    remaining -= h;
                    if (remaining < Math.ulp(durationSeconds) * 2.0) remaining = 0.0;
                } else {
                    rejected++;
                    if (h <= controller.getMinimumStepSeconds() * (1.0 + 1.0e-12)) {
                        throw new IllegalStateException("adaptive error tolerance cannot be met at the minimum step");
                    }
                }
                proposedStep = controller.nextStepSeconds(h, errorRatio, 2);
            }

            if (accepted == 0) minAccepted = 0.0;
            return new AdaptiveAdvanceReport(accepted, rejected, minAccepted,
                maxAccepted, simulationTime);
        }

        private Simulation copyForAdaptiveTrial() {
            Simulation copy = new Simulation(gravitationalConstant, PairMode.ALL_PAIRS,
                randomPairsPerStep, 0L, false);
            copy.simulationTime = simulationTime;
            for (Body body : bodies) {
                copy.bodies.add(new Body(body.id, body.name, body.massKg, body.radiusM,
                    body.positionM, body.velocityMPerS, body.spinAngularMomentum));
            }
            return copy;
        }

        private void adoptAdaptiveTrial(Simulation acceptedState) {
            bodies.clear();
            for (Body body : acceptedState.bodies) {
                bodies.add(new Body(body.id, body.name, body.massKg, body.radiusM,
                    body.positionM, body.velocityMPerS, body.spinAngularMomentum));
            }
            simulationTime = acceptedState.simulationTime;
        }

        private static double estimateErrorRatio(Simulation coarse, Simulation fine,
                                                 AdaptiveStepController controller) {
            if (coarse.bodies.size() != fine.bodies.size()) return Double.POSITIVE_INFINITY;
            if (coarse.bodies.isEmpty()) return 0.0;

            SplitVector3D coarseCenter = centerOfMassPosition(coarse.bodies);
            SplitVector3D fineCenter = centerOfMassPosition(fine.bodies);
            Vector3D coarseCenterVelocity = centerOfMassVelocity(coarse.bodies);
            Vector3D fineCenterVelocity = centerOfMassVelocity(fine.bodies);
            double maximumRatio = 0.0;

            for (int i = 0; i < coarse.bodies.size(); i++) {
                Body a = coarse.bodies.get(i);
                Body b = fine.bodies.get(i);
                if (a.id != b.id) return Double.POSITIVE_INFINITY;

                // Divide the full-vs-two-half difference by 2^2-1 for order two.
                double positionError = a.positionM.subtract(b.positionM).length() / 3.0;
                double positionScale = controller.positionScale(
                    a.positionM.subtract(coarseCenter).length(),
                    b.positionM.subtract(fineCenter).length());
                maximumRatio = Math.max(maximumRatio, positionError / positionScale);

                double velocityError = a.velocityMPerS.subtract(b.velocityMPerS).length() / 3.0;
                double velocityScale = controller.velocityScale(
                    a.velocityMPerS.subtract(coarseCenterVelocity).length(),
                    b.velocityMPerS.subtract(fineCenterVelocity).length());
                maximumRatio = Math.max(maximumRatio, velocityError / velocityScale);
            }
            return maximumRatio;
        }

        private static SplitVector3D centerOfMassPosition(List<Body> state) {
            double totalMass = 0.0;
            SplitVector3D weighted = SplitVector3D.of(0.0, 0.0, 0.0);
            for (Body body : state) {
                totalMass += body.massKg;
                weighted = weighted.add(body.positionM.scale(body.massKg));
            }
            return weighted.scale(1.0 / totalMass);
        }

        private static Vector3D centerOfMassVelocity(List<Body> state) {
            double totalMass = 0.0;
            Vector3D momentum = Vector3D.zero();
            for (Body body : state) {
                totalMass += body.massKg;
                momentum = momentum.add(body.velocityMPerS.scale(body.massKg));
            }
            return momentum.scale(1.0 / totalMass);
        }

        public double recommendFixedStepSeconds(double safetyFactor) {
            if (!(safetyFactor > 0.0) || !Double.isFinite(safetyFactor)) throw new IllegalArgumentException("safetyFactor must be finite and > 0");
            if (gravitationalConstant == 0.0 || bodies.size() < 2) return Double.POSITIVE_INFINITY;
            double minTimescale = Double.POSITIVE_INFINITY;
            for (int i = 0; i < bodies.size(); i++) for (int j = i + 1; j < bodies.size(); j++) {
                Body a = bodies.get(i), b = bodies.get(j);
                double r = a.positionM.distanceTo(b.positionM);
                if (r > 0.0) {
                    double tau = Math.sqrt((r * r * r) / (gravitationalConstant * (a.massKg + b.massKg)));
                    minTimescale = Math.min(minTimescale, tau);
                }
            }
            return safetyFactor * minTimescale;
        }

        public double totalMassKg() {
            double sum = 0.0; for (Body b : bodies) sum += b.massKg; return sum;
        }

        public Vector3D totalLinearMomentum() {
            Vector3D p = Vector3D.zero();
            for (Body b : bodies) p = p.add(b.velocityMPerS.scale(b.massKg));
            return p;
        }

        /** Includes each aggregate body's stored spin angular momentum. */
        public Vector3D totalAngularMomentum() {
            Vector3D l = Vector3D.zero();
            for (Body b : bodies) l = l.add(b.positionM.cross(b.velocityMPerS.scale(b.massKg))).add(b.spinAngularMomentum);
            return l;
        }

        /** Newtonian point-mass mechanical energy; do not compare across inelastic mergers as conserved. */
        public double totalMechanicalEnergyJ() {
            double e = 0.0;
            for (Body b : bodies) e += 0.5 * b.massKg * b.velocityMPerS.lengthSquared();
            for (int i = 0; i < bodies.size(); i++) for (int j = i + 1; j < bodies.size(); j++) {
                Body a = bodies.get(i), b = bodies.get(j);
                double r = a.positionM.distanceTo(b.positionM);
                if (r > 0.0) e -= gravitationalConstant * a.massKg * b.massKg / r;
            }
            return e;
        }

        private PairSelection selectPairs() {
            int n = bodies.size();
            long total = ((long) n * (n - 1L)) / 2L;
            if (total == 0L) return new PairSelection(false, new int[0], new int[0], 1.0, 0);
            if (pairMode == PairMode.ALL_PAIRS || randomPairsPerStep >= total) return new PairSelection(true, null, null, 1.0, (int) Math.min(Integer.MAX_VALUE, total));
            int count = (int) Math.min((long) randomPairsPerStep, total);
            Set<Long> selected = new HashSet<>();
            while (selected.size() < count) selected.add((long) (random.nextDouble() * total));
            int[] first = new int[count], second = new int[count];
            int k = 0;
            for (Long index : selected) {
                int[] pair = decodePair(index, n);
                first[k] = pair[0]; second[k] = pair[1]; k++;
            }
            return new PairSelection(false, first, second, ((double) total) / count, count);
        }

        private static int[] decodePair(long index, int n) {
            int lo = 0, hi = n - 2;
            while (lo < hi) {
                int mid = (lo + hi + 1) >>> 1;
                long start = ((long) mid * (2L * n - mid - 1L)) / 2L;
                if (start <= index) lo = mid; else hi = mid - 1;
            }
            int i = lo;
            long start = ((long) i * (2L * n - i - 1L)) / 2L;
            int j = i + 1 + (int) (index - start);
            return new int[] { i, j };
        }

        private Vector3D[] accelerations(PairSelection pairs) {
            int n = bodies.size();
            Vector3D[] a = new Vector3D[n];
            for (int i = 0; i < n; i++) a[i] = Vector3D.zero();
            if (pairs.all) {
                for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) addPairAcceleration(a, i, j, 1.0);
            } else {
                for (int k = 0; k < pairs.first.length; k++) addPairAcceleration(a, pairs.first[k], pairs.second[k], pairs.forceScale);
            }
            return a;
        }

        private void addPairAcceleration(Vector3D[] a, int i, int j, double scale) {
            Body bi = bodies.get(i), bj = bodies.get(j);
            Vector3D delta = bj.positionM.subtract(bi.positionM);
            double r2 = delta.lengthSquared();
            if (r2 == 0.0) return; // direction undefined; contact merger may resolve it after the step
            double inverseR3 = 1.0 / (r2 * Math.sqrt(r2));
            double factor = gravitationalConstant * scale * inverseR3;
            a[i] = a[i].add(delta.scale(factor * bj.massKg));
            a[j] = a[j].subtract(delta.scale(factor * bi.massKg));
        }

        private int mergeContacts(PairSelection pairs) {
            if (!mergeOnContact || bodies.size() < 2) return 0;
            boolean[] consumed = new boolean[bodies.size()];
            List<Body> next = new ArrayList<>();
            int mergedCount = 0;
            if (pairs.all) {
                for (int i = 0; i < bodies.size(); i++) {
                    for (int j = i + 1; j < bodies.size(); j++) {
                        if (consumed[i] || consumed[j]) continue;
                        if (bodies.get(i).positionM.distanceTo(bodies.get(j).positionM)
                                <= bodies.get(i).radiusM + bodies.get(j).radiusM) {
                            next.add(merge(bodies.get(i), bodies.get(j)));
                            consumed[i] = true;
                            consumed[j] = true;
                            mergedCount++;
                        }
                    }
                }
            } else {
                for (int k = 0; k < pairs.first.length; k++) {
                    int i = pairs.first[k], j = pairs.second[k];
                    if (consumed[i] || consumed[j]) continue;
                    if (bodies.get(i).positionM.distanceTo(bodies.get(j).positionM)
                            <= bodies.get(i).radiusM + bodies.get(j).radiusM) {
                        next.add(merge(bodies.get(i), bodies.get(j)));
                        consumed[i] = true;
                        consumed[j] = true;
                        mergedCount++;
                    }
                }
            }
            if (mergedCount > 0) {
                for (int i = 0; i < bodies.size(); i++) if (!consumed[i]) next.add(bodies.get(i));
                bodies.clear();
                bodies.addAll(next);
            }
            return mergedCount;
        }

        private Body merge(Body a, Body b) {
            double m = a.massKg + b.massKg;
            Vector3D momentum = a.velocityMPerS.scale(a.massKg).add(b.velocityMPerS.scale(b.massKg));
            Vector3D velocity = momentum.scale(1.0 / m);
            SplitVector3D position = a.positionM.scale(a.massKg).add(b.positionM.scale(b.massKg)).scale(1.0 / m);
            double radius = Math.cbrt(a.radiusM * a.radiusM * a.radiusM + b.radiusM * b.radiusM * b.radiusM);
            Vector3D spin = a.spinAngularMomentum.add(b.spinAngularMomentum)
                .add(a.positionM.subtract(position).cross(a.velocityMPerS.scale(a.massKg)))
                .add(b.positionM.subtract(position).cross(b.velocityMPerS.scale(b.massKg)));
            double beforeKinetic = 0.5 * a.massKg * a.velocityMPerS.lengthSquared() + 0.5 * b.massKg * b.velocityMPerS.lengthSquared();
            double afterKinetic = 0.5 * m * velocity.lengthSquared();
            lastMergeDissipationJ += Math.max(0.0, beforeKinetic - afterKinetic);
            return new Body(Math.min(a.id, b.id), a.name + " + " + b.name, m, radius, position, velocity, spin);
        }
    }

    private GravityLaboratory() { }

    public static void main(String[] args) {
        if (args.length > 0 && "--self-test".equals(args[0])) {
            runSelfTests();
            return;
        }
        runDemo();
    }

    private static void runDemo() {
        double sunMass = 1.98847e30, earthMass = 5.9722e24, radius = 1.495978707e11;
        double relativeSpeed = Math.sqrt(G_SI * (sunMass + earthMass) / radius);
        double totalMass = sunMass + earthMass;
        Simulation sim = new Simulation(G_SI, PairMode.ALL_PAIRS, 1, 42L, false);
        sim.addBody(new Body(1, "Sun", sunMass, 6.957e8,
            new Vector3D(-earthMass / totalMass * radius, 0, 0),
            new Vector3D(0, -earthMass / totalMass * relativeSpeed, 0)));
        sim.addBody(new Body(2, "Earth", earthMass, 6.371e6,
            new Vector3D(sunMass / totalMass * radius, 0, 0),
            new Vector3D(0, sunMass / totalMass * relativeSpeed, 0)));
        double recommended = sim.recommendFixedStepSeconds(0.04);
        double dt = Math.min(86400.0, recommended);
        sim.advanceFor(365.256363004 * 86400.0, dt);
        Body sun = sim.getBodies().get(0), earth = sim.getBodies().get(1);
        System.out.printf("GravityLaboratory | t=%.3f days | dt=%.3f s | pairMode=%s%n",
            sim.getTimeSeconds() / 86400.0, dt, sim.getPairMode());
        System.out.printf("Earth-Sun distance: %.6e m | total mass: %.6e kg%n",
            sun.getPositionM().distanceTo(earth.getPositionM()), sim.totalMassKg());
        System.out.printf("Mechanical energy: %.12e J | recommended fixed step: %.3f s%n",
            sim.totalMechanicalEnergyJ(), recommended);
    }

    private static void runSelfTests() {
        testTwoBodyRandomPairEqualsFullPair();
        testRandomPairMomentumConservation();
        testContactMergeConservesMassAndLinearMomentum();
        testTimestepRefinement();
        testSplitPrecisionTime();
        testSplitCoordinatePrecision();
        testAdaptiveStepDoubling();
        testHermiteInterpolationAtLargeOrigin();
        System.out.println("GravityLaboratory self-tests: 8 passed.");
    }

    private static void testTwoBodyRandomPairEqualsFullPair() {
        Simulation full = binary(PairMode.ALL_PAIRS, 1, false);
        Simulation sampled = binary(PairMode.RANDOM_SAMPLE, 1, false);
        full.step(0.01); sampled.step(0.01);
        assertClose(full.getBodies().get(0).getPositionM().distanceTo(sampled.getBodies().get(0).getPositionM()), 0.0, 1e-14, "2-body position equivalence");
        assertClose(full.getBodies().get(1).getVelocityMPerS().distanceTo(sampled.getBodies().get(1).getVelocityMPerS()), 0.0, 1e-14, "2-body velocity equivalence");
    }

    private static void testRandomPairMomentumConservation() {
        Simulation sim = new Simulation(1.0, PairMode.RANDOM_SAMPLE, 1, 20261217L, false);
        sim.addBody(new Body(1, "A", 2.0, 0.0, new Vector3D(-1, 0, 0), new Vector3D(0, 0.1, 0)));
        sim.addBody(new Body(2, "B", 3.0, 0.0, new Vector3D(1, 0, 0), new Vector3D(0, -0.1, 0)));
        sim.addBody(new Body(3, "C", 1.0, 0.0, new Vector3D(0, 2, 0), new Vector3D(0.05, 0, 0)));
        Vector3D before = sim.totalLinearMomentum();
        for (int i = 0; i < 500; i++) sim.step(0.001);
        Vector3D after = sim.totalLinearMomentum();
        assertClose(before.distanceTo(after), 0.0, 1e-10, "sampled pair linear momentum");
    }

    private static void testContactMergeConservesMassAndLinearMomentum() {
        Simulation sim = new Simulation(0.0, PairMode.ALL_PAIRS, 1, 7L, true);
        sim.addBody(new Body(1, "A", 2.0, 0.5, new Vector3D(-1, 0, 0), new Vector3D(1, 0, 0)));
        sim.addBody(new Body(2, "B", 1.0, 0.5, new Vector3D(1, 0, 0), new Vector3D(-1, 0, 0)));
        Vector3D pBefore = sim.totalLinearMomentum();
        sim.step(0.6);
        if (sim.getBodies().size() != 1) throw new AssertionError("contact bodies did not merge");
        assertClose(sim.totalMassKg(), 3.0, 1e-12, "merged mass");
        assertClose(pBefore.distanceTo(sim.totalLinearMomentum()), 0.0, 1e-12, "merged linear momentum");
        assertClose(sim.getBodies().get(0).getVelocityMPerS().getX(), 1.0 / 3.0, 1e-12, "merged center-of-mass velocity");
    }

    private static void testTimestepRefinement() {
        double coarse = maxEnergyDrift(0.04);
        double fine = maxEnergyDrift(0.02);
        if (!(fine < coarse)) throw new AssertionError("dt/2 should reduce maximum energy drift: coarse=" + coarse + " fine=" + fine);
    }

    private static void testSplitPrecisionTime() {
        SimulationTime start = new SimulationTime(9_000_000_000_000_000L, 0.25);
        double naive = (double) start.getWholeSeconds() + start.getFractionHigh();
        if (naive + 1.0e-6 != naive) {
            throw new AssertionError("test precondition: plain double unexpectedly represented the tiny increment");
        }
        SimulationTime later = start.plusSeconds(1.0e-6);
        if (later.compareTo(start) <= 0) throw new AssertionError("split simulation time did not advance");
        assertClose(later.secondsSince(start), 1.0e-6, 1.0e-15, "split-time small increment");

        SimulationTime accumulated = start;
        for (int i = 0; i < 1000; i++) accumulated = accumulated.plusSeconds(1.0e-20);
        assertClose(accumulated.secondsSince(start), 1.0e-17, 1.0e-29, "compensated tiny increments");
    }

    private static void testSplitCoordinatePrecision() {
        SplitVector3D origin = SplitVector3D.of(1.0e16, -1.0e16, 1.0e16);
        SplitVector3D nearby = origin.add(new Vector3D(1.0, -2.0, 4.0));
        Vector3D localDifference = nearby.subtract(origin);
        assertClose(localDifference.getX(), 1.0, 0.0, "split x offset");
        assertClose(localDifference.getY(), -2.0, 0.0, "split y offset");
        assertClose(localDifference.getZ(), 4.0, 0.0, "split z offset");
        assertClose(nearby.getXLow(), 1.0, 0.0, "split x low component");
    }

    private static void testAdaptiveStepDoubling() {
        Simulation sim = binary(PairMode.ALL_PAIRS, 1, false);
        AdaptiveStepController controller = new AdaptiveStepController(
            1.0e-7, 1.0e-7,
            1.0e-7, 1.0e-7,
            0.9, 1.0e-5, 0.1
        );
        AdaptiveAdvanceReport report = sim.advanceAdaptive(0.5, 0.1, controller);
        if (report.getAcceptedSteps() < 1) throw new AssertionError("adaptive integrator accepted no steps");
        if (!(report.getMinimumAcceptedStepSeconds() > 0.0)) throw new AssertionError("adaptive minimum step was not recorded");
        assertClose(report.getFinalTime().secondsSince(new SimulationTime()), 0.5, 1.0e-12, "adaptive physical duration");
        if (sim.getBodies().size() != 2) throw new AssertionError("adaptive integration changed body count");
    }

    private static void testHermiteInterpolationAtLargeOrigin() {
        SimulationTime start = new SimulationTime(9_000_000_000_000_000L, 0.0);
        SimulationTime end = start.plusSeconds(2.0);
        SimulationTime middle = start.plusSeconds(1.0);
        SplitVector3D p0 = SplitVector3D.of(1.0e16, -1.0e16, 1.0e16);
        SplitVector3D p1 = p0.add(new Vector3D(10.0, 0.0, 0.0));
        Vector3D velocity = new Vector3D(5.0, 0.0, 0.0);

        OrbitHermiteInterpolator.StateSample sample = OrbitHermiteInterpolator.interpolate(
            start, end, p0, velocity, p1, velocity, middle
        );
        assertClose(sample.getPositionM().subtract(p0).getX(), 5.0, 1.0e-12, "Hermite midpoint position");
        assertClose(sample.getVelocityMPerS().getX(), 5.0, 1.0e-12, "Hermite midpoint velocity");
    }

    private static double maxEnergyDrift(double dt) {
        Simulation sim = binary(PairMode.ALL_PAIRS, 1, false);
        double initial = sim.totalMechanicalEnergyJ();
        double max = 0.0;
        int steps = (int) Math.round(2.0 / dt);
        for (int i = 0; i < steps; i++) {
            sim.step(dt);
            max = Math.max(max, Math.abs((sim.totalMechanicalEnergyJ() - initial) / initial));
        }
        return max;
    }

    private static Simulation binary(PairMode mode, int sampleCount, boolean merge) {
        Simulation sim = new Simulation(1.0, mode, sampleCount, 42L, merge);
        double v = Math.sqrt(0.5);
        sim.addBody(new Body(1, "A", 1.0, 0.0, new Vector3D(-0.5, 0, 0), new Vector3D(0, -v, 0)));
        sim.addBody(new Body(2, "B", 1.0, 0.0, new Vector3D(0.5, 0, 0), new Vector3D(0, v, 0)));
        return sim;
    }

    private static void assertClose(double actual, double expected, double tolerance, String label) {
        if (!Double.isFinite(actual) || Math.abs(actual - expected) > tolerance)
            throw new AssertionError(label + ": expected " + expected + " +/- " + tolerance + ", got " + actual);
    }
}
