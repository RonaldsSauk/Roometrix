package be.kdg.programming3.int3t15.presentation.admin;

import be.kdg.programming3.int3t15.domain.*;
import be.kdg.programming3.int3t15.repository.*;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controller for admin dashboard and analytics pages.
 * Handles overview statistics and business intelligence features.
 *
 */
@Controller
@Slf4j
@RequestMapping("/admin")
public class AdminDashboardController extends AdminBaseController {

    private final ProductRepository productRepository;
    private final PlanRepository planRepository;
    private final UserRepository userRepository;
    private final SupportTicketRepository supportTicketRepository;
    private final FeedbackRepository feedbackRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final DeviceRepository deviceRepository;
    private final AlertRepository alertRepository;
    private final OfferRepository offerRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    public AdminDashboardController(ProductRepository productRepository,
                                    PlanRepository planRepository,
                                    UserRepository userRepository,
                                    SupportTicketRepository supportTicketRepository,
                                    FeedbackRepository feedbackRepository,
                                    SubscriptionRepository subscriptionRepository,
                                    DeviceRepository deviceRepository,
                                    AlertRepository alertRepository,
                                    OfferRepository offerRepository,
                                    OrderRepository orderRepository,
                                    OrderItemRepository orderItemRepository) {
        this.productRepository = productRepository;
        this.planRepository = planRepository;
        this.userRepository = userRepository;
        this.supportTicketRepository = supportTicketRepository;
        this.feedbackRepository = feedbackRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.deviceRepository = deviceRepository;
        this.alertRepository = alertRepository;
        this.offerRepository = offerRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
    }

    /**
     * Admin Dashboard - Overview with statistics and recent activity.
     */
    @GetMapping("/dashboard")
    public String showAdminDashboard(HttpSession session, Model model) {
        if (!checkAdmin(session, model)) {
            return "redirect:/login";
        }

        log.info("Admin accessing dashboard");

        // Real data from database with safe fallbacks
        long totalProducts = safeCount(productRepository::count);
        long activeProducts = safeCount(() -> (long) productRepository.findByActiveTrue().size());
        long totalPlans = safeCount(planRepository::count);
        long activePlans = safeCount(() -> (long) planRepository.findByActiveTrue().size());
        long totalUsers = safeCount(userRepository::countNonAdminUsers);

        // Offers table may not exist
        long activeOffers = safeCount(() -> (long) offerRepository.findByActiveTrue().size());

        // Support tickets counts
        long openTickets = safeCount(() -> supportTicketRepository.countByStatus(be.kdg.programming3.int3t15.domain.Enums.TicketStatus.OPEN));
        long inProgressTickets = safeCount(() -> supportTicketRepository.countByStatus(be.kdg.programming3.int3t15.domain.Enums.TicketStatus.IN_PROGRESS));

        // Alerts - table may not exist
        List<Alert> unresolvedAlerts = safeList(alertRepository::findByResolvedFalse);
        long unresolvedAlertCount = unresolvedAlerts.size();

        // Devices status
        long totalDevices = safeCount(deviceRepository::count);
        long onlineDevices = safeCount(() -> (long) deviceRepository.findByStatus("online").size());

        // Recent activity - last 5 support tickets
        List<SupportTicket> recentTickets = safeList(() -> supportTicketRepository.findAll(
            PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "createdAt"))
        ).getContent());

        // Recent feedback - last 5
        List<Feedback> recentFeedback = safeList(() -> feedbackRepository.findAllWithUser().stream()
            .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
            .limit(5)
            .collect(Collectors.toList()));

        // New users today
        LocalDateTime startOfToday = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
        long newUsersToday = safeCount(() -> userRepository.countUsersCreatedAfter(startOfToday));

        // Active subscriptions
        long activeSubscriptions = safeCount(subscriptionRepository::countActiveSubscriptions);
        long totalSubscriptions = safeCount(subscriptionRepository::count);

        // Calculate income data
        IncomeData incomeData = calculateIncomeData();

        // Add all attributes to model
        model.addAttribute("totalProducts", totalProducts);
        model.addAttribute("activeProducts", activeProducts);
        model.addAttribute("totalPlans", totalPlans);
        model.addAttribute("activePlans", activePlans);
        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("activeOffers", activeOffers);
        model.addAttribute("openTickets", openTickets);
        model.addAttribute("inProgressTickets", inProgressTickets);
        model.addAttribute("unresolvedAlertCount", unresolvedAlertCount);
        model.addAttribute("unresolvedAlerts", unresolvedAlerts.stream().limit(5).collect(Collectors.toList()));
        model.addAttribute("totalDevices", totalDevices);
        model.addAttribute("onlineDevices", onlineDevices);
        model.addAttribute("recentTickets", recentTickets);
        model.addAttribute("recentFeedback", recentFeedback);
        model.addAttribute("newUsersToday", newUsersToday);
        model.addAttribute("activeSubscriptions", activeSubscriptions);
        model.addAttribute("totalSubscriptions", totalSubscriptions);

        // Income data
        model.addAttribute("subscriptionIncomeThisMonth", incomeData.subscriptionIncomeThisMonth);
        model.addAttribute("productIncomeThisMonth", incomeData.productIncomeThisMonth);
        model.addAttribute("totalIncomeThisMonth", incomeData.totalIncomeThisMonth);
        model.addAttribute("totalIncomeAllTime", incomeData.totalIncomeAllTime);
        model.addAttribute("incomeMonths", incomeData.incomeMonths);
        model.addAttribute("subscriptionIncomePerMonth", incomeData.subscriptionIncomePerMonth);
        model.addAttribute("productIncomePerMonth", incomeData.productIncomePerMonth);
        model.addAttribute("totalIncomePerMonth", incomeData.totalIncomePerMonth);

        return "admin/admin-dashboard";
    }

    /**
     * Product & Plan Popularity Analytics Page.
     */
    @GetMapping("/analytics")
    public String showAnalyticsPage(HttpSession session, Model model) {
        if (!checkAdmin(session, model)) {
            return "redirect:/login";
        }

        log.info("Admin accessing plan/product popularity analytics page");

        // Get all plans and products
        List<Plan> allPlans = safeList(planRepository::findAll);
        List<Product> allProducts = safeList(productRepository::findAll);

        // Check if we have orders data
        long orderCount = safeCount(orderRepository::count);
        boolean useOrdersData = orderCount > 0;

        // Build plan statistics
        List<Map<String, Object>> planStats = new ArrayList<>();
        List<String> planNames = new ArrayList<>();
        List<Long> planSubscriberCounts = new ArrayList<>();
        List<BigDecimal> planRevenues = new ArrayList<>();

        for (Plan plan : allPlans) {
            Map<String, Object> stat = new HashMap<>();
            stat.put("id", plan.getId());
            stat.put("name", plan.getName());
            stat.put("price", plan.getPrice());
            stat.put("active", plan.isActive());

            long subCount;
            BigDecimal revenue;

            if (useOrdersData) {
                // Use order_items for accurate data
                subCount = safeCount(() -> orderItemRepository.countSubscriptionsByPlanId(plan.getId()));
                revenue = safeGetRevenue(() -> orderItemRepository.getRevenueByPlanId(plan.getId()));
            } else {
                // Legacy: count from subscriptions table
                List<Subscription> allSubscriptions = safeList(subscriptionRepository::findAll);
                subCount = allSubscriptions.stream()
                    .filter(s -> s.getPlan() != null && s.getPlan().getId().equals(plan.getId()))
                    .count();
                revenue = calculatePlanRevenue(plan, allSubscriptions);
            }

            stat.put("subscriberCount", subCount);
            stat.put("revenue", revenue);

            // Active subscriptions (always from subscriptions table for current status)
            List<Subscription> allSubscriptions = safeList(subscriptionRepository::findAll);
            long activeCount = allSubscriptions.stream()
                .filter(s -> s.getPlan() != null && s.getPlan().getId().equals(plan.getId())
                    && s.getStatus() != null && s.getStatus().name().equals("ACTIVE"))
                .count();
            stat.put("activeCount", activeCount);

            planStats.add(stat);
            planNames.add(plan.getName());
            planSubscriberCounts.add(subCount);
            planRevenues.add(revenue);
        }

        planStats.sort((a, b) -> Long.compare((Long) b.get("subscriberCount"), (Long) a.get("subscriberCount")));

        // Build product statistics
        List<Map<String, Object>> productStats = new ArrayList<>();
        List<String> productNames = new ArrayList<>();
        List<Long> productSoldCounts = new ArrayList<>();
        List<BigDecimal> productRevenues = new ArrayList<>();

        for (Product product : allProducts) {
            Map<String, Object> stat = new HashMap<>();
            stat.put("id", product.getId());
            stat.put("name", product.getName());
            stat.put("price", product.getBasePrice());
            stat.put("active", product.isActive());

            long soldCount;
            BigDecimal revenue;

            if (useOrdersData) {
                // Use order_items for accurate data (sum of quantities)
                soldCount = safeCount(() -> orderItemRepository.countQuantitySoldByProductId(product.getId()));
                revenue = safeGetRevenue(() -> orderItemRepository.getRevenueByProductId(product.getId()));
            } else {
                // Legacy: count from devices table
                List<Device> allDevices = safeList(deviceRepository::findAll);
                soldCount = allDevices.stream()
                    .filter(d -> d.getProduct() != null && d.getProduct().getId().equals(product.getId()))
                    .count();
                revenue = calculateProductRevenue(product, allDevices);
            }

            stat.put("soldCount", soldCount);
            stat.put("revenue", revenue);

            productStats.add(stat);
            productNames.add(product.getName() != null ? product.getName() : "Unknown");
            productSoldCounts.add(soldCount);
            productRevenues.add(revenue);
        }

        productStats.sort((a, b) -> Long.compare((Long) b.get("soldCount"), (Long) a.get("soldCount")));

        // Summary stats
        long totalPlanSubscriptions;
        long totalProductsSold;
        BigDecimal totalPlanRevenue;
        BigDecimal totalProductRevenue;

        if (useOrdersData) {
            totalPlanSubscriptions = planSubscriberCounts.stream().mapToLong(Long::longValue).sum();
            totalProductsSold = productSoldCounts.stream().mapToLong(Long::longValue).sum();
            totalPlanRevenue = safeGetRevenue(orderItemRepository::getTotalSubscriptionRevenue);
            totalProductRevenue = safeGetRevenue(orderItemRepository::getTotalProductRevenue);
        } else {
            List<Subscription> allSubscriptions = safeList(subscriptionRepository::findAll);
            List<Device> allDevices = safeList(deviceRepository::findAll);
            totalPlanSubscriptions = allSubscriptions.size();
            totalProductsSold = allDevices.stream().filter(d -> d.getProduct() != null).count();
            totalPlanRevenue = planRevenues.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
            totalProductRevenue = productRevenues.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        // Add to model
        model.addAttribute("planStats", planStats);
        model.addAttribute("productStats", productStats);
        model.addAttribute("totalPlans", allPlans.size());
        model.addAttribute("totalProducts", allProducts.size());
        model.addAttribute("totalPlanSubscriptions", totalPlanSubscriptions);
        model.addAttribute("totalProductsSold", totalProductsSold);
        model.addAttribute("totalPlanRevenue", totalPlanRevenue);
        model.addAttribute("totalProductRevenue", totalProductRevenue);
        model.addAttribute("useOrdersData", useOrdersData);

        // Chart data
        model.addAttribute("planNames", planNames);
        model.addAttribute("planSubscriberCounts", planSubscriberCounts);
        model.addAttribute("planRevenues", planRevenues);
        model.addAttribute("productNames", productNames);
        model.addAttribute("productSoldCounts", productSoldCounts);
        model.addAttribute("productRevenues", productRevenues);

        return "admin/admin-analytics";
    }

    // ==================== HELPER METHODS ====================

    private IncomeData calculateIncomeData() {
        LocalDateTime startOfMonth = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime endOfMonth = startOfMonth.plusMonths(1);

        // Get revenue from Orders table (primary source of truth)
        BigDecimal totalRevenueFromOrders = safeGetRevenue(() -> orderRepository.getTotalRevenue());
        BigDecimal revenueThisMonth = safeGetRevenue(() -> orderRepository.getRevenueByDateRange(startOfMonth, endOfMonth));

        // For backward compatibility, also check subscriptions/devices if orders table is empty
        BigDecimal totalIncomeAllTime = totalRevenueFromOrders;
        BigDecimal totalIncomeThisMonth = revenueThisMonth;

        // If no orders exist yet, fall back to legacy calculation
        long orderCount = safeCount(orderRepository::count);
        if (orderCount == 0) {
            log.info("No orders found, using legacy income calculation from subscriptions/devices");
            return calculateLegacyIncomeData();
        }

        // Income per month for chart (last 6 months) - from orders
        String[] monthNames = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        List<String> incomeMonths = new ArrayList<>();
        List<BigDecimal> totalIncomePerMonth = new ArrayList<>();

        for (int i = 5; i >= 0; i--) {
            LocalDateTime monthStart = LocalDateTime.now().minusMonths(i).withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
            LocalDateTime monthEnd = monthStart.plusMonths(1);
            incomeMonths.add(monthNames[monthStart.getMonthValue() - 1]);

            BigDecimal monthRevenue = safeGetRevenue(() -> orderRepository.getRevenueByDateRange(monthStart, monthEnd));
            totalIncomePerMonth.add(monthRevenue);
        }

        // Note: With orders table, we don't separate subscription vs product income easily
        // For now, use total from orders. Can be enhanced later with order_items analysis.
        return new IncomeData(
            revenueThisMonth,  // subscriptionIncomeThisMonth (combined for now)
            BigDecimal.ZERO,   // productIncomeThisMonth (included above)
            totalIncomeThisMonth,
            totalIncomeAllTime,
            incomeMonths,
            totalIncomePerMonth,  // subscriptionIncomePerMonth (combined)
            List.of(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO),
            totalIncomePerMonth
        );
    }

    /**
     * Legacy income calculation from subscriptions and devices (for backward compatibility)
     */
    private IncomeData calculateLegacyIncomeData() {
        LocalDateTime startOfMonth = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime endOfMonth = startOfMonth.plusMonths(1);

        List<Subscription> allSubscriptions = safeList(subscriptionRepository::findAll);
        List<Device> allDevices = safeList(deviceRepository::findAll);

        BigDecimal subscriptionIncomeThisMonth = BigDecimal.ZERO;
        BigDecimal totalSubscriptionIncome = BigDecimal.ZERO;
        BigDecimal productIncomeThisMonth = BigDecimal.ZERO;
        BigDecimal totalProductIncome = BigDecimal.ZERO;

        for (Subscription sub : allSubscriptions) {
            if (sub.getPlan() != null && sub.getPlan().getPrice() != null) {
                BigDecimal planPrice = sub.getPlan().getPrice();
                if (sub.getPlan().getDiscount() != null && sub.getPlan().getDiscount().compareTo(BigDecimal.ZERO) > 0) {
                    planPrice = planPrice.multiply(BigDecimal.ONE.subtract(sub.getPlan().getDiscount()));
                }
                totalSubscriptionIncome = totalSubscriptionIncome.add(planPrice);
                if (sub.getCreatedAt() != null && sub.getCreatedAt().isAfter(startOfMonth) && sub.getCreatedAt().isBefore(endOfMonth)) {
                    subscriptionIncomeThisMonth = subscriptionIncomeThisMonth.add(planPrice);
                }
            }
        }

        for (Device device : allDevices) {
            if (device.getProduct() != null && device.getProduct().getBasePrice() != null) {
                BigDecimal productPrice = device.getProduct().getBasePrice();
                if (device.getProduct().getDiscount() != null && device.getProduct().getDiscount().compareTo(BigDecimal.ZERO) > 0) {
                    productPrice = productPrice.multiply(BigDecimal.ONE.subtract(device.getProduct().getDiscount()));
                }
                totalProductIncome = totalProductIncome.add(productPrice);
                if (device.getCreatedAt() != null && device.getCreatedAt().isAfter(startOfMonth) && device.getCreatedAt().isBefore(endOfMonth)) {
                    productIncomeThisMonth = productIncomeThisMonth.add(productPrice);
                }
            }
        }

        // Income per month for chart (last 6 months)
        String[] monthNames = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        List<String> incomeMonths = new ArrayList<>();
        List<BigDecimal> subscriptionIncomePerMonth = new ArrayList<>();
        List<BigDecimal> productIncomePerMonth = new ArrayList<>();
        List<BigDecimal> totalIncomePerMonth = new ArrayList<>();

        for (int i = 5; i >= 0; i--) {
            LocalDateTime monthStart = LocalDateTime.now().minusMonths(i).withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
            LocalDateTime monthEnd = monthStart.plusMonths(1);
            incomeMonths.add(monthNames[monthStart.getMonthValue() - 1]);

            BigDecimal subIncome = BigDecimal.ZERO;
            for (Subscription sub : allSubscriptions) {
                if (sub.getCreatedAt() != null && sub.getPlan() != null && sub.getPlan().getPrice() != null &&
                    sub.getCreatedAt().isAfter(monthStart) && sub.getCreatedAt().isBefore(monthEnd)) {
                    BigDecimal price = sub.getPlan().getPrice();
                    if (sub.getPlan().getDiscount() != null && sub.getPlan().getDiscount().compareTo(BigDecimal.ZERO) > 0) {
                        price = price.multiply(BigDecimal.ONE.subtract(sub.getPlan().getDiscount()));
                    }
                    subIncome = subIncome.add(price);
                }
            }
            subscriptionIncomePerMonth.add(subIncome);

            BigDecimal prodIncome = calculateProductIncomeForPeriod(allDevices, monthStart, monthEnd);
            productIncomePerMonth.add(prodIncome);
            totalIncomePerMonth.add(subIncome.add(prodIncome));
        }

        return new IncomeData(
            subscriptionIncomeThisMonth,
            productIncomeThisMonth,
            subscriptionIncomeThisMonth.add(productIncomeThisMonth),
            totalSubscriptionIncome.add(totalProductIncome),
            incomeMonths,
            subscriptionIncomePerMonth,
            productIncomePerMonth,
            totalIncomePerMonth
        );
    }

    private BigDecimal safeGetRevenue(java.util.function.Supplier<BigDecimal> supplier) {
        try {
            BigDecimal result = supplier.get();
            return result != null ? result : BigDecimal.ZERO;
        } catch (Exception e) {
            log.warn("Error getting revenue: {}", e.getMessage());
            return BigDecimal.ZERO;
        }
    }

    private BigDecimal calculateProductIncomeForPeriod(List<Device> allDevices, LocalDateTime monthStart, LocalDateTime monthEnd) {
        BigDecimal prodIncome = BigDecimal.ZERO;
        for (Device device : allDevices) {
            if (device.getCreatedAt() != null && device.getProduct() != null && device.getProduct().getBasePrice() != null &&
                device.getCreatedAt().isAfter(monthStart) && device.getCreatedAt().isBefore(monthEnd)) {
                BigDecimal price = device.getProduct().getBasePrice();
                if (device.getProduct().getDiscount() != null && device.getProduct().getDiscount().compareTo(BigDecimal.ZERO) > 0) {
                    price = price.multiply(BigDecimal.ONE.subtract(device.getProduct().getDiscount()));
                }
                prodIncome = prodIncome.add(price);
            }
        }
        return prodIncome;
    }

    private BigDecimal calculatePlanRevenue(Plan plan, List<Subscription> allSubscriptions) {
        BigDecimal revenue = BigDecimal.ZERO;
        for (Subscription sub : allSubscriptions) {
            if (sub.getPlan() != null && sub.getPlan().getId().equals(plan.getId()) && plan.getPrice() != null) {
                BigDecimal price = plan.getPrice();
                if (plan.getDiscount() != null && plan.getDiscount().compareTo(BigDecimal.ZERO) > 0) {
                    price = price.multiply(BigDecimal.ONE.subtract(plan.getDiscount()));
                }
                revenue = revenue.add(price);
            }
        }
        return revenue;
    }

    private BigDecimal calculateProductRevenue(Product product, List<Device> allDevices) {
        BigDecimal revenue = BigDecimal.ZERO;
        for (Device device : allDevices) {
            if (device.getProduct() != null && device.getProduct().getId().equals(product.getId()) && product.getBasePrice() != null) {
                BigDecimal price = product.getBasePrice();
                if (product.getDiscount() != null && product.getDiscount().compareTo(BigDecimal.ZERO) > 0) {
                    price = price.multiply(BigDecimal.ONE.subtract(product.getDiscount()));
                }
                revenue = revenue.add(price);
            }
        }
        return revenue;
    }

    /**
     * Data class for income calculations.
     */
    private record IncomeData(
        BigDecimal subscriptionIncomeThisMonth,
        BigDecimal productIncomeThisMonth,
        BigDecimal totalIncomeThisMonth,
        BigDecimal totalIncomeAllTime,
        List<String> incomeMonths,
        List<BigDecimal> subscriptionIncomePerMonth,
        List<BigDecimal> productIncomePerMonth,
        List<BigDecimal> totalIncomePerMonth
    ) {}
}

