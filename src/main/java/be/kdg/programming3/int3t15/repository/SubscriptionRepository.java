package be.kdg.programming3.int3t15.repository;

import be.kdg.programming3.int3t15.domain.Subscription;
import be.kdg.programming3.int3t15.domain.Enums.SubscriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    // Find first (most recent) subscription for user
    Optional<Subscription> findFirstByUserIdOrderByEndDateDesc(Long userId);

    // Find all subscriptions for a user ordered by end date (most recent first)
    List<Subscription> findByUserIdOrderByEndDateDesc(Long userId);

    // Find active subscription (not expired, started, AND status is ACTIVE)
    @Query("SELECT s FROM Subscription s WHERE s.user.id = :userId AND s.startDate <= :today AND s.endDate >= :today AND s.status = 'ACTIVE' ORDER BY s.endDate DESC")
    List<Subscription> findActiveSubscriptions(Long userId, LocalDate today);

    // Find expired subscriptions for cleanup
    @Query("SELECT s FROM Subscription s WHERE s.user.id = :userId AND s.endDate < :today")
    List<Subscription> findExpiredSubscriptions(Long userId, LocalDate today);

    // ============ Analytics Queries ============

    // Count all active subscriptions (status = ACTIVE and not expired)
    @Query("SELECT COUNT(s) FROM Subscription s WHERE s.status = 'ACTIVE' AND s.endDate >= CURRENT_DATE")
    long countActiveSubscriptions();
}


