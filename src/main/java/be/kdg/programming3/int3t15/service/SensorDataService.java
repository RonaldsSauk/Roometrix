package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.SensorData;

import java.util.List;

public interface SensorDataService {
    SensorData addSensorData(SensorData sensorData);

    List<SensorData> findAllSensorData();

    SensorData findSensorDataById(SensorData data);
}
