package be.kdg.programming3.int3t15.presentation;

import be.kdg.programming3.int3t15.domain.Subscription;
import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.service.SubscriptionService;
import be.kdg.programming3.int3t15.service.UserService;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

/**
 * Controller for handling access denied scenarios.
 * Shows appropriate pages when users try to access features they don't have permission for.
 */
@Controller
@Slf4j
public class AccessDeniedController {

    private final UserService userService;
    private final SubscriptionService subscriptionService;

    public AccessDeniedController(UserService userService, SubscriptionService subscriptionService) {
        this.userService = userService;
        this.subscriptionService = subscriptionService;
    }

    /**
     * Access denied page - shown when user doesn't have the required subscription
     * @param feature The feature that was denied access
     * @param session User session
     * @param model View model
     * @return access-denied template
     */
    @GetMapping("/access-denied")
    public String showAccessDenied(
            @RequestParam(required = false) String feature,
            HttpSession session,
            Model model) {

        log.info("Showing access denied page for feature: {}", feature);

        // Get friendly feature name
        String featureName = getFeatureDisplayName(feature);
        model.addAttribute("featureName", featureName);

        // Try to get current user's plan
        Long userId = (Long) session.getAttribute("userId");
        if (userId != null) {
            Optional<User> userOpt = userService.findById(userId);
            if (userOpt.isPresent()) {
                Optional<Subscription> subscription = subscriptionService.getUserSubscription(userOpt.get());
                subscription.ifPresent(sub -> {
                    if (sub.getPlan() != null) {
                        model.addAttribute("currentPlan", sub.getPlan().getName());
                    }
                });
            }
        }

        model.addAttribute("pageTitle", "Upgrade Required - Roometrix");

        return "access-denied";
    }

    /**
     * Convert feature code to display name
     */
    private String getFeatureDisplayName(String feature) {
        if (feature == null) {
            return "Premium Feature";
        }

        return switch (feature.toLowerCase()) {
            case "occupancy" -> "Occupancy Heatmap";
            case "analytics" -> "Advanced Analytics";
            case "forecast" -> "Predictive Forecasting";
            case "trends" -> "Historical Trends";
            case "correlation" -> "Correlation Analysis";
            case "distribution" -> "Data Distribution";
            case "alerts" -> "Smart Alerts";
            default -> feature;
        };
    }
}
