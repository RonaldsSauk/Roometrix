package be.kdg.programming3.int3t15.repository;

import be.kdg.programming3.int3t15.domain.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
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

    // Find active subscription (not expired AND status is ACTIVE)
    @Query("SELECT s FROM Subscription s WHERE s.user.id = :userId AND s.endDate >= :today AND s.status = 'ACTIVE' ORDER BY s.endDate DESC")
    List<Subscription> findActiveSubscriptions(Long userId, LocalDate today);

    // Find expired subscriptions for cleanup
    @Query("SELECT s FROM Subscription s WHERE s.user.id = :userId AND s.endDate < :today")
    List<Subscription> findExpiredSubscriptions(Long userId, LocalDate today);

    // Delete expired subscriptions
    void deleteByUserIdAndEndDateBefore(Long userId, LocalDate date);
}


