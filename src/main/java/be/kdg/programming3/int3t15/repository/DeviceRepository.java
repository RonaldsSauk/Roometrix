package be.kdg.programming3.int3t15.repository;

import be.kdg.programming3.int3t15.domain.Device;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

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
}

