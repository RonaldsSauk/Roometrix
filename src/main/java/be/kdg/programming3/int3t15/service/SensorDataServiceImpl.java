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
}
