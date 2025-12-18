package be.kdg.programming3.int3t15.service;

import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;

import java.util.Map;

public interface StripeService {
     PaymentIntent createPaymentIntent(long amount, String currency, Long subscriptionId)throws StripeException;

    Map<String, Object> clientSecretResponse(PaymentIntent pi);
}
