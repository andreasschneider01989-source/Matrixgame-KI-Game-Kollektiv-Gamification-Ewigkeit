package de.matrixgame.environment;

/** Dependency-free deterministic checks for the Earth Systems Lab primitives. */
public final class EarthSystemsSelfTest {
    private static int passed;

    private EarthSystemsSelfTest() { }

    public static void main(String[] args) {
        testSaturationVapourPressureAtTwentyCelsius();
        testIceAndWaterPhaseAgreeAtFreezingPoint();
        testRelativeHumidityAndDewPointRoundTrip();
        testAbsoluteHumidityAndSpecificHumidity();
        testMoistAirDensityIsLessThanDryAirAtSameTemperatureAndPressure();
        testCoolingBelowDewPointProducesCondensate();
        testCoolingAboveDewPointDoesNotProduceCondensate();
        testHigherAlbedoAbsorbsLessShortwaveEnergy();
        testEnergyBudgetClosesAndEvaporationReducesWater();
        testEvaporationCannotExceedAvailableWater();
        testZeroWindSuppressesBulkEvaporation();
        testRepeatStepIsDeterministic();
        testInvalidHumidityAndStepInputsAreRejected();
        System.out.println("Earth Systems Lab self-tests: " + passed + " passed.");
    }

    private static void testSaturationVapourPressureAtTwentyCelsius() {
        double value = MoistAir.saturationVapourPressureOverWaterPa(20.0);
        near(value, 2332.6, 0.2, "saturation vapour pressure at 20 C");
        pass();
    }

    private static void testIceAndWaterPhaseAgreeAtFreezingPoint() {
        near(MoistAir.saturationVapourPressureOverWaterPa(0.0),
                MoistAir.saturationVapourPressureOverIcePa(0.0), 0.01, "phase boundary at 0 C");
        pass();
    }

    private static void testRelativeHumidityAndDewPointRoundTrip() {
        double vapourPressure = MoistAir.actualVapourPressurePa(20.0, 50.0);
        double relativeHumidity = MoistAir.relativeHumidityPercent(20.0, vapourPressure);
        double dewPoint = MoistAir.dewPointCFromVapourPressure(vapourPressure);
        near(relativeHumidity, 50.0, 1e-10, "relative humidity round trip");
        near(dewPoint, 9.26, 0.08, "dew point at 20 C and 50 percent RH");
        pass();
    }

    private static void testAbsoluteHumidityAndSpecificHumidity() {
        double vapourPressure = MoistAir.actualVapourPressurePa(20.0, 50.0);
        double absolute = MoistAir.absoluteHumidityKgM3(20.0, vapourPressure);
        double specific = MoistAir.specificHumidityKgKg(101325.0, vapourPressure);
        near(absolute, 0.00864, 0.00005, "absolute humidity");
        if (!(specific > 0.0 && specific < 0.02)) fail("specific humidity bounds");
        pass();
    }

    private static void testMoistAirDensityIsLessThanDryAirAtSameTemperatureAndPressure() {
        double vapourPressure = MoistAir.actualVapourPressurePa(25.0, 60.0);
        double moist = MoistAir.moistAirDensityKgM3(25.0, 101325.0, vapourPressure);
        double dry = MoistAir.moistAirDensityKgM3(25.0, 101325.0, 0.0);
        if (!(moist < dry && moist > 1.0)) fail("moist-air density ordering");
        pass();
    }

    private static void testCoolingBelowDewPointProducesCondensate() {
        double condensate = MoistAir.condensateOnCoolingKgM3(20.0, 80.0, 5.0);
        if (!(condensate > 0.0)) fail("cooling below dew point should condense water");
        pass();
    }

    private static void testCoolingAboveDewPointDoesNotProduceCondensate() {
        double condensate = MoistAir.condensateOnCoolingKgM3(20.0, 30.0, 18.0);
        near(condensate, 0.0, 1e-12, "no condensation above dew point");
        pass();
    }

    private static void testHigherAlbedoAbsorbsLessShortwaveEnergy() {
        SurfaceEnergyBalance.Result dark = runSurfaceStep(0.10, 10.0, 2.0, 0.01, 3600.0);
        SurfaceEnergyBalance.Result bright = runSurfaceStep(0.60, 10.0, 2.0, 0.01, 3600.0);
        if (!(dark.getAbsorbedShortwaveWm2() > bright.getAbsorbedShortwaveWm2())) {
            fail("higher albedo must reduce absorbed shortwave radiation");
        }
        pass();
    }

    private static void testEnergyBudgetClosesAndEvaporationReducesWater() {
        SurfaceState before = new SurfaceState(35.0, 20.0, 2.0, 1_500_000.0);
        SurfaceEnergyBalance.Result result = SurfaceEnergyBalance.advance(before, forcing(0.18, 2.0, 15.0), 1800.0);
        near(result.getEnergyResidualJm2(), 0.0, 1e-7, "surface energy residual");
        if (!(result.getEvaporationKgM2() > 0.0)) fail("expected positive evaporation");
        if (!(result.getNextState().getAvailableLiquidWaterKgM2() < before.getAvailableLiquidWaterKgM2())) {
            fail("evaporation should reduce available surface water");
        }
        near(result.getEvaporationKgM2(), result.getEvaporationMmWaterEquivalent(), 0.0,
                "kg/m2 to mm water-equivalent conversion");
        pass();
    }

    private static void testEvaporationCannotExceedAvailableWater() {
        SurfaceState dry = new SurfaceState(45.0, 20.0, 0.00001, 1_000_000.0);
        SurfaceEnergyBalance.Result result = SurfaceEnergyBalance.advance(dry, forcing(0.12, 4.0, 10.0), 3600.0);
        if (result.getEvaporationKgM2() > dry.getAvailableLiquidWaterKgM2() + 1e-12) {
            fail("evaporation exceeded available water");
        }
        near(result.getNextState().getAvailableLiquidWaterKgM2(), 0.0, 1e-12, "remaining surface water");
        pass();
    }

    private static void testZeroWindSuppressesBulkEvaporation() {
        SurfaceEnergyBalance.Result still = runSurfaceStep(0.2, 0.0, 10.0, 0.1, 1800.0);
        near(still.getEvaporationKgM2(), 0.0, 1e-15, "zero-wind evaporation");
        pass();
    }

    private static void testRepeatStepIsDeterministic() {
        SurfaceEnergyBalance.Result first = runSurfaceStep(0.2, 2.0, 10.0, 0.1, 1800.0);
        SurfaceEnergyBalance.Result second = runSurfaceStep(0.2, 2.0, 10.0, 0.1, 1800.0);
        near(first.getNextState().getSurfaceTemperatureC(),
                second.getNextState().getSurfaceTemperatureC(), 0.0, "deterministic temperature");
        near(first.getEvaporationKgM2(), second.getEvaporationKgM2(), 0.0, "deterministic evaporation");
        pass();
    }

    private static void testInvalidHumidityAndStepInputsAreRejected() {
        expectIllegalArgument(() -> MoistAir.actualVapourPressurePa(20.0, 120.0));
        expectIllegalArgument(() -> MoistAir.mixingRatioKgKgDryAir(100000.0, 100000.0));
        expectIllegalArgument(() -> runSurfaceStep(0.2, 2.0, 10.0, 0.1, 7200.0));
        pass();
    }

    private static SurfaceEnergyBalance.Result runSurfaceStep(
            double albedo, double windSpeed, double sensibleCoefficient,
            double moistureCoefficient, double durationSeconds) {
        return SurfaceEnergyBalance.advance(
                new SurfaceState(30.0, 20.0, 3.0, 1_200_000.0),
                new SurfaceForcing(700.0, 330.0, 24.0, 101325.0, 45.0, windSpeed,
                        albedo, 0.96, sensibleCoefficient, moistureCoefficient, 5.0),
                durationSeconds);
    }

    private static SurfaceForcing forcing(double albedo, double wind, double sensible) {
        return new SurfaceForcing(700.0, 330.0, 24.0, 101325.0, 45.0, wind,
                albedo, 0.96, sensible, 0.0013, 5.0);
    }

    private static void near(double actual, double expected, double tolerance, String label) {
        if (!Double.isFinite(actual) || Math.abs(actual - expected) > tolerance) {
            fail(label + ": expected " + expected + " ± " + tolerance + ", got " + actual);
        }
    }

    private static void expectIllegalArgument(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException expected) {
            return;
        }
        fail("expected IllegalArgumentException");
    }

    private static void pass() { passed++; }

    private static void fail(String message) { throw new AssertionError(message); }
}
