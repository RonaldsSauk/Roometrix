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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
    private final SubscriptionRepository subscriptionRepository;
    private final DeviceRepository deviceRepository;
    private final AlertRepository alertRepository;
    private final OfferRepository offerRepository;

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
                          FeedbackRepository feedbackRepository,
                          SubscriptionRepository subscriptionRepository,
                          DeviceRepository deviceRepository,
                          AlertRepository alertRepository,
                          OfferRepository offerRepository) {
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
        this.subscriptionRepository = subscriptionRepository;
        this.deviceRepository = deviceRepository;
        this.alertRepository = alertRepository;
        this.offerRepository = offerRepository;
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

        // Real data from database with safe fallbacks
        long totalProducts = safeCount(() -> productRepository.count());
        long activeProducts = safeCount(() -> (long) productRepository.findByActiveTrue().size());
        long totalPlans = safeCount(() -> planRepository.count());
        long activePlans = safeCount(() -> (long) planRepository.findByActiveTrue().size());
        long totalUsers = safeCount(() -> userRepository.countNonAdminUsers());

        // Offers table may not exist
        long activeOffers = safeCount(() -> (long) offerRepository.findByActiveTrue().size());

        // Support tickets counts
        long openTickets = safeCount(() -> supportTicketRepository.countByStatus(be.kdg.programming3.int3t15.domain.Enums.TicketStatus.OPEN));
        long inProgressTickets = safeCount(() -> supportTicketRepository.countByStatus(be.kdg.programming3.int3t15.domain.Enums.TicketStatus.IN_PROGRESS));

        // Alerts - table may not exist
        List<Alert> unresolvedAlerts = safeList(() -> alertRepository.findByResolvedFalse());
        long unresolvedAlertCount = unresolvedAlerts.size();

        // Devices status
        long totalDevices = safeCount(() -> deviceRepository.count());
        long onlineDevices = safeCount(() -> (long) deviceRepository.findByStatus("online").size());

        // Recent activity - last 5 support tickets
        List<SupportTicket> recentTickets = safeList(() -> supportTicketRepository.findAll(
            org.springframework.data.domain.PageRequest.of(0, 5,
                org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "createdAt"))
        ).getContent());

        // Recent feedback - last 5
        List<Feedback> recentFeedback = safeList(() -> feedbackRepository.findAllWithUser().stream()
            .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
            .limit(5)
            .collect(java.util.stream.Collectors.toList()));

        // New users today
        LocalDateTime startOfToday = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
        long newUsersToday = safeCount(() -> userRepository.countUsersCreatedAfter(startOfToday));

        // Active subscriptions
        long activeSubscriptions = safeCount(() -> subscriptionRepository.countActiveSubscriptions());
        long totalSubscriptions = safeCount(() -> subscriptionRepository.count());

        // ============ INCOME CALCULATIONS ============
        LocalDateTime startOfMonth = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime endOfMonth = startOfMonth.plusMonths(1);

        List<Subscription> allSubscriptions = safeList(() -> subscriptionRepository.findAll());
        List<Device> allDevices = safeList(() -> deviceRepository.findAll());

        java.math.BigDecimal subscriptionIncomeThisMonth = java.math.BigDecimal.ZERO;
        java.math.BigDecimal totalSubscriptionIncome = java.math.BigDecimal.ZERO;
        java.math.BigDecimal productIncomeThisMonth = java.math.BigDecimal.ZERO;
        java.math.BigDecimal totalProductIncome = java.math.BigDecimal.ZERO;

        for (Subscription sub : allSubscriptions) {
            if (sub.getPlan() != null && sub.getPlan().getPrice() != null) {
                java.math.BigDecimal planPrice = sub.getPlan().getPrice();
                if (sub.getPlan().getDiscount() != null && sub.getPlan().getDiscount().compareTo(java.math.BigDecimal.ZERO) > 0) {
                    planPrice = planPrice.multiply(java.math.BigDecimal.ONE.subtract(sub.getPlan().getDiscount()));
                }
                totalSubscriptionIncome = totalSubscriptionIncome.add(planPrice);
                if (sub.getCreatedAt() != null && sub.getCreatedAt().isAfter(startOfMonth) && sub.getCreatedAt().isBefore(endOfMonth)) {
                    subscriptionIncomeThisMonth = subscriptionIncomeThisMonth.add(planPrice);
                }
            }
        }

        for (Device device : allDevices) {
            if (device.getProduct() != null && device.getProduct().getBasePrice() != null) {
                java.math.BigDecimal productPrice = device.getProduct().getBasePrice();
                if (device.getProduct().getDiscount() != null && device.getProduct().getDiscount().compareTo(java.math.BigDecimal.ZERO) > 0) {
                    productPrice = productPrice.multiply(java.math.BigDecimal.ONE.subtract(device.getProduct().getDiscount()));
                }
                totalProductIncome = totalProductIncome.add(productPrice);
                if (device.getCreatedAt() != null && device.getCreatedAt().isAfter(startOfMonth) && device.getCreatedAt().isBefore(endOfMonth)) {
                    productIncomeThisMonth = productIncomeThisMonth.add(productPrice);
                }
            }
        }

        java.math.BigDecimal totalIncomeThisMonth = subscriptionIncomeThisMonth.add(productIncomeThisMonth);
        java.math.BigDecimal totalIncomeAllTime = totalSubscriptionIncome.add(totalProductIncome);

        // Income per month for chart (last 6 months)
        String[] monthNames = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        List<String> incomeMonths = new java.util.ArrayList<>();
        List<java.math.BigDecimal> subscriptionIncomePerMonth = new java.util.ArrayList<>();
        List<java.math.BigDecimal> productIncomePerMonth = new java.util.ArrayList<>();
        List<java.math.BigDecimal> totalIncomePerMonth = new java.util.ArrayList<>();

        for (int i = 5; i >= 0; i--) {
            LocalDateTime monthStart = LocalDateTime.now().minusMonths(i).withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
            LocalDateTime monthEnd = monthStart.plusMonths(1);
            incomeMonths.add(monthNames[monthStart.getMonthValue() - 1]);

            java.math.BigDecimal subIncome = java.math.BigDecimal.ZERO;
            for (Subscription sub : allSubscriptions) {
                if (sub.getCreatedAt() != null && sub.getPlan() != null && sub.getPlan().getPrice() != null &&
                    sub.getCreatedAt().isAfter(monthStart) && sub.getCreatedAt().isBefore(monthEnd)) {
                    java.math.BigDecimal price = sub.getPlan().getPrice();
                    if (sub.getPlan().getDiscount() != null && sub.getPlan().getDiscount().compareTo(java.math.BigDecimal.ZERO) > 0) {
                        price = price.multiply(java.math.BigDecimal.ONE.subtract(sub.getPlan().getDiscount()));
                    }
                    subIncome = subIncome.add(price);
                }
            }
            subscriptionIncomePerMonth.add(subIncome);

            java.math.BigDecimal prodIncome = java.math.BigDecimal.ZERO;
            for (Device device : allDevices) {
                if (device.getCreatedAt() != null && device.getProduct() != null && device.getProduct().getBasePrice() != null &&
                    device.getCreatedAt().isAfter(monthStart) && device.getCreatedAt().isBefore(monthEnd)) {
                    java.math.BigDecimal price = device.getProduct().getBasePrice();
                    if (device.getProduct().getDiscount() != null && device.getProduct().getDiscount().compareTo(java.math.BigDecimal.ZERO) > 0) {
                        price = price.multiply(java.math.BigDecimal.ONE.subtract(device.getProduct().getDiscount()));
                    }
                    prodIncome = prodIncome.add(price);
                }
            }
            productIncomePerMonth.add(prodIncome);
            totalIncomePerMonth.add(subIncome.add(prodIncome));
        }

        model.addAttribute("totalProducts", totalProducts);
        model.addAttribute("activeProducts", activeProducts);
        model.addAttribute("totalPlans", totalPlans);
        model.addAttribute("activePlans", activePlans);
        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("activeOffers", activeOffers);
        model.addAttribute("openTickets", openTickets);
        model.addAttribute("inProgressTickets", inProgressTickets);
        model.addAttribute("unresolvedAlertCount", unresolvedAlertCount);
        model.addAttribute("unresolvedAlerts", unresolvedAlerts.stream().limit(5).collect(java.util.stream.Collectors.toList()));
        model.addAttribute("totalDevices", totalDevices);
        model.addAttribute("onlineDevices", onlineDevices);
        model.addAttribute("recentTickets", recentTickets);
        model.addAttribute("recentFeedback", recentFeedback);
        model.addAttribute("newUsersToday", newUsersToday);
        model.addAttribute("activeSubscriptions", activeSubscriptions);
        model.addAttribute("totalSubscriptions", totalSubscriptions);

        // Income data
        model.addAttribute("subscriptionIncomeThisMonth", subscriptionIncomeThisMonth);
        model.addAttribute("productIncomeThisMonth", productIncomeThisMonth);
        model.addAttribute("totalIncomeThisMonth", totalIncomeThisMonth);
        model.addAttribute("totalIncomeAllTime", totalIncomeAllTime);
        model.addAttribute("incomeMonths", incomeMonths);
        model.addAttribute("subscriptionIncomePerMonth", subscriptionIncomePerMonth);
        model.addAttribute("productIncomePerMonth", productIncomePerMonth);
        model.addAttribute("totalIncomePerMonth", totalIncomePerMonth);

        return "admin/admin-dashboard";
    }

    /**
     * Safe count helper - returns 0 if table doesn't exist or query fails
     */
    private long safeCount(java.util.function.Supplier<Long> supplier) {
        try {
            return supplier.get();
        } catch (Exception e) {
            log.warn("Failed to get count: {}", e.getMessage());
            return 0;
        }
    }

    /**
     * Safe list helper - returns empty list if table doesn't exist or query fails
     */
    private <T> List<T> safeList(java.util.function.Supplier<List<T>> supplier) {
        try {
            return supplier.get();
        } catch (Exception e) {
            log.warn("Failed to get list: {}", e.getMessage());
            return new java.util.ArrayList<>();
        }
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
     * Add bullet point to product (AJAX)
     */
    @PostMapping("/products/bullet-points/add")
    @ResponseBody
    public Map<String, Object> addProductBulletPoint(@RequestBody Map<String, Object> payload,
                                                      HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        if (!checkAdmin(session, new ExtendedModelMap())) {
            response.put("success", false);
            response.put("message", "Unauthorized");
            return response;
        }

        User user = (User) session.getAttribute("loggedInUser");

        try {
            Long productId = Long.valueOf(payload.get("entityId").toString());
            String text = payload.get("text").toString();
            Integer displayOrder = payload.get("displayOrder") != null
                ? Integer.valueOf(payload.get("displayOrder").toString()) : 0;

            Product product = productServiceImpl.getProductById(productId)
                    .orElseThrow(() -> new IllegalArgumentException("Product not found"));

            ProductBulletPoint bulletPoint = new ProductBulletPoint(product, text, displayOrder);
            ProductBulletPoint saved = productBulletPointRepository.save(bulletPoint);

            response.put("success", true);
            response.put("bulletPointId", saved.getId());
            response.put("message", "Bullet point added successfully");
            log.info("Admin {} added bullet point to product: {}", user.getEmail(), product.getName());
        } catch (Exception e) {
            log.error("Error adding bullet point", e);
            response.put("success", false);
            response.put("message", "Failed to add bullet point: " + e.getMessage());
        }

        return response;
    }

    /**
     * Delete bullet point from product (AJAX)
     */
    @PostMapping("/products/bullet-points/delete")
    @ResponseBody
    public Map<String, Object> deleteProductBulletPoint(@RequestBody Map<String, Object> payload,
                                                         HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        if (!checkAdmin(session, new ExtendedModelMap())) {
            response.put("success", false);
            response.put("message", "Unauthorized");
            return response;
        }

        User user = (User) session.getAttribute("loggedInUser");

        try {
            Long bulletPointId = Long.valueOf(payload.get("bulletPointId").toString());
            productBulletPointRepository.deleteById(bulletPointId);

            response.put("success", true);
            response.put("message", "Bullet point deleted successfully");
            log.info("Admin {} deleted product bullet point: {}", user.getEmail(), bulletPointId);
        } catch (Exception e) {
            log.error("Error deleting bullet point", e);
            response.put("success", false);
            response.put("message", "Failed to delete bullet point: " + e.getMessage());
        }

        return response;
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
     * Update bullet point order for a product (for drag-and-drop)
     */
    @PostMapping("/products/bullet-points/reorder")
    @ResponseBody
    public Map<String, Object> reorderProductBulletPoints(@RequestBody Map<String, Object> payload,
                                                           HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        if (!checkAdmin(session, new org.springframework.ui.ExtendedModelMap())) {
            response.put("success", false);
            response.put("message", "Unauthorized");
            return response;
        }

        try {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> orderedItems = (List<Map<String, Object>>) payload.get("items");

            for (Map<String, Object> item : orderedItems) {
                Long bulletPointId = Long.valueOf(item.get("id").toString());
                Integer newOrder = Integer.valueOf(item.get("order").toString());

                productBulletPointRepository.findById(bulletPointId).ifPresent(bp -> {
                    bp.setDisplayOrder(newOrder);
                    productBulletPointRepository.save(bp);
                });
            }

            response.put("success", true);
            response.put("message", "Order updated successfully");
        } catch (Exception e) {
            log.error("Error reordering bullet points", e);
            response.put("success", false);
            response.put("message", "Failed to update order: " + e.getMessage());
        }

        return response;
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
            duplicate.setDiscount(original.getDiscount());
            duplicate.setMaxDevices(original.getMaxDevices());
            duplicate.setDurationMonths(original.getDurationMonths());

            // Save duplicate first to get an ID
            Plan savedDuplicate = planServiceImpl.savePlan(duplicate);

            // Copy bullet points
            if (original.getBulletPoints() != null && !original.getBulletPoints().isEmpty()) {
                for (PlanBulletPoint bp : original.getBulletPoints()) {
                    PlanBulletPoint newBp = new PlanBulletPoint(savedDuplicate, bp.getText(), bp.getDisplayOrder());
                    planBulletPointRepository.save(newBp);
                }
            }

            redirectAttributes.addFlashAttribute("success", "Subscription plan '" + original.getName() + "' duplicated successfully!");
            log.info("Admin {} duplicated subscription plan: {}", user.getEmail(), original.getName());
        } catch (Exception e) {
            log.error("Error duplicating subscription plan", e);
            redirectAttributes.addFlashAttribute("error", "Failed to duplicate subscription plan: " + e.getMessage());
        }

        return "redirect:/admin/subscription-plans";
    }

    /**
     * Add bullet point to subscription plan (AJAX)
     */
    @PostMapping("/subscription-plans/bullet-points/add")
    @ResponseBody
    public Map<String, Object> addPlanBulletPoint(@RequestBody Map<String, Object> payload,
                                                   HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        if (!checkAdmin(session, new ExtendedModelMap())) {
            response.put("success", false);
            response.put("message", "Unauthorized");
            return response;
        }

        User user = (User) session.getAttribute("loggedInUser");

        try {
            Long planId = Long.valueOf(payload.get("entityId").toString());
            String text = payload.get("text").toString();
            Integer displayOrder = payload.get("displayOrder") != null
                ? Integer.valueOf(payload.get("displayOrder").toString()) : 0;

            Plan plan = planServiceImpl.getPlanById(planId)
                    .orElseThrow(() -> new IllegalArgumentException("Subscription plan not found"));

            PlanBulletPoint bulletPoint = new PlanBulletPoint(plan, text, displayOrder);
            PlanBulletPoint saved = planBulletPointRepository.save(bulletPoint);

            response.put("success", true);
            response.put("bulletPointId", saved.getId());
            response.put("message", "Bullet point added successfully");
            log.info("Admin {} added bullet point to subscription plan: {}", user.getEmail(), plan.getName());
        } catch (Exception e) {
            log.error("Error adding bullet point to subscription plan", e);
            response.put("success", false);
            response.put("message", "Failed to add bullet point: " + e.getMessage());
        }

        return response;
    }

    /**
     * Delete bullet point from subscription plan (AJAX)
     */
    @PostMapping("/subscription-plans/bullet-points/delete")
    @ResponseBody
    public Map<String, Object> deletePlanBulletPoint(@RequestBody Map<String, Object> payload,
                                                      HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        if (!checkAdmin(session, new ExtendedModelMap())) {
            response.put("success", false);
            response.put("message", "Unauthorized");
            return response;
        }

        User user = (User) session.getAttribute("loggedInUser");

        try {
            Long bulletPointId = Long.valueOf(payload.get("bulletPointId").toString());
            planBulletPointRepository.deleteById(bulletPointId);

            response.put("success", true);
            response.put("message", "Bullet point deleted successfully");
            log.info("Admin {} deleted subscription plan bullet point: {}", user.getEmail(), bulletPointId);
        } catch (Exception e) {
            log.error("Error deleting bullet point from subscription plan", e);
            response.put("success", false);
            response.put("message", "Failed to delete bullet point: " + e.getMessage());
        }

        return response;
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
     * Update bullet point order for a subscription plan (for drag-and-drop)
     */
    @PostMapping("/subscription-plans/bullet-points/reorder")
    @ResponseBody
    public Map<String, Object> reorderPlanBulletPoints(@RequestBody Map<String, Object> payload,
                                                        HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        if (!checkAdmin(session, new org.springframework.ui.ExtendedModelMap())) {
            response.put("success", false);
            response.put("message", "Unauthorized");
            return response;
        }

        try {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> orderedItems = (List<Map<String, Object>>) payload.get("items");

            for (Map<String, Object> item : orderedItems) {
                Long bulletPointId = Long.valueOf(item.get("id").toString());
                Integer newOrder = Integer.valueOf(item.get("order").toString());

                planBulletPointRepository.findById(bulletPointId).ifPresent(bp -> {
                    bp.setDisplayOrder(newOrder);
                    planBulletPointRepository.save(bp);
                });
            }

            response.put("success", true);
            response.put("message", "Order updated successfully");
        } catch (Exception e) {
            log.error("Error reordering plan bullet points", e);
            response.put("success", false);
            response.put("message", "Failed to update order: " + e.getMessage());
        }

        return response;
    }

    /**
     * Product & Plan Popularity Analytics Page
     */
    @GetMapping("/analytics")
    public String showAnalyticsPage(HttpSession session, Model model) {
        if (!checkAdmin(session, model)) {
            return "redirect:/login";
        }

        log.info("Admin accessing plan/product popularity analytics page");

        // Get all plans with subscription counts
        List<Plan> allPlans = safeList(() -> planRepository.findAll());
        List<Subscription> allSubscriptions = safeList(() -> subscriptionRepository.findAll());
        List<Product> allProducts = safeList(() -> productRepository.findAll());
        List<Device> allDevices = safeList(() -> deviceRepository.findAll());

        // Build plan statistics
        List<java.util.Map<String, Object>> planStats = new java.util.ArrayList<>();
        List<String> planNames = new java.util.ArrayList<>();
        List<Long> planSubscriberCounts = new java.util.ArrayList<>();
        List<java.math.BigDecimal> planRevenues = new java.util.ArrayList<>();

        for (Plan plan : allPlans) {
            java.util.Map<String, Object> stat = new java.util.HashMap<>();
            stat.put("id", plan.getId());
            stat.put("name", plan.getName());
            stat.put("price", plan.getPrice());
            stat.put("active", plan.isActive());

            // Count subscriptions for this plan
            long subCount = allSubscriptions.stream()
                .filter(s -> s.getPlan() != null && s.getPlan().getId().equals(plan.getId()))
                .count();
            stat.put("subscriberCount", subCount);

            // Count active subscriptions
            long activeCount = allSubscriptions.stream()
                .filter(s -> s.getPlan() != null && s.getPlan().getId().equals(plan.getId())
                    && s.getStatus() != null && s.getStatus().name().equals("ACTIVE"))
                .count();
            stat.put("activeCount", activeCount);

            // Calculate revenue from this plan
            java.math.BigDecimal revenue = java.math.BigDecimal.ZERO;
            for (Subscription sub : allSubscriptions) {
                if (sub.getPlan() != null && sub.getPlan().getId().equals(plan.getId()) && plan.getPrice() != null) {
                    java.math.BigDecimal price = plan.getPrice();
                    if (plan.getDiscount() != null && plan.getDiscount().compareTo(java.math.BigDecimal.ZERO) > 0) {
                        price = price.multiply(java.math.BigDecimal.ONE.subtract(plan.getDiscount()));
                    }
                    revenue = revenue.add(price);
                }
            }
            stat.put("revenue", revenue);

            planStats.add(stat);
            planNames.add(plan.getName());
            planSubscriberCounts.add(subCount);
            planRevenues.add(revenue);
        }

        // Sort by subscriber count descending
        planStats.sort((a, b) -> Long.compare((Long) b.get("subscriberCount"), (Long) a.get("subscriberCount")));

        // Build product statistics
        List<java.util.Map<String, Object>> productStats = new java.util.ArrayList<>();
        List<String> productNames = new java.util.ArrayList<>();
        List<Long> productSoldCounts = new java.util.ArrayList<>();
        List<java.math.BigDecimal> productRevenues = new java.util.ArrayList<>();

        for (Product product : allProducts) {
            java.util.Map<String, Object> stat = new java.util.HashMap<>();
            stat.put("id", product.getId());
            stat.put("name", product.getName());
            stat.put("price", product.getBasePrice());
            stat.put("active", product.isActive());

            // Count devices sold for this product
            long soldCount = allDevices.stream()
                .filter(d -> d.getProduct() != null && d.getProduct().getId().equals(product.getId()))
                .count();
            stat.put("soldCount", soldCount);

            // Calculate revenue from this product
            java.math.BigDecimal revenue = java.math.BigDecimal.ZERO;
            for (Device device : allDevices) {
                if (device.getProduct() != null && device.getProduct().getId().equals(product.getId()) && product.getBasePrice() != null) {
                    java.math.BigDecimal price = product.getBasePrice();
                    if (product.getDiscount() != null && product.getDiscount().compareTo(java.math.BigDecimal.ZERO) > 0) {
                        price = price.multiply(java.math.BigDecimal.ONE.subtract(product.getDiscount()));
                    }
                    revenue = revenue.add(price);
                }
            }
            stat.put("revenue", revenue);

            productStats.add(stat);
            productNames.add(product.getName() != null ? product.getName() : "Unknown");
            productSoldCounts.add(soldCount);
            productRevenues.add(revenue);
        }

        // Sort by sold count descending
        productStats.sort((a, b) -> Long.compare((Long) b.get("soldCount"), (Long) a.get("soldCount")));

        // Summary stats
        long totalPlanSubscriptions = allSubscriptions.size();
        long totalProductsSold = allDevices.stream().filter(d -> d.getProduct() != null).count();

        java.math.BigDecimal totalPlanRevenue = planRevenues.stream()
            .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
        java.math.BigDecimal totalProductRevenue = productRevenues.stream()
            .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);

        // Add to model
        model.addAttribute("planStats", planStats);
        model.addAttribute("productStats", productStats);
        model.addAttribute("totalPlans", allPlans.size());
        model.addAttribute("totalProducts", allProducts.size());
        model.addAttribute("totalPlanSubscriptions", totalPlanSubscriptions);
        model.addAttribute("totalProductsSold", totalProductsSold);
        model.addAttribute("totalPlanRevenue", totalPlanRevenue);
        model.addAttribute("totalProductRevenue", totalProductRevenue);

        // Chart data
        model.addAttribute("planNames", planNames);
        model.addAttribute("planSubscriberCounts", planSubscriberCounts);
        model.addAttribute("planRevenues", planRevenues);
        model.addAttribute("productNames", productNames);
        model.addAttribute("productSoldCounts", productSoldCounts);
        model.addAttribute("productRevenues", productRevenues);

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

       // Get total registered users (excluding admins)
        long totalUsers = safeCount(() -> userRepository.countNonAdminUsers());

        // Get count of users with email notifications enabled (excluding admins)
        List<UserSettings> usersWithNotifications = userSettingsRepository.findAllWithEmailNotificationsEnabled();
        long usersWithNotificationsEnabled = usersWithNotifications.stream()
                .filter(us -> us.getUser() != null && !"ADMIN".equalsIgnoreCase(us.getUser().getRole()))
                .count();

        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("usersWithNotificationsEnabled", usersWithNotificationsEnabled);

        return "admin/admin-notifications";
    }


    /**
     * Support Tickets Page with pagination
     */
    @GetMapping("/support-tickets")
    public String showSupportTicketsPage(HttpSession session, Model model,
                                         @RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "10") int size,
                                         @RequestParam(required = false) String status) {
        if (!checkAdmin(session, model)) {
            return "redirect:/login";
        }

        log.info("Admin accessing support tickets page (page={}, size={}, status={})", page, size, status);

        // Get all tickets from database
        List<SupportTicket> allTickets = supportTicketRepository.findAllByOrderByCreatedAtDesc();

        // Filter by status if specified
        List<SupportTicket> filteredTickets;
        if (status != null && !status.isEmpty() && !status.equals("all")) {
            try {
                TicketStatus ticketStatus = TicketStatus.valueOf(status.toUpperCase());
                filteredTickets = allTickets.stream()
                        .filter(t -> t.getStatus() == ticketStatus)
                        .collect(java.util.stream.Collectors.toList());
            } catch (IllegalArgumentException e) {
                filteredTickets = allTickets;
            }
        } else {
            filteredTickets = allTickets;
        }

        // Manual pagination
        int totalItems = filteredTickets.size();
        int totalPages = (int) Math.ceil((double) totalItems / size);
        int start = page * size;
        int end = Math.min(start + size, totalItems);

        List<SupportTicket> pagedTickets = start < totalItems
                ? filteredTickets.subList(start, end)
                : new java.util.ArrayList<>();

        model.addAttribute("tickets", pagedTickets);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalItems", totalItems);
        model.addAttribute("pageSize", size);
        model.addAttribute("currentStatus", status != null ? status : "all");

        // Get ticket counts by status
        long openCount = supportTicketRepository.countByStatus(TicketStatus.OPEN);
        long inProgressCount = supportTicketRepository.countByStatus(TicketStatus.IN_PROGRESS);
        long resolvedCount = supportTicketRepository.countByStatus(TicketStatus.RESOLVED);
        model.addAttribute("openCount", openCount);
        model.addAttribute("inProgressCount", inProgressCount);
        model.addAttribute("resolvedCount", resolvedCount);

        return "admin/admin-support-tickets";
    }

    /**
     * Update ticket status
     */
    @PostMapping("/support-tickets/{id}/status")
    public String updateTicketStatus(@PathVariable Long id,
                                     @RequestParam String status,
                                     HttpSession session,
                                     RedirectAttributes redirectAttributes) {
        if (!checkAdmin(session, new ExtendedModelMap())) {
            return "redirect:/login";
        }

        User admin = (User) session.getAttribute("loggedInUser");

        try {
            SupportTicket ticket = supportTicketRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Ticket not found"));

            TicketStatus newStatus = TicketStatus.valueOf(status.toUpperCase());
            ticket.setStatus(newStatus);
            supportTicketRepository.save(ticket);

            log.info("Admin {} updated ticket {} status to {}", admin.getEmail(), id, newStatus);
            redirectAttributes.addFlashAttribute("success", "Ticket #" + id + " status updated to " + newStatus);
        } catch (Exception e) {
            log.error("Error updating ticket status", e);
            redirectAttributes.addFlashAttribute("error", "Failed to update ticket status: " + e.getMessage());
        }

        return "redirect:/admin/support-tickets";
    }

    /**
     * Send email response to ticket user
     */
    @PostMapping("/support-tickets/{id}/respond")
    public String respondToTicket(@PathVariable Long id,
                                  @RequestParam String responseMessage,
                                  @RequestParam(required = false, defaultValue = "false") boolean markResolved,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {
        if (!checkAdmin(session, new ExtendedModelMap())) {
            return "redirect:/login";
        }

        User admin = (User) session.getAttribute("loggedInUser");

        try {
            SupportTicket ticket = supportTicketRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Ticket not found"));

            // Send email to the user
            String subject = "Re: " + ticket.getSubject() + " [Ticket #" + id + "]";
            String emailBody = "Dear Customer,\n\n" +
                    "Thank you for contacting Roometrix Support regarding your ticket:\n\n" +
                    "Subject: " + ticket.getSubject() + "\n" +
                    "Your message: " + ticket.getDescription() + "\n\n" +
                    "--- Our Response ---\n\n" +
                    responseMessage + "\n\n" +
                    "---\n\n" +
                    "If you have any further questions, please don't hesitate to contact us.\n\n" +
                    "Best regards,\n" +
                    "Roometrix Support Team";

            emailService.sendEmail(ticket.getUserEmail(), subject, emailBody);

            // Update ticket status
            if (markResolved) {
                ticket.setStatus(TicketStatus.RESOLVED);
            } else if (ticket.getStatus() == TicketStatus.OPEN) {
                ticket.setStatus(TicketStatus.IN_PROGRESS);
            }
            supportTicketRepository.save(ticket);

            log.info("Admin {} responded to ticket {} (resolved: {})", admin.getEmail(), id, markResolved);
            redirectAttributes.addFlashAttribute("success", "Response sent to " + ticket.getUserEmail() +
                    (markResolved ? " and ticket marked as resolved" : ""));
        } catch (Exception e) {
            log.error("Error responding to ticket", e);
            redirectAttributes.addFlashAttribute("error", "Failed to send response: " + e.getMessage());
        }

        return "redirect:/admin/support-tickets";
    }

    /**
     * Get ticket details (for AJAX)
     */
    @GetMapping("/support-tickets/{id}")
    @ResponseBody
    public java.util.Map<String, Object> getTicketDetails(@PathVariable Long id, HttpSession session) {
        java.util.Map<String, Object> response = new java.util.HashMap<>();

        User admin = (User) session.getAttribute("loggedInUser");
        if (admin == null || !"ADMIN".equalsIgnoreCase(admin.getRole())) {
            response.put("error", "Unauthorized");
            return response;
        }

        try {
            SupportTicket ticket = supportTicketRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Ticket not found"));

            response.put("id", ticket.getId());
            response.put("subject", ticket.getSubject());
            response.put("description", ticket.getDescription());
            response.put("status", ticket.getStatus().name());
            response.put("userEmail", ticket.getUserEmail());
            response.put("createdAt", ticket.getCreatedAt().toString());
            response.put("updatedAt", ticket.getUpdatedAt() != null ? ticket.getUpdatedAt().toString() : null);
        } catch (Exception e) {
            response.put("error", e.getMessage());
        }

        return response;
    }

    /**
     * Feedback Page with pagination
     */
    @GetMapping("/feedback")
    public String showFeedbackPage(HttpSession session, Model model,
                                   @RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "10") int size) {
        if (!checkAdmin(session, model)) {
            return "redirect:/login";
        }

        log.info("Admin accessing feedback page (page={}, size={})", page, size);

        // Get all feedback from database with users eagerly loaded
        List<Feedback> allFeedbacks = feedbackRepository.findAllWithUser();

        // Calculate statistics (on all data)
        int totalFeedback = allFeedbacks.size();
        double avgRating = allFeedbacks.stream()
                .mapToInt(Feedback::getRating)
                .average()
                .orElse(0.0);

        // Count this month's feedback
        LocalDateTime startOfMonth = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        long thisMonthCount = allFeedbacks.stream()
                .filter(f -> f.getCreatedAt().isAfter(startOfMonth))
                .count();

        // Calculate positive percentage (rating >= 4)
        long positiveCount = allFeedbacks.stream()
                .filter(f -> f.getRating() >= 4)
                .count();
        int positivePercentage = totalFeedback > 0 ? (int) ((positiveCount * 100) / totalFeedback) : 0;

        // Manual pagination
        int totalPages = (int) Math.ceil((double) totalFeedback / size);
        int start = page * size;
        int end = Math.min(start + size, totalFeedback);

        List<Feedback> pagedFeedbacks = start < totalFeedback
                ? allFeedbacks.subList(start, end)
                : new java.util.ArrayList<>();

        model.addAttribute("feedbacks", pagedFeedbacks);
        model.addAttribute("totalFeedback", totalFeedback);
        model.addAttribute("avgRating", String.format("%.1f", avgRating));
        model.addAttribute("thisMonthCount", thisMonthCount);
        model.addAttribute("positivePercentage", positivePercentage);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("pageSize", size);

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
            duplicate.setDeviceCount(original.getDeviceCount());

            // Save duplicate first to get an ID
            Product savedDuplicate = productServiceImpl.saveProduct(duplicate);

            // Copy bullet points
            if (original.getBulletPoints() != null && !original.getBulletPoints().isEmpty()) {
                for (ProductBulletPoint bp : original.getBulletPoints()) {
                    ProductBulletPoint newBp = new ProductBulletPoint(savedDuplicate, bp.getText(), bp.getDisplayOrder());
                    productBulletPointRepository.save(newBp);
                }
            }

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

