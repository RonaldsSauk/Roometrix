package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.Location;
import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.repository.LocationRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Implementation of LocationService
 */
@Service
@Slf4j
@Transactional
public class LocationServiceImpl implements LocationService {

    private final LocationRepository locationRepository;

    public LocationServiceImpl(LocationRepository locationRepository) {
        this.locationRepository = locationRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Location> getAllLocations() {
        return locationRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Location> getLocationById(Long id) {
        return locationRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Location> getLocationByCode(String locationCode) {
        return locationRepository.findByLocationCode(locationCode);
    }

    @Override
    public Location createLocation(String locationCode, String name, Double lat, Double lon, User user) {
        log.info("Creating new location: {} for user: {}", locationCode, user.getId());

        Location location = new Location();
        location.setLocationCode(locationCode);
        location.setName(name);
        location.setLat(lat);
        location.setLon(lon);
        location.setUser(user);

        return locationRepository.save(location);
    }

    @Override
    public Location updateLocation(Location location) {
        log.info("Updating location: {}", location.getId());
        return locationRepository.save(location);
    }

    @Override
    public Location updateLocation(Long locationId, String locationCode, String name, Double lat, Double lon) {
        log.info("Updating location: {}", locationId);

        Location location = locationRepository.findById(locationId)
                .orElseThrow(() -> new IllegalArgumentException("Location not found with id: " + locationId));

        // Check if location code is changing and if new code already exists
        if (!location.getLocationCode().equals(locationCode) && locationRepository.existsByLocationCode(locationCode)) {
            throw new IllegalArgumentException("Location with code " + locationCode + " already exists");
        }

        location.setLocationCode(locationCode);
        location.setName(name);
        location.setLat(lat);
        location.setLon(lon);

        return locationRepository.save(location);
    }

    @Override
    public void deleteLocation(Long id) {
        log.info("Deleting location: {}", id);
        locationRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean locationCodeExists(String locationCode) {
        return locationRepository.existsByLocationCode(locationCode);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Location> getLocationsByUserId(Long userId) {
        return locationRepository.findByUserId(userId);
    }
}

