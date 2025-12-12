package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.SensorData;

import java.util.List;

public interface SensorDataService {
    List<SensorData> findAllSensorData();

    SensorData getLatestSensorData();

    /**
     * Find sensor data by device ID with time range filter
     * @param deviceId the device ID
     * @param period time period: "24h", "7d", or "30d"
     * @return list of sensor data
     */
    List<SensorData> findByDeviceIdWithTimeRange(Long deviceId, String period);

    /**
     * Find all sensor data for a specific device
     * @param deviceId the device ID
     * @return list of sensor data
     */
    List<SensorData> findByDeviceId(Long deviceId);

    /**
     * Find latest sensor reading for a specific device
     */
    SensorData findLatestByDeviceId(Long deviceId);

    /**
     * Find latest readings for all devices (for heatmap)
     */
    List<SensorData> findLatestReadingsForAllDevices();

    /**
     * Get all distinct device IDs
     */
    List<Long> getAllDeviceIds();

    /**
     * Find latest sensor reading for user's devices
     * @param deviceIds list of device IDs belonging to the user
     * @return latest sensor data or null
     */
    SensorData getLatestSensorDataForDevices(List<Long> deviceIds);

    /**
     * Find latest readings for user's devices (one per device)
     * @param deviceIds list of device IDs
     * @return list of latest readings
     */
    List<SensorData> findLatestReadingsForDevices(List<Long> deviceIds);

    /**
     * Find sensor data for user's devices with time range
     * @param deviceIds list of device IDs
     * @param period time period
     * @return list of sensor data
     */
    List<SensorData> findByDeviceIdsWithTimeRange(List<Long> deviceIds, String period);

    /**
     * Get averaged latest sensor data for multiple devices in a room
     * @param deviceIds list of device IDs in the room
     * @return averaged sensor data or null if no data
     */
    SensorData getAveragedLatestSensorData(List<Long> deviceIds);

    /**
     * Update occupancy for all devices in a room
     * Uses transaction to ensure consistency - if new records are created during update,
     * rolls back and retries
     * @param deviceIds list of device IDs in the room
     * @param occupancy new occupancy value (0 for reset)
     * @return true if successful, false if failed
     */
    boolean updateOccupancyForDevices(List<Long> deviceIds, Integer occupancy);
}
