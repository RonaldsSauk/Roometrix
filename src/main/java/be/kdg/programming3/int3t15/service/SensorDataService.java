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
}
