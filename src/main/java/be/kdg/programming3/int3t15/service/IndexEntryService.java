package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.IndexEntry;
import be.kdg.programming3.int3t15.domain.Room;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Service interface for managing comfort and safety indices
 */
public interface IndexEntryService {

    /**
     * Calculate and store comfort/safety indices for a room based on sensor data
     */
    IndexEntry calculateAndSaveIndex(Room room, Double temperature, Double humidity,
                                      Double co2, Double noise, Double tvoc, Integer occupancy);

    /**
     * Get latest index entry for a room
     */
    Optional<IndexEntry> getLatestIndexForRoom(Long roomId);

    /**
     * Get latest indices for multiple rooms
     */
    List<IndexEntry> getLatestIndicesForRooms(List<Long> roomIds);

    /**
     * Get index history for a room
     */
    List<IndexEntry> getIndexHistoryForRoom(Long roomId, int hours);

    /**
     * Get index history for multiple rooms
     */
    List<IndexEntry> getIndexHistoryForRooms(List<Long> roomIds, int hours);

    /**
     * Calculate comfort index (0-100) based on sensor readings
     */
    double calculateComfortIndex(Double temperature, Double humidity, Double co2,
                                  Double noise, Double tvoc, Integer occupancy);

    /**
     * Calculate safety index (0-100) based on sensor readings
     */
    double calculateSafetyIndex(Double temperature, Double co2, Double tvoc);

    /**
     * Get comfort label based on comfort index
     * Returns: "Excellent", "Good", "Average", "Poor", "Critical"
     */
    String getComfortLabel(double comfortIndex);

    /**
     * Get safety label based on safety index
     * Returns: "Safe", "Warning", "Danger"
     */
    String getSafetyLabel(double safetyIndex);

    /**
     * Get average comfort index for rooms over time period
     */
    Map<Long, Double> getAverageComfortIndices(List<Long> roomIds, int hours);

    /**
     * Get average safety index for rooms over time period
     */
    Map<Long, Double> getAverageSafetyIndices(List<Long> roomIds, int hours);

    /**
     * Get comfort distribution stats for rooms
     */
    Map<String, Long> getComfortDistribution(List<Long> roomIds, int hours);

    /**
     * Get safety distribution stats for rooms
     */
    Map<String, Long> getSafetyDistribution(List<Long> roomIds, int hours);
}

