package be.kdg.programming3.int3t15.presentation;

import be.kdg.programming3.int3t15.domain.Alert;
import be.kdg.programming3.int3t15.domain.Room;
import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.service.AlertService;
import be.kdg.programming3.int3t15.service.DeviceService;
import be.kdg.programming3.int3t15.service.RoomService;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * REST Controller for Alert management
 * Provides API endpoints for fetching and managing alerts
 */
@Controller
@Slf4j
@RequestMapping("/api/alerts")
public class AlertController {

    private final AlertService alertService;
    private final RoomService roomService;
    private final DeviceService deviceService;

    public AlertController(AlertService alertService, RoomService roomService, DeviceService deviceService) {
        this.alertService = alertService;
        this.roomService = roomService;
        this.deviceService = deviceService;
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
     * Get all active alerts for the current user
     */
    @GetMapping("/active")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getActiveAlerts(HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        List<Long> roomIds = getUserRoomIds(user);

        Map<String, Object> response = new HashMap<>();

        if (roomIds.isEmpty()) {
            response.put("success", true);
            response.put("alerts", List.of());
            response.put("counts", Map.of("critical", 0, "warning", 0, "info", 0));
            return ResponseEntity.ok(response);
        }

        List<Alert> activeAlerts = alertService.getUnresolvedAlertsByRooms(roomIds);
        Map<String, Long> counts = alertService.countAlertsBySeverityForRooms(roomIds);

        List<Map<String, Object>> alertDtos = activeAlerts.stream()
                .map(this::mapAlertToDto)
                .collect(Collectors.toList());

        response.put("success", true);
        response.put("alerts", alertDtos);
        response.put("counts", counts);

        return ResponseEntity.ok(response);
    }

    /**
     * Get alert history (all alerts including resolved)
     */
    @GetMapping("/history")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getAlertHistory(
            HttpSession session,
            @RequestParam(defaultValue = "24") int hours) {
        User user = (User) session.getAttribute("loggedInUser");
        List<Long> roomIds = getUserRoomIds(user);

        Map<String, Object> response = new HashMap<>();

        if (roomIds.isEmpty()) {
            response.put("success", true);
            response.put("alerts", List.of());
            return ResponseEntity.ok(response);
        }

        List<Alert> recentAlerts = alertService.getRecentAlertsByRooms(roomIds, hours);

        List<Map<String, Object>> alertDtos = recentAlerts.stream()
                .map(this::mapAlertToDto)
                .collect(Collectors.toList());

        response.put("success", true);
        response.put("alerts", alertDtos);
        response.put("totalCount", recentAlerts.size());

        return ResponseEntity.ok(response);
    }

    /**
     * Get alerts by severity
     */
    @GetMapping("/by-severity/{severity}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getAlertsBySeverity(
            HttpSession session,
            @PathVariable String severity) {
        User user = (User) session.getAttribute("loggedInUser");
        List<Long> roomIds = getUserRoomIds(user);

        Map<String, Object> response = new HashMap<>();

        if (roomIds.isEmpty()) {
            response.put("success", true);
            response.put("alerts", List.of());
            return ResponseEntity.ok(response);
        }

        List<Alert> activeAlerts = alertService.getUnresolvedAlertsByRooms(roomIds);

        List<Map<String, Object>> filteredAlerts = activeAlerts.stream()
                .filter(a -> alertService.getAlertSeverity(a.getAlertType()).equals(severity))
                .map(this::mapAlertToDto)
                .collect(Collectors.toList());

        response.put("success", true);
        response.put("alerts", filteredAlerts);
        response.put("severity", severity);

        return ResponseEntity.ok(response);
    }

    /**
     * Get alerts for a specific room
     */
    @GetMapping("/room/{roomId}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getAlertsForRoom(
            HttpSession session,
            @PathVariable Long roomId) {
        User user = (User) session.getAttribute("loggedInUser");
        Map<String, Object> response = new HashMap<>();

        if (user == null) {
            response.put("success", false);
            response.put("message", "User not authenticated");
            return ResponseEntity.status(401).body(response);
        }

        List<Alert> alerts = alertService.getUnresolvedAlertsByRoom(roomId);

        List<Map<String, Object>> alertDtos = alerts.stream()
                .map(this::mapAlertToDto)
                .collect(Collectors.toList());

        response.put("success", true);
        response.put("alerts", alertDtos);
        response.put("roomId", roomId);
        response.put("count", alerts.size());

        return ResponseEntity.ok(response);
    }

    /**
     * Resolve an alert
     */
    @PostMapping("/{alertId}/resolve")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> resolveAlert(
            HttpSession session,
            @PathVariable Long alertId) {
        User user = (User) session.getAttribute("loggedInUser");
        Map<String, Object> response = new HashMap<>();

        if (user == null) {
            response.put("success", false);
            response.put("message", "User not authenticated");
            return ResponseEntity.status(401).body(response);
        }

        Alert resolved = alertService.resolveAlert(alertId);

        if (resolved != null) {
            response.put("success", true);
            response.put("message", "Alert resolved successfully");
            response.put("alert", mapAlertToDto(resolved));
        } else {
            response.put("success", false);
            response.put("message", "Alert not found");
        }

        return ResponseEntity.ok(response);
    }

    /**
     * Get alert counts summary
     */
    @GetMapping("/counts")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getAlertCounts(HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        List<Long> roomIds = getUserRoomIds(user);

        Map<String, Object> response = new HashMap<>();

        if (roomIds.isEmpty()) {
            response.put("success", true);
            response.put("counts", Map.of("critical", 0L, "warning", 0L, "info", 0L, "total", 0L));
            return ResponseEntity.ok(response);
        }

        Map<String, Long> counts = alertService.countAlertsBySeverityForRooms(roomIds);
        long total = counts.values().stream().mapToLong(Long::longValue).sum();
        counts.put("total", total);

        response.put("success", true);
        response.put("counts", counts);

        return ResponseEntity.ok(response);
    }

    /**
     * Map Alert entity to DTO for JSON response
     */
    private Map<String, Object> mapAlertToDto(Alert alert) {
        Map<String, Object> dto = new HashMap<>();
        dto.put("id", alert.getId());
        dto.put("roomId", alert.getRoom().getId());
        dto.put("roomNumber", alert.getRoom().getRoomNumber());
        dto.put("roomFloor", alert.getRoom().getFloor());
        dto.put("alertType", alert.getAlertType());
        dto.put("displayName", alertService.getAlertTypeDisplayName(alert.getAlertType()));
        dto.put("severity", alertService.getAlertSeverity(alert.getAlertType()));
        dto.put("message", alertService.getAlertMessage(alert.getAlertType(), alert.getRoom()));
        dto.put("timestamp", alert.getTimestamp().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        dto.put("timeAgo", getTimeAgo(alert.getTimestamp()));
        dto.put("resolved", alert.getResolved());

        if (alert.getResolvedAt() != null) {
            dto.put("resolvedAt", alert.getResolvedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        }

        return dto;
    }

    /**
     * Get human-readable time ago string
     */
    private String getTimeAgo(LocalDateTime timestamp) {
        Duration duration = Duration.between(timestamp, LocalDateTime.now());

        long minutes = duration.toMinutes();
        if (minutes < 1) return "Just now";
        if (minutes < 60) return minutes + " minute" + (minutes == 1 ? "" : "s") + " ago";

        long hours = duration.toHours();
        if (hours < 24) return hours + " hour" + (hours == 1 ? "" : "s") + " ago";

        long days = duration.toDays();
        if (days < 7) return days + " day" + (days == 1 ? "" : "s") + " ago";

        return timestamp.format(DateTimeFormatter.ofPattern("MMM d, yyyy"));
    }
}

