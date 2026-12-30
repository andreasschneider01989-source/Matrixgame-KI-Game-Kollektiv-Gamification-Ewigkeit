package de.matrixgame.gravity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Equal-mass comparison of candidate 3D module geometries.
 *
 * Every candidate is centred and scaled to the same unit bounding radius.
 * Its total source mass is one model unit. Exterior fields are compared with
 * the monopole at the same centre of mass, over deterministic probe directions
 * and several rigid orientations. This is a geometry experiment, not a claim
 * that any candidate is a universal physical structure.
 */
public final class GravityGeometryCandidateAudit {
    private static final double[] RADII = {1.5, 2.0, 3.0, 5.0};
    private static final int PROBE_DIRECTIONS = 256;
    private static final Rotation[] ROTATIONS = createRotations();

    private GravityGeometryCandidateAudit() { }

    public static List<CandidateSummary> measureCandidates() {
        List<Candidate> candidates = Arrays.asList(
                new Candidate("six-axes", sixAxes()),
                new Candidate("eight-corners", eightCorners()),
                new Candidate("icosahedral-12", GravityFractalModuleLab.icosahedralDirectionsForAudit()),
                new Candidate("27-grid-core", cubicGrid27()),
                new Candidate("51-grid-plus-shell", GravityLab51Scenario.moduleOffsets(1.0)));
        List<Vec3> probes = fibonacciDirections(PROBE_DIRECTIONS);
        List<CandidateSummary> summaries = new ArrayList<CandidateSummary>();
        for (Candidate candidate : candidates) {
            summaries.add(measure(candidate, probes));
        }
        return Collections.unmodifiableList(summaries);
    }

    private static CandidateSummary measure(Candidate candidate, List<Vec3> probes) {
        List<Vec3> points = normalizeToUnitRadius(candidate.points);
        Vec3 centroid = Vec3.ZERO;
        double[][] second = new double[3][3];
        double pure4 = 0.0;
        double mixed4 = 0.0;
        double pure6 = 0.0;
        double mixed6 = 0.0;
        for (Vec3 point : points) {
            centroid = centroid.add(point);
            double[] v = {point.x(), point.y(), point.z()};
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) second[i][j] += v[i] * v[j];
            }
            pure4 += Math.pow(point.x(), 4);
            mixed4 += point.x() * point.x() * point.y() * point.y();
            pure6 += Math.pow(point.x(), 6);
            mixed6 += Math.pow(point.x(), 4) * point.y() * point.y();
        }
        int count = points.size();
        centroid = centroid.scale(1.0 / count);
        double trace = second[0][0] + second[1][1] + second[2][2];
        double secondResidualSquared = 0.0;
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                double target = i == j ? 1.0 / 3.0 : 0.0;
                double residual = second[i][j] / trace - target;
                secondResidualSquared += residual * residual;
            }
        }
        double fourthRatio = mixed4 == 0.0 ? Double.POSITIVE_INFINITY : pure4 / mixed4;
        double sixthRatio = mixed6 == 0.0 ? Double.POSITIVE_INFINITY : pure6 / mixed6;

        double[] rmsErrors = new double[RADII.length];
        double[] maxErrors = new double[RADII.length];
        for (int radiusIndex = 0; radiusIndex < RADII.length; radiusIndex++) {
            double radius = RADII[radiusIndex];
            double squaredErrorSum = 0.0;
            double maximumError = 0.0;
            long samples = 0L;
            for (Rotation rotation : ROTATIONS) {
                List<Vec3> rotated = new ArrayList<Vec3>(points.size());
                for (Vec3 point : points) rotated.add(rotation.apply(point));
                for (Vec3 direction : probes) {
                    Vec3 probe = direction.scale(radius);
                    Vec3 exact = Vec3.ZERO;
                    for (Vec3 source : rotated) {
                        Vec3 displacement = probe.subtract(source);
                        double distanceSquared = displacement.normSquared();
                        double inverseCube = 1.0 / (distanceSquared * Math.sqrt(distanceSquared));
                        exact = exact.subtract(displacement.scale(inverseCube / count));
                    }
                    Vec3 monopole = probe.scale(-1.0 / (radius * radius * radius));
                    double relativeError = exact.subtract(monopole).norm() / monopole.norm();
                    squaredErrorSum += relativeError * relativeError;
                    maximumError = Math.max(maximumError, relativeError);
                    samples++;
                }
            }
            rmsErrors[radiusIndex] = Math.sqrt(squaredErrorSum / samples);
            maxErrors[radiusIndex] = maximumError;
        }
        return new CandidateSummary(candidate.name, count, centroid.norm(),
                Math.sqrt(secondResidualSquared), fourthRatio, sixthRatio,
                rmsErrors, maxErrors);
    }

    private static List<Vec3> sixAxes() {
        return Arrays.asList(
                new Vec3(1, 0, 0), new Vec3(-1, 0, 0),
                new Vec3(0, 1, 0), new Vec3(0, -1, 0),
                new Vec3(0, 0, 1), new Vec3(0, 0, -1));
    }

    private static List<Vec3> eightCorners() {
        List<Vec3> points = new ArrayList<Vec3>(8);
        for (int x : new int[] {-1, 1}) {
            for (int y : new int[] {-1, 1}) {
                for (int z : new int[] {-1, 1}) points.add(new Vec3(x, y, z));
            }
        }
        return points;
    }

    private static List<Vec3> cubicGrid27() {
        List<Vec3> points = new ArrayList<Vec3>(27);
        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -1; z <= 1; z++) points.add(new Vec3(x, y, z));
            }
        }
        return points;
    }

    private static List<Vec3> normalizeToUnitRadius(List<Vec3> source) {
        if (source == null || source.isEmpty()) {
            throw new IllegalArgumentException("candidate must contain points");
        }
        double radius = 0.0;
        for (Vec3 point : source) radius = Math.max(radius, point.norm());
        if (!Double.isFinite(radius) || radius <= 0.0) {
            throw new IllegalArgumentException("candidate must have a positive finite radius");
        }
        List<Vec3> result = new ArrayList<Vec3>(source.size());
        for (Vec3 point : source) result.add(point.scale(1.0 / radius));
        return result;
    }

    private static List<Vec3> fibonacciDirections(int count) {
        List<Vec3> result = new ArrayList<Vec3>(count);
        double goldenAngle = Math.PI * (3.0 - Math.sqrt(5.0));
        for (int i = 0; i < count; i++) {
            double z = 1.0 - 2.0 * (i + 0.5) / count;
            double azimuth = i * goldenAngle;
            double radial = Math.sqrt(1.0 - z * z);
            result.add(new Vec3(radial * Math.cos(azimuth),
                    radial * Math.sin(azimuth), z));
        }
        return result;
    }

    private static Rotation[] createRotations() {
        return new Rotation[] {
            new Rotation(new Vec3(1, 0, 0), 0.0),
            new Rotation(new Vec3(1, 2, 3), 0.618),
            new Rotation(new Vec3(2, -1, 1), 1.117),
            new Rotation(new Vec3(-1, 3, 2), 2.019),
            new Rotation(new Vec3(1, 1, 1), Math.PI / 3.0),
            new Rotation(new Vec3(1, -1, 0), Math.PI / 2.0)
        };
    }

    public static final class CandidateSummary {
        private final String name;
        private final int pointCount;
        private final double centroidResidual;
        private final double secondMomentIsotropyResidual;
        private final double fourthMomentRatio;
        private final double sixthMomentRatio;
        private final double[] rmsFieldErrors;
        private final double[] maximumFieldErrors;

        private CandidateSummary(String name, int pointCount, double centroidResidual,
                                 double secondMomentIsotropyResidual, double fourthMomentRatio,
                                 double sixthMomentRatio, double[] rmsFieldErrors,
                                 double[] maximumFieldErrors) {
            this.name = name;
            this.pointCount = pointCount;
            this.centroidResidual = centroidResidual;
            this.secondMomentIsotropyResidual = secondMomentIsotropyResidual;
            this.fourthMomentRatio = fourthMomentRatio;
            this.sixthMomentRatio = sixthMomentRatio;
            this.rmsFieldErrors = rmsFieldErrors.clone();
            this.maximumFieldErrors = maximumFieldErrors.clone();
        }

        public String name() { return name; }
        public int pointCount() { return pointCount; }
        public double centroidResidual() { return centroidResidual; }
        public double secondMomentIsotropyResidual() { return secondMomentIsotropyResidual; }
        public double fourthMomentRatio() { return fourthMomentRatio; }
        public double sixthMomentRatio() { return sixthMomentRatio; }
        public double radiusFactor(int index) { return RADII[index]; }
        public double rmsFieldError(int index) { return rmsFieldErrors[index]; }
        public double maximumFieldError(int index) { return maximumFieldErrors[index]; }

        public String toReport() {
            StringBuilder out = new StringBuilder();
            out.append(name).append(" N=").append(pointCount)
                    .append(" COM=").append(format(centroidResidual))
                    .append(" secondIso=").append(format(secondMomentIsotropyResidual))
                    .append(" M4ratio=").append(format(fourthMomentRatio))
                    .append(" M6ratio=").append(format(sixthMomentRatio)).append('\n');
            for (int i = 0; i < RADII.length; i++) {
                out.append(String.format(java.util.Locale.ROOT,
                        "  r/R=%.1f rmsFieldError=%.8g maxFieldError=%.8g%n",
                        RADII[i], rmsFieldErrors[i], maximumFieldErrors[i]));
            }
            return out.toString();
        }

        private static String format(double value) {
            return Double.isInfinite(value) ? "infinity"
                    : String.format(java.util.Locale.ROOT, "%.8g", value);
        }
    }

    private static final class Candidate {
        private final String name;
        private final List<Vec3> points;

        private Candidate(String name, List<Vec3> points) {
            this.name = name;
            this.points = points;
        }
    }

    private static final class Rotation {
        private final Vec3 axis;
        private final double cosine;
        private final double sine;

        private Rotation(Vec3 axis, double angle) {
            this.axis = axis.scale(1.0 / axis.norm());
            this.cosine = Math.cos(angle);
            this.sine = Math.sin(angle);
        }

        private Vec3 apply(Vec3 value) {
            return value.scale(cosine)
                    .add(axis.cross(value).scale(sine))
                    .add(axis.scale(axis.dot(value) * (1.0 - cosine)));
        }
    }

    public static void main(String[] args) {
        System.out.println("Equal-mass geometry candidates; unit support radius, unit total mass.");
        System.out.println("Far-field errors are measured against the same centre-of-mass monopole.");
        for (CandidateSummary summary : measureCandidates()) {
            System.out.print(summary.toReport());
        }
    }
}
