package be.kdg.programming3.int3t15.presentation;

import be.kdg.programming3.int3t15.domain.Product;
import be.kdg.programming3.int3t15.domain.Plan;
import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.service.ProductServiceImpl;
import be.kdg.programming3.int3t15.service.PlanServiceImpl;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

/**
 * Controller for store pages (devices and subscription plans)
 * Handles navigation to e-commerce and subscription management
 */
@Controller
@Slf4j
@RequestMapping("/pages")
public class StoreController {

    private final ProductServiceImpl productServiceImpl;
    private final PlanServiceImpl planServiceImpl;

    public StoreController(ProductServiceImpl productServiceImpl, PlanServiceImpl planServiceImpl) {
        this.productServiceImpl = productServiceImpl;
        this.planServiceImpl = planServiceImpl;
    }

    /**
     * Subscription Plans Page
     * Shows pricing plans loaded from database
     */
    @GetMapping("/subscription-plans")
    public String showSubscriptionPlans(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        if (user != null) {
            model.addAttribute("user", user);
        }

        // Load active subscription plans from database
        List<Plan> plans = planServiceImpl.getAllActivePlans();
        model.addAttribute("plans", plans);
        model.addAttribute("planService", planServiceImpl); // For icon helper method

        log.info("Showing subscription plans page with {} plans", plans.size());
        return "shop/subscription-plans";
    }

    /**
     * Device Store Page
     * Shows available sensors and monitoring devices for purchase
     */
    @GetMapping("/store")
    public String showStore(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        if (user != null) {
            model.addAttribute("user", user);
        }

        // Load active products from database
        List<Product> products = productServiceImpl.getAllActiveProducts();
        model.addAttribute("products", products);
        model.addAttribute("productService", productServiceImpl); // For icon helper method

        log.info("Showing device store page with {} products", products.size());
        return "shop/store-dashboard";
    }
}

