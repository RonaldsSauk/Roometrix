package be.kdg.programming3.int3t15.repository;
import be.kdg.programming3.int3t15.domain.Device;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
@Repository
public interface DeviceRepository extends JpaRepository<Device, Long> {
    Optional<Device> findBySerialNumber(String serialNumber);
    List<Device> findByRoomId(Long roomId);
    List<Device> findBySubscriptionId(Long subscriptionId);
    List<Device> findByStatus(String status);
    List<Device> findByProductId(Long productId);
    @Query("SELECT d FROM Device d WHERE d.status <> 'deleted'")
    List<Device> findAllActive();
    @Query("SELECT d FROM Device d WHERE d.room.id = :roomId AND d.status <> 'deleted'")
    List<Device> findActiveByRoomId(@Param("roomId") Long roomId);
    @Query("SELECT d FROM Device d WHERE d.subscription.id = :subscriptionId AND d.status <> 'deleted'")
    List<Device> findActiveBySubscriptionId(@Param("subscriptionId") Long subscriptionId);
    @Query("SELECT d FROM Device d WHERE d.id = :id AND d.status <> 'deleted'")
    Optional<Device> findActiveById(@Param("id") Long id);
    @Query("SELECT d FROM Device d WHERE d.serialNumber = :serialNumber AND d.status <> 'deleted'")
    Optional<Device> findActiveBySerialNumber(@Param("serialNumber") String serialNumber);
    @Query("SELECT COUNT(d) FROM Device d WHERE d.room.id = :roomId AND d.status <> 'deleted'")
    long countActiveByRoomId(@Param("roomId") Long roomId);
    @Query("SELECT COUNT(d) FROM Device d WHERE d.status <> 'deleted'")
    long countActive();
    @Query("SELECT COUNT(d) FROM Device d WHERE d.product IS NOT NULL AND d.createdAt >= :startDate AND d.createdAt < :endDate")
    long countDevicesSoldBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    @Query(value = "SELECT EXTRACT(MONTH FROM created_at) as month, COUNT(*) FROM rm.devices WHERE product_id IS NOT NULL AND created_at >= :startDate GROUP BY EXTRACT(MONTH FROM created_at) ORDER BY month", nativeQuery = true)
    List<Object[]> countDevicesSoldPerMonth(@Param("startDate") LocalDateTime startDate);
    @Query("SELECT d FROM Device d JOIN d.subscription s WHERE s.user.id = :userId")
    List<Device> findByUserId(@Param("userId") Long userId);
    @Query("SELECT d.id FROM Device d JOIN d.subscription s WHERE s.user.id = :userId")
    List<Long> findDeviceIdsByUserId(@Param("userId") Long userId);
    @Query("SELECT d.id FROM Device d")
    List<Long> findAllDeviceIds();
    @Query("SELECT d FROM Device d WHERE d.room.id = :roomId")
    List<Device> findByRoom(@Param("roomId") Long roomId);
    @Query("SELECT d.id FROM Device d WHERE d.room.id = :roomId")
    List<Long> findDeviceIdsByRoomId(@Param("roomId") Long roomId);
    @Query("SELECT d.id FROM Device d JOIN d.subscription s WHERE d.room.id = :roomId AND s.user.id = :userId")
    List<Long> findDeviceIdsByRoomIdAndUserId(@Param("roomId") Long roomId, @Param("userId") Long userId);
    @Query("SELECT MAX(d.id) FROM Device d")
    Long findMaxDeviceId();
    List<Device> findByStatusNot(String status);
    @Query("SELECT d FROM Device d JOIN d.subscription s WHERE s.user.id = :userId AND d.status != :status")
    List<Device> findByUserIdAndStatusNot(@Param("userId") Long userId, @Param("status") String status);
    @Query("SELECT COUNT(d) FROM Device d JOIN d.subscription s WHERE s.user.id = :userId AND d.status NOT IN ('deleted', 'ToRegister')")
    int countRegisteredDevicesByUserId(@Param("userId") Long userId);
}
