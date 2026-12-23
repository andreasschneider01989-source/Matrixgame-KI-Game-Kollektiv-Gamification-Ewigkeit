package matrixgame.physics;

public final class GravityLawSelfCheck {
    private static int passed;
    private GravityLawSelfCheck() {}

    public static void main(String[] args) {
        check("3D constant-flux baseline gives inverse square", close(
                GravityLawBaseline.radialFluxRelativeIntensity(3, 2.0), 0.25));
        check("2D baseline has inverse first-power falloff", close(
                GravityLawBaseline.radialFluxRelativeIntensity(2, 2.0), 0.5));
        check("4D baseline has inverse third-power falloff", close(
                GravityLawBaseline.radialFluxRelativeIntensity(4, 2.0), 0.125));
        check("distance ratio 1 leaves normalized intensity unchanged", close(
                GravityLawBaseline.radialFluxRelativeIntensity(3, 1.0), 1.0));
        check("two subdivisions on each cube axis give eight cells", GravityLawBaseline.cubeCellCount(2) == 8);
        check("three subdivisions on each cube axis give 27 cells", GravityLawBaseline.cubeCellCount(3) == 27);
        expect("dimension below two is rejected", IllegalArgumentException.class,
                () -> GravityLawBaseline.radialFluxRelativeIntensity(1, 2.0));
        expect("invalid radius ratio is rejected", IllegalArgumentException.class,
                () -> GravityLawBaseline.radialFluxRelativeIntensity(3, 0.0));
        System.out.println(passed + " Gravity baseline checks passed.");
    }

    private static void check(String name, boolean value) {
        if (!value) throw new AssertionError("FAIL " + name);
        passed++;
        System.out.println("PASS " + name);
    }
    private static void expect(String name, Class<? extends Throwable> type, Runnable action) {
        try {
            action.run();
        } catch (Throwable ex) {
            if (type.isInstance(ex)) { passed++; System.out.println("PASS " + name); return; }
            throw new AssertionError("FAIL " + name + ": " + ex, ex);
        }
        throw new AssertionError("FAIL " + name + ": expected " + type.getSimpleName());
    }
    private static boolean close(double actual, double expected) { return Math.abs(actual - expected) < 1e-12; }
}
