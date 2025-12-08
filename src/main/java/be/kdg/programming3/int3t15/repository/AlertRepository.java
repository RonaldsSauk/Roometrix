package be.kdg.programming3.int3t15.repository;

import be.kdg.programming3.int3t15.domain.Alert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for Alert entity
 */
@Repository
public interface AlertRepository extends JpaRepository<Alert, Long> {
    
    /**
     * Find all alerts by room
     */
    List<Alert> findByRoomId(Long roomId);
    
    /**
     * Find all unresolved alerts
     */
    List<Alert> findByResolvedFalse();
    
    /**
     * Find all resolved alerts
     */
    List<Alert> findByResolvedTrue();
    
    /**
     * Find alerts by type
     */
    List<Alert> findByAlertType(String alertType);
    
    /**
     * Find alerts by room and unresolved status
     */
    List<Alert> findByRoomIdAndResolvedFalse(Long roomId);
    
    /**
     * Find alerts in time range
     */
    List<Alert> findByTimestampBetween(LocalDateTime start, LocalDateTime end);
    
    /**
     * Find alerts by room and type
     */
    List<Alert> findByRoomIdAndAlertType(Long roomId, String alertType);
}

