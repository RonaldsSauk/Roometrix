package be.kdg.programming3.int3t15.service;

/**
 * Service interface for generating and validating Roometrix serial numbers.
 */
public interface SerialNumberServiceInterface {

    /**
     * Generate a serial number from a device ID.
     *
     * @param deviceId Device identifier (1-999999)
     * @return Serial number in format RM-XXXXXX-YYYY
     * @throws IllegalArgumentException if deviceId is not in valid range
     */
    String generateSerialNumber(int deviceId);

    /**
     * Validate if a serial number matches a device ID.
     *
     * @param deviceId Device ID to validate
     * @param serialNumber Serial number to validate (format: RM-XXXXXX-YYYY)
     * @return true if valid, false otherwise
     */
    boolean validateSerialNumber(int deviceId, String serialNumber);

    /**
     * Validate serial number format and checksum integrity.
     *
     * @param serialNumber Serial number to validate
     * @return true if format and checksum are valid
     */
    boolean isValidSerialNumberFormat(String serialNumber);

    /**
     * Extract device ID from a valid serial number.
     *
     * @param serialNumber Serial number (format: RM-XXXXXX-YYYY)
     * @return Device ID
     * @throws IllegalArgumentException if serial number is invalid
     */
    int extractDeviceId(String serialNumber);
}

