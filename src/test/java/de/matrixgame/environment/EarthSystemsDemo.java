package de.matrixgame.environment;

/** Synthetic two-surface demonstration; values are MODEL inputs, not field observations. */
public final class EarthSystemsDemo {
    private EarthSystemsDemo() { }

    public static void main(String[] args) {
        double vapourPressure = MoistAir.actualVapourPressurePa(24.0, 55.0);
        System.out.printf("Air: T=%.1f C, RH=%.1f %%, dew point=%.2f C, absolute humidity=%.3f g/m3%n",
                24.0,
                MoistAir.relativeHumidityPercent(24.0, vapourPressure),
                MoistAir.dewPointCFromVapourPressure(vapourPressure),
                1000.0 * MoistAir.absoluteHumidityKgM3(24.0, vapourPressure));

        printSurface("dark surface", 0.12);
        printSurface("bright surface", 0.62);
    }

    private static void printSurface(String label, double albedo) {
        SurfaceState state = new SurfaceState(32.0, 22.0, 2.5, 1_400_000.0);
        SurfaceForcing forcing = new SurfaceForcing(
                720.0, 335.0, 25.0, 101325.0, 48.0, 2.5,
                albedo, 0.96, 12.0, 0.0013, 5.0);
        SurfaceEnergyBalance.Result result = SurfaceEnergyBalance.advance(state, forcing, 1800.0);
        System.out.printf(
                "%s: albedo=%.2f, absorbed SW=%.1f W/m2, net flux=%.1f W/m2, "
                        + "T_next=%.3f C, evaporation=%.5f mm/30min, energy residual=%.3g J/m2%n",
                label, albedo, result.getAbsorbedShortwaveWm2(), result.getNetEnergyFluxWm2(),
                result.getNextState().getSurfaceTemperatureC(), result.getEvaporationMmWaterEquivalent(),
                result.getEnergyResidualJm2());
    }
}
