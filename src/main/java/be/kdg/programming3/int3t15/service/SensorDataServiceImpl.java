package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.SensorData;
import be.kdg.programming3.int3t15.repository.SensorDataRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SensorDataServiceImpl implements SensorDataService {

    private final SensorDataRepository sensorDataRepository;

    public SensorDataServiceImpl(SensorDataRepository sensorDataRepository) {
        this.sensorDataRepository = sensorDataRepository;
    }

    @Override
    public List<SensorData> findAllSensorData() {
        return sensorDataRepository.findAll();
    }

    @Override
    public SensorData getLatestSensorData() {
        return sensorDataRepository.findTopByOrderByTimestampDesc();
    }

    @Override
    public List<SensorData> findByDeviceIdWithTimeRange(Long deviceId, String period) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startTime;

        switch (period.toLowerCase()) {
            case "24h":
                startTime = now.minusHours(24);
                break;
            case "7d":
                startTime = now.minusDays(7);
                break;
            case "30d":
                startTime = now.minusDays(30);
                break;
            default:
                startTime = now.minusDays(7); // Default to 7 days
        }

        return sensorDataRepository.findByDeviceIdAndTimestampAfterNative(deviceId, startTime);
    }

    @Override
    public List<SensorData> findByDeviceId(Long deviceId) {
        return sensorDataRepository.findByDeviceIdNative(deviceId);
    }

    @Override
    public SensorData findLatestByDeviceId(Long deviceId) {
        return sensorDataRepository.findTopByDeviceIdOrderByTimestampDescNative(deviceId);
    }

    @Override
    public List<SensorData> findLatestReadingsForAllDevices() {
        return sensorDataRepository.findLatestReadingsForAllDevices();
    }

    @Override
    public List<Long> getAllDeviceIds() {
        return sensorDataRepository.findAllDistinctDeviceIds();
    }

    @Override
    public SensorData getLatestSensorDataForDevices(List<Long> deviceIds) {
        if (deviceIds == null || deviceIds.isEmpty()) {
            return null;
        }
        return sensorDataRepository.findLatestByDeviceIds(deviceIds);
    }

    @Override
    public List<SensorData> findLatestReadingsForDevices(List<Long> deviceIds) {
        if (deviceIds == null || deviceIds.isEmpty()) {
            return List.of();
        }
        return sensorDataRepository.findLatestReadingsForDevices(deviceIds);
    }

    @Override
    public List<SensorData> findByDeviceIdsWithTimeRange(List<Long> deviceIds, String period) {
        if (deviceIds == null || deviceIds.isEmpty()) {
            return List.of();
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startTime;

        switch (period.toLowerCase()) {
            case "24h":
                startTime = now.minusHours(24);
                break;
            case "7d":
                startTime = now.minusDays(7);
                break;
            case "30d":
                startTime = now.minusDays(30);
                break;
            default:
                startTime = now.minusDays(7);
        }

        return sensorDataRepository.findByDeviceIdsAndTimestampAfter(deviceIds, startTime);
    }

    @Override
    public SensorData getAveragedLatestSensorData(List<Long> deviceIds) {
        if (deviceIds == null || deviceIds.isEmpty()) {
            return null;
        }

        // Get latest readings for each device
        List<SensorData> latestReadings = sensorDataRepository.findLatestReadingsForDevices(deviceIds);
        
        if (latestReadings.isEmpty()) {
            return null;
        }

        // If only one device, return its data directly
        if (latestReadings.size() == 1) {
            return latestReadings.get(0);
        }

        // Calculate averages for multiple devices
        SensorData averaged = new SensorData();
        
        // Temperature
        List<Double> temps = latestReadings.stream()
                .map(SensorData::getTemperatureLast)
                .filter(java.util.Objects::nonNull)
                .toList();
        if (!temps.isEmpty()) {
            averaged.setTemperatureLast(temps.stream().mapToDouble(Double::doubleValue).average().orElse(0));
        }

        // Humidity
        List<Double> humidities = latestReadings.stream()
                .map(SensorData::getHumidityLast)
                .filter(java.util.Objects::nonNull)
                .toList();
        if (!humidities.isEmpty()) {
            averaged.setHumidityLast(humidities.stream().mapToDouble(Double::doubleValue).average().orElse(0));
        }

        // CO2
        List<Double> co2s = latestReadings.stream()
                .map(SensorData::getCo2Last)
                .filter(java.util.Objects::nonNull)
                .toList();
        if (!co2s.isEmpty()) {
            averaged.setCo2Last(co2s.stream().mapToDouble(Double::doubleValue).average().orElse(0));
        }

        // Noise
        List<Double> noises = latestReadings.stream()
                .map(SensorData::getNoiseLast)
                .filter(java.util.Objects::nonNull)
                .toList();
        if (!noises.isEmpty()) {
            averaged.setNoiseLast(noises.stream().mapToDouble(Double::doubleValue).average().orElse(0));
        }

        // Occupancy - sum for room occupancy
        List<Integer> occupancies = latestReadings.stream()
                .map(SensorData::getOccupancyLast)
                .filter(java.util.Objects::nonNull)
                .toList();
        if (!occupancies.isEmpty()) {
            averaged.setOccupancyLast(occupancies.stream().mapToInt(Integer::intValue).sum());
        }

        // Use the most recent timestamp
        averaged.setTimestamp(latestReadings.stream()
                .map(SensorData::getTimestamp)
                .filter(java.util.Objects::nonNull)
                .max(LocalDateTime::compareTo)
                .orElse(LocalDateTime.now()));

        return averaged;
    }
}
