package be.kdg.programming3.int3t15.presentation;

import be.kdg.programming3.int3t15.domain.IndexEntry;
import be.kdg.programming3.int3t15.domain.Room;
import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.service.IndexEntryService;
import be.kdg.programming3.int3t15.service.RoomService;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * REST Controller for Comfort and Safety Index data
 * Provides API endpoints for fetching index history and current values
 */
@Controller
@Slf4j
@RequestMapping("/api/indices")
public class IndexController {

    private final IndexEntryService indexEntryService;
    private final RoomService roomService;

    public IndexController(IndexEntryService indexEntryService, RoomService roomService) {
        this.indexEntryService = indexEntryService;
        this.roomService = roomService;
    }

    /**
     * Get room IDs for the current user
     */
    private List<Long> getUserRoomIds(User user) {
        if (user == null) {
            return List.of();
        }

        List<Room> rooms;
        if (user.getRole() != null && user.getRole().equalsIgnoreCase("ADMIN")) {
            rooms = roomService.getRoomsWithDevices();
        } else {
            rooms = roomService.getRoomsWithDevicesByUserId(user.getId());
        }

        return rooms.stream().map(Room::getId).collect(Collectors.toList());
    }

    /**
     * Get latest comfort and safety indices for all user rooms
     */
    @GetMapping("/latest")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getLatestIndices(HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        List<Long> roomIds = getUserRoomIds(user);

        Map<String, Object> response = new HashMap<>();

        if (roomIds.isEmpty()) {
            response.put("success", true);
            response.put("indices", List.of());
            return ResponseEntity.ok(response);
        }

        List<IndexEntry> latestIndices = indexEntryService.getLatestIndicesForRooms(roomIds);

        List<Map<String, Object>> indexDtos = latestIndices.stream()
                .map(this::mapIndexToDto)
                .collect(Collectors.toList());

        response.put("success", true);
        response.put("indices", indexDtos);

        return ResponseEntity.ok(response);
    }

    /**
     * Get latest index for a specific room
     */
    @GetMapping("/room/{roomId}/latest")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getLatestIndexForRoom(
            HttpSession session,
            @PathVariable Long roomId) {
        User user = (User) session.getAttribute("loggedInUser");
        Map<String, Object> response = new HashMap<>();

        Optional<IndexEntry> latest = indexEntryService.getLatestIndexForRoom(roomId);

        if (latest.isPresent()) {
            response.put("success", true);
            response.put("index", mapIndexToDto(latest.get()));
        } else {
            response.put("success", true);
            response.put("index", null);
            response.put("message", "No index data available for this room");
        }

        return ResponseEntity.ok(response);
    }

    /**
     * Get index history for all user rooms
     */
    @GetMapping("/history")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getIndexHistory(
            HttpSession session,
            @RequestParam(defaultValue = "24") int hours) {
        User user = (User) session.getAttribute("loggedInUser");
        List<Long> roomIds = getUserRoomIds(user);

        Map<String, Object> response = new HashMap<>();

        if (roomIds.isEmpty()) {
            response.put("success", true);
            response.put("history", List.of());
            return ResponseEntity.ok(response);
        }

        List<IndexEntry> history = indexEntryService.getIndexHistoryForRooms(roomIds, hours);

        List<Map<String, Object>> historyDtos = history.stream()
                .map(this::mapIndexToDto)
                .collect(Collectors.toList());

        response.put("success", true);
        response.put("history", historyDtos);
        response.put("totalCount", history.size());

        return ResponseEntity.ok(response);
    }

    /**
     * Get index history for a specific room
     */
    @GetMapping("/room/{roomId}/history")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getIndexHistoryForRoom(
            HttpSession session,
            @PathVariable Long roomId,
            @RequestParam(defaultValue = "24") int hours) {
        Map<String, Object> response = new HashMap<>();

        List<IndexEntry> history = indexEntryService.getIndexHistoryForRoom(roomId, hours);

        List<Map<String, Object>> historyDtos = history.stream()
                .map(this::mapIndexToDto)
                .collect(Collectors.toList());

        response.put("success", true);
        response.put("history", historyDtos);
        response.put("roomId", roomId);

        return ResponseEntity.ok(response);
    }

    /**
     * Get comfort and safety statistics
     */
    @GetMapping("/statistics")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getIndexStatistics(
            HttpSession session,
            @RequestParam(defaultValue = "24") int hours) {
        User user = (User) session.getAttribute("loggedInUser");
        List<Long> roomIds = getUserRoomIds(user);

        Map<String, Object> response = new HashMap<>();

        if (roomIds.isEmpty()) {
            response.put("success", true);
            response.put("comfortDistribution", Map.of());
            response.put("safetyDistribution", Map.of());
            response.put("averageComfort", Map.of());
            response.put("averageSafety", Map.of());
            return ResponseEntity.ok(response);
        }

        Map<String, Long> comfortDist = indexEntryService.getComfortDistribution(roomIds, hours);
        Map<String, Long> safetyDist = indexEntryService.getSafetyDistribution(roomIds, hours);
        Map<Long, Double> avgComfort = indexEntryService.getAverageComfortIndices(roomIds, hours);
        Map<Long, Double> avgSafety = indexEntryService.getAverageSafetyIndices(roomIds, hours);

        response.put("success", true);
        response.put("comfortDistribution", comfortDist);
        response.put("safetyDistribution", safetyDist);
        response.put("averageComfort", avgComfort);
        response.put("averageSafety", avgSafety);

        return ResponseEntity.ok(response);
    }

    /**
     * Calculate current index values (without storing)
     */
    @PostMapping("/calculate")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> calculateIndex(
            @RequestBody Map<String, Object> sensorData) {
        Map<String, Object> response = new HashMap<>();

        try {
            Double temperature = sensorData.get("temperature") != null ?
                    ((Number) sensorData.get("temperature")).doubleValue() : null;
            Double humidity = sensorData.get("humidity") != null ?
                    ((Number) sensorData.get("humidity")).doubleValue() : null;
            Double co2 = sensorData.get("co2") != null ?
                    ((Number) sensorData.get("co2")).doubleValue() : null;
            Double noise = sensorData.get("noise") != null ?
                    ((Number) sensorData.get("noise")).doubleValue() : null;
            Double tvoc = sensorData.get("tvoc") != null ?
                    ((Number) sensorData.get("tvoc")).doubleValue() : null;
            Integer occupancy = sensorData.get("occupancy") != null ?
                    ((Number) sensorData.get("occupancy")).intValue() : null;

            double comfortIndex = indexEntryService.calculateComfortIndex(
                    temperature, humidity, co2, noise, tvoc, occupancy);
            double safetyIndex = indexEntryService.calculateSafetyIndex(temperature, co2, tvoc);

            response.put("success", true);
            response.put("comfortIndex", comfortIndex);
            response.put("comfortLabel", indexEntryService.getComfortLabel(comfortIndex));
            response.put("safetyIndex", safetyIndex);
            response.put("safetyLabel", indexEntryService.getSafetyLabel(safetyIndex));

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error calculating indices: " + e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * Map IndexEntry entity to DTO for JSON response
     */
    private Map<String, Object> mapIndexToDto(IndexEntry entry) {
        Map<String, Object> dto = new HashMap<>();
        dto.put("id", entry.getId());
        dto.put("roomId", entry.getRoom().getId());
        dto.put("roomNumber", entry.getRoom().getRoomNumber());
        dto.put("roomFloor", entry.getRoom().getFloor());
        dto.put("timestamp", entry.getTimestamp().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        dto.put("comfortIndex", entry.getComfortIndex());
        dto.put("comfortLabel", entry.getComfortLabel());
        dto.put("safetyIndex", entry.getSafetyIndex());
        dto.put("safetyLabel", entry.getSafetyLabel());

        // Add color codes for UI
        dto.put("comfortColor", getComfortColor(entry.getComfortLabel()));
        dto.put("safetyColor", getSafetyColor(entry.getSafetyLabel()));

        return dto;
    }

    private String getComfortColor(String label) {
        if (label == null) return "#6c757d";
        return switch (label) {
            case "Excellent" -> "#28a745";
            case "Good" -> "#5cb85c";
            case "Average" -> "#ffc107";
            case "Poor" -> "#fd7e14";
            case "Critical" -> "#dc3545";
            default -> "#6c757d";
        };
    }

    private String getSafetyColor(String label) {
        if (label == null) return "#6c757d";
        return switch (label) {
            case "Safe" -> "#28a745";
            case "Warning" -> "#ffc107";
            case "Danger" -> "#dc3545";
            default -> "#6c757d";
        };
    }
}

