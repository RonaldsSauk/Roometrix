package be.kdg.programming3.int3t15.repository;

import be.kdg.programming3.int3t15.domain.SensorData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SensorDataRepository extends JpaRepository<SensorData, Long> {
    SensorData findTopByOrderByTimestampDesc();
}
