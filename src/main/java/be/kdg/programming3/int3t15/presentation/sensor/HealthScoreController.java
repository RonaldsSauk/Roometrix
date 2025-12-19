package be.kdg.programming3.int3t15.presentation.sensor;

import be.kdg.programming3.int3t15.domain.Device;
import be.kdg.programming3.int3t15.domain.SensorData;
import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.service.AlertService;
import be.kdg.programming3.int3t15.service.DeviceService;
import be.kdg.programming3.int3t15.service.IndexEntryService;
import be.kdg.programming3.int3t15.service.SensorDataService;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * Controller for health score API endpoints.
 * Calculates and provides health scores based on sensor data.
 *
 * @author Roometrix Team
 */
@Controller
@Slf4j
@RequestMapping("/api/health-score")
public class HealthScoreController extends SensorDataBaseController {

    private final AlertService alertService;
    private final IndexEntryService indexEntryService;

    public HealthScoreController(SensorDataService sensorDataService,
                                 DeviceService deviceService,
                                 AlertService alertService,
                                 IndexEntryService indexEntryService) {
        super(sensorDataService, deviceService);
        this.alertService = alertService;
        this.indexEntryService = indexEntryService;
    }

    /**
     * Get health score for a room based on latest sensor data.
     */
    @GetMapping("/room/{roomId}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getHealthScore(@PathVariable Long roomId, HttpSession session) {
        User user = getLoggedInUser(session);
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "Not authenticated"));
        }

        log.info("Calculating health score for room {} for user {}", roomId, user.getId());

        Map<String, Object> response = new LinkedHashMap<>();

        // Get devices that belong to this user in this room
        List<Long> deviceIds = deviceService.getDeviceIdsByRoomAndUser(roomId, user.getId());
        log.debug("Found {} devices for user {} in room {}: {}", deviceIds.size(), user.getId(), roomId, deviceIds);

        if (deviceIds.isEmpty()) {
            // Fallback to all devices in room if user has no devices there
            deviceIds = deviceService.getDeviceIdsByRoom(roomId);
            log.debug("Fallback: Found {} devices in room {}: {}", deviceIds.size(), roomId, deviceIds);
        }

        if (deviceIds.isEmpty()) {
            log.warn("No devices found in room {} for health score calculation", roomId);
            response.put("success", false);
            response.put("message", "No devices in room");
            response.put("score", 0);
            return ResponseEntity.ok(response);
        }

        SensorData latest = sensorDataService.getAveragedLatestSensorData(deviceIds);
        if (latest == null) {
            log.warn("No sensor data available for devices {} in room {}", deviceIds, roomId);
            response.put("success", false);
            response.put("message", "No sensor data available");
            response.put("score", 0);
            return ResponseEntity.ok(response);
        }

        Double temp = latest.getTemperatureLast();
        Double hum = latest.getHumidityLast();
        Double co2 = latest.getCo2Last();
        Double noise = latest.getNoiseLast();
        Double tvoc = latest.getTvocLast();
        Integer occ = latest.getOccupancyLast();

        int score = alertService.calculateHealthScore(temp, hum, co2, noise, tvoc, occ);

        double comfortIndex = indexEntryService.calculateComfortIndex(temp, hum, co2, noise, tvoc, occ);
        double safetyIndex = indexEntryService.calculateSafetyIndex(temp, co2, tvoc);

        response.put("success", true);
        response.put("score", score);
        response.put("label", getHealthLabel(score));
        response.put("color", getHealthColor(score));

        response.put("comfortIndex", comfortIndex);
        response.put("comfortLabel", indexEntryService.getComfortLabel(comfortIndex));
        response.put("safetyIndex", safetyIndex);
        response.put("safetyLabel", indexEntryService.getSafetyLabel(safetyIndex));

        return ResponseEntity.ok(response);
    }

    /**
     * Get health score for a specific device.
     */
    @GetMapping("/device/{deviceId}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getHealthScoreForDevice(@PathVariable Long deviceId, HttpSession session) {
        User user = getLoggedInUser(session);
        if (!userHasAccessToDevice(user, deviceId)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "Access denied"));
        }

        log.info("Calculating health score for device {}", deviceId);

        Map<String, Object> response = new LinkedHashMap<>();

        SensorData latest = sensorDataService.findLatestByDeviceId(deviceId);
        if (latest == null) {
            response.put("success", false);
            response.put("message", "No sensor data available");
            response.put("score", 0);
            return ResponseEntity.ok(response);
        }

        Double temp = latest.getTemperatureLast();
        Double hum = latest.getHumidityLast();
        Double co2 = latest.getCo2Last();
        Double noise = latest.getNoiseLast();
        Double tvoc = latest.getTvocLast();
        Integer occ = latest.getOccupancyLast();

        int score = alertService.calculateHealthScore(temp, hum, co2, noise, tvoc, occ);

        double comfortIndex = indexEntryService.calculateComfortIndex(temp, hum, co2, noise, tvoc, occ);
        double safetyIndex = indexEntryService.calculateSafetyIndex(temp, co2, tvoc);

        response.put("success", true);
        response.put("score", score);
        response.put("label", getHealthLabel(score));
        response.put("color", getHealthColor(score));

        response.put("comfortIndex", comfortIndex);
        response.put("comfortLabel", indexEntryService.getComfortLabel(comfortIndex));
        response.put("safetyIndex", safetyIndex);
        response.put("safetyLabel", indexEntryService.getSafetyLabel(safetyIndex));

        // Check/create alerts based on current data
        Optional<Device> deviceOpt = deviceService.getDeviceById(deviceId);
        if (deviceOpt.isPresent() && deviceOpt.get().getRoom() != null) {
            alertService.checkAndCreateAlerts(
                deviceOpt.get().getRoom().getId(),
                temp, hum, co2, noise, tvoc, occ
            );
        }

        return ResponseEntity.ok(response);
    }

    // ==================== HELPER METHODS ====================

    private String getHealthLabel(int score) {
        if (score >= 90) return "Excellent";
        if (score >= 75) return "Good";
        if (score >= 60) return "Fair";
        if (score >= 40) return "Poor";
        return "Critical";
    }

    private String getHealthColor(int score) {
        if (score >= 90) return "#22c55e";
        if (score >= 75) return "#84cc16";
        if (score >= 60) return "#eab308";
        if (score >= 40) return "#f97316";
        return "#ef4444";
    }
}

