package be.kdg.programming3.int3t15.presentation;

import be.kdg.programming3.int3t15.domain.Subscription;
import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.repository.SubscriptionRepository;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.time.LocalDate;
import java.util.List;

/**
 * Global controller advice that adds common attributes to all dashboard models.
 * Automatically injects user subscription information for the header display.
 */
@ControllerAdvice
@Slf4j
public class GlobalModelAdvice {

    private final SubscriptionRepository subscriptionRepository;

    public GlobalModelAdvice(SubscriptionRepository subscriptionRepository) {
        this.subscriptionRepository = subscriptionRepository;
    }

    /**
     * Adds the user's current subscription plan name to the model.
     * This is used by the header fragment to display the current plan badge.
     * Shows the CURRENTLY ACTIVE plan, not a pending downgrade.
     *
     * @param session The HTTP session containing the logged-in user
     * @return The plan name (e.g., "Pro", "Business") or "Freemium" if no subscription
     */
    @ModelAttribute("currentPlanName")
    public String getCurrentPlanName(HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return null;
        }

        // Admin users don't need plan name - they have special badge
        if (user.getRole() != null && user.getRole().equalsIgnoreCase("ADMIN")) {
            return null;
        }

        try {
            // Get active subscriptions - those that are currently valid (not expired, status ACTIVE)
            List<Subscription> activeSubscriptions = subscriptionRepository.findActiveSubscriptions(user.getId(), LocalDate.now());

            if (!activeSubscriptions.isEmpty()) {
                // Return the plan of the first active subscription (sorted by end date desc)
                return activeSubscriptions.get(0).getPlan() != null
                    ? activeSubscriptions.get(0).getPlan().getName()
                    : "Freemium";
            }

            // No active subscription - check if there's any subscription at all (might be pending)
            return subscriptionRepository.findFirstByUserIdOrderByEndDateDesc(user.getId())
                    .filter(sub -> sub.getEndDate() != null && sub.getEndDate().isAfter(LocalDate.now().minusDays(1)))
                    .map(Subscription::getPlan)
                    .map(plan -> plan.getName())
                    .orElse("Freemium");
        } catch (Exception e) {
            log.warn("Could not fetch subscription for user {}: {}", user.getId(), e.getMessage());
            return "Freemium";
        }
    }
}

