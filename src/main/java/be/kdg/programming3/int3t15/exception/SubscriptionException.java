package be.kdg.programming3.int3t15.exception;

/**
 * Exception thrown when subscription operations fail.
 * This includes upgrade/downgrade failures, payment issues, etc.
 *
 */
public class SubscriptionException extends RuntimeException {

    private final Long userId;
    private final Long planId;
    private final SubscriptionFailureReason reason;

    public enum SubscriptionFailureReason {
        NO_ACTIVE_SUBSCRIPTION("No active subscription found"),
        ALREADY_SUBSCRIBED("User already has this subscription plan"),
        PLAN_NOT_AVAILABLE("Selected plan is not available"),
        DOWNGRADE_NOT_ALLOWED("Downgrade not allowed - too many active devices"),
        PENDING_CHANGE_EXISTS("A pending subscription change already exists"),
        PAYMENT_FAILED("Payment processing failed"),
        SUBSCRIPTION_EXPIRED("Subscription has expired");

        private final String message;

        SubscriptionFailureReason(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }
    }

    public SubscriptionException(Long userId, Long planId, SubscriptionFailureReason reason) {
        super(reason.getMessage());
        this.userId = userId;
        this.planId = planId;
        this.reason = reason;
    }

    public SubscriptionException(String message) {
        super(message);
        this.userId = null;
        this.planId = null;
        this.reason = null;
    }

    public Long getUserId() {
        return userId;
    }

    public Long getPlanId() {
        return planId;
    }

    public SubscriptionFailureReason getReason() {
        return reason;
    }
}

