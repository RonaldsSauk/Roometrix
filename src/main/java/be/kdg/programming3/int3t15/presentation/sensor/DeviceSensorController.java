package be.kdg.programming3.int3t15.presentation.sensor;

import be.kdg.programming3.int3t15.domain.SensorData;
import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.service.DeviceService;
import be.kdg.programming3.int3t15.service.SensorDataService;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Controller for device-specific sensor data API endpoints.
 * Handles time series, realtime data, and device-specific queries.
 *
 */
@Controller
@Slf4j
public class DeviceSensorController extends SensorDataBaseController {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public DeviceSensorController(SensorDataService sensorDataService, DeviceService deviceService) {
        super(sensorDataService, deviceService);
    }

    /**
     * Legacy SensorData view page.
     */
    @GetMapping("/SensorData")
    public String showSensorData(Model model) {
        List<SensorData> sensorData = sensorDataService.findAllSensorData();
        log.info("Found sensor data {}", sensorData.size());
        model.addAttribute("sensor", sensorData);
        return "SensorData";
    }

    /**
     * Get time series data for a specific device.
     */
    @GetMapping("/api/sensor-data/{deviceId}/time-series")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getTimeSeriesData(
            @PathVariable Long deviceId,
            @RequestParam(defaultValue = "7d") String period,
            @RequestParam(defaultValue = "all") String metric,
            @RequestParam(defaultValue = "24") int points,
            HttpSession session) {

        User user = getLoggedInUser(session);

        if (!userHasAccessToDevice(user, deviceId)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "Access denied to this device"));
        }

        log.info("Fetching time-series data for device {} with period {} and {} points", deviceId, period, points);

        List<SensorData> rawData = sensorDataService.findByDeviceIdWithTimeRange(deviceId, period);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("deviceId", deviceId);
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
     * Get realtime data with metric changes (comparison to 1 hour ago).
     */
    @GetMapping("/api/sensor-data/{deviceId}/realtime")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getRealtimeData(@PathVariable Long deviceId, HttpSession session) {
        User user = getLoggedInUser(session);
        if (!userHasAccessToDevice(user, deviceId)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "Access denied"));
        }
        log.info("Fetching realtime data with changes for device {}", deviceId);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);

        SensorData latest = sensorDataService.findLatestByDeviceId(deviceId);

        LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);
        List<SensorData> hourAgoReadings = sensorDataService.findByDeviceIdWithTimeRange(deviceId, "24h");
        SensorData hourAgoReading = hourAgoReadings.stream()
                .filter(r -> r.getTimestamp() != null && r.getTimestamp().isBefore(oneHourAgo))
                .reduce((first, second) -> second)
                .orElse(null);

        if (latest != null) {
            response.put("timestamp", latest.getTimestamp() != null ?
                    latest.getTimestamp().format(DATE_FORMATTER) : null);

            response.put("temperature", buildMetricData(latest.getTemperatureLast(),
                    hourAgoReading != null ? hourAgoReading.getTemperatureLast() : null, "°C"));
            response.put("humidity", buildMetricData(latest.getHumidityLast(),
                    hourAgoReading != null ? hourAgoReading.getHumidityLast() : null, "%"));
            response.put("co2", buildMetricData(latest.getCo2Last(),
                    hourAgoReading != null ? hourAgoReading.getCo2Last() : null, "ppm"));
            response.put("noise", buildMetricData(latest.getNoiseLast(),
                    hourAgoReading != null ? hourAgoReading.getNoiseLast() : null, "dB"));
            response.put("tvoc", buildMetricData(latest.getTvocLast(),
                    hourAgoReading != null ? hourAgoReading.getTvocLast() : null, "ppb"));

            Map<String, Object> occupancyData = new LinkedHashMap<>();
            occupancyData.put("value", latest.getOccupancyLast());
            occupancyData.put("unit", "");
            if (hourAgoReading != null && latest.getOccupancyLast() != null && hourAgoReading.getOccupancyLast() != null) {
                int change = latest.getOccupancyLast() - hourAgoReading.getOccupancyLast();
                occupancyData.put("change", change);
                occupancyData.put("direction", change >= 0 ? "up" : "down");
            }
            response.put("occupancy", occupancyData);
        }

        return ResponseEntity.ok(response);
    }

    /**
     * Get threshold exceedance events for a device.
     */
    @GetMapping("/api/sensor-data/{deviceId}/threshold-events")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getThresholdEvents(
            @PathVariable Long deviceId,
            @RequestParam(defaultValue = "24h") String period,
            HttpSession session) {
        User user = getLoggedInUser(session);
        if (!userHasAccessToDevice(user, deviceId)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "Access denied"));
        }
        log.info("Fetching threshold events for device {} with period {}", deviceId, period);

        List<SensorData> data = sensorDataService.findByDeviceIdWithTimeRange(deviceId, period);

        return ResponseEntity.ok(calculateThresholdEvents(data, period));
    }

    // ==================== HELPER METHODS ====================

    private Map<String, Object> buildMetricData(Double currentValue, Double previousValue, String unit) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("value", currentValue);
        data.put("unit", unit);
        if (currentValue != null && previousValue != null) {
            double change = currentValue - previousValue;
            data.put("change", Math.round(change * 10) / 10.0);
            data.put("direction", change >= 0 ? "up" : "down");
        }
        return data;
    }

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
            point.put("occupancy", null);
            point.put("tvoc", null);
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
        List<Double> values = bucket.stream().map(getter).filter(Objects::nonNull).toList();
        if (values.isEmpty()) return null;
        double sum = values.stream().mapToDouble(Double::doubleValue).sum();
        return Math.round(sum / values.size() * 10) / 10.0;
    }

    private Double calculateAverageInt(List<SensorData> bucket, java.util.function.Function<SensorData, Integer> getter) {
        List<Integer> values = bucket.stream().map(getter).filter(Objects::nonNull).toList();
        if (values.isEmpty()) return null;
        double sum = values.stream().mapToInt(Integer::intValue).sum();
        return Math.round(sum / values.size() * 10) / 10.0;
    }

    private Map<String, Object> calculateThresholdEvents(List<SensorData> data, String period) {
        final double TEMP_HIGH = 26.0, TEMP_LOW = 18.0;
        final double HUMIDITY_HIGH = 70.0, HUMIDITY_LOW = 30.0;
        final double CO2_HIGH = 1000.0;
        final double NOISE_HIGH = 70.0;
        final double TVOC_HIGH = 500.0;
        final int OCCUPANCY_HIGH = 50;

        int tempEx = 0, humEx = 0, co2Ex = 0, noiseEx = 0, tvocEx = 0, occEx = 0;

        for (SensorData r : data) {
            if (r.getTemperatureLast() != null && (r.getTemperatureLast() > TEMP_HIGH || r.getTemperatureLast() < TEMP_LOW)) tempEx++;
            if (r.getHumidityLast() != null && (r.getHumidityLast() > HUMIDITY_HIGH || r.getHumidityLast() < HUMIDITY_LOW)) humEx++;
            if (r.getCo2Last() != null && r.getCo2Last() > CO2_HIGH) co2Ex++;
            if (r.getNoiseLast() != null && r.getNoiseLast() > NOISE_HIGH) noiseEx++;
            if (r.getTvocLast() != null && r.getTvocLast() > TVOC_HIGH) tvocEx++;
            if (r.getOccupancyLast() != null && r.getOccupancyLast() > OCCUPANCY_HIGH) occEx++;
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("period", period);
        response.put("labels", List.of("Temperature", "Humidity", "CO₂", "Noise", "TVOC", "Occupancy"));
        response.put("data", List.of(tempEx, humEx, co2Ex, noiseEx, tvocEx, occEx));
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

