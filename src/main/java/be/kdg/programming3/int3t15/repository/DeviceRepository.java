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
}

