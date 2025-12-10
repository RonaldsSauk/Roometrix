package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.IndexEntry;
import be.kdg.programming3.int3t15.domain.Room;
import be.kdg.programming3.int3t15.repository.IndexEntryRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Implementation of IndexEntryService
 * Handles calculation and storage of comfort and safety indices
 */
@Service
@Slf4j
public class IndexEntryServiceImpl implements IndexEntryService {

    private final IndexEntryRepository indexEntryRepository;

    // Comfort thresholds
    private static final double TEMP_IDEAL_MIN = 20.0;
    private static final double TEMP_IDEAL_MAX = 24.0;
    private static final double TEMP_ACCEPTABLE_MIN = 18.0;
    private static final double TEMP_ACCEPTABLE_MAX = 26.0;

    private static final double HUMIDITY_IDEAL_MIN = 40.0;
    private static final double HUMIDITY_IDEAL_MAX = 60.0;
    private static final double HUMIDITY_ACCEPTABLE_MIN = 30.0;
    private static final double HUMIDITY_ACCEPTABLE_MAX = 70.0;

    private static final double CO2_IDEAL = 600.0;
    private static final double CO2_ACCEPTABLE = 800.0;
    private static final double CO2_WARNING = 1000.0;
    private static final double CO2_DANGER = 1500.0;

    private static final double NOISE_IDEAL = 40.0;
    private static final double NOISE_ACCEPTABLE = 55.0;
    private static final double NOISE_HIGH = 70.0;

    private static final double TVOC_IDEAL = 200.0;
    private static final double TVOC_ACCEPTABLE = 300.0;
    private static final double TVOC_WARNING = 500.0;
    private static final double TVOC_DANGER = 1000.0;

    public IndexEntryServiceImpl(IndexEntryRepository indexEntryRepository) {
        this.indexEntryRepository = indexEntryRepository;
    }

    @Override
    @Transactional
    public IndexEntry calculateAndSaveIndex(Room room, Double temperature, Double humidity,
                                             Double co2, Double noise, Double tvoc, Integer occupancy) {
        double comfortIndex = calculateComfortIndex(temperature, humidity, co2, noise, tvoc, occupancy);
        double safetyIndex = calculateSafetyIndex(temperature, co2, tvoc);

        String comfortLabel = getComfortLabel(comfortIndex);
        String safetyLabel = getSafetyLabel(safetyIndex);

        IndexEntry entry = new IndexEntry(room, comfortIndex, comfortLabel, safetyIndex, safetyLabel);
        IndexEntry saved = indexEntryRepository.save(entry);

        log.debug("Saved index entry for room {}: comfort={} ({}), safety={} ({})",
                room.getRoomNumber(), comfortIndex, comfortLabel, safetyIndex, safetyLabel);

        return saved;
    }

    @Override
    public Optional<IndexEntry> getLatestIndexForRoom(Long roomId) {
        return indexEntryRepository.findTopByRoomIdOrderByTimestampDesc(roomId);
    }

    @Override
    public List<IndexEntry> getLatestIndicesForRooms(List<Long> roomIds) {
        if (roomIds == null || roomIds.isEmpty()) {
            return new ArrayList<>();
        }
        return indexEntryRepository.findLatestByRoomIds(roomIds);
    }

    @Override
    public List<IndexEntry> getIndexHistoryForRoom(Long roomId, int hours) {
        LocalDateTime since = LocalDateTime.now().minusHours(hours);
        return indexEntryRepository.findByRoomIdAndTimestampBetweenOrderByTimestampDesc(
                roomId, since, LocalDateTime.now());
    }

    @Override
    public List<IndexEntry> getIndexHistoryForRooms(List<Long> roomIds, int hours) {
        if (roomIds == null || roomIds.isEmpty()) {
            return new ArrayList<>();
        }
        LocalDateTime since = LocalDateTime.now().minusHours(hours);
        return indexEntryRepository.findRecentByRoomIds(roomIds, since);
    }

    @Override
    public double calculateComfortIndex(Double temperature, Double humidity, Double co2,
                                         Double noise, Double tvoc, Integer occupancy) {
        double score = 100.0;
        int factorsCount = 0;
        double totalPenalty = 0;

        // Temperature scoring (30% weight)
        if (temperature != null) {
            factorsCount++;
            double tempPenalty = 0;
            if (temperature >= TEMP_IDEAL_MIN && temperature <= TEMP_IDEAL_MAX) {
                tempPenalty = 0;
            } else if (temperature >= TEMP_ACCEPTABLE_MIN && temperature <= TEMP_ACCEPTABLE_MAX) {
                double deviation = Math.min(Math.abs(temperature - TEMP_IDEAL_MIN),
                                           Math.abs(temperature - TEMP_IDEAL_MAX));
                tempPenalty = deviation * 5;
            } else {
                double deviation = Math.min(Math.abs(temperature - TEMP_ACCEPTABLE_MIN),
                                           Math.abs(temperature - TEMP_ACCEPTABLE_MAX));
                tempPenalty = 15 + deviation * 3;
            }
            totalPenalty += tempPenalty * 0.30;
        }

        // Humidity scoring (20% weight)
        if (humidity != null) {
            factorsCount++;
            double humidityPenalty = 0;
            if (humidity >= HUMIDITY_IDEAL_MIN && humidity <= HUMIDITY_IDEAL_MAX) {
                humidityPenalty = 0;
            } else if (humidity >= HUMIDITY_ACCEPTABLE_MIN && humidity <= HUMIDITY_ACCEPTABLE_MAX) {
                double deviation = Math.min(Math.abs(humidity - HUMIDITY_IDEAL_MIN),
                                           Math.abs(humidity - HUMIDITY_IDEAL_MAX));
                humidityPenalty = deviation * 1.5;
            } else {
                humidityPenalty = 25;
            }
            totalPenalty += humidityPenalty * 0.20;
        }

        // CO2 scoring (25% weight)
        if (co2 != null) {
            factorsCount++;
            double co2Penalty = 0;
            if (co2 <= CO2_IDEAL) {
                co2Penalty = 0;
            } else if (co2 <= CO2_ACCEPTABLE) {
                co2Penalty = (co2 - CO2_IDEAL) / 20;
            } else if (co2 <= CO2_WARNING) {
                co2Penalty = 10 + (co2 - CO2_ACCEPTABLE) / 20;
            } else {
                co2Penalty = 30 + (co2 - CO2_WARNING) / 50;
            }
            totalPenalty += Math.min(co2Penalty, 40) * 0.25;
        }

        // Noise scoring (15% weight)
        if (noise != null) {
            factorsCount++;
            double noisePenalty = 0;
            if (noise <= NOISE_IDEAL) {
                noisePenalty = 0;
            } else if (noise <= NOISE_ACCEPTABLE) {
                noisePenalty = (noise - NOISE_IDEAL) * 0.5;
            } else if (noise <= NOISE_HIGH) {
                noisePenalty = 7.5 + (noise - NOISE_ACCEPTABLE);
            } else {
                noisePenalty = 22.5 + (noise - NOISE_HIGH) * 0.5;
            }
            totalPenalty += Math.min(noisePenalty, 35) * 0.15;
        }

        // TVOC scoring (10% weight)
        if (tvoc != null) {
            factorsCount++;
            double tvocPenalty = 0;
            if (tvoc <= TVOC_IDEAL) {
                tvocPenalty = 0;
            } else if (tvoc <= TVOC_ACCEPTABLE) {
                tvocPenalty = (tvoc - TVOC_IDEAL) / 10;
            } else if (tvoc <= TVOC_WARNING) {
                tvocPenalty = 10 + (tvoc - TVOC_ACCEPTABLE) / 20;
            } else {
                tvocPenalty = 30;
            }
            totalPenalty += Math.min(tvocPenalty, 30) * 0.10;
        }

        // Normalize if not all factors present
        if (factorsCount > 0 && factorsCount < 5) {
            double normalizationFactor = 5.0 / factorsCount;
            totalPenalty *= normalizationFactor;
        }

        score = Math.max(0, Math.min(100, score - totalPenalty));
        return Math.round(score * 10) / 10.0;
    }

    @Override
    public double calculateSafetyIndex(Double temperature, Double co2, Double tvoc) {
        double score = 100.0;
        double penalty = 0;

        // Temperature safety (extreme temps are dangerous)
        if (temperature != null) {
            if (temperature > 35 || temperature < 10) {
                penalty += 40; // Extreme - dangerous
            } else if (temperature > 30 || temperature < 15) {
                penalty += 20; // Warning level
            } else if (temperature > TEMP_ACCEPTABLE_MAX || temperature < TEMP_ACCEPTABLE_MIN) {
                penalty += 10;
            }
        }

        // CO2 safety (high CO2 is a health hazard)
        if (co2 != null) {
            if (co2 > CO2_DANGER) {
                penalty += 50; // Dangerous levels
            } else if (co2 > CO2_WARNING) {
                penalty += 25; // Warning
            } else if (co2 > CO2_ACCEPTABLE) {
                penalty += 10;
            }
        }

        // TVOC safety
        if (tvoc != null) {
            if (tvoc > TVOC_DANGER) {
                penalty += 40; // Dangerous
            } else if (tvoc > TVOC_WARNING) {
                penalty += 20; // Warning
            } else if (tvoc > TVOC_ACCEPTABLE) {
                penalty += 5;
            }
        }

        score = Math.max(0, Math.min(100, score - penalty));
        return Math.round(score * 10) / 10.0;
    }

    @Override
    public String getComfortLabel(double comfortIndex) {
        if (comfortIndex >= 90) return "Excellent";
        if (comfortIndex >= 75) return "Good";
        if (comfortIndex >= 55) return "Average";
        if (comfortIndex >= 35) return "Poor";
        return "Critical";
    }

    @Override
    public String getSafetyLabel(double safetyIndex) {
        if (safetyIndex >= 70) return "Safe";
        if (safetyIndex >= 40) return "Warning";
        return "Danger";
    }

    @Override
    public Map<Long, Double> getAverageComfortIndices(List<Long> roomIds, int hours) {
        Map<Long, Double> averages = new HashMap<>();
        if (roomIds == null || roomIds.isEmpty()) {
            return averages;
        }

        LocalDateTime since = LocalDateTime.now().minusHours(hours);
        for (Long roomId : roomIds) {
            Double avg = indexEntryRepository.getAverageComfortIndex(roomId, since);
            if (avg != null) {
                averages.put(roomId, Math.round(avg * 10) / 10.0);
            }
        }
        return averages;
    }

    @Override
    public Map<Long, Double> getAverageSafetyIndices(List<Long> roomIds, int hours) {
        Map<Long, Double> averages = new HashMap<>();
        if (roomIds == null || roomIds.isEmpty()) {
            return averages;
        }

        LocalDateTime since = LocalDateTime.now().minusHours(hours);
        for (Long roomId : roomIds) {
            Double avg = indexEntryRepository.getAverageSafetyIndex(roomId, since);
            if (avg != null) {
                averages.put(roomId, Math.round(avg * 10) / 10.0);
            }
        }
        return averages;
    }

    @Override
    public Map<String, Long> getComfortDistribution(List<Long> roomIds, int hours) {
        Map<String, Long> distribution = new LinkedHashMap<>();
        distribution.put("Excellent", 0L);
        distribution.put("Good", 0L);
        distribution.put("Average", 0L);
        distribution.put("Poor", 0L);
        distribution.put("Critical", 0L);

        if (roomIds == null || roomIds.isEmpty()) {
            return distribution;
        }

        LocalDateTime since = LocalDateTime.now().minusHours(hours);
        List<Object[]> results = indexEntryRepository.countByComfortLabelForRooms(roomIds, since);

        for (Object[] row : results) {
            String label = (String) row[0];
            Long count = (Long) row[1];
            if (label != null && distribution.containsKey(label)) {
                distribution.put(label, count);
            }
        }

        return distribution;
    }

    @Override
    public Map<String, Long> getSafetyDistribution(List<Long> roomIds, int hours) {
        Map<String, Long> distribution = new LinkedHashMap<>();
        distribution.put("Safe", 0L);
        distribution.put("Warning", 0L);
        distribution.put("Danger", 0L);

        if (roomIds == null || roomIds.isEmpty()) {
            return distribution;
        }

        LocalDateTime since = LocalDateTime.now().minusHours(hours);
        List<Object[]> results = indexEntryRepository.countBySafetyLabelForRooms(roomIds, since);

        for (Object[] row : results) {
            String label = (String) row[0];
            Long count = (Long) row[1];
            if (label != null && distribution.containsKey(label)) {
                distribution.put(label, count);
            }
        }

        return distribution;
    }
}

