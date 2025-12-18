package be.kdg.programming3.int3t15.presentation;


import be.kdg.programming3.int3t15.domain.Enums.SubscriptionStatus;
import be.kdg.programming3.int3t15.dto.CreatePaymentRequest;
import be.kdg.programming3.int3t15.repository.SubscriptionRepository;
import be.kdg.programming3.int3t15.service.StripeService;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.net.Webhook;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("api/payments/stripe")
@Slf4j
public class StripeController {

    private final StripeService stripeService;
    private final SubscriptionRepository subscriptionRepository;
    private final String webhookSecret;

    public StripeController(StripeService stripeService,
                            SubscriptionRepository subscriptionRepository,
                            @Value("${stripe.webhookSecret}") String webhookSecret) {
        this.stripeService = stripeService;
        this.subscriptionRepository = subscriptionRepository;
        this.webhookSecret = webhookSecret;
    }

    @PostMapping("/create-payment-intent")
    public ResponseEntity<?> createPaymentIntent(
            @RequestBody CreatePaymentRequest request
            ) {
                try{
                    if(request.getAmount() == null || request.getAmount() <=0){
                        return ResponseEntity.badRequest().body(Map.of("error", "Invalid amount"));
                    }

                    PaymentIntent pi = stripeService.createPaymentIntent(
                            request.getAmount(),
                            request.getCurrency() == null? "eur" : request.getCurrency(),
                            request.getSubscriptionId()
                    );

                    return ResponseEntity.ok(
                            stripeService.clientSecretResponse(pi)
                    );


                } catch (StripeException e){
                    log.error("Failed to create PaymentIntent: {}", e.getMessage());
                    return ResponseEntity
                            .status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body(Map.of("error", e.getMessage()));
                }
    }


    @PostMapping("/webhook")
    public ResponseEntity<String> handleStripeWebhook(
            @RequestHeader("Stripe-Signature") String sigHeader,
            @RequestBody String payload
    ) {
        Event event;

        try {
            event = Webhook.constructEvent(payload, sigHeader, webhookSecret);
        } catch (SignatureVerificationException e){
            log.error("Webhook signature verification failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid signature");
        }

        log.info("Received Stripe webhook event: {}", event.getType());

        switch (event.getType()) {
            case "payment_intent.succeeded" -> handlePaymentSucceeded(event);
            case "payment_intent.payment_failed" -> handlePaymentFailed(event);
            default -> log.info("Unhandled event type: {}", event.getType());
        }

        return ResponseEntity.ok("Received");
    }

    private void handlePaymentSucceeded(Event event) {
        PaymentIntent pi = (PaymentIntent) event.getDataObjectDeserializer()
                .getObject()
                .orElse(null);

        if (pi != null) {
            log.info("Payment succeeded: {} - Amount: {} {}",
                    pi.getId(), pi.getAmount(), pi.getCurrency());

            if (pi.getMetadata() != null) {
                String subIdStr = pi.getMetadata().get("subscription_id");

                if (subIdStr != null && !subIdStr.isBlank()) {
                    try {
                        Long subId = Long.valueOf(subIdStr);
                        subscriptionRepository.findById(subId).ifPresent(sub -> {
                            sub.setStatus(SubscriptionStatus.ACTIVE);
                            sub.setPaymentMethod("CARD");
                            sub.setUpdatedAt(LocalDateTime.now());
                            subscriptionRepository.save(sub);
                            log.info("Subscription {} activated via webhook", subId);
                        });
                    } catch (NumberFormatException e) {
                        log.warn("Invalid subscription_id in metadata: {}", subIdStr);
                    }
                }
            }
        }
    }

    private void handlePaymentFailed(Event event) {
        PaymentIntent pi = (PaymentIntent) event.getDataObjectDeserializer()
                .getObject()
                .orElse(null);

        if (pi != null) {
            String failureMessage = pi.getLastPaymentError() != null
                    ? pi.getLastPaymentError().getMessage()
                    : "Unknown error";

            log.error("Payment failed: {} - Reason: {}", pi.getId(), failureMessage);

            // Update subscription status if applicable
            if (pi.getMetadata() != null) {
                String subIdStr = pi.getMetadata().get("subscription_id");
                if (subIdStr != null && !subIdStr.isBlank()) {
                    try {
                        Long subId = Long.valueOf(subIdStr);
                        subscriptionRepository.findById(subId).ifPresent(sub -> {
                            sub.setStatus(SubscriptionStatus.PAYMENT_FAILED);
                            sub.setUpdatedAt(LocalDateTime.now());
                            subscriptionRepository.save(sub);
                            log.info("Subscription {} marked as PAYMENT_FAILED", subId);
                        });
                    } catch (NumberFormatException e) {
                        log.warn("Invalid subscription_id in metadata: {}", subIdStr);
                    }
                }
            }
        }
    }

    /**
     * Save shipping details to session before Stripe redirect.
     */
    @PostMapping("/save-shipping")
    public ResponseEntity<?> saveShippingDetails(
            @RequestBody Map<String, String> shippingData,
            HttpSession session
    ) {
        session.setAttribute("pendingShippingDetails", shippingData);
        return ResponseEntity.ok(Map.of("status", "saved"));
    }
}