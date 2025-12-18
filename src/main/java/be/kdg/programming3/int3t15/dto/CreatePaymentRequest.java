package be.kdg.programming3.int3t15.dto;

public class CreatePaymentRequest {

    private Long subscriptionId;
    private Long amount;
    private String currency = "eur";

    private InvoiceData invoice;

    public CreatePaymentRequest() {}

    public Long getSubscriptionId() {
        return subscriptionId;
    }
    public void setSubscriptionId(Long subscriptionId) {
        this.subscriptionId = subscriptionId;
    }
    public Long getAmount() {
        return amount;
    }
    public void setAmount(Long amount) {
        this.amount = amount;
    }
    public String getCurrency() {
        return currency;
    }
    public void setCurrency(String currency) {
        this.currency = currency;
    }
    public InvoiceData getInvoice() {
        return invoice;
    }
    public void setInvoice(InvoiceData invoice) {
        this.invoice = invoice;
    }
}
