package be.kdg.programming3.int3t15.service;

import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Service for generating and validating Roometrix serial numbers.
 * <p>
 * Algorithm:
 * - Device ID: 6-digit number (100000-999999)
 * - Serial Number format: RM-XXXXXX-YYYY (12 chars total without dashes)
 *   - RM: Roometrix prefix
 *   - XXXXXX: Encoded Device ID (base36 with XOR encryption)
 *   - YYYY: 4-character checksum
 */
@Service
public class SerialNumberService implements SerialNumberServiceInterface {

    private static final String COMPANY_SALT = "ROOMETRIX2025";
    private static final String ALPHABET = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final long MAX_BASE36_6CHARS = 2176782336L; // 36^6

    /**
     * Generate a serial number from a device ID.
     *
     * @param deviceId Device identifier (1-999999)
     * @return Serial number in format RM-XXXXXX-YYYY
     * @throws IllegalArgumentException if deviceId is not in valid range
     */
    public String generateSerialNumber(int deviceId) {
        if (deviceId < 1 || deviceId > 999999) {
            throw new IllegalArgumentException("Device ID must be between 1 and 999999");
        }

        String encodedPart = encodeDeviceId(deviceId);
        String checksum = generateChecksum(deviceId, encodedPart);

        return "RM-" + encodedPart + "-" + checksum;
    }

    /**
     * Validate if a serial number matches a device ID.
     *
     * @param deviceId Device ID to validate
     * @param serialNumber Serial number to validate (format: RM-XXXXXX-YYYY)
     * @return true if valid, false otherwise
     */
    public boolean validateSerialNumber(int deviceId, String serialNumber) {
        try {
            String serialClean = serialNumber.toUpperCase()
                    .replace("-", "")
                    .replace(" ", "");

            if (serialClean.length() != 12) {
                return false;
            }

            if (!serialClean.startsWith("RM")) {
                return false;
            }

            String encodedPart = serialClean.substring(2, 8);
            String providedChecksum = serialClean.substring(8, 12);

            // Verify the encoded part decodes to the device ID
            int decodedId = decodeToDeviceId(encodedPart);
            if (decodedId != deviceId) {
                return false;
            }

            // Verify the checksum
            String expectedChecksum = generateChecksum(deviceId, encodedPart);
            return providedChecksum.equals(expectedChecksum);

        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Validate serial number format and checksum integrity.
     *
     * @param serialNumber Serial number to validate
     * @return true if format and checksum are valid
     */
    public boolean isValidSerialNumberFormat(String serialNumber) {
        try {
            String serialClean = serialNumber.toUpperCase()
                    .replace("-", "")
                    .replace(" ", "");

            if (serialClean.length() != 12 || !serialClean.startsWith("RM")) {
                return false;
            }

            String encodedPart = serialClean.substring(2, 8);
            String providedChecksum = serialClean.substring(8, 12);

            // Decode to get device ID
            int deviceId = decodeToDeviceId(encodedPart);

            // Verify checksum
            String expectedChecksum = generateChecksum(deviceId, encodedPart);
            return providedChecksum.equals(expectedChecksum);

        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Extract device ID from a valid serial number.
     *
     * @param serialNumber Serial number (format: RM-XXXXXX-YYYY)
     * @return Device ID
     * @throws IllegalArgumentException if serial number is invalid
     */
    @Override
    public int extractDeviceId(String serialNumber) {
        String serialClean = serialNumber.toUpperCase()
                .replace("-", "")
                .replace(" ", "");

        if (serialClean.length() != 12 || !serialClean.startsWith("RM")) {
            throw new IllegalArgumentException("Invalid serial number format");
        }

        String encodedPart = serialClean.substring(2, 8);
        String providedChecksum = serialClean.substring(8, 12);

        int deviceId = decodeToDeviceId(encodedPart);

        // Verify checksum
        String expectedChecksum = generateChecksum(deviceId, encodedPart);
        if (!providedChecksum.equals(expectedChecksum)) {
            throw new IllegalArgumentException("Invalid serial number checksum");
        }

        return deviceId;
    }

    /**
     * Encode a 6-digit Device ID into a 6-character alphanumeric code.
     */
    private String encodeDeviceId(int deviceId) {
        // Generate a numeric key from the salt using MD5
        String saltHash = md5Hash(COMPANY_SALT);
        long key = Long.parseLong(saltHash.substring(0, 8), 16) % 1000000;

        // XOR the device ID with the key
        long encodedNum = deviceId ^ key;

        // Add an offset to ensure we always get 6 chars
        encodedNum = (encodedNum + 1000000) % MAX_BASE36_6CHARS;

        // Convert to base36
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            result.insert(0, ALPHABET.charAt((int) (encodedNum % 36)));
            encodedNum /= 36;
        }

        return result.toString();
    }

    /**
     * Decode a 6-character code back to the original Device ID.
     */
    private int decodeToDeviceId(String encoded) {
        // Convert from base36 to number
        long num = 0;
        for (char c : encoded.toUpperCase().toCharArray()) {
            num = num * 36 + ALPHABET.indexOf(c);
        }

        // Remove offset
        num = (num - 1000000 + MAX_BASE36_6CHARS) % MAX_BASE36_6CHARS;

        // Generate the same key from salt
        String saltHash = md5Hash(COMPANY_SALT);
        long key = Long.parseLong(saltHash.substring(0, 8), 16) % 1000000;

        // XOR to get original device ID
        return (int) (num ^ key);
    }

    /**
     * Generate a 4-character checksum for validation.
     */
    private String generateChecksum(int deviceId, String encodedPart) {
        String data = deviceId + encodedPart + COMPANY_SALT;
        String hashHex = sha256Hash(data);

        // Take 8 hex characters and convert to base36
        long checksumNum = Long.parseLong(hashHex.substring(0, 8), 16);

        StringBuilder result = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            result.insert(0, ALPHABET.charAt((int) (checksumNum % 36)));
            checksumNum /= 36;
        }

        return result.toString();
    }

    /**
     * Calculate MD5 hash of a string.
     */
    private String md5Hash(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hashBytes = md.digest(input.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5 algorithm not available", e);
        }
    }

    /**
     * Calculate SHA-256 hash of a string.
     */
    private String sha256Hash(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = md.digest(input.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }

    /**
     * Convert byte array to hexadecimal string.
     */
    private String bytesToHex(byte[] bytes) {
        StringBuilder hex = new StringBuilder();
        for (byte b : bytes) {
            hex.append(String.format("%02x", b));
        }
        return hex.toString();
    }
}

