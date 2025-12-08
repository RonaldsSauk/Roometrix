package be.kdg.programming3.int3t15.repository;

import be.kdg.programming3.int3t15.domain.Plan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlanRepository extends JpaRepository<Plan, Long> {
    List<Plan> findByActiveTrue();
    List<Plan> findAllByOrderByPriceAsc();
    Optional<Plan> findByName(String name);
}

