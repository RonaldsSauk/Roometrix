package be.kdg.programming3.int3t15.presentation;


import be.kdg.programming3.int3t15.domain.Enums.SubscriptionStatus;
import be.kdg.programming3.int3t15.dto.CreatePaymentRequest;
import be.kdg.programming3.int3t15.repository.SubscriptionRepository;
import be.kdg.programming3.int3t15.service.StripeService;
import be.kdg.programming3.int3t15.service.StripeServiceImpl;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.net.Webhook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("api/payments/stripe")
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
                    return ResponseEntity
                            .status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body(Map.of("error", e.getMessage()));
                }
    }


    @PostMapping("/webhook")
    public ResponseEntity<String> handleStripeWebhook(
            @RequestHeader("Stripe-Signiture") String sigHeader,
            @RequestBody String payload
    ) {
        Event event;

        try {
            event = Webhook.constructEvent(payload,sigHeader,webhookSecret);
        } catch (SignatureVerificationException e){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid signature");
        }

        if ("payment_intent.succeeded".equals(event.getType())) {
            PaymentIntent pi = (PaymentIntent)
                    event.getDataObjectDeserializer()
                            .getObject()
                            .orElse(null);

            if (pi != null && pi.getMetadata() != null) {
                String subIdStr = pi.getMetadata().get("subscription_id");

                if (subIdStr != null && !subIdStr.isBlank()) {
                    try {
                        Long subId = Long.valueOf(subIdStr);
                        subscriptionRepository.findById(subId).ifPresent(sub ->{
                            sub.setStatus(SubscriptionStatus.ACTIVE);
                            sub.setPaymentMethod("CARD");
                            sub.setUpdatedAt(LocalDateTime.now());
                            subscriptionRepository.save(sub);
                        });
                    } catch (NumberFormatException ignored) {}
                }
            }

        }

        return ResponseEntity.ok("Received");
    }
}
