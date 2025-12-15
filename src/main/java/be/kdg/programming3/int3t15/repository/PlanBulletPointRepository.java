package be.kdg.programming3.int3t15.repository;

import be.kdg.programming3.int3t15.domain.PlanBulletPoint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PlanBulletPointRepository extends JpaRepository<PlanBulletPoint, Long> {
    // Uses only JpaRepository methods: save(), deleteById(), findById()
}

