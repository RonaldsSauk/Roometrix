package be.kdg.programming3.int3t15.presentation;

import be.kdg.programming3.int3t15.domain.Plan;
import be.kdg.programming3.int3t15.domain.Subscription;
import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.exception.DeviceLimitExceededException;
import be.kdg.programming3.int3t15.repository.PlanRepository;
import be.kdg.programming3.int3t15.service.SubscriptionServiceImpl;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Controller for subscription and billing management
 * Handles subscription changes, billing settings, and payment updates
 */
@Controller
@Slf4j
@RequestMapping("/pages")
public class SubscriptionController {

    private final SubscriptionServiceImpl subscriptionServiceImpl;
    private final PlanRepository planRepository;

    public SubscriptionController(SubscriptionServiceImpl subscriptionServiceImpl, PlanRepository planRepository) {
        this.subscriptionServiceImpl = subscriptionServiceImpl;
        this.planRepository = planRepository;
    }

    /**
     * Subscription management page
     */
    @GetMapping("/subscription-management")
    public String showSubscriptionManagement(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/login";
        }

        // Admin should not access subscription management - redirect to admin dashboard
        if (user.getRole() != null && user.getRole().equalsIgnoreCase("ADMIN")) {
            log.info("Admin user tried to access subscription management, redirecting to admin dashboard");
            return "redirect:/admin/dashboard";
        }

        // Get current ACTIVE subscription (not pending)
        Optional<Subscription> activeSubscriptionOpt = subscriptionServiceImpl.getCurrentActiveSubscription(user);
        Subscription subscription = activeSubscriptionOpt.orElse(null);

        // Get pending downgrade if exists
        Optional<Subscription> pendingDowngradeOpt = subscriptionServiceImpl.getPendingDowngrade(user);
        Subscription pendingDowngrade = pendingDowngradeOpt.orElse(null);

        // Get subscription status info based on ACTIVE subscription
        SubscriptionServiceImpl.SubscriptionStatusInfo statusInfo =
                subscriptionServiceImpl.getSubscriptionStatusInfo(subscription);

        // Get all available plans sorted by price
        List<Plan> allPlans = subscriptionServiceImpl.getAvailablePlans().stream()
                .sorted(Comparator.comparing(Plan::getPrice))
                .toList();

        // Current plan is from ACTIVE subscription
        Plan currentPlan = subscription != null ? subscription.getPlan() : null;

        // Filter plans for upgrade/downgrade options
        List<Plan> upgradePlans = allPlans.stream()
                .filter(p -> currentPlan == null || subscriptionServiceImpl.isUpgrade(currentPlan, p))
                .filter(p -> currentPlan == null || !p.getId().equals(currentPlan.getId()))
                .toList();

        List<Plan> downgradePlans = allPlans.stream()
                .filter(p -> currentPlan != null && !subscriptionServiceImpl.isUpgrade(currentPlan, p))
                .filter(p -> !p.getId().equals(currentPlan.getId()))
                .toList();

        model.addAttribute("user", user);
        model.addAttribute("subscription", subscription);
        model.addAttribute("currentPlan", currentPlan);
        model.addAttribute("allPlans", allPlans);
        model.addAttribute("upgradePlans", upgradePlans);
        model.addAttribute("downgradePlans", downgradePlans);
        model.addAttribute("hasActiveSubscription", subscriptionServiceImpl.hasActiveSubscription(user));

        // Status info for renewal warning
        model.addAttribute("isExpiringSoon", statusInfo.isExpiringSoon());
        model.addAttribute("isExpired", statusInfo.isExpired());
        model.addAttribute("daysUntilExpiry", statusInfo.daysUntilExpiry());

        // Pending downgrade info - use separate pendingDowngrade variable
        model.addAttribute("pendingDowngrade", pendingDowngrade);
        if (pendingDowngrade != null) {
            model.addAttribute("pendingPlan", pendingDowngrade.getPlan());
        }

        log.info("Showing subscription management page for user: {}", user.getEmail());
        return "user/subscription-management";
    }

    /**
     * Handle upgrade - redirect to cart with upgrade item
     */
    @PostMapping("/subscription/upgrade")
    public String upgradeSubscription(@RequestParam Long planId,
                                      RedirectAttributes redirectAttributes,
                                      HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/login";
        }

        try {
            Plan newPlan = planRepository.findById(planId)
                    .orElseThrow(() -> new IllegalArgumentException("Plan not found"));

            Optional<Subscription> existingOpt = subscriptionServiceImpl.getUserSubscription(user);
            Plan currentPlan = existingOpt.map(Subscription::getPlan).orElse(null);

            // Validate it's an upgrade
            if (currentPlan != null && !subscriptionServiceImpl.isUpgrade(currentPlan, newPlan)) {
                redirectAttributes.addFlashAttribute("error", "This is not an upgrade. Please use downgrade option.");
                return "redirect:/pages/subscription-management";
            }

            // Calculate price difference
            BigDecimal priceDiff;
            String upgradeDescription;
            if (currentPlan != null) {
                priceDiff = newPlan.getPrice().subtract(currentPlan.getPrice());
                upgradeDescription = "Upgrade from " + currentPlan.getName() + " to " + newPlan.getName();
            } else {
                priceDiff = newPlan.getPrice();
                upgradeDescription = "Subscribe to " + newPlan.getName();
            }

            // Store upgrade info in session for cart
            SubscriptionUpgradeItem upgradeItem = new SubscriptionUpgradeItem(
                    planId,
                    currentPlan != null ? currentPlan.getId() : null,
                    currentPlan != null ? currentPlan.getName() : null,
                    newPlan.getName(),
                    priceDiff,
                    upgradeDescription
            );
            session.setAttribute("subscriptionUpgrade", upgradeItem);

            log.info("User {} initiated upgrade to plan: {}", user.getEmail(), newPlan.getName());
            return "redirect:/pages/cart";

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            log.warn("Upgrade failed for user {}: {}", user.getEmail(), e.getMessage());
            return "redirect:/pages/subscription-management";
        }
    }

    /**
     * Handle downgrade - schedule for end of billing period
     */
    @PostMapping("/subscription/downgrade")
    public String downgradeSubscription(@RequestParam Long planId,
                                        RedirectAttributes redirectAttributes,
                                        HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/login";
        }

        try {
            Subscription subscription = subscriptionServiceImpl.scheduledDowngrade(user, planId);
            Plan newPlan = subscription.getPlan();

            String message = String.format(
                    "Your %s subscription is valid until %s. After that, your account will have the %s subscription.",
                    subscription.getPlanCode().replace("_", " "),
                    subscription.getEndDate(),
                    newPlan.getName()
            );
            redirectAttributes.addFlashAttribute("info", message);

            log.info("User {} scheduled downgrade to plan: {}", user.getEmail(), newPlan.getName());
        } catch (DeviceLimitExceededException e) {
            // Device limit exceeded - show special error with instructions
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            redirectAttributes.addFlashAttribute("deviceLimitError", true);
            redirectAttributes.addFlashAttribute("currentDeviceCount", e.getCurrentDeviceCount());
            redirectAttributes.addFlashAttribute("maxAllowedDevices", e.getMaxAllowedDevices());
            redirectAttributes.addFlashAttribute("devicesToRemove", e.getDevicesToRemove());
            log.warn("Downgrade blocked for user {} - device limit exceeded: {} > {}",
                    user.getEmail(), e.getCurrentDeviceCount(), e.getMaxAllowedDevices());
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            log.warn("Downgrade failed for user {}: {}", user.getEmail(), e.getMessage());
        }

        return "redirect:/pages/subscription-management";
    }

    /**
     * Cancel scheduled downgrade - return to current subscription
     */
    @PostMapping("/subscription/cancel-downgrade")
    public String cancelDowngrade(RedirectAttributes redirectAttributes, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/login";
        }

        try {
            subscriptionServiceImpl.cancelPendingDowngrade(user);
            redirectAttributes.addFlashAttribute("success", "Your scheduled downgrade has been cancelled. You will keep your current subscription.");
            log.info("User {} cancelled pending downgrade", user.getEmail());
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            log.warn("Cancel downgrade failed for user {}: {}", user.getEmail(), e.getMessage());
        }

        return "redirect:/pages/subscription-management";
    }

    /**
     * Handle subscription cancellation
     */
    @PostMapping("/subscription/cancel")
    public String cancelSubscription(RedirectAttributes redirectAttributes, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/login";
        }

        try {
            Subscription subscription = subscriptionServiceImpl.cancelSubscription(user);
            String message = "Your subscription has been cancelled. You'll have access until " +
                            subscription.getEndDate() + ".";
            redirectAttributes.addFlashAttribute("warning", message);

            log.info("User {} cancelled subscription", user.getEmail());
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            log.warn("Cancellation failed for user {}: {}", user.getEmail(), e.getMessage());
        }

        return "redirect:/pages/subscription-management";
    }

    /**
     * Handle subscription renewal payment
     */
    @PostMapping("/subscription/renew")
    public String renewSubscription(RedirectAttributes redirectAttributes, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/login";
        }

        try {
            Subscription subscription = subscriptionServiceImpl.renewSubscription(user);
            String message = String.format(
                    "Your subscription has been renewed! Your new billing period ends on %s.",
                    subscription.getEndDate()
            );
            redirectAttributes.addFlashAttribute("success", message);

            log.info("User {} renewed subscription until {}", user.getEmail(), subscription.getEndDate());
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            log.warn("Renewal failed for user {}: {}", user.getEmail(), e.getMessage());
        }

        return "redirect:/pages/subscription-management";
    }

    /**
     * Handle subscription reactivation
     */
    @PostMapping("/subscription/reactivate")
    public String reactivateSubscription(RedirectAttributes redirectAttributes, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/login";
        }

        try {
            subscriptionServiceImpl.reactivateSubscription(user);
            redirectAttributes.addFlashAttribute("success", "Your subscription has been reactivated!");

            log.info("User {} reactivated subscription", user.getEmail());
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            log.warn("Reactivation failed for user {}: {}", user.getEmail(), e.getMessage());
        }

        return "redirect:/pages/subscription-management";
    }

    /**
     * DTO for subscription upgrade item in cart
     */
    public static class SubscriptionUpgradeItem implements java.io.Serializable {
        private final Long newPlanId;
        private final Long oldPlanId;
        private final String oldPlanName;
        private final String newPlanName;
        private final BigDecimal price;
        private final String description;

        public SubscriptionUpgradeItem(Long newPlanId, Long oldPlanId, String oldPlanName,
                                       String newPlanName, BigDecimal price, String description) {
            this.newPlanId = newPlanId;
            this.oldPlanId = oldPlanId;
            this.oldPlanName = oldPlanName;
            this.newPlanName = newPlanName;
            this.price = price;
            this.description = description;
        }

        public Long getNewPlanId() { return newPlanId; }
        public Long getOldPlanId() { return oldPlanId; }
        public String getOldPlanName() { return oldPlanName; }
        public String getNewPlanName() { return newPlanName; }
        public BigDecimal getPrice() { return price; }
        public String getDescription() { return description; }
    }
}

