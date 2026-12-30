package de.matrixgame.gravity;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Deterministic audit of the equal-weight 51-point geometry.
 *
 * Reports second moments, fourth moments and radial shell counts.
 * These are properties of the point set only, not a physical density or force law.
 */
public final class GravityLab51GeometryAudit {
    private GravityLab51GeometryAudit() { }

    public static Summary measure(double cellEdge) {
        List<Vec3> points = GravityLab51Scenario.moduleOffsets(cellEdge);
        double[] sum = new double[3];
        double[][] second = new double[3][3];
        double[] fourthPure = new double[3];
        double[][] fourthMixed = new double[3][3];
        Map<Double, Integer> shells = new TreeMap<Double, Integer>();

        for (Vec3 p : points) {
            double[] v = {p.x(), p.y(), p.z()};
            double r2 = p.normSquared() / (cellEdge * cellEdge);
            shells.put(r2, shells.containsKey(r2) ? shells.get(r2) + 1 : 1);
            for (int i = 0; i < 3; i++) {
                sum[i] += v[i];
                fourthPure[i] += pow4(v[i]);
                for (int j = 0; j < 3; j++) {
                    second[i][j] += v[i] * v[j];
                    if (i != j) fourthMixed[i][j] += v[i] * v[i] * v[j] * v[j];
                }
            }
        }
        return new Summary(points.size(), cellEdge, sum, second, fourthPure, fourthMixed, shells);
    }

    private static double pow4(double x) {
        double x2 = x * x;
        return x2 * x2;
    }

    public static final class Summary {
        private final int pointCount;
        private final double cellEdge;
        private final double[] centroidNumerator;
        private final double[][] secondMoment;
        private final double[] fourthPure;
        private final double[][] fourthMixed;
        private final Map<Double, Integer> radialShellCounts;

        private Summary(int pointCount, double cellEdge, double[] centroidNumerator,
                        double[][] secondMoment, double[] fourthPure,
                        double[][] fourthMixed, Map<Double, Integer> radialShellCounts) {
            this.pointCount = pointCount;
            this.cellEdge = cellEdge;
            this.centroidNumerator = centroidNumerator.clone();
            this.secondMoment = copy(secondMoment);
            this.fourthPure = fourthPure.clone();
            this.fourthMixed = copy(fourthMixed);
            this.radialShellCounts = java.util.Collections.unmodifiableMap(
                    new TreeMap<Double, Integer>(radialShellCounts));
        }

        private static double[][] copy(double[][] source) {
            double[][] result = new double[source.length][];
            for (int i = 0; i < source.length; i++) result[i] = source[i].clone();
            return result;
        }

        public int pointCount() { return pointCount; }
        public double cellEdge() { return cellEdge; }
        public double centroidComponent(int axis) { return centroidNumerator[axis] / pointCount; }
        public double secondMoment(int i, int j) { return secondMoment[i][j]; }
        public double fourthPure(int axis) { return fourthPure[axis]; }
        public double fourthMixed(int i, int j) { return fourthMixed[i][j]; }
        public Map<Double, Integer> radialShellCounts() { return radialShellCounts; }

        /** For a fully rotationally invariant radial point distribution, this equals 3. */
        public double fourthOrderIsotropyRatio() {
            return fourthPure[0] / fourthMixed[0][1];
        }

        /** Zero is required by full rotational invariance at fourth order. */
        public double fourthOrderCubicResidual() {
            return fourthPure[0] - 3.0 * fourthMixed[0][1];
        }

        public double equalVolumeSphereRadius() {
            return GravityLab51Scenario.equalVolumeSphereRadius(cellEdge);
        }

        public String toReport() {
            StringBuilder out = new StringBuilder();
            out.append("Gravity Lab 51-point geometry audit (equal point weights)\n");
            out.append("points=").append(pointCount).append(", cellEdge=").append(cellEdge).append("\n");
            out.append(String.format(java.util.Locale.ROOT,
                    "centroid=(%.12g, %.12g, %.12g)\n",
                    centroidComponent(0), centroidComponent(1), centroidComponent(2)));
            out.append(String.format(java.util.Locale.ROOT,
                    "secondMomentDiag=(%.12g, %.12g, %.12g), offDiag=(%.12g, %.12g, %.12g)\n",
                    secondMoment(0, 0), secondMoment(1, 1), secondMoment(2, 2),
                    secondMoment(0, 1), secondMoment(0, 2), secondMoment(1, 2)));
            out.append("radialShellCounts(r^2/cellEdge^2)=").append(radialShellCounts).append("\n");
            out.append(String.format(java.util.Locale.ROOT,
                    "fourthPure=(%.12g, %.12g, %.12g)\n",
                    fourthPure(0), fourthPure(1), fourthPure(2)));
            out.append(String.format(java.util.Locale.ROOT,
                    "fourthMixed=(%.12g, %.12g, %.12g)\n",
                    fourthMixed(0, 1), fourthMixed(0, 2), fourthMixed(1, 2)));
            out.append(String.format(java.util.Locale.ROOT,
                    "fourthOrderRatio=%.12g (rotationally invariant reference: 3)\n",
                    fourthOrderIsotropyRatio()));
            out.append(String.format(java.util.Locale.ROOT,
                    "fourthOrderCubicResidual=%.12g (rotationally invariant reference: 0)\n",
                    fourthOrderCubicResidual()));
            out.append(String.format(java.util.Locale.ROOT,
                    "equalVolumeSphereRadius=%.12g\n", equalVolumeSphereRadius()));
            out.append("Interpretation: second-moment isotropic; fourth-order cubic anisotropy remains.\n");
            return out.toString();
        }
    }

    public static void main(String[] args) {
        double edge = args.length > 0 ? Double.parseDouble(args[0]) : 1.0;
        System.out.print(measure(edge).toReport());
    }
}
