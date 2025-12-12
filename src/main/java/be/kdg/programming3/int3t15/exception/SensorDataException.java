package be.kdg.programming3.int3t15.exception;

/**
 * Exception thrown when sensor data operations fail.
 * This includes invalid readings, device offline, etc.
 *
 */
public class SensorDataException extends RuntimeException {

    private final Long deviceId;
    private final SensorDataFailureReason reason;

    public enum SensorDataFailureReason {
        DEVICE_OFFLINE("Device is offline or not responding"),
        INVALID_READING("Invalid sensor reading received"),
        DATA_NOT_FOUND("No sensor data found for the specified criteria"),
        THRESHOLD_EXCEEDED("Sensor reading exceeded safety threshold"),
        DEVICE_NOT_ASSIGNED("Device is not assigned to any room");

        private final String message;

        SensorDataFailureReason(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }
    }

    public SensorDataException(Long deviceId, SensorDataFailureReason reason) {
        super(reason.getMessage());
        this.deviceId = deviceId;
        this.reason = reason;
    }

    public SensorDataException(String message) {
        super(message);
        this.deviceId = null;
        this.reason = null;
    }

    public Long getDeviceId() {
        return deviceId;
    }

    public SensorDataFailureReason getReason() {
        return reason;
    }
}

