package be.kdg.programming3.int3t15.exception;

/**
 * Exception thrown when a user tries to downgrade to a plan
 * that doesn't support their current number of devices.
 *
 */
public class DeviceLimitExceededException extends RuntimeException {

    private final int currentDeviceCount;
    private final int maxAllowedDevices;

    public DeviceLimitExceededException(String message, int currentDeviceCount, int maxAllowedDevices) {
        super(message);
        this.currentDeviceCount = currentDeviceCount;
        this.maxAllowedDevices = maxAllowedDevices;
    }

    public DeviceLimitExceededException(int currentDeviceCount, int maxAllowedDevices) {
        super(String.format("Device limit exceeded: you have %d devices but the plan allows only %d",
                currentDeviceCount, maxAllowedDevices));
        this.currentDeviceCount = currentDeviceCount;
        this.maxAllowedDevices = maxAllowedDevices;
    }

    public int getCurrentDeviceCount() {
        return currentDeviceCount;
    }

    public int getMaxAllowedDevices() {
        return maxAllowedDevices;
    }

    public int getDevicesToRemove() {
        return currentDeviceCount - maxAllowedDevices;
    }
}

