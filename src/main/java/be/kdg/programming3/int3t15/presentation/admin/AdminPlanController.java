package be.kdg.programming3.int3t15.presentation.admin;

import be.kdg.programming3.int3t15.domain.Plan;
import be.kdg.programming3.int3t15.domain.PlanBulletPoint;
import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.repository.PlanBulletPointRepository;
import be.kdg.programming3.int3t15.service.PlanServiceImpl;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller for subscription plan management in admin panel.
 * Handles CRUD operations for plans and their bullet points.
 *
 */
@Controller
@Slf4j
@RequestMapping("/admin")
public class AdminPlanController extends AdminBaseController {

    private final PlanServiceImpl planServiceImpl;
    private final PlanBulletPointRepository planBulletPointRepository;

    public AdminPlanController(PlanServiceImpl planServiceImpl,
                               PlanBulletPointRepository planBulletPointRepository) {
        this.planServiceImpl = planServiceImpl;
        this.planBulletPointRepository = planBulletPointRepository;
    }

    /**
     * Subscription Plans Management Page - displays all plans for CRUD operations.
     */
    @GetMapping("/subscription-plans")
    public String showPlansPage(HttpSession session, Model model) {
        if (!checkAdmin(session, model)) {
            return "redirect:/login";
        }

        User user = getLoggedInUser(session);
        List<Plan> plans = planServiceImpl.getAllPlans();
        model.addAttribute("plans", plans);
        model.addAttribute("planService", planServiceImpl);
        model.addAttribute("user", user);

        log.info("Admin {} viewing subscription plans management with {} plans", user.getEmail(), plans.size());
        return "admin/admin-subscription-plans";
    }

    /**
     * Create a new subscription plan.
     */
    @PostMapping("/subscription-plans/create")
    public String createPlan(@RequestParam String title,
                             @RequestParam BigDecimal pricePerMonth,
                             @RequestParam(required = false) String shortDescription,
                             @RequestParam(required = false, defaultValue = "0") BigDecimal discount,
                             @RequestParam(defaultValue = "true") boolean active,
                             @RequestParam(defaultValue = "false") boolean accessOccupancy,
                             @RequestParam(defaultValue = "false") boolean accessAnalytics,
                             @RequestParam(defaultValue = "false") boolean accessForecast,
                             @RequestParam(defaultValue = "false") boolean accessTrends,
                             @RequestParam(defaultValue = "false") boolean accessCorrelation,
                             @RequestParam(defaultValue = "false") boolean accessDistribution,
                             @RequestParam(defaultValue = "false") boolean accessAlerts,
                             RedirectAttributes redirectAttributes,
                             HttpSession session) {
        if (!checkAdmin(session, new ExtendedModelMap())) {
            return "redirect:/login";
        }

        User user = getLoggedInUser(session);

        try {
            Plan plan = new Plan(title, pricePerMonth, shortDescription);
            plan.setActive(active);
            plan.setDiscount(discount);
            plan.setAccessOccupancy(accessOccupancy);
            plan.setAccessAnalytics(accessAnalytics);
            plan.setAccessForecast(accessForecast);
            plan.setAccessTrends(accessTrends);
            plan.setAccessCorrelation(accessCorrelation);
            plan.setAccessDistribution(accessDistribution);
            plan.setAccessAlerts(accessAlerts);
            planServiceImpl.savePlan(plan);

            redirectAttributes.addFlashAttribute("success", "Subscription plan '" + title + "' created successfully!");
            log.info("Admin {} created subscription plan: {}", user.getEmail(), title);
        } catch (Exception e) {
            log.error("Error creating subscription plan", e);
            redirectAttributes.addFlashAttribute("error", "Failed to create subscription plan: " + e.getMessage());
        }

        return "redirect:/admin/subscription-plans";
    }

    /**
     * Update an existing subscription plan.
     */
    @PostMapping("/subscription-plans/update")
    public String updatePlan(@RequestParam Long planId,
                             @RequestParam String title,
                             @RequestParam BigDecimal pricePerMonth,
                             @RequestParam(required = false) String shortDescription,
                             @RequestParam(required = false, defaultValue = "0") BigDecimal discount,
                             @RequestParam(defaultValue = "true") boolean active,
                             @RequestParam(defaultValue = "false") boolean accessOccupancy,
                             @RequestParam(defaultValue = "false") boolean accessAnalytics,
                             @RequestParam(defaultValue = "false") boolean accessForecast,
                             @RequestParam(defaultValue = "false") boolean accessTrends,
                             @RequestParam(defaultValue = "false") boolean accessCorrelation,
                             @RequestParam(defaultValue = "false") boolean accessDistribution,
                             @RequestParam(defaultValue = "false") boolean accessAlerts,
                             RedirectAttributes redirectAttributes,
                             HttpSession session) {
        if (!checkAdmin(session, new ExtendedModelMap())) {
            return "redirect:/login";
        }

        User user = getLoggedInUser(session);

        try {
            Plan plan = planServiceImpl.getPlanById(planId)
                    .orElseThrow(() -> new IllegalArgumentException("Subscription plan not found"));

            plan.setName(title);
            plan.setPrice(pricePerMonth);
            plan.setDescription(shortDescription);
            plan.setDiscount(discount);
            plan.setActive(active);
            plan.setAccessOccupancy(accessOccupancy);
            plan.setAccessAnalytics(accessAnalytics);
            plan.setAccessForecast(accessForecast);
            plan.setAccessTrends(accessTrends);
            plan.setAccessCorrelation(accessCorrelation);
            plan.setAccessDistribution(accessDistribution);
            plan.setAccessAlerts(accessAlerts);
            planServiceImpl.savePlan(plan);

            redirectAttributes.addFlashAttribute("success", "Subscription plan '" + title + "' updated successfully!");
            log.info("Admin {} updated subscription plan: {}", user.getEmail(), title);
        } catch (Exception e) {
            log.error("Error updating subscription plan", e);
            redirectAttributes.addFlashAttribute("error", "Failed to update subscription plan: " + e.getMessage());
        }

        return "redirect:/admin/subscription-plans";
    }

    /**
     * Delete a subscription plan.
     */
    @PostMapping("/subscription-plans/delete")
    public String deletePlan(@RequestParam Long planId,
                             RedirectAttributes redirectAttributes,
                             HttpSession session) {
        if (!checkAdmin(session, new ExtendedModelMap())) {
            return "redirect:/login";
        }

        User user = getLoggedInUser(session);

        try {
            Plan plan = planServiceImpl.getPlanById(planId)
                    .orElseThrow(() -> new IllegalArgumentException("Subscription plan not found"));

            String planTitle = plan.getName();
            planServiceImpl.deletePlan(planId);

            redirectAttributes.addFlashAttribute("success", "Subscription plan '" + planTitle + "' deleted successfully!");
            log.info("Admin {} deleted subscription plan: {}", user.getEmail(), planTitle);
        } catch (Exception e) {
            log.error("Error deleting subscription plan", e);
            redirectAttributes.addFlashAttribute("error", "Failed to delete subscription plan: " + e.getMessage());
        }

        return "redirect:/admin/subscription-plans";
    }

    /**
     * Toggle subscription plan active status.
     */
    @PostMapping("/subscription-plans/toggle-active")
    public String togglePlanActive(@RequestParam Long planId,
                                   RedirectAttributes redirectAttributes,
                                   HttpSession session) {
        if (!checkAdmin(session, new ExtendedModelMap())) {
            return "redirect:/login";
        }

        User user = getLoggedInUser(session);

        try {
            Plan plan = planServiceImpl.getPlanById(planId)
                    .orElseThrow(() -> new IllegalArgumentException("Subscription plan not found"));

            plan.setActive(!plan.isActive());
            planServiceImpl.savePlan(plan);

            String status = plan.isActive() ? "activated" : "deactivated";
            redirectAttributes.addFlashAttribute("success", "Subscription plan '" + plan.getName() + "' " + status + "!");
            log.info("Admin {} {} subscription plan: {}", user.getEmail(), status, plan.getName());
        } catch (Exception e) {
            log.error("Error toggling subscription plan active status", e);
            redirectAttributes.addFlashAttribute("error", "Failed to update subscription plan status: " + e.getMessage());
        }

        return "redirect:/admin/subscription-plans";
    }

    /**
     * Duplicate a subscription plan.
     */
    @PostMapping("/subscription-plans/{id}/duplicate")
    public String duplicatePlan(@PathVariable Long id,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        if (!checkAdmin(session, new ExtendedModelMap())) {
            return "redirect:/login";
        }

        User user = getLoggedInUser(session);

        try {
            Plan original = planServiceImpl.getPlanById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Subscription plan not found"));

            Plan duplicate = new Plan(
                original.getName() + " (Copy)",
                original.getPrice(),
                original.getDescription()
            );
            duplicate.setActive(original.isActive());
            duplicate.setDiscount(original.getDiscount());
            duplicate.setMaxDevices(original.getMaxDevices());
            duplicate.setDurationMonths(original.getDurationMonths());

            Plan savedDuplicate = planServiceImpl.savePlan(duplicate);

            // Copy bullet points
            if (original.getBulletPoints() != null && !original.getBulletPoints().isEmpty()) {
                for (PlanBulletPoint bp : original.getBulletPoints()) {
                    PlanBulletPoint newBp = new PlanBulletPoint(savedDuplicate, bp.getText(), bp.getDisplayOrder());
                    planBulletPointRepository.save(newBp);
                }
            }

            redirectAttributes.addFlashAttribute("success", "Subscription plan '" + original.getName() + "' duplicated successfully!");
            log.info("Admin {} duplicated subscription plan: {}", user.getEmail(), original.getName());
        } catch (Exception e) {
            log.error("Error duplicating subscription plan", e);
            redirectAttributes.addFlashAttribute("error", "Failed to duplicate subscription plan: " + e.getMessage());
        }

        return "redirect:/admin/subscription-plans";
    }

    // ==================== BULLET POINTS ====================

    /**
     * Add bullet point to subscription plan (AJAX).
     */
    @PostMapping("/subscription-plans/bullet-points/add")
    @ResponseBody
    public Map<String, Object> addPlanBulletPoint(@RequestBody Map<String, Object> payload,
                                                   HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        if (!checkAdmin(session, new ExtendedModelMap())) {
            response.put("success", false);
            response.put("message", "Unauthorized");
            return response;
        }

        User user = getLoggedInUser(session);

        try {
            Long planId = Long.valueOf(payload.get("entityId").toString());
            String text = payload.get("text").toString();
            Integer displayOrder = payload.get("displayOrder") != null
                ? Integer.parseInt(payload.get("displayOrder").toString()) : 0;

            Plan plan = planServiceImpl.getPlanById(planId)
                    .orElseThrow(() -> new IllegalArgumentException("Subscription plan not found"));

            PlanBulletPoint bulletPoint = new PlanBulletPoint(plan, text, displayOrder);
            PlanBulletPoint saved = planBulletPointRepository.save(bulletPoint);

            response.put("success", true);
            response.put("bulletPointId", saved.getId());
            response.put("message", "Bullet point added successfully");
            log.info("Admin {} added bullet point to subscription plan: {}", user.getEmail(), plan.getName());
        } catch (Exception e) {
            log.error("Error adding bullet point to subscription plan", e);
            response.put("success", false);
            response.put("message", "Failed to add bullet point: " + e.getMessage());
        }

        return response;
    }

    /**
     * Delete bullet point from subscription plan (AJAX).
     */
    @PostMapping("/subscription-plans/bullet-points/delete")
    @ResponseBody
    public Map<String, Object> deletePlanBulletPoint(@RequestBody Map<String, Object> payload,
                                                      HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        if (!checkAdmin(session, new ExtendedModelMap())) {
            response.put("success", false);
            response.put("message", "Unauthorized");
            return response;
        }

        User user = getLoggedInUser(session);

        try {
            Long bulletPointId = Long.valueOf(payload.get("bulletPointId").toString());
            planBulletPointRepository.deleteById(bulletPointId);

            response.put("success", true);
            response.put("message", "Bullet point deleted successfully");
            log.info("Admin {} deleted subscription plan bullet point: {}", user.getEmail(), bulletPointId);
        } catch (Exception e) {
            log.error("Error deleting bullet point from subscription plan", e);
            response.put("success", false);
            response.put("message", "Failed to delete bullet point: " + e.getMessage());
        }

        return response;
    }

    /**
     * Get bullet points for a subscription plan (AJAX).
     */
    @GetMapping("/subscription-plans/{id}/bullet-points")
    @ResponseBody
    public List<PlanBulletPoint> getPlanBulletPoints(@PathVariable Long id) {
        Plan plan = planServiceImpl.getPlanById(id).orElse(null);
        if (plan != null) {
            return plan.getBulletPoints();
        }
        return new ArrayList<>();
    }

    /**
     * Update bullet point order for a subscription plan (drag-and-drop).
     */
    @PostMapping("/subscription-plans/bullet-points/reorder")
    @ResponseBody
    public Map<String, Object> reorderPlanBulletPoints(@RequestBody Map<String, Object> payload,
                                                        HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        if (!checkAdmin(session, new ExtendedModelMap())) {
            response.put("success", false);
            response.put("message", "Unauthorized");
            return response;
        }

        try {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> orderedItems = (List<Map<String, Object>>) payload.get("items");

            for (Map<String, Object> item : orderedItems) {
                Long bulletPointId = Long.valueOf(item.get("id").toString());
                Integer newOrder = Integer.valueOf(item.get("order").toString());

                planBulletPointRepository.findById(bulletPointId).ifPresent(bp -> {
                    bp.setDisplayOrder(newOrder);
                    planBulletPointRepository.save(bp);
                });
            }

            response.put("success", true);
            response.put("message", "Order updated successfully");
        } catch (Exception e) {
            log.error("Error reordering plan bullet points", e);
            response.put("success", false);
            response.put("message", "Failed to update order: " + e.getMessage());
        }

        return response;
    }
}

