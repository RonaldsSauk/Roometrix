package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.SubscriptionPlan;
import be.kdg.programming3.int3t15.repository.SubscriptionPlanRepository;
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
public class SubscriptionPlanServiceImpl implements SubscriptionPlanService {

    private final SubscriptionPlanRepository subscriptionPlanRepository;

    public SubscriptionPlanServiceImpl(SubscriptionPlanRepository subscriptionPlanRepository) {
        this.subscriptionPlanRepository = subscriptionPlanRepository;
    }

    @Transactional(readOnly = true)
    public List<SubscriptionPlan> getAllActivePlans() {
        log.info("Fetching all active subscription plans");
        return subscriptionPlanRepository.findByActiveTrue();
    }

    @Transactional(readOnly = true)
    public List<SubscriptionPlan> getAllPlans() {
        log.info("Fetching all subscription plans");
        return subscriptionPlanRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<SubscriptionPlan> getPlanById(Long id) {
        return subscriptionPlanRepository.findById(id);
    }

    public SubscriptionPlan savePlan(SubscriptionPlan plan) {
        log.info("Saving subscription plan: {}", plan.getTitle());
        return subscriptionPlanRepository.save(plan);
    }

    public void deletePlan(Long id) {
        log.info("Deleting subscription plan with id: {}", id);
        subscriptionPlanRepository.deleteById(id);
    }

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

