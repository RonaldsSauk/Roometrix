package be.kdg.programming3.int3t15.presentation.sensor;

import be.kdg.programming3.int3t15.domain.ExternalData;
import be.kdg.programming3.int3t15.domain.Room;
import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.service.DeviceService;
import be.kdg.programming3.int3t15.service.ExternalDataService;
import be.kdg.programming3.int3t15.service.RoomService;
import be.kdg.programming3.int3t15.service.SensorDataService;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Controller for external weather data API endpoints.
 * Handles external temperature and humidity data from weather sources.
 *
 */
@Controller
@Slf4j
@RequestMapping("/api/sensor-data")
public class ExternalDataController extends SensorDataBaseController {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final ExternalDataService externalDataService;
    private final RoomService roomService;

    public ExternalDataController(SensorDataService sensorDataService,
                                  DeviceService deviceService,
                                  ExternalDataService externalDataService,
                                  RoomService roomService) {
        super(sensorDataService, deviceService);
        this.externalDataService = externalDataService;
        this.roomService = roomService;
    }

    /**
     * Get external weather data for a specific room's location.
     */
    @GetMapping("/room/{roomId}/external")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getExternalDataForRoom(@PathVariable Long roomId, HttpSession session) {
        User user = getLoggedInUser(session);
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "Not authenticated"));
        }

        log.info("Fetching external data for room {}", roomId);

        Map<String, Object> response = new LinkedHashMap<>();

        Optional<Room> roomOpt = roomService.getRoomById(roomId);
        if (roomOpt.isEmpty()) {
            response.put("success", false);
            response.put("message", "Room not found");
            return ResponseEntity.ok(response);
        }

        Room room = roomOpt.get();

        if (room.getLocation() == null) {
            response.put("success", false);
            response.put("message", "Room has no location assigned");
            return ResponseEntity.ok(response);
        }

        Long locationId = room.getLocation().getId();

        Optional<ExternalData> externalDataOpt = externalDataService.findLatestByLocationId(locationId);

        if (externalDataOpt.isEmpty()) {
            response.put("success", false);
            response.put("message", "No external data available for this location");
            return ResponseEntity.ok(response);
        }

        ExternalData externalData = externalDataOpt.get();

        response.put("success", true);
        response.put("locationId", locationId);
        response.put("locationName", room.getLocation().getName());

        Map<String, Object> extTempData = new LinkedHashMap<>();
        extTempData.put("value", externalData.getExternalTemperature());
        extTempData.put("unit", "°C");
        response.put("externalTemperature", extTempData);

        Map<String, Object> extHumidityData = new LinkedHashMap<>();
        extHumidityData.put("value", externalData.getExternalHumidity());
        extHumidityData.put("unit", "%");
        response.put("externalHumidity", extHumidityData);

        response.put("source", externalData.getExternalSource());
        response.put("timestamp", externalData.getTimestamp() != null ?
                externalData.getTimestamp().format(DATE_FORMATTER) : null);

        return ResponseEntity.ok(response);
    }

    /**
     * Get latest external weather data (aggregated view).
     */
    @GetMapping("/external/latest")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getLatestExternalData(HttpSession session) {
        User user = getLoggedInUser(session);
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "Not authenticated"));
        }

        log.info("Fetching latest external data");

        Map<String, Object> response = new LinkedHashMap<>();

        Optional<ExternalData> externalDataOpt = externalDataService.findLatest();

        if (externalDataOpt.isEmpty()) {
            response.put("success", false);
            response.put("message", "No external data available");
            return ResponseEntity.ok(response);
        }

        ExternalData externalData = externalDataOpt.get();

        response.put("success", true);

        Map<String, Object> extTempData = new LinkedHashMap<>();
        extTempData.put("value", externalData.getExternalTemperature());
        extTempData.put("unit", "°C");
        response.put("externalTemperature", extTempData);

        Map<String, Object> extHumidityData = new LinkedHashMap<>();
        extHumidityData.put("value", externalData.getExternalHumidity());
        extHumidityData.put("unit", "%");
        response.put("externalHumidity", extHumidityData);

        response.put("source", externalData.getExternalSource());
        response.put("timestamp", externalData.getTimestamp() != null ?
                externalData.getTimestamp().format(DATE_FORMATTER) : null);

        if (externalData.getLocation() != null) {
            response.put("locationId", externalData.getLocation().getId());
            response.put("locationName", externalData.getLocation().getName());
        }

        return ResponseEntity.ok(response);
    }
}

