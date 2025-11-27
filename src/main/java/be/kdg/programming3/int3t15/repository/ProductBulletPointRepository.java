package be.kdg.programming3.int3t15.repository;

import be.kdg.programming3.int3t15.domain.ProductBulletPoint;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductBulletPointRepository extends JpaRepository<ProductBulletPoint, Long> {
    List<ProductBulletPoint> findByProductIdOrderByDisplayOrder(Long productId);
    void deleteByProductId(Long productId);
}

