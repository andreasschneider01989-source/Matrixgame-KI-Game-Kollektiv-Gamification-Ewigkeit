package de.matrixgame.environment;

/**
 * Psychrometric helpers for moist air.
 *
 * <p>All pressures are Pa, temperatures are degrees Celsius at the API boundary,
 * and mass concentrations are kg/m^3 unless a method name says otherwise.
 * Saturation-vapour-pressure equations follow the WMO Guide to Instruments and
 * Methods of Observation, Annex 4.B. The water and ice phases are explicit.</p>
 *
 * <p>This is a near-surface educational thermodynamic helper. It does not model
 * cloud microphysics, precipitation formation, aerosol effects, or vertical
 * atmospheric transport.</p>
 */
public final class MoistAir {
    public static final double GAS_CONSTANT_DRY_AIR_J_KG_K = 287.05;
    public static final double GAS_CONSTANT_WATER_VAPOUR_J_KG_K = 461.5;
    public static final double MOLECULAR_MASS_RATIO_EPSILON = 0.622;

    private static final double CELSIUS_ZERO_K = 273.15;
    private static final double HECTOPASCAL_TO_PASCAL = 100.0;

    private MoistAir() {
        // Utility class.
    }

    /** Saturation vapour pressure over pure liquid water, valid from -45 to 60 °C. */
    public static double saturationVapourPressureOverWaterPa(double temperatureC) {
        requireRange(temperatureC, -45.0, 60.0, "temperatureC");
        double exponent = 17.62 * temperatureC / (243.12 + temperatureC);
        return HECTOPASCAL_TO_PASCAL * 6.112 * Math.exp(exponent);
    }

    /** Saturation vapour pressure over pure ice, valid from -65 to 0 °C. */
    public static double saturationVapourPressureOverIcePa(double temperatureC) {
        requireRange(temperatureC, -65.0, 0.0, "temperatureC");
        double exponent = 22.46 * temperatureC / (272.62 + temperatureC);
        return HECTOPASCAL_TO_PASCAL * 6.112 * Math.exp(exponent);
    }

    /** Actual water-vapour partial pressure from temperature and relative humidity. */
    public static double actualVapourPressurePa(double temperatureC, double relativeHumidityPercent) {
        requireRange(relativeHumidityPercent, 0.0, 100.0, "relativeHumidityPercent");
        return saturationVapourPressureOverWaterPa(temperatureC) * relativeHumidityPercent / 100.0;
    }

    /** Relative humidity with respect to liquid water; supersaturation is not clipped. */
    public static double relativeHumidityPercent(double temperatureC, double actualVapourPressurePa) {
        requirePositive(actualVapourPressurePa, "actualVapourPressurePa", true);
        return 100.0 * actualVapourPressurePa / saturationVapourPressureOverWaterPa(temperatureC);
    }

    /** Water-vapour density (absolute humidity) in kg/m^3. */
    public static double absoluteHumidityKgM3(double temperatureC, double actualVapourPressurePa) {
        requirePositive(actualVapourPressurePa, "actualVapourPressurePa", true);
        double temperatureK = toKelvin(temperatureC);
        return actualVapourPressurePa / (GAS_CONSTANT_WATER_VAPOUR_J_KG_K * temperatureK);
    }

    /** Saturation water-vapour density over liquid water in kg/m^3. */
    public static double saturationAbsoluteHumidityKgM3(double temperatureC) {
        return absoluteHumidityKgM3(temperatureC, saturationVapourPressureOverWaterPa(temperatureC));
    }

    /** Mixing ratio: kg water vapour per kg dry air. */
    public static double mixingRatioKgKgDryAir(double totalPressurePa, double actualVapourPressurePa) {
        requirePositive(totalPressurePa, "totalPressurePa", false);
        requirePositive(actualVapourPressurePa, "actualVapourPressurePa", true);
        if (actualVapourPressurePa >= totalPressurePa) {
            throw new IllegalArgumentException("Vapour pressure must be below total air pressure.");
        }
        return MOLECULAR_MASS_RATIO_EPSILON * actualVapourPressurePa
                / (totalPressurePa - actualVapourPressurePa);
    }

    /** Specific humidity: kg water vapour per kg moist air. */
    public static double specificHumidityKgKg(double totalPressurePa, double actualVapourPressurePa) {
        double mixingRatio = mixingRatioKgKgDryAir(totalPressurePa, actualVapourPressurePa);
        return mixingRatio / (1.0 + mixingRatio);
    }

    /** Moist-air density from dry-air and water-vapour partial pressures, kg/m^3. */
    public static double moistAirDensityKgM3(
            double temperatureC, double totalPressurePa, double actualVapourPressurePa) {
        requirePositive(totalPressurePa, "totalPressurePa", false);
        requirePositive(actualVapourPressurePa, "actualVapourPressurePa", true);
        if (actualVapourPressurePa >= totalPressurePa) {
            throw new IllegalArgumentException("Vapour pressure must be below total air pressure.");
        }
        double temperatureK = toKelvin(temperatureC);
        double dryAirDensity = (totalPressurePa - actualVapourPressurePa)
                / (GAS_CONSTANT_DRY_AIR_J_KG_K * temperatureK);
        double vapourDensity = actualVapourPressurePa
                / (GAS_CONSTANT_WATER_VAPOUR_J_KG_K * temperatureK);
        return dryAirDensity + vapourDensity;
    }

    /** Dew-point temperature over liquid water, obtained by inverting the WMO expression. */
    public static double dewPointCFromVapourPressure(double actualVapourPressurePa) {
        requirePositive(actualVapourPressurePa, "actualVapourPressurePa", false);
        double vapourPressureHpa = actualVapourPressurePa / HECTOPASCAL_TO_PASCAL;
        double minimumHpa = saturationVapourPressureOverWaterPa(-45.0) / HECTOPASCAL_TO_PASCAL;
        double maximumHpa = saturationVapourPressureOverWaterPa(60.0) / HECTOPASCAL_TO_PASCAL;
        if (vapourPressureHpa < minimumHpa || vapourPressureHpa > maximumHpa) {
            throw new IllegalArgumentException("Vapour pressure lies outside the supported dew-point range.");
        }
        double logarithm = Math.log(vapourPressureHpa / 6.112);
        return 243.12 * logarithm / (17.62 - logarithm);
    }

    /**
     * Equilibrium condensate produced by cooling a closed, fixed-volume parcel.
     *
     * <p>The initial vapour mass per volume is conserved until the final state is
     * reached. Any amount above liquid-water saturation at the final temperature
     * is reported as condensate. Pressure readjustment, droplet fall-out, latent
     * warming during condensation, and ice-phase transitions are not solved.</p>
     */
    public static double condensateOnCoolingKgM3(
            double initialTemperatureC, double initialRelativeHumidityPercent, double finalTemperatureC) {
        if (finalTemperatureC > initialTemperatureC) {
            throw new IllegalArgumentException("This helper is for cooling steps only.");
        }
        double initialVapourPressure = actualVapourPressurePa(
                initialTemperatureC, initialRelativeHumidityPercent);
        double initialVapourDensity = absoluteHumidityKgM3(initialTemperatureC, initialVapourPressure);
        double finalSaturationDensity = saturationAbsoluteHumidityKgM3(finalTemperatureC);
        return Math.max(0.0, initialVapourDensity - finalSaturationDensity);
    }

    /** Vapour-pressure deficit relative to liquid-water saturation, in Pa. */
    public static double vapourPressureDeficitPa(double temperatureC, double actualVapourPressurePa) {
        requirePositive(actualVapourPressurePa, "actualVapourPressurePa", true);
        return saturationVapourPressureOverWaterPa(temperatureC) - actualVapourPressurePa;
    }

    static double toKelvin(double temperatureC) {
        requireFinite(temperatureC, "temperatureC");
        double kelvin = temperatureC + CELSIUS_ZERO_K;
        if (kelvin <= 0.0) {
            throw new IllegalArgumentException("Temperature must be above absolute zero.");
        }
        return kelvin;
    }

    static void requireFinite(double value, String name) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException(name + " must be finite.");
        }
    }

    static void requirePositive(double value, String name, boolean allowZero) {
        requireFinite(value, name);
        if (allowZero ? value < 0.0 : value <= 0.0) {
            throw new IllegalArgumentException(name + (allowZero ? " must be non-negative." : " must be positive."));
        }
    }

    static void requireRange(double value, double minimum, double maximum, String name) {
        requireFinite(value, name);
        if (value < minimum || value > maximum) {
            throw new IllegalArgumentException(name + " must be between " + minimum + " and " + maximum + ".");
        }
    }
}
