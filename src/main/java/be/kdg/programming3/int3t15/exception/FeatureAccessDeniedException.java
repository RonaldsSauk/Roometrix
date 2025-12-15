package be.kdg.programming3.int3t15.exception;

/**
 * Exception thrown when a user tries to access a feature that requires a higher subscription tier.
 */
public class FeatureAccessDeniedException extends RuntimeException {

    private final String featureName;
    private final String requiredPlan;
    private final Long userId;

    public FeatureAccessDeniedException(String featureName) {
        super("Access to feature '" + featureName + "' is not included in your current subscription plan.");
        this.featureName = featureName;
        this.requiredPlan = null;
        this.userId = null;
    }

    public FeatureAccessDeniedException(String featureName, String requiredPlan) {
        super("Access to feature '" + featureName + "' requires the '" + requiredPlan + "' plan or higher.");
        this.featureName = featureName;
        this.requiredPlan = requiredPlan;
        this.userId = null;
    }

    public FeatureAccessDeniedException(String featureName, String requiredPlan, Long userId) {
        super("User " + userId + " does not have access to feature '" + featureName + "'. Requires '" + requiredPlan + "' plan or higher.");
        this.featureName = featureName;
        this.requiredPlan = requiredPlan;
        this.userId = userId;
    }

    public String getFeatureName() {
        return featureName;
    }

    public String getRequiredPlan() {
        return requiredPlan;
    }

    public Long getUserId() {
        return userId;
    }
}
