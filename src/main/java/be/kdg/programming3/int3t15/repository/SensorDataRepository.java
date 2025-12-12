package be.kdg.programming3.int3t15.repository;

import be.kdg.programming3.int3t15.domain.SensorData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SensorDataRepository extends JpaRepository<SensorData, Long> {

    /**
     * Find latest sensor reading
     */
    SensorData findTopByOrderByTimestampDesc();

    /**
     * Find all sensor readings by device using native query to avoid joining sensors table
     */
    @Query(value = "SELECT * FROM rm.sensorreadings WHERE device_id = :deviceId ORDER BY timestamp ASC", nativeQuery = true)
    List<SensorData> findByDeviceIdNative(@Param("deviceId") Long deviceId);

    /**
     * Find latest sensor reading by device
     */
    @Query(value = "SELECT * FROM rm.sensorreadings WHERE device_id = :deviceId ORDER BY timestamp DESC LIMIT 1", nativeQuery = true)
    SensorData findTopByDeviceIdOrderByTimestampDescNative(@Param("deviceId") Long deviceId);

    /**
     * Find sensor readings by device after a specific timestamp
     */
    @Query(value = "SELECT * FROM rm.sensorreadings WHERE device_id = :deviceId AND timestamp > :startTime ORDER BY timestamp ASC", nativeQuery = true)
    List<SensorData> findByDeviceIdAndTimestampAfterNative(@Param("deviceId") Long deviceId, @Param("startTime") LocalDateTime startTime);

    /**
     * Find latest sensor readings for all devices (one per device)
     */
    @Query(value = "SELECT DISTINCT ON (device_id) * FROM rm.sensorreadings ORDER BY device_id, timestamp DESC", nativeQuery = true)
    List<SensorData> findLatestReadingsForAllDevices();

    /**
     * Find all distinct device IDs
     */
    @Query(value = "SELECT DISTINCT device_id FROM rm.sensorreadings ORDER BY device_id", nativeQuery = true)
    List<Long> findAllDistinctDeviceIds();

    /**
     * Find latest sensor reading for specific devices (user's devices)
     */
    @Query(value = "SELECT * FROM rm.sensorreadings WHERE device_id IN :deviceIds ORDER BY timestamp DESC LIMIT 1", nativeQuery = true)
    SensorData findLatestByDeviceIds(@Param("deviceIds") List<Long> deviceIds);

    /**
     * Find latest readings for specific devices (one per device)
     */
    @Query(value = "SELECT DISTINCT ON (device_id) * FROM rm.sensorreadings WHERE device_id IN :deviceIds ORDER BY device_id, timestamp DESC", nativeQuery = true)
    List<SensorData> findLatestReadingsForDevices(@Param("deviceIds") List<Long> deviceIds);

    /**
     * Find sensor readings for specific devices with time range
     */
    @Query(value = "SELECT * FROM rm.sensorreadings WHERE device_id IN :deviceIds AND timestamp > :startTime ORDER BY timestamp ASC", nativeQuery = true)
    List<SensorData> findByDeviceIdsAndTimestampAfter(@Param("deviceIds") List<Long> deviceIds, @Param("startTime") LocalDateTime startTime);

    /**
     * Update occupancy_last for a specific reading by ID
     */
    @Modifying
    @Query(value = "UPDATE rm.sensorreadings SET occupancy_last = :occupancy WHERE reading_id = :readingId", nativeQuery = true)
    int updateOccupancyLastById(@Param("readingId") Long readingId, @Param("occupancy") Integer occupancy);

    /**
     * Find reading ID and timestamp for latest record by device
     */
    @Query(value = "SELECT reading_id FROM rm.sensorreadings WHERE device_id = :deviceId ORDER BY timestamp DESC LIMIT 1", nativeQuery = true)
    Long findLatestReadingIdByDeviceId(@Param("deviceId") Long deviceId);

    /**
     * Find sensor readings for a device within the last N seconds
     * Used for sustained threshold checking
     */
    @Query(value = "SELECT * FROM rm.sensorreadings WHERE device_id = :deviceId AND timestamp >= :since ORDER BY timestamp DESC", nativeQuery = true)
    List<SensorData> findByDeviceIdSince(@Param("deviceId") Long deviceId, @Param("since") LocalDateTime since);

    /**
     * Find sensor readings for multiple devices within the last N seconds
     */
    @Query(value = "SELECT * FROM rm.sensorreadings WHERE device_id IN :deviceIds AND timestamp >= :since ORDER BY device_id, timestamp DESC", nativeQuery = true)
    List<SensorData> findByDeviceIdsSince(@Param("deviceIds") List<Long> deviceIds, @Param("since") LocalDateTime since);
}
