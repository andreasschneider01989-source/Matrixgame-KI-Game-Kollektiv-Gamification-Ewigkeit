package de.matrixgame.environment;

/** Immutable local land-surface state for one tile. */
public final class SurfaceState {
    private final double surfaceTemperatureC;
    private final double subsurfaceTemperatureC;
    private final double availableLiquidWaterKgM2;
    private final double arealHeatCapacityJm2K;

    public SurfaceState(
            double surfaceTemperatureC,
            double subsurfaceTemperatureC,
            double availableLiquidWaterKgM2,
            double arealHeatCapacityJm2K) {
        MoistAir.requireRange(surfaceTemperatureC, -45.0, 60.0, "surfaceTemperatureC");
        MoistAir.requireRange(subsurfaceTemperatureC, -45.0, 60.0, "subsurfaceTemperatureC");
        MoistAir.requirePositive(availableLiquidWaterKgM2, "availableLiquidWaterKgM2", true);
        MoistAir.requirePositive(arealHeatCapacityJm2K, "arealHeatCapacityJm2K", false);
        this.surfaceTemperatureC = surfaceTemperatureC;
        this.subsurfaceTemperatureC = subsurfaceTemperatureC;
        this.availableLiquidWaterKgM2 = availableLiquidWaterKgM2;
        this.arealHeatCapacityJm2K = arealHeatCapacityJm2K;
    }

    public double getSurfaceTemperatureC() { return surfaceTemperatureC; }
    public double getSubsurfaceTemperatureC() { return subsurfaceTemperatureC; }
    public double getAvailableLiquidWaterKgM2() { return availableLiquidWaterKgM2; }
    public double getArealHeatCapacityJm2K() { return arealHeatCapacityJm2K; }
}
