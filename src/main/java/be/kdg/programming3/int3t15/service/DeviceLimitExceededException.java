package be.kdg.programming3.int3t15.service;

/**
 * Exception thrown when a user tries to downgrade to a plan
 * that doesn't support their current number of devices.
 */
public class DeviceLimitExceededException extends RuntimeException {

    private final int currentDeviceCount;
    private final int maxAllowedDevices;

    public DeviceLimitExceededException(String message, int currentDeviceCount, int maxAllowedDevices) {
        super(message);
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

