package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.Alert;
import be.kdg.programming3.int3t15.domain.Room;

import java.util.List;

/**
 * Service interface for Alert management
 */
public interface AlertService {

    /**
     * Get all unresolved alerts
     */
    List<Alert> getUnresolvedAlerts();

    /**
     * Get unresolved alerts for a specific room
     */
    List<Alert> getUnresolvedAlertsByRoom(Long roomId);

    /**
     * Get all alerts for a room
     */
    List<Alert> getAlertsByRoom(Long roomId);

    /**
     * Get alerts for multiple rooms (user's rooms)
     */
    List<Alert> getUnresolvedAlertsByRooms(List<Long> roomIds);

    /**
     * Create a new alert
     */
    Alert createAlert(Room room, String alertType);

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
}

