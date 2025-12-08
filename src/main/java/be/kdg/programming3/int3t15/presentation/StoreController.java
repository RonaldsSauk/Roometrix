package be.kdg.programming3.int3t15.presentation;

import be.kdg.programming3.int3t15.domain.*;
import be.kdg.programming3.int3t15.domain.Enums.SubscriptionStatus;
import be.kdg.programming3.int3t15.dto.InvoiceData;
import be.kdg.programming3.int3t15.repository.DeviceRepository;
import be.kdg.programming3.int3t15.repository.PlanRepository;
import be.kdg.programming3.int3t15.repository.ProductRepository;
import be.kdg.programming3.int3t15.repository.SubscriptionRepository;
import be.kdg.programming3.int3t15.service.*;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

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
    private final ProductRepository productRepository;
    private final PlanRepository planRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final DeviceRepository deviceRepository;
    private final UserProfileService userProfileService;
    private final EmailService emailService;
    private final PdfInvoiceService pdfInvoiceService;
    private final SubscriptionService subscriptionService;
    private final SerialNumberService serialNumberService;
    private final DeviceService deviceService;

    private static final String SERIAL_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    public StoreController(ProductServiceImpl productServiceImpl,
                          PlanServiceImpl planServiceImpl,
                          ProductRepository productRepository,
                          PlanRepository planRepository,
                          SubscriptionRepository subscriptionRepository,
                          DeviceRepository deviceRepository,
                          UserProfileService userProfileService,
                          EmailService emailService,
                          PdfInvoiceService pdfInvoiceService,
                          SubscriptionService subscriptionService,
                          SerialNumberService serialNumberService,
                          DeviceService deviceService) {
        this.productServiceImpl = productServiceImpl;
        this.planServiceImpl = planServiceImpl;
        this.productRepository = productRepository;
        this.planRepository = planRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.deviceRepository = deviceRepository;
        this.userProfileService = userProfileService;
        this.emailService = emailService;
        this.pdfInvoiceService = pdfInvoiceService;
        this.subscriptionService = subscriptionService;
        this.serialNumberService = serialNumberService;
        this.deviceService = deviceService;
    }

    /**
     * Subscription Plans Page
     */
    @GetMapping("/subscription-plans")
    public String showSubscriptionPlans(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        Plan currentPlan = null;
        Plan pendingPlan = null;

        if (user != null) {
            model.addAttribute("user", user);

            // Get user's current ACTIVE subscription (not pending)
            Optional<Subscription> activeSubscriptionOpt = subscriptionService.getCurrentActiveSubscription(user);
            if (activeSubscriptionOpt.isPresent()) {
                Subscription subscription = activeSubscriptionOpt.get();
                currentPlan = subscription.getPlan();
                model.addAttribute("currentSubscription", subscription);
            }

            // Get pending downgrade if exists
            Optional<Subscription> pendingDowngradeOpt = subscriptionService.getPendingDowngrade(user);
            if (pendingDowngradeOpt.isPresent()) {
                pendingPlan = pendingDowngradeOpt.get().getPlan();
                model.addAttribute("pendingDowngrade", pendingDowngradeOpt.get());
            }
        }

        model.addAttribute("currentPlan", currentPlan);
        model.addAttribute("pendingPlan", pendingPlan);

        // Get plans sorted by price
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
     * Device Store Page
     */
    @GetMapping("/store")
    public String showStore(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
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

    /**
     * Add item to cart (AJAX)
     */
    @PostMapping("/cart/add")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> addToCart(@RequestParam Long productId,
                                                          @RequestParam(defaultValue = "1") Integer quantity,
                                                          HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        Optional<Product> productOpt = productRepository.findById(productId);
        if (productOpt.isEmpty()) {
            response.put("success", false);
            response.put("message", "Product not found");
            return ResponseEntity.badRequest().body(response);
        }

        Product product = productOpt.get();
        Map<Long, CartItem> cart = getCart(session);

        if (cart.containsKey(productId)) {
            CartItem item = cart.get(productId);
            item.setQuantity(item.getQuantity() + quantity);
        } else {
            CartItem item = new CartItem(product, quantity);
            item.setProductIcon(productServiceImpl.getProductIcon(product.getName()));
            cart.put(productId, item);
        }

        session.setAttribute("cart", cart);

        response.put("success", true);
        response.put("message", "Added to cart");
        response.put("cartItemCount", getCartItemCount(session));
        response.put("cartTotal", getCartTotal(cart));

        log.info("Added product {} to cart, quantity: {}", productId, quantity);
        return ResponseEntity.ok(response);
    }

    /**
     * Update cart item quantity (AJAX)
     */
    @PostMapping("/cart/update")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> updateCartItem(@RequestParam Long productId,
                                                               @RequestParam Integer quantity,
                                                               HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        Map<Long, CartItem> cart = getCart(session);

        if (quantity <= 0) {
            cart.remove(productId);
        } else if (cart.containsKey(productId)) {
            cart.get(productId).setQuantity(quantity);
        }

        session.setAttribute("cart", cart);

        response.put("success", true);
        response.put("cartItemCount", getCartItemCount(session));
        response.put("cartTotal", getCartTotal(cart));

        return ResponseEntity.ok(response);
    }

    /**
     * Remove item from cart (AJAX)
     */
    @PostMapping("/cart/remove")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> removeFromCart(@RequestParam Long productId,
                                                               HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        Map<Long, CartItem> cart = getCart(session);

        cart.remove(productId);
        session.setAttribute("cart", cart);

        response.put("success", true);
        response.put("cartItemCount", getCartItemCount(session));
        response.put("cartTotal", getCartTotal(cart));

        log.info("Removed product {} from cart", productId);
        return ResponseEntity.ok(response);
    }

    /**
     * View cart page
     */
    @GetMapping("/cart")
    public String viewCart(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user != null) {
            model.addAttribute("user", user);
        }

        Map<Long, CartItem> cart = getCart(session);
        Plan cartSubscription = (Plan) session.getAttribute("cartSubscription");
        SubscriptionController.SubscriptionUpgradeItem upgradeItem =
                (SubscriptionController.SubscriptionUpgradeItem) session.getAttribute("subscriptionUpgrade");

        BigDecimal cartTotal = getCartTotal(cart);
        if (cartSubscription != null) {
            cartTotal = cartTotal.add(cartSubscription.getPrice());
        }
        if (upgradeItem != null) {
            cartTotal = cartTotal.add(upgradeItem.getPrice());
        }

        model.addAttribute("cartItems", cart.values());
        model.addAttribute("cartSubscription", cartSubscription);
        model.addAttribute("subscriptionUpgrade", upgradeItem);
        model.addAttribute("cartTotal", cartTotal);
        model.addAttribute("cartItemCount", getCartItemCount(session));
        model.addAttribute("hasItems", !cart.isEmpty() || cartSubscription != null || upgradeItem != null);

        return "shop/cart";
    }

    /**
     * Checkout page
     */
    @GetMapping("/checkout")
    public String showCheckout(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/login";
        }

        Map<Long, CartItem> cart = getCart(session);
        Plan cartSubscription = (Plan) session.getAttribute("cartSubscription");
        SubscriptionController.SubscriptionUpgradeItem upgradeItem =
                (SubscriptionController.SubscriptionUpgradeItem) session.getAttribute("subscriptionUpgrade");

        if (cart.isEmpty() && cartSubscription == null && upgradeItem == null) {
            return "redirect:/pages/cart";
        }

        UserDetails userDetails = userProfileService.getOrCreateUserDetails(user);

        BigDecimal cartTotal = getCartTotal(cart);
        if (cartSubscription != null) {
            cartTotal = cartTotal.add(cartSubscription.getPrice());
        }
        if (upgradeItem != null) {
            cartTotal = cartTotal.add(upgradeItem.getPrice());
        }

        model.addAttribute("user", user);
        model.addAttribute("userDetails", userDetails);
        model.addAttribute("cartItems", cart.values());
        model.addAttribute("cartSubscription", cartSubscription);
        model.addAttribute("subscriptionUpgrade", upgradeItem);
        model.addAttribute("cartTotal", cartTotal);
        model.addAttribute("cartItemCount", getCartItemCount(session));

        return "shop/checkout";
    }

    /**
     * Process order
     */
    @PostMapping("/checkout/place-order")
    public String placeOrder(@RequestParam String shippingOption,
                            @RequestParam(required = false) String firstName,
                            @RequestParam(required = false) String lastName,
                            @RequestParam(required = false) String email,
                            @RequestParam(required = false) String phone,
                            @RequestParam(required = false) String addressLine1,
                            @RequestParam(required = false) String addressLine2,
                            @RequestParam(required = false) String city,
                            @RequestParam(required = false) String postalCode,
                            @RequestParam(required = false) String country,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            log.warn("Place order - user not logged in");
            return "redirect:/login";
        }

        log.info("Place order request from user: {}, shippingOption: {}", user.getEmail(), shippingOption);

        Map<Long, CartItem> cart = getCart(session);
        Plan cartSubscription = (Plan) session.getAttribute("cartSubscription");
        SubscriptionController.SubscriptionUpgradeItem upgradeItem =
                (SubscriptionController.SubscriptionUpgradeItem) session.getAttribute("subscriptionUpgrade");

        log.info("Cart items: {}, Has subscription: {}, Has upgrade: {}",
                cart.size(), cartSubscription != null, upgradeItem != null);

        // Check if cart has products OR subscription OR upgrade
        if (cart.isEmpty() && cartSubscription == null && upgradeItem == null) {
            log.warn("Cart is empty for user: {}", user.getEmail());
            redirectAttributes.addFlashAttribute("error", "Your cart is empty");
            return "redirect:/pages/cart";
        }

        // Get shipping details
        UserDetails userDetails = userProfileService.getOrCreateUserDetails(user);

        String shipFirstName, shipLastName, shipEmail, shipPhone;
        String shipAddress1, shipAddress2, shipCity, shipPostal, shipCountry;

        if ("profile".equals(shippingOption)) {
            // Use profile data
            shipFirstName = userDetails.getFirstName();
            shipLastName = userDetails.getLastName();
            shipEmail = user.getEmail();
            shipPhone = userDetails.getPhone();
            shipAddress1 = userDetails.getAddressLine1();
            shipAddress2 = userDetails.getAddressLine2();
            shipCity = userDetails.getCity();
            shipPostal = userDetails.getPostalCode();
            shipCountry = userDetails.getCountry();
        } else {
            // Use custom data
            shipFirstName = firstName;
            shipLastName = lastName;
            shipEmail = email;
            shipPhone = phone;
            shipAddress1 = addressLine1;
            shipAddress2 = addressLine2;
            shipCity = city;
            shipPostal = postalCode;
            shipCountry = country;
        }

        // Validate required shipping fields
        if (isBlank(shipFirstName) || isBlank(shipLastName) || isBlank(shipEmail) ||
            isBlank(shipAddress1) || isBlank(shipCity) || isBlank(shipPostal) || isBlank(shipCountry)) {
            redirectAttributes.addFlashAttribute("error", "Please complete all required shipping fields. You can update your profile in Settings or use a custom address.");
            return "redirect:/pages/checkout";
        }

        // Generate invoice number
        String invoiceNumber = generateInvoiceNumber();
        BigDecimal totalAmount = getCartTotal(cart);
        if (cartSubscription != null) {
            totalAmount = totalAmount.add(cartSubscription.getPrice());
        }
        if (upgradeItem != null) {
            totalAmount = totalAmount.add(upgradeItem.getPrice());
        }

        // Create invoice data (no database persistence)
        InvoiceData invoice = new InvoiceData(invoiceNumber, shipEmail, totalAmount);
        invoice.setCustomerName(shipFirstName + " " + shipLastName);
        invoice.setShippingFirstName(shipFirstName);
        invoice.setShippingLastName(shipLastName);
        invoice.setShippingEmail(shipEmail);
        invoice.setShippingPhone(shipPhone);
        invoice.setShippingAddressLine1(shipAddress1);
        invoice.setShippingAddressLine2(shipAddress2);
        invoice.setShippingCity(shipCity);
        invoice.setShippingPostalCode(shipPostal);
        invoice.setShippingCountry(shipCountry);

        // Add new subscription to invoice and activate in database
        if (cartSubscription != null) {
            invoice.setSubscriptionName(cartSubscription.getName());
            invoice.setSubscriptionPrice(cartSubscription.getPrice());

            // Activate subscription in database
            try {
                activateSubscription(user, cartSubscription);
                log.info("Subscription activated for user: {} - Plan: {}", user.getEmail(), cartSubscription.getName());
            } catch (Exception e) {
                log.error("Failed to activate subscription for user: {}", user.getEmail(), e);
            }
        }

        // Handle subscription upgrade
        if (upgradeItem != null) {
            invoice.setSubscriptionName(upgradeItem.getDescription());
            invoice.setSubscriptionPrice(upgradeItem.getPrice());

            // Activate upgraded subscription in database
            try {
                Plan upgradePlan = planRepository.findById(upgradeItem.getNewPlanId())
                        .orElseThrow(() -> new RuntimeException("Upgrade plan not found"));
                activateSubscription(user, upgradePlan);
                log.info("Subscription upgraded for user: {} - Plan: {}", user.getEmail(), upgradePlan.getName());
            } catch (Exception e) {
                log.error("Failed to upgrade subscription for user: {}", user.getEmail(), e);
            }
        }

        // Add product items to invoice and create devices
        for (CartItem cartItem : cart.values()) {
            invoice.addItem(cartItem.getProductName(), cartItem.getQuantity(),
                           cartItem.getUnitPrice(), cartItem.getTotalPrice());

            // Create device entries for each purchased product
            try {
                createDevicesForPurchase(cartItem, user);
            } catch (Exception e) {
                log.error("Failed to create devices for product: {} - {}", cartItem.getProductName(), e.getMessage());
            }
        }

        log.info("Order placed: {} by user: {}", invoiceNumber, user.getEmail());

        // Generate PDF invoice
        byte[] pdfInvoice = pdfInvoiceService.generateInvoicePdf(invoice);
        log.info("Generated PDF invoice for order: {}", invoiceNumber);

        // Send invoice emails with PDF attachment
        try {
            emailService.sendInvoiceEmails(invoice, pdfInvoice);
            log.info("Invoice emails sent for order: {}", invoiceNumber);
        } catch (Exception e) {
            log.error("Failed to send invoice emails for order: {}", invoiceNumber, e);
        }

        // Clear cart, subscription and upgrade
        session.removeAttribute("cart");
        session.removeAttribute("cartSubscription");
        session.removeAttribute("subscriptionUpgrade");

        // Store invoice data in session for confirmation page
        session.setAttribute("lastInvoice", invoice);

        redirectAttributes.addFlashAttribute("invoice", invoice);
        return "redirect:/pages/order-confirmation";
    }

    /**
     * Activate subscription for user in database
     */
    private void activateSubscription(User user, Plan plan) {
        // Generate plan code from plan name (e.g., "Premium Plan" -> "PREMIUM_PLAN")
        String planCode = plan.getName().toUpperCase().replace(" ", "_");

        // Check if user already has a subscription
        Optional<Subscription> existingSubscription = subscriptionRepository.findFirstByUserIdOrderByEndDateDesc(user.getId());

        Subscription subscription;
        if (existingSubscription.isPresent()) {
            // Update existing subscription
            subscription = existingSubscription.get();
            subscription.setPlan(plan);
            subscription.setPlanCode(planCode);
            subscription.setStatus(SubscriptionStatus.ACTIVE);
            subscription.setStartDate(LocalDate.now());
            subscription.setEndDate(LocalDate.now().plusMonths(1));
            subscription.setUpdatedAt(LocalDateTime.now());
        } else {
            // Create new subscription
            subscription = new Subscription();
            subscription.setUser(user);
            subscription.setPlan(plan);
            subscription.setPlanCode(planCode);
            subscription.setStatus(SubscriptionStatus.ACTIVE);
            subscription.setStartDate(LocalDate.now());
            subscription.setEndDate(LocalDate.now().plusMonths(1));
            subscription.setBillingCycle("MONTHLY");
            subscription.setCreatedAt(LocalDateTime.now());
            subscription.setUpdatedAt(LocalDateTime.now());
        }

        subscriptionRepository.save(subscription);
    }

    /**
     * Create device entries for purchased products
     * Each device gets a unique serial number and status "ToRegister"
     */
    private void createDevicesForPurchase(CartItem cartItem, User user) {
        Product product = productRepository.findById(cartItem.getProductId()).orElse(null);
        if (product == null) {
            log.warn("Product not found for cart item: {}", cartItem.getProductId());
            return;
        }

        // Get or create subscription for user
        Subscription subscription = deviceService.getOrCreateSubscriptionForUser(user);

        // Create a device for each quantity purchased
        for (int i = 0; i < cartItem.getQuantity(); i++) {
            // Generate next available device ID
            int deviceId = getNextAvailableDeviceId();
            String serialNumber = serialNumberService.generateSerialNumber(deviceId);

            Device device = new Device();
            device.setId((long) deviceId);
            device.setProduct(product);
            device.setSerialNumber(serialNumber);
            device.setDeviceType(product.getName()); // Use product name as device type
            device.setStatus("ToRegister");
            device.setSubscription(subscription); // Assign to user's subscription
            device.setCreatedAt(LocalDateTime.now());
            device.setUpdatedAt(LocalDateTime.now());

            deviceRepository.save(device);
            log.info("Created device {} (ID: {}) for product {} purchased by user {}, subscription {}",
                     device.getSerialNumber(), deviceId, product.getName(), user.getEmail(), subscription.getId());
        }
    }

    /**
     * Get the next available device ID by finding the maximum existing ID and incrementing
     */
    private int getNextAvailableDeviceId() {
        Long maxId = deviceRepository.findMaxDeviceId();
        if (maxId == null) {
            return 1; // Start from 1 if no devices exist
        }
        return maxId.intValue() + 1;
    }

    /**
     * Generate a unique 12-character serial number (alphanumeric)
     * @deprecated Use SerialNumberService.generateSerialNumber instead
     */
    @Deprecated
    private String generateSerialNumber() {
        StringBuilder sb = new StringBuilder(12);
        for (int i = 0; i < 12; i++) {
            sb.append(SERIAL_CHARS.charAt(RANDOM.nextInt(SERIAL_CHARS.length())));
        }

        // Ensure uniqueness by checking if exists
        String serial = sb.toString();
        while (deviceRepository.findBySerialNumber(serial).isPresent()) {
            sb.setLength(0);
            for (int i = 0; i < 12; i++) {
                sb.append(SERIAL_CHARS.charAt(RANDOM.nextInt(SERIAL_CHARS.length())));
            }
            serial = sb.toString();
        }

        return serial;
    }

    /**
     * Order confirmation page
     */
    @GetMapping("/order-confirmation")
    public String showOrderConfirmation(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/login";
        }

        InvoiceData invoice = (InvoiceData) session.getAttribute("lastInvoice");
        if (invoice == null) {
            return "redirect:/pages/store";
        }

        model.addAttribute("user", user);
        model.addAttribute("invoice", invoice);
        model.addAttribute("cartItemCount", 0);

        return "shop/order-confirmation";
    }

    /**
     * Get cart count (AJAX)
     */
    @GetMapping("/cart/count")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getCartCount(HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        response.put("count", getCartItemCount(session));
        return ResponseEntity.ok(response);
    }

    /**
     * Add subscription to cart (AJAX)
     * Only one subscription allowed in cart at a time
     */
    @PostMapping("/cart/add-subscription")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> addSubscriptionToCart(@RequestParam Long planId,
                                                                      HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        Optional<Plan> planOpt = planServiceImpl.getPlanById(planId);
        if (planOpt.isEmpty()) {
            response.put("success", false);
            response.put("message", "Subscription plan not found");
            return ResponseEntity.badRequest().body(response);
        }

        Plan plan = planOpt.get();

        // Store subscription in session (only one allowed)
        session.setAttribute("cartSubscription", plan);

        response.put("success", true);
        response.put("message", "Subscription added to cart");
        response.put("planName", plan.getName());
        response.put("planPrice", plan.getPrice());

        log.info("Added subscription plan {} to cart", plan.getName());
        return ResponseEntity.ok(response);
    }

    /**
     * Remove subscription from cart (AJAX)
     */
    @PostMapping("/cart/remove-subscription")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> removeSubscriptionFromCart(HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        session.removeAttribute("cartSubscription");
        response.put("success", true);
        response.put("message", "Subscription removed from cart");
        return ResponseEntity.ok(response);
    }

    /**
     * Remove subscription upgrade from cart (AJAX)
     */
    @DeleteMapping("/cart/remove-upgrade")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> removeUpgradeFromCart(HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        session.removeAttribute("subscriptionUpgrade");
        response.put("success", true);
        response.put("message", "Subscription upgrade removed from cart");
        return ResponseEntity.ok(response);
    }

    // Helper methods
    @SuppressWarnings("unchecked")
    private Map<Long, CartItem> getCart(HttpSession session) {
        Map<Long, CartItem> cart = (Map<Long, CartItem>) session.getAttribute("cart");
        if (cart == null) {
            cart = new HashMap<>();
            session.setAttribute("cart", cart);
        }
        return cart;
    }

    private int getCartItemCount(HttpSession session) {
        Map<Long, CartItem> cart = getCart(session);
        int count = cart.values().stream().mapToInt(CartItem::getQuantity).sum();
        // Add 1 if subscription is in cart
        if (session.getAttribute("cartSubscription") != null) {
            count += 1;
        }
        return count;
    }

    private BigDecimal getCartTotal(Map<Long, CartItem> cart) {
        return cart.values().stream()
                .map(CartItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private String generateInvoiceNumber() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = String.format("%04d", new Random().nextInt(10000));
        return "INV-" + timestamp + "-" + random;
    }

    private boolean isBlank(String str) {
        return str == null || str.trim().isEmpty();
    }
}

