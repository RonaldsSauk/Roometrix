package be.kdg.programming3.int3t15.presentation.sensor;

import be.kdg.programming3.int3t15.domain.Room;
import be.kdg.programming3.int3t15.domain.SensorData;
import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.service.DeviceService;
import be.kdg.programming3.int3t15.service.SensorDataService;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Controller for sensor data analytics API endpoints.
 * Handles combined metrics, distribution, correlation, predictions, forecasts, and heatmaps.
 *
 */
@Controller
@Slf4j
@RequestMapping("/api/sensor-data")
public class SensorAnalyticsController extends SensorDataBaseController {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final Random random = new Random(42);

    public SensorAnalyticsController(SensorDataService sensorDataService, DeviceService deviceService) {
        super(sensorDataService, deviceService);
    }

    /**
     * Get combined metrics data (normalized for multi-line chart).
     */
    @GetMapping("/{deviceId}/combined-metrics")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getCombinedMetrics(
            @PathVariable Long deviceId,
            @RequestParam(defaultValue = "24h") String period,
            HttpSession session) {

        User user = getLoggedInUser(session);
        if (!userHasAccessToDevice(user, deviceId)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "Access denied to this device"));
        }

        log.info("Fetching combined metrics for device {} with period {}", deviceId, period);

        List<SensorData> data = sensorDataService.findByDeviceIdWithTimeRange(deviceId, period);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("deviceId", deviceId);
        response.put("period", period);

        List<String> labels = new ArrayList<>();
        List<Double> temperatureData = new ArrayList<>();
        List<Double> humidityData = new ArrayList<>();
        List<Double> co2Data = new ArrayList<>();
        List<Double> noiseData = new ArrayList<>();
        List<Double> tvocData = new ArrayList<>();
        List<Double> occupancyData = new ArrayList<>();

        for (SensorData reading : data) {
            labels.add(reading.getTimestamp().format(DATE_FORMATTER));
            temperatureData.add(reading.getTemperatureLast());
            humidityData.add(reading.getHumidityLast());
            co2Data.add(reading.getCo2Last());
            noiseData.add(reading.getNoiseLast());
            tvocData.add(reading.getTvocLast());
            occupancyData.add(reading.getOccupancyLast() != null ? reading.getOccupancyLast().doubleValue() : null);
        }

        List<Map<String, Object>> datasets = new ArrayList<>();
        datasets.add(createDataset("Temperature", temperatureData, "#1565C0", "°C"));
        datasets.add(createDataset("Humidity", humidityData, "#2E7D32", "%"));
        datasets.add(createDataset("CO₂", co2Data, "#F57C00", "ppm"));
        datasets.add(createDataset("Noise", noiseData, "#C62828", "dB"));
        datasets.add(createDataset("TVOC", tvocData, "#7B1FA2", "ppb"));
        datasets.add(createDataset("Occupancy", occupancyData, "#6A1B9A", "people"));

        response.put("labels", labels);
        response.put("datasets", datasets);
        response.put("statistics", calculateStatistics(temperatureData, humidityData, co2Data, noiseData, tvocData, occupancyData));

        return ResponseEntity.ok(response);
    }

    /**
     * Get placeholder data for distribution charts.
     */
    @GetMapping("/{deviceId}/distribution")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getDistributionData(@PathVariable Long deviceId) {
        log.info("Fetching distribution data (placeholder) for device {}", deviceId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("placeholder", true);
        response.put("message", "Distribution analysis coming soon");

        response.put("temperatureDistribution", generateMockHistogramData(18, 26, 10));
        response.put("humidityDistribution", generateMockHistogramData(30, 70, 10));
        response.put("co2Distribution", generateMockHistogramData(300, 600, 10));
        response.put("noiseDistribution", generateMockHistogramData(40, 70, 10));

        return ResponseEntity.ok(response);
    }

    /**
     * Get placeholder data for correlation analysis.
     */
    @GetMapping("/{deviceId}/correlation")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getCorrelationData(@PathVariable Long deviceId, HttpSession session) {
        User user = getLoggedInUser(session);
        if (!userHasAccessToDevice(user, deviceId)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "Access denied"));
        }
        log.info("Fetching correlation data (placeholder) for device {}", deviceId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("placeholder", true);
        response.put("message", "Correlation analysis coming soon");

        Map<String, Map<String, Double>> correlationMatrix = new LinkedHashMap<>();
        String[] metrics = {"Temperature", "Humidity", "CO₂", "Noise", "Occupancy"};

        for (String metric1 : metrics) {
            Map<String, Double> row = new LinkedHashMap<>();
            for (String metric2 : metrics) {
                if (metric1.equals(metric2)) {
                    row.put(metric2, 1.0);
                } else {
                    row.put(metric2, Math.round((random.nextDouble() * 2 - 1) * 100) / 100.0);
                }
            }
            correlationMatrix.put(metric1, row);
        }

        response.put("correlationMatrix", correlationMatrix);
        response.put("scatterData", generateMockScatterData());

        return ResponseEntity.ok(response);
    }

    /**
     * Get placeholder data for predictive analytics.
     */
    @GetMapping("/{deviceId}/predictive")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getPredictiveData(@PathVariable Long deviceId, HttpSession session) {
        User user = getLoggedInUser(session);
        if (!userHasAccessToDevice(user, deviceId)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "Access denied"));
        }
        log.info("Fetching predictive data (placeholder) for device {}", deviceId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("placeholder", true);
        response.put("message", "Predictive analytics coming soon");

        response.put("comfortIndex", 78);
        response.put("safetyIndex", 92);
        response.put("comfortForecast", generateMockForecastData(12, 70, 85));
        response.put("safetyForecast", generateMockForecastData(12, 85, 98));

        return ResponseEntity.ok(response);
    }

    /**
     * Get placeholder data for 24-hour forecast.
     */
    @GetMapping("/{deviceId}/forecast")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getForecastData(@PathVariable Long deviceId, HttpSession session) {
        User user = getLoggedInUser(session);
        if (!userHasAccessToDevice(user, deviceId)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "Access denied"));
        }
        log.info("Fetching forecast data (placeholder) for device {}", deviceId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("placeholder", true);
        response.put("message", "24-hour forecast coming soon");

        List<String> labels = new ArrayList<>();
        for (int i = 0; i < 24; i++) {
            labels.add(String.format("%02d:00", i));
        }

        List<Map<String, Object>> datasets = new ArrayList<>();
        datasets.add(createDataset("Temperature", generateMockForecastData(24, 18, 26), "#1565C0", "°C"));
        datasets.add(createDataset("CO₂", generateMockForecastData(24, 350, 550), "#F57C00", "ppm"));
        datasets.add(createDataset("Occupancy", generateMockForecastData(24, 10, 95), "#7B1FA2", "people"));

        response.put("labels", labels);
        response.put("datasets", datasets);

        return ResponseEntity.ok(response);
    }

    /**
     * Get room occupancy heatmap data.
     */
    @GetMapping("/rooms/occupancy-heatmap")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getRoomOccupancyHeatmap(HttpSession session) {
        log.info("Fetching room occupancy heatmap data");

        User user = getLoggedInUser(session);
        List<Long> userDeviceIds = getUserDeviceIds(user);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("serverTime", LocalDateTime.now().toString());

        List<SensorData> latestReadings = userDeviceIds.isEmpty()
                ? List.of()
                : sensorDataService.findLatestReadingsForDevices(userDeviceIds);

        Map<Long, Long> deviceToRoomId = new HashMap<>();
        Map<Long, Room> roomsById = new HashMap<>();

        for (Long deviceId : userDeviceIds) {
            deviceService.getDeviceById(deviceId).ifPresent(device -> {
                Room room = device.getRoom();
                if (room != null && room.getId() != null) {
                    deviceToRoomId.put(deviceId, room.getId());
                    roomsById.put(room.getId(), room);
                }
            });
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime twoMinutesAgo = now.minusMinutes(2);

        Map<Long, List<SensorData>> readingsByRoom = new HashMap<>();
        for (SensorData reading : latestReadings) {
            Long deviceId = reading.getDeviceId();
            Long roomId = deviceToRoomId.get(deviceId);
            readingsByRoom.computeIfAbsent(Objects.requireNonNullElseGet(roomId, () -> -deviceId), k -> new ArrayList<>()).add(reading);
        }

        List<Map<String, Object>> rooms = new ArrayList<>();
        int freshSensors = 0, staleSensors = 0, offlineSensors = 0;

        for (Map.Entry<Long, List<SensorData>> entry : readingsByRoom.entrySet()) {
            Long roomId = entry.getKey();
            List<SensorData> roomReadings = entry.getValue();

            Map<String, Object> roomData = buildRoomData(roomId, roomReadings, roomsById, twoMinutesAgo);
            rooms.add(roomData);

            String status = (String) roomData.get("dataStatus");
            switch (status) {
                case "fresh" -> freshSensors++;
                case "stale" -> staleSensors++;
                default -> offlineSensors++;
            }
        }

        response.put("rooms", rooms);
        response.put("totalRooms", rooms.size());

        String overallStatus = freshSensors == rooms.size() && !rooms.isEmpty() ? "green"
                : freshSensors > 0 ? "yellow" : "red";

        response.put("dataStatus", Map.of(
                "overall", overallStatus,
                "fresh", freshSensors,
                "stale", staleSensors,
                "offline", offlineSensors,
                "total", rooms.size()
        ));

        return ResponseEntity.ok(response);
    }

    // ==================== HELPER METHODS ====================

    private Map<String, Object> buildRoomData(Long roomId, List<SensorData> roomReadings,
                                               Map<Long, Room> roomsById, LocalDateTime twoMinutesAgo) {
        Map<String, Object> roomData = new LinkedHashMap<>();
        Room room = roomsById.get(roomId);

        String roomName;
        int maxCapacity;
        List<Long> deviceIds = new ArrayList<>();

        if (room != null) {
            roomName = room.getLocation() != null && room.getLocation().getName() != null
                    ? room.getRoomNumber() + " - " + room.getLocation().getName()
                    : room.getRoomNumber() != null ? room.getRoomNumber() : "Room " + roomId;
            maxCapacity = room.getCapacity() > 0 ? room.getCapacity() : 30;
        } else {
            roomName = "Device " + (-roomId);
            maxCapacity = 30;
        }

        for (SensorData reading : roomReadings) {
            deviceIds.add(reading.getDeviceId());
        }

        double avgOccupancy = roomReadings.stream()
                .map(SensorData::getOccupancyLast)
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .average().orElse(0);

        Double avgTemp = roomReadings.stream().map(SensorData::getTemperatureLast).filter(Objects::nonNull)
                .mapToDouble(Double::doubleValue).average().stream().boxed().findFirst().orElse(null);
        Double avgHum = roomReadings.stream().map(SensorData::getHumidityLast).filter(Objects::nonNull)
                .mapToDouble(Double::doubleValue).average().stream().boxed().findFirst().orElse(null);
        Double avgCo2 = roomReadings.stream().map(SensorData::getCo2Last).filter(Objects::nonNull)
                .mapToDouble(Double::doubleValue).average().stream().boxed().findFirst().orElse(null);
        Double avgNoise = roomReadings.stream().map(SensorData::getNoiseLast).filter(Objects::nonNull)
                .mapToDouble(Double::doubleValue).average().stream().boxed().findFirst().orElse(null);

        LocalDateTime latestTimestamp = roomReadings.stream()
                .map(SensorData::getTimestamp)
                .filter(Objects::nonNull)
                .max(LocalDateTime::compareTo)
                .orElse(null);

        String sensorStatus = "offline";
        if (latestTimestamp != null) {
            sensorStatus = latestTimestamp.isAfter(twoMinutesAgo) ? "fresh" : "stale";
        }

        int occupancy = (int) Math.round(avgOccupancy);
        double percentage = maxCapacity > 0 ? (occupancy * 100.0) / maxCapacity : 0;

        roomData.put("roomId", roomId > 0 ? roomId : null);
        roomData.put("deviceIds", deviceIds);
        roomData.put("deviceCount", deviceIds.size());
        roomData.put("roomName", roomName);
        roomData.put("occupancy", occupancy);
        roomData.put("maxCapacity", maxCapacity);
        roomData.put("percentage", Math.round(percentage * 10) / 10.0);
        roomData.put("temperature", avgTemp != null ? Math.round(avgTemp * 10) / 10.0 : null);
        roomData.put("humidity", avgHum != null ? Math.round(avgHum * 10) / 10.0 : null);
        roomData.put("co2", avgCo2 != null ? Math.round(avgCo2) : null);
        roomData.put("noise", avgNoise != null ? Math.round(avgNoise * 10) / 10.0 : null);
        roomData.put("timestamp", latestTimestamp != null ? latestTimestamp.format(DATE_FORMATTER) : null);
        roomData.put("timestampISO", latestTimestamp != null ? latestTimestamp.toString() : null);
        roomData.put("dataStatus", sensorStatus);

        return roomData;
    }

    private Map<String, Object> createDataset(String label, List<Double> data, String color, String unit) {
        Map<String, Object> dataset = new LinkedHashMap<>();
        dataset.put("label", label);
        dataset.put("data", data);
        dataset.put("borderColor", color);
        dataset.put("backgroundColor", color + "20");
        dataset.put("unit", unit);
        dataset.put("fill", false);
        dataset.put("tension", 0.4);
        return dataset;
    }

    private Map<String, Object> calculateStatistics(List<Double> temp, List<Double> hum,
                                                    List<Double> co2, List<Double> noise,
                                                    List<Double> tvoc, List<Double> occ) {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("temperature", calcMetricStats(temp, "°C"));
        stats.put("humidity", calcMetricStats(hum, "%"));
        stats.put("co2", calcMetricStats(co2, "ppm"));
        stats.put("noise", calcMetricStats(noise, "dB"));
        stats.put("tvoc", calcMetricStats(tvoc, "ppb"));
        stats.put("occupancy", calcMetricStats(occ, ""));
        return stats;
    }

    private Map<String, Object> calcMetricStats(List<Double> data, String unit) {
        Map<String, Object> stats = new LinkedHashMap<>();
        List<Double> nonNull = data.stream().filter(Objects::nonNull).toList();
        if (nonNull.isEmpty()) {
            stats.put("min", "--");
            stats.put("max", "--");
            stats.put("avg", "--");
        } else {
            stats.put("min", Math.round(nonNull.stream().min(Double::compare).orElse(0.0) * 10) / 10.0);
            stats.put("max", Math.round(nonNull.stream().max(Double::compare).orElse(0.0) * 10) / 10.0);
            stats.put("avg", Math.round(nonNull.stream().mapToDouble(d -> d).average().orElse(0) * 10) / 10.0);
        }
        stats.put("unit", unit);
        return stats;
    }

    private Map<String, Object> generateMockHistogramData(double min, double max, int bins) {
        Map<String, Object> histData = new LinkedHashMap<>();
        List<String> labels = new ArrayList<>();
        List<Integer> data = new ArrayList<>();
        double binSize = (max - min) / bins;

        for (int i = 0; i < bins; i++) {
            labels.add(String.format("%.1f-%.1f", min + i * binSize, min + (i + 1) * binSize));
            data.add(random.nextInt(50) + 10);
        }

        histData.put("labels", labels);
        histData.put("data", data);
        return histData;
    }

    private Map<String, Object> generateMockScatterData() {
        Map<String, Object> scatterData = new LinkedHashMap<>();

        List<Map<String, Double>> tempOcc = new ArrayList<>();
        for (int i = 0; i < 30; i++) {
            tempOcc.add(Map.of("x", 18 + random.nextDouble() * 8, "y", 10 + random.nextDouble() * 80));
        }
        scatterData.put("temperatureVsOccupancy", tempOcc);

        List<Map<String, Double>> co2Occ = new ArrayList<>();
        for (int i = 0; i < 30; i++) {
            co2Occ.add(Map.of("x", 350 + random.nextDouble() * 200, "y", 10 + random.nextDouble() * 80));
        }
        scatterData.put("co2VsOccupancy", co2Occ);

        return scatterData;
    }

    private List<Double> generateMockForecastData(int points, double min, double max) {
        List<Double> data = new ArrayList<>();
        double current = min + (max - min) / 2;
        for (int i = 0; i < points; i++) {
            current += (random.nextDouble() - 0.5) * (max - min) * 0.2;
            current = Math.max(min, Math.min(max, current));
            data.add(Math.round(current * 10) / 10.0);
        }
        return data;
    }
}

