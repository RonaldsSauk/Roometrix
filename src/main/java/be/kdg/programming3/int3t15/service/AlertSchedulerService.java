package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.Device;
import be.kdg.programming3.int3t15.domain.Room;
import be.kdg.programming3.int3t15.domain.SensorData;
import be.kdg.programming3.int3t15.domain.ThresholdConstants;
import be.kdg.programming3.int3t15.repository.SensorDataRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import static be.kdg.programming3.int3t15.domain.ThresholdConstants.*;

/**
 * Scheduled service for automatic alert checking.
 * Monitors sensor readings and creates alerts when thresholds are exceeded
 * for a sustained period (defined by {@link ThresholdConstants#SUSTAINED_THRESHOLD_SECONDS}).
 *
 * <p>This service runs periodically to:</p>
 * <ul>
 *   <li>Check all rooms with active devices</li>
 *   <li>Analyze readings from the last 30 seconds</li>
 *   <li>Create alerts for sustained threshold violations</li>
 *   <li>Auto-resolve alerts when readings return to normal</li>
 * </ul>
 *
 * @author Roometrix Team
 * @see AlertService
 * @see ThresholdConstants
 */
@Service
@Slf4j
public class AlertSchedulerService {

    private final AlertService alertService;
    private final RoomService roomService;
    private final DeviceService deviceService;
    private final SensorDataRepository sensorDataRepository;

    public AlertSchedulerService(AlertService alertService,
                                  RoomService roomService,
                                  DeviceService deviceService,
                                  SensorDataRepository sensorDataRepository) {
        this.alertService = alertService;
        this.roomService = roomService;
        this.deviceService = deviceService;
        this.sensorDataRepository = sensorDataRepository;
    }

    /**
     * Scheduled task that runs every 10 seconds to check for sustained threshold violations
     * Creates alerts only if readings have been exceeding thresholds for 30+ seconds
     */
    @Scheduled(fixedRate = 10000) // Run every 10 seconds
    public void checkSustainedThresholdViolations() {
        log.debug("Running scheduled alert check...");

        try {
            // Get all rooms that have devices
            List<Room> roomsWithDevices = roomService.getRoomsWithDevices();

            if (roomsWithDevices.isEmpty()) {
                log.debug("No rooms with devices found, skipping alert check");
                return;
            }

            LocalDateTime since = LocalDateTime.now().minusSeconds(SUSTAINED_THRESHOLD_SECONDS);

            for (Room room : roomsWithDevices) {
                checkRoomForSustainedViolations(room, since);
            }

        } catch (Exception e) {
            log.error("Error during scheduled alert check: {}", e.getMessage(), e);
        }
    }

    /**
     * Check a specific room for sustained threshold violations
     */
    private void checkRoomForSustainedViolations(Room room, LocalDateTime since) {
        // Get all devices in this room
        List<Device> devices = deviceService.getDevicesByRoom(room.getId());

        if (devices.isEmpty()) {
            return;
        }

        // Get device IDs
        List<Long> deviceIds = devices.stream()
                .map(Device::getId)
                .collect(Collectors.toList());

        // Get all readings from the last 30 seconds for these devices
        List<SensorData> recentReadings = sensorDataRepository.findByDeviceIdsSince(deviceIds, since);

        if (recentReadings.isEmpty()) {
            log.debug("No recent readings for room {} in the last {} seconds",
                    room.getRoomNumber(), SUSTAINED_THRESHOLD_SECONDS);
            return;
        }

        // We need at least 2 readings to confirm sustained violation
        // (to ensure it's not just a momentary spike)
        if (recentReadings.size() < 2) {
            log.debug("Not enough readings ({}) for room {} to confirm sustained violation",
                    recentReadings.size(), room.getRoomNumber());
            return;
        }

        // Calculate averages across all recent readings
        AverageReadings averages = calculateAverages(recentReadings);

        // Check if ALL readings in the period exceed thresholds (sustained violation)
        checkAndCreateAlerts(room, recentReadings, averages);
    }

    /**
     * Calculate average values from multiple readings
     */
    private AverageReadings calculateAverages(List<SensorData> readings) {
        double tempSum = 0, humSum = 0, co2Sum = 0, noiseSum = 0, tvocSum = 0;
        int occSum = 0;
        int tempCount = 0, humCount = 0, co2Count = 0, noiseCount = 0, tvocCount = 0, occCount = 0;

        for (SensorData reading : readings) {
            if (reading.getTemperatureLast() != null) {
                tempSum += reading.getTemperatureLast();
                tempCount++;
            }
            if (reading.getHumidityLast() != null) {
                humSum += reading.getHumidityLast();
                humCount++;
            }
            if (reading.getCo2Last() != null) {
                co2Sum += reading.getCo2Last();
                co2Count++;
            }
            if (reading.getNoiseLast() != null) {
                noiseSum += reading.getNoiseLast();
                noiseCount++;
            }
            if (reading.getTvocLast() != null) {
                tvocSum += reading.getTvocLast();
                tvocCount++;
            }
            if (reading.getOccupancyLast() != null) {
                occSum += reading.getOccupancyLast();
                occCount++;
            }
        }

        return new AverageReadings(
                tempCount > 0 ? tempSum / tempCount : null,
                humCount > 0 ? humSum / humCount : null,
                co2Count > 0 ? co2Sum / co2Count : null,
                noiseCount > 0 ? noiseSum / noiseCount : null,
                tvocCount > 0 ? tvocSum / tvocCount : null,
                occCount > 0 ? (occSum / occCount) : null
        );
    }

    /**
     * Check sustained thresholds and create/resolve alerts
     */
    private void checkAndCreateAlerts(Room room, List<SensorData> readings, AverageReadings avg) {
        Long roomId = room.getId();

        // Temperature checks - check if ALL readings exceed threshold
        if (avg.temperature != null) {
            boolean allTempHigh = readings.stream()
                    .filter(r -> r.getTemperatureLast() != null)
                    .allMatch(r -> r.getTemperatureLast() > TEMP_HIGH);
            boolean allTempLow = readings.stream()
                    .filter(r -> r.getTemperatureLast() != null)
                    .allMatch(r -> r.getTemperatureLast() < TEMP_LOW);

            if (allTempHigh) {
                alertService.createAlert(room, "TEMPERATURE_HIGH");
                log.info("Created TEMPERATURE_HIGH alert for room {} (sustained avg: {}°C)",
                        room.getRoomNumber(), String.format("%.1f", avg.temperature));
            } else if (allTempLow) {
                alertService.createAlert(room, "TEMPERATURE_LOW");
                log.info("Created TEMPERATURE_LOW alert for room {} (sustained avg: {}°C)",
                        room.getRoomNumber(), String.format("%.1f", avg.temperature));
            } else {
                // Values returned to normal - resolve alerts
                alertService.resolveAlertsByRoomAndType(roomId, "TEMPERATURE_HIGH");
                alertService.resolveAlertsByRoomAndType(roomId, "TEMPERATURE_LOW");
            }
        }

        // Humidity checks
        if (avg.humidity != null) {
            boolean allHumHigh = readings.stream()
                    .filter(r -> r.getHumidityLast() != null)
                    .allMatch(r -> r.getHumidityLast() > HUMIDITY_HIGH);
            boolean allHumLow = readings.stream()
                    .filter(r -> r.getHumidityLast() != null)
                    .allMatch(r -> r.getHumidityLast() < HUMIDITY_LOW);

            if (allHumHigh) {
                alertService.createAlert(room, "HUMIDITY_HIGH");
                log.info("Created HUMIDITY_HIGH alert for room {} (sustained avg: {}%)",
                        room.getRoomNumber(), String.format("%.1f", avg.humidity));
            } else if (allHumLow) {
                alertService.createAlert(room, "HUMIDITY_LOW");
                log.info("Created HUMIDITY_LOW alert for room {} (sustained avg: {}%)",
                        room.getRoomNumber(), String.format("%.1f", avg.humidity));
            } else {
                alertService.resolveAlertsByRoomAndType(roomId, "HUMIDITY_HIGH");
                alertService.resolveAlertsByRoomAndType(roomId, "HUMIDITY_LOW");
            }
        }

        // CO2 checks
        if (avg.co2 != null) {
            boolean allCo2Critical = readings.stream()
                    .filter(r -> r.getCo2Last() != null)
                    .allMatch(r -> r.getCo2Last() > CO2_HIGH);
            boolean allCo2Warning = readings.stream()
                    .filter(r -> r.getCo2Last() != null)
                    .allMatch(r -> r.getCo2Last() > CO2_WARNING);

            if (allCo2Critical) {
                alertService.createAlert(room, "CO2_CRITICAL");
                log.info("Created CO2_CRITICAL alert for room {} (sustained avg: {} ppm)",
                        room.getRoomNumber(), String.format("%.0f", avg.co2));
            } else if (allCo2Warning) {
                alertService.createAlert(room, "CO2_WARNING");
                alertService.resolveAlertsByRoomAndType(roomId, "CO2_CRITICAL");
                log.info("Created CO2_WARNING alert for room {} (sustained avg: {} ppm)",
                        room.getRoomNumber(), String.format("%.0f", avg.co2));
            } else {
                alertService.resolveAlertsByRoomAndType(roomId, "CO2_CRITICAL");
                alertService.resolveAlertsByRoomAndType(roomId, "CO2_WARNING");
            }
        }

        // Noise checks
        if (avg.noise != null) {
            boolean allNoiseHigh = readings.stream()
                    .filter(r -> r.getNoiseLast() != null)
                    .allMatch(r -> r.getNoiseLast() > NOISE_HIGH);

            if (allNoiseHigh) {
                alertService.createAlert(room, "NOISE_HIGH");
                log.info("Created NOISE_HIGH alert for room {} (sustained avg: {} dB)",
                        room.getRoomNumber(), String.format("%.1f", avg.noise));
            } else {
                alertService.resolveAlertsByRoomAndType(roomId, "NOISE_HIGH");
            }
        }

        // TVOC checks
        if (avg.tvoc != null) {
            boolean allTvocCritical = readings.stream()
                    .filter(r -> r.getTvocLast() != null)
                    .allMatch(r -> r.getTvocLast() > TVOC_HIGH);
            boolean allTvocWarning = readings.stream()
                    .filter(r -> r.getTvocLast() != null)
                    .allMatch(r -> r.getTvocLast() > TVOC_WARNING);

            if (allTvocCritical) {
                alertService.createAlert(room, "TVOC_CRITICAL");
                log.info("Created TVOC_CRITICAL alert for room {} (sustained avg: {} ppb)",
                        room.getRoomNumber(), String.format("%.0f", avg.tvoc));
            } else if (allTvocWarning) {
                alertService.createAlert(room, "TVOC_WARNING");
                alertService.resolveAlertsByRoomAndType(roomId, "TVOC_CRITICAL");
                log.info("Created TVOC_WARNING alert for room {} (sustained avg: {} ppb)",
                        room.getRoomNumber(), String.format("%.0f", avg.tvoc));
            } else {
                alertService.resolveAlertsByRoomAndType(roomId, "TVOC_CRITICAL");
                alertService.resolveAlertsByRoomAndType(roomId, "TVOC_WARNING");
            }
        }

        // Occupancy checks
        if (avg.occupancy != null) {
            boolean allOccHigh = readings.stream()
                    .filter(r -> r.getOccupancyLast() != null)
                    .allMatch(r -> r.getOccupancyLast() > OCCUPANCY_HIGH);

            if (allOccHigh) {
                alertService.createAlert(room, "OCCUPANCY_HIGH");
                log.info("Created OCCUPANCY_HIGH alert for room {} (sustained avg: {} people)",
                        room.getRoomNumber(), avg.occupancy);
            } else {
                alertService.resolveAlertsByRoomAndType(roomId, "OCCUPANCY_HIGH");
            }
        }
    }

    /**
         * Helper class to hold average readings
         */
        private record AverageReadings(Double temperature, Double humidity, Double co2, Double noise, Double tvoc,
                                       Integer occupancy) {
    }
}
