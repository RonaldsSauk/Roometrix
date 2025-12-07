package be.kdg.programming3.int3t15.repository;

import be.kdg.programming3.int3t15.domain.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Room entity
 */
@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {

    /**
     * Find room by room number
     */
    Optional<Room> findByRoomNumber(String roomNumber);

    /**
     * Find all rooms by location
     */
    List<Room> findByLocationId(Long locationId);

    /**
     * Find all rooms on a specific floor
     */
    List<Room> findByFloor(int floor);

    /**
     * Find rooms by location code
     */
    @Query("SELECT r FROM Room r JOIN r.location l WHERE l.locationCode = :locationCode")
    List<Room> findByLocationCode(@Param("locationCode") String locationCode);

    /**
     * Check if room number exists
     */
    boolean existsByRoomNumber(String roomNumber);
}

