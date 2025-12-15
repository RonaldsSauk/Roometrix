package be.kdg.programming3.int3t15.presentation;

import be.kdg.programming3.int3t15.domain.*;
import be.kdg.programming3.int3t15.repository.DeviceRepository;
import be.kdg.programming3.int3t15.service.DeviceService;
import be.kdg.programming3.int3t15.service.LocationService;
import be.kdg.programming3.int3t15.service.RoomService;
import be.kdg.programming3.int3t15.service.SensorDataService;
import be.kdg.programming3.int3t15.service.SubscriptionServiceImpl;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;
import java.util.Optional;

/**
 * Controller for Device and Room management
 */
@Controller
@Slf4j
@RequestMapping("/pages")
public class DeviceManagementController {

    private final DeviceService deviceService;
    private final RoomService roomService;
    private final LocationService locationService;
    private final SensorDataService sensorDataService;
    private final SubscriptionServiceImpl subscriptionServiceImpl;
    private final DeviceRepository deviceRepository;

    public DeviceManagementController(DeviceService deviceService,
                                       RoomService roomService,
                                       LocationService locationService,
                                       SensorDataService sensorDataService,
                                       SubscriptionServiceImpl subscriptionServiceImpl,
                                       DeviceRepository deviceRepository) {
        this.deviceService = deviceService;
        this.roomService = roomService;
        this.locationService = locationService;
        this.sensorDataService = sensorDataService;
        this.subscriptionServiceImpl = subscriptionServiceImpl;
        this.deviceRepository = deviceRepository;
    }

    /**
     * Device and Room management page
     * Note: Admin users should not access this page
     */
    @GetMapping("/device-management")
    public String showDeviceManagement(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login";
        }

        // Admin should not access device management - redirect to admin dashboard
        if (user.getRole() != null && user.getRole().equalsIgnoreCase("ADMIN")) {
            log.info("Admin user tried to access device management, redirecting to admin dashboard");
            return "redirect:/admin/dashboard";
        }

        // Get devices for current user through subscription (excluding ToRegister status)
        List<Device> devices = deviceService.getRegisteredDevicesByUserId(user.getId());

        // Update device status and lastSeen based on sensor data (15 minutes threshold)
        deviceService.updateDevicesStatusFromSensorData(devices, 15);

        log.info("User {} has {} registered devices", user.getId(), devices.size());

        // Get rooms and locations belonging to this user
        List<Room> userRooms = roomService.getRoomsByUserId(user.getId());
        List<Location> userLocations = locationService.getLocationsByUserId(user.getId());

        // Get device limit info from subscription
        Optional<Subscription> currentSubOpt = subscriptionServiceImpl.getUserSubscription(user);
        int maxDevices = 2; // Default for Freemium
        String planName = "Freemium";
        if (currentSubOpt.isPresent() && currentSubOpt.get().getPlan() != null) {
            Subscription currentSubscription = currentSubOpt.get();
            maxDevices = currentSubscription.getPlan().getMaxDevices() != null
                ? currentSubscription.getPlan().getMaxDevices() : 2;
            planName = currentSubscription.getPlan().getName();
        }
        int currentDeviceCount = devices.size();
        boolean canAddDevice = currentDeviceCount < maxDevices;

        model.addAttribute("user", user);
        model.addAttribute("devices", devices);
        model.addAttribute("rooms", userRooms);
        model.addAttribute("locations", userLocations);
        model.addAttribute("allRooms", userRooms);
        model.addAttribute("allLocations", userLocations);

        // Device limit attributes
        model.addAttribute("maxDevices", maxDevices);
        model.addAttribute("currentDeviceCount", currentDeviceCount);
        model.addAttribute("canAddDevice", canAddDevice);
        model.addAttribute("planName", planName);

        log.info("Showing device management page for user: {} with {} devices, {} rooms, {} locations",
                user.getId(), devices.size(), userRooms.size(), userLocations.size());
        return "user/device-management";
    }

    // ==================== DEVICE ENDPOINTS ====================

    /**
     * Add a new device
     */
    @PostMapping("/device-management/add-device")
    public String addDevice(@RequestParam String deviceId,
                            @RequestParam String serialNumber,
                            @RequestParam Long roomId,
                            RedirectAttributes redirectAttributes,
                            HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login";
        }

        try {
            log.info("Adding new device: deviceId={}, serialNumber={}, roomId={}", deviceId, serialNumber, roomId);

            // Check device limit based on subscription plan
            Optional<Subscription> currentSubOpt = subscriptionServiceImpl.getUserSubscription(user);
            int maxDevices = 2; // Default for Freemium
            String planName = "Freemium";
            if (currentSubOpt.isPresent() && currentSubOpt.get().getPlan() != null) {
                Subscription currentSubscription = currentSubOpt.get();
                maxDevices = currentSubscription.getPlan().getMaxDevices() != null
                    ? currentSubscription.getPlan().getMaxDevices() : 2;
                planName = currentSubscription.getPlan().getName();
            }

            int currentDeviceCount = deviceRepository.countRegisteredDevicesByUserId(user.getId());
            if (currentDeviceCount >= maxDevices) {
                redirectAttributes.addFlashAttribute("error",
                    "Device limit reached! Your " + planName + " plan allows maximum " + maxDevices +
                    " device(s). You currently have " + currentDeviceCount + " device(s). " +
                    "Please upgrade your subscription or remove existing devices first.");
                return "redirect:/pages/device-management";
            }

            // Validate device ID and serial number pair
            if (!deviceService.validateDeviceCredentials(deviceId, serialNumber)) {
                redirectAttributes.addFlashAttribute("error",
                    "Invalid Device ID and Serial Number combination. Please check your device documentation.");
                return "redirect:/pages/device-management";
            }

            Room room = roomService.getRoomById(roomId)
                    .orElseThrow(() -> new IllegalArgumentException("Room not found"));

            // Check if device already exists (e.g., purchased in store with ToRegister status)
            Optional<Device> existingDevice = deviceService.getDeviceBySerialNumber(serialNumber);

            if (existingDevice.isPresent()) {
                Device device = existingDevice.get();

                // If device is in ToRegister status, register it (update status and assign to room/user)
                if ("ToRegister".equals(device.getStatus())) {
                    deviceService.registerExistingDevice(serialNumber, room, user.getId());
                    redirectAttributes.addFlashAttribute("success", "Device registered successfully");
                    log.info("Existing device registered: {}", serialNumber);
                } else {
                    // Device already registered
                    redirectAttributes.addFlashAttribute("error", "Device with this serial number is already registered");
                }
            } else {
                // Create new device
                deviceService.createDeviceForUser(serialNumber, "Roometrix Sensor", room, user.getId());
                redirectAttributes.addFlashAttribute("success", "Device added successfully");
                log.info("New device added: {}", serialNumber);
            }
        } catch (Exception e) {
            log.error("Error adding device", e);
            redirectAttributes.addFlashAttribute("error", "Failed to add device: " + e.getMessage());
        }

        return "redirect:/pages/device-management";
    }

    /**
     * Update device
     */
    @PostMapping("/device-management/update-device")
    public String updateDevice(@RequestParam Long deviceId,
                               @RequestParam Long roomId,
                               RedirectAttributes redirectAttributes,
                               HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login";
        }

        try {
            log.info("Updating device: id={}", deviceId);

            Device device = deviceService.getDeviceById(deviceId)
                    .orElseThrow(() -> new IllegalArgumentException("Device not found"));

            Room room = roomService.getRoomById(roomId)
                    .orElseThrow(() -> new IllegalArgumentException("Room not found"));

            // Only allow room assignment change, serial number is immutable
            device.setRoom(room);
            deviceService.updateDevice(device);

            redirectAttributes.addFlashAttribute("success", "Device updated successfully");
            log.info("Device updated successfully: {}", deviceId);
        } catch (Exception e) {
            log.error("Error updating device", e);
            redirectAttributes.addFlashAttribute("error", "Failed to update device: " + e.getMessage());
        }

        return "redirect:/pages/device-management";
    }

    /**
     * Delete device
     */
    @PostMapping("/device-management/delete-device")
    public String deleteDevice(@RequestParam Long deviceId,
                               RedirectAttributes redirectAttributes,
                               HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login";
        }

        try {
            log.info("Deleting device: id={}", deviceId);
            deviceService.deleteDevice(deviceId);
            redirectAttributes.addFlashAttribute("success", "Device deleted successfully");
            log.info("Device deleted successfully: {}", deviceId);
        } catch (Exception e) {
            log.error("Error deleting device", e);
            redirectAttributes.addFlashAttribute("error", "Failed to delete device: " + e.getMessage());
        }

        return "redirect:/pages/device-management";
    }

    // ==================== ROOM ENDPOINTS ====================

    /**
     * Add a new room with existing location
     */
    @PostMapping("/device-management/add-room")
    public String addRoom(@RequestParam String roomNumber,
                          @RequestParam int floor,
                          @RequestParam int capacity,
                          @RequestParam Long locationId,
                          RedirectAttributes redirectAttributes,
                          HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login";
        }

        try {
            log.info("Adding new room: roomNumber={}, locationId={} for user={}", roomNumber, locationId, user.getId());

            Location location = locationService.getLocationById(locationId)
                    .orElseThrow(() -> new IllegalArgumentException("Location not found"));

            roomService.createRoom(roomNumber, floor, capacity, location, user);

            redirectAttributes.addFlashAttribute("success", "Room added successfully");
            log.info("Room added successfully: {}", roomNumber);
        } catch (Exception e) {
            log.error("Error adding room", e);
            redirectAttributes.addFlashAttribute("error", "Failed to add room: " + e.getMessage());
        }

        return "redirect:/pages/device-management";
    }

    /**
     * Update room
     */
    @PostMapping("/device-management/update-room")
    public String updateRoom(@RequestParam Long roomId,
                             @RequestParam String roomNumber,
                             @RequestParam int floor,
                             @RequestParam int capacity,
                             @RequestParam Long locationId,
                             RedirectAttributes redirectAttributes,
                             HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login";
        }

        try {
            log.info("Updating room: id={}", roomId);

            roomService.updateRoom(roomId, roomNumber, floor, capacity, locationId);

            redirectAttributes.addFlashAttribute("success", "Room updated successfully");
            log.info("Room updated successfully: {}", roomId);
        } catch (Exception e) {
            log.error("Error updating room", e);
            redirectAttributes.addFlashAttribute("error", "Failed to update room: " + e.getMessage());
        }

        return "redirect:/pages/device-management";
    }

    /**
     * Delete room
     */
    @PostMapping("/device-management/delete-room")
    public String deleteRoom(@RequestParam Long roomId,
                             RedirectAttributes redirectAttributes,
                             HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login";
        }

        try {
            log.info("Deleting room: id={}", roomId);
            roomService.deleteRoom(roomId);
            redirectAttributes.addFlashAttribute("success", "Room deleted successfully");
            log.info("Room deleted successfully: {}", roomId);
        } catch (Exception e) {
            log.error("Error deleting room", e);
            redirectAttributes.addFlashAttribute("error", "Failed to delete room: " + e.getMessage());
        }

        return "redirect:/pages/device-management";
    }

    // ==================== LOCATION ENDPOINTS ====================

    /**
     * Add a new location
     */
    @PostMapping("/device-management/add-location")
    public String addLocation(@RequestParam String locationCode,
                              @RequestParam String locationName,
                              @RequestParam(required = false) Double lat,
                              @RequestParam(required = false) Double lon,
                              RedirectAttributes redirectAttributes,
                              HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login";
        }

        try {
            log.info("Adding new location: locationCode={} for user={}", locationCode, user.getId());

            locationService.createLocation(locationCode, locationName, lat, lon, user);

            redirectAttributes.addFlashAttribute("success", "Location added successfully");
            log.info("Location added successfully: {}", locationCode);
        } catch (Exception e) {
            log.error("Error adding location", e);
            redirectAttributes.addFlashAttribute("error", "Failed to add location: " + e.getMessage());
        }

        return "redirect:/pages/device-management";
    }

    /**
     * Update location
     */
    @PostMapping("/device-management/update-location")
    public String updateLocation(@RequestParam Long locationId,
                                 @RequestParam String locationCode,
                                 @RequestParam String locationName,
                                 @RequestParam(required = false) Double lat,
                                 @RequestParam(required = false) Double lon,
                                 RedirectAttributes redirectAttributes,
                                 HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login";
        }

        try {
            log.info("Updating location: id={}", locationId);

            locationService.updateLocation(locationId, locationCode, locationName, lat, lon);

            redirectAttributes.addFlashAttribute("success", "Location updated successfully");
            log.info("Location updated successfully: {}", locationId);
        } catch (Exception e) {
            log.error("Error updating location", e);
            redirectAttributes.addFlashAttribute("error", "Failed to update location: " + e.getMessage());
        }

        return "redirect:/pages/device-management";
    }

    /**
     * Delete location
     */
    @PostMapping("/device-management/delete-location")
    public String deleteLocation(@RequestParam Long locationId,
                                 RedirectAttributes redirectAttributes,
                                 HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login";
        }

        try {
            log.info("Deleting location: id={}", locationId);
            locationService.deleteLocation(locationId);
            redirectAttributes.addFlashAttribute("success", "Location deleted successfully");
            log.info("Location deleted successfully: {}", locationId);
        } catch (Exception e) {
            log.error("Error deleting location", e);
            redirectAttributes.addFlashAttribute("error", "Failed to delete location: " + e.getMessage());
        }

        return "redirect:/pages/device-management";
    }

    // ==================== API ENDPOINTS ====================

    /**
     * Get rooms by location (for AJAX)
     */
    @GetMapping("/api/rooms-by-location/{locationId}")
    @ResponseBody
    public ResponseEntity<List<Room>> getRoomsByLocation(@PathVariable Long locationId) {
        List<Room> rooms = roomService.getRoomsByLocation(locationId);
        return ResponseEntity.ok(rooms);
    }

    /**
     * Get all rooms (for AJAX)
     */
    @GetMapping("/api/rooms")
    @ResponseBody
    public ResponseEntity<List<Room>> getAllRooms() {
        List<Room> rooms = roomService.getAllRooms();
        return ResponseEntity.ok(rooms);
    }

    /**
     * Get all locations (for AJAX)
     */
    @GetMapping("/api/locations")
    @ResponseBody
    public ResponseEntity<List<Location>> getAllLocations() {
        List<Location> locations = locationService.getAllLocations();
        return ResponseEntity.ok(locations);
    }

    // ==================== OCCUPANCY ENDPOINTS ====================

    /**
     * Reset occupancy for a room (set to 0)
     */
    @PostMapping("/device-management/reset-occupancy")
    public String resetOccupancy(@RequestParam Long roomId,
                                 RedirectAttributes redirectAttributes,
                                 HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login";
        }

        try {
            log.info("Resetting occupancy for room: id={}", roomId);

            // Get device IDs for this room
            List<Long> deviceIds = deviceService.getDeviceIdsByRoom(roomId);

            if (deviceIds.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "No devices found in this room");
                return "redirect:/pages/device-management";
            }

            boolean success = sensorDataService.updateOccupancyForDevices(deviceIds, 0);

            if (success) {
                redirectAttributes.addFlashAttribute("success", "Occupancy reset to 0 successfully");
                log.info("Occupancy reset successfully for room: {}", roomId);
            } else {
                redirectAttributes.addFlashAttribute("error", "Failed to reset occupancy");
            }
        } catch (Exception e) {
            log.error("Error resetting occupancy for room {}", roomId, e);
            redirectAttributes.addFlashAttribute("error", "Failed to reset occupancy: " + e.getMessage());
        }

        return "redirect:/pages/device-management";
    }

    /**
     * Set occupancy for a room to a specific value
     */
    @PostMapping("/device-management/set-occupancy")
    public String setOccupancy(@RequestParam Long roomId,
                               @RequestParam Integer occupancy,
                               RedirectAttributes redirectAttributes,
                               HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login";
        }

        try {
            log.info("Setting occupancy for room: id={} to {}", roomId, occupancy);

            if (occupancy < 0) {
                redirectAttributes.addFlashAttribute("error", "Occupancy cannot be negative");
                return "redirect:/pages/device-management";
            }

            // Get device IDs for this room
            List<Long> deviceIds = deviceService.getDeviceIdsByRoom(roomId);

            if (deviceIds.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "No devices found in this room");
                return "redirect:/pages/device-management";
            }

            boolean success = sensorDataService.updateOccupancyForDevices(deviceIds, occupancy);

            if (success) {
                redirectAttributes.addFlashAttribute("success", "Occupancy set to " + occupancy + " successfully");
                log.info("Occupancy set successfully for room: {} to {}", roomId, occupancy);
            } else {
                redirectAttributes.addFlashAttribute("error", "Failed to set occupancy");
            }
        } catch (Exception e) {
            log.error("Error setting occupancy for room {}", roomId, e);
            redirectAttributes.addFlashAttribute("error", "Failed to set occupancy: " + e.getMessage());
        }

        return "redirect:/pages/device-management";
    }

    /**
     * Check if serial number exists (for AJAX validation)
     */
    @GetMapping("/api/check-serial/{serialNumber}")
    @ResponseBody
    public ResponseEntity<Map<String, Boolean>> checkSerialNumber(@PathVariable String serialNumber) {
        Map<String, Boolean> response = new HashMap<>();
        response.put("exists", deviceService.serialNumberExists(serialNumber));
        return ResponseEntity.ok(response);
    }

    /**
     * Validate device ID and serial number pair (for AJAX validation)
     */
    @GetMapping("/api/validate-device")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> validateDevice(
            @RequestParam String deviceId,
            @RequestParam String serialNumber) {
        Map<String, Object> response = new HashMap<>();
        boolean valid = deviceService.validateDeviceCredentials(deviceId, serialNumber);
        response.put("valid", valid);
        if (!valid) {
            response.put("message", "Device ID and Serial Number do not match");
        }
        return ResponseEntity.ok(response);
    }
}

