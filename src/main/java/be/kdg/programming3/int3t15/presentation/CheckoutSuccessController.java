package be.kdg.programming3.int3t15.presentation;

import be.kdg.programming3.int3t15.dto.InvoiceData;
import com.stripe.Stripe;
import com.stripe.model.PaymentIntent;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.UUID;

@Controller
@Slf4j
public class CheckoutSuccessController {

    @Value("${stripe.api.key}")
    private String stripeSecretKey;

    @PostConstruct
    void init() {
        Stripe.apiKey = stripeSecretKey;
    }

    @GetMapping("/pages/checkout/success")
    public String paymentSuccess(
            @RequestParam("payment_intent") String paymentIntentId,
            @RequestParam("redirect_status") String status,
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

        // 3. Build InvoiceData (IN MEMORY — no DB)
        InvoiceData invoice = new InvoiceData();
        invoice.setInvoiceNumber("INV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        invoice.setTotalAmount(BigDecimal.valueOf(intent.getAmount() / 100.0));

        // Customer / shipping (placeholder for now)
        invoice.setShippingFirstName("John");
        invoice.setShippingLastName("Doe");
        invoice.setShippingAddressLine1("Example Street 1");
        invoice.setShippingCity("Antwerp");
        invoice.setShippingPostalCode("2000");
        invoice.setShippingCountry("Belgium");

        // Optional: subscription info from metadata
        if (intent.getMetadata() != null && intent.getMetadata().containsKey("subscription_name")) {
            invoice.setSubscriptionName(intent.getMetadata().get("subscription_name"));
            invoice.setSubscriptionPrice(invoice.getTotalAmount());
        }

        // Optional: demo item
        invoice.addItem(
                "Room Sensor Kit",
                1,
                invoice.getTotalAmount(),
                invoice.getTotalAmount()
        );

        // 4. Expose to Thymeleaf
        model.addAttribute("invoice", invoice);

        log.info("Payment successful, invoice generated: {}", invoice.getInvoiceNumber());

        // 5. RETURN YOUR EXISTING PAGE
        return "shop/order-confirmation";
    }
}

