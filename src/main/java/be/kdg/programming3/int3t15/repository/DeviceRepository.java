package be.kdg.programming3.int3t15.repository;

import be.kdg.programming3.int3t15.domain.Device;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Device entity
 */
@Repository
public interface DeviceRepository extends JpaRepository<Device, Long> {

    /**
     * Find device by serial number
     */
    Optional<Device> findBySerialNumber(String serialNumber);

    /**
     * Find all devices by room
     */
    List<Device> findByRoomId(Long roomId);

    /**
     * Find all devices by subscription
     */
    List<Device> findBySubscriptionId(Long subscriptionId);

    /**
     * Find all devices by status
     */
    List<Device> findByStatus(String status);

    /**
     * Find all devices by product
     */
    List<Device> findByProductId(Long productId);

    // ==================== SOFT DELETE SUPPORT ====================

    /**
     * Find all active (non-deleted) devices
     */
    @Query("SELECT d FROM Device d WHERE d.status <> 'deleted'")
    List<Device> findAllActive();

    /**
     * Find all active devices by room (excluding deleted)
     */
    @Query("SELECT d FROM Device d WHERE d.room.id = :roomId AND d.status <> 'deleted'")
    List<Device> findActiveByRoomId(@Param("roomId") Long roomId);

    /**
     * Find all active devices by subscription (excluding deleted)
     */
    @Query("SELECT d FROM Device d WHERE d.subscription.id = :subscriptionId AND d.status <> 'deleted'")
    List<Device> findActiveBySubscriptionId(@Param("subscriptionId") Long subscriptionId);

    /**
     * Find active device by ID (returns empty if deleted)
     */
    @Query("SELECT d FROM Device d WHERE d.id = :id AND d.status <> 'deleted'")
    Optional<Device> findActiveById(@Param("id") Long id);

    /**
     * Find active device by serial number (returns empty if deleted)
     */
    @Query("SELECT d FROM Device d WHERE d.serialNumber = :serialNumber AND d.status <> 'deleted'")
    Optional<Device> findActiveBySerialNumber(@Param("serialNumber") String serialNumber);

    /**
     * Count active devices by room
     */
    @Query("SELECT COUNT(d) FROM Device d WHERE d.room.id = :roomId AND d.status <> 'deleted'")
    long countActiveByRoomId(@Param("roomId") Long roomId);

    /**
     * Count all active devices
     */
    @Query("SELECT COUNT(d) FROM Device d WHERE d.status <> 'deleted'")
    long countActive();

    /**
     * Count devices sold (linked to product) in date range
     */
    @Query("SELECT COUNT(d) FROM Device d WHERE d.product IS NOT NULL AND d.createdAt >= :startDate AND d.createdAt < :endDate")
    long countDevicesSoldBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    /**
     * Count devices sold per month
     */
    @Query(value = "SELECT EXTRACT(MONTH FROM created_at) as month, COUNT(*) FROM rm.devices " +
           "WHERE product_id IS NOT NULL AND created_at >= :startDate " +
           "GROUP BY EXTRACT(MONTH FROM created_at) ORDER BY month", nativeQuery = true)
    List<Object[]> countDevicesSoldPerMonth(@Param("startDate") LocalDateTime startDate);

    /**
     * Find all devices by user (through subscription)
     */
    @Query("SELECT d FROM Device d JOIN d.subscription s WHERE s.user.id = :userId")
    List<Device> findByUserId(@Param("userId") Long userId);

    /**
     * Find all device IDs by user (through subscription)
     */
    @Query("SELECT d.id FROM Device d JOIN d.subscription s WHERE s.user.id = :userId")
    List<Long> findDeviceIdsByUserId(@Param("userId") Long userId);

    /**
     * Find all device IDs - includes devices with or without subscription
     */
    @Query("SELECT d.id FROM Device d")
    List<Long> findAllDeviceIds();

    /**
     * Find all devices by room
     */
    @Query("SELECT d FROM Device d WHERE d.room.id = :roomId")
    List<Device> findByRoom(@Param("roomId") Long roomId);

    /**
     * Find device IDs by room
     */
    @Query("SELECT d.id FROM Device d WHERE d.room.id = :roomId")
    List<Long> findDeviceIdsByRoomId(@Param("roomId") Long roomId);

    /**
     * Find device IDs by room and user (to ensure user owns the devices)
     */
    @Query("SELECT d.id FROM Device d JOIN d.subscription s WHERE d.room.id = :roomId AND s.user.id = :userId")
    List<Long> findDeviceIdsByRoomIdAndUserId(@Param("roomId") Long roomId, @Param("userId") Long userId);

    /**
     * Find the maximum device ID in the database
     */
    @Query("SELECT MAX(d.id) FROM Device d")
    Long findMaxDeviceId();

    /**
     * Find all devices excluding a specific status
     */
    List<Device> findByStatusNot(String status);

    /**
     * Find devices by user excluding a specific status
     */
    @Query("SELECT d FROM Device d JOIN d.subscription s WHERE s.user.id = :userId AND d.status != :status")
    List<Device> findByUserIdAndStatusNot(@Param("userId") Long userId, @Param("status") String status);
}

