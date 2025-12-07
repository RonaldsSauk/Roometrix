package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.Location;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for Location management
 */
public interface LocationService {

    /**
     * Get all locations
     */
    List<Location> getAllLocations();

    /**
     * Get location by ID
     */
    Optional<Location> getLocationById(Long id);

    /**
     * Get location by code
     */
    Optional<Location> getLocationByCode(String locationCode);

    /**
     * Create a new location
     */
    Location createLocation(String locationCode, String name, Double lat, Double lon);

    /**
     * Update location
     */
    Location updateLocation(Location location);

    /**
     * Update location details
     */
    Location updateLocation(Long locationId, String locationCode, String name, Double lat, Double lon);

    /**
     * Delete location
     */
    void deleteLocation(Long id);

    /**
     * Check if location code exists
     */
    boolean locationCodeExists(String locationCode);
}

