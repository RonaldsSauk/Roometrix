package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.Plan;

import java.util.List;
import java.util.Optional;

/**
 * Service for managing subscription plans
 */
public interface PlanService {
    /**
     * Get all active subscription plans for display in pricing pages
     * @return List of active subscription plans
     */
    List<Plan> getAllActivePlans();

    /**
     * Get all subscription plans (including inactive) - for admin panel
     * @return List of all subscription plans
     */
    List<Plan> getAllPlans();

    /**
     * Get a subscription plan by ID
     * @param id Plan ID
     * @return Optional containing the plan if found
     */
    Optional<Plan> getPlanById(Long id);

    /**
     * Save or update a subscription plan
     * @param plan Plan to save
     * @return Saved plan
     */
    Plan savePlan(Plan plan);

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

