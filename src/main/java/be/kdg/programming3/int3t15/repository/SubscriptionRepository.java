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

    // Find all subscriptions for user
    List<Subscription> findAllByUserId(Long userId);

    boolean existsByUserId(Long userId);

    // Find all subscriptions for a user ordered by end date (most recent first)
    List<Subscription> findByUserIdOrderByEndDateDesc(Long userId);

    // Find active subscription (not expired, started, AND status is ACTIVE)
    @Query("SELECT s FROM Subscription s WHERE s.user.id = :userId AND s.startDate <= :today AND s.endDate >= :today AND s.status = 'ACTIVE' ORDER BY s.endDate DESC")
    List<Subscription> findActiveSubscriptions(Long userId, LocalDate today);

    // Find expired subscriptions for cleanup
    @Query("SELECT s FROM Subscription s WHERE s.user.id = :userId AND s.endDate < :today")
    List<Subscription> findExpiredSubscriptions(Long userId, LocalDate today);

    // Delete expired subscriptions
    void deleteByUserIdAndEndDateBefore(Long userId, LocalDate date);

    // ============ Analytics Queries ============

    // Count subscriptions by status
    long countByStatus(SubscriptionStatus status);

    // Count all active subscriptions (status = ACTIVE and not expired)
    @Query("SELECT COUNT(s) FROM Subscription s WHERE s.status = 'ACTIVE' AND s.endDate >= CURRENT_DATE")
    long countActiveSubscriptions();

    // Count subscriptions by plan code
    @Query("SELECT s.planCode, COUNT(s) FROM Subscription s WHERE s.status = 'ACTIVE' GROUP BY s.planCode")
    List<Object[]> countActiveSubscriptionsByPlan();

    // Get subscriptions created in date range
    @Query("SELECT s FROM Subscription s WHERE s.createdAt >= :startDate AND s.createdAt < :endDate")
    List<Subscription> findSubscriptionsCreatedBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    // Count subscriptions created per month (for charts) - PostgreSQL compatible
    @Query(value = "SELECT EXTRACT(MONTH FROM created_at) as month, COUNT(*) FROM rm.subscriptions " +
           "WHERE created_at >= :startDate GROUP BY EXTRACT(MONTH FROM created_at) ORDER BY month", nativeQuery = true)
    List<Object[]> countSubscriptionsPerMonth(@Param("startDate") LocalDateTime startDate);
}


