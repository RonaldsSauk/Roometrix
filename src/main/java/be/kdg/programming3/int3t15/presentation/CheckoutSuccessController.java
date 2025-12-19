package be.kdg.programming3.int3t15.presentation;

import be.kdg.programming3.int3t15.domain.*;
import be.kdg.programming3.int3t15.domain.Enums.OrderStatus;
import be.kdg.programming3.int3t15.domain.Enums.SubscriptionStatus;
import be.kdg.programming3.int3t15.dto.InvoiceData;
import be.kdg.programming3.int3t15.repository.DeviceRepository;
import be.kdg.programming3.int3t15.repository.PlanRepository;
import be.kdg.programming3.int3t15.repository.ProductRepository;
import be.kdg.programming3.int3t15.repository.SubscriptionRepository;
import be.kdg.programming3.int3t15.service.*;
import com.stripe.Stripe;
import com.stripe.model.PaymentIntent;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

@Controller
@Slf4j
public class CheckoutSuccessController {

    @Value("${stripe.api.key}")
    private String stripeSecretKey;

    private final EmailService emailService;
    private final PdfInvoiceService pdfInvoiceService;
    private final UserProfileService userProfileService;
    private final SubscriptionRepository subscriptionRepository;
    private final PlanRepository planRepository;
    private final DeviceRepository deviceRepository;
    private final ProductRepository productRepository;
    private final SerialNumberService serialNumberService;
    private final DeviceService deviceService;
    private final OrderService orderService;

    public CheckoutSuccessController(EmailService emailService,
                                     PdfInvoiceService pdfInvoiceService,
                                     UserProfileService userProfileService,
                                     SubscriptionRepository subscriptionRepository,
                                     PlanRepository planRepository,
                                     DeviceRepository deviceRepository,
                                     ProductRepository productRepository,
                                     SerialNumberService serialNumberService,
                                     DeviceService deviceService,
                                     OrderService orderService) {
        this.emailService = emailService;
        this.pdfInvoiceService = pdfInvoiceService;
        this.userProfileService = userProfileService;
        this.subscriptionRepository = subscriptionRepository;
        this.planRepository = planRepository;
        this.deviceRepository = deviceRepository;
        this.productRepository = productRepository;
        this.serialNumberService = serialNumberService;
        this.deviceService = deviceService;
        this.orderService = orderService;
    }

    @PostConstruct
    void init() {
        Stripe.apiKey = stripeSecretKey;
    }

    @GetMapping("/pages/checkout/success")
    public String paymentSuccess(
            @RequestParam("payment_intent") String paymentIntentId,
            @RequestParam("redirect_status") String status,
            HttpSession session,
            Model model
    ) throws Exception {

        // 1. Basic redirect safety
        if (!"succeeded".equals(status)) {
            return "redirect:/pages/checkout?error=payment_failed";
        }

        // 2. Verify with Stripe
        PaymentIntent intent = PaymentIntent.retrieve(paymentIntentId);

        if (!"succeeded".equals(intent.getStatus())) {
            return "redirect:/pages/checkout?error=payment_not_confirmed";
        }

        // 3. Prevent duplicate processing (check if already processed this payment)
        String processedPaymentKey = "processed_payment_" + paymentIntentId;
        if (session.getAttribute(processedPaymentKey) != null) {
            // Already processed, just show the existing invoice
            InvoiceData existingInvoice = (InvoiceData) session.getAttribute("lastInvoice");
            if (existingInvoice != null) {
                model.addAttribute("invoice", existingInvoice);
                return "shop/order-confirmation";
            }
        }

        // 4. Get logged-in user
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            log.warn("Payment success but user not logged in - payment_intent: {}", paymentIntentId);
            return "redirect:/login";
        }

        // 5. Get cart and subscription info from session
        @SuppressWarnings("unchecked")
        Map<Long, CartItem> cart = (Map<Long, CartItem>) session.getAttribute("cart");
        Plan cartSubscription = (Plan) session.getAttribute("cartSubscription");
        SubscriptionController.SubscriptionUpgradeItem upgradeItem =
                (SubscriptionController.SubscriptionUpgradeItem) session.getAttribute("subscriptionUpgrade");

        // 6. Get shipping details from session
        @SuppressWarnings("unchecked")
        Map<String, String> shippingData = (Map<String, String>) session.getAttribute("pendingShippingDetails");

        String shipFirstName, shipLastName, shipEmail, shipPhone;
        String shipAddress1, shipAddress2, shipCity, shipPostal, shipCountry;

        if (shippingData != null && "profile".equals(shippingData.get("shippingOption"))) {
            // Use profile data
            UserDetails userDetails = userProfileService.getOrCreateUserDetails(user);
            shipFirstName = userDetails.getFirstName();
            shipLastName = userDetails.getLastName();
            shipEmail = user.getEmail();
            shipPhone = userDetails.getPhone();
            shipAddress1 = userDetails.getAddressLine1();
            shipAddress2 = userDetails.getAddressLine2();
            shipCity = userDetails.getCity();
            shipPostal = userDetails.getPostalCode();
            shipCountry = userDetails.getCountry();
        } else if (shippingData != null) {
            // Use custom shipping data
            shipFirstName = shippingData.get("firstName");
            shipLastName = shippingData.get("lastName");
            shipEmail = shippingData.get("email");
            shipPhone = shippingData.get("phone");
            shipAddress1 = shippingData.get("addressLine1");
            shipAddress2 = shippingData.get("addressLine2");
            shipCity = shippingData.get("city");
            shipPostal = shippingData.get("postalCode");
            shipCountry = shippingData.get("country");
        } else {
            // Fallback to user profile if no shipping data saved
            UserDetails userDetails = userProfileService.getOrCreateUserDetails(user);
            shipFirstName = userDetails.getFirstName() != null ? userDetails.getFirstName() : user.getUsername();
            shipLastName = userDetails.getLastName() != null ? userDetails.getLastName() : "";
            shipEmail = user.getEmail();
            shipPhone = userDetails.getPhone();
            shipAddress1 = userDetails.getAddressLine1();
            shipAddress2 = userDetails.getAddressLine2();
            shipCity = userDetails.getCity();
            shipPostal = userDetails.getPostalCode();
            shipCountry = userDetails.getCountry();
        }

        // 7. Build InvoiceData
        String invoiceNumber = generateInvoiceNumber();
        BigDecimal totalAmount = BigDecimal.valueOf(intent.getAmount() / 100.0);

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

        // 8. Create Order in database
        Order order = orderService.createOrder(user);

        // Add billing address
        orderService.addBillingAddress(order,
            shipFirstName + " " + shipLastName,
            shipAddress1,
            shipCity,
            shipPostal,
            shipCountry);

        // Add shipping address
        orderService.addShippingAddress(order,
            shipFirstName + " " + shipLastName,
            shipAddress1,
            shipCity,
            shipPostal,
            shipCountry);

        // 9. Process subscription if present
        if (cartSubscription != null) {
            invoice.setSubscriptionName(cartSubscription.getName());
            invoice.setSubscriptionPrice(cartSubscription.getPrice());
            try {
                activateSubscription(user, cartSubscription);
                log.info("Subscription activated for user: {} - Plan: {}", user.getEmail(), cartSubscription.getName());
            } catch (Exception e) {
                log.error("Failed to activate subscription for user: {}", user.getEmail(), e);
            }
        }

        // 10. Process subscription upgrade if present
        if (upgradeItem != null) {
            invoice.setSubscriptionName(upgradeItem.getDescription());
            invoice.setSubscriptionPrice(upgradeItem.getPrice());
            try {
                Plan upgradePlan = planRepository.findById(upgradeItem.getNewPlanId())
                        .orElseThrow(() -> new RuntimeException("Upgrade plan not found"));
                activateSubscription(user, upgradePlan);
                log.info("Subscription upgraded for user: {} - Plan: {}", user.getEmail(), upgradePlan.getName());
            } catch (Exception e) {
                log.error("Failed to upgrade subscription for user: {}", user.getEmail(), e);
            }
        }

        // 11. Process cart items
        if (cart != null && !cart.isEmpty()) {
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
        }

        // 12. Finalize order - recalculate totals, add invoice and payment
        order.recalculateTotals();
        orderService.addInvoice(order, invoiceNumber);
        orderService.addPayment(order, "Stripe", paymentIntentId, order.getTotalAmount());
        order.setStatus(OrderStatus.CONFIRMED);
        orderService.saveOrder(order);

        log.info("Order placed via Stripe: {} (Order ID: {}) by user: {}", invoiceNumber, order.getId(), user.getEmail());

        // 13. Generate PDF invoice
        byte[] pdfInvoice = pdfInvoiceService.generateInvoicePdf(invoice);
        log.info("Generated PDF invoice for order: {}", invoiceNumber);

        // 14. Send invoice emails
        try {
            emailService.sendInvoiceEmails(invoice, pdfInvoice);
            log.info("Invoice emails sent for order: {}", invoiceNumber);
        } catch (Exception e) {
            log.error("Failed to send invoice emails for order: {}", invoiceNumber, e);
        }

        // 15. Clear session data
        session.removeAttribute("cart");
        session.removeAttribute("cartSubscription");
        session.removeAttribute("subscriptionUpgrade");
        session.removeAttribute("pendingShippingDetails");
        session.setAttribute("lastInvoice", invoice);
        session.setAttribute(processedPaymentKey, true); // Mark as processed

        // 16. Expose to Thymeleaf
        model.addAttribute("invoice", invoice);
        model.addAttribute("user", user);
        model.addAttribute("cartItemCount", 0);

        log.info("Payment successful, invoice generated and emails sent: {}", invoice.getInvoiceNumber());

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
            subscription.setPaymentMethod("CARD");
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
            subscription.setPaymentMethod("CARD");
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
            String serialNumber = serialNumberService.generateSerialNumber(deviceId);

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
