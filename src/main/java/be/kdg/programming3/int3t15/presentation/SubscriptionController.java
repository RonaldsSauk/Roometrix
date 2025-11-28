package be.kdg.programming3.int3t15.presentation;

import be.kdg.programming3.int3t15.domain.User;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Controller for subscription and billing management
 * Handles subscription changes, billing settings, and payment updates
 */
@Controller
@Slf4j
@RequestMapping("/pages")
public class SubscriptionController {

    /**
     * Subscription management page
     */
    @GetMapping("/subscription-management")
    public String showSubscriptionManagement(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user != null) {
            model.addAttribute("user", user);
        }

        log.info("Showing subscription management page");
        return "user/subscription-management";
    }

    // Note: Billing settings page has been moved to UserSettingsController
    // to integrate with UserDetails for address management

    /**
     * Handle subscription upgrade
     */
    @PostMapping("/subscription/upgrade")
    public String upgradeSubscription(@RequestParam String plan,
                                      Model model,
                                      HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        log.info("Subscription upgrade requested: {} by user: {}", plan,
                 user != null ? user.getEmail() : "unknown");

        // Update user plan
        if (user != null) {
            // This would update in service layer
            model.addAttribute("user", user);
        }

        model.addAttribute("success", "Subscription upgraded to " + plan);
        return "user/subscription-management";
    }

    /**
     * Handle subscription cancellation
     */
    @PostMapping("/subscription/cancel")
    public String cancelSubscription(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        log.info("Subscription cancellation requested by user: {}",
                 user != null ? user.getEmail() : "unknown");

        model.addAttribute("user", user);
        model.addAttribute("cancelled", true);

        return "user/subscription-management";
    }

    // Note: Payment method and billing address management have been moved to UserSettingsController
    // for better integration with UserDetails entity and database persistence
}
