package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.Plan;
import be.kdg.programming3.int3t15.domain.Subscription;
import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.domain.Enums.SubscriptionStatus;
import be.kdg.programming3.int3t15.exception.DeviceLimitExceededException;
import be.kdg.programming3.int3t15.repository.DeviceRepository;
import be.kdg.programming3.int3t15.repository.PlanRepository;
import be.kdg.programming3.int3t15.repository.SubscriptionRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service for managing user subscriptions
 */
@Service
@Slf4j
public class SubscriptionServiceImpl implements SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final PlanRepository planRepository;
    private final DeviceRepository deviceRepository;

    public SubscriptionServiceImpl(SubscriptionRepository subscriptionRepository,
                                   PlanRepository planRepository,
                                   DeviceRepository deviceRepository) {
        this.subscriptionRepository = subscriptionRepository;
        this.planRepository = planRepository;
        this.deviceRepository = deviceRepository;
    }

    /**
     * Count user's registered devices (excluding deleted ones)
     */
    private int countUserDevices(Long userId) {
        return deviceRepository.countRegisteredDevicesByUserId(userId);
    }

    /**
     * Get user's current active subscription (processes pending downgrades)
     */
    public Optional<Subscription> getUserSubscription(User user) {
        // Process any pending downgrades first
        processPendingDowngradesInternal(user);

        // Get all active subscriptions ordered by end date
        List<Subscription> activeSubscriptions = subscriptionRepository.findActiveSubscriptions(user.getId(), LocalDate.now());

        // Return the first (current) active subscription
        if (!activeSubscriptions.isEmpty()) {
            return Optional.of(activeSubscriptions.getFirst());
        }

        // Fallback to any subscription (get most recent)
        return subscriptionRepository.findFirstByUserIdOrderByEndDateDesc(user.getId());
    }

    /**
     * Internal method to process pending downgrades without recursion
     */
    private void processPendingDowngradesInternal(User user) {
        LocalDate today = LocalDate.now();

        // Find and delete expired subscriptions
        List<Subscription> expiredSubscriptions = subscriptionRepository.findExpiredSubscriptions(user.getId(), today);
        for (Subscription expired : expiredSubscriptions) {
            log.info("Removing expired subscription {} for user {}", expired.getId(), user.getEmail());
            subscriptionRepository.delete(expired);
        }

        // Activate any pending subscriptions that should now be active
        List<Subscription> allSubscriptions = subscriptionRepository.findByUserIdOrderByEndDateDesc(user.getId());
        for (Subscription sub : allSubscriptions) {
            if (sub.getStatus() == SubscriptionStatus.PENDING &&
                (sub.getStartDate().isBefore(today) || sub.getStartDate().isEqual(today))) {
                sub.setStatus(SubscriptionStatus.ACTIVE);
                sub.setUpdatedAt(LocalDateTime.now());
                subscriptionRepository.save(sub);
                log.info("Activated pending subscription {} for user {}", sub.getId(), user.getEmail());
            }
        }
    }

    /**
     * Get all available plans for upgrade/downgrade sorted by price (ascending)
     */
    public List<Plan> getAvailablePlans() {
        return planRepository.findByActiveTrueOrderByPriceAsc();
    }

    /**
     * Check if changing to a new plan is an upgrade
     */
    public boolean isUpgrade(Plan currentPlan, Plan newPlan) {
        if (currentPlan == null) return true;
        return newPlan.getPrice().compareTo(currentPlan.getPrice()) > 0;
    }

    /**
     * Calculate prorated amount for upgrade
     * Returns the difference to pay now
     */
    public BigDecimal calculateProratedAmount(Subscription subscription, Plan newPlan) {
        if (subscription == null || subscription.getPlan() == null) {
            return newPlan.getPrice();
        }

        Plan currentPlan = subscription.getPlan();
        LocalDate endDate = subscription.getEndDate();
        LocalDate today = LocalDate.now();

        if (endDate == null || !endDate.isAfter(today)) {
            return newPlan.getPrice();
        }

        // Calculate remaining days
        long totalDays = 30; // Assuming monthly billing
        long remainingDays = java.time.temporal.ChronoUnit.DAYS.between(today, endDate);

        if (remainingDays <= 0) {
            return newPlan.getPrice();
        }

        // Prorated difference
        BigDecimal dailyCurrentRate = currentPlan.getPrice().divide(BigDecimal.valueOf(totalDays), 2, java.math.RoundingMode.HALF_UP);
        BigDecimal dailyNewRate = newPlan.getPrice().divide(BigDecimal.valueOf(totalDays), 2, java.math.RoundingMode.HALF_UP);
        BigDecimal dailyDifference = dailyNewRate.subtract(dailyCurrentRate);

        return dailyDifference.multiply(BigDecimal.valueOf(remainingDays)).max(BigDecimal.ZERO);
    }

    /**
     * Upgrade subscription to a new plan (immediate)
     */
    @Transactional
    public Subscription upgradePlan(User user, Long newPlanId) {
        Plan newPlan = planRepository.findById(newPlanId)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found"));

        String planCode = newPlan.getName().toUpperCase().replace(" ", "_");
        Optional<Subscription> existingOpt = subscriptionRepository.findFirstByUserIdOrderByEndDateDesc(user.getId());

        Subscription subscription;
        if (existingOpt.isPresent()) {
            subscription = existingOpt.get();

            // Validate it's actually an upgrade
            if (!isUpgrade(subscription.getPlan(), newPlan)) {
                throw new IllegalArgumentException("This is not an upgrade. Use downgrade instead.");
            }

            subscription.setPlan(newPlan);
            subscription.setPlanCode(planCode);
            subscription.setStatus(SubscriptionStatus.ACTIVE);
            // Keep current end date or extend if expired
            if (subscription.getEndDate() == null || subscription.getEndDate().isBefore(LocalDate.now())) {
                subscription.setEndDate(LocalDate.now().plusMonths(newPlan.getDurationMonths()));
            }
        } else {
            // Create new subscription
            subscription = new Subscription();
            subscription.setUser(user);
            subscription.setPlan(newPlan);
            subscription.setPlanCode(planCode);
            subscription.setStatus(SubscriptionStatus.ACTIVE);
            subscription.setStartDate(LocalDate.now());
            subscription.setEndDate(LocalDate.now().plusMonths(newPlan.getDurationMonths()));
            subscription.setBillingCycle("MONTHLY");
            subscription.setCreatedAt(LocalDateTime.now());
        }

        subscription.setUpdatedAt(LocalDateTime.now());
        Subscription saved = subscriptionRepository.save(subscription);

        log.info("User {} upgraded to plan: {}", user.getEmail(), newPlan.getName());
        return saved;
    }

    /**
     * Schedule downgrade to a new plan (effective at end of current period)
     * Creates a new subscription record that starts when current one ends
     * Throws exception if user has more devices than new plan allows
     */
    @Transactional
    public Subscription scheduledDowngrade(User user, Long newPlanId) {
        Plan newPlan = planRepository.findById(newPlanId)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found"));

        // Get current active subscription
        List<Subscription> activeSubscriptions = subscriptionRepository.findActiveSubscriptions(user.getId(), LocalDate.now());
        if (activeSubscriptions.isEmpty()) {
            throw new IllegalArgumentException("No active subscription found");
        }

        Subscription currentSubscription = activeSubscriptions.getFirst();
        Plan currentPlan = currentSubscription.getPlan();

        // Validate it's actually a downgrade
        if (isUpgrade(currentPlan, newPlan)) {
            throw new IllegalArgumentException("This is not a downgrade. Use upgrade instead.");
        }

        // Check device limit for new plan
        int newPlanMaxDevices = newPlan.getMaxDevices() != null ? newPlan.getMaxDevices() : 2;
        int currentDeviceCount = countUserDevices(user.getId());

        if (currentDeviceCount > newPlanMaxDevices) {
            throw new DeviceLimitExceededException(
                "Cannot downgrade: You have " + currentDeviceCount + " devices, but " +
                newPlan.getName() + " plan only allows " + newPlanMaxDevices + " devices. " +
                "Please remove " + (currentDeviceCount - newPlanMaxDevices) + " device(s) first.",
                currentDeviceCount,
                newPlanMaxDevices
            );
        }

        // Check if there's already a pending downgrade
        if (activeSubscriptions.size() > 1) {
            // Remove any pending future subscriptions
            for (int i = 1; i < activeSubscriptions.size(); i++) {
                subscriptionRepository.delete(activeSubscriptions.get(i));
            }
        }

        String planCode = newPlan.getName().toUpperCase().replace(" ", "_");

        // Create new subscription that starts when current one ends
        Subscription pendingSubscription = new Subscription();
        pendingSubscription.setUser(user);
        pendingSubscription.setPlan(newPlan);
        pendingSubscription.setPlanCode(planCode);
        pendingSubscription.setStatus(SubscriptionStatus.PENDING);
        pendingSubscription.setStartDate(currentSubscription.getEndDate()); // Starts when current ends
        pendingSubscription.setEndDate(currentSubscription.getEndDate().plusMonths(
                newPlan.getDurationMonths() != null ? newPlan.getDurationMonths() : 1));
        pendingSubscription.setBillingCycle(currentSubscription.getBillingCycle());
        pendingSubscription.setCreatedAt(LocalDateTime.now());
        pendingSubscription.setUpdatedAt(LocalDateTime.now());

        Subscription saved = subscriptionRepository.save(pendingSubscription);

        log.info("User {} scheduled downgrade to plan: {} (starts on {})",
                user.getEmail(), newPlan.getName(), currentSubscription.getEndDate());
        return saved;
    }

    /**
     * Process pending downgrades - activate pending subscriptions and remove expired ones
     * Should be called periodically (e.g., daily) or on user login
     */
    @Transactional
    public void processPendingDowngrades(User user) {
        LocalDate today = LocalDate.now();

        // Find and delete expired subscriptions
        List<Subscription> expiredSubscriptions = subscriptionRepository.findExpiredSubscriptions(user.getId(), today);
        for (Subscription expired : expiredSubscriptions) {
            log.info("Removing expired subscription {} for user {}", expired.getId(), user.getEmail());
            subscriptionRepository.delete(expired);
        }

        // Activate any pending subscriptions that should now be active
        List<Subscription> allSubscriptions = subscriptionRepository.findByUserIdOrderByEndDateDesc(user.getId());
        for (Subscription sub : allSubscriptions) {
            if (sub.getStatus() == SubscriptionStatus.PENDING &&
                (sub.getStartDate().isBefore(today) || sub.getStartDate().isEqual(today))) {
                sub.setStatus(SubscriptionStatus.ACTIVE);
                sub.setUpdatedAt(LocalDateTime.now());
                subscriptionRepository.save(sub);
                log.info("Activated pending subscription {} for user {}", sub.getId(), user.getEmail());
            }
        }
    }

    /**
     * Get current active subscription (considering pending downgrades)
     */
    public Optional<Subscription> getCurrentActiveSubscription(User user) {
        processPendingDowngradesInternal(user);
        List<Subscription> active = subscriptionRepository.findActiveSubscriptions(user.getId(), LocalDate.now());
        return active.isEmpty() ? Optional.empty() : Optional.of(active.getFirst());
    }

    /**
     * Get pending downgrade subscription if exists
     */
    public Optional<Subscription> getPendingDowngrade(User user) {
        List<Subscription> allSubs = subscriptionRepository.findByUserIdOrderByEndDateDesc(user.getId());
        return allSubs.stream()
                .filter(s -> s.getStatus() == SubscriptionStatus.PENDING)
                .findFirst();
    }

    /**
     * Cancel pending downgrade - delete the pending subscription
     */
    @Transactional
    public void cancelPendingDowngrade(User user) {
        Optional<Subscription> pendingOpt = getPendingDowngrade(user);
        if (pendingOpt.isEmpty()) {
            throw new IllegalArgumentException("No pending downgrade found");
        }

        Subscription pending = pendingOpt.get();
        subscriptionRepository.delete(pending);
        log.info("User {} cancelled pending downgrade to plan: {}", user.getEmail(), pending.getPlan().getName());
    }

    /**
     * Change plan (handles both upgrade and downgrade)
     */
    @Transactional
    public Subscription changePlan(User user, Long newPlanId) {
        Plan newPlan = planRepository.findById(newPlanId)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found"));

        Optional<Subscription> existingOpt = getCurrentActiveSubscription(user);

        if (existingOpt.isEmpty()) {
            // No existing subscription - create new one
            return upgradePlan(user, newPlanId);
        }

        Subscription subscription = existingOpt.get();
        Plan currentPlan = subscription.getPlan();

        if (currentPlan != null && currentPlan.getId().equals(newPlanId)) {
            throw new IllegalArgumentException("Already subscribed to this plan");
        }

        if (isUpgrade(currentPlan, newPlan)) {
            return upgradePlan(user, newPlanId);
        } else {
            return scheduledDowngrade(user, newPlanId);
        }
    }

    /**
     * Cancel subscription (access until end of period)
     */
    @Transactional
    public Subscription cancelSubscription(User user) {
        Subscription subscription = subscriptionRepository.findFirstByUserIdOrderByEndDateDesc(user.getId())
                .orElseThrow(() -> new IllegalArgumentException("No active subscription found"));

        subscription.setStatus(SubscriptionStatus.CANCELLED);
        subscription.setUpdatedAt(LocalDateTime.now());

        Subscription saved = subscriptionRepository.save(subscription);

        log.info("User {} cancelled subscription (access until: {})", user.getEmail(), subscription.getEndDate());
        return saved;
    }

    /**
     * Reactivate a cancelled subscription
     */
    @Transactional
    public void reactivateSubscription(User user) {
        Subscription subscription = subscriptionRepository.findFirstByUserIdOrderByEndDateDesc(user.getId())
                .orElseThrow(() -> new IllegalArgumentException("No subscription found"));

        if (subscription.getStatus() != SubscriptionStatus.CANCELLED) {
            throw new IllegalArgumentException("Subscription is not cancelled");
        }

        subscription.setStatus(SubscriptionStatus.ACTIVE);
        // If expired, extend from today
        if (subscription.getEndDate() == null || subscription.getEndDate().isBefore(LocalDate.now())) {
            subscription.setStartDate(LocalDate.now());
            subscription.setEndDate(LocalDate.now().plusMonths(subscription.getPlan().getDurationMonths()));
        }
        subscription.setUpdatedAt(LocalDateTime.now());

        Subscription saved = subscriptionRepository.save(subscription);

        log.info("User {} reactivated subscription", user.getEmail());
    }

    /**
     * Check if user has an active subscription
     */
    public boolean hasActiveSubscription(User user) {
        List<Subscription> activeSubscriptions = subscriptionRepository.findActiveSubscriptions(user.getId(), LocalDate.now());
        if (activeSubscriptions.isEmpty()) return false;

        Subscription sub = activeSubscriptions.getFirst();
        return sub.getStatus() == SubscriptionStatus.ACTIVE &&
               (sub.getEndDate() == null || sub.getEndDate().isAfter(LocalDate.now()));
    }

    /**
     * Check if subscription is expiring within given days
     */
    public boolean isExpiringWithinDays(Subscription subscription, int days) {
        if (subscription == null || subscription.getEndDate() == null) return false;
        if (subscription.getStatus() != SubscriptionStatus.ACTIVE) return false;

        LocalDate expiryDate = subscription.getEndDate();
        LocalDate warningDate = expiryDate.minusDays(days);
        LocalDate today = LocalDate.now();

        return !today.isBefore(warningDate) && !today.isAfter(expiryDate);
    }

    /**
     * Check if subscription has expired
     */
    public boolean isExpired(Subscription subscription) {
        if (subscription == null || subscription.getEndDate() == null) return false;
        return LocalDate.now().isAfter(subscription.getEndDate());
    }

    /**
     * Get days until subscription expires
     */
    public long getDaysUntilExpiry(Subscription subscription) {
        if (subscription == null || subscription.getEndDate() == null) return -1;
        return java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), subscription.getEndDate());
    }

    /**
     * Renew subscription - extend end date by plan duration
     */
    @Override
    @Transactional
    public Subscription renewSubscription(User user) {
        Subscription subscription = subscriptionRepository.findFirstByUserIdOrderByEndDateDesc(user.getId())
                .orElseThrow(() -> new IllegalArgumentException("No subscription found"));

        Plan plan = subscription.getPlan();
        int durationMonths = plan.getDurationMonths() != null ? plan.getDurationMonths() : 1;

        // Extend from current end date or from today if expired
        LocalDate newStartDate;
        LocalDate newEndDate;

        if (subscription.getEndDate() != null && subscription.getEndDate().isAfter(LocalDate.now())) {
            // Not expired yet - extend from current end date
            newStartDate = subscription.getEndDate();
            newEndDate = subscription.getEndDate().plusMonths(durationMonths);
        } else {
            // Expired - start fresh from today
            newStartDate = LocalDate.now();
            newEndDate = LocalDate.now().plusMonths(durationMonths);
        }

        subscription.setStartDate(newStartDate);
        subscription.setEndDate(newEndDate);
        subscription.setStatus(SubscriptionStatus.ACTIVE);
        subscription.setUpdatedAt(LocalDateTime.now());

        Subscription saved = subscriptionRepository.save(subscription);
        log.info("User {} renewed subscription until {}", user.getEmail(), newEndDate);

        return saved;
    }

    /**
     * Check subscription status and return status info
     */
    public SubscriptionStatusInfo getSubscriptionStatusInfo(Subscription subscription) {
        if (subscription == null) {
            return new SubscriptionStatusInfo(false, false, false, 0, null, null);
        }

        boolean isActive = subscription.getStatus() == SubscriptionStatus.ACTIVE;
        boolean isExpiringSoon = isExpiringWithinDays(subscription, 7);
        boolean isExpired = isExpired(subscription);
        long daysUntilExpiry = getDaysUntilExpiry(subscription);

        // Check for pending downgrade
        Optional<Subscription> pendingDowngrade = getPendingDowngrade(subscription.getUser());

        return new SubscriptionStatusInfo(isActive, isExpiringSoon, isExpired, daysUntilExpiry,
                subscription.getEndDate(), pendingDowngrade.orElse(null));
    }

    /**
     * DTO for subscription status information
     */
    public record SubscriptionStatusInfo(
            boolean isActive,
            boolean isExpiringSoon,
            boolean isExpired,
            long daysUntilExpiry,
            LocalDate endDate,
            Subscription pendingDowngrade
    ) {}

    // Feature access methods implementation

    @Override
    public boolean hasAccessToOccupancy(User user) {
        return checkFeatureAccess(user, Plan::hasAccessOccupancy);
    }

    @Override
    public boolean hasAccessToAnalytics(User user) {
        return checkFeatureAccess(user, Plan::hasAccessAnalytics);
    }

    @Override
    public boolean hasAccessToForecast(User user) {
        return checkFeatureAccess(user, Plan::hasAccessForecast);
    }

    @Override
    public boolean hasAccessToTrends(User user) {
        return checkFeatureAccess(user, Plan::hasAccessTrends);
    }

    @Override
    public boolean hasAccessToCorrelation(User user) {
        return checkFeatureAccess(user, Plan::hasAccessCorrelation);
    }

    @Override
    public boolean hasAccessToDistribution(User user) {
        return checkFeatureAccess(user, Plan::hasAccessDistribution);
    }

    @Override
    public boolean hasAccessToAlerts(User user) {
        return checkFeatureAccess(user, Plan::hasAccessAlerts);
    }

    /**
     * Helper method to check feature access based on user's active subscription plan
     */
    private boolean checkFeatureAccess(User user, java.util.function.Function<Plan, Boolean> featureCheck) {
        if (user == null) {
            return false;
        }

        Optional<Subscription> subscription = getUserSubscription(user);
        if (subscription.isEmpty() || subscription.get().getStatus() != SubscriptionStatus.ACTIVE) {
            return false;
        }

        Plan plan = subscription.get().getPlan();
        if (plan == null) {
            return false;
        }

        return featureCheck.apply(plan);
    }
}

