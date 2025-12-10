package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.Alert;
import be.kdg.programming3.int3t15.domain.Room;
import be.kdg.programming3.int3t15.repository.AlertRepository;
import be.kdg.programming3.int3t15.repository.RoomRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementation of AlertService
 * Handles alert creation, resolution, and health score calculation
 */
@Service
@Slf4j
public class AlertServiceImpl implements AlertService {

    private final AlertRepository alertRepository;
    private final RoomRepository roomRepository;

    // Threshold constants
    private static final double TEMP_HIGH = 26.0;
    private static final double TEMP_LOW = 18.0;
    private static final double HUMIDITY_HIGH = 70.0;
    private static final double HUMIDITY_LOW = 30.0;
    private static final double CO2_HIGH = 1000.0;
    private static final double CO2_WARNING = 800.0;
    private static final double NOISE_HIGH = 70.0;
    private static final double TVOC_HIGH = 500.0;
    private static final double TVOC_WARNING = 300.0;
    private static final int OCCUPANCY_HIGH = 50;

    public AlertServiceImpl(AlertRepository alertRepository, RoomRepository roomRepository) {
        this.alertRepository = alertRepository;
        this.roomRepository = roomRepository;
    }

    @Override
    public List<Alert> getUnresolvedAlerts() {
        return alertRepository.findByResolvedFalse();
    }

    @Override
    public List<Alert> getUnresolvedAlertsByRoom(Long roomId) {
        return alertRepository.findByRoomIdAndResolvedFalse(roomId);
    }

    @Override
    public List<Alert> getAlertsByRoom(Long roomId) {
        return alertRepository.findByRoomId(roomId);
    }

    @Override
    public List<Alert> getUnresolvedAlertsByRooms(List<Long> roomIds) {
        List<Alert> allAlerts = new ArrayList<>();
        for (Long roomId : roomIds) {
            allAlerts.addAll(alertRepository.findByRoomIdAndResolvedFalse(roomId));
        }
        return allAlerts;
    }

    @Override
    @Transactional
    public Alert createAlert(Room room, String alertType) {
        // Check if there's already an unresolved alert of the same type for this room
        List<Alert> existingAlerts = alertRepository.findByRoomIdAndAlertType(room.getId(), alertType);
        boolean hasUnresolved = existingAlerts.stream().anyMatch(a -> !Boolean.TRUE.equals(a.getResolved()));

        if (hasUnresolved) {
            log.debug("Alert of type {} already exists for room {}", alertType, room.getId());
            return existingAlerts.stream().filter(a -> !Boolean.TRUE.equals(a.getResolved())).findFirst().orElse(null);
        }

        Alert alert = new Alert(room, alertType);
        Alert saved = alertRepository.save(alert);
        log.info("Created alert: {} for room {}", alertType, room.getRoomNumber());
        return saved;
    }

    @Override
    @Transactional
    public Alert resolveAlert(Long alertId) {
        return alertRepository.findById(alertId)
                .map(alert -> {
                    alert.setResolved(true);
                    alert.setResolvedAt(LocalDateTime.now());
                    log.info("Resolved alert: {}", alertId);
                    return alertRepository.save(alert);
                })
                .orElse(null);
    }

    @Override
    @Transactional
    public void resolveAlertsByRoomAndType(Long roomId, String alertType) {
        List<Alert> alerts = alertRepository.findByRoomIdAndAlertType(roomId, alertType);
        for (Alert alert : alerts) {
            if (!Boolean.TRUE.equals(alert.getResolved())) {
                alert.setResolved(true);
                alert.setResolvedAt(LocalDateTime.now());
                alertRepository.save(alert);
            }
        }
        log.info("Resolved all {} alerts for room {}", alertType, roomId);
    }

    @Override
    @Transactional
    public void checkAndCreateAlerts(Long roomId, Double temperature, Double humidity,
                                     Double co2, Double noise, Double tvoc, Integer occupancy) {
        Room room = roomRepository.findById(roomId).orElse(null);
        if (room == null) {
            log.warn("Room not found: {}", roomId);
            return;
        }

        // Temperature alerts
        if (temperature != null) {
            if (temperature > TEMP_HIGH) {
                createAlert(room, "TEMPERATURE_HIGH");
            } else if (temperature < TEMP_LOW) {
                createAlert(room, "TEMPERATURE_LOW");
            } else {
                resolveAlertsByRoomAndType(roomId, "TEMPERATURE_HIGH");
                resolveAlertsByRoomAndType(roomId, "TEMPERATURE_LOW");
            }
        }

        // Humidity alerts
        if (humidity != null) {
            if (humidity > HUMIDITY_HIGH) {
                createAlert(room, "HUMIDITY_HIGH");
            } else if (humidity < HUMIDITY_LOW) {
                createAlert(room, "HUMIDITY_LOW");
            } else {
                resolveAlertsByRoomAndType(roomId, "HUMIDITY_HIGH");
                resolveAlertsByRoomAndType(roomId, "HUMIDITY_LOW");
            }
        }

        // CO2 alerts
        if (co2 != null) {
            if (co2 > CO2_HIGH) {
                createAlert(room, "CO2_CRITICAL");
            } else if (co2 > CO2_WARNING) {
                createAlert(room, "CO2_WARNING");
                resolveAlertsByRoomAndType(roomId, "CO2_CRITICAL");
            } else {
                resolveAlertsByRoomAndType(roomId, "CO2_CRITICAL");
                resolveAlertsByRoomAndType(roomId, "CO2_WARNING");
            }
        }

        // Noise alerts
        if (noise != null) {
            if (noise > NOISE_HIGH) {
                createAlert(room, "NOISE_HIGH");
            } else {
                resolveAlertsByRoomAndType(roomId, "NOISE_HIGH");
            }
        }

        // TVOC alerts
        if (tvoc != null) {
            if (tvoc > TVOC_HIGH) {
                createAlert(room, "TVOC_CRITICAL");
            } else if (tvoc > TVOC_WARNING) {
                createAlert(room, "TVOC_WARNING");
                resolveAlertsByRoomAndType(roomId, "TVOC_CRITICAL");
            } else {
                resolveAlertsByRoomAndType(roomId, "TVOC_CRITICAL");
                resolveAlertsByRoomAndType(roomId, "TVOC_WARNING");
            }
        }

        // Occupancy alerts
        if (occupancy != null && occupancy > OCCUPANCY_HIGH) {
            createAlert(room, "OCCUPANCY_HIGH");
        } else {
            resolveAlertsByRoomAndType(roomId, "OCCUPANCY_HIGH");
        }
    }

    @Override
    public int calculateHealthScore(Double temperature, Double humidity, Double co2,
                                   Double noise, Double tvoc, Integer occupancy) {
        int score = 100;
        int penalties = 0;

        // Temperature scoring (ideal: 20-24°C)
        if (temperature != null) {
            if (temperature < TEMP_LOW || temperature > TEMP_HIGH) {
                penalties += 15; // Major penalty
            } else if (temperature < 19 || temperature > 25) {
                penalties += 8; // Minor penalty
            } else if (temperature >= 20 && temperature <= 24) {
                // Ideal range - no penalty
            } else {
                penalties += 3; // Slight deviation
            }
        }

        // Humidity scoring (ideal: 40-60%)
        if (humidity != null) {
            if (humidity < HUMIDITY_LOW || humidity > HUMIDITY_HIGH) {
                penalties += 12;
            } else if (humidity < 35 || humidity > 65) {
                penalties += 6;
            } else if (humidity >= 40 && humidity <= 60) {
                // Ideal range
            } else {
                penalties += 2;
            }
        }

        // CO2 scoring (ideal: < 600 ppm)
        if (co2 != null) {
            if (co2 > CO2_HIGH) {
                penalties += 20; // Critical
            } else if (co2 > CO2_WARNING) {
                penalties += 12; // Warning
            } else if (co2 > 600) {
                penalties += 5;
            }
            // < 600 ppm is ideal
        }

        // Noise scoring (ideal: < 50 dB)
        if (noise != null) {
            if (noise > NOISE_HIGH) {
                penalties += 15;
            } else if (noise > 60) {
                penalties += 8;
            } else if (noise > 50) {
                penalties += 3;
            }
        }

        // TVOC scoring (ideal: < 200 ppb)
        if (tvoc != null) {
            if (tvoc > TVOC_HIGH) {
                penalties += 18;
            } else if (tvoc > TVOC_WARNING) {
                penalties += 10;
            } else if (tvoc > 200) {
                penalties += 4;
            }
        }

        // Occupancy doesn't directly affect health score much
        // but high occupancy may correlate with other issues
        if (occupancy != null && occupancy > OCCUPANCY_HIGH) {
            penalties += 5;
        }

        score = Math.max(0, score - penalties);
        return score;
    }

    @Override
    public long countUnresolvedAlerts() {
        return alertRepository.findByResolvedFalse().size();
    }

    @Override
    public long countUnresolvedAlertsByRooms(List<Long> roomIds) {
        return getUnresolvedAlertsByRooms(roomIds).size();
    }

    @Override
    public List<Alert> getAllAlertsByRooms(List<Long> roomIds) {
        if (roomIds == null || roomIds.isEmpty()) {
            return new ArrayList<>();
        }
        return alertRepository.findByRoomIdIn(roomIds);
    }

    @Override
    public List<Alert> getRecentAlertsByRooms(List<Long> roomIds, int hours) {
        if (roomIds == null || roomIds.isEmpty()) {
            return new ArrayList<>();
        }
        LocalDateTime since = LocalDateTime.now().minusHours(hours);
        return alertRepository.findRecentAlertsByRoomIds(roomIds, since);
    }

    @Override
    public List<Alert> getAlertHistory(List<Long> roomIds, LocalDateTime from, LocalDateTime to) {
        if (roomIds == null || roomIds.isEmpty()) {
            return new ArrayList<>();
        }
        return alertRepository.findByRoomIdIn(roomIds).stream()
                .filter(a -> !a.getTimestamp().isBefore(from) && !a.getTimestamp().isAfter(to))
                .toList();
    }

    @Override
    @Transactional
    public Alert createAlert(Room room, String alertType, String message) {
        Alert alert = createAlert(room, alertType);
        // Message is not stored in DB but could be used for logging
        if (alert != null && message != null) {
            log.info("Alert message: {}", message);
        }
        return alert;
    }

    @Override
    public Map<String, Long> countAlertsBySeverityForRooms(List<Long> roomIds) {
        Map<String, Long> counts = new HashMap<>();
        counts.put("critical", 0L);
        counts.put("warning", 0L);
        counts.put("info", 0L);

        if (roomIds == null || roomIds.isEmpty()) {
            return counts;
        }

        List<Alert> unresolvedAlerts = alertRepository.findByRoomIdInAndResolvedFalse(roomIds);
        for (Alert alert : unresolvedAlerts) {
            String severity = getAlertSeverity(alert.getAlertType());
            counts.merge(severity, 1L, Long::sum);
        }

        return counts;
    }

    @Override
    public String getAlertTypeDisplayName(String alertType) {
        if (alertType == null) return "Unknown Alert";

        return switch (alertType) {
            case "TEMPERATURE_HIGH" -> "High Temperature";
            case "TEMPERATURE_LOW" -> "Low Temperature";
            case "HUMIDITY_HIGH" -> "High Humidity";
            case "HUMIDITY_LOW" -> "Low Humidity";
            case "CO2_CRITICAL" -> "Critical CO₂ Level";
            case "CO2_WARNING" -> "Elevated CO₂ Level";
            case "NOISE_HIGH" -> "High Noise Level";
            case "TVOC_CRITICAL" -> "Critical TVOC Level";
            case "TVOC_WARNING" -> "Elevated TVOC Level";
            case "OCCUPANCY_HIGH" -> "High Occupancy";
            default -> alertType.replace("_", " ");
        };
    }

    @Override
    public String getAlertSeverity(String alertType) {
        if (alertType == null) return "info";

        return switch (alertType) {
            case "CO2_CRITICAL", "TVOC_CRITICAL", "TEMPERATURE_HIGH", "TEMPERATURE_LOW" -> "critical";
            case "CO2_WARNING", "TVOC_WARNING", "HUMIDITY_HIGH", "HUMIDITY_LOW", "NOISE_HIGH", "OCCUPANCY_HIGH" -> "warning";
            default -> "info";
        };
    }

    @Override
    public String getAlertMessage(String alertType, Room room) {
        if (alertType == null || room == null) return "Unknown alert condition";

        String roomName = room.getRoomNumber();
        return switch (alertType) {
            case "TEMPERATURE_HIGH" -> String.format("Temperature in %s exceeds safe threshold of %.0f°C. Consider activating cooling systems.", roomName, TEMP_HIGH);
            case "TEMPERATURE_LOW" -> String.format("Temperature in %s is below minimum threshold of %.0f°C. Consider activating heating systems.", roomName, TEMP_LOW);
            case "HUMIDITY_HIGH" -> String.format("Humidity in %s exceeds %.0f%%. High humidity may cause discomfort and mold growth.", roomName, HUMIDITY_HIGH);
            case "HUMIDITY_LOW" -> String.format("Humidity in %s is below %.0f%%. Low humidity may cause dry air discomfort.", roomName, HUMIDITY_LOW);
            case "CO2_CRITICAL" -> String.format("CO₂ concentration in %s exceeds critical threshold of %.0f ppm. Immediate ventilation required.", roomName, CO2_HIGH);
            case "CO2_WARNING" -> String.format("CO₂ concentration in %s is elevated above %.0f ppm. Consider improving ventilation.", roomName, CO2_WARNING);
            case "NOISE_HIGH" -> String.format("Noise levels in %s exceed %.0f dB threshold. Consider noise reduction measures.", roomName, NOISE_HIGH);
            case "TVOC_CRITICAL" -> String.format("TVOC levels in %s exceed critical threshold of %.0f ppb. Air quality is poor.", roomName, TVOC_HIGH);
            case "TVOC_WARNING" -> String.format("TVOC levels in %s are elevated above %.0f ppb. Monitor air quality.", roomName, TVOC_WARNING);
            case "OCCUPANCY_HIGH" -> String.format("Occupancy in %s exceeds comfortable threshold of %d people.", roomName, OCCUPANCY_HIGH);
            default -> String.format("Alert condition detected in %s.", roomName);
        };
    }
}

