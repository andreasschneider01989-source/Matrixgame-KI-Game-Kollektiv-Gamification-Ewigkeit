package de.matrixgame.gravity;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;

/**
 * Deterministic, MODEL-only hierarchy of recursively nested icosahedral mass modules.
 *
 * Each module is replaced by twelve equal-geometry children on an icosahedral orbit.
 * Seeded contraction ratios and radial-shell mass weights make the finite realization
 * variable while preserving the global icosahedral symmetry of every mass shell.
 *
 * This class validates static fields at probes. It does not yet integrate the tree
 * as a time-dependent N-body force solver.
 */
public final class GravityFractalModuleLab {
    private static final int CHILDREN_PER_MODULE = 12;
    private static final double PHI = (1.0 + Math.sqrt(5.0)) / 2.0;
    private static final double MIN_SIBLING_CHORD = minimumChord(buildIcosahedronDirections());
    private static final double MAX_NON_OVERLAPPING_CONTRACTION =
            MIN_SIBLING_CHORD / (2.0 + MIN_SIBLING_CHORD);
    private static final List<Vec3> DIRECTIONS =
            Collections.unmodifiableList(buildIcosahedronDirections());

    private GravityFractalModuleLab() { }

    /**
     * Build a depth-d hierarchy. The number of leaves is exactly 12^depth.
     *
     * Contraction ratios are sampled once per level and shared by all siblings.
     * Leaf mass multipliers are sampled once per radial shell, then normalized to
     * totalMass. This creates random mass contrasts without breaking the global
     * icosahedral shell symmetry or moving the total centre of mass.
     */
    public static Model generate(long seed, int depth, double totalMass, double radius,
                                 double minContraction, double maxContraction,
                                 double minShellMassFactor, double maxShellMassFactor) {
        if (depth < 0 || depth > 5) {
            throw new IllegalArgumentException("depth must be between 0 and 5 (12^5 leaves maximum)");
        }
        requirePositive(totalMass, "totalMass");
        requirePositive(radius, "radius");
        requirePositive(minContraction, "minContraction");
        requirePositive(maxContraction, "maxContraction");
        if (minContraction > maxContraction
                || maxContraction >= MAX_NON_OVERLAPPING_CONTRACTION) {
            throw new IllegalArgumentException("contraction interval must be ordered and below "
                    + MAX_NON_OVERLAPPING_CONTRACTION);
        }
        requirePositive(minShellMassFactor, "minShellMassFactor");
        requirePositive(maxShellMassFactor, "maxShellMassFactor");
        if (minShellMassFactor > maxShellMassFactor
                || maxShellMassFactor / minShellMassFactor > 1e6) {
            throw new IllegalArgumentException("invalid shell mass-factor interval");
        }

        SplittableRandom random = new SplittableRandom(seed);
        double[] contractions = new double[depth];
        for (int level = 0; level < depth; level++) {
            contractions[level] = minContraction
                    + random.nextDouble() * (maxContraction - minContraction);
        }

        List<Vec3> positions = new ArrayList<Vec3>();
        Node root = buildGeometry(Vec3.ZERO, radius, 0, depth, contractions, positions);

        Map<Long, Double> shellFactors = new LinkedHashMap<Long, Double>();
        double[] rawWeights = new double[positions.size()];
        double logMin = Math.log(minShellMassFactor);
        double logRange = Math.log(maxShellMassFactor) - logMin;
        double rawTotal = 0.0;
        for (int i = 0; i < positions.size(); i++) {
            Vec3 position = positions.get(i);
            long shellKey = Math.round(position.normSquared() * 1e12);
            Double factor = shellFactors.get(shellKey);
            if (factor == null) {
                factor = Math.exp(logMin + random.nextDouble() * logRange);
                shellFactors.put(shellKey, factor);
            }
            rawWeights[i] = factor;
            rawTotal += factor;
        }

        List<MassPoint> leaves = new ArrayList<MassPoint>(positions.size());
        for (int i = 0; i < positions.size(); i++) {
            double mass = totalMass * rawWeights[i] / rawTotal;
            leaves.add(new MassPoint(String.format("fractal-leaf-%06d", i),
                    mass, positions.get(i), Vec3.ZERO));
        }
        finalizeMassProperties(root, leaves);

        return new Model(seed, depth, totalMass, radius, contractions,
                leaves, root, shellFactors.size());
    }

    private static Node buildGeometry(Vec3 center, double scale, int level, int depth,
                                      double[] contractions, List<Vec3> positions) {
        if (level == depth) {
            int leafIndex = positions.size();
            positions.add(center);
            return new Node(leafIndex, Collections.<Node>emptyList());
        }
        double contraction = contractions[level];
        double childScale = contraction * scale;
        double offsetRadius = (1.0 - contraction) * scale;
        List<Node> children = new ArrayList<Node>(CHILDREN_PER_MODULE);
        for (Vec3 direction : DIRECTIONS) {
            Vec3 childCenter = center.add(direction.scale(offsetRadius));
            children.add(buildGeometry(childCenter, childScale, level + 1,
                    depth, contractions, positions));
        }
        return new Node(-1, children);
    }

    private static void finalizeMassProperties(Node node, List<MassPoint> leaves) {
        if (node.leafIndex >= 0) {
            MassPoint leaf = leaves.get(node.leafIndex);
            node.mass = leaf.mass();
            node.centerOfMass = leaf.position();
            node.boundingRadius = 0.0;
            return;
        }

        double totalMass = 0.0;
        Vec3 weightedCenter = Vec3.ZERO;
        for (Node child : node.children) {
            finalizeMassProperties(child, leaves);
            totalMass += child.mass;
            weightedCenter = weightedCenter.add(child.centerOfMass.scale(child.mass));
        }
        node.mass = totalMass;
        node.centerOfMass = weightedCenter.scale(1.0 / totalMass);

        double bound = 0.0;
        for (Node child : node.children) {
            bound = Math.max(bound,
                    child.centerOfMass.subtract(node.centerOfMass).norm() + child.boundingRadius);
        }
        node.boundingRadius = bound;
    }

    static List<Vec3> icosahedralDirectionsForAudit() {
        return DIRECTIONS;
    }

    private static List<Vec3> buildIcosahedronDirections() {
        List<Vec3> points = new ArrayList<Vec3>(CHILDREN_PER_MODULE);
        for (int firstSign : new int[] {-1, 1}) {
            for (int secondSign : new int[] {-1, 1}) {
                points.add(new Vec3(0.0, firstSign, secondSign * PHI));
                points.add(new Vec3(firstSign, secondSign * PHI, 0.0));
                points.add(new Vec3(secondSign * PHI, 0.0, firstSign));
            }
        }
        double norm = Math.sqrt(1.0 + PHI * PHI);
        List<Vec3> normalized = new ArrayList<Vec3>(points.size());
        for (Vec3 point : points) normalized.add(point.scale(1.0 / norm));
        return normalized;
    }

    private static double minimumChord(List<Vec3> directions) {
        double minimum = Double.POSITIVE_INFINITY;
        for (int i = 0; i < directions.size(); i++) {
            for (int j = i + 1; j < directions.size(); j++) {
                minimum = Math.min(minimum,
                        directions.get(i).subtract(directions.get(j)).norm());
            }
        }
        return minimum;
    }

    private static void requirePositive(double value, String name) {
        if (!Double.isFinite(value) || value <= 0.0) {
            throw new IllegalArgumentException(name + " must be finite and positive");
        }
    }

    /** Exact direct-summation acceleration at a probe, used as the error reference. */
    public static Vec3 directAcceleration(List<MassPoint> sources, Vec3 probe,
                                          double gravitationalConstant) {
        if (sources == null || probe == null) throw new IllegalArgumentException("sources and probe required");
        requirePositive(gravitationalConstant, "gravitationalConstant");
        Vec3 acceleration = Vec3.ZERO;
        for (MassPoint source : sources) {
            Vec3 delta = source.position().subtract(probe);
            double distanceSquared = delta.normSquared();
            if (distanceSquared == 0.0) {
                throw new IllegalArgumentException("probe coincides with source " + source.id());
            }
            double inverseR3 = 1.0 / (distanceSquared * Math.sqrt(distanceSquared));
            acceleration = acceleration.add(delta.scale(
                    gravitationalConstant * source.mass() * inverseR3));
        }
        return acceleration;
    }

    /** Relative vector error; denominator is the exact-field magnitude. */
    public static double relativeFieldError(Vec3 approximate, Vec3 exact) {
        if (approximate == null || exact == null) throw new IllegalArgumentException("fields required");
        double denominator = exact.norm();
        if (denominator == 0.0) throw new IllegalArgumentException("exact field must be nonzero");
        return approximate.subtract(exact).norm() / denominator;
    }

    private static Vec3 accelerationFromPoint(Vec3 sourceCenter, double sourceMass,
                                              Vec3 probe, double gravitationalConstant) {
        Vec3 delta = sourceCenter.subtract(probe);
        double distanceSquared = delta.normSquared();
        if (distanceSquared == 0.0) throw new IllegalArgumentException("probe is at module centre of mass");
        double inverseR3 = 1.0 / (distanceSquared * Math.sqrt(distanceSquared));
        return delta.scale(gravitationalConstant * sourceMass * inverseR3);
    }

    private static void accumulate(Node node, List<MassPoint> leaves, Vec3 probe,
                                   double gravitationalConstant, double theta,
                                   Accumulator accumulator) {
        if (node.leafIndex >= 0) {
            MassPoint leaf = leaves.get(node.leafIndex);
            accumulator.acceleration = accumulator.acceleration.add(
                    accelerationFromPoint(leaf.position(), leaf.mass(), probe, gravitationalConstant));
            accumulator.leafInteractions++;
            return;
        }

        double distance = probe.subtract(node.centerOfMass).norm();
        if (theta > 0.0 && distance > 0.0
                && node.boundingRadius / distance < theta) {
            accumulator.acceleration = accumulator.acceleration.add(
                    accelerationFromPoint(node.centerOfMass, node.mass,
                            probe, gravitationalConstant));
            accumulator.acceptedModules++;
            return;
        }

        for (Node child : node.children) {
            accumulate(child, leaves, probe, gravitationalConstant, theta, accumulator);
        }
    }

    private static void writeDensityCsv(Model model, File file, int bins) throws IOException {
        ensureParent(file);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write("seed,depth,leaf_count,total_mass,similarity_dimension,contractions,"
                    + "shell_index,r_inner,r_outer,leaf_count_in_shell,shell_mass,shell_volume,"
                    + "density,cumulative_mass\n");
            for (DensityBin bin : model.densityProfile(bins)) {
                writer.write(model.seed + "," + model.depth + "," + model.leaves.size() + ","
                        + model.totalMass + "," + model.similarityDimension() + ","
                        + quote(model.contractionString()) + "," + bin.index + ","
                        + bin.innerRadius + "," + bin.outerRadius + "," + bin.leafCount + ","
                        + bin.shellMass + "," + bin.shellVolume + "," + bin.density + ","
                        + bin.cumulativeMass + "\n");
            }
        }
    }

    private static void writeFieldCsv(Model model, File file) throws IOException {
        ensureParent(file);
        double[] radialFactors = {1.5, 2.0, 3.0, 4.0, 6.0, 8.0, 10.0};
        Vec3[] directions = {
            new Vec3(1, 0, 0), new Vec3(0, 1, 0), new Vec3(0, 0, 1),
            new Vec3(1, 1, 1), new Vec3(1, 1, 0), new Vec3(1, 0, 1),
            new Vec3(0, 1, 1)
        };
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write("seed,depth,leaf_count,radius_factor,direction,exact_field_magnitude,"
                    + "monopole_relative_error,tree_theta_0_25_relative_error,"
                    + "tree_theta_0_50_relative_error,theta_0_25_module_interactions,"
                    + "theta_0_25_leaf_interactions,theta_0_50_module_interactions,"
                    + "theta_0_50_leaf_interactions\n");
            for (double factor : radialFactors) {
                for (int i = 0; i < directions.length; i++) {
                    Vec3 direction = directions[i].scale(1.0 / directions[i].norm());
                    Vec3 probe = model.root.boundingRadius * factor == 0.0
                            ? Vec3.ZERO : direction.scale(model.root.boundingRadius * factor);
                    Vec3 exact = directAcceleration(model.leaves, probe, 1.0);
                    Vec3 monopole = accelerationFromPoint(model.root.centerOfMass,
                            model.root.mass, probe, 1.0);
                    FieldEstimate quarter = model.accelerationAt(probe, 1.0, 0.25);
                    FieldEstimate half = model.accelerationAt(probe, 1.0, 0.50);
                    writer.write(model.seed + "," + model.depth + "," + model.leaves.size() + ","
                            + factor + "," + i + "," + exact.norm() + ","
                            + relativeFieldError(monopole, exact) + ","
                            + relativeFieldError(quarter.acceleration, exact) + ","
                            + relativeFieldError(half.acceleration, exact) + ","
                            + quarter.acceptedModules + "," + quarter.leafInteractions + ","
                            + half.acceptedModules + "," + half.leafInteractions + "\n");
                }
            }
        }
    }

    private static String quote(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private static void ensureParent(File file) throws IOException {
        File parent = file.getAbsoluteFile().getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IOException("could not create output directory " + parent);
        }
    }

    /** Run as: java -cp build de.matrixgame.gravity.GravityFractalModuleLab [output-prefix]. */
    public static void main(String[] args) throws IOException {
        String prefix = args.length == 0 ? "build/gravity-fractal" : args[0];
        Model model = generate(42L, 4, 1.0, 1.0,
                0.30, 0.34, 0.5, 2.0);
        File density = new File(prefix + "-density.csv");
        File field = new File(prefix + "-field.csv");
        writeDensityCsv(model, density, 16);
        writeFieldCsv(model, field);
        System.out.println("Gravity Fractal Module Lab — MODEL only");
        System.out.println("seed=" + model.seed + ", depth=" + model.depth
                + ", leaves=" + model.leaves.size() + ", totalMass=" + model.totalMass);
        System.out.println("contractions=" + model.contractionString());
        System.out.println("finite similarity dimension=" + model.similarityDimension());
        System.out.println("mass shells=" + model.massShellCount
                + ", COM=" + model.root.centerOfMass
                + ", outer bound=" + model.root.boundingRadius);
        System.out.println("icosahedral shell symmetry: second- and fourth-moment isotropy; "
                + "continuous spherical symmetry is not claimed.");
        System.out.println("density CSV: " + density.getPath());
        System.out.println("field CSV: " + field.getPath());
        printNumericalSummary(model);
    }

    private static void printNumericalSummary(Model model) {
        List<DensityBin> bins = model.densityProfile(16);
        int occupiedBins = 0;
        for (DensityBin bin : bins) if (bin.leafCount > 0) occupiedBins++;
        System.out.println("radial density profile: " + occupiedBins
                + " occupied / " + bins.size() + " bins; cumulative mass="
                + bins.get(bins.size() - 1).cumulativeMass);
        for (DensityBin bin : bins) {
            System.out.printf(java.util.Locale.ROOT,
                    "  shell %02d r=[%.5f, %.5f] n=%d mass=%.7g rho=%.7g M(<r)=%.7g%n",
                    bin.index, bin.innerRadius, bin.outerRadius, bin.leafCount,
                    bin.shellMass, bin.density, bin.cumulativeMass);
        }

        double[] radialFactors = {1.5, 2.0, 3.0, 4.0, 6.0, 8.0, 10.0};
        Vec3[] directions = {
            new Vec3(1, 0, 0), new Vec3(0, 1, 0), new Vec3(0, 0, 1),
            new Vec3(1, 1, 1), new Vec3(1, 1, 0), new Vec3(1, 0, 1),
            new Vec3(0, 1, 1)
        };
        double maxMonopole = 0.0;
        double maxTree025 = 0.0;
        double maxTree050 = 0.0;
        double totalEval025 = 0.0;
        double totalEval050 = 0.0;
        int samples = radialFactors.length * directions.length;
        for (double factor : radialFactors) {
            for (Vec3 rawDirection : directions) {
                Vec3 direction = rawDirection.scale(1.0 / rawDirection.norm());
                Vec3 probe = direction.scale(model.root.boundingRadius * factor);
                Vec3 exact = directAcceleration(model.leaves, probe, 1.0);
                Vec3 monopole = accelerationFromPoint(model.root.centerOfMass,
                        model.root.mass, probe, 1.0);
                FieldEstimate quarter = model.accelerationAt(probe, 1.0, 0.25);
                FieldEstimate half = model.accelerationAt(probe, 1.0, 0.50);
                maxMonopole = Math.max(maxMonopole, relativeFieldError(monopole, exact));
                maxTree025 = Math.max(maxTree025,
                        relativeFieldError(quarter.acceleration, exact));
                maxTree050 = Math.max(maxTree050,
                        relativeFieldError(half.acceleration, exact));
                totalEval025 += quarter.sourceEvaluations();
                totalEval050 += half.sourceEvaluations();
            }
        }
        System.out.printf(java.util.Locale.ROOT,
                "external-field probes=%d; max relative error monopole=%.7g, theta=0.25=%.7g, theta=0.50=%.7g%n",
                samples, maxMonopole, maxTree025, maxTree050);
        System.out.printf(java.util.Locale.ROOT,
                "mean source evaluations: theta=0.25 %.1f / %d leaves; theta=0.50 %.1f / %d leaves%n",
                totalEval025 / samples, model.leaves.size(),
                totalEval050 / samples, model.leaves.size());
    }

    private static final class Node {
        private final int leafIndex;
        private final List<Node> children;
        private double mass;
        private Vec3 centerOfMass;
        private double boundingRadius;

        private Node(int leafIndex, List<Node> children) {
            this.leafIndex = leafIndex;
            this.children = children;
        }
    }

    private static final class Accumulator {
        private Vec3 acceleration = Vec3.ZERO;
        private int acceptedModules;
        private int leafInteractions;
    }

    public static final class Model {
        private final long seed;
        private final int depth;
        private final double totalMass;
        private final double nominalRadius;
        private final double[] contractions;
        private final List<MassPoint> leaves;
        private final Node root;
        private final int massShellCount;

        private Model(long seed, int depth, double totalMass, double nominalRadius,
                      double[] contractions, List<MassPoint> leaves, Node root,
                      int massShellCount) {
            this.seed = seed;
            this.depth = depth;
            this.totalMass = totalMass;
            this.nominalRadius = nominalRadius;
            this.contractions = contractions.clone();
            this.leaves = Collections.unmodifiableList(new ArrayList<MassPoint>(leaves));
            this.root = root;
            this.massShellCount = massShellCount;
        }

        public long seed() { return seed; }
        public int depth() { return depth; }
        public double totalMass() { return totalMass; }
        public double nominalRadius() { return nominalRadius; }
        public int leafCount() { return leaves.size(); }
        public List<MassPoint> leaves() { return leaves; }
        public Vec3 centerOfMass() { return root.centerOfMass; }
        public double boundingRadius() { return root.boundingRadius; }
        public int massShellCount() { return massShellCount; }

        public double similarityDimension() {
            if (depth == 0) return 0.0;
            double denominator = 0.0;
            for (double contraction : contractions) denominator += Math.log(1.0 / contraction);
            return depth * Math.log(CHILDREN_PER_MODULE) / denominator;
        }

        public String contractionString() {
            StringBuilder result = new StringBuilder();
            for (int i = 0; i < contractions.length; i++) {
                if (i > 0) result.append(';');
                result.append(contractions[i]);
            }
            return result.toString();
        }

        /** Radially binned mass density about the computed mass centre. */
        public List<DensityBin> densityProfile(int binCount) {
            if (binCount < 1 || binCount > 512) {
                throw new IllegalArgumentException("binCount must be between 1 and 512");
            }
            double outer = 0.0;
            for (MassPoint leaf : leaves) {
                outer = Math.max(outer,
                        leaf.position().subtract(root.centerOfMass).norm());
            }
            if (outer == 0.0) outer = nominalRadius;
            int[] counts = new int[binCount];
            double[] masses = new double[binCount];
            for (MassPoint leaf : leaves) {
                double radius = leaf.position().subtract(root.centerOfMass).norm();
                int index = Math.min(binCount - 1, (int) (radius / outer * binCount));
                counts[index]++;
                masses[index] += leaf.mass();
            }

            List<DensityBin> bins = new ArrayList<DensityBin>(binCount);
            double cumulative = 0.0;
            for (int i = 0; i < binCount; i++) {
                double inner = outer * i / binCount;
                double outside = outer * (i + 1) / binCount;
                double volume = (4.0 / 3.0) * Math.PI
                        * (outside * outside * outside - inner * inner * inner);
                cumulative += masses[i];
                bins.add(new DensityBin(i, inner, outside, counts[i], masses[i],
                        volume, masses[i] / volume, cumulative));
            }
            return Collections.unmodifiableList(bins);
        }

        /**
         * Barnes-Hut-style module traversal. theta=0 descends to every leaf and
         * therefore matches direct summation; theta>0 may accept a module monopole
         * when boundingRadius / distance < theta.
         */
        public FieldEstimate accelerationAt(Vec3 probe, double gravitationalConstant,
                                            double theta) {
            if (probe == null) throw new IllegalArgumentException("probe is required");
            requirePositive(gravitationalConstant, "gravitationalConstant");
            if (!Double.isFinite(theta) || theta < 0.0 || theta > 1.5) {
                throw new IllegalArgumentException("theta must be finite and in [0, 1.5]");
            }
            Accumulator accumulator = new Accumulator();
            accumulate(root, leaves, probe, gravitationalConstant, theta, accumulator);
            return new FieldEstimate(accumulator.acceleration,
                    accumulator.acceptedModules, accumulator.leafInteractions);
        }
    }

    public static final class DensityBin {
        private final int index;
        private final double innerRadius;
        private final double outerRadius;
        private final int leafCount;
        private final double shellMass;
        private final double shellVolume;
        private final double density;
        private final double cumulativeMass;

        private DensityBin(int index, double innerRadius, double outerRadius,
                           int leafCount, double shellMass, double shellVolume,
                           double density, double cumulativeMass) {
            this.index = index;
            this.innerRadius = innerRadius;
            this.outerRadius = outerRadius;
            this.leafCount = leafCount;
            this.shellMass = shellMass;
            this.shellVolume = shellVolume;
            this.density = density;
            this.cumulativeMass = cumulativeMass;
        }

        public int index() { return index; }
        public double innerRadius() { return innerRadius; }
        public double outerRadius() { return outerRadius; }
        public int leafCount() { return leafCount; }
        public double shellMass() { return shellMass; }
        public double shellVolume() { return shellVolume; }
        public double density() { return density; }
        public double cumulativeMass() { return cumulativeMass; }
    }

    public static final class FieldEstimate {
        private final Vec3 acceleration;
        private final int acceptedModules;
        private final int leafInteractions;

        private FieldEstimate(Vec3 acceleration, int acceptedModules, int leafInteractions) {
            this.acceleration = acceleration;
            this.acceptedModules = acceptedModules;
            this.leafInteractions = leafInteractions;
        }

        public Vec3 acceleration() { return acceleration; }
        public int acceptedModules() { return acceptedModules; }
        public int leafInteractions() { return leafInteractions; }
        public int sourceEvaluations() { return acceptedModules + leafInteractions; }
    }
}
