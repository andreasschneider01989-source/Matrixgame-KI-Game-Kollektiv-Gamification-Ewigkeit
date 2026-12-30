package de.matrixgame.gravity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Independent dynamic Barnes-Hut-style gravity engine.
 *
 * The octree is rebuilt from the current body positions for each force evaluation.
 * A node may be replaced by its monopole only when it does not contain the target
 * body and its geometric diameter / distance is below theta. Leaves always use
 * direct pair interactions and never include the target body itself.
 *
 * theta=0 is the direct-force reference path. Positive theta trades force accuracy
 * for fewer source evaluations. This engine is deliberately separate from the
 * existing direct-summation GravityEngine.
 */
public final class BarnesHutGravityEngine {
    private static final int LEAF_CAPACITY = 8;
    private static final int MAX_DEPTH = 48;

    private BarnesHutGravityEngine() { }

    public static AccelerationResult accelerations(List<MassPoint> bodies,
                                                   GravityConfig config,
                                                   double theta) {
        validate(bodies, config, theta);
        if (bodies.size() == 1) {
            return new AccelerationResult(
                    new Vec3[] {Vec3.ZERO}, 0, 0, 0, bodies.size());
        }

        Node root = buildRoot(bodies);
        Vec3[] acceleration = new Vec3[bodies.size()];
        Counter counter = new Counter();
        for (int target = 0; target < bodies.size(); target++) {
            Vec3 targetPosition = bodies.get(target).position();
            Accumulator sum = new Accumulator();
            accumulate(root, bodies, target, targetPosition, config,
                    theta, sum, counter);
            acceleration[target] = sum.value;
        }
        return new AccelerationResult(acceleration, counter.acceptedModules,
                counter.directInteractions, counter.visitedNodes, bodies.size());
    }

    /** One kick-drift-kick velocity-Verlet step using two independently rebuilt octrees. */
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
            throw new IllegalArgumentException("dt is too small or too large to advance the simulation clock");
        }

        List<MassPoint> oldBodies = state.bodies();
        AccelerationResult before = accelerations(oldBodies, config, theta);
        double halfDtSquared = 0.5 * dt * dt;
        List<MassPoint> drifted = new ArrayList<MassPoint>(oldBodies.size());
        for (int i = 0; i < oldBodies.size(); i++) {
            MassPoint body = oldBodies.get(i);
            Vec3 position = body.position()
                    .add(body.velocity().scale(dt))
                    .add(before.acceleration[i].scale(halfDtSquared));
            drifted.add(body.withKinematics(position, body.velocity()));
        }

        AccelerationResult after = accelerations(drifted, config, theta);
        List<MassPoint> advanced = new ArrayList<MassPoint>(oldBodies.size());
        for (int i = 0; i < oldBodies.size(); i++) {
            MassPoint body = oldBodies.get(i);
            Vec3 velocity = body.velocity().add(
                    before.acceleration[i].add(after.acceleration[i]).scale(0.5 * dt));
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
            minX = Math.min(minX, p.x()); minY = Math.min(minY, p.y()); minZ = Math.min(minZ, p.z());
            maxX = Math.max(maxX, p.x()); maxY = Math.max(maxY, p.y()); maxZ = Math.max(maxZ, p.z());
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

        int nonEmpty = 0;
        for (List<Integer> bucket : buckets) if (!bucket.isEmpty()) nonEmpty++;
        if (nonEmpty <= 1 || halfSide <= 1e-15) {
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
            if (!first.approximatelyEquals(bodies.get(indices.get(i)).position(), 0.0)) return false;
        }
        return true;
    }

    private static void accumulate(Node node, List<MassPoint> bodies, int target,
                                   Vec3 targetPosition, GravityConfig config, double theta,
                                   Accumulator sum, Counter counter) {
        counter.visitedNodes++;
        if (node.isLeaf()) {
            for (int source : node.bodyIndices) {
                if (source == target) continue;
                sum.value = sum.value.add(pairAcceleration(
                        bodies.get(source), targetPosition, config));
                counter.directInteractions++;
            }
            return;
        }

        double distance = node.centerOfMass.subtract(targetPosition).norm();
        boolean containsTarget = contains(node, targetPosition);
        double diameter = 2.0 * Math.sqrt(3.0) * node.halfSide;
        if (theta > 0.0 && !containsTarget && distance > 0.0
                && diameter / distance < theta) {
            sum.value = sum.value.add(monopoleAcceleration(
                    node.centerOfMass, node.mass, targetPosition, config));
            counter.acceptedModules++;
            return;
        }

        for (Node child : node.children) {
            if (child != null) {
                accumulate(child, bodies, target, targetPosition,
                        config, theta, sum, counter);
            }
        }
    }

    private static boolean contains(Node node, Vec3 point) {
        double half = node.halfSide + 1e-14 * Math.max(1.0, node.halfSide);
        return Math.abs(point.x() - node.center.x()) <= half
                && Math.abs(point.y() - node.center.y()) <= half
                && Math.abs(point.z() - node.center.z()) <= half;
    }

    private static Vec3 pairAcceleration(MassPoint source, Vec3 target,
                                         GravityConfig config) {
        return monopoleAcceleration(source.position(), source.mass(), target, config);
    }

    private static Vec3 monopoleAcceleration(Vec3 sourcePosition, double sourceMass,
                                             Vec3 targetPosition, GravityConfig config) {
        Vec3 delta = sourcePosition.subtract(targetPosition);
        double r2 = delta.normSquared()
                + config.softeningLength() * config.softeningLength();
        if (r2 == 0.0) {
            throw new IllegalArgumentException(
                    "coincident point masses require an explicit positive softening length");
        }
        double inverseR3 = 1.0 / (r2 * Math.sqrt(r2));
        return delta.scale(config.gravitationalConstant() * sourceMass * inverseR3);
    }

    private static final class Node {
        private final Vec3 center;
        private final double halfSide;
        private final double mass;
        private final Vec3 centerOfMass;
        private Node[] children;
        private List<Integer> bodyIndices;

        private Node(Vec3 center, double halfSide, double mass, Vec3 centerOfMass) {
            this.center = center;
            this.halfSide = halfSide;
            this.mass = mass;
            this.centerOfMass = centerOfMass;
        }

        private boolean isLeaf() { return bodyIndices != null; }
    }

    private static final class Accumulator { private Vec3 value = Vec3.ZERO; }
    private static final class Counter {
        private int acceptedModules;
        private long directInteractions;
        private long visitedNodes;
    }

    public static final class AccelerationResult {
        private final Vec3[] acceleration;
        private final int acceptedModules;
        private final long directInteractions;
        private final long visitedNodes;
        private final int bodyCount;

        private AccelerationResult(Vec3[] acceleration, int acceptedModules,
                                   long directInteractions, long visitedNodes,
                                   int bodyCount) {
            this.acceleration = acceleration.clone();
            this.acceptedModules = acceptedModules;
            this.directInteractions = directInteractions;
            this.visitedNodes = visitedNodes;
            this.bodyCount = bodyCount;
        }

        public Vec3[] accelerations() { return acceleration.clone(); }
        Vec3 acceleration(int index) { return acceleration[index]; }
        public int acceptedModules() { return acceptedModules; }
        public long directInteractions() { return directInteractions; }
        public long visitedNodes() { return visitedNodes; }
        public int bodyCount() { return bodyCount; }
        public long sourceEvaluations() { return directInteractions + acceptedModules; }
        public long directPairEvaluationBudget() {
            return (long) bodyCount * Math.max(0, bodyCount - 1);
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
        public long totalSourceEvaluations() {
            return initialForces.sourceEvaluations() + finalForces.sourceEvaluations();
        }
    }
}
