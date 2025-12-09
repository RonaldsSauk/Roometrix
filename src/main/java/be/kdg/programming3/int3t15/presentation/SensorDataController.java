package be.kdg.programming3.int3t15.presentation;


import be.kdg.programming3.int3t15.domain.Alert;
import be.kdg.programming3.int3t15.domain.Device;
import be.kdg.programming3.int3t15.domain.ExternalData;
import be.kdg.programming3.int3t15.domain.SensorData;
import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.domain.Room;
import be.kdg.programming3.int3t15.service.AlertService;
import be.kdg.programming3.int3t15.service.DeviceService;
import be.kdg.programming3.int3t15.service.ExternalDataService;
import be.kdg.programming3.int3t15.service.SensorDataService;
import be.kdg.programming3.int3t15.service.RoomService;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
@Controller
@RequestMapping
public class SensorDataController {

    private final SensorDataService sensorDataService;
    private final DeviceService deviceService;
    private final RoomService roomService;
    private final ExternalDataService externalDataService;
    private final AlertService alertService;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public SensorDataController(SensorDataService sensorDataService, DeviceService deviceService,
                               RoomService roomService, ExternalDataService externalDataService,
                               AlertService alertService) {
        this.sensorDataService = sensorDataService;
        this.deviceService = deviceService;
        this.roomService = roomService;
        this.externalDataService = externalDataService;
        this.alertService = alertService;
    }

    /**
     * Check if user has access to the specified device
     */
    private boolean userHasAccessToDevice(User user, Long deviceId) {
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
     * Get device IDs for the current user
     */
    private List<Long> getUserDeviceIds(User user) {
        if (user == null) return List.of();
        if (user.getRole() != null && user.getRole().equalsIgnoreCase("ADMIN")) {
            return sensorDataService.getAllDeviceIds();
        }

        // Get devices through subscription - user sees only their own devices
        return deviceService.getDeviceIdsByUserId(user.getId());
    }

    /**
     * Get rooms with devices for the current user (for room selector dropdown)
     */
    @GetMapping("/api/user/rooms")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getUserRooms(HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        Map<String, Object> response = new LinkedHashMap<>();

        if (user == null) {
            response.put("success", false);
            response.put("message", "Not authenticated");
            return ResponseEntity.status(401).body(response);
        }

        // Get rooms that have devices belonging to the current user (through subscription)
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
            // Count devices in room for this user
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
     * Get sensor data by room (averaged if multiple devices)
     */
    @GetMapping("/api/sensor-data/room/{roomId}/latest")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getRoomLatestData(
            @PathVariable Long roomId,
            HttpSession session) {

        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "Not authenticated"));
        }

        // Get all device IDs for this room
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
            java.text.DecimalFormat df = new java.text.DecimalFormat("#0.0");
            response.put("temperature", averaged.getTemperatureLast() != null ? df.format(averaged.getTemperatureLast()) : "--");
            response.put("humidity", averaged.getHumidityLast() != null ? df.format(averaged.getHumidityLast()) : "--");
            response.put("co2", averaged.getCo2Last() != null ? df.format(averaged.getCo2Last()) : "--");
            response.put("noise", averaged.getNoiseLast() != null ? df.format(averaged.getNoiseLast()) : "--");
            response.put("occupancy", averaged.getOccupancyLast() != null ? averaged.getOccupancyLast() : "--");
            response.put("timestamp", averaged.getTimestamp() != null ? averaged.getTimestamp().format(DATE_FORMATTER) : null);
        }

        return ResponseEntity.ok(response);
    }

    /**
     * Get time series data for a room (averaged if multiple devices)
     */
    @GetMapping("/api/sensor-data/room/{roomId}/time-series")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getRoomTimeSeriesData(
            @PathVariable Long roomId,
            @RequestParam(defaultValue = "7d") String period,
            @RequestParam(defaultValue = "all") String metric,
            @RequestParam(defaultValue = "24") int points,
            HttpSession session) {

        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "Not authenticated"));
        }

        // Get all device IDs for this room
        List<Long> deviceIds = deviceService.getDeviceIdsByRoom(roomId);

        if (deviceIds.isEmpty()) {
            return ResponseEntity.ok(Map.of("success", false, "message", "No devices in this room"));
        }

        log.info("Fetching time-series data for room {} with {} devices, period {} and {} points",
                roomId, deviceIds.size(), period, points);

        // Get data for all devices in the room
        List<SensorData> rawData = sensorDataService.findByDeviceIdsWithTimeRange(deviceIds, period);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("roomId", roomId);
        response.put("deviceCount", deviceIds.size());
        response.put("period", period);
        response.put("totalRawRecords", rawData.size());

        // Aggregate data into requested number of points
        List<Map<String, Object>> aggregatedData = aggregateTimeSeriesData(rawData, points, period);

        List<String> labels = new ArrayList<>();
        Map<String, List<Object>> datasets = new LinkedHashMap<>();

        datasets.put("temperature", new ArrayList<>());
        datasets.put("humidity", new ArrayList<>());
        datasets.put("co2", new ArrayList<>());
        datasets.put("noise", new ArrayList<>());
        datasets.put("occupancy", new ArrayList<>());

        for (Map<String, Object> dataPoint : aggregatedData) {
            labels.add((String) dataPoint.get("label"));
            datasets.get("temperature").add(dataPoint.get("temperature"));
            datasets.get("humidity").add(dataPoint.get("humidity"));
            datasets.get("co2").add(dataPoint.get("co2"));
            datasets.get("noise").add(dataPoint.get("noise"));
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

    // ==================== VIEW ENDPOINTS ====================

    @GetMapping("/SensorData")
    public String showSensorData(Model model) {
        List<SensorData> sensorData = sensorDataService.findAllSensorData();
        log.info("Found sensor data {}", sensorData.size());
        model.addAttribute("sensor", sensorData);
        return "SensorData";
    }

    // ==================== API ENDPOINTS ====================

    /**
     * Get time series data for a specific metric with data aggregation
     * @param deviceId Device ID (default: 101)
     * @param period Time period: 24h, 7d, or 30d
     * @param metric Metric type: temperature, humidity, co2, noise, occupancy, or all
     * @param points Number of data points to return (for responsive display)
     * @return JSON data formatted for Chart.js
     */
    @GetMapping("/api/sensor-data/{deviceId}/time-series")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getTimeSeriesData(
            @PathVariable Long deviceId,
            @RequestParam(defaultValue = "7d") String period,
            @RequestParam(defaultValue = "all") String metric,
            @RequestParam(defaultValue = "24") int points,
            HttpSession session) {

        User user = (User) session.getAttribute("loggedInUser");

        // Check if user has access to this device
        if (!userHasAccessToDevice(user, deviceId)) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Access denied to this device");
            return ResponseEntity.status(403).body(errorResponse);
        }

        log.info("Fetching time-series data for device {} with period {} and {} points", deviceId, period, points);

        List<SensorData> rawData = sensorDataService.findByDeviceIdWithTimeRange(deviceId, period);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("deviceId", deviceId);
        response.put("period", period);
        response.put("totalRawRecords", rawData.size());

        // Aggregate data into requested number of points
        List<Map<String, Object>> aggregatedData = aggregateTimeSeriesData(rawData, points, period);

        List<String> labels = new ArrayList<>();
        Map<String, List<Object>> datasets = new LinkedHashMap<>();

        datasets.put("temperature", new ArrayList<>());
        datasets.put("humidity", new ArrayList<>());
        datasets.put("co2", new ArrayList<>());
        datasets.put("noise", new ArrayList<>());
        datasets.put("occupancy", new ArrayList<>());

        for (Map<String, Object> dataPoint : aggregatedData) {
            labels.add((String) dataPoint.get("label"));
            datasets.get("temperature").add(dataPoint.get("temperature"));
            datasets.get("humidity").add(dataPoint.get("humidity"));
            datasets.get("co2").add(dataPoint.get("co2"));
            datasets.get("noise").add(dataPoint.get("noise"));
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
     * Aggregate time series data into specified number of points with fixed time intervals
     * Creates evenly spaced time buckets and fills with averaged data or null if no data
     */
    private List<Map<String, Object>> aggregateTimeSeriesData(List<SensorData> rawData, int targetPoints, String period) {
        if (rawData.isEmpty()) {
            return generateEmptyTimeBuckets(targetPoints, period);
        }

        // Calculate time range based on period
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        java.time.LocalDateTime startTime = switch (period.toLowerCase()) {
            case "24h" -> now.minusHours(24);
            case "7d" -> now.minusDays(7);
            case "30d" -> now.minusDays(30);
            default -> now.minusDays(7);
        };

        // Calculate interval duration
        long totalMinutes = java.time.Duration.between(startTime, now).toMinutes();
        long intervalMinutes = totalMinutes / targetPoints;

        List<Map<String, Object>> aggregated = new ArrayList<>();

        for (int i = 0; i < targetPoints; i++) {
            java.time.LocalDateTime bucketStart = startTime.plusMinutes(i * intervalMinutes);
            java.time.LocalDateTime bucketEnd = startTime.plusMinutes((i + 1) * intervalMinutes);

            // Find readings within this bucket
            List<SensorData> bucketData = rawData.stream()
                    .filter(r -> r.getTimestamp() != null &&
                            !r.getTimestamp().isBefore(bucketStart) &&
                            r.getTimestamp().isBefore(bucketEnd))
                    .toList();

            Map<String, Object> point = new LinkedHashMap<>();

            // Use bucket midpoint for label
            java.time.LocalDateTime labelTime = bucketStart.plusMinutes(intervalMinutes / 2);
            point.put("label", formatLabelForPeriod(labelTime, period));

            if (bucketData.isEmpty()) {
                // No data for this bucket - use null values
                point.put("temperature", null);
                point.put("humidity", null);
                point.put("co2", null);
                point.put("noise", null);
                point.put("occupancy", null);
            } else {
                // Calculate averages for this bucket
                point.put("temperature", calculateAverage(bucketData, SensorData::getTemperatureLast));
                point.put("humidity", calculateAverage(bucketData, SensorData::getHumidityLast));
                point.put("co2", calculateAverage(bucketData, SensorData::getCo2Last));
                point.put("noise", calculateAverage(bucketData, SensorData::getNoiseLast));
                point.put("occupancy", calculateAverageInt(bucketData, SensorData::getOccupancyLast));
            }

            aggregated.add(point);
        }

        return aggregated;
    }

    /**
     * Generate empty time buckets when no data available
     */
    private List<Map<String, Object>> generateEmptyTimeBuckets(int targetPoints, String period) {
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        java.time.LocalDateTime startTime = switch (period.toLowerCase()) {
            case "24h" -> now.minusHours(24);
            case "7d" -> now.minusDays(7);
            case "30d" -> now.minusDays(30);
            default -> now.minusDays(7);
        };

        long totalMinutes = java.time.Duration.between(startTime, now).toMinutes();
        long intervalMinutes = totalMinutes / targetPoints;

        List<Map<String, Object>> buckets = new ArrayList<>();
        for (int i = 0; i < targetPoints; i++) {
            java.time.LocalDateTime labelTime = startTime.plusMinutes(i * intervalMinutes + intervalMinutes / 2);
            Map<String, Object> point = new LinkedHashMap<>();
            point.put("label", formatLabelForPeriod(labelTime, period));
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

    /**
     * Format timestamp label based on period for better readability
     */
    private String formatLabelForPeriod(java.time.LocalDateTime timestamp, String period) {
        if (timestamp == null) return "";

        return switch (period.toLowerCase()) {
            case "24h" -> timestamp.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"));
            case "7d" -> timestamp.format(java.time.format.DateTimeFormatter.ofPattern("EEE dd, HH:mm"));
            case "30d" -> timestamp.format(java.time.format.DateTimeFormatter.ofPattern("dd MMM"));
            default -> timestamp.format(DATE_FORMATTER);
        };
    }

    /**
     * Calculate average for Double values in a bucket
     */
    private Double calculateAverage(List<SensorData> bucket, java.util.function.Function<SensorData, Double> getter) {
        List<Double> values = bucket.stream()
                .map(getter)
                .filter(java.util.Objects::nonNull)
                .toList();

        if (values.isEmpty()) return null;

        double sum = values.stream().mapToDouble(Double::doubleValue).sum();
        return Math.round(sum / values.size() * 10) / 10.0;
    }

    /**
     * Calculate average for Integer values in a bucket
     */
    private Double calculateAverageInt(List<SensorData> bucket, java.util.function.Function<SensorData, Integer> getter) {
        List<Integer> values = bucket.stream()
                .map(getter)
                .filter(java.util.Objects::nonNull)
                .toList();

        if (values.isEmpty()) return null;

        double sum = values.stream().mapToInt(Integer::intValue).sum();
        return Math.round(sum / values.size() * 10) / 10.0;
    }

    /**
     * Get room occupancy heatmap data
     * Returns latest occupancy for all rooms with data freshness status
     * Multiple devices in the same room are aggregated (averaged)
     */
    @GetMapping("/api/sensor-data/rooms/occupancy-heatmap")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getRoomOccupancyHeatmap(HttpSession session) {
        log.info("Fetching room occupancy heatmap data");

        User user = (User) session.getAttribute("loggedInUser");
        List<Long> userDeviceIds = getUserDeviceIds(user);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("serverTime", java.time.LocalDateTime.now().toString());

        // Get only readings for user's devices
        List<SensorData> latestReadings = userDeviceIds.isEmpty()
                ? List.of()
                : sensorDataService.findLatestReadingsForDevices(userDeviceIds);

        // Build device to room mapping from database
        Map<Long, Long> deviceToRoomId = new HashMap<>();  // deviceId -> roomId
        Map<Long, Room> roomsById = new HashMap<>();       // roomId -> Room object

        for (Long deviceId : userDeviceIds) {
            deviceService.getDeviceById(deviceId).ifPresent(device -> {
                Room room = device.getRoom();
                if (room != null && room.getId() != null) {
                    deviceToRoomId.put(deviceId, room.getId());
                    roomsById.put(room.getId(), room);
                }
            });
        }

        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        java.time.LocalDateTime twoMinutesAgo = now.minusMinutes(2);

        // Aggregate sensor data by room
        Map<Long, List<SensorData>> readingsByRoom = new HashMap<>();
        for (SensorData reading : latestReadings) {
            Long deviceId = reading.getDeviceId();
            Long roomId = deviceToRoomId.get(deviceId);
            if (roomId != null) {
                readingsByRoom.computeIfAbsent(roomId, k -> new ArrayList<>()).add(reading);
            } else {
                // Device without room - create virtual room with deviceId as key
                readingsByRoom.computeIfAbsent(-deviceId, k -> new ArrayList<>()).add(reading);
            }
        }

        List<Map<String, Object>> rooms = new ArrayList<>();
        int freshSensors = 0;
        int staleSensors = 0;
        int offlineSensors = 0;

        for (Map.Entry<Long, List<SensorData>> entry : readingsByRoom.entrySet()) {
            Long roomId = entry.getKey();
            List<SensorData> roomReadings = entry.getValue();

            Map<String, Object> roomData = new LinkedHashMap<>();

            // Get room info
            Room room = roomsById.get(roomId);
            String roomName;
            int maxCapacity;
            List<Long> deviceIds = new ArrayList<>();

            if (room != null) {
                // Format: "RoomNumber - LocationName"
                if (room.getLocation() != null && room.getLocation().getName() != null) {
                    roomName = room.getRoomNumber() + " - " + room.getLocation().getName();
                } else {
                    roomName = room.getRoomNumber() != null ? room.getRoomNumber() : "Room " + roomId;
                }
                maxCapacity = room.getCapacity() > 0 ? room.getCapacity() : 30;
            } else {
                // Virtual room for device without room assignment
                Long deviceId = -roomId;  // Reverse the negative
                roomName = "Device " + deviceId;
                maxCapacity = 30;
            }

            // Collect device IDs for this room
            for (SensorData reading : roomReadings) {
                deviceIds.add(reading.getDeviceId());
            }

            // Calculate aggregated values (average of all sensors in room)
            double avgOccupancy = roomReadings.stream()
                    .map(SensorData::getOccupancyLast)
                    .filter(java.util.Objects::nonNull)
                    .mapToInt(Integer::intValue)
                    .average()
                    .orElse(0);

            Double avgTemperature = roomReadings.stream()
                    .map(SensorData::getTemperatureLast)
                    .filter(java.util.Objects::nonNull)
                    .mapToDouble(Double::doubleValue)
                    .average()
                    .stream().boxed().findFirst().orElse(null);

            Double avgHumidity = roomReadings.stream()
                    .map(SensorData::getHumidityLast)
                    .filter(java.util.Objects::nonNull)
                    .mapToDouble(Double::doubleValue)
                    .average()
                    .stream().boxed().findFirst().orElse(null);

            Double avgCo2 = roomReadings.stream()
                    .map(SensorData::getCo2Last)
                    .filter(java.util.Objects::nonNull)
                    .mapToDouble(Double::doubleValue)
                    .average()
                    .stream().boxed().findFirst().orElse(null);

            Double avgNoise = roomReadings.stream()
                    .map(SensorData::getNoiseLast)
                    .filter(java.util.Objects::nonNull)
                    .mapToDouble(Double::doubleValue)
                    .average()
                    .stream().boxed().findFirst().orElse(null);

            // Get the most recent timestamp
            java.time.LocalDateTime latestTimestamp = roomReadings.stream()
                    .map(SensorData::getTimestamp)
                    .filter(java.util.Objects::nonNull)
                    .max(java.time.LocalDateTime::compareTo)
                    .orElse(null);

            // Calculate data freshness based on most recent reading
            String sensorStatus = "offline";
            if (latestTimestamp != null) {
                if (latestTimestamp.isAfter(twoMinutesAgo)) {
                    sensorStatus = "fresh";
                    freshSensors++;
                } else {
                    sensorStatus = "stale";
                    staleSensors++;
                }
            } else {
                offlineSensors++;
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
            roomData.put("temperature", avgTemperature != null ? Math.round(avgTemperature * 10) / 10.0 : null);
            roomData.put("humidity", avgHumidity != null ? Math.round(avgHumidity * 10) / 10.0 : null);
            roomData.put("co2", avgCo2 != null ? Math.round(avgCo2) : null);
            roomData.put("noise", avgNoise != null ? Math.round(avgNoise * 10) / 10.0 : null);
            roomData.put("timestamp", latestTimestamp != null ? latestTimestamp.format(DATE_FORMATTER) : null);
            roomData.put("timestampISO", latestTimestamp != null ? latestTimestamp.toString() : null);
            roomData.put("dataStatus", sensorStatus);

            rooms.add(roomData);
        }

        response.put("rooms", rooms);
        response.put("totalRooms", rooms.size());

        // Overall data status: green (all fresh), yellow (some stale), red (all offline/stale)
        String overallStatus;
        if (freshSensors == rooms.size() && !rooms.isEmpty()) {
            overallStatus = "green";
        } else if (freshSensors > 0) {
            overallStatus = "yellow";
        } else {
            overallStatus = "red";
        }

        response.put("dataStatus", Map.of(
                "overall", overallStatus,
                "fresh", freshSensors,
                "stale", staleSensors,
                "offline", offlineSensors,
                "total", rooms.size()
        ));

        return ResponseEntity.ok(response);
    }

    /**
     * Get combined metrics data (normalized for multi-line chart)
     */
    @GetMapping("/api/sensor-data/{deviceId}/combined-metrics")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getCombinedMetrics(
            @PathVariable Long deviceId,
            @RequestParam(defaultValue = "24h") String period,
            HttpSession session) {

        User user = (User) session.getAttribute("loggedInUser");

        // Check if user has access to this device
        if (!userHasAccessToDevice(user, deviceId)) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Access denied to this device");
            return ResponseEntity.status(403).body(errorResponse);
        }

        log.info("Fetching combined metrics for device {} with period {}", deviceId, period);

        List<SensorData> data = sensorDataService.findByDeviceIdWithTimeRange(deviceId, period);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("deviceId", deviceId);
        response.put("period", period);

        List<String> labels = new ArrayList<>();
        List<Map<String, Object>> datasets = new ArrayList<>();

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
     * Get placeholder data for distribution charts
     */
    @GetMapping("/api/sensor-data/{deviceId}/distribution")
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
     * Get placeholder data for correlation analysis
     */
    @GetMapping("/api/sensor-data/{deviceId}/correlation")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getCorrelationData(@PathVariable Long deviceId, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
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
                    row.put(metric2, Math.round((Math.random() * 2 - 1) * 100) / 100.0);
                }
            }
            correlationMatrix.put(metric1, row);
        }

        response.put("correlationMatrix", correlationMatrix);
        response.put("scatterData", generateMockScatterData());

        return ResponseEntity.ok(response);
    }

    /**
     * Get placeholder data for predictive analytics
     */
    @GetMapping("/api/sensor-data/{deviceId}/predictive")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getPredictiveData(@PathVariable Long deviceId, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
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
     * Get placeholder data for 24-hour forecast
     */
    @GetMapping("/api/sensor-data/{deviceId}/forecast")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getForecastData(@PathVariable Long deviceId, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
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
     * Get realtime data with metric changes (comparison to 1 hour ago)
     */
    @GetMapping("/api/sensor-data/{deviceId}/realtime")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getRealtimeData(@PathVariable Long deviceId, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (!userHasAccessToDevice(user, deviceId)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "Access denied"));
        }
        log.info("Fetching realtime data with changes for device {}", deviceId);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);

        // Get latest reading
        SensorData latest = sensorDataService.findLatestByDeviceId(deviceId);

        // Get reading from ~1 hour ago
        java.time.LocalDateTime oneHourAgo = java.time.LocalDateTime.now().minusHours(1);
        List<SensorData> hourAgoReadings = sensorDataService.findByDeviceIdWithTimeRange(deviceId, "24h");
        SensorData hourAgoReading = hourAgoReadings.stream()
                .filter(r -> r.getTimestamp() != null && r.getTimestamp().isBefore(oneHourAgo))
                .reduce((first, second) -> second) // Get the last one before 1 hour ago
                .orElse(null);

        if (latest != null) {
            response.put("timestamp", latest.getTimestamp() != null ?
                    latest.getTimestamp().format(DATE_FORMATTER) : null);

            // Temperature
            Map<String, Object> tempData = new LinkedHashMap<>();
            tempData.put("value", latest.getTemperatureLast());
            tempData.put("unit", "°C");
            if (hourAgoReading != null && latest.getTemperatureLast() != null && hourAgoReading.getTemperatureLast() != null) {
                double change = latest.getTemperatureLast() - hourAgoReading.getTemperatureLast();
                tempData.put("change", Math.round(change * 10) / 10.0);
                tempData.put("direction", change >= 0 ? "up" : "down");
            }
            response.put("temperature", tempData);

            // Humidity
            Map<String, Object> humidityData = new LinkedHashMap<>();
            humidityData.put("value", latest.getHumidityLast());
            humidityData.put("unit", "%");
            if (hourAgoReading != null && latest.getHumidityLast() != null && hourAgoReading.getHumidityLast() != null) {
                double change = latest.getHumidityLast() - hourAgoReading.getHumidityLast();
                humidityData.put("change", Math.round(change * 10) / 10.0);
                humidityData.put("direction", change >= 0 ? "up" : "down");
            }
            response.put("humidity", humidityData);

            // CO2
            Map<String, Object> co2Data = new LinkedHashMap<>();
            co2Data.put("value", latest.getCo2Last());
            co2Data.put("unit", "ppm");
            if (hourAgoReading != null && latest.getCo2Last() != null && hourAgoReading.getCo2Last() != null) {
                double change = latest.getCo2Last() - hourAgoReading.getCo2Last();
                co2Data.put("change", Math.round(change));
                co2Data.put("direction", change >= 0 ? "up" : "down");
            }
            response.put("co2", co2Data);

            // Noise
            Map<String, Object> noiseData = new LinkedHashMap<>();
            noiseData.put("value", latest.getNoiseLast());
            noiseData.put("unit", "dB");
            if (hourAgoReading != null && latest.getNoiseLast() != null && hourAgoReading.getNoiseLast() != null) {
                double change = latest.getNoiseLast() - hourAgoReading.getNoiseLast();
                noiseData.put("change", Math.round(change * 10) / 10.0);
                noiseData.put("direction", change >= 0 ? "up" : "down");
            }
            response.put("noise", noiseData);

            // Occupancy
            Map<String, Object> occupancyData = new LinkedHashMap<>();
            occupancyData.put("value", latest.getOccupancyLast());
            occupancyData.put("unit", "");
            if (hourAgoReading != null && latest.getOccupancyLast() != null && hourAgoReading.getOccupancyLast() != null) {
                int change = latest.getOccupancyLast() - hourAgoReading.getOccupancyLast();
                occupancyData.put("change", change);
                occupancyData.put("direction", change >= 0 ? "up" : "down");
            }
            response.put("occupancy", occupancyData);

            // TVOC
            Map<String, Object> tvocData = new LinkedHashMap<>();
            tvocData.put("value", latest.getTvocLast());
            tvocData.put("unit", "ppb");
            if (hourAgoReading != null && latest.getTvocLast() != null && hourAgoReading.getTvocLast() != null) {
                double change = latest.getTvocLast() - hourAgoReading.getTvocLast();
                tvocData.put("change", Math.round(change));
                tvocData.put("direction", change >= 0 ? "up" : "down");
            }
            response.put("tvoc", tvocData);
        }

        return ResponseEntity.ok(response);
    }

    /**
     * Get threshold exceedance events for combined metrics page
     */
    @GetMapping("/api/sensor-data/{deviceId}/threshold-events")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getThresholdEvents(
            @PathVariable Long deviceId,
            @RequestParam(defaultValue = "24h") String period,
            HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (!userHasAccessToDevice(user, deviceId)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "Access denied"));
        }
        log.info("Fetching threshold events for device {} with period {}", deviceId, period);

        List<SensorData> data = sensorDataService.findByDeviceIdWithTimeRange(deviceId, period);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("period", period);

        // Define thresholds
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

        // Prepare data for bar chart
        response.put("labels", List.of("Temperature", "Humidity", "CO₂", "Noise", "TVOC", "Occupancy"));
        response.put("data", List.of(tempExceedances, humidityExceedances, co2Exceedances, noiseExceedances, tvocExceedances, occupancyExceedances));
        response.put("totalReadings", data.size());

        // Thresholds info for tooltip
        response.put("thresholds", Map.of(
                "temperature", String.format("%.0f-%.0f°C", TEMP_LOW, TEMP_HIGH),
                "humidity", String.format("%.0f-%.0f%%", HUMIDITY_LOW, HUMIDITY_HIGH),
                "co2", String.format("<%.0f ppm", CO2_HIGH),
                "noise", String.format("<%.0f dB", NOISE_HIGH),
                "tvoc", String.format("<%.0f ppb", TVOC_HIGH),
                "occupancy", String.format("<%d people", OCCUPANCY_HIGH)
        ));

        return ResponseEntity.ok(response);
    }

    /**
     * Get threshold exceedance events for a room (aggregated from all devices in room)
     */
    @GetMapping("/api/sensor-data/room/{roomId}/threshold-events")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getRoomThresholdEvents(
            @PathVariable Long roomId,
            @RequestParam(defaultValue = "24h") String period,
            HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "Not authenticated"));
        }

        log.info("Fetching threshold events for room {} with period {}", roomId, period);

        // Get all device IDs for this room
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

        // Get data for all devices in the room
        List<SensorData> data = sensorDataService.findByDeviceIdsWithTimeRange(deviceIds, period);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("roomId", roomId);
        response.put("deviceCount", deviceIds.size());
        response.put("period", period);

        // Define thresholds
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

        // Prepare data for bar chart
        response.put("labels", List.of("Temperature", "Humidity", "CO₂", "Noise", "TVOC", "Occupancy"));
        response.put("data", List.of(tempExceedances, humidityExceedances, co2Exceedances, noiseExceedances, tvocExceedances, occupancyExceedances));
        response.put("totalReadings", data.size());

        // Thresholds info for tooltip
        response.put("thresholds", Map.of(
                "temperature", String.format("%.0f-%.0f°C", TEMP_LOW, TEMP_HIGH),
                "humidity", String.format("%.0f-%.0f%%", HUMIDITY_LOW, HUMIDITY_HIGH),
                "co2", String.format("<%.0f ppm", CO2_HIGH),
                "noise", String.format("<%.0f dB", NOISE_HIGH),
                "tvoc", String.format("<%.0f ppb", TVOC_HIGH),
                "occupancy", String.format("<%d people", OCCUPANCY_HIGH)
        ));

        return ResponseEntity.ok(response);
    }

    // ==================== HELPER METHODS ====================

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

    private Map<String, Object> calculateStatistics(List<Double> temperature, List<Double> humidity,
                                                    List<Double> co2, List<Double> noise, List<Double> tvoc, List<Double> occupancy) {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("temperature", calculateMetricStats(temperature, "°C"));
        stats.put("humidity", calculateMetricStats(humidity, "%"));
        stats.put("co2", calculateMetricStats(co2, "ppm"));
        stats.put("noise", calculateMetricStats(noise, "dB"));
        stats.put("tvoc", calculateMetricStats(tvoc, "ppb"));
        stats.put("occupancy", calculateMetricStats(occupancy, ""));
        return stats;
    }

    private Map<String, Object> calculateMetricStats(List<Double> data, String unit) {
        Map<String, Object> stats = new LinkedHashMap<>();

        List<Double> nonNullData = data.stream()
                .filter(Objects::nonNull)
                .toList();

        if (nonNullData.isEmpty()) {
            stats.put("min", "--");
            stats.put("max", "--");
            stats.put("avg", "--");
            stats.put("unit", unit);
            return stats;
        }

        double min = nonNullData.stream().min(Double::compare).orElse(0.0);
        double max = nonNullData.stream().max(Double::compare).orElse(0.0);
        double avg = nonNullData.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);

        stats.put("min", Math.round(min * 10) / 10.0);
        stats.put("max", Math.round(max * 10) / 10.0);
        stats.put("avg", Math.round(avg * 10) / 10.0);
        stats.put("unit", unit);

        return stats;
    }

    private Map<String, Object> generateMockHistogramData(double min, double max, int bins) {
        Map<String, Object> histData = new LinkedHashMap<>();
        List<String> labels = new ArrayList<>();
        List<Integer> data = new ArrayList<>();

        double binSize = (max - min) / bins;
        Random random = new Random(42);

        for (int i = 0; i < bins; i++) {
            double binStart = min + (i * binSize);
            double binEnd = binStart + binSize;
            labels.add(String.format("%.1f-%.1f", binStart, binEnd));
            data.add(random.nextInt(50) + 10);
        }

        histData.put("labels", labels);
        histData.put("data", data);
        return histData;
    }

    private Map<String, Object> generateMockScatterData() {
        Map<String, Object> scatterData = new LinkedHashMap<>();
        Random random = new Random(42);

        List<Map<String, Double>> tempOccupancy = new ArrayList<>();
        for (int i = 0; i < 30; i++) {
            Map<String, Double> point = new HashMap<>();
            point.put("x", 18 + random.nextDouble() * 8);
            point.put("y", 10.0 + random.nextDouble() * 80);
            tempOccupancy.add(point);
        }
        scatterData.put("temperatureVsOccupancy", tempOccupancy);

        List<Map<String, Double>> co2Occupancy = new ArrayList<>();
        for (int i = 0; i < 30; i++) {
            Map<String, Double> point = new HashMap<>();
            point.put("x", 350 + random.nextDouble() * 200);
            point.put("y", 10.0 + random.nextDouble() * 80);
            co2Occupancy.add(point);
        }
        scatterData.put("co2VsOccupancy", co2Occupancy);

        return scatterData;
    }

    private List<Double> generateMockForecastData(int points, double min, double max) {
        List<Double> data = new ArrayList<>();
        Random random = new Random(42);

        double current = min + (max - min) / 2;
        for (int i = 0; i < points; i++) {
            current += (random.nextDouble() - 0.5) * (max - min) * 0.2;
            current = Math.max(min, Math.min(max, current));
            data.add(Math.round(current * 10) / 10.0);
        }

        return data;
    }

    /**
     * Get external weather data for a specific room's location
     */
    @GetMapping("/api/sensor-data/room/{roomId}/external")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getExternalDataForRoom(@PathVariable Long roomId, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "Not authenticated"));
        }

        log.info("Fetching external data for room {}", roomId);

        Map<String, Object> response = new LinkedHashMap<>();

        // Get room and its location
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

        // Get external data for this location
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

        // External temperature
        Map<String, Object> extTempData = new LinkedHashMap<>();
        extTempData.put("value", externalData.getExternalTemperature());
        extTempData.put("unit", "°C");
        response.put("externalTemperature", extTempData);

        // External humidity
        Map<String, Object> extHumidityData = new LinkedHashMap<>();
        extHumidityData.put("value", externalData.getExternalHumidity());
        extHumidityData.put("unit", "%");
        response.put("externalHumidity", extHumidityData);

        // Source and timestamp
        response.put("source", externalData.getExternalSource());
        response.put("timestamp", externalData.getTimestamp() != null ?
                externalData.getTimestamp().format(DATE_FORMATTER) : null);

        return ResponseEntity.ok(response);
    }

    /**
     * Get external weather data for all locations (aggregated view)
     */
    @GetMapping("/api/sensor-data/external/latest")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getLatestExternalData(HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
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

        // External temperature
        Map<String, Object> extTempData = new LinkedHashMap<>();
        extTempData.put("value", externalData.getExternalTemperature());
        extTempData.put("unit", "°C");
        response.put("externalTemperature", extTempData);

        // External humidity
        Map<String, Object> extHumidityData = new LinkedHashMap<>();
        extHumidityData.put("value", externalData.getExternalHumidity());
        extHumidityData.put("unit", "%");
        response.put("externalHumidity", extHumidityData);

        // Source and timestamp
        response.put("source", externalData.getExternalSource());
        response.put("timestamp", externalData.getTimestamp() != null ?
                externalData.getTimestamp().format(DATE_FORMATTER) : null);

        if (externalData.getLocation() != null) {
            response.put("locationId", externalData.getLocation().getId());
            response.put("locationName", externalData.getLocation().getName());
        }

        return ResponseEntity.ok(response);
    }

    // ==================== ALERTS API ====================

    /**
     * Get active alerts for user's rooms
     */
    @GetMapping("/api/alerts/active")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getActiveAlerts(HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "Not authenticated"));
        }

        log.info("Fetching active alerts for user {}", user.getId());

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);

        // Get user's rooms
        List<Room> userRooms = roomService.getRoomsByUserId(user.getId());
        List<Long> roomIds = userRooms.stream().map(Room::getId).toList();

        // Get alerts for user's rooms
        List<Alert> alerts = alertService.getUnresolvedAlertsByRooms(roomIds);

        List<Map<String, Object>> alertList = new ArrayList<>();
        for (Alert alert : alerts) {
            Map<String, Object> alertData = new LinkedHashMap<>();
            alertData.put("id", alert.getId());
            alertData.put("roomId", alert.getRoom().getId());
            alertData.put("roomNumber", alert.getRoom().getRoomNumber());
            alertData.put("type", alert.getAlertType());
            alertData.put("message", getAlertMessage(alert.getAlertType()));
            alertData.put("severity", getAlertSeverity(alert.getAlertType()));
            alertData.put("icon", getAlertIcon(alert.getAlertType()));
            alertData.put("timestamp", alert.getTimestamp() != null ?
                    alert.getTimestamp().format(DATE_FORMATTER) : null);
            alertList.add(alertData);
        }

        response.put("alerts", alertList);
        response.put("count", alertList.size());
        response.put("hasAlerts", !alertList.isEmpty());

        return ResponseEntity.ok(response);
    }

    /**
     * Get active alerts for a specific room
     */
    @GetMapping("/api/alerts/room/{roomId}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getAlertsForRoom(@PathVariable Long roomId, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "Not authenticated"));
        }

        log.info("Fetching alerts for room {}", roomId);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);

        List<Alert> alerts = alertService.getUnresolvedAlertsByRoom(roomId);

        List<Map<String, Object>> alertList = new ArrayList<>();
        for (Alert alert : alerts) {
            Map<String, Object> alertData = new LinkedHashMap<>();
            alertData.put("id", alert.getId());
            alertData.put("type", alert.getAlertType());
            alertData.put("message", getAlertMessage(alert.getAlertType()));
            alertData.put("severity", getAlertSeverity(alert.getAlertType()));
            alertData.put("icon", getAlertIcon(alert.getAlertType()));
            alertData.put("timestamp", alert.getTimestamp() != null ?
                    alert.getTimestamp().format(DATE_FORMATTER) : null);
            alertList.add(alertData);
        }

        response.put("alerts", alertList);
        response.put("count", alertList.size());

        return ResponseEntity.ok(response);
    }

    /**
     * Resolve an alert
     */
    @PostMapping("/api/alerts/{alertId}/resolve")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> resolveAlert(@PathVariable Long alertId, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "Not authenticated"));
        }

        log.info("Resolving alert {}", alertId);

        Alert resolved = alertService.resolveAlert(alertId);
        if (resolved != null) {
            return ResponseEntity.ok(Map.of("success", true, "message", "Alert resolved"));
        } else {
            return ResponseEntity.ok(Map.of("success", false, "message", "Alert not found"));
        }
    }

    /**
     * Get health score for a room based on latest sensor data
     */
    @GetMapping("/api/health-score/room/{roomId}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getHealthScore(@PathVariable Long roomId, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "Not authenticated"));
        }

        log.info("Calculating health score for room {}", roomId);

        Map<String, Object> response = new LinkedHashMap<>();

        // Get devices in room
        List<Long> deviceIds = deviceService.getDeviceIdsByRoom(roomId);
        if (deviceIds.isEmpty()) {
            response.put("success", false);
            response.put("message", "No devices in room");
            response.put("score", 0);
            return ResponseEntity.ok(response);
        }

        // Get latest sensor data from first device
        SensorData latest = sensorDataService.findLatestByDeviceId(deviceIds.get(0));
        if (latest == null) {
            response.put("success", false);
            response.put("message", "No sensor data available");
            response.put("score", 0);
            return ResponseEntity.ok(response);
        }

        // Calculate health score
        int score = alertService.calculateHealthScore(
            latest.getTemperatureLast(),
            latest.getHumidityLast(),
            latest.getCo2Last(),
            latest.getNoiseLast(),
            latest.getTvocLast(),
            latest.getOccupancyLast()
        );

        response.put("success", true);
        response.put("score", score);
        response.put("label", getHealthLabel(score));
        response.put("color", getHealthColor(score));

        return ResponseEntity.ok(response);
    }

    /**
     * Get health score for current device/room selection
     */
    @GetMapping("/api/health-score/device/{deviceId}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getHealthScoreForDevice(@PathVariable Long deviceId, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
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

        int score = alertService.calculateHealthScore(
            latest.getTemperatureLast(),
            latest.getHumidityLast(),
            latest.getCo2Last(),
            latest.getNoiseLast(),
            latest.getTvocLast(),
            latest.getOccupancyLast()
        );

        response.put("success", true);
        response.put("score", score);
        response.put("label", getHealthLabel(score));
        response.put("color", getHealthColor(score));

        // Also check/create alerts based on current data
        // Get device to find its room
        Optional<Device> deviceOpt = deviceService.getDeviceById(deviceId);
        if (deviceOpt.isPresent() && deviceOpt.get().getRoom() != null) {
            alertService.checkAndCreateAlerts(
                deviceOpt.get().getRoom().getId(),
                latest.getTemperatureLast(),
                latest.getHumidityLast(),
                latest.getCo2Last(),
                latest.getNoiseLast(),
                latest.getTvocLast(),
                latest.getOccupancyLast()
            );
        }

        return ResponseEntity.ok(response);
    }

    // ==================== ALERT HELPER METHODS ====================

    private String getAlertMessage(String alertType) {
        return switch (alertType) {
            case "TEMPERATURE_HIGH" -> "Temperature is too high (>26°C)";
            case "TEMPERATURE_LOW" -> "Temperature is too low (<18°C)";
            case "HUMIDITY_HIGH" -> "Humidity is too high (>70%)";
            case "HUMIDITY_LOW" -> "Humidity is too low (<30%)";
            case "CO2_CRITICAL" -> "CO₂ level is critical (>1000 ppm)";
            case "CO2_WARNING" -> "CO₂ level is elevated (>800 ppm)";
            case "NOISE_HIGH" -> "Noise level is high (>70 dB)";
            case "TVOC_CRITICAL" -> "Air quality is poor - high TVOC (>500 ppb)";
            case "TVOC_WARNING" -> "Air quality warning - elevated TVOC (>300 ppb)";
            case "OCCUPANCY_HIGH" -> "Room occupancy is high";
            default -> "Alert: " + alertType;
        };
    }

    private String getAlertSeverity(String alertType) {
        if (alertType.contains("CRITICAL") || alertType.equals("TEMPERATURE_HIGH") ||
            alertType.equals("TEMPERATURE_LOW")) {
            return "danger";
        } else if (alertType.contains("WARNING") || alertType.contains("HIGH") ||
                   alertType.contains("LOW")) {
            return "warning";
        }
        return "info";
    }

    private String getAlertIcon(String alertType) {
        if (alertType.contains("TEMPERATURE")) return "🌡️";
        if (alertType.contains("HUMIDITY")) return "💧";
        if (alertType.contains("CO2")) return "🌫️";
        if (alertType.contains("NOISE")) return "🔊";
        if (alertType.contains("TVOC")) return "🧪";
        if (alertType.contains("OCCUPANCY")) return "👥";
        return "⚠️";
    }

    private String getHealthLabel(int score) {
        if (score >= 90) return "Excellent";
        if (score >= 75) return "Good";
        if (score >= 60) return "Fair";
        if (score >= 40) return "Poor";
        return "Critical";
    }

    private String getHealthColor(int score) {
        if (score >= 90) return "#22c55e"; // Green
        if (score >= 75) return "#84cc16"; // Lime
        if (score >= 60) return "#eab308"; // Yellow
        if (score >= 40) return "#f97316"; // Orange
        return "#ef4444"; // Red
    }
}
