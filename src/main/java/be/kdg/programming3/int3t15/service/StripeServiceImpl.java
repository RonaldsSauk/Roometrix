package be.kdg.programming3.int3t15.service;

import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;

import java.util.HashMap;
import java.util.Map;


@Service
public class StripeServiceImpl implements StripeService {

    public StripeServiceImpl(@Value("${stripe.api.key}") String apiKey) {
        Stripe.apiKey = apiKey;
    }

    public PaymentIntent createPaymentIntent(long amount, String currency, Long subscriptionId) throws StripeException {

        PaymentIntentCreateParams.Builder params = new PaymentIntentCreateParams.Builder()
                .setAmount(amount)
                .setCurrency(currency)
                .setAutomaticPaymentMethods(
                        PaymentIntentCreateParams.AutomaticPaymentMethods.builder()
                                .setEnabled(true)
                                .build()
                );
        if (subscriptionId != null) {
            params.putMetadata("subscription_id",String.valueOf(subscriptionId));
        }
        return PaymentIntent.create(params.build());
    }

    public Map<String, Object> clientSecretResponse(PaymentIntent pi){
        Map<String, Object> resp = new HashMap<>();
        resp.put("clientSecret", pi.getClientSecret());
        resp.put("id", pi.getId());
        resp.put("status", pi.getStatus());
        return resp;
    }
}
