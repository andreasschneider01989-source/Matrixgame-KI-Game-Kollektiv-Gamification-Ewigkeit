package de.matrixgame.environment;

/** Immutable meteorological and material forcing for one surface-energy step. */
public final class SurfaceForcing {
    private final double shortwaveDownWm2;
    private final double longwaveDownWm2;
    private final double airTemperatureC;
    private final double airPressurePa;
    private final double relativeHumidityPercent;
    private final double windSpeedMps;
    private final double shortwaveAlbedo;
    private final double thermalEmissivity;
    private final double sensibleHeatTransferWm2K;
    private final double moistureTransferCoefficient;
    private final double groundHeatTransferWm2K;

    public SurfaceForcing(
            double shortwaveDownWm2,
            double longwaveDownWm2,
            double airTemperatureC,
            double airPressurePa,
            double relativeHumidityPercent,
            double windSpeedMps,
            double shortwaveAlbedo,
            double thermalEmissivity,
            double sensibleHeatTransferWm2K,
            double moistureTransferCoefficient,
            double groundHeatTransferWm2K) {
        MoistAir.requireRange(shortwaveDownWm2, 0.0, 2000.0, "shortwaveDownWm2");
        MoistAir.requireRange(longwaveDownWm2, 0.0, 1000.0, "longwaveDownWm2");
        MoistAir.requireRange(airTemperatureC, -45.0, 60.0, "airTemperatureC");
        MoistAir.requireRange(airPressurePa, 10000.0, 120000.0, "airPressurePa");
        MoistAir.requireRange(relativeHumidityPercent, 0.0, 100.0, "relativeHumidityPercent");
        MoistAir.requireRange(windSpeedMps, 0.0, 100.0, "windSpeedMps");
        MoistAir.requireRange(shortwaveAlbedo, 0.0, 1.0, "shortwaveAlbedo");
        MoistAir.requireRange(thermalEmissivity, 0.0, 1.0, "thermalEmissivity");
        MoistAir.requireRange(sensibleHeatTransferWm2K, 0.0, 100.0, "sensibleHeatTransferWm2K");
        MoistAir.requireRange(moistureTransferCoefficient, 0.0, 0.1, "moistureTransferCoefficient");
        MoistAir.requireRange(groundHeatTransferWm2K, 0.0, 100.0, "groundHeatTransferWm2K");
        this.shortwaveDownWm2 = shortwaveDownWm2;
        this.longwaveDownWm2 = longwaveDownWm2;
        this.airTemperatureC = airTemperatureC;
        this.airPressurePa = airPressurePa;
        this.relativeHumidityPercent = relativeHumidityPercent;
        this.windSpeedMps = windSpeedMps;
        this.shortwaveAlbedo = shortwaveAlbedo;
        this.thermalEmissivity = thermalEmissivity;
        this.sensibleHeatTransferWm2K = sensibleHeatTransferWm2K;
        this.moistureTransferCoefficient = moistureTransferCoefficient;
        this.groundHeatTransferWm2K = groundHeatTransferWm2K;
    }

    public double getShortwaveDownWm2() { return shortwaveDownWm2; }
    public double getLongwaveDownWm2() { return longwaveDownWm2; }
    public double getAirTemperatureC() { return airTemperatureC; }
    public double getAirPressurePa() { return airPressurePa; }
    public double getRelativeHumidityPercent() { return relativeHumidityPercent; }
    public double getWindSpeedMps() { return windSpeedMps; }
    public double getShortwaveAlbedo() { return shortwaveAlbedo; }
    public double getThermalEmissivity() { return thermalEmissivity; }
    public double getSensibleHeatTransferWm2K() { return sensibleHeatTransferWm2K; }
    public double getMoistureTransferCoefficient() { return moistureTransferCoefficient; }
    public double getGroundHeatTransferWm2K() { return groundHeatTransferWm2K; }
}
