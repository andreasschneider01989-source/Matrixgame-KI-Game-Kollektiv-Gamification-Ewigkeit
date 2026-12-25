package matrixgame.learning;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Gaussian elimination with partial pivoting for m equations and n variables. */
public final class LinearSystemSolver {
    private static final double EPS = 1.0e-10;
    private LinearSystemSolver() { }
    public enum Status { UNIQUE, INFINITE, NONE }

    public static final class Result {
        private final Status status;
        private final int rank, variableCount;
        private final double[] particularSolution;
        private final List<double[]> nullspaceBasis;
        private Result(Status status, int rank, int variableCount, double[] particular, List<double[]> basis) {
            this.status = status; this.rank = rank; this.variableCount = variableCount;
            this.particularSolution = particular.clone();
            List<double[]> copy = new ArrayList<>();
            for (double[] vector : basis) copy.add(vector.clone());
            this.nullspaceBasis = List.copyOf(copy);
        }
        public Status status() { return status; }
        public int rank() { return rank; }
        public int variableCount() { return variableCount; }
        public double[] particularSolution() { return particularSolution.clone(); }
        public List<double[]> nullspaceBasis() {
            List<double[]> copy = new ArrayList<>();
            for (double[] vector : nullspaceBasis) copy.add(vector.clone());
            return List.copyOf(copy);
        }
        public String summary() {
            return switch (status) {
                case UNIQUE -> "Eindeutige Loesung; Rang " + rank + ". " + Arrays.toString(particularSolution);
                case INFINITE -> "Unendlich viele Loesungen; Rang " + rank + " bei " + variableCount
                        + " Variablen; freie Parameter: " + (variableCount - rank)
                        + ". Partikulaere Loesung: " + Arrays.toString(particularSolution);
                case NONE -> "Widerspruch: Das Gleichungssystem ist nicht loesbar.";
            };
        }
    }

    /** augmented has n coefficient columns plus one right-hand-side column. */
    public static Result solve(double[][] augmented, int variables) {
        if (augmented == null || augmented.length == 0) throw new IllegalArgumentException("At least one equation is required");
        if (variables <= 0) throw new IllegalArgumentException("At least one variable is required");
        int rows = augmented.length;
        double[][] a = new double[rows][variables + 1];
        for (int r = 0; r < rows; r++) {
            if (augmented[r] == null || augmented[r].length != variables + 1)
                throw new IllegalArgumentException("Each row needs n coefficients plus RHS");
            for (int c = 0; c <= variables; c++) {
                if (!Double.isFinite(augmented[r][c])) throw new IllegalArgumentException("Coefficients must be finite");
                a[r][c] = augmented[r][c];
            }
        }

        int pivotRow = 0;
        List<Integer> pivots = new ArrayList<>();
        for (int col = 0; col < variables && pivotRow < rows; col++) {
            int best = pivotRow;
            for (int r = pivotRow + 1; r < rows; r++)
                if (Math.abs(a[r][col]) > Math.abs(a[best][col])) best = r;
            if (Math.abs(a[best][col]) < EPS) continue;
            double[] swap = a[pivotRow]; a[pivotRow] = a[best]; a[best] = swap;
            double pivot = a[pivotRow][col];
            for (int c = col; c <= variables; c++) a[pivotRow][c] /= pivot;
            for (int r = 0; r < rows; r++) {
                if (r == pivotRow) continue;
                double factor = a[r][col];
                if (Math.abs(factor) < EPS) continue;
                for (int c = col; c <= variables; c++) a[r][c] -= factor * a[pivotRow][c];
            }
            pivots.add(col); pivotRow++;
        }

        int rank = pivots.size();
        for (int r = 0; r < rows; r++) {
            boolean zero = true;
            for (int c = 0; c < variables; c++) if (Math.abs(a[r][c]) >= EPS) { zero = false; break; }
            if (zero && Math.abs(a[r][variables]) >= EPS)
                return new Result(Status.NONE, rank, variables, new double[variables], List.of());
        }

        double[] particular = new double[variables];
        for (int r = 0; r < rank; r++) particular[pivots.get(r)] = clean(a[r][variables]);
        if (rank == variables) return new Result(Status.UNIQUE, rank, variables, particular, List.of());

        boolean[] isPivot = new boolean[variables];
        for (int col : pivots) isPivot[col] = true;
        List<double[]> basis = new ArrayList<>();
        for (int free = 0; free < variables; free++) {
            if (isPivot[free]) continue;
            double[] vector = new double[variables]; vector[free] = 1.0;
            for (int r = 0; r < rank; r++) vector[pivots.get(r)] = clean(-a[r][free]);
            basis.add(vector);
        }
        return new Result(Status.INFINITE, rank, variables, particular, basis);
    }

    public static boolean satisfies(double[][] augmented, int variables, double[] solution, double tolerance) {
        if (solution == null || solution.length != variables || tolerance < 0 || !Double.isFinite(tolerance))
            throw new IllegalArgumentException("Invalid solution or tolerance");
        for (double[] row : augmented) {
            if (row.length != variables + 1) return false;
            double left = 0.0;
            for (int c = 0; c < variables; c++) left += row[c] * solution[c];
            if (Math.abs(left - row[variables]) > tolerance) return false;
        }
        return true;
    }
    private static double clean(double value) { return Math.abs(value) < EPS ? 0.0 : value; }
}
