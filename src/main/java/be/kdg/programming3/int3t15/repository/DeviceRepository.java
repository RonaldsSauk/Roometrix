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
    List<Device> findByStatus(String status);
    
    @Query("SELECT d.id FROM Device d JOIN d.subscription s WHERE s.user.id = :userId")
    List<Long> findDeviceIdsByUserId(@Param("userId") Long userId);
    
    @Query("SELECT d.id FROM Device d WHERE d.room.id = :roomId")
    List<Long> findDeviceIdsByRoomId(@Param("roomId") Long roomId);
    
    @Query("SELECT d.id FROM Device d JOIN d.subscription s WHERE d.room.id = :roomId AND s.user.id = :userId")
    List<Long> findDeviceIdsByRoomIdAndUserId(@Param("roomId") Long roomId, @Param("userId") Long userId);
    @Query("SELECT MAX(d.id) FROM Device d")
    Long findMaxDeviceId();
    @Query("SELECT d FROM Device d JOIN d.subscription s WHERE s.user.id = :userId AND d.status != :status")
    List<Device> findByUserIdAndStatusNot(@Param("userId") Long userId, @Param("status") String status);
    @Query("SELECT COUNT(d) FROM Device d JOIN d.subscription s WHERE s.user.id = :userId AND d.status NOT IN ('deleted', 'ToRegister')")
    int countRegisteredDevicesByUserId(@Param("userId") Long userId);
}
