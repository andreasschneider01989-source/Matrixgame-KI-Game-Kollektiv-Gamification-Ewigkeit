package matrixgame.physics;

/** Console baseline for comparing radial-flux falloff across spatial dimensions. */
public final class GravityLawDemo {
    private GravityLawDemo() {}

    public static void main(String[] args) {
        System.out.println("Conditional radial-flux baseline (doubling distance)");
        for (int dimensions = 2; dimensions <= 4; dimensions++) {
            double ratio = GravityLawBaseline.radialFluxRelativeIntensity(dimensions, 2.0);
            System.out.printf("d=%d: I(2r)/I(r)=%.6f; exponent=1-d=%d%n",
                    dimensions, ratio, 1 - dimensions);
        }
        System.out.printf("Cube cell counts: 2^3=%d, 3^3=%d%n",
                GravityLawBaseline.cubeCellCount(2), GravityLawBaseline.cubeCellCount(3));
        System.out.println("Assumptions: Euclidean space, spherical symmetry, conserved radial flux.");
        System.out.println("Cell counts are combinatorics; they do not establish a physical mass ratio.");
    }
}
