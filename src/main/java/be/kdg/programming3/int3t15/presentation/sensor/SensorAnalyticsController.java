package be.kdg.programming3.int3t15.presentation.sensor;

import be.kdg.programming3.int3t15.domain.Device;
import be.kdg.programming3.int3t15.domain.IndexEntry;
import be.kdg.programming3.int3t15.domain.Room;
import be.kdg.programming3.int3t15.domain.SensorData;
import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.service.DeviceService;
import be.kdg.programming3.int3t15.service.IndexEntryService;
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
    private final IndexEntryService indexEntryService;

    public SensorAnalyticsController(SensorDataService sensorDataService, DeviceService deviceService,
                                     IndexEntryService indexEntryService) {
        super(sensorDataService, deviceService);
        this.indexEntryService = indexEntryService;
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
     * Get distribution data for charts - real data from database.
     * For 24h: shows exact data points
     * For 7d/31d: shows aggregated histogram data
     */
    @GetMapping("/{deviceId}/distribution")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getDistributionData(
            @PathVariable Long deviceId,
            @RequestParam(defaultValue = "24h") String period,
            HttpSession session) {

        User user = getLoggedInUser(session);
        if (!userHasAccessToDevice(user, deviceId)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "Access denied"));
        }

        log.info("Fetching distribution data for device {} with period {}", deviceId, period);

        // Normalize period
        String normalizedPeriod = period.equals("31d") ? "30d" : period;
        List<SensorData> data = sensorDataService.findByDeviceIdWithTimeRange(deviceId, normalizedPeriod);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("deviceId", deviceId);
        response.put("period", period);
        response.put("dataPoints", data.size());

        // Extract values
        List<Double> temperatures = data.stream().map(SensorData::getTemperatureLast).filter(Objects::nonNull).toList();
        List<Double> humidities = data.stream().map(SensorData::getHumidityLast).filter(Objects::nonNull).toList();
        List<Double> co2Values = data.stream().map(SensorData::getCo2Last).filter(Objects::nonNull).toList();
        List<Double> noiseValues = data.stream().map(SensorData::getNoiseLast).filter(Objects::nonNull).toList();
        List<Double> tvocValues = data.stream().map(SensorData::getTvocLast).filter(Objects::nonNull).toList();
        List<Double> occupancyValues = data.stream()
                .map(SensorData::getOccupancyLast)
                .filter(Objects::nonNull)
                .map(Integer::doubleValue)
                .toList();

        // Build histogram data from real values
        response.put("temperatureDistribution", buildHistogramFromData(temperatures, 10));
        response.put("humidityDistribution", buildHistogramFromData(humidities, 10));
        response.put("co2Distribution", buildHistogramFromData(co2Values, 10));
        response.put("noiseDistribution", buildHistogramFromData(noiseValues, 10));
        response.put("tvocDistribution", buildHistogramFromData(tvocValues, 10));
        response.put("occupancyDistribution", buildHistogramFromData(occupancyValues, 10));

        // Add statistics for insights
        Map<String, Object> statistics = new LinkedHashMap<>();
        statistics.put("temperature", calcDistributionStats(temperatures));
        statistics.put("humidity", calcDistributionStats(humidities));
        statistics.put("co2", calcDistributionStats(co2Values));
        statistics.put("noise", calcDistributionStats(noiseValues));
        statistics.put("tvoc", calcDistributionStats(tvocValues));
        statistics.put("occupancy", calcDistributionStats(occupancyValues));
        response.put("statistics", statistics);

        return ResponseEntity.ok(response);
    }

    /**
     * Get correlation data for charts - real data from database.
     */
    @GetMapping("/{deviceId}/correlation")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getCorrelationData(
            @PathVariable Long deviceId,
            @RequestParam(defaultValue = "24h") String period,
            HttpSession session) {

        User user = getLoggedInUser(session);
        if (!userHasAccessToDevice(user, deviceId)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "Access denied"));
        }

        log.info("Fetching correlation data for device {} with period {}", deviceId, period);

        // Normalize period
        String normalizedPeriod = period.equals("31d") ? "30d" : period;
        List<SensorData> data = sensorDataService.findByDeviceIdWithTimeRange(deviceId, normalizedPeriod);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("deviceId", deviceId);
        response.put("period", period);
        response.put("dataPoints", data.size());

        // Build correlation matrix from real data
        Map<String, Map<String, Double>> correlationMatrix = buildCorrelationMatrix(data);
        response.put("correlationMatrix", correlationMatrix);

        // Build scatter plot data from real data
        response.put("scatterData", buildScatterData(data));

        // Add correlation coefficients for display
        Map<String, Double> coefficients = new LinkedHashMap<>();
        coefficients.put("tempVsOccupancy", calculateCorrelation(
            data.stream().map(SensorData::getTemperatureLast).toList(),
            data.stream().map(d -> d.getOccupancyLast() != null ? d.getOccupancyLast().doubleValue() : null).toList()
        ));
        coefficients.put("co2VsOccupancy", calculateCorrelation(
            data.stream().map(SensorData::getCo2Last).toList(),
            data.stream().map(d -> d.getOccupancyLast() != null ? d.getOccupancyLast().doubleValue() : null).toList()
        ));
        coefficients.put("humidityVsTemp", calculateCorrelation(
            data.stream().map(SensorData::getHumidityLast).toList(),
            data.stream().map(SensorData::getTemperatureLast).toList()
        ));
        coefficients.put("noiseVsOccupancy", calculateCorrelation(
            data.stream().map(SensorData::getNoiseLast).toList(),
            data.stream().map(d -> d.getOccupancyLast() != null ? d.getOccupancyLast().doubleValue() : null).toList()
        ));
        coefficients.put("tvocVsOccupancy", calculateCorrelation(
            data.stream().map(SensorData::getTvocLast).toList(),
            data.stream().map(d -> d.getOccupancyLast() != null ? d.getOccupancyLast().doubleValue() : null).toList()
        ));
        response.put("coefficients", coefficients);

        return ResponseEntity.ok(response);
    }

    /**
     * Get predictive analytics data from indices table with period support.
     */
    @GetMapping("/{deviceId}/predictive")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getPredictiveData(
            @PathVariable Long deviceId,
            @RequestParam(defaultValue = "24h") String period,
            HttpSession session) {
        User user = getLoggedInUser(session);
        if (!userHasAccessToDevice(user, deviceId)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "Access denied"));
        }
        log.info("Fetching predictive data for device {} with period {}", deviceId, period);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("period", period);

        // Get device to find its room
        Optional<Device> deviceOpt = deviceService.getDeviceById(deviceId);
        if (deviceOpt.isEmpty() || deviceOpt.get().getRoom() == null) {
            // Fallback to placeholder if no room assigned
            response.put("placeholder", true);
            response.put("message", "Device not assigned to a room");
            response.put("comfortIndex", 0);
            response.put("safetyIndex", 0);
            response.put("comfortForecast", Collections.nCopies(24, 0));
            response.put("safetyForecast", Collections.nCopies(24, 0));
            response.put("labels", Collections.nCopies(24, ""));
            return ResponseEntity.ok(response);
        }

        Long roomId = deviceOpt.get().getRoom().getId();

        // Get latest index entry for the room
        Optional<IndexEntry> latestIndexOpt = indexEntryService.getLatestIndexForRoom(roomId);

        if (latestIndexOpt.isPresent()) {
            IndexEntry latest = latestIndexOpt.get();
            response.put("placeholder", false);
            response.put("comfortIndex", latest.getComfortIndex() != null ?
                    Math.round(latest.getComfortIndex()) : 0);
            response.put("safetyIndex", latest.getSafetyIndex() != null ?
                    Math.round(latest.getSafetyIndex()) : 0);
            response.put("comfortLabel", latest.getComfortLabel());
            response.put("safetyLabel", latest.getSafetyLabel());
            response.put("timestamp", latest.getTimestamp().format(DATE_FORMATTER));

            // Calculate hours based on period
            int hours = switch (period.toLowerCase()) {
                case "24h" -> 24;
                case "7d" -> 24 * 7;   // 168 hours
                case "30d" -> 24 * 30; // 720 hours
                default -> 24;
            };

            // Get historical data for chart
            List<IndexEntry> history = indexEntryService.getIndexHistoryForRoom(roomId, hours);

            // Sort by timestamp ascending for chart display
            history.sort(Comparator.comparing(IndexEntry::getTimestamp));

            // Aggregate data based on period
            List<Double> comfortHistory = new ArrayList<>();
            List<Double> safetyHistory = new ArrayList<>();
            List<String> labels = new ArrayList<>();

            if (period.equalsIgnoreCase("24h")) {
                // Hourly data points for 24h
                aggregateIndexDataHourly(history, comfortHistory, safetyHistory, labels, 24);
            } else if (period.equalsIgnoreCase("7d")) {
                // Daily aggregation for 7 days
                aggregateIndexDataDaily(history, comfortHistory, safetyHistory, labels, 7);
            } else if (period.equalsIgnoreCase("30d")) {
                // Daily aggregation for 30 days
                aggregateIndexDataDaily(history, comfortHistory, safetyHistory, labels, 30);
            } else {
                // Default: use raw data
                for (IndexEntry entry : history) {
                    comfortHistory.add(entry.getComfortIndex() != null ? entry.getComfortIndex() : 0.0);
                    safetyHistory.add(entry.getSafetyIndex() != null ? entry.getSafetyIndex() : 0.0);
                    labels.add(entry.getTimestamp().format(DateTimeFormatter.ofPattern("HH:mm")));
                }
            }

            response.put("comfortForecast", comfortHistory);
            response.put("safetyForecast", safetyHistory);
            response.put("labels", labels);
            response.put("dataPoints", history.size());
        } else {
            // No index data found
            response.put("placeholder", true);
            response.put("message", "No index data available for this room");
            response.put("comfortIndex", 0);
            response.put("safetyIndex", 0);
            response.put("comfortForecast", Collections.nCopies(24, 0));
            response.put("safetyForecast", Collections.nCopies(24, 0));
            response.put("labels", Collections.nCopies(24, ""));
        }

        return ResponseEntity.ok(response);
    }

    /**
     * Aggregate index data into hourly buckets
     */
    private void aggregateIndexDataHourly(List<IndexEntry> history, List<Double> comfortHistory,
                                          List<Double> safetyHistory, List<String> labels, int hours) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startTime = now.toLocalDate().atStartOfDay().minusDays(1); // Yesterday 00:00

        for (int i = 0; i < hours; i++) {
            LocalDateTime bucketStart = startTime.plusHours(i);
            LocalDateTime bucketEnd = startTime.plusHours(i + 1);

            List<IndexEntry> bucketData = history.stream()
                    .filter(e -> !e.getTimestamp().isBefore(bucketStart) && e.getTimestamp().isBefore(bucketEnd))
                    .toList();

            if (bucketData.isEmpty()) {
                comfortHistory.add(null);
                safetyHistory.add(null);
            } else {
                double avgComfort = bucketData.stream()
                        .filter(e -> e.getComfortIndex() != null)
                        .mapToDouble(IndexEntry::getComfortIndex)
                        .average().orElse(0.0);
                double avgSafety = bucketData.stream()
                        .filter(e -> e.getSafetyIndex() != null)
                        .mapToDouble(IndexEntry::getSafetyIndex)
                        .average().orElse(0.0);
                comfortHistory.add(Math.round(avgComfort * 10) / 10.0);
                safetyHistory.add(Math.round(avgSafety * 10) / 10.0);
            }

            labels.add(bucketStart.format(DateTimeFormatter.ofPattern("HH:mm")));
        }
    }

    /**
     * Aggregate index data into daily buckets
     */
    private void aggregateIndexDataDaily(List<IndexEntry> history, List<Double> comfortHistory,
                                         List<Double> safetyHistory, List<String> labels, int days) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startTime = now.toLocalDate().atStartOfDay().minusDays(days);

        for (int i = 0; i < days; i++) {
            LocalDateTime dayStart = startTime.plusDays(i);
            LocalDateTime dayEnd = startTime.plusDays(i + 1);

            List<IndexEntry> dayData = history.stream()
                    .filter(e -> !e.getTimestamp().isBefore(dayStart) && e.getTimestamp().isBefore(dayEnd))
                    .toList();

            if (dayData.isEmpty()) {
                comfortHistory.add(null);
                safetyHistory.add(null);
            } else {
                double avgComfort = dayData.stream()
                        .filter(e -> e.getComfortIndex() != null)
                        .mapToDouble(IndexEntry::getComfortIndex)
                        .average().orElse(0.0);
                double avgSafety = dayData.stream()
                        .filter(e -> e.getSafetyIndex() != null)
                        .mapToDouble(IndexEntry::getSafetyIndex)
                        .average().orElse(0.0);
                comfortHistory.add(Math.round(avgComfort * 10) / 10.0);
                safetyHistory.add(Math.round(avgSafety * 10) / 10.0);
            }

            labels.add(dayStart.format(DateTimeFormatter.ofPattern("MMM dd")));
        }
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

    /**
     * Build histogram from real sensor data values
     */
    private Map<String, Object> buildHistogramFromData(List<Double> values, int bins) {
        Map<String, Object> histData = new LinkedHashMap<>();
        List<String> labels = new ArrayList<>();
        List<Integer> data = new ArrayList<>();

        if (values.isEmpty()) {
            histData.put("labels", labels);
            histData.put("data", data);
            return histData;
        }

        double min = values.stream().min(Double::compare).orElse(0.0);
        double max = values.stream().max(Double::compare).orElse(100.0);

        // Add small buffer to ensure max value is included
        if (min == max) {
            min = min - 1;
            max = max + 1;
        }

        double binSize = (max - min) / bins;
        int[] counts = new int[bins];

        for (Double value : values) {
            int binIndex = (int) ((value - min) / binSize);
            if (binIndex >= bins) binIndex = bins - 1;
            if (binIndex < 0) binIndex = 0;
            counts[binIndex]++;
        }

        for (int i = 0; i < bins; i++) {
            labels.add(String.format("%.1f-%.1f", min + i * binSize, min + (i + 1) * binSize));
            data.add(counts[i]);
        }

        histData.put("labels", labels);
        histData.put("data", data);
        return histData;
    }

    /**
     * Calculate distribution statistics
     */
    private Map<String, Object> calcDistributionStats(List<Double> values) {
        Map<String, Object> stats = new LinkedHashMap<>();
        if (values.isEmpty()) {
            stats.put("min", 0);
            stats.put("max", 0);
            stats.put("avg", 0);
            stats.put("median", 0);
            stats.put("stdDev", 0);
            stats.put("count", 0);
            return stats;
        }

        double min = values.stream().min(Double::compare).orElse(0.0);
        double max = values.stream().max(Double::compare).orElse(0.0);
        double avg = values.stream().mapToDouble(d -> d).average().orElse(0.0);

        // Calculate median
        List<Double> sorted = values.stream().sorted().toList();
        double median = sorted.size() % 2 == 0
            ? (sorted.get(sorted.size()/2 - 1) + sorted.get(sorted.size()/2)) / 2
            : sorted.get(sorted.size()/2);

        // Calculate standard deviation
        double variance = values.stream().mapToDouble(v -> Math.pow(v - avg, 2)).average().orElse(0.0);
        double stdDev = Math.sqrt(variance);

        stats.put("min", Math.round(min * 10) / 10.0);
        stats.put("max", Math.round(max * 10) / 10.0);
        stats.put("avg", Math.round(avg * 10) / 10.0);
        stats.put("median", Math.round(median * 10) / 10.0);
        stats.put("stdDev", Math.round(stdDev * 10) / 10.0);
        stats.put("count", values.size());
        return stats;
    }

    /**
     * Build correlation matrix from real sensor data
     */
    private Map<String, Map<String, Double>> buildCorrelationMatrix(List<SensorData> data) {
        Map<String, Map<String, Double>> matrix = new LinkedHashMap<>();
        String[] metrics = {"Temperature", "Humidity", "CO₂", "Noise", "TVOC", "Occupancy"};

        List<Double> temps = data.stream().map(SensorData::getTemperatureLast).toList();
        List<Double> hums = data.stream().map(SensorData::getHumidityLast).toList();
        List<Double> co2s = data.stream().map(SensorData::getCo2Last).toList();
        List<Double> noises = data.stream().map(SensorData::getNoiseLast).toList();
        List<Double> tvocs = data.stream().map(SensorData::getTvocLast).toList();
        List<Double> occs = data.stream().map(d -> d.getOccupancyLast() != null ? d.getOccupancyLast().doubleValue() : null).toList();

        List<List<Double>> allMetrics = List.of(temps, hums, co2s, noises, tvocs, occs);

        for (int i = 0; i < metrics.length; i++) {
            Map<String, Double> row = new LinkedHashMap<>();
            for (int j = 0; j < metrics.length; j++) {
                if (i == j) {
                    row.put(metrics[j], 1.0);
                } else {
                    row.put(metrics[j], calculateCorrelation(allMetrics.get(i), allMetrics.get(j)));
                }
            }
            matrix.put(metrics[i], row);
        }

        return matrix;
    }

    /**
     * Calculate Pearson correlation coefficient between two lists
     */
    private double calculateCorrelation(List<Double> x, List<Double> y) {
        if (x.size() != y.size() || x.isEmpty()) return 0.0;

        // Filter out pairs where either value is null
        List<double[]> pairs = new ArrayList<>();
        for (int i = 0; i < x.size(); i++) {
            if (x.get(i) != null && y.get(i) != null) {
                pairs.add(new double[]{x.get(i), y.get(i)});
            }
        }

        if (pairs.size() < 3) return 0.0;

        double sumX = 0, sumY = 0, sumXY = 0, sumX2 = 0, sumY2 = 0;
        int n = pairs.size();

        for (double[] pair : pairs) {
            sumX += pair[0];
            sumY += pair[1];
            sumXY += pair[0] * pair[1];
            sumX2 += pair[0] * pair[0];
            sumY2 += pair[1] * pair[1];
        }

        double numerator = n * sumXY - sumX * sumY;
        double denominator = Math.sqrt((n * sumX2 - sumX * sumX) * (n * sumY2 - sumY * sumY));

        if (denominator == 0) return 0.0;

        double correlation = numerator / denominator;
        return Math.round(correlation * 100) / 100.0;
    }

    /**
     * Build scatter plot data from real sensor data
     */
    private Map<String, Object> buildScatterData(List<SensorData> data) {
        Map<String, Object> scatterData = new LinkedHashMap<>();

        List<Map<String, Double>> tempOcc = new ArrayList<>();
        List<Map<String, Double>> co2Occ = new ArrayList<>();
        List<Map<String, Double>> humTemp = new ArrayList<>();
        List<Map<String, Double>> noiseOcc = new ArrayList<>();
        List<Map<String, Double>> tvocOcc = new ArrayList<>();

        for (SensorData reading : data) {
            if (reading.getTemperatureLast() != null && reading.getOccupancyLast() != null) {
                tempOcc.add(Map.of("x", reading.getTemperatureLast(), "y", reading.getOccupancyLast().doubleValue()));
            }
            if (reading.getCo2Last() != null && reading.getOccupancyLast() != null) {
                co2Occ.add(Map.of("x", reading.getCo2Last(), "y", reading.getOccupancyLast().doubleValue()));
            }
            if (reading.getHumidityLast() != null && reading.getTemperatureLast() != null) {
                humTemp.add(Map.of("x", reading.getHumidityLast(), "y", reading.getTemperatureLast()));
            }
            if (reading.getNoiseLast() != null && reading.getOccupancyLast() != null) {
                noiseOcc.add(Map.of("x", reading.getNoiseLast(), "y", reading.getOccupancyLast().doubleValue()));
            }
            if (reading.getTvocLast() != null && reading.getOccupancyLast() != null) {
                tvocOcc.add(Map.of("x", reading.getTvocLast(), "y", reading.getOccupancyLast().doubleValue()));
            }
        }

        // Limit points for performance (max 100 points for scatter)
        scatterData.put("temperatureVsOccupancy", tempOcc.size() > 100 ? tempOcc.subList(0, 100) : tempOcc);
        scatterData.put("co2VsOccupancy", co2Occ.size() > 100 ? co2Occ.subList(0, 100) : co2Occ);
        scatterData.put("humidityVsTemperature", humTemp.size() > 100 ? humTemp.subList(0, 100) : humTemp);
        scatterData.put("noiseVsOccupancy", noiseOcc.size() > 100 ? noiseOcc.subList(0, 100) : noiseOcc);
        scatterData.put("tvocVsOccupancy", tvocOcc.size() > 100 ? tvocOcc.subList(0, 100) : tvocOcc);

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

