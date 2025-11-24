package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.SensorData;
import be.kdg.programming3.int3t15.repository.SensorDataRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SensorDataServiceImpl implements SensorDataService {

    SensorDataRepository sensorDataRepository;

    public SensorDataServiceImpl(SensorDataRepository sensorDataRepository) {
        this.sensorDataRepository = sensorDataRepository;
    }




    @Override
    public SensorData addSensorData(SensorData sensorData) {
        return null;
    }

    @Override
    public List<SensorData> findAllSensorData() {
        return sensorDataRepository.findAll();
    }

    @Override
    public SensorData findSensorDataById(SensorData data) {
        return null;
    }
}
