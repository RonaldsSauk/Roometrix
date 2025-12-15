package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.Alert;
import be.kdg.programming3.int3t15.domain.Room;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Service interface for Alert management.
 * Handles alert creation, resolution, and statistics.
 */
public interface AlertService {

    /**
     * Get all unresolved alerts across all rooms.
     * @deprecated Use {@link #getUnresolvedAlertsByRooms(List)} for user-specific alerts
     */
    @Deprecated(since = "1.0", forRemoval = false)
    List<Alert> getUnresolvedAlerts();

    /**
     * Get unresolved alerts for a specific room.
     */
    List<Alert> getUnresolvedAlertsByRoom(Long roomId);

    /**
     * Get all alerts (including resolved) for a room.
     * @deprecated Currently unused - use {@link #getRecentAlertsByRooms(List, int)} instead
     */
    @Deprecated(since = "1.0", forRemoval = false)
    List<Alert> getAlertsByRoom(Long roomId);

    /**
     * Get unresolved alerts for multiple rooms (user's rooms).
     */
    List<Alert> getUnresolvedAlertsByRooms(List<Long> roomIds);

    /**
     * Get all alerts (including resolved) for multiple rooms.
     * @deprecated Currently unused - use {@link #getRecentAlertsByRooms(List, int)} instead
     */
    @Deprecated(since = "1.0", forRemoval = false)
    List<Alert> getAllAlertsByRooms(List<Long> roomIds);

    /**
     * Get recent alerts (last N hours) for multiple rooms.
     */
    List<Alert> getRecentAlertsByRooms(List<Long> roomIds, int hours);

    /**
     * Get alert history for multiple rooms within a date range.
     * @deprecated Currently unused - use {@link #getRecentAlertsByRooms(List, int)} instead
     */
    @Deprecated(since = "1.0", forRemoval = false)
    List<Alert> getAlertHistory(List<Long> roomIds, LocalDateTime from, LocalDateTime to);

    /**
     * Create a new alert
     */
    Alert createAlert(Room room, String alertType);

    /**
     * Create alert with custom message
     */
    Alert createAlert(Room room, String alertType, String message);

    /**
     * Resolve an alert
     */
    Alert resolveAlert(Long alertId);

    /**
     * Resolve all alerts of a type for a room
     */
    void resolveAlertsByRoomAndType(Long roomId, String alertType);

    /**
     * Check sensor data and create alerts if thresholds exceeded
     */
    void checkAndCreateAlerts(Long roomId, Double temperature, Double humidity,
                              Double co2, Double noise, Double tvoc, Integer occupancy);

    /**
     * Calculate health score based on current sensor values
     * @return score from 0 to 100
     */
    int calculateHealthScore(Double temperature, Double humidity, Double co2,
                            Double noise, Double tvoc, Integer occupancy);

    /**
     * Get count of active alerts
     */
    long countUnresolvedAlerts();

    /**
     * Get count of active alerts for rooms
     */
    long countUnresolvedAlertsByRooms(List<Long> roomIds);

    /**
     * Count alerts by severity (critical, warning, info) for rooms
     */
    Map<String, Long> countAlertsBySeverityForRooms(List<Long> roomIds);

    /**
     * Get alert type display name
     */
    String getAlertTypeDisplayName(String alertType);

    /**
     * Get alert severity (critical, warning, info)
     */
    String getAlertSeverity(String alertType);

    /**
     * Get alert message based on type
     */
    String getAlertMessage(String alertType, Room room);
}
