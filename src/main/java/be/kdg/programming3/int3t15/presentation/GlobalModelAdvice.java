package be.kdg.programming3.int3t15.presentation;

import be.kdg.programming3.int3t15.domain.Subscription;
import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.repository.SubscriptionRepository;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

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
            return subscriptionRepository.findFirstByUserIdOrderByEndDateDesc(user.getId())
                    .map(Subscription::getPlan)
                    .map(plan -> plan.getName())
                    .orElse("Freemium");
        } catch (Exception e) {
            log.warn("Could not fetch subscription for user {}: {}", user.getId(), e.getMessage());
            return "Freemium";
        }
    }
}

