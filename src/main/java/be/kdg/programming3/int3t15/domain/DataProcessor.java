package be.kdg.programming3.int3t15.domain;

public class DataProcessor implements DataValidator {

    @Override
    public SensorData validateData(SensorData data) {
        if (data == null) {
            throw new IllegalArgumentException("SensorData cannot be null");
        }
        if (data.getSensor().getType() == null) {
            throw new IllegalArgumentException("SensorType cannot be null");
        }
        // Additional validation logic can be added here
        return data;
    }
}
