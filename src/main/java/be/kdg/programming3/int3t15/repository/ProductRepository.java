package be.kdg.programming3.int3t15.repository;

import be.kdg.programming3.int3t15.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * Find all active products sorted by base price (ascending)
     */
    List<Product> findByActiveTrueOrderByBasePriceAsc();

    /**
     * @deprecated Use findByActiveTrueOrderByBasePriceAsc() instead
     */
    @Deprecated
    List<Product> findByActiveTrue();

    List<Product> findByActiveFalse();

    /**
     * Find product by ID with bulletpoints eagerly loaded
     * This ensures bulletpoints are properly loaded within the transaction
     */
    @Query("SELECT p FROM Product p LEFT JOIN FETCH p.bulletPoints WHERE p.id = :id")
    Optional<Product> findByIdWithBulletPoints(@Param("id") Long id);

    /**
     * Find all products with bulletpoints eagerly loaded, sorted by base price (ascending)
     */
    @Query("SELECT DISTINCT p FROM Product p LEFT JOIN FETCH p.bulletPoints ORDER BY p.basePrice ASC")
    List<Product> findAllWithBulletPoints();
}

