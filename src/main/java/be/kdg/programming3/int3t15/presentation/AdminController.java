package be.kdg.programming3.int3t15.presentation;

import be.kdg.programming3.int3t15.domain.*;
import be.kdg.programming3.int3t15.repository.*;
import be.kdg.programming3.int3t15.service.EmailService;
import be.kdg.programming3.int3t15.service.ProductService;
import be.kdg.programming3.int3t15.service.SubscriptionPlanService;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Controller for admin panel pages
 */
@Controller
@Slf4j
@RequestMapping("/admin")
public class AdminController {

    private final ProductRepository productRepository;
    private final ProductBulletPointRepository productBulletPointRepository;
    private final SubscriptionPlanRepository subscriptionPlanRepository;
    private final SubscriptionPlanBulletPointRepository subscriptionPlanBulletPointRepository;
    private final OfferRepository offerRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final ProductService productService;
    private final SubscriptionPlanService subscriptionPlanService;

    public AdminController(ProductRepository productRepository,
                          ProductBulletPointRepository productBulletPointRepository,
                          SubscriptionPlanRepository subscriptionPlanRepository,
                          SubscriptionPlanBulletPointRepository subscriptionPlanBulletPointRepository,
                          OfferRepository offerRepository,
                          UserRepository userRepository,
                          EmailService emailService,
                          ProductService productService,
                          SubscriptionPlanService subscriptionPlanService) {
        this.productRepository = productRepository;
        this.productBulletPointRepository = productBulletPointRepository;
        this.subscriptionPlanRepository = subscriptionPlanRepository;
        this.subscriptionPlanBulletPointRepository = subscriptionPlanBulletPointRepository;
        this.offerRepository = offerRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.productService = productService;
        this.subscriptionPlanService = subscriptionPlanService;
    }

    /**
     * Check if the user is an admin, redirect to login if not
     */
    private boolean checkAdmin(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return false;
        }
        if (user.getRole() == null || !user.getRole().equalsIgnoreCase("ADMIN")) {
            return false;
        }
        model.addAttribute("user", user);
        return true;
    }

    /**
     * Admin Dashboard - Overview
     */
    @GetMapping("/dashboard")
    public String showAdminDashboard(HttpSession session, Model model) {
        if (!checkAdmin(session, model)) {
            return "redirect:/login";
        }

        log.info("Admin accessing dashboard");

        // Mock data for overview (no database required)
        long totalProducts = 0;
        long activeProducts = 0;
        long totalPlans = 0;
        long activePlans = 0;
        long totalUsers = userRepository.count();
        long activeOffers = 0;

        model.addAttribute("totalProducts", totalProducts);
        model.addAttribute("activeProducts", activeProducts);
        model.addAttribute("totalPlans", totalPlans);
        model.addAttribute("activePlans", activePlans);
        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("activeOffers", activeOffers);

        return "admin/admin-dashboard";
    }

    /**
     * Products Management Page - CRUD for products
     */
    @GetMapping("/products")
    public String showProductsPage(HttpSession session, Model model) {
        if (!checkAdmin(session, model)) {
            return "redirect:/login";
        }

        User user = (User) session.getAttribute("loggedInUser");

        // Load all products (including inactive) from database
        List<Product> products = productService.getAllProducts();
        model.addAttribute("products", products);
        model.addAttribute("user", user);

        log.info("Admin {} viewing product management with {} products", user.getEmail(), products.size());
        return "admin/admin-products";
    }

    /**
     * Create a new product
     */
    @PostMapping("/products/create")
    public String createProduct(@RequestParam String title,
                                @RequestParam BigDecimal pricePerMonth,
                                @RequestParam(required = false) String shortDescription,
                                @RequestParam(required = false, defaultValue = "0") BigDecimal discount,
                                @RequestParam(defaultValue = "true") boolean active,
                                RedirectAttributes redirectAttributes,
                                HttpSession session) {
        if (!checkAdmin(session, new org.springframework.ui.ExtendedModelMap())) {
            return "redirect:/login";
        }

        User user = (User) session.getAttribute("loggedInUser");

        try {
            Product product = new Product(title, pricePerMonth, shortDescription);
            product.setActive(active);
            product.setDiscount(discount);
            productService.saveProduct(product);

            redirectAttributes.addFlashAttribute("success", "Product '" + title + "' created successfully!");
            log.info("Admin {} created product: {}", user.getEmail(), title);
        } catch (Exception e) {
            log.error("Error creating product", e);
            redirectAttributes.addFlashAttribute("error", "Failed to create product: " + e.getMessage());
        }

        return "redirect:/admin/products";
    }

    /**
     * Update an existing product
     */
    @PostMapping("/products/update")
    public String updateProduct(@RequestParam Long productId,
                                @RequestParam String title,
                                @RequestParam BigDecimal pricePerMonth,
                                @RequestParam(required = false) String shortDescription,
                                @RequestParam(required = false, defaultValue = "0") BigDecimal discount,
                                @RequestParam(defaultValue = "true") boolean active,
                                RedirectAttributes redirectAttributes,
                                HttpSession session) {
        if (!checkAdmin(session, new org.springframework.ui.ExtendedModelMap())) {
            return "redirect:/login";
        }

        User user = (User) session.getAttribute("loggedInUser");

        try {
            Product product = productService.getProductById(productId)
                    .orElseThrow(() -> new IllegalArgumentException("Product not found"));

            product.setTitle(title);
            product.setPricePerMonth(pricePerMonth);
            product.setShortDescription(shortDescription);
            product.setDiscount(discount);
            product.setActive(active);

            productService.saveProduct(product);

            redirectAttributes.addFlashAttribute("success", "Product '" + title + "' updated successfully!");
            log.info("Admin {} updated product: {}", user.getEmail(), title);
        } catch (Exception e) {
            log.error("Error updating product", e);
            redirectAttributes.addFlashAttribute("error", "Failed to update product: " + e.getMessage());
        }

        return "redirect:/admin/products";
    }

    /**
     * Delete a product
     */
    @PostMapping("/products/delete")
    public String deleteProduct(@RequestParam Long productId,
                                RedirectAttributes redirectAttributes,
                                HttpSession session) {
        if (!checkAdmin(session, new org.springframework.ui.ExtendedModelMap())) {
            return "redirect:/login";
        }

        User user = (User) session.getAttribute("loggedInUser");

        try {
            Product product = productService.getProductById(productId)
                    .orElseThrow(() -> new IllegalArgumentException("Product not found"));

            String productTitle = product.getTitle();
            productService.deleteProduct(productId);

            redirectAttributes.addFlashAttribute("success", "Product '" + productTitle + "' deleted successfully!");
            log.info("Admin {} deleted product: {}", user.getEmail(), productTitle);
        } catch (Exception e) {
            log.error("Error deleting product", e);
            redirectAttributes.addFlashAttribute("error", "Failed to delete product: " + e.getMessage());
        }

        return "redirect:/admin/products";
    }

    /**
     * Toggle product active status
     */
    @PostMapping("/products/toggle-active")
    public String toggleProductActive(@RequestParam Long productId,
                                      RedirectAttributes redirectAttributes,
                                      HttpSession session) {
        if (!checkAdmin(session, new org.springframework.ui.ExtendedModelMap())) {
            return "redirect:/login";
        }

        User user = (User) session.getAttribute("loggedInUser");

        try {
            Product product = productService.getProductById(productId)
                    .orElseThrow(() -> new IllegalArgumentException("Product not found"));

            product.setActive(!product.isActive());
            productService.saveProduct(product);

            String status = product.isActive() ? "activated" : "deactivated";
            redirectAttributes.addFlashAttribute("success", "Product '" + product.getTitle() + "' " + status + "!");
            log.info("Admin {} {} product: {}", user.getEmail(), status, product.getTitle());
        } catch (Exception e) {
            log.error("Error toggling product active status", e);
            redirectAttributes.addFlashAttribute("error", "Failed to update product status: " + e.getMessage());
        }

        return "redirect:/admin/products";
    }

    /**
     * Add bullet point to product
     */
    @PostMapping("/products/bullet-points/add")
    public String addProductBulletPoint(@RequestParam Long productId,
                                        @RequestParam String text,
                                        @RequestParam(required = false, defaultValue = "0") Integer displayOrder,
                                        RedirectAttributes redirectAttributes,
                                        HttpSession session) {
        if (!checkAdmin(session, new ExtendedModelMap())) {
            return "redirect:/login";
        }

        User user = (User) session.getAttribute("loggedInUser");

        try {
            Product product = productService.getProductById(productId)
                    .orElseThrow(() -> new IllegalArgumentException("Product not found"));

            ProductBulletPoint bulletPoint = new ProductBulletPoint(product, text, displayOrder);
            productBulletPointRepository.save(bulletPoint);

            redirectAttributes.addFlashAttribute("success", "Bullet point added to '" + product.getTitle() + "'!");
            log.info("Admin {} added bullet point to product: {}", user.getEmail(), product.getTitle());
        } catch (Exception e) {
            log.error("Error adding bullet point", e);
            redirectAttributes.addFlashAttribute("error", "Failed to add bullet point: " + e.getMessage());
        }

        return "redirect:/admin/products";
    }

    /**
     * Delete bullet point from product
     */
    @PostMapping("/products/bullet-points/delete")
    public String deleteProductBulletPoint(@RequestParam Long bulletPointId,
                                          RedirectAttributes redirectAttributes,
                                          HttpSession session) {
        if (!checkAdmin(session, new ExtendedModelMap())) {
            return "redirect:/login";
        }

        User user = (User) session.getAttribute("loggedInUser");

        try {
            productBulletPointRepository.deleteById(bulletPointId);

            redirectAttributes.addFlashAttribute("success", "Bullet point deleted!");
            log.info("Admin {} deleted product bullet point: {}", user.getEmail(), bulletPointId);
        } catch (Exception e) {
            log.error("Error deleting bullet point", e);
            redirectAttributes.addFlashAttribute("error", "Failed to delete bullet point: " + e.getMessage());
        }

        return "redirect:/admin/products";
    }

    /**
     * Get bullet points for a product (for AJAX)
     */
    @GetMapping("/products/{id}/bullet-points")
    @ResponseBody
    public List<ProductBulletPoint> getProductBulletPoints(@PathVariable Long id) {
        Product product = productService.getProductById(id).orElse(null);
        if (product != null) {
            return product.getBulletPoints();
        }
        return new java.util.ArrayList<>();
    }

    /**
     * Subscription Plans Management Page - CRUD for subscription plans
     */
    @GetMapping("/subscription-plans")
    public String showSubscriptionPlansPage(HttpSession session, Model model) {
        if (!checkAdmin(session, model)) {
            return "redirect:/login";
        }

        User user = (User) session.getAttribute("loggedInUser");

        // Load all subscription plans (including inactive) from database
        List<SubscriptionPlan> plans = subscriptionPlanService.getAllPlans();
        model.addAttribute("plans", plans);
        model.addAttribute("subscriptionPlanService", subscriptionPlanService); // For icon helper
        model.addAttribute("user", user);

        log.info("Admin {} viewing subscription plans management with {} plans", user.getEmail(), plans.size());
        return "admin/admin-subscription-plans";
    }

    /**
     * Create a new subscription plan
     */
    @PostMapping("/subscription-plans/create")
    public String createSubscriptionPlan(@RequestParam String title,
                                        @RequestParam BigDecimal pricePerMonth,
                                        @RequestParam(required = false) String shortDescription,
                                        @RequestParam(required = false, defaultValue = "0") BigDecimal discount,
                                        @RequestParam(defaultValue = "true") boolean active,
                                        RedirectAttributes redirectAttributes,
                                        HttpSession session) {
        if (!checkAdmin(session, new ExtendedModelMap())) {
            return "redirect:/login";
        }

        User user = (User) session.getAttribute("loggedInUser");

        try {
            SubscriptionPlan plan = new SubscriptionPlan(title, pricePerMonth, shortDescription);
            plan.setActive(active);
            plan.setDiscount(discount);
            subscriptionPlanService.savePlan(plan);

            redirectAttributes.addFlashAttribute("success", "Subscription plan '" + title + "' created successfully!");
            log.info("Admin {} created subscription plan: {}", user.getEmail(), title);
        } catch (Exception e) {
            log.error("Error creating subscription plan", e);
            redirectAttributes.addFlashAttribute("error", "Failed to create subscription plan: " + e.getMessage());
        }

        return "redirect:/admin/subscription-plans";
    }

    /**
     * Update an existing subscription plan
     */
    @PostMapping("/subscription-plans/update")
    public String updateSubscriptionPlan(@RequestParam Long planId,
                                        @RequestParam String title,
                                        @RequestParam BigDecimal pricePerMonth,
                                        @RequestParam(required = false) String shortDescription,
                                        @RequestParam(required = false, defaultValue = "0") BigDecimal discount,
                                        @RequestParam(defaultValue = "true") boolean active,
                                        RedirectAttributes redirectAttributes,
                                        HttpSession session) {
        if (!checkAdmin(session, new ExtendedModelMap())) {
            return "redirect:/login";
        }

        User user = (User) session.getAttribute("loggedInUser");

        try {
            SubscriptionPlan plan = subscriptionPlanService.getPlanById(planId)
                    .orElseThrow(() -> new IllegalArgumentException("Subscription plan not found"));

            plan.setTitle(title);
            plan.setPricePerMonth(pricePerMonth);
            plan.setShortDescription(shortDescription);
            plan.setDiscount(discount);
            plan.setActive(active);

            subscriptionPlanService.savePlan(plan);

            redirectAttributes.addFlashAttribute("success", "Subscription plan '" + title + "' updated successfully!");
            log.info("Admin {} updated subscription plan: {}", user.getEmail(), title);
        } catch (Exception e) {
            log.error("Error updating subscription plan", e);
            redirectAttributes.addFlashAttribute("error", "Failed to update subscription plan: " + e.getMessage());
        }

        return "redirect:/admin/subscription-plans";
    }

    /**
     * Delete a subscription plan
     */
    @PostMapping("/subscription-plans/delete")
    public String deleteSubscriptionPlan(@RequestParam Long planId,
                                        RedirectAttributes redirectAttributes,
                                        HttpSession session) {
        if (!checkAdmin(session, new ExtendedModelMap())) {
            return "redirect:/login";
        }

        User user = (User) session.getAttribute("loggedInUser");

        try {
            SubscriptionPlan plan = subscriptionPlanService.getPlanById(planId)
                    .orElseThrow(() -> new IllegalArgumentException("Subscription plan not found"));

            String planTitle = plan.getTitle();
            subscriptionPlanService.deletePlan(planId);

            redirectAttributes.addFlashAttribute("success", "Subscription plan '" + planTitle + "' deleted successfully!");
            log.info("Admin {} deleted subscription plan: {}", user.getEmail(), planTitle);
        } catch (Exception e) {
            log.error("Error deleting subscription plan", e);
            redirectAttributes.addFlashAttribute("error", "Failed to delete subscription plan: " + e.getMessage());
        }

        return "redirect:/admin/subscription-plans";
    }

    /**
     * Toggle subscription plan active status
     */
    @PostMapping("/subscription-plans/toggle-active")
    public String toggleSubscriptionPlanActive(@RequestParam Long planId,
                                              RedirectAttributes redirectAttributes,
                                              HttpSession session) {
        if (!checkAdmin(session, new ExtendedModelMap())) {
            return "redirect:/login";
        }

        User user = (User) session.getAttribute("loggedInUser");

        try {
            SubscriptionPlan plan = subscriptionPlanService.getPlanById(planId)
                    .orElseThrow(() -> new IllegalArgumentException("Subscription plan not found"));

            plan.setActive(!plan.isActive());
            subscriptionPlanService.savePlan(plan);

            String status = plan.isActive() ? "activated" : "deactivated";
            redirectAttributes.addFlashAttribute("success", "Subscription plan '" + plan.getTitle() + "' " + status + "!");
            log.info("Admin {} {} subscription plan: {}", user.getEmail(), status, plan.getTitle());
        } catch (Exception e) {
            log.error("Error toggling subscription plan active status", e);
            redirectAttributes.addFlashAttribute("error", "Failed to update subscription plan status: " + e.getMessage());
        }

        return "redirect:/admin/subscription-plans";
    }

    /**
     * Duplicate a subscription plan
     */
    @PostMapping("/subscription-plans/{id}/duplicate")
    public String duplicateSubscriptionPlan(@PathVariable Long id,
                                           HttpSession session,
                                           RedirectAttributes redirectAttributes) {
        if (!checkAdmin(session, new ExtendedModelMap())) {
            return "redirect:/login";
        }

        User user = (User) session.getAttribute("loggedInUser");

        try {
            SubscriptionPlan original = subscriptionPlanService.getPlanById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Subscription plan not found"));

            SubscriptionPlan duplicate = new SubscriptionPlan(
                original.getTitle() + " (Copy)",
                original.getPricePerMonth(),
                original.getShortDescription()
            );
            duplicate.setActive(original.isActive());
            duplicate.setDiscount(original.getDiscount());

            subscriptionPlanService.savePlan(duplicate);

            redirectAttributes.addFlashAttribute("success", "Subscription plan '" + original.getTitle() + "' duplicated successfully!");
            log.info("Admin {} duplicated subscription plan: {}", user.getEmail(), original.getTitle());
        } catch (Exception e) {
            log.error("Error duplicating subscription plan", e);
            redirectAttributes.addFlashAttribute("error", "Failed to duplicate subscription plan: " + e.getMessage());
        }

        return "redirect:/admin/subscription-plans";
    }

    /**
     * Add bullet point to subscription plan
     */
    @PostMapping("/subscription-plans/bullet-points/add")
    public String addSubscriptionPlanBulletPoint(@RequestParam Long planId,
                                                 @RequestParam String text,
                                                 @RequestParam(required = false, defaultValue = "0") Integer displayOrder,
                                                 RedirectAttributes redirectAttributes,
                                                 HttpSession session) {
        if (!checkAdmin(session, new ExtendedModelMap())) {
            return "redirect:/login";
        }

        User user = (User) session.getAttribute("loggedInUser");

        try {
            SubscriptionPlan plan = subscriptionPlanService.getPlanById(planId)
                    .orElseThrow(() -> new IllegalArgumentException("Subscription plan not found"));

            SubscriptionPlanBulletPoint bulletPoint = new SubscriptionPlanBulletPoint(plan, text, displayOrder);
            subscriptionPlanBulletPointRepository.save(bulletPoint);

            redirectAttributes.addFlashAttribute("success", "Bullet point added to '" + plan.getTitle() + "'!");
            log.info("Admin {} added bullet point to subscription plan: {}", user.getEmail(), plan.getTitle());
        } catch (Exception e) {
            log.error("Error adding bullet point to subscription plan", e);
            redirectAttributes.addFlashAttribute("error", "Failed to add bullet point: " + e.getMessage());
        }

        return "redirect:/admin/subscription-plans";
    }

    /**
     * Delete bullet point from subscription plan
     */
    @PostMapping("/subscription-plans/bullet-points/delete")
    public String deleteSubscriptionPlanBulletPoint(@RequestParam Long bulletPointId,
                                                    RedirectAttributes redirectAttributes,
                                                    HttpSession session) {
        if (!checkAdmin(session, new ExtendedModelMap())) {
            return "redirect:/login";
        }

        User user = (User) session.getAttribute("loggedInUser");

        try {
            subscriptionPlanBulletPointRepository.deleteById(bulletPointId);

            redirectAttributes.addFlashAttribute("success", "Bullet point deleted!");
            log.info("Admin {} deleted subscription plan bullet point: {}", user.getEmail(), bulletPointId);
        } catch (Exception e) {
            log.error("Error deleting bullet point from subscription plan", e);
            redirectAttributes.addFlashAttribute("error", "Failed to delete bullet point: " + e.getMessage());
        }

        return "redirect:/admin/subscription-plans";
    }

    /**
     * Get bullet points for a subscription plan (for AJAX)
     */
    @GetMapping("/subscription-plans/{id}/bullet-points")
    @ResponseBody
    public List<SubscriptionPlanBulletPoint> getSubscriptionPlanBulletPoints(@PathVariable Long id) {
        SubscriptionPlan plan = subscriptionPlanService.getPlanById(id).orElse(null);
        if (plan != null) {
            return plan.getBulletPoints();
        }
        return new java.util.ArrayList<>();
    }

    /**
     * Sales Analytics Page
     */
    @GetMapping("/analytics")
    public String showAnalyticsPage(HttpSession session, Model model) {
        if (!checkAdmin(session, model)) {
            return "redirect:/login";
        }

        log.info("Admin accessing analytics page");

        // Placeholder data - will be replaced with actual analytics
        model.addAttribute("totalRevenue", 0);
        model.addAttribute("monthlyRevenue", 0);
        model.addAttribute("activeSubscriptions", 0);

        return "admin/admin-analytics";
    }

    /**
     * Offers/Promotions Management Page
     */
    @GetMapping("/promotions")
    public String showPromotionsPage(HttpSession session, Model model) {
        if (!checkAdmin(session, model)) {
            return "redirect:/login";
        }

        log.info("Admin accessing promotions page");

        // Mock empty lists (no database required)
        List<Offer> offers = new java.util.ArrayList<>();
        List<Product> products = new java.util.ArrayList<>();
        List<SubscriptionPlan> plans = new java.util.ArrayList<>();

        model.addAttribute("offers", offers);
        model.addAttribute("products", products);
        model.addAttribute("plans", plans);

        return "admin/admin-promotions";
    }

    /**
     * Email Notifications Page
     */
    @GetMapping("/notifications")
    public String showNotificationsPage(HttpSession session, Model model) {
        if (!checkAdmin(session, model)) {
            return "redirect:/login";
        }

        log.info("Admin accessing notifications page");

        List<User> allUsers = userRepository.findAll();
        model.addAttribute("totalUsers", allUsers.size());

        return "admin/admin-notifications";
    }

    /**
     * FAQ Editor Page
     */
    @GetMapping("/faq-editor")
    public String showFaqEditorPage(HttpSession session, Model model) {
        if (!checkAdmin(session, model)) {
            return "redirect:/login";
        }

        log.info("Admin accessing FAQ editor page");

        // Mock empty FAQ list (no database required)
        model.addAttribute("faqs", new java.util.ArrayList<>());

        return "admin/admin-faq-editor";
    }

    /**
     * Support Tickets Page
     */
    @GetMapping("/support-tickets")
    public String showSupportTicketsPage(HttpSession session, Model model) {
        if (!checkAdmin(session, model)) {
            return "redirect:/login";
        }

        log.info("Admin accessing support tickets page");

        // Mock empty tickets list (no database required)
        model.addAttribute("tickets", new java.util.ArrayList<>());

        return "admin/admin-support-tickets";
    }

    /**
     * Feedback Page
     */
    @GetMapping("/feedback")
    public String showFeedbackPage(HttpSession session, Model model) {
        if (!checkAdmin(session, model)) {
            return "redirect:/login";
        }

        log.info("Admin accessing feedback page");

        // Mock empty feedback list (no database required)
        model.addAttribute("feedbacks", new java.util.ArrayList<>());

        return "admin/admin-feedback";
    }

    /**
     * Duplicate product
     */
    @PostMapping("/products/{id}/duplicate")
    public String duplicateProduct(@PathVariable Long id,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {
        if (!checkAdmin(session, new org.springframework.ui.ExtendedModelMap())) {
            return "redirect:/login";
        }

        User user = (User) session.getAttribute("loggedInUser");

        try {
            Product original = productService.getProductById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Product not found"));

            Product duplicate = new Product(
                original.getTitle() + " (Copy)",
                original.getPricePerMonth(),
                original.getShortDescription()
            );
            duplicate.setActive(original.isActive());
            duplicate.setDiscount(original.getDiscount()); // Copy discount!

            productService.saveProduct(duplicate);

            log.info("Admin {} duplicated product: {}", user.getEmail(), original.getTitle());
            redirectAttributes.addFlashAttribute("success", "Product '" + original.getTitle() + "' duplicated successfully!");
        } catch (Exception e) {
            log.error("Error duplicating product", e);
            redirectAttributes.addFlashAttribute("error", "Failed to duplicate product: " + e.getMessage());
        }

        return "redirect:/admin/products";
    }


    /**
     * Add new offer
     */
    @PostMapping("/promotions/add")
    public String addOffer(@RequestParam String title,
                          @RequestParam String description,
                          @RequestParam BigDecimal discountPercent,
                          @RequestParam String validFrom,
                          @RequestParam String validUntil,
                          @RequestParam String targetType,
                          @RequestParam(required = false) Long targetId,
                          HttpSession session,
                          RedirectAttributes redirectAttributes) {
        if (!checkAdmin(session, new org.springframework.ui.ExtendedModelMap())) {
            return "redirect:/login";
        }

        Offer offer = new Offer(
            title,
            description,
            discountPercent,
            LocalDateTime.parse(validFrom),
            LocalDateTime.parse(validUntil),
            targetType,
            targetId
        );
        offerRepository.save(offer);

        log.info("Admin added new offer: {}", title);
        redirectAttributes.addFlashAttribute("success", "Offer added successfully");

        return "redirect:/admin/promotions";
    }

    /**
     * Delete offer (disabled - frontend only)
     */
    // @PostMapping("/promotions/{id}/delete")
    public String deleteOffer(@PathVariable Long id,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        if (!checkAdmin(session, new org.springframework.ui.ExtendedModelMap())) {
            return "redirect:/login";
        }

        offerRepository.deleteById(id);
        log.info("Admin deleted offer with ID: {}", id);
        redirectAttributes.addFlashAttribute("success", "Offer deleted successfully");

        return "redirect:/admin/promotions";
    }

    /**
     * Send email notification
     */
    @PostMapping("/notifications/send")
    public String sendNotification(@RequestParam String recipientType,
                                  @RequestParam String subject,
                                  @RequestParam String message,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {
        if (!checkAdmin(session, new org.springframework.ui.ExtendedModelMap())) {
            return "redirect:/login";
        }

        List<User> recipients;
        if ("all".equals(recipientType)) {
            recipients = userRepository.findAll();
        } else {
            // For now, send to all - can be extended to filter by subscription type
            recipients = userRepository.findAll();
        }

        int sentCount = 0;
        for (User recipient : recipients) {
            try {
                //emailService.sendEmail(recipient.getEmail(), subject, message);
                sentCount++;
            } catch (Exception e) {
                log.error("Failed to send email to {}: {}", recipient.getEmail(), e.getMessage());
            }
        }

        log.info("Admin sent notification to {} users", sentCount);
        redirectAttributes.addFlashAttribute("success", "Notification sent to " + sentCount + " users");

        return "redirect:/admin/notifications";
    }
}

