package be.kdg.programming3.int3t15.repository;

import be.kdg.programming3.int3t15.domain.BulletPoint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BulletPointRepository extends JpaRepository<BulletPoint, Long> {

    /**
     * Find all bullet points for a specific plan
     */
    List<BulletPoint> findByPlanIdOrderByDisplayOrderAsc(Long planId);

    /**
     * Find all bullet points for a specific product
     */
    List<BulletPoint> findByProductIdOrderByDisplayOrderAsc(Long productId);
}

