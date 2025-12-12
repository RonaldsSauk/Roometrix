package be.kdg.programming3.int3t15.domain;

/**
 * Constants for sensor reading thresholds used in alert generation.
 * These values define the boundaries for acceptable vs. problematic readings.
 *
 * <p>Threshold levels:</p>
 * <ul>
 *   <li>WARNING - Readings require monitoring, may indicate developing issues</li>
 *   <li>CRITICAL - Readings require immediate action</li>
 * </ul>
 *
 */
public final class ThresholdConstants {

    // ==================== TEMPERATURE ====================
    /**
     * Maximum acceptable temperature in Celsius.
     * Above this value triggers TEMPERATURE_HIGH alert.
     */
    public static final double TEMP_HIGH = 26.0;

    /**
     * Minimum acceptable temperature in Celsius.
     * Below this value triggers TEMPERATURE_LOW alert.
     */
    public static final double TEMP_LOW = 18.0;

    /**
     * Ideal temperature range - lower bound (for health score calculation)
     */
    public static final double TEMP_IDEAL_LOW = 20.0;

    /**
     * Ideal temperature range - upper bound (for health score calculation)
     */
    public static final double TEMP_IDEAL_HIGH = 24.0;

    // ==================== HUMIDITY ====================
    /**
     * Maximum acceptable relative humidity percentage.
     * Above this value triggers HUMIDITY_HIGH alert.
     */
    public static final double HUMIDITY_HIGH = 70.0;

    /**
     * Minimum acceptable relative humidity percentage.
     * Below this value triggers HUMIDITY_LOW alert.
     */
    public static final double HUMIDITY_LOW = 30.0;

    /**
     * Ideal humidity range - lower bound
     */
    public static final double HUMIDITY_IDEAL_LOW = 40.0;

    /**
     * Ideal humidity range - upper bound
     */
    public static final double HUMIDITY_IDEAL_HIGH = 60.0;

    // ==================== CO2 ====================
    /**
     * Critical CO2 level in ppm (parts per million).
     * Above this value triggers CO2_CRITICAL alert.
     * Immediate ventilation required.
     */
    public static final double CO2_HIGH = 1000.0;

    /**
     * Warning CO2 level in ppm.
     * Above this value triggers CO2_WARNING alert.
     */
    public static final double CO2_WARNING = 800.0;

    /**
     * Ideal CO2 level - below this is considered optimal
     */
    public static final double CO2_IDEAL = 600.0;

    // ==================== NOISE ====================
    /**
     * Maximum acceptable noise level in decibels.
     * Above this value triggers NOISE_HIGH alert.
     */
    public static final double NOISE_HIGH = 70.0;

    /**
     * Moderate noise level threshold
     */
    public static final double NOISE_MODERATE = 60.0;

    /**
     * Ideal noise level - below this is considered quiet
     */
    public static final double NOISE_IDEAL = 50.0;

    // ==================== TVOC ====================
    /**
     * Critical TVOC (Total Volatile Organic Compounds) level in ppb.
     * Above this value triggers TVOC_CRITICAL alert.
     * Poor air quality.
     */
    public static final double TVOC_HIGH = 500.0;

    /**
     * Warning TVOC level in ppb.
     * Above this value triggers TVOC_WARNING alert.
     */
    public static final double TVOC_WARNING = 300.0;

    /**
     * Ideal TVOC level - below this is considered good air quality
     */
    public static final double TVOC_IDEAL = 200.0;

    // ==================== OCCUPANCY ====================
    /**
     * Maximum comfortable occupancy count.
     * Above this value triggers OCCUPANCY_HIGH alert.
     */
    public static final int OCCUPANCY_HIGH = 50;

    // ==================== TIMING ====================
    /**
     * Duration in seconds that a threshold must be exceeded
     * before an alert is raised (sustained violation).
     */
    public static final int SUSTAINED_THRESHOLD_SECONDS = 30;

    /**
     * Interval in milliseconds between alert checks.
     */
    public static final int ALERT_CHECK_INTERVAL_MS = 10000;

    // Private constructor to prevent instantiation
    private ThresholdConstants() {
        throw new UnsupportedOperationException("Constants class - do not instantiate");
    }
}

