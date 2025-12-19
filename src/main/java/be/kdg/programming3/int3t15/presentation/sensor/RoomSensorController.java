package be.kdg.programming3.int3t15.presentation.sensor;

import be.kdg.programming3.int3t15.domain.Room;
import be.kdg.programming3.int3t15.domain.SensorData;
import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.service.DeviceService;
import be.kdg.programming3.int3t15.service.IndexEntryService;
import be.kdg.programming3.int3t15.service.RoomService;
import be.kdg.programming3.int3t15.service.SensorDataService;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.text.DecimalFormat;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Controller for room-related sensor data API endpoints.
 * Handles room data retrieval, user rooms listing, and room-based sensor data.
 *
 */
@Controller
@Slf4j
@RequestMapping("/api")
public class RoomSensorController extends SensorDataBaseController {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final RoomService roomService;
    private final IndexEntryService indexEntryService;

    public RoomSensorController(SensorDataService sensorDataService,
                                DeviceService deviceService,
                                RoomService roomService,
                                IndexEntryService indexEntryService) {
        super(sensorDataService, deviceService);
        this.roomService = roomService;
        this.indexEntryService = indexEntryService;
    }

    /**
     * Get rooms with devices for the current user (for room selector dropdown).
     */
    @GetMapping("/user/rooms")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getUserRooms(HttpSession session) {
        User user = getLoggedInUser(session);
        Map<String, Object> response = new LinkedHashMap<>();

        if (user == null) {
            response.put("success", false);
            response.put("message", "Not authenticated");
            return ResponseEntity.status(401).body(response);
        }

        List<Room> rooms = roomService.getRoomsWithDevicesByUserId(user.getId());

        List<Map<String, Object>> roomData = new ArrayList<>();
        for (Room room : rooms) {
            Map<String, Object> roomMap = new LinkedHashMap<>();
            roomMap.put("id", room.getId());
            roomMap.put("roomNumber", room.getRoomNumber());
            roomMap.put("floor", room.getFloor());
            roomMap.put("capacity", room.getCapacity());
            if (room.getLocation() != null) {
                roomMap.put("locationName", room.getLocation().getName());
                roomMap.put("locationCode", room.getLocation().getLocationCode());
            }
            List<Long> deviceIds = deviceService.getDeviceIdsByRoomAndUser(room.getId(), user.getId());
            roomMap.put("deviceCount", deviceIds.size());
            roomMap.put("deviceIds", deviceIds);
            roomData.add(roomMap);
        }

        response.put("success", true);
        response.put("rooms", roomData);
        response.put("totalRooms", rooms.size());

        return ResponseEntity.ok(response);
    }

    /**
     * Get latest sensor data for a room (averaged if multiple devices).
     */
    @GetMapping("/sensor-data/room/{roomId}/latest")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getRoomLatestData(
            @PathVariable Long roomId,
            HttpSession session) {

        User user = getLoggedInUser(session);
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "Not authenticated"));
        }

        List<Long> deviceIds = deviceService.getDeviceIdsByRoom(roomId);

        if (deviceIds.isEmpty()) {
            return ResponseEntity.ok(Map.of("success", false, "message", "No devices in this room"));
        }

        SensorData averaged = sensorDataService.getAveragedLatestSensorData(deviceIds);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("roomId", roomId);
        response.put("deviceCount", deviceIds.size());

        if (averaged != null) {
            DecimalFormat df = new DecimalFormat("#0.0");
            Double temp = averaged.getTemperatureLast();
            Double hum = averaged.getHumidityLast();
            Double co2 = averaged.getCo2Last();
            Double noise = averaged.getNoiseLast();
            Double tvoc = averaged.getTvocLast();
            Integer occ = averaged.getOccupancyLast();

            response.put("temperature", temp != null ? df.format(temp) : "--");
            response.put("humidity", hum != null ? df.format(hum) : "--");
            response.put("co2", co2 != null ? df.format(co2) : "--");
            response.put("noise", noise != null ? df.format(noise) : "--");
            response.put("tvoc", tvoc != null ? df.format(tvoc) : "--");
            response.put("occupancy", occ != null ? occ : "--");
            response.put("timestamp", averaged.getTimestamp() != null ? averaged.getTimestamp().format(DATE_FORMATTER) : null);

            double comfortIndex = indexEntryService.calculateComfortIndex(temp, hum, co2, noise, tvoc, occ);
            double safetyIndex = indexEntryService.calculateSafetyIndex(temp, co2, tvoc);

            response.put("comfortIndex", comfortIndex);
            response.put("comfortLabel", indexEntryService.getComfortLabel(comfortIndex));
            response.put("safetyIndex", safetyIndex);
            response.put("safetyLabel", indexEntryService.getSafetyLabel(safetyIndex));
        }

        return ResponseEntity.ok(response);
    }

    /**
     * Get time series data for a room (averaged if multiple devices).
     */
    @GetMapping("/sensor-data/room/{roomId}/time-series")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getRoomTimeSeriesData(
            @PathVariable Long roomId,
            @RequestParam(defaultValue = "7d") String period,
            @RequestParam(defaultValue = "all") String metric,
            @RequestParam(defaultValue = "24") int points,
            HttpSession session) {

        User user = getLoggedInUser(session);
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "Not authenticated"));
        }

        List<Long> deviceIds = deviceService.getDeviceIdsByRoom(roomId);

        if (deviceIds.isEmpty()) {
            return ResponseEntity.ok(Map.of("success", false, "message", "No devices in this room"));
        }

        log.info("Fetching time-series data for room {} with {} devices, period {} and {} points",
                roomId, deviceIds.size(), period, points);

        List<SensorData> rawData = sensorDataService.findByDeviceIdsWithTimeRange(deviceIds, period);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("roomId", roomId);
        response.put("deviceCount", deviceIds.size());
        response.put("period", period);
        response.put("totalRawRecords", rawData.size());

        List<Map<String, Object>> aggregatedData = aggregateTimeSeriesData(rawData, points, period);

        List<String> labels = new ArrayList<>();
        Map<String, List<Object>> datasets = new LinkedHashMap<>();

        datasets.put("temperature", new ArrayList<>());
        datasets.put("humidity", new ArrayList<>());
        datasets.put("co2", new ArrayList<>());
        datasets.put("noise", new ArrayList<>());
        datasets.put("tvoc", new ArrayList<>());
        datasets.put("occupancy", new ArrayList<>());

        for (Map<String, Object> dataPoint : aggregatedData) {
            labels.add((String) dataPoint.get("label"));
            datasets.get("temperature").add(dataPoint.get("temperature"));
            datasets.get("humidity").add(dataPoint.get("humidity"));
            datasets.get("co2").add(dataPoint.get("co2"));
            datasets.get("noise").add(dataPoint.get("noise"));
            datasets.get("tvoc").add(dataPoint.get("tvoc"));
            datasets.get("occupancy").add(dataPoint.get("occupancy"));
        }

        response.put("labels", labels);
        response.put("pointsReturned", aggregatedData.size());

        if ("all".equals(metric)) {
            response.put("datasets", datasets);
        } else {
            Map<String, List<Object>> filteredDataset = new HashMap<>();
            filteredDataset.put(metric, datasets.getOrDefault(metric, new ArrayList<>()));
            response.put("datasets", filteredDataset);
        }

        return ResponseEntity.ok(response);
    }

    /**
     * Get threshold exceedance events for a room.
     */
    @GetMapping("/sensor-data/room/{roomId}/threshold-events")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getRoomThresholdEvents(
            @PathVariable Long roomId,
            @RequestParam(defaultValue = "24h") String period,
            HttpSession session) {
        User user = getLoggedInUser(session);
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "Not authenticated"));
        }

        log.info("Fetching threshold events for room {} with period {}", roomId, period);

        List<Long> deviceIds = deviceService.getDeviceIdsByRoom(roomId);

        if (deviceIds.isEmpty()) {
            return ResponseEntity.ok(Map.of(
                "success", false,
                "message", "No devices in this room",
                "labels", List.of("Temperature", "Humidity", "CO₂", "Noise", "TVOC", "Occupancy"),
                "data", List.of(0, 0, 0, 0, 0, 0),
                "totalReadings", 0
            ));
        }

        List<SensorData> data = sensorDataService.findByDeviceIdsWithTimeRange(deviceIds, period);

        return ResponseEntity.ok(calculateThresholdEvents(data, roomId, deviceIds.size(), period));
    }

    // ==================== HELPER METHODS ====================

    private List<Map<String, Object>> aggregateTimeSeriesData(List<SensorData> rawData, int targetPoints, String period) {
        if (rawData.isEmpty()) {
            return generateEmptyTimeBuckets(targetPoints, period);
        }

        // Use calendar-aligned time buckets (like Python's resample approach)
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startTime;
        LocalDateTime endTime;
        long intervalMinutes;

        switch (period.toLowerCase()) {
            case "24h" -> {
                // Use previous complete day (midnight to midnight) like Python
                endTime = now.toLocalDate().atStartOfDay(); // Today at 00:00
                startTime = endTime.minusDays(1);           // Yesterday at 00:00
                intervalMinutes = 60; // Hourly buckets aligned to clock hours
            }
            case "7d" -> {
                // Last 7 complete days
                endTime = now.toLocalDate().atStartOfDay();
                startTime = endTime.minusDays(7);
                intervalMinutes = 60 * 24; // Daily buckets
            }
            case "30d" -> {
                // Last 30 complete days
                endTime = now.toLocalDate().atStartOfDay();
                startTime = endTime.minusDays(30);
                intervalMinutes = 60 * 24; // Daily buckets
            }
            default -> {
                endTime = now.toLocalDate().atStartOfDay();
                startTime = endTime.minusDays(7);
                intervalMinutes = 60 * 24;
            }
        }

        // Calculate number of buckets based on interval
        long totalMinutes = Duration.between(startTime, endTime).toMinutes();
        int numBuckets = (int) (totalMinutes / intervalMinutes);

        List<Map<String, Object>> aggregated = new ArrayList<>();

        for (int i = 0; i < numBuckets; i++) {
            LocalDateTime bucketStart = startTime.plusMinutes(i * intervalMinutes);
            LocalDateTime bucketEnd = startTime.plusMinutes((i + 1) * intervalMinutes);

            // Filter data for this bucket
            List<SensorData> bucketData = rawData.stream()
                    .filter(r -> r.getTimestamp() != null &&
                            !r.getTimestamp().isBefore(bucketStart) &&
                            r.getTimestamp().isBefore(bucketEnd))
                    .toList();

            Map<String, Object> point = new LinkedHashMap<>();
            // Label at bucket start (like Python's resample)
            point.put("label", formatLabelForPeriod(bucketStart, period));

            if (bucketData.isEmpty()) {
                point.put("temperature", null);
                point.put("humidity", null);
                point.put("co2", null);
                point.put("noise", null);
                point.put("occupancy", null);
                point.put("tvoc", null);
            } else {
                point.put("temperature", calculateAverage(bucketData, SensorData::getTemperatureLast));
                point.put("humidity", calculateAverage(bucketData, SensorData::getHumidityLast));
                point.put("co2", calculateAverage(bucketData, SensorData::getCo2Last));
                point.put("noise", calculateAverage(bucketData, SensorData::getNoiseLast));
                point.put("occupancy", calculateAverageInt(bucketData, SensorData::getOccupancyLast));
                point.put("tvoc", calculateAverage(bucketData, SensorData::getTvocLast));
            }

            aggregated.add(point);
        }

        return aggregated;
    }

    private List<Map<String, Object>> generateEmptyTimeBuckets(int targetPoints, String period) {
        // Use calendar-aligned time buckets (like Python's resample approach)
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startTime;
        LocalDateTime endTime;
        long intervalMinutes;

        switch (period.toLowerCase()) {
            case "24h" -> {
                // Use previous complete day (midnight to midnight)
                endTime = now.toLocalDate().atStartOfDay();
                startTime = endTime.minusDays(1);
                intervalMinutes = 60; // Hourly buckets
            }
            case "7d" -> {
                endTime = now.toLocalDate().atStartOfDay();
                startTime = endTime.minusDays(7);
                intervalMinutes = 60 * 24; // Daily buckets
            }
            case "30d" -> {
                endTime = now.toLocalDate().atStartOfDay();
                startTime = endTime.minusDays(30);
                intervalMinutes = 60 * 24; // Daily buckets
            }
            default -> {
                endTime = now.toLocalDate().atStartOfDay();
                startTime = endTime.minusDays(7);
                intervalMinutes = 60 * 24;
            }
        }

        long totalMinutes = Duration.between(startTime, endTime).toMinutes();
        int numBuckets = (int) (totalMinutes / intervalMinutes);

        List<Map<String, Object>> buckets = new ArrayList<>();
        for (int i = 0; i < numBuckets; i++) {
            LocalDateTime bucketStart = startTime.plusMinutes(i * intervalMinutes);
            Map<String, Object> point = new LinkedHashMap<>();
            point.put("label", formatLabelForPeriod(bucketStart, period));
            point.put("temperature", null);
            point.put("humidity", null);
            point.put("co2", null);
            point.put("noise", null);
            point.put("tvoc", null);
            point.put("occupancy", null);
            buckets.add(point);
        }
        return buckets;
    }

    private String formatLabelForPeriod(LocalDateTime timestamp, String period) {
        if (timestamp == null) return "";
        return switch (period.toLowerCase()) {
            case "24h" -> timestamp.format(DateTimeFormatter.ofPattern("HH:mm"));
            case "7d" -> timestamp.format(DateTimeFormatter.ofPattern("EEE dd, HH:mm"));
            case "30d" -> timestamp.format(DateTimeFormatter.ofPattern("dd MMM"));
            default -> timestamp.format(DATE_FORMATTER);
        };
    }

    private Double calculateAverage(List<SensorData> bucket, java.util.function.Function<SensorData, Double> getter) {
        List<Double> values = bucket.stream()
                .map(getter)
                .filter(Objects::nonNull)
                .toList();
        if (values.isEmpty()) return null;
        double sum = values.stream().mapToDouble(Double::doubleValue).sum();
        return Math.round(sum / values.size() * 10) / 10.0;
    }

    private Double calculateAverageInt(List<SensorData> bucket, java.util.function.Function<SensorData, Integer> getter) {
        List<Integer> values = bucket.stream()
                .map(getter)
                .filter(Objects::nonNull)
                .toList();
        if (values.isEmpty()) return null;
        double sum = values.stream().mapToInt(Integer::intValue).sum();
        return Math.round(sum / values.size() * 10) / 10.0;
    }

    private Map<String, Object> calculateThresholdEvents(List<SensorData> data, Long roomId, int deviceCount, String period) {
        final double TEMP_HIGH = 26.0, TEMP_LOW = 18.0;
        final double HUMIDITY_HIGH = 70.0, HUMIDITY_LOW = 30.0;
        final double CO2_HIGH = 1000.0;
        final double NOISE_HIGH = 70.0;
        final double TVOC_HIGH = 500.0;
        final int OCCUPANCY_HIGH = 50;

        int tempExceedances = 0, humidityExceedances = 0, co2Exceedances = 0;
        int noiseExceedances = 0, tvocExceedances = 0, occupancyExceedances = 0;

        for (SensorData reading : data) {
            if (reading.getTemperatureLast() != null &&
                    (reading.getTemperatureLast() > TEMP_HIGH || reading.getTemperatureLast() < TEMP_LOW)) {
                tempExceedances++;
            }
            if (reading.getHumidityLast() != null &&
                    (reading.getHumidityLast() > HUMIDITY_HIGH || reading.getHumidityLast() < HUMIDITY_LOW)) {
                humidityExceedances++;
            }
            if (reading.getCo2Last() != null && reading.getCo2Last() > CO2_HIGH) {
                co2Exceedances++;
            }
            if (reading.getNoiseLast() != null && reading.getNoiseLast() > NOISE_HIGH) {
                noiseExceedances++;
            }
            if (reading.getTvocLast() != null && reading.getTvocLast() > TVOC_HIGH) {
                tvocExceedances++;
            }
            if (reading.getOccupancyLast() != null && reading.getOccupancyLast() > OCCUPANCY_HIGH) {
                occupancyExceedances++;
            }
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("roomId", roomId);
        response.put("deviceCount", deviceCount);
        response.put("period", period);
        response.put("labels", List.of("Temperature", "Humidity", "CO₂", "Noise", "TVOC", "Occupancy"));
        response.put("data", List.of(tempExceedances, humidityExceedances, co2Exceedances, noiseExceedances, tvocExceedances, occupancyExceedances));
        response.put("totalReadings", data.size());
        response.put("thresholds", Map.of(
                "temperature", String.format("%.0f-%.0f°C", TEMP_LOW, TEMP_HIGH),
                "humidity", String.format("%.0f-%.0f%%", HUMIDITY_LOW, HUMIDITY_HIGH),
                "co2", String.format("<%.0f ppm", CO2_HIGH),
                "noise", String.format("<%.0f dB", NOISE_HIGH),
                "tvoc", String.format("<%.0f ppb", TVOC_HIGH),
                "occupancy", String.format("<%d people", OCCUPANCY_HIGH)
        ));

        return response;
    }
}

