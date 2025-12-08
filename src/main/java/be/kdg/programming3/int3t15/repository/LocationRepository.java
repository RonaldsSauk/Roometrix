package be.kdg.programming3.int3t15.repository;

import be.kdg.programming3.int3t15.domain.Location;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Location entity
 */
@Repository
public interface LocationRepository extends JpaRepository<Location, Long> {

    /**
     * Find location by location code
     */
    Optional<Location> findByLocationCode(String locationCode);

    /**
     * Find location by name
     */
    Optional<Location> findByName(String name);

    /**
     * Check if location code exists
     */
    boolean existsByLocationCode(String locationCode);

    /**
     * Find all locations belonging to a user
     */
    List<Location> findByUserId(Long userId);
}

