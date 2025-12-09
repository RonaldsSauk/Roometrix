package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.ExternalData;

import java.util.Optional;

public interface ExternalDataService {

    /**
     * Find latest external data for a specific location
     * @param locationId the location ID
     * @return optional external data
     */
    Optional<ExternalData> findLatestByLocationId(Long locationId);

    /**
     * Find latest external data overall
     * @return optional external data
     */
    Optional<ExternalData> findLatest();
}

