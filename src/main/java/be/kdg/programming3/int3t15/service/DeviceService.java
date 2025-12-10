package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.Device;
import be.kdg.programming3.int3t15.domain.Room;
import be.kdg.programming3.int3t15.domain.Subscription;
import be.kdg.programming3.int3t15.domain.User;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for Device management
 */
public interface DeviceService {

    /**
     * Get all devices
     */
    List<Device> getAllDevices();

    /**
     * Get device by ID
     */
    Optional<Device> getDeviceById(Long id);

    /**
     * Get device by serial number
     */
    Optional<Device> getDeviceBySerialNumber(String serialNumber);

    /**
     * Get devices by room
     */
    List<Device> getDevicesByRoom(Long roomId);

    /**
     * Get devices by subscription
     */
    List<Device> getDevicesBySubscription(Long subscriptionId);

    /**
     * Create a new device
     */
    Device createDevice(String serialNumber, String deviceType, Room room);

    /**
     * Create a new device and assign it to user's subscription
     */
    Device createDeviceForUser(String serialNumber, String deviceType, Room room, Long userId);

    /**
     * Register a device with device ID and serial number
     */
    Device registerDevice(String deviceId, String serialNumber, Long roomId);

    /**
     * Update device
     */
    Device updateDevice(Device device);

    /**
     * Delete device
     */
    void deleteDevice(Long id);

    /**
     * Check if serial number exists
     */
    boolean serialNumberExists(String serialNumber);

    /**
     * Validate device ID and serial number pair
     */
    boolean validateDeviceCredentials(String deviceId, String serialNumber);

    /**
     * Get all devices belonging to a user (through subscription)
     */
    List<Device> getDevicesByUserId(Long userId);

    /**
     * Get all device IDs belonging to a user
     */
    List<Long> getDeviceIdsByUserId(Long userId);

    /**
     * Get device IDs by room and user
     */
    List<Long> getDeviceIdsByRoomAndUser(Long roomId, Long userId);

    /**
     * Get device IDs by room
     */
    List<Long> getDeviceIdsByRoom(Long roomId);

    /**
     * Get all device IDs from the database
     */
    List<Long> getAllDeviceIds();

    /**
     * Get all registered devices (excluding ToRegister status)
     */
    List<Device> getRegisteredDevices();

    /**
     * Get registered devices for a specific user (excluding ToRegister status)
     */
    List<Device> getRegisteredDevicesByUserId(Long userId);

    /**
     * Register an existing device (e.g., purchased in store) - updates status and assigns to room/user
     */
    Device registerExistingDevice(String serialNumber, Room room, Long userId);

    /**
     * Get or create a subscription for a user (creates FREE subscription if none exists)
     */
    Subscription getOrCreateSubscriptionForUser(User user);

    /**
     * Update device status and lastSeen based on sensor data
     * Sets device to "online" if last reading was within threshold, otherwise "offline"
     * @param device the device to update
     * @param thresholdMinutes minutes threshold to consider device online (e.g., 15 minutes)
     */
    void updateDeviceStatusFromSensorData(Device device, int thresholdMinutes);

    /**
     * Update status for all devices in a list based on sensor data
     * @param devices list of devices to update
     * @param thresholdMinutes minutes threshold
     */
    void updateDevicesStatusFromSensorData(List<Device> devices, int thresholdMinutes);
}
