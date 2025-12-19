package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.Plan;
import be.kdg.programming3.int3t15.repository.PlanRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for PlanService.
 * Tests plan management functionality.
 *
 * Based on User Stories:
 * - View list of all products and plans
 * - Create, edit and delete plans
 * - Duplicate existing plans
 * - Deactivate outdated plans
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Plan Service Tests")
class PlanServiceTest {

    @Mock
    private PlanRepository planRepository;

    @InjectMocks
    private PlanServiceImpl planService;

    private Plan basicPlan;
    private Plan proPlan;
    private Plan enterprisePlan;

    @BeforeEach
    void setUp() {
        basicPlan = createPlan(1L, "Basic", new BigDecimal("9.99"), true);
        proPlan = createPlan(2L, "Professional", new BigDecimal("29.99"), true);
        enterprisePlan = createPlan(3L, "Enterprise", new BigDecimal("99.99"), true);
    }

    private Plan createPlan(Long id, String name, BigDecimal price, boolean active) {
        Plan plan = new Plan(name, price, name + " description");
        plan.setActive(active);
        // Note: In real tests, you'd need to set the ID via reflection or a test constructor
        return plan;
    }

    @Nested
    @DisplayName("Get Plans Tests")
    class GetPlansTests {

        @Test
        @DisplayName("Should return all active plans")
        void shouldReturnAllActivePlans() {
            // Given
            when(planRepository.findByActiveTrueOrderByPriceAsc()).thenReturn(Arrays.asList(basicPlan, proPlan));

            // When
            List<Plan> activePlans = planService.getAllActivePlans();

            // Then
            assertNotNull(activePlans);
            assertEquals(2, activePlans.size());
            assertTrue(activePlans.stream().allMatch(Plan::isActive));
            verify(planRepository).findByActiveTrueOrderByPriceAsc();
        }

        @Test
        @DisplayName("Should return empty list when no active plans")
        void shouldReturnEmptyListWhenNoActivePlans() {
            // Given
            when(planRepository.findByActiveTrueOrderByPriceAsc()).thenReturn(List.of());

            // When
            List<Plan> activePlans = planService.getAllActivePlans();

            // Then
            assertNotNull(activePlans);
            assertTrue(activePlans.isEmpty());
        }

        @Test
        @DisplayName("Should return all plans including inactive")
        void shouldReturnAllPlansIncludingInactive() {
            // Given
            Plan inactivePlan = createPlan(4L, "Legacy", new BigDecimal("14.99"), false);
            when(planRepository.findAllWithBulletPoints()).thenReturn(Arrays.asList(basicPlan, proPlan, inactivePlan));

            // When
            List<Plan> allPlans = planService.getAllPlans();

            // Then
            assertNotNull(allPlans);
            assertEquals(3, allPlans.size());
        }

        @Test
        @DisplayName("Should get plan by ID")
        void shouldGetPlanById() {
            // Given
            when(planRepository.findByIdWithBulletPoints(1L)).thenReturn(Optional.of(basicPlan));

            // When
            Optional<Plan> result = planService.getPlanById(1L);

            // Then
            assertTrue(result.isPresent());
            assertEquals("Basic", result.get().getName());
        }

        @Test
        @DisplayName("Should return empty when plan not found")
        void shouldReturnEmptyWhenPlanNotFound() {
            // Given
            when(planRepository.findByIdWithBulletPoints(999L)).thenReturn(Optional.empty());

            // When
            Optional<Plan> result = planService.getPlanById(999L);

            // Then
            assertFalse(result.isPresent());
        }
    }

    @Nested
    @DisplayName("Save Plan Tests")
    class SavePlanTests {

        @Test
        @DisplayName("Should save new plan")
        void shouldSaveNewPlan() {
            // Given
            Plan newPlan = new Plan("New Plan", new BigDecimal("19.99"), "New description");
            when(planRepository.save(any(Plan.class))).thenReturn(newPlan);

            // When
            Plan savedPlan = planService.savePlan(newPlan);

            // Then
            assertNotNull(savedPlan);
            assertEquals("New Plan", savedPlan.getName());
            verify(planRepository).save(newPlan);
        }

        @Test
        @DisplayName("Should update existing plan")
        void shouldUpdateExistingPlan() {
            // Given
            basicPlan.setPrice(new BigDecimal("12.99"));
            when(planRepository.save(any(Plan.class))).thenReturn(basicPlan);

            // When
            Plan updatedPlan = planService.savePlan(basicPlan);

            // Then
            assertNotNull(updatedPlan);
            assertEquals(new BigDecimal("12.99"), updatedPlan.getPrice());
            verify(planRepository).save(basicPlan);
        }
    }

    @Nested
    @DisplayName("Delete Plan Tests")
    class DeletePlanTests {

        @Test
        @DisplayName("Should delete plan by ID")
        void shouldDeletePlanById() {
            // Given
            doNothing().when(planRepository).deleteById(1L);

            // When
            planService.deletePlan(1L);

            // Then
            verify(planRepository).deleteById(1L);
        }
    }

    @Nested
    @DisplayName("Plan Icon Tests")
    class PlanIconTests {

        @Test
        @DisplayName("Should return correct icon for Basic plan")
        void shouldReturnCorrectIconForBasic() {
            assertEquals("🆓", planService.getPlanIcon("Basic"));
            assertEquals("🆓", planService.getPlanIcon("basic"));
            assertEquals("🆓", planService.getPlanIcon("Free"));
            assertEquals("🆓", planService.getPlanIcon("Starter"));
        }

        @Test
        @DisplayName("Should return correct icon for Pro plan")
        void shouldReturnCorrectIconForPro() {
            assertEquals("⭐", planService.getPlanIcon("Pro"));
            assertEquals("⭐", planService.getPlanIcon("Professional"));
            assertEquals("⭐", planService.getPlanIcon("Premium"));
        }

        @Test
        @DisplayName("Should return correct icon for Enterprise plan")
        void shouldReturnCorrectIconForEnterprise() {
            assertEquals("🏢", planService.getPlanIcon("Enterprise"));
            assertEquals("🏢", planService.getPlanIcon("Business"));
            assertEquals("🏢", planService.getPlanIcon("Corporate"));
        }

        @Test
        @DisplayName("Should return correct icon for Ultimate plan")
        void shouldReturnCorrectIconForUltimate() {
            assertEquals("💎", planService.getPlanIcon("Ultimate"));
            assertEquals("💎", planService.getPlanIcon("Platinum"));
        }

        @Test
        @DisplayName("Should return correct icon for Plus plan")
        void shouldReturnCorrectIconForPlus() {
            assertEquals("➕", planService.getPlanIcon("Plus"));
            assertEquals("➕", planService.getPlanIcon("Advanced"));
        }

        @Test
        @DisplayName("Should return default icon for unknown plan")
        void shouldReturnDefaultIconForUnknown() {
            assertEquals("📋", planService.getPlanIcon("Unknown"));
            assertEquals("📋", planService.getPlanIcon("Random"));
        }
    }

    @Nested
    @DisplayName("Plan Feature Tests")
    class PlanFeatureTests {

        @Test
        @DisplayName("Plan should have default feature flags")
        void planShouldHaveDefaultFeatureFlags() {
            Plan plan = new Plan("Test", new BigDecimal("10.00"), "Test plan");

            // Default values should be false
            assertFalse(plan.getAccessOccupancy());
            assertFalse(plan.getAccessAnalytics());
            assertFalse(plan.getAccessForecast());
        }

        @Test
        @DisplayName("Plan features can be enabled")
        void planFeaturesCanBeEnabled() {
            Plan plan = new Plan("Test", new BigDecimal("10.00"), "Test plan");

            plan.setAccessOccupancy(true);
            plan.setAccessAnalytics(true);
            plan.setAccessAlerts(true);

            assertTrue(plan.getAccessOccupancy());
            assertTrue(plan.getAccessAnalytics());
            assertTrue(plan.getAccessAlerts());
        }
    }

    @Nested
    @DisplayName("Plan Discount Tests")
    class PlanDiscountTests {

        @Test
        @DisplayName("Plan should have zero discount by default")
        void planShouldHaveZeroDiscountByDefault() {
            Plan plan = new Plan("Test", new BigDecimal("10.00"), "Test plan");
            assertEquals(BigDecimal.ZERO, plan.getDiscount());
        }

        @Test
        @DisplayName("Discount should be applied correctly")
        void discountShouldBeAppliedCorrectly() {
            Plan plan = new Plan("Test", new BigDecimal("100.00"), "Test plan");
            plan.setDiscount(new BigDecimal("0.20")); // 20% discount

            BigDecimal effectivePrice = plan.getPrice()
                    .multiply(BigDecimal.ONE.subtract(plan.getDiscount()));

            assertEquals(new BigDecimal("80.00"), effectivePrice.setScale(2));
        }
    }
}

