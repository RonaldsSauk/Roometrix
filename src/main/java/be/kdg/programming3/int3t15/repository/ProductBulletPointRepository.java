package be.kdg.programming3.int3t15.repository;

import be.kdg.programming3.int3t15.domain.ProductBulletPoint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * @deprecated Use {@link BulletPointRepository} instead. This repository is kept for backward compatibility
 * and will be removed in a future version.
 */
@Deprecated
@Repository
public interface ProductBulletPointRepository extends JpaRepository<ProductBulletPoint, Long> {
    // Uses only JpaRepository methods: save(), deleteById(), findById()
}

