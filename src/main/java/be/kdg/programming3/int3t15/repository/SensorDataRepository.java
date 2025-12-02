package be.kdg.programming3.int3t15.repository;

import be.kdg.programming3.int3t15.domain.SensorData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SensorDataRepository extends JpaRepository<SensorData, Long> {

    /**
     * Find latest sensor reading
     */
    SensorData findTopByOrderByTimestampDesc();

    /**
     * Find all sensor readings by device
     */
    List<SensorData> findByDeviceId(Long deviceId);

    /**
     * Find latest sensor reading by device
     */
    SensorData findTopByDeviceIdOrderByTimestampDesc(Long deviceId);
}
