package be.kdg.programming3.int3t15.repository;

import be.kdg.programming3.int3t15.domain.IndexEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository for IndexEntry entity - comfort and safety indices
 */
@Repository
public interface IndexEntryRepository extends JpaRepository<IndexEntry, Long> {

    /**
     * Find all index entries by room
     */
    List<IndexEntry> findByRoomId(Long roomId);

    /**
     * Find latest index entry for a room
     */
    Optional<IndexEntry> findTopByRoomIdOrderByTimestampDesc(Long roomId);

    /**
     * Find index entries in time range for a room
     */
    List<IndexEntry> findByRoomIdAndTimestampBetweenOrderByTimestampDesc(
            Long roomId, LocalDateTime start, LocalDateTime end);

    /**
     * Find index entries for multiple rooms
     */
    @Query("SELECT i FROM IndexEntry i WHERE i.room.id IN :roomIds ORDER BY i.timestamp DESC")
    List<IndexEntry> findByRoomIdIn(@Param("roomIds") List<Long> roomIds);

    /**
     * Find latest index entry for multiple rooms
     */
    @Query("SELECT i FROM IndexEntry i WHERE i.room.id IN :roomIds AND i.timestamp = " +
           "(SELECT MAX(i2.timestamp) FROM IndexEntry i2 WHERE i2.room.id = i.room.id)")
    List<IndexEntry> findLatestByRoomIds(@Param("roomIds") List<Long> roomIds);

    /**
     * Find recent index entries (last N hours) for rooms
     */
    @Query("SELECT i FROM IndexEntry i WHERE i.room.id IN :roomIds AND i.timestamp >= :since ORDER BY i.timestamp DESC")
    List<IndexEntry> findRecentByRoomIds(@Param("roomIds") List<Long> roomIds, @Param("since") LocalDateTime since);

    /**
     * Find index entries with poor comfort score
     */
    @Query("SELECT i FROM IndexEntry i WHERE i.room.id IN :roomIds AND i.comfortIndex < :threshold ORDER BY i.timestamp DESC")
    List<IndexEntry> findLowComfortByRoomIds(@Param("roomIds") List<Long> roomIds, @Param("threshold") Double threshold);

    /**
     * Find index entries with safety warnings
     */
    @Query("SELECT i FROM IndexEntry i WHERE i.room.id IN :roomIds AND i.safetyLabel IN ('Warning', 'Danger') ORDER BY i.timestamp DESC")
    List<IndexEntry> findSafetyWarningsByRoomIds(@Param("roomIds") List<Long> roomIds);

    /**
     * Get average comfort index for a room over time period
     */
    @Query("SELECT AVG(i.comfortIndex) FROM IndexEntry i WHERE i.room.id = :roomId AND i.timestamp >= :since")
    Double getAverageComfortIndex(@Param("roomId") Long roomId, @Param("since") LocalDateTime since);

    /**
     * Get average safety index for a room over time period
     */
    @Query("SELECT AVG(i.safetyIndex) FROM IndexEntry i WHERE i.room.id = :roomId AND i.timestamp >= :since")
    Double getAverageSafetyIndex(@Param("roomId") Long roomId, @Param("since") LocalDateTime since);

    /**
     * Count entries by comfort label for rooms
     */
    @Query("SELECT i.comfortLabel, COUNT(i) FROM IndexEntry i WHERE i.room.id IN :roomIds AND i.timestamp >= :since GROUP BY i.comfortLabel")
    List<Object[]> countByComfortLabelForRooms(@Param("roomIds") List<Long> roomIds, @Param("since") LocalDateTime since);

    /**
     * Count entries by safety label for rooms
     */
    @Query("SELECT i.safetyLabel, COUNT(i) FROM IndexEntry i WHERE i.room.id IN :roomIds AND i.timestamp >= :since GROUP BY i.safetyLabel")
    List<Object[]> countBySafetyLabelForRooms(@Param("roomIds") List<Long> roomIds, @Param("since") LocalDateTime since);
}

