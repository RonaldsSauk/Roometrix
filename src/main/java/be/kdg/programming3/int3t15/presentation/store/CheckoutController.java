package be.kdg.programming3.int3t15.presentation.store;

import be.kdg.programming3.int3t15.domain.*;
import be.kdg.programming3.int3t15.domain.Enums.OrderStatus;
import be.kdg.programming3.int3t15.domain.Enums.SubscriptionStatus;
import be.kdg.programming3.int3t15.dto.InvoiceData;
import be.kdg.programming3.int3t15.presentation.SubscriptionController;
import be.kdg.programming3.int3t15.repository.DeviceRepository;
import be.kdg.programming3.int3t15.repository.PlanRepository;
import be.kdg.programming3.int3t15.repository.ProductRepository;
import be.kdg.programming3.int3t15.repository.SubscriptionRepository;
import be.kdg.programming3.int3t15.service.*;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Controller for checkout and order processing.
 * Handles checkout page display, order placement, and confirmation.
 *
 */
@Controller
@Slf4j
@RequestMapping("/pages")
public class CheckoutController extends StoreBaseController {

    private final ProductRepository productRepository;
    private final PlanRepository planRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final DeviceRepository deviceRepository;
    private final UserProfileService userProfileService;
    private final EmailService emailService;
    private final PdfInvoiceServiceImpl pdfInvoiceServiceImpl;
    private final SerialNumberServiceImpl serialNumberServiceImpl;
    private final DeviceService deviceService;
    private final OrderService orderService;

    public CheckoutController(ProductRepository productRepository,
                              PlanRepository planRepository,
                              SubscriptionRepository subscriptionRepository,
                              DeviceRepository deviceRepository,
                              UserProfileService userProfileService,
                              EmailService emailService,
                              PdfInvoiceServiceImpl pdfInvoiceServiceImpl,
                              SerialNumberServiceImpl serialNumberServiceImpl,
                              DeviceService deviceService,
                              OrderService orderService) {
        this.productRepository = productRepository;
        this.planRepository = planRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.deviceRepository = deviceRepository;
        this.userProfileService = userProfileService;
        this.emailService = emailService;
        this.pdfInvoiceServiceImpl = pdfInvoiceServiceImpl;
        this.serialNumberServiceImpl = serialNumberServiceImpl;
        this.deviceService = deviceService;
        this.orderService = orderService;
    }

    /**
     * Checkout page.
     */
    @GetMapping("/checkout")
    public String showCheckout(Model model, HttpSession session) {
        User user = getLoggedInUser(session);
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
     * Process order.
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
        User user = getLoggedInUser(session);
        if (user == null) {
            log.warn("Place order - user not logged in");
            return "redirect:/login";
        }

        log.info("Place order request from user: {}, shippingOption: {}", user.getEmail(), shippingOption);

        Map<Long, CartItem> cart = getCart(session);
        Plan cartSubscription = (Plan) session.getAttribute("cartSubscription");
        SubscriptionController.SubscriptionUpgradeItem upgradeItem =
                (SubscriptionController.SubscriptionUpgradeItem) session.getAttribute("subscriptionUpgrade");

        if (cart.isEmpty() && cartSubscription == null && upgradeItem == null) {
            log.warn("Cart is empty for user: {}", user.getEmail());
            redirectAttributes.addFlashAttribute("error", "Your cart is empty");
            return "redirect:/pages/cart";
        }

        UserDetails userDetails = userProfileService.getOrCreateUserDetails(user);

        String shipFirstName, shipLastName, shipEmail, shipPhone;
        String shipAddress1, shipAddress2, shipCity, shipPostal, shipCountry;

        if ("profile".equals(shippingOption)) {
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

        if (isBlank(shipFirstName) || isBlank(shipLastName) || isBlank(shipEmail) ||
            isBlank(shipAddress1) || isBlank(shipCity) || isBlank(shipPostal) || isBlank(shipCountry)) {
            redirectAttributes.addFlashAttribute("error", "Please complete all required shipping fields.");
            return "redirect:/pages/checkout";
        }

        // Create Order in database
        Order order = orderService.createOrder(user);
        order.setBillingName(shipFirstName + " " + shipLastName);
        order.setBillingEmail(shipEmail);
        order.setBillingAddress(shipAddress1);
        order.setBillingCity(shipCity);
        order.setBillingPostalCode(shipPostal);
        order.setBillingCountry(shipCountry);
        order.setShippingName(shipFirstName + " " + shipLastName);
        order.setShippingAddress(shipAddress1);
        order.setShippingCity(shipCity);
        order.setShippingPostalCode(shipPostal);
        order.setShippingCountry(shipCountry);

        String invoiceNumber = generateInvoiceNumber();
        BigDecimal totalAmount = getCartTotal(cart);
        if (cartSubscription != null) {
            totalAmount = totalAmount.add(cartSubscription.getPrice());
        }
        if (upgradeItem != null) {
            totalAmount = totalAmount.add(upgradeItem.getPrice());
        }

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

        if (cartSubscription != null) {
            invoice.setSubscriptionName(cartSubscription.getName());
            invoice.setSubscriptionPrice(cartSubscription.getPrice());
            try {
                // Add subscription to order
                orderService.addPlanToOrder(order, cartSubscription, "MONTHLY");
                activateSubscription(user, cartSubscription);
                log.info("Subscription activated for user: {} - Plan: {}", user.getEmail(), cartSubscription.getName());
            } catch (Exception e) {
                log.error("Failed to activate subscription for user: {}", user.getEmail(), e);
            }
        }

        if (upgradeItem != null) {
            invoice.setSubscriptionName(upgradeItem.getDescription());
            invoice.setSubscriptionPrice(upgradeItem.getPrice());
            try {
                Plan upgradePlan = planRepository.findById(upgradeItem.getNewPlanId())
                        .orElseThrow(() -> new RuntimeException("Upgrade plan not found"));
                // Add upgrade to order
                orderService.addPlanToOrder(order, upgradePlan, "MONTHLY");
                activateSubscription(user, upgradePlan);
                log.info("Subscription upgraded for user: {} - Plan: {}", user.getEmail(), upgradePlan.getName());
            } catch (Exception e) {
                log.error("Failed to upgrade subscription for user: {}", user.getEmail(), e);
            }
        }

        for (CartItem cartItem : cart.values()) {
            invoice.addItem(cartItem.getProductName(), cartItem.getQuantity(),
                           cartItem.getUnitPrice(), cartItem.getTotalPrice());
            try {
                // Add product to order
                Product product = productRepository.findById(cartItem.getProductId()).orElse(null);
                if (product != null) {
                    orderService.addProductToOrder(order, product, cartItem.getQuantity());
                }
                createDevicesForPurchase(cartItem, user);
            } catch (Exception e) {
                log.error("Failed to create devices for product: {} - {}", cartItem.getProductName(), e.getMessage());
            }
        }

        // Finalize order - set invoice number and mark as confirmed
        order.setInvoiceNumber(invoiceNumber);
        order.setInvoiceDate(LocalDateTime.now());
        order.setPaymentMethod("Online Payment");
        order.setPaymentDate(LocalDateTime.now());
        order.setStatus(OrderStatus.CONFIRMED);
        order.recalculateTotals();
        orderService.saveOrder(order);

        log.info("Order placed: {} (Order ID: {}) by user: {}", invoiceNumber, order.getId(), user.getEmail());

        byte[] pdfInvoice = pdfInvoiceServiceImpl.generateInvoicePdf(invoice);
        log.info("Generated PDF invoice for order: {}", invoiceNumber);

        try {
            emailService.sendInvoiceEmails(invoice, pdfInvoice);
            log.info("Invoice emails sent for order: {}", invoiceNumber);
        } catch (Exception e) {
            log.error("Failed to send invoice emails for order: {}", invoiceNumber, e);
        }

        session.removeAttribute("cart");
        session.removeAttribute("cartSubscription");
        session.removeAttribute("subscriptionUpgrade");
        session.setAttribute("lastInvoice", invoice);

        redirectAttributes.addFlashAttribute("invoice", invoice);
        return "redirect:/pages/order-confirmation";
    }

    /**
     * Order confirmation page.
     */
    @GetMapping("/order-confirmation")
    public String showOrderConfirmation(Model model, HttpSession session) {
        User user = getLoggedInUser(session);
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

    // ==================== HELPER METHODS ====================

    private void activateSubscription(User user, Plan plan) {
        String planCode = plan.getName().toUpperCase().replace(" ", "_");

        Optional<Subscription> existingSubscription = subscriptionRepository.findFirstByUserIdOrderByEndDateDesc(user.getId());

        Subscription subscription;
        if (existingSubscription.isPresent()) {
            subscription = existingSubscription.get();
            subscription.setPlan(plan);
            subscription.setPlanCode(planCode);
            subscription.setStatus(SubscriptionStatus.ACTIVE);
            subscription.setStartDate(LocalDate.now());
            subscription.setEndDate(LocalDate.now().plusMonths(1));
            subscription.setUpdatedAt(LocalDateTime.now());
        } else {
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

    private void createDevicesForPurchase(CartItem cartItem, User user) {
        Product product = productRepository.findById(cartItem.getProductId()).orElse(null);
        if (product == null) {
            log.warn("Product not found for cart item: {}", cartItem.getProductId());
            return;
        }

        Subscription subscription = deviceService.getOrCreateSubscriptionForUser(user);

        for (int i = 0; i < cartItem.getQuantity(); i++) {
            int deviceId = getNextAvailableDeviceId();
            String serialNumber = serialNumberServiceImpl.generateSerialNumber(deviceId);

            Device device = new Device();
            device.setId((long) deviceId);
            device.setProduct(product);
            device.setSerialNumber(serialNumber);
            device.setDeviceType(product.getName());
            device.setStatus("ToRegister");
            device.setSubscription(subscription);
            device.setCreatedAt(LocalDateTime.now());
            device.setUpdatedAt(LocalDateTime.now());

            deviceRepository.save(device);
            log.info("Created device {} (ID: {}) for product {} purchased by user {}",
                     device.getSerialNumber(), deviceId, product.getName(), user.getEmail());
        }
    }

    private int getNextAvailableDeviceId() {
        Long maxId = deviceRepository.findMaxDeviceId();
        return maxId == null ? 1 : maxId.intValue() + 1;
    }

    private String generateInvoiceNumber() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = String.format("%04d", new Random().nextInt(10000));
        return "INV-" + timestamp + "-" + random;
    }
}

