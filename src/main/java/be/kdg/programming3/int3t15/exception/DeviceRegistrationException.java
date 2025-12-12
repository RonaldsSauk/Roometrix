package be.kdg.programming3.int3t15.exception;

/**
 * Exception thrown when device registration fails.
 * This includes invalid serial numbers, already registered devices, etc.
 *
 */
public class DeviceRegistrationException extends RuntimeException {

    private final String serialNumber;
    private final Long deviceId;
    private final RegistrationFailureReason reason;

    public enum RegistrationFailureReason {
        INVALID_SERIAL_NUMBER("Invalid serial number format"),
        SERIAL_DEVICE_MISMATCH("Serial number does not match device ID"),
        ALREADY_REGISTERED("Device is already registered to another user"),
        DEVICE_NOT_FOUND("Device not found with provided credentials"),
        DEVICE_DELETED("Device has been marked as deleted"),
        LIMIT_EXCEEDED("Device limit exceeded for your subscription plan");

        private final String message;

        RegistrationFailureReason(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }
    }

    public DeviceRegistrationException(String serialNumber, Long deviceId, RegistrationFailureReason reason) {
        super(reason.getMessage());
        this.serialNumber = serialNumber;
        this.deviceId = deviceId;
        this.reason = reason;
    }

    public DeviceRegistrationException(String message) {
        super(message);
        this.serialNumber = null;
        this.deviceId = null;
        this.reason = null;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public Long getDeviceId() {
        return deviceId;
    }

    public RegistrationFailureReason getReason() {
        return reason;
    }
}

