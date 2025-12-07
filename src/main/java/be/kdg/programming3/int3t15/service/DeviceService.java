package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.Device;
import be.kdg.programming3.int3t15.domain.Room;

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
}

