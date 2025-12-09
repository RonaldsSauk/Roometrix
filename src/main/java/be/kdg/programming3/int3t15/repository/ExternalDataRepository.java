package be.kdg.programming3.int3t15.repository;

import be.kdg.programming3.int3t15.domain.ExternalData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ExternalDataRepository extends JpaRepository<ExternalData, Long> {

    /**
     * Find latest external data by location ID
     */
    @Query(value = "SELECT * FROM rm.externaldata WHERE location_id = :locationId ORDER BY timestamp DESC LIMIT 1", nativeQuery = true)
    Optional<ExternalData> findLatestByLocationId(@Param("locationId") Long locationId);

    /**
     * Find latest external data entry overall
     */
    @Query(value = "SELECT * FROM rm.externaldata ORDER BY timestamp DESC LIMIT 1", nativeQuery = true)
    Optional<ExternalData> findLatest();
}

