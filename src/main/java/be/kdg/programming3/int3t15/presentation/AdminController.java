package be.kdg.programming3.int3t15.presentation;

import be.kdg.programming3.int3t15.domain.*;
import be.kdg.programming3.int3t15.repository.*;
import be.kdg.programming3.int3t15.service.EmailService;
import be.kdg.programming3.int3t15.service.ProductService;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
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

    public AdminController(ProductRepository productRepository,
                          ProductBulletPointRepository productBulletPointRepository,
                          SubscriptionPlanRepository subscriptionPlanRepository,
                          SubscriptionPlanBulletPointRepository subscriptionPlanBulletPointRepository,
                          OfferRepository offerRepository,
                          UserRepository userRepository,
                          EmailService emailService,
                          ProductService productService) {
        this.productRepository = productRepository;
        this.productBulletPointRepository = productBulletPointRepository;
        this.subscriptionPlanRepository = subscriptionPlanRepository;
        this.subscriptionPlanBulletPointRepository = subscriptionPlanBulletPointRepository;
        this.offerRepository = offerRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.productService = productService;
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
        return "admin/products";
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
     * Subscription Plans Management Page
     */
    @GetMapping("/subscription-plans")
    public String showSubscriptionPlansPage(HttpSession session, Model model) {
        if (!checkAdmin(session, model)) {
            return "redirect:/login";
        }

        log.info("Admin accessing subscription plans page");

        // Mock empty list (no database required)
        List<SubscriptionPlan> plans = new java.util.ArrayList<>();
        model.addAttribute("plans", plans);

        return "admin/admin-subscription-plans";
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
     * Add new product
     */
    // @PostMapping("/products/add")
    public String addProduct(@RequestParam String title,
                            @RequestParam BigDecimal pricePerMonth,
                            @RequestParam String shortDescription,
                            @RequestParam(required = false) List<String> bulletPoints,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
        if (!checkAdmin(session, new org.springframework.ui.ExtendedModelMap())) {
            return "redirect:/login";
        }

        Product product = new Product(title, pricePerMonth, shortDescription);
        product = productRepository.save(product);

        log.info("Admin added new product: {}", title);
        redirectAttributes.addFlashAttribute("success", "Product added successfully");

        return "redirect:/admin/products";
    }

    /**
     * Deactivate product
     */
    @PostMapping("/products/{id}/deactivate")
    public String deactivateProduct(@PathVariable Long id,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        if (!checkAdmin(session, new org.springframework.ui.ExtendedModelMap())) {
            return "redirect:/login";
        }

        Product product = productRepository.findById(id).orElse(null);
        if (product != null) {
            product.setActive(false);
            productRepository.save(product);
            log.info("Admin deactivated product: {}", product.getTitle());
            redirectAttributes.addFlashAttribute("success", "Product deactivated successfully");
        }

        return "redirect:/admin/products";
    }

    /**
     * Activate product
     */
    @PostMapping("/products/{id}/activate")
    public String activateProduct(@PathVariable Long id,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        if (!checkAdmin(session, new org.springframework.ui.ExtendedModelMap())) {
            return "redirect:/login";
        }

        Product product = productRepository.findById(id).orElse(null);
        if (product != null) {
            product.setActive(true);
            productRepository.save(product);
            log.info("Admin activated product: {}", product.getTitle());
            redirectAttributes.addFlashAttribute("success", "Product activated successfully");
        }

        return "redirect:/admin/products";
    }

    /**
     * Delete product
     */
    @PostMapping("/products/{id}/delete")
    public String deleteProduct(@PathVariable Long id,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        if (!checkAdmin(session, new org.springframework.ui.ExtendedModelMap())) {
            return "redirect:/login";
        }

        productRepository.deleteById(id);
        log.info("Admin deleted product with ID: {}", id);
        redirectAttributes.addFlashAttribute("success", "Product deleted successfully");

        return "redirect:/admin/products";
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
     * Add new subscription plan
     */
    @PostMapping("/subscription-plans/add")
    public String addSubscriptionPlan(@RequestParam String title,
                                     @RequestParam BigDecimal pricePerMonth,
                                     @RequestParam String shortDescription,
                                     HttpSession session,
                                     RedirectAttributes redirectAttributes) {
        if (!checkAdmin(session, new org.springframework.ui.ExtendedModelMap())) {
            return "redirect:/login";
        }

        SubscriptionPlan plan = new SubscriptionPlan(title, pricePerMonth, shortDescription);
        subscriptionPlanRepository.save(plan);

        log.info("Admin added new subscription plan: {}", title);
        redirectAttributes.addFlashAttribute("success", "Subscription plan added successfully");

        return "redirect:/admin/subscription-plans";
    }

    /**
     * Deactivate subscription plan
     */
    @PostMapping("/subscription-plans/{id}/deactivate")
    public String deactivateSubscriptionPlan(@PathVariable Long id,
                                            HttpSession session,
                                            RedirectAttributes redirectAttributes) {
        if (!checkAdmin(session, new org.springframework.ui.ExtendedModelMap())) {
            return "redirect:/login";
        }

        SubscriptionPlan plan = subscriptionPlanRepository.findById(id).orElse(null);
        if (plan != null) {
            plan.setActive(false);
            subscriptionPlanRepository.save(plan);
            log.info("Admin deactivated subscription plan: {}", plan.getTitle());
            redirectAttributes.addFlashAttribute("success", "Subscription plan deactivated successfully");
        }

        return "redirect:/admin/subscription-plans";
    }

    /**
     * Activate subscription plan
     */
    @PostMapping("/subscription-plans/{id}/activate")
    public String activateSubscriptionPlan(@PathVariable Long id,
                                          HttpSession session,
                                          RedirectAttributes redirectAttributes) {
        if (!checkAdmin(session, new org.springframework.ui.ExtendedModelMap())) {
            return "redirect:/login";
        }

        SubscriptionPlan plan = subscriptionPlanRepository.findById(id).orElse(null);
        if (plan != null) {
            plan.setActive(true);
            subscriptionPlanRepository.save(plan);
            log.info("Admin activated subscription plan: {}", plan.getTitle());
            redirectAttributes.addFlashAttribute("success", "Subscription plan activated successfully");
        }

        return "redirect:/admin/subscription-plans";
    }

    /**
     * Delete subscription plan
     */
    @PostMapping("/subscription-plans/{id}/delete")
    public String deleteSubscriptionPlan(@PathVariable Long id,
                                        HttpSession session,
                                        RedirectAttributes redirectAttributes) {
        if (!checkAdmin(session, new org.springframework.ui.ExtendedModelMap())) {
            return "redirect:/login";
        }

        subscriptionPlanRepository.deleteById(id);
        log.info("Admin deleted subscription plan with ID: {}", id);
        redirectAttributes.addFlashAttribute("success", "Subscription plan deleted successfully");

        return "redirect:/admin/subscription-plans";
    }

    /**
     * Duplicate subscription plan
     */
    @PostMapping("/subscription-plans/{id}/duplicate")
    public String duplicateSubscriptionPlan(@PathVariable Long id,
                                           HttpSession session,
                                           RedirectAttributes redirectAttributes) {
        if (!checkAdmin(session, new org.springframework.ui.ExtendedModelMap())) {
            return "redirect:/login";
        }

        SubscriptionPlan original = subscriptionPlanRepository.findById(id).orElse(null);
        if (original != null) {
            SubscriptionPlan duplicate = new SubscriptionPlan(
                original.getTitle() + " (Copy)",
                original.getPricePerMonth(),
                original.getShortDescription()
            );
            subscriptionPlanRepository.save(duplicate);
            log.info("Admin duplicated subscription plan: {}", original.getTitle());
            redirectAttributes.addFlashAttribute("success", "Subscription plan duplicated successfully");
        }

        return "redirect:/admin/subscription-plans";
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
                emailService.sendEmail(recipient.getEmail(), subject, message);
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

