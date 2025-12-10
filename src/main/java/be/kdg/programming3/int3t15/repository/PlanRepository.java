package be.kdg.programming3.int3t15.repository;

import be.kdg.programming3.int3t15.domain.Plan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlanRepository extends JpaRepository<Plan, Long> {

    /**
     * Find all active plans sorted by price (ascending)
     */
    List<Plan> findByActiveTrueOrderByPriceAsc();

    /**
     * @deprecated Use findByActiveTrueOrderByPriceAsc() instead
     */
    @Deprecated
    List<Plan> findByActiveTrue();

    List<Plan> findAllByOrderByPriceAsc();
    Optional<Plan> findByName(String name);

    /**
     * Find plan by ID with bulletpoints eagerly loaded
     * This ensures bulletpoints are properly loaded within the transaction
     */
    @Query("SELECT p FROM Plan p LEFT JOIN FETCH p.bulletPoints WHERE p.id = :id")
    Optional<Plan> findByIdWithBulletPoints(@Param("id") Long id);

    /**
     * Find all plans with bulletpoints eagerly loaded, sorted by price (ascending)
     */
    @Query("SELECT DISTINCT p FROM Plan p LEFT JOIN FETCH p.bulletPoints ORDER BY p.price ASC")
    List<Plan> findAllWithBulletPoints();
}

