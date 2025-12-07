package be.kdg.programming3.int3t15.service;


import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.stripe.Stripe;

import java.util.HashMap;
import java.util.Map;

@Service
public class StripeService {

    public StripeService(@Value("${stripe.api.key}") String apiKey) {
        // Initialize Stripe with the provided API key
        Stripe.apiKey = apiKey;
    }

    public PaymentIntent createPaymentIntent(long amount, String currency, Long subscriptionId) throws StripeException {
        PaymentIntentCreateParams.Builder params = PaymentIntentCreateParams.builder()
                .setAmount(amount)
                .setCurrency(currency)
                .putMetadata("subscription_id", subscriptionId == null ? "" : String.valueOf(subscriptionId))
                .setAutomaticPaymentMethods(PaymentIntentCreateParams.AutomaticPaymentMethods.builder().setEnabled(true).build());

        return PaymentIntent.create(params.build());
    }

    public Map<String, Object> clientSecretResponse(PaymentIntent pi) {
        Map<String, Object> resp = new HashMap<>();
        resp.put("clientSecret", pi.getClientSecret());
        resp.put("id", pi.getId());
        resp.put("status", pi.getStatus());
        return resp;
    }
}
