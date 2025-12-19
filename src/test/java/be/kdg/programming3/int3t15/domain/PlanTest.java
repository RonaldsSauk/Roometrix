package be.kdg.programming3.int3t15.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Plan domain entity.
 */
@DisplayName("Plan Entity Tests")
class PlanTest {

    @Nested
    @DisplayName("Plan Creation Tests")
    class PlanCreationTests {

        @Test
        @DisplayName("Should create plan with all required fields")
        void shouldCreatePlanWithAllFields() {
            Plan plan = new Plan("Basic", new BigDecimal("9.99"), "Basic plan description");

            assertEquals("Basic", plan.getName());
            assertEquals(new BigDecimal("9.99"), plan.getPrice());
            assertEquals("Basic plan description", plan.getDescription());
            assertTrue(plan.isActive());
        }

        @Test
        @DisplayName("Should create plan with default constructor")
        void shouldCreatePlanWithDefaultConstructor() {
            Plan plan = new Plan();

            assertNull(plan.getName());
            assertNull(plan.getPrice());
        }
    }

    @Nested
    @DisplayName("Plan Default Values Tests")
    class PlanDefaultValuesTests {

        @Test
        @DisplayName("Should have default max devices")
        void shouldHaveDefaultMaxDevices() {
            Plan plan = new Plan("Test", new BigDecimal("10.00"), "Description");

            assertEquals(10, plan.getMaxDevices());
        }

        @Test
        @DisplayName("Should have default duration months")
        void shouldHaveDefaultDurationMonths() {
            Plan plan = new Plan("Test", new BigDecimal("10.00"), "Description");

            assertEquals(1, plan.getDurationMonths());
        }

        @Test
        @DisplayName("Should be active by default")
        void shouldBeActiveByDefault() {
            Plan plan = new Plan("Test", new BigDecimal("10.00"), "Description");

            assertTrue(plan.isActive());
        }

        @Test
        @DisplayName("Should have zero discount by default")
        void shouldHaveZeroDiscountByDefault() {
            Plan plan = new Plan("Test", new BigDecimal("10.00"), "Description");

            assertEquals(BigDecimal.ZERO, plan.getDiscount());
        }
    }

    @Nested
    @DisplayName("Plan Feature Access Tests")
    class PlanFeatureAccessTests {

        @Test
        @DisplayName("All features should be false by default")
        void allFeaturesShouldBeFalseByDefault() {
            Plan plan = new Plan("Test", new BigDecimal("10.00"), "Description");

            assertFalse(plan.getAccessOccupancy());
            assertFalse(plan.getAccessAnalytics());
            assertFalse(plan.getAccessForecast());
            assertFalse(plan.getAccessTrends());
            assertFalse(plan.getAccessCorrelation());
            assertFalse(plan.getAccessDistribution());
            assertFalse(plan.getAccessAlerts());
        }

        @Test
        @DisplayName("Should enable individual features")
        void shouldEnableIndividualFeatures() {
            Plan plan = new Plan("Test", new BigDecimal("10.00"), "Description");

            plan.setAccessOccupancy(true);
            plan.setAccessAnalytics(true);

            assertTrue(plan.getAccessOccupancy());
            assertTrue(plan.getAccessAnalytics());
            assertFalse(plan.getAccessForecast());
        }

        @Test
        @DisplayName("Should enable all features for enterprise plan")
        void shouldEnableAllFeaturesForEnterprisePlan() {
            Plan plan = new Plan("Enterprise", new BigDecimal("99.99"), "Enterprise plan");

            plan.setAccessOccupancy(true);
            plan.setAccessAnalytics(true);
            plan.setAccessForecast(true);
            plan.setAccessTrends(true);
            plan.setAccessCorrelation(true);
            plan.setAccessDistribution(true);
            plan.setAccessAlerts(true);

            assertTrue(plan.getAccessOccupancy());
            assertTrue(plan.getAccessAnalytics());
            assertTrue(plan.getAccessForecast());
            assertTrue(plan.getAccessTrends());
            assertTrue(plan.getAccessCorrelation());
            assertTrue(plan.getAccessDistribution());
            assertTrue(plan.getAccessAlerts());
        }
    }

    @Nested
    @DisplayName("Plan Discount Tests")
    class PlanDiscountTests {

        @Test
        @DisplayName("Should set discount percentage")
        void shouldSetDiscountPercentage() {
            Plan plan = new Plan("Test", new BigDecimal("100.00"), "Description");
            plan.setDiscount(new BigDecimal("0.25")); // 25%

            assertEquals(new BigDecimal("0.25"), plan.getDiscount());
        }

        @Test
        @DisplayName("Should calculate effective price with discount")
        void shouldCalculateEffectivePriceWithDiscount() {
            Plan plan = new Plan("Test", new BigDecimal("100.00"), "Description");
            plan.setDiscount(new BigDecimal("0.20")); // 20%

            BigDecimal effectivePrice = plan.getPrice()
                    .multiply(BigDecimal.ONE.subtract(plan.getDiscount()));

            assertEquals(new BigDecimal("80.00"), effectivePrice.setScale(2));
        }
    }

    @Nested
    @DisplayName("Plan Activation Tests")
    class PlanActivationTests {

        @Test
        @DisplayName("Should deactivate plan")
        void shouldDeactivatePlan() {
            Plan plan = new Plan("Test", new BigDecimal("10.00"), "Description");
            plan.setActive(false);

            assertFalse(plan.isActive());
        }

        @Test
        @DisplayName("Should reactivate plan")
        void shouldReactivatePlan() {
            Plan plan = new Plan("Test", new BigDecimal("10.00"), "Description");
            plan.setActive(false);
            plan.setActive(true);

            assertTrue(plan.isActive());
        }
    }

    @Nested
    @DisplayName("Plan Settings Tests")
    class PlanSettingsTests {

        @Test
        @DisplayName("Should update max devices")
        void shouldUpdateMaxDevices() {
            Plan plan = new Plan("Test", new BigDecimal("10.00"), "Description");
            plan.setMaxDevices(5);

            assertEquals(5, plan.getMaxDevices());
        }

        @Test
        @DisplayName("Should update duration months")
        void shouldUpdateDurationMonths() {
            Plan plan = new Plan("Test", new BigDecimal("10.00"), "Description");
            plan.setDurationMonths(12);

            assertEquals(12, plan.getDurationMonths());
        }

        @Test
        @DisplayName("Should update price")
        void shouldUpdatePrice() {
            Plan plan = new Plan("Test", new BigDecimal("10.00"), "Description");
            plan.setPrice(new BigDecimal("15.00"));

            assertEquals(new BigDecimal("15.00"), plan.getPrice());
        }
    }
}

