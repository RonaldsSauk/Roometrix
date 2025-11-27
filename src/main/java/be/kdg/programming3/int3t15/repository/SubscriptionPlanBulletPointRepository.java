package be.kdg.programming3.int3t15.repository;

import be.kdg.programming3.int3t15.domain.SubscriptionPlanBulletPoint;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubscriptionPlanBulletPointRepository extends JpaRepository<SubscriptionPlanBulletPoint, Long> {
    List<SubscriptionPlanBulletPoint> findBySubscriptionPlanIdOrderByDisplayOrder(Long planId);
    void deleteBySubscriptionPlanId(Long planId);
}

