package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.Location;
import be.kdg.programming3.int3t15.domain.User;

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
     * Create a new location for a user
     */
    Location createLocation(String locationCode, String name, Double lat, Double lon, User user);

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

    /**
     * Get all locations belonging to a user
     */
    List<Location> getLocationsByUserId(Long userId);
}

