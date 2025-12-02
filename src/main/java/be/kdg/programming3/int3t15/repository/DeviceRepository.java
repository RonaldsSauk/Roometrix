package be.kdg.programming3.int3t15.repository;

import be.kdg.programming3.int3t15.domain.Device;
import org.springframework.data.jpa.repository.JpaRepository;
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
}

