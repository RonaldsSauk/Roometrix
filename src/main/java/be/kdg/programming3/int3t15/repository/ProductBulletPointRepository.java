package be.kdg.programming3.int3t15.repository;

import be.kdg.programming3.int3t15.domain.ProductBulletPoint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductBulletPointRepository extends JpaRepository<ProductBulletPoint, Long> {
    // Uses only JpaRepository methods: save(), deleteById(), findById()
}

