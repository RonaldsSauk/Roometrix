package be.kdg.programming3.int3t15.dto;


public class CreatePaymentRequest {
    private Long subscriptionId;
    private Long amount; // in cents
    private String currency = "eur";

    public CreatePaymentRequest() {}

    public CreatePaymentRequest(Long subscriptionId, Long amount, String currency) {
        this.subscriptionId = subscriptionId;
        this.amount = amount;
        this.currency = currency;
    }

    public Long getSubscriptionId() { return subscriptionId; }
    public void setSubscriptionId(Long subscriptionId) { this.subscriptionId = subscriptionId; }

    public Long getAmount() { return amount; }
    public void setAmount(Long amount) { this.amount = amount; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
}

