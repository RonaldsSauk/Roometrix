package be.kdg.programming3.int3t15.presentation.sensor;

import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.service.DeviceService;
import be.kdg.programming3.int3t15.service.SensorDataService;
import jakarta.servlet.http.HttpSession;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Base controller for sensor data functionality providing common utilities.
 * All sensor data controllers should extend this class to reuse authentication
 * and access control methods.
 *
 */
public abstract class SensorDataBaseController {

    protected static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    protected final SensorDataService sensorDataService;
    protected final DeviceService deviceService;

    protected SensorDataBaseController(SensorDataService sensorDataService, DeviceService deviceService) {
        this.sensorDataService = sensorDataService;
        this.deviceService = deviceService;
    }

    /**
     * Get the logged-in user from session.
     *
     * @param session the HTTP session
     * @return the User or null if not logged in
     */
    protected User getLoggedInUser(HttpSession session) {
        return (User) session.getAttribute("loggedInUser");
    }

    /**
     * Check if user has access to the specified device.
     *
     * @param user the user to check
     * @param deviceId the device ID to check access for
     * @return true if user has access, false otherwise
     */
    protected boolean userHasAccessToDevice(User user, Long deviceId) {
        if (user == null) return false;
        // Admin has access to all devices
        if (user.getRole() != null && user.getRole().equalsIgnoreCase("ADMIN")) {
            return true;
        }
        // Check if device belongs to user
        List<Long> userDeviceIds = deviceService.getDeviceIdsByUserId(user.getId());
        return userDeviceIds.contains(deviceId);
    }

    /**
     * Get device IDs for the current user.
     *
     * @param user the user
     * @return list of device IDs accessible by the user
     */
    protected List<Long> getUserDeviceIds(User user) {
        if (user == null) return List.of();
        if (user.getRole() != null && user.getRole().equalsIgnoreCase("ADMIN")) {
            return sensorDataService.getAllDeviceIds();
        }
        return deviceService.getDeviceIdsByUserId(user.getId());
    }
}

