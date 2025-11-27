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

    /**
     * Billing settings page
     */
    @GetMapping("/billing-settings")
    public String showBillingSettings(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user != null) {
            model.addAttribute("user", user);
        }

        log.info("Showing billing settings page");
        return "user/billing-settings";
    }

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

    /**
     * Handle payment method update
     */
    @PostMapping("/billing/update-payment")
    public String updatePaymentMethod(@RequestParam String cardNumber,
                                      @RequestParam String expiry,
                                      @RequestParam String cvv,
                                      Model model,
                                      HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        log.info("Payment method update requested by user: {}",
                 user != null ? user.getEmail() : "unknown");

        model.addAttribute("user", user);
        model.addAttribute("paymentSuccess", "Payment method updated successfully");

        return "user/billing-settings";
    }

    /**
     * Handle billing address update
     */
    @PostMapping("/billing/update-address")
    public String updateBillingAddress(@RequestParam String fullName,
                                       @RequestParam String address1,
                                       @RequestParam(required = false) String address2,
                                       @RequestParam String city,
                                       @RequestParam String postalCode,
                                       @RequestParam String country,
                                       Model model,
                                       HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        log.info("Billing address update requested by user: {}",
                 user != null ? user.getEmail() : "unknown");

        model.addAttribute("user", user);
        model.addAttribute("addressSuccess", "Billing address updated successfully");

        return "user/billing-settings";
    }
}
