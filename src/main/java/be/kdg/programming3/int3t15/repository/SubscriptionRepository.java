package be.kdg.programming3.int3t15.repository;

import be.kdg.programming3.int3t15.domain.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    Optional<Subscription> findByUserId(Long userId);
    boolean existsByUserId(Long userId);
}

