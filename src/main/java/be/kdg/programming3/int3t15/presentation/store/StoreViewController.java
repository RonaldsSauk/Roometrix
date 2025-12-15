package be.kdg.programming3.int3t15.presentation.store;

import be.kdg.programming3.int3t15.domain.Plan;
import be.kdg.programming3.int3t15.domain.Product;
import be.kdg.programming3.int3t15.domain.Subscription;
import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.service.PlanServiceImpl;
import be.kdg.programming3.int3t15.service.ProductServiceImpl;
import be.kdg.programming3.int3t15.service.SubscriptionServiceImpl;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * Controller for store view pages.
 * Handles product and subscription plan browsing.
 */
@Controller
@Slf4j
@RequestMapping("/pages")
public class StoreViewController extends StoreBaseController {

    private final ProductServiceImpl productServiceImpl;
    private final PlanServiceImpl planServiceImpl;
    private final SubscriptionServiceImpl subscriptionServiceImpl;

    public StoreViewController(ProductServiceImpl productServiceImpl,
                               PlanServiceImpl planServiceImpl,
                               SubscriptionServiceImpl subscriptionServiceImpl) {
        this.productServiceImpl = productServiceImpl;
        this.planServiceImpl = planServiceImpl;
        this.subscriptionServiceImpl = subscriptionServiceImpl;
    }

    /**
     * Subscription Plans Page.
     */
    @GetMapping("/subscription-plans")
    public String showSubscriptionPlans(Model model, HttpSession session) {
        User user = getLoggedInUser(session);
        Plan currentPlan = null;
        Plan pendingPlan = null;

        if (user != null) {
            model.addAttribute("user", user);

            Optional<Subscription> activeSubscriptionOpt = subscriptionServiceImpl.getCurrentActiveSubscription(user);
            if (activeSubscriptionOpt.isPresent()) {
                Subscription subscription = activeSubscriptionOpt.get();
                currentPlan = subscription.getPlan();
                model.addAttribute("currentSubscription", subscription);
            }

            Optional<Subscription> pendingDowngradeOpt = subscriptionServiceImpl.getPendingDowngrade(user);
            if (pendingDowngradeOpt.isPresent()) {
                pendingPlan = pendingDowngradeOpt.get().getPlan();
                model.addAttribute("pendingDowngrade", pendingDowngradeOpt.get());
            }
        }

        model.addAttribute("currentPlan", currentPlan);
        model.addAttribute("pendingPlan", pendingPlan);

        List<Plan> plans = planServiceImpl.getAllActivePlans().stream()
                .sorted((a, b) -> a.getPrice().compareTo(b.getPrice()))
                .toList();
        model.addAttribute("plans", plans);
        model.addAttribute("planService", planServiceImpl);
        model.addAttribute("cartItemCount", getCartItemCount(session));

        log.info("Showing subscription plans page with {} plans", plans.size());
        return "shop/subscription-plans";
    }

    /**
     * Device Store Page.
     */
    @GetMapping("/store")
    public String showStore(Model model, HttpSession session) {
        User user = getLoggedInUser(session);
        if (user != null) {
            model.addAttribute("user", user);
        }

        List<Product> products = productServiceImpl.getAllActiveProducts();
        model.addAttribute("products", products);
        model.addAttribute("productService", productServiceImpl);
        model.addAttribute("cartItemCount", getCartItemCount(session));

        log.info("Showing device store page with {} products", products.size());
        return "shop/store-dashboard";
    }
}

