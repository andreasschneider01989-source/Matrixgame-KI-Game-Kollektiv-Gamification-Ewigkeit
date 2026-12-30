package de.matrixgame.gravity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Experimental mutual cell-cell tree gravity.
 *
 * Unlike target-local Barnes-Hut, an accepted node pair receives equal and
 * opposite aggregate forces along the line joining the two node COMs. The
 * resulting uniform acceleration is distributed to the bodies in each node.
 * This construction is designed to preserve total linear force and torque
 * for each accepted monopole pair, up to floating-point accumulation error.
 *
 * The original direct GravityEngine remains the reference. This class is a
 * research prototype; its interaction count is a kernel-work proxy, not a
 * measured wall-clock speedup (aggregate acceleration distribution is O(N)).
 */
public final class MutualBarnesHutGravityEngine {
    private static final int LEAF_CAPACITY = 8;
    private static final int MAX_DEPTH = 48;

    private MutualBarnesHutGravityEngine() { }

    public static AccelerationResult accelerations(List<MassPoint> bodies,
                                                   GravityConfig config,
                                                   double theta) {
        validate(bodies, config, theta);
        Vec3[] acceleration = new Vec3[bodies.size()];
        for (int i = 0; i < acceleration.length; i++) acceleration[i] = Vec3.ZERO;
        if (bodies.size() == 1) {
            return new AccelerationResult(acceleration, 0L, 0L, 0L, bodies.size());
        }

        Node root = buildRoot(bodies);
        Counter counter = new Counter();
        accumulateWithin(root, bodies, config, theta, acceleration, counter);
        distributeAccumulatedAcceleration(root, Vec3.ZERO, acceleration);
        return new AccelerationResult(acceleration, counter.directPairs,
                counter.acceptedCellPairs, counter.visitedCellPairs, bodies.size());
    }

    /** One kick-drift-kick velocity-Verlet step using two rebuilt mutual trees. */
    public static StepResult step(GravityState state, GravityConfig config,
                                  double dt, double theta) {
        if (state == null || config == null) {
            throw new IllegalArgumentException("state and config are required");
        }
        if (!Double.isFinite(dt) || dt <= 0.0) {
            throw new IllegalArgumentException("dt must be finite and positive");
        }
        double nextTime = state.time() + dt;
        if (!Double.isFinite(nextTime) || nextTime == state.time()) {
            throw new IllegalArgumentException(
                    "dt is too small or too large to advance the simulation clock");
        }

        List<MassPoint> oldBodies = state.bodies();
        AccelerationResult before = accelerations(oldBodies, config, theta);
        double halfDtSquared = 0.5 * dt * dt;
        List<MassPoint> drifted = new ArrayList<MassPoint>(oldBodies.size());
        Vec3[] beforeValues = before.accelerations();
        for (int i = 0; i < oldBodies.size(); i++) {
            MassPoint body = oldBodies.get(i);
            Vec3 position = body.position()
                    .add(body.velocity().scale(dt))
                    .add(beforeValues[i].scale(halfDtSquared));
            drifted.add(body.withKinematics(position, body.velocity()));
        }

        AccelerationResult after = accelerations(drifted, config, theta);
        Vec3[] afterValues = after.accelerations();
        List<MassPoint> advanced = new ArrayList<MassPoint>(oldBodies.size());
        for (int i = 0; i < oldBodies.size(); i++) {
            MassPoint body = oldBodies.get(i);
            Vec3 velocity = body.velocity().add(
                    beforeValues[i].add(afterValues[i]).scale(0.5 * dt));
            advanced.add(body.withKinematics(drifted.get(i).position(), velocity));
        }
        return new StepResult(new GravityState(nextTime, advanced), before, after);
    }

    private static void validate(List<MassPoint> bodies, GravityConfig config, double theta) {
        if (bodies == null || bodies.isEmpty() || config == null) {
            throw new IllegalArgumentException("non-empty bodies and gravity config are required");
        }
        if (!Double.isFinite(theta) || theta < 0.0 || theta > 1.5) {
            throw new IllegalArgumentException("theta must be finite and in [0, 1.5]");
        }
        for (MassPoint body : bodies) {
            if (body == null) throw new IllegalArgumentException("body must not be null");
        }
    }

    private static Node buildRoot(List<MassPoint> bodies) {
        double minX = Double.POSITIVE_INFINITY;
        double minY = Double.POSITIVE_INFINITY;
        double minZ = Double.POSITIVE_INFINITY;
        double maxX = Double.NEGATIVE_INFINITY;
        double maxY = Double.NEGATIVE_INFINITY;
        double maxZ = Double.NEGATIVE_INFINITY;
        for (MassPoint body : bodies) {
            Vec3 p = body.position();
            minX = Math.min(minX, p.x());
            minY = Math.min(minY, p.y());
            minZ = Math.min(minZ, p.z());
            maxX = Math.max(maxX, p.x());
            maxY = Math.max(maxY, p.y());
            maxZ = Math.max(maxZ, p.z());
        }
        Vec3 center = new Vec3(0.5 * (minX + maxX),
                0.5 * (minY + maxY), 0.5 * (minZ + maxZ));
        double halfSide = 0.5 * Math.max(maxX - minX,
                Math.max(maxY - minY, maxZ - minZ));
        if (halfSide == 0.0) halfSide = 1.0;
        halfSide = Math.max(halfSide * (1.0 + 1e-12), 1e-15);
        List<Integer> indices = new ArrayList<Integer>(bodies.size());
        for (int i = 0; i < bodies.size(); i++) indices.add(i);
        return buildNode(center, halfSide, 0, indices, bodies);
    }

    private static Node buildNode(Vec3 center, double halfSide, int depth,
                                  List<Integer> indices, List<MassPoint> bodies) {
        double mass = 0.0;
        Vec3 weightedPosition = Vec3.ZERO;
        for (int index : indices) {
            MassPoint body = bodies.get(index);
            mass += body.mass();
            weightedPosition = weightedPosition.add(body.position().scale(body.mass()));
        }
        Vec3 centerOfMass = weightedPosition.scale(1.0 / mass);
        Node node = new Node(center, halfSide, mass, centerOfMass);
        if (indices.size() <= LEAF_CAPACITY || depth >= MAX_DEPTH
                || allCoincident(indices, bodies)) {
            node.bodyIndices = Collections.unmodifiableList(new ArrayList<Integer>(indices));
            return node;
        }

        @SuppressWarnings("unchecked")
        List<Integer>[] buckets = (List<Integer>[]) new List<?>[8];
        for (int i = 0; i < buckets.length; i++) buckets[i] = new ArrayList<Integer>();
        for (int index : indices) {
            Vec3 p = bodies.get(index).position();
            int child = (p.x() >= center.x() ? 1 : 0)
                    | (p.y() >= center.y() ? 2 : 0)
                    | (p.z() >= center.z() ? 4 : 0);
            buckets[child].add(index);
        }

        if (halfSide <= 1e-15) {
            node.bodyIndices = Collections.unmodifiableList(new ArrayList<Integer>(indices));
            return node;
        }

        double childHalf = 0.5 * halfSide;
        node.children = new Node[8];
        for (int child = 0; child < 8; child++) {
            if (buckets[child].isEmpty()) continue;
            Vec3 childCenter = new Vec3(
                    center.x() + ((child & 1) == 0 ? -childHalf : childHalf),
                    center.y() + ((child & 2) == 0 ? -childHalf : childHalf),
                    center.z() + ((child & 4) == 0 ? -childHalf : childHalf));
            node.children[child] = buildNode(childCenter, childHalf,
                    depth + 1, buckets[child], bodies);
        }
        return node;
    }

    private static boolean allCoincident(List<Integer> indices, List<MassPoint> bodies) {
        Vec3 first = bodies.get(indices.get(0)).position();
        for (int i = 1; i < indices.size(); i++) {
            if (!first.approximatelyEquals(bodies.get(indices.get(i)).position(), 0.0)) {
                return false;
            }
        }
        return true;
    }

    private static void accumulateWithin(Node node, List<MassPoint> bodies,
                                         GravityConfig config, double theta,
                                         Vec3[] acceleration, Counter counter) {
        if (node.isLeaf()) {
            for (int i = 0; i < node.bodyIndices.size(); i++) {
                int a = node.bodyIndices.get(i);
                for (int j = i + 1; j < node.bodyIndices.size(); j++) {
                    int b = node.bodyIndices.get(j);
                    addDirectPair(a, b, bodies, config, acceleration);
                    counter.directPairs++;
                }
            }
            return;
        }

        List<Node> children = nonEmptyChildren(node);
        for (Node child : children) {
            accumulateWithin(child, bodies, config, theta, acceleration, counter);
        }
        for (int i = 0; i < children.size(); i++) {
            for (int j = i + 1; j < children.size(); j++) {
                accumulateMutual(children.get(i), children.get(j), bodies,
                        config, theta, acceleration, counter);
            }
        }
    }

    private static List<Node> nonEmptyChildren(Node node) {
        List<Node> result = new ArrayList<Node>(8);
        for (Node child : node.children) {
            if (child != null) result.add(child);
        }
        return result;
    }

    private static void accumulateMutual(Node a, Node b, List<MassPoint> bodies,
                                         GravityConfig config, double theta,
                                         Vec3[] acceleration, Counter counter) {
        counter.visitedCellPairs++;
        Vec3 delta = b.centerOfMass.subtract(a.centerOfMass);
        double distance = delta.norm();
        double diameterA = 2.0 * Math.sqrt(3.0) * a.halfSide;
        double diameterB = 2.0 * Math.sqrt(3.0) * b.halfSide;
        if (theta > 0.0 && distance > 0.0
                && (diameterA + diameterB) / distance < theta) {
            double r2 = distance * distance
                    + config.softeningLength() * config.softeningLength();
            if (r2 == 0.0) {
                throw new IllegalArgumentException(
                        "coincident aggregate centres require positive softening");
            }
            double inverseR3 = 1.0 / (r2 * Math.sqrt(r2));
            Vec3 accelerationA = delta.scale(
                    config.gravitationalConstant() * b.mass * inverseR3);
            Vec3 accelerationB = delta.scale(
                    -config.gravitationalConstant() * a.mass * inverseR3);
            a.accumulatedAcceleration = a.accumulatedAcceleration.add(accelerationA);
            b.accumulatedAcceleration = b.accumulatedAcceleration.add(accelerationB);
            counter.acceptedCellPairs++;
            return;
        }

        if (a.isLeaf() && b.isLeaf()) {
            for (int indexA : a.bodyIndices) {
                for (int indexB : b.bodyIndices) {
                    addDirectPair(indexA, indexB, bodies, config, acceleration);
                    counter.directPairs++;
                }
            }
            return;
        }

        if (!a.isLeaf() && (b.isLeaf() || diameterA >= diameterB)) {
            for (Node child : a.children) {
                if (child != null) {
                    accumulateMutual(child, b, bodies, config, theta,
                            acceleration, counter);
                }
            }
        } else {
            for (Node child : b.children) {
                if (child != null) {
                    accumulateMutual(a, child, bodies, config, theta,
                            acceleration, counter);
                }
            }
        }
    }

    private static void addDirectPair(int indexA, int indexB,
                                      List<MassPoint> bodies, GravityConfig config,
                                      Vec3[] acceleration) {
        MassPoint a = bodies.get(indexA);
        MassPoint b = bodies.get(indexB);
        Vec3 delta = b.position().subtract(a.position());
        double r2 = delta.normSquared()
                + config.softeningLength() * config.softeningLength();
        if (r2 == 0.0) {
            throw new IllegalArgumentException(
                    "coincident point masses require an explicit positive softening length");
        }
        double inverseR3 = 1.0 / (r2 * Math.sqrt(r2));
        acceleration[indexA] = acceleration[indexA].add(delta.scale(
                config.gravitationalConstant() * b.mass() * inverseR3));
        acceleration[indexB] = acceleration[indexB].subtract(delta.scale(
                config.gravitationalConstant() * a.mass() * inverseR3));
    }

    /**
     * Propagate all accepted ancestor-cell accelerations once, after the mutual
     * traversal. This avoids walking every descendant for every accepted pair.
     */
    private static void distributeAccumulatedAcceleration(Node node,
                                                           Vec3 inherited,
                                                           Vec3[] acceleration) {
        Vec3 total = inherited.add(node.accumulatedAcceleration);
        if (node.isLeaf()) {
            for (int index : node.bodyIndices) {
                acceleration[index] = acceleration[index].add(total);
            }
            return;
        }
        for (Node child : node.children) {
            if (child != null) {
                distributeAccumulatedAcceleration(child, total, acceleration);
            }
        }
    }

    private static final class Node {
        private final Vec3 center;
        private final double halfSide;
        private final double mass;
        private final Vec3 centerOfMass;
        private Node[] children;
        private List<Integer> bodyIndices;
        private Vec3 accumulatedAcceleration = Vec3.ZERO;

        private Node(Vec3 center, double halfSide, double mass, Vec3 centerOfMass) {
            this.center = center;
            this.halfSide = halfSide;
            this.mass = mass;
            this.centerOfMass = centerOfMass;
        }

        private boolean isLeaf() { return bodyIndices != null; }
    }

    private static final class Counter {
        private long directPairs;
        private long acceptedCellPairs;
        private long visitedCellPairs;
    }

    public static final class AccelerationResult {
        private final Vec3[] acceleration;
        private final long directPairInteractions;
        private final long acceptedCellPairs;
        private final long visitedCellPairs;
        private final int bodyCount;

        private AccelerationResult(Vec3[] acceleration, long directPairInteractions,
                                   long acceptedCellPairs, long visitedCellPairs,
                                   int bodyCount) {
            this.acceleration = acceleration.clone();
            this.directPairInteractions = directPairInteractions;
            this.acceptedCellPairs = acceptedCellPairs;
            this.visitedCellPairs = visitedCellPairs;
            this.bodyCount = bodyCount;
        }

        public Vec3[] accelerations() { return acceleration.clone(); }
        public long directPairInteractions() { return directPairInteractions; }
        public long acceptedCellPairs() { return acceptedCellPairs; }
        public long visitedCellPairs() { return visitedCellPairs; }
        public int bodyCount() { return bodyCount; }
        public long interactionCount() { return directPairInteractions + acceptedCellPairs; }
        public long directPairBudget() {
            return (long) bodyCount * Math.max(0, bodyCount - 1) / 2L;
        }
    }

    public static final class StepResult {
        private final GravityState state;
        private final AccelerationResult initialForces;
        private final AccelerationResult finalForces;

        private StepResult(GravityState state, AccelerationResult initialForces,
                           AccelerationResult finalForces) {
            this.state = state;
            this.initialForces = initialForces;
            this.finalForces = finalForces;
        }

        public GravityState state() { return state; }
        public AccelerationResult initialForces() { return initialForces; }
        public AccelerationResult finalForces() { return finalForces; }
        public long totalInteractions() {
            return initialForces.interactionCount() + finalForces.interactionCount();
        }
    }
}
