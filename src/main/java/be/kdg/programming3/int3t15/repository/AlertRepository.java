package be.kdg.programming3.int3t15.repository;

import be.kdg.programming3.int3t15.domain.Alert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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

    /**
     * Find unresolved alerts by room and type
     */
    List<Alert> findByRoomIdAndAlertTypeAndResolvedFalse(Long roomId, String alertType);

    /**
     * Find all alerts for multiple rooms
     */
    @Query("SELECT a FROM Alert a WHERE a.room.id IN :roomIds ORDER BY a.timestamp DESC")
    List<Alert> findByRoomIdIn(@Param("roomIds") List<Long> roomIds);

    /**
     * Find unresolved alerts for multiple rooms
     */
    @Query("SELECT a FROM Alert a WHERE a.room.id IN :roomIds AND a.resolved = false ORDER BY a.timestamp DESC")
    List<Alert> findByRoomIdInAndResolvedFalse(@Param("roomIds") List<Long> roomIds);

    /**
     * Find recent alerts (last N hours) for multiple rooms
     */
    @Query("SELECT a FROM Alert a WHERE a.room.id IN :roomIds AND a.timestamp >= :since ORDER BY a.timestamp DESC")
    List<Alert> findRecentAlertsByRoomIds(@Param("roomIds") List<Long> roomIds, @Param("since") LocalDateTime since);

    /**
     * Count alerts by type for rooms
     */
    @Query("SELECT a.alertType, COUNT(a) FROM Alert a WHERE a.room.id IN :roomIds AND a.resolved = false GROUP BY a.alertType")
    List<Object[]> countUnresolvedAlertsByTypeForRooms(@Param("roomIds") List<Long> roomIds);

    /**
     * Find all alerts ordered by timestamp
     */
    List<Alert> findAllByOrderByTimestampDesc();

    /**
     * Find unresolved alerts ordered by timestamp
     */
    List<Alert> findByResolvedFalseOrderByTimestampDesc();
}
