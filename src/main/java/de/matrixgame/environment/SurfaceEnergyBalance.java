package de.matrixgame.environment;

/**
 * One explicit local land-surface energy and evaporation step.
 *
 * <p>Positive outgoing fluxes are losses from the surface. The energy equation is
 * R_net = C_A * dT/dt, with shortwave absorption, net longwave loss, sensible heat,
 * latent heat and ground heat represented separately.</p>
 *
 * <p>Evaporation uses a bulk-aerodynamic moisture-transfer approximation. Its
 * transfer coefficient is an explicit MODEL parameter, not inferred from colour
 * or guessed from a material label. Water availability caps the evaporation.</p>
 */
public final class SurfaceEnergyBalance {
    public static final double STEFAN_BOLTZMANN_WM2K4 = 5.670374419e-8;
    public static final double LATENT_HEAT_VAPORIZATION_JKG = 2.45e6;
    public static final double MAX_STEP_SECONDS = 3600.0;

    private SurfaceEnergyBalance() {
        // Utility class.
    }

    public static Result advance(SurfaceState state, SurfaceForcing forcing, double durationSeconds) {
        if (state == null || forcing == null) {
            throw new IllegalArgumentException("state and forcing must not be null.");
        }
        MoistAir.requireRange(durationSeconds, 0.001, MAX_STEP_SECONDS, "durationSeconds");

        double surfaceTemperatureK = MoistAir.toKelvin(state.getSurfaceTemperatureC());
        double airVapourPressurePa = MoistAir.actualVapourPressurePa(
                forcing.getAirTemperatureC(), forcing.getRelativeHumidityPercent());
        double airDensityKgM3 = MoistAir.moistAirDensityKgM3(
                forcing.getAirTemperatureC(), forcing.getAirPressurePa(), airVapourPressurePa);
        double airSpecificHumidity = MoistAir.specificHumidityKgKg(
                forcing.getAirPressurePa(), airVapourPressurePa);
        double saturationAtSurfacePa = MoistAir.saturationVapourPressureOverWaterPa(
                state.getSurfaceTemperatureC());
        if (saturationAtSurfacePa >= forcing.getAirPressurePa()) {
            throw new IllegalArgumentException("Surface saturation pressure must be below atmospheric pressure.");
        }
        double saturatedSurfaceSpecificHumidity = MoistAir.specificHumidityKgKg(
                forcing.getAirPressurePa(), saturationAtSurfacePa);

        double absorbedShortwaveWm2 = forcing.getShortwaveDownWm2()
                * (1.0 - forcing.getShortwaveAlbedo());
        double absorbedLongwaveWm2 = forcing.getThermalEmissivity() * forcing.getLongwaveDownWm2();
        double emittedLongwaveWm2 = forcing.getThermalEmissivity()
                * STEFAN_BOLTZMANN_WM2K4 * Math.pow(surfaceTemperatureK, 4.0);
        double netLongwaveLossWm2 = emittedLongwaveWm2 - absorbedLongwaveWm2;
        double sensibleHeatLossWm2 = forcing.getSensibleHeatTransferWm2K()
                * (state.getSurfaceTemperatureC() - forcing.getAirTemperatureC());
        double groundHeatLossWm2 = forcing.getGroundHeatTransferWm2K()
                * (state.getSurfaceTemperatureC() - state.getSubsurfaceTemperatureC());

        double humidityGradient = Math.max(0.0, saturatedSurfaceSpecificHumidity - airSpecificHumidity);
        double potentialEvaporationFluxKgM2s = airDensityKgM3
                * forcing.getMoistureTransferCoefficient()
                * forcing.getWindSpeedMps()
                * humidityGradient;
        double availableWaterFluxKgM2s = state.getAvailableLiquidWaterKgM2() / durationSeconds;
        double actualEvaporationFluxKgM2s = Math.min(
                potentialEvaporationFluxKgM2s, availableWaterFluxKgM2s);
        double evaporationKgM2 = actualEvaporationFluxKgM2s * durationSeconds;
        double latentHeatLossWm2 = LATENT_HEAT_VAPORIZATION_JKG * actualEvaporationFluxKgM2s;

        double netEnergyFluxWm2 = absorbedShortwaveWm2
                - netLongwaveLossWm2
                - sensibleHeatLossWm2
                - latentHeatLossWm2
                - groundHeatLossWm2;
        double storedEnergyChangeJm2 = netEnergyFluxWm2 * durationSeconds;
        double temperatureChangeK = storedEnergyChangeJm2 / state.getArealHeatCapacityJm2K();
        double nextTemperatureC = state.getSurfaceTemperatureC() + temperatureChangeK;
        if (!Double.isFinite(nextTemperatureC) || nextTemperatureC < -45.0 || nextTemperatureC > 60.0) {
            throw new IllegalArgumentException("The proposed explicit step leaves the supported surface-temperature range.");
        }
        double nextWaterKgM2 = Math.max(0.0, state.getAvailableLiquidWaterKgM2() - evaporationKgM2);
        SurfaceState nextState = new SurfaceState(
                nextTemperatureC,
                state.getSubsurfaceTemperatureC(),
                nextWaterKgM2,
                state.getArealHeatCapacityJm2K());
        double energyResidualJm2 = netEnergyFluxWm2 * durationSeconds
                - state.getArealHeatCapacityJm2K() * (nextTemperatureC - state.getSurfaceTemperatureC());

        return new Result(
                nextState,
                absorbedShortwaveWm2,
                netLongwaveLossWm2,
                sensibleHeatLossWm2,
                latentHeatLossWm2,
                groundHeatLossWm2,
                actualEvaporationFluxKgM2s,
                evaporationKgM2,
                netEnergyFluxWm2,
                energyResidualJm2);
    }

    /** Immutable diagnostics and next surface state for one local model step. */
    public static final class Result {
        private final SurfaceState nextState;
        private final double absorbedShortwaveWm2;
        private final double netLongwaveLossWm2;
        private final double sensibleHeatLossWm2;
        private final double latentHeatLossWm2;
        private final double groundHeatLossWm2;
        private final double evaporationFluxKgM2s;
        private final double evaporationKgM2;
        private final double netEnergyFluxWm2;
        private final double energyResidualJm2;

        private Result(
                SurfaceState nextState,
                double absorbedShortwaveWm2,
                double netLongwaveLossWm2,
                double sensibleHeatLossWm2,
                double latentHeatLossWm2,
                double groundHeatLossWm2,
                double evaporationFluxKgM2s,
                double evaporationKgM2,
                double netEnergyFluxWm2,
                double energyResidualJm2) {
            this.nextState = nextState;
            this.absorbedShortwaveWm2 = absorbedShortwaveWm2;
            this.netLongwaveLossWm2 = netLongwaveLossWm2;
            this.sensibleHeatLossWm2 = sensibleHeatLossWm2;
            this.latentHeatLossWm2 = latentHeatLossWm2;
            this.groundHeatLossWm2 = groundHeatLossWm2;
            this.evaporationFluxKgM2s = evaporationFluxKgM2s;
            this.evaporationKgM2 = evaporationKgM2;
            this.netEnergyFluxWm2 = netEnergyFluxWm2;
            this.energyResidualJm2 = energyResidualJm2;
        }

        public SurfaceState getNextState() { return nextState; }
        public double getAbsorbedShortwaveWm2() { return absorbedShortwaveWm2; }
        public double getNetLongwaveLossWm2() { return netLongwaveLossWm2; }
        public double getSensibleHeatLossWm2() { return sensibleHeatLossWm2; }
        public double getLatentHeatLossWm2() { return latentHeatLossWm2; }
        public double getGroundHeatLossWm2() { return groundHeatLossWm2; }
        public double getEvaporationFluxKgM2s() { return evaporationFluxKgM2s; }
        public double getEvaporationKgM2() { return evaporationKgM2; }
        /** 1 kg/m^2 liquid water is numerically 1 mm water-equivalent depth. */
        public double getEvaporationMmWaterEquivalent() { return evaporationKgM2; }
        public double getNetEnergyFluxWm2() { return netEnergyFluxWm2; }
        public double getEnergyResidualJm2() { return energyResidualJm2; }
    }
}
