package be.kdg.programming3.int3t15.repository;

import be.kdg.programming3.int3t15.domain.PlanBulletPoint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlanBulletPointRepository extends JpaRepository<PlanBulletPoint, Long> {
    List<PlanBulletPoint> findByPlanIdOrderByDisplayOrder(Long planId);
    void deleteByPlanId(Long planId);
}

