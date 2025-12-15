package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.Plan;
import be.kdg.programming3.int3t15.domain.Subscription;
import be.kdg.programming3.int3t15.domain.User;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Service interface for managing user subscriptions
 */
public interface SubscriptionService {

    /**
     * Get user's current active subscription (processes pending downgrades)
     */
    Optional<Subscription> getUserSubscription(User user);

    /**
     * Get all available plans for upgrade/downgrade sorted by price (ascending)
     */
    List<Plan> getAvailablePlans();

    /**
     * Check if changing to a new plan is an upgrade
     */
    boolean isUpgrade(Plan currentPlan, Plan newPlan);

    /**
     * Calculate prorated amount for upgrade
     * Returns the difference to pay now
     */
    BigDecimal calculateProratedAmount(Subscription subscription, Plan newPlan);

    /**
     * Upgrade subscription to a new plan (immediate)
     */
    Subscription upgradePlan(User user, Long newPlanId);

    /**
     * Schedule downgrade to a new plan (effective at end of current period)
     * Creates a new subscription record that starts when current one ends
     * Throws exception if user has more devices than new plan allows
     */
    Subscription scheduledDowngrade(User user, Long newPlanId);

    /**
     * Process pending downgrades - activate pending subscriptions and remove expired ones
     * Should be called periodically (e.g., daily) or on user login
     */
    void processPendingDowngrades(User user);

    /**
     * Get current active subscription (considering pending downgrades)
     */
    Optional<Subscription> getCurrentActiveSubscription(User user);

    /**
     * Get pending downgrade subscription if exists
     */
    Optional<Subscription> getPendingDowngrade(User user);

    /**
     * Cancel pending downgrade - delete the pending subscription
     */
    void cancelPendingDowngrade(User user);

    /**
     * Change plan (handles both upgrade and downgrade)
     */
    Subscription changePlan(User user, Long newPlanId);

    /**
     * Cancel subscription (access until end of period)
     */
    Subscription cancelSubscription(User user);

    /**
     * Reactivate a cancelled subscription
     */
    void reactivateSubscription(User user);

    /**
     * Check if user has an active subscription
     */
    boolean hasActiveSubscription(User user);

    /**
     * Check if subscription is expiring within given days
     */
    boolean isExpiringWithinDays(Subscription subscription, int days);

    /**
     * Check if subscription has expired
     */
    boolean isExpired(Subscription subscription);

    /**
     * Get days until subscription expires
     */
    long getDaysUntilExpiry(Subscription subscription);

    /**
     * Renew subscription - extend end date by plan duration
     */
    Subscription renewSubscription(User user);

    // Feature access methods
    /**
     * Check if user has access to occupancy feature
     */
    boolean hasAccessToOccupancy(User user);

    /**
     * Check if user has access to analytics features
     */
    boolean hasAccessToAnalytics(User user);

    /**
     * Check if user has access to forecast features
     */
    boolean hasAccessToForecast(User user);

    /**
     * Check if user has access to trends
     */
    boolean hasAccessToTrends(User user);

    /**
     * Check if user has access to correlation analysis
     */
    boolean hasAccessToCorrelation(User user);

    /**
     * Check if user has access to distribution analysis
     */
    boolean hasAccessToDistribution(User user);

    /**
     * Check if user has access to alerts
     */
    boolean hasAccessToAlerts(User user);
}

