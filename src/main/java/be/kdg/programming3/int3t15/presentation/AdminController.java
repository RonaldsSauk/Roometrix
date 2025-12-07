package be.kdg.programming3.int3t15.presentation;

import be.kdg.programming3.int3t15.domain.*;
import be.kdg.programming3.int3t15.domain.Enums.TicketStatus;
import be.kdg.programming3.int3t15.repository.*;
import be.kdg.programming3.int3t15.service.EmailService;
import be.kdg.programming3.int3t15.service.PlanServiceImpl;
import be.kdg.programming3.int3t15.service.ProductServiceImpl;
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
    private final PlanRepository planRepository;
    private final PlanBulletPointRepository planBulletPointRepository;
    private final UserRepository userRepository;
    private final UserSettingsRepository userSettingsRepository;
    private final EmailService emailService;
    private final ProductServiceImpl productServiceImpl;
    private final PlanServiceImpl planServiceImpl;
    private final SupportTicketRepository supportTicketRepository;
    private final FeedbackRepository feedbackRepository;

    public AdminController(ProductRepository productRepository,
                          ProductBulletPointRepository productBulletPointRepository,
                          PlanRepository planRepository,
                          PlanBulletPointRepository planBulletPointRepository,
                          UserRepository userRepository,
                          UserSettingsRepository userSettingsRepository,
                          EmailService emailService,
                          ProductServiceImpl productServiceImpl,
                          PlanServiceImpl planServiceImpl,
                          SupportTicketRepository supportTicketRepository,
                          FeedbackRepository feedbackRepository) {
        this.productRepository = productRepository;
        this.productBulletPointRepository = productBulletPointRepository;
        this.planRepository = planRepository;
        this.planBulletPointRepository = planBulletPointRepository;
        this.userRepository = userRepository;
        this.userSettingsRepository = userSettingsRepository;
        this.emailService = emailService;
        this.productServiceImpl = productServiceImpl;
        this.planServiceImpl = planServiceImpl;
        this.supportTicketRepository = supportTicketRepository;
        this.feedbackRepository = feedbackRepository;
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
        List<Product> products = productServiceImpl.getAllProducts();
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
            productServiceImpl.saveProduct(product);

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
            Product product = productServiceImpl.getProductById(productId)
                    .orElseThrow(() -> new IllegalArgumentException("Product not found"));

            product.setName(title);
            product.setBasePrice(pricePerMonth);
            product.setDescription(shortDescription);
            product.setDiscount(discount);
            product.setActive(active);

            productServiceImpl.saveProduct(product);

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
            Product product = productServiceImpl.getProductById(productId)
                    .orElseThrow(() -> new IllegalArgumentException("Product not found"));

            String productTitle = product.getName();
            productServiceImpl.deleteProduct(productId);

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
            Product product = productServiceImpl.getProductById(productId)
                    .orElseThrow(() -> new IllegalArgumentException("Product not found"));

            product.setActive(!product.isActive());
            productServiceImpl.saveProduct(product);

            String status = product.isActive() ? "activated" : "deactivated";
            redirectAttributes.addFlashAttribute("success", "Product '" + product.getName() + "' " + status + "!");
            log.info("Admin {} {} product: {}", user.getEmail(), status, product.getName());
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
            Product product = productServiceImpl.getProductById(productId)
                    .orElseThrow(() -> new IllegalArgumentException("Product not found"));

            ProductBulletPoint bulletPoint = new ProductBulletPoint(product, text, displayOrder);
            productBulletPointRepository.save(bulletPoint);

            redirectAttributes.addFlashAttribute("success", "Bullet point added to '" + product.getName() + "'!");
            log.info("Admin {} added bullet point to product: {}", user.getEmail(), product.getName());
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
        Product product = productServiceImpl.getProductById(id).orElse(null);
        if (product != null) {
            return product.getBulletPoints();
        }
        return new java.util.ArrayList<>();
    }

    /**
     * Subscription Plans Management Page - CRUD for subscription plans
     */
    @GetMapping("/subscription-plans")
    public String showPlansPage(HttpSession session, Model model) {
        if (!checkAdmin(session, model)) {
            return "redirect:/login";
        }

        User user = (User) session.getAttribute("loggedInUser");

        // Load all subscription plans (including inactive) from database
        List<Plan> plans = planServiceImpl.getAllPlans();
        model.addAttribute("plans", plans);
        model.addAttribute("planService", planServiceImpl); // For icon helper
        model.addAttribute("user", user);

        log.info("Admin {} viewing subscription plans management with {} plans", user.getEmail(), plans.size());
        return "admin/admin-subscription-plans";
    }

    /**
     * Create a new subscription plan
     */
    @PostMapping("/subscription-plans/create")
    public String createPlan(@RequestParam String title,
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
            Plan plan = new Plan(title, pricePerMonth, shortDescription);
            plan.setActive(active);
            plan.setDiscount(discount); planServiceImpl.savePlan(plan);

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
    public String updatePlan(@RequestParam Long planId,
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
            Plan plan = planServiceImpl.getPlanById(planId)
                    .orElseThrow(() -> new IllegalArgumentException("Subscription plan not found"));

            plan.setName(title);
            plan.setPrice(pricePerMonth);
            plan.setDescription(shortDescription);
            plan.setDiscount(discount);
            plan.setActive(active); planServiceImpl.savePlan(plan);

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
    public String deletePlan(@RequestParam Long planId,
                                        RedirectAttributes redirectAttributes,
                                        HttpSession session) {
        if (!checkAdmin(session, new ExtendedModelMap())) {
            return "redirect:/login";
        }

        User user = (User) session.getAttribute("loggedInUser");

        try {
            Plan plan = planServiceImpl.getPlanById(planId)
                    .orElseThrow(() -> new IllegalArgumentException("Subscription plan not found"));

            String planTitle = plan.getName(); planServiceImpl.deletePlan(planId);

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
    public String togglePlanActive(@RequestParam Long planId,
                                              RedirectAttributes redirectAttributes,
                                              HttpSession session) {
        if (!checkAdmin(session, new ExtendedModelMap())) {
            return "redirect:/login";
        }

        User user = (User) session.getAttribute("loggedInUser");

        try {
            Plan plan = planServiceImpl.getPlanById(planId)
                    .orElseThrow(() -> new IllegalArgumentException("Subscription plan not found"));

            plan.setActive(!plan.isActive()); planServiceImpl.savePlan(plan);

            String status = plan.isActive() ? "activated" : "deactivated";
            redirectAttributes.addFlashAttribute("success", "Subscription plan '" + plan.getName() + "' " + status + "!");
            log.info("Admin {} {} subscription plan: {}", user.getEmail(), status, plan.getName());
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
    public String duplicatePlan(@PathVariable Long id,
                                           HttpSession session,
                                           RedirectAttributes redirectAttributes) {
        if (!checkAdmin(session, new ExtendedModelMap())) {
            return "redirect:/login";
        }

        User user = (User) session.getAttribute("loggedInUser");

        try {
            Plan original = planServiceImpl.getPlanById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Subscription plan not found"));

            Plan duplicate = new Plan(
                original.getName() + " (Copy)",
                original.getPrice(),
                original.getDescription()
            );
            duplicate.setActive(original.isActive());
            duplicate.setDiscount(original.getDiscount()); planServiceImpl.savePlan(duplicate);

            redirectAttributes.addFlashAttribute("success", "Subscription plan '" + original.getName() + "' duplicated successfully!");
            log.info("Admin {} duplicated subscription plan: {}", user.getEmail(), original.getName());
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
    public String addPlanBulletPoint(@RequestParam Long planId,
                                                 @RequestParam String text,
                                                 @RequestParam(required = false, defaultValue = "0") Integer displayOrder,
                                                 RedirectAttributes redirectAttributes,
                                                 HttpSession session) {
        if (!checkAdmin(session, new ExtendedModelMap())) {
            return "redirect:/login";
        }

        User user = (User) session.getAttribute("loggedInUser");

        try {
            Plan plan = planServiceImpl.getPlanById(planId)
                    .orElseThrow(() -> new IllegalArgumentException("Subscription plan not found"));

            PlanBulletPoint bulletPoint = new PlanBulletPoint(plan, text, displayOrder); planBulletPointRepository.save(bulletPoint);

            redirectAttributes.addFlashAttribute("success", "Bullet point added to '" + plan.getName() + "'!");
            log.info("Admin {} added bullet point to subscription plan: {}", user.getEmail(), plan.getName());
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
    public String deletePlanBulletPoint(@RequestParam Long bulletPointId,
                                                    RedirectAttributes redirectAttributes,
                                                    HttpSession session) {
        if (!checkAdmin(session, new ExtendedModelMap())) {
            return "redirect:/login";
        }

        User user = (User) session.getAttribute("loggedInUser");

        try { planBulletPointRepository.deleteById(bulletPointId);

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
    public List<PlanBulletPoint> getPlanBulletPoints(@PathVariable Long id) {
        Plan plan = planServiceImpl.getPlanById(id).orElse(null);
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
     * Email Notifications Page
     */
    @GetMapping("/notifications")
    public String showNotificationsPage(HttpSession session, Model model) {
        if (!checkAdmin(session, model)) {
            return "redirect:/login";
        }

        log.info("Admin accessing notifications page");

        // Get count of users with email notifications enabled (excluding admins)
        List<UserSettings> usersWithNotifications = userSettingsRepository.findAllWithEmailNotificationsEnabled();
        long eligibleCount = usersWithNotifications.stream()
                .filter(us -> !"ADMIN".equalsIgnoreCase(us.getUser().getRole()))
                .count();

        model.addAttribute("totalUsers", eligibleCount);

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

        // Get all tickets from database
        List<SupportTicket> tickets = supportTicketRepository.findAllByOrderByCreatedAtDesc();
        model.addAttribute("tickets", tickets);

        // Get ticket counts by status
        long openCount = supportTicketRepository.countByStatus(TicketStatus.OPEN);
        long inProgressCount = supportTicketRepository.countByStatus(TicketStatus.IN_PROGRESS);
        model.addAttribute("openCount", openCount);
        model.addAttribute("inProgressCount", inProgressCount);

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

        // Get all feedback from database with users eagerly loaded
        List<Feedback> feedbacks = feedbackRepository.findAllWithUser();

        // Calculate statistics
        int totalFeedback = feedbacks.size();
        double avgRating = feedbacks.stream()
                .mapToInt(Feedback::getRating)
                .average()
                .orElse(0.0);

        // Count this month's feedback
        LocalDateTime startOfMonth = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        long thisMonthCount = feedbacks.stream()
                .filter(f -> f.getCreatedAt().isAfter(startOfMonth))
                .count();

        // Calculate positive percentage (rating >= 4)
        long positiveCount = feedbacks.stream()
                .filter(f -> f.getRating() >= 4)
                .count();
        int positivePercentage = totalFeedback > 0 ? (int) ((positiveCount * 100) / totalFeedback) : 0;

        model.addAttribute("feedbacks", feedbacks);
        model.addAttribute("totalFeedback", totalFeedback);
        model.addAttribute("avgRating", String.format("%.1f", avgRating));
        model.addAttribute("thisMonthCount", thisMonthCount);
        model.addAttribute("positivePercentage", positivePercentage);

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
            Product original = productServiceImpl.getProductById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Product not found"));

            Product duplicate = new Product(
                original.getName() + " (Copy)",
                original.getBasePrice(),
                original.getDescription()
            );
            duplicate.setActive(original.isActive());
            duplicate.setDiscount(original.getDiscount()); // Copy discount!

            productServiceImpl.saveProduct(duplicate);

            log.info("Admin {} duplicated product: {}", user.getEmail(), original.getName());
            redirectAttributes.addFlashAttribute("success", "Product '" + original.getName() + "' duplicated successfully!");
        } catch (Exception e) {
            log.error("Error duplicating product", e);
            redirectAttributes.addFlashAttribute("error", "Failed to duplicate product: " + e.getMessage());
        }

        return "redirect:/admin/products";
    }



    /**
     * Preview email - sends to Roometrix for review
     */
    @PostMapping("/notifications/preview")
    public String previewNotification(@RequestParam String recipientType,
                                      @RequestParam String subject,
                                      @RequestParam String message,
                                      HttpSession session,
                                      RedirectAttributes redirectAttributes) {
        if (!checkAdmin(session, new org.springframework.ui.ExtendedModelMap())) {
            return "redirect:/login";
        }

        try {
            // Send preview to Roometrix email
            String previewSubject = "[PREVIEW] " + subject;
            String previewMessage = "=== EMAIL PREVIEW ===\n" +
                    "Recipients: " + recipientType + "\n" +
                    "Subject: " + subject + "\n" +
                    "========================\n\n" + message;

            emailService.sendEmail("roometrixcompany@gmail.com", previewSubject, previewMessage);

            log.info("Admin sent preview email to Roometrix");
            redirectAttributes.addFlashAttribute("success", "Preview email sent to roometrixcompany@gmail.com");
        } catch (Exception e) {
            log.error("Failed to send preview email: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Failed to send preview: " + e.getMessage());
        }

        return "redirect:/admin/notifications";
    }

    /**
     * Send email notification to users with email notifications enabled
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

        // Get users with email notifications enabled
        List<UserSettings> usersWithNotifications = userSettingsRepository.findAllWithEmailNotificationsEnabled();

        int sentCount = 0;
        int skippedCount = 0;

        for (UserSettings userSettings : usersWithNotifications) {
            User recipient = userSettings.getUser();

            // Skip admin users
            if ("ADMIN".equalsIgnoreCase(recipient.getRole())) {
                skippedCount++;
                continue;
            }

            try {
                emailService.sendEmail(recipient.getEmail(), subject, message);
                sentCount++;
                log.debug("Sent notification to: {}", recipient.getEmail());
            } catch (Exception e) {
                log.error("Failed to send email to {}: {}", recipient.getEmail(), e.getMessage());
            }
        }

        log.info("Admin sent notification to {} users ({} skipped)", sentCount, skippedCount);
        redirectAttributes.addFlashAttribute("success", "Notification sent to " + sentCount + " users");

        return "redirect:/admin/notifications";
    }
}

