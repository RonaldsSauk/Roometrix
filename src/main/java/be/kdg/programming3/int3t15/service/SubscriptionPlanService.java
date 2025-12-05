package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.SubscriptionPlan;

import java.util.List;
import java.util.Optional;

/**
 * Service for managing subscription plans
 */
public interface SubscriptionPlanService {

    /**
     * Get all active subscription plans for display in pricing pages
     * @return List of active subscription plans
     */
    List<SubscriptionPlan> getAllActivePlans();
    /**
     * Get all subscription plans (including inactive) - for admin panel
     * @return List of all subscription plans
     */
    List<SubscriptionPlan> getAllPlans();

    /**
     * Get a subscription plan by ID
     * @param id Plan ID
     * @return Optional containing the plan if found
     */
    Optional<SubscriptionPlan> getPlanById(Long id);

    /**
     * Save or update a subscription plan
     * @param plan Plan to save
     * @return Saved plan
     */
    SubscriptionPlan savePlan(SubscriptionPlan plan);

    /**
     * Delete a subscription plan by ID
     * @param id Plan ID
     */
    void deletePlan(Long id);

    /**
     * Get plan icon/emoji based on plan title
     * @param title Plan title
     * @return Emoji icon
     */
    String getPlanIcon(String title);
}

