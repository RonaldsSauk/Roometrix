package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.Plan;
import be.kdg.programming3.int3t15.repository.PlanRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service for managing subscription plans
 */
@Service
@Slf4j
@Transactional
public class PlanServiceImpl implements PlanService {

    private final PlanRepository planRepository;

    public PlanServiceImpl(PlanRepository planRepository) {
        this.planRepository = planRepository;
    }

    /**
     * Get all active subscription plans for display in pricing pages
     * @return List of active subscription plans sorted by price (ascending)
     */
    @Transactional(readOnly = true)
    public List<Plan> getAllActivePlans() {
        log.info("Fetching all active subscription plans sorted by price");
        return planRepository.findByActiveTrueOrderByPriceAsc();
    }

    /**
     * Get all subscription plans (including inactive) - for admin panel
     * @return List of all subscription plans
     */
    @Transactional(readOnly = true)
    public List<Plan> getAllPlans() {
        log.info("Fetching all subscription plans with bullet points");
        return planRepository.findAllWithBulletPoints();
    }

    /**
     * Get a subscription plan by ID
     * @param id Plan ID
     * @return Optional containing the plan if found
     */
    @Transactional(readOnly = true)
    public Optional<Plan> getPlanById(Long id) {
        return planRepository.findByIdWithBulletPoints(id);
    }

    /**
     * Save or update a subscription plan
     * @param plan Plan to save
     * @return Saved plan
     */
    public Plan savePlan(Plan plan) {
        log.info("Saving subscription plan: {}", plan.getName());
        return planRepository.save(plan);
    }

    /**
     * Delete a subscription plan by ID
     * @param id Plan ID
     */
    public void deletePlan(Long id) {
        log.info("Deleting subscription plan with id: {}", id);
        planRepository.deleteById(id);
    }

    /**
     * Get plan icon/emoji based on plan title
     * @param title Plan title
     * @return Emoji icon
     */
    public String getPlanIcon(String title) {
        String lowerTitle = title.toLowerCase();

        if (lowerTitle.contains("free") || lowerTitle.contains("basic") || lowerTitle.contains("starter")) {
            return "🆓";
        } else if (lowerTitle.contains("premium") || lowerTitle.contains("pro") || lowerTitle.contains("professional")) {
            return "⭐";
        } else if (lowerTitle.contains("enterprise") || lowerTitle.contains("business") || lowerTitle.contains("corporate")) {
            return "🏢";
        } else if (lowerTitle.contains("ultimate") || lowerTitle.contains("platinum")) {
            return "💎";
        } else if (lowerTitle.contains("plus") || lowerTitle.contains("advanced")) {
            return "➕";
        } else {
            return "📋"; // Default icon
        }
    }
}

