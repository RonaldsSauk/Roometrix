package be.kdg.programming3.int3t15.presentation;

import be.kdg.programming3.int3t15.domain.Device;
import be.kdg.programming3.int3t15.domain.Location;
import be.kdg.programming3.int3t15.domain.Room;
import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.service.DeviceService;
import be.kdg.programming3.int3t15.service.LocationService;
import be.kdg.programming3.int3t15.service.RoomService;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

    public DeviceManagementController(DeviceService deviceService,
                                       RoomService roomService,
                                       LocationService locationService) {
        this.deviceService = deviceService;
        this.roomService = roomService;
        this.locationService = locationService;
    }

    /**
     * Device and Room management page
     */
    @GetMapping("/device-management")
    public String showDeviceManagement(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login";
        }

        List<Device> devices = deviceService.getAllDevices();
        List<Room> rooms = roomService.getAllRooms();
        List<Location> locations = locationService.getAllLocations();

        model.addAttribute("user", user);
        model.addAttribute("devices", devices);
        model.addAttribute("rooms", rooms);
        model.addAttribute("locations", locations);

        log.info("Showing device management page for user: {}", user.getId());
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

            // Validate device ID and serial number pair
            if (!deviceService.validateDeviceCredentials(deviceId, serialNumber)) {
                redirectAttributes.addFlashAttribute("error",
                    "Invalid Device ID and Serial Number combination. Please check your device documentation.");
                return "redirect:/pages/device-management";
            }

            if (deviceService.serialNumberExists(serialNumber)) {
                redirectAttributes.addFlashAttribute("error", "Device with this serial number already exists");
                return "redirect:/pages/device-management";
            }

            Room room = roomService.getRoomById(roomId)
                    .orElseThrow(() -> new IllegalArgumentException("Room not found"));

            deviceService.createDevice(serialNumber, "Roometrix Sensor", room);

            redirectAttributes.addFlashAttribute("success", "Device added successfully");
            log.info("Device added successfully: {}", serialNumber);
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
            log.info("Adding new room: roomNumber={}, locationId={}", roomNumber, locationId);

            if (roomService.roomNumberExists(roomNumber)) {
                redirectAttributes.addFlashAttribute("error", "Room with this number already exists");
                return "redirect:/pages/device-management";
            }

            Location location = locationService.getLocationById(locationId)
                    .orElseThrow(() -> new IllegalArgumentException("Location not found"));

            roomService.createRoom(roomNumber, floor, capacity, location);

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
            log.info("Adding new location: locationCode={}", locationCode);

            if (locationService.locationCodeExists(locationCode)) {
                redirectAttributes.addFlashAttribute("error", "Location with this code already exists");
                return "redirect:/pages/device-management";
            }

            locationService.createLocation(locationCode, locationName, lat, lon);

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

