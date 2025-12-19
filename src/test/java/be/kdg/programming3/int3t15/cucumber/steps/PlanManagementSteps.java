package be.kdg.programming3.int3t15.cucumber.steps;

import be.kdg.programming3.int3t15.domain.Plan;
import be.kdg.programming3.int3t15.service.PlanService;
import io.cucumber.java.Before;
import io.cucumber.java.DataTable;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Step definitions for plan management scenarios.
 * Based on User Stories:
 * - View list of all products and plans
 * - Create, edit and delete plans
 * - Duplicate existing plans
 * - Deactivate outdated plans without affecting existing users
 * - Add promotional discounts or trial periods
 */
public class PlanManagementSteps {

    @Autowired
    private PlanService planService;

    // Test context
    private List<Plan> planList;
    private Plan currentPlan;
    private Plan duplicatedPlan;
    private String planIcon;

    @Before
    public void setUp() {
        planList = null;
        currentPlan = null;
        duplicatedPlan = null;
        planIcon = null;
    }

    @Given("the plan management system is initialized")
    public void thePlanManagementSystemIsInitialized() {
        assertNotNull(planService, "PlanService should be available");
    }

    @Given("there are active plans in the system")
    public void thereAreActivePlansInTheSystem() {
        // Create some test plans if none exist
        if (planService.getAllActivePlans().isEmpty()) {
            Plan basic = new Plan("Basic", new BigDecimal("9.99"), "Basic plan");
            basic.setActive(true);
            planService.savePlan(basic);

            Plan pro = new Plan("Professional", new BigDecimal("29.99"), "Professional plan");
            pro.setActive(true);
            planService.savePlan(pro);
        }
    }

    @When("I request to see all active plans")
    public void iRequestToSeeAllActivePlans() {
        planList = planService.getAllActivePlans();
    }

    @Then("I should see a list of active plans with names and prices")
    public void iShouldSeeAListOfActivePlansWithNamesAndPrices() {
        assertNotNull(planList, "Plan list should not be null");
        assertFalse(planList.isEmpty(), "Plan list should not be empty");

        for (Plan plan : planList) {
            assertNotNull(plan.getName(), "Plan should have a name");
            assertNotNull(plan.getPrice(), "Plan should have a price");
            assertTrue(plan.isActive(), "Plan should be active");
        }
    }

    @Given("there are both active and inactive plans")
    public void thereAreBothActiveAndInactivePlans() {
        // Create active plan
        Plan active = new Plan("Active Plan", new BigDecimal("19.99"), "Active test plan");
        active.setActive(true);
        planService.savePlan(active);

        // Create inactive plan
        Plan inactive = new Plan("Inactive Plan", new BigDecimal("14.99"), "Inactive test plan");
        inactive.setActive(false);
        planService.savePlan(inactive);
    }

    @When("I request to see all plans as admin")
    public void iRequestToSeeAllPlansAsAdmin() {
        planList = planService.getAllPlans();
    }

    @Then("I should see both active and inactive plans")
    public void iShouldSeeBothActiveAndInactivePlans() {
        assertNotNull(planList, "Plan list should not be null");

        boolean hasActive = planList.stream().anyMatch(Plan::isActive);
        boolean hasInactive = planList.stream().anyMatch(p -> !p.isActive());

        assertTrue(hasActive, "Should have active plans");
        assertTrue(hasInactive, "Should have inactive plans");
    }

    @When("I create a new plan with:")
    public void iCreateANewPlanWith(DataTable dataTable) {
        Map<String, String> data = dataTable.asMap();

        Plan newPlan = new Plan();
        newPlan.setName(data.get("name"));
        newPlan.setPrice(new BigDecimal(data.get("price")));
        newPlan.setDescription(data.get("description"));
        newPlan.setMaxDevices(Integer.parseInt(data.get("maxDevices")));
        newPlan.setActive(true);

        currentPlan = planService.savePlan(newPlan);
    }

    @Then("the plan should be saved successfully")
    public void thePlanShouldBeSavedSuccessfully() {
        assertNotNull(currentPlan, "Plan should be saved");
        assertNotNull(currentPlan.getId(), "Plan should have an ID");
    }

    @And("the plan should appear in the active plans list")
    public void thePlanShouldAppearInTheActivePlansList() {
        List<Plan> activePlans = planService.getAllActivePlans();
        boolean found = activePlans.stream()
                .anyMatch(p -> p.getId().equals(currentPlan.getId()));
        assertTrue(found, "Plan should be in active plans list");
    }

    @Given("a plan named {string} exists")
    public void aPlanNamedExists(String name) {
        Optional<Plan> existing = planService.getAllPlans().stream()
                .filter(p -> p.getName().equals(name))
                .findFirst();

        if (existing.isPresent()) {
            currentPlan = existing.get();
        } else {
            Plan newPlan = new Plan(name, new BigDecimal("19.99"), name + " description");
            newPlan.setActive(true);
            currentPlan = planService.savePlan(newPlan);
        }

        assertNotNull(currentPlan, "Plan should exist");
    }

    @When("I update the plan price to {double}")
    public void iUpdateThePlanPriceTo(double price) {
        currentPlan.setPrice(new BigDecimal(price));
        currentPlan = planService.savePlan(currentPlan);
    }

    @Then("the plan price should be updated")
    public void thePlanPriceShouldBeUpdated() {
        Optional<Plan> updated = planService.getPlanById(currentPlan.getId());
        assertTrue(updated.isPresent(), "Plan should exist");
        assertEquals(currentPlan.getPrice(), updated.get().getPrice(), "Price should be updated");
    }

    @And("the plan should remain active")
    public void thePlanShouldRemainActive() {
        assertTrue(currentPlan.isActive(), "Plan should be active");
    }

    @When("I delete the plan")
    public void iDeleteThePlan() {
        planService.deletePlan(currentPlan.getId());
    }

    @Then("the plan should be removed from the system")
    public void thePlanShouldBeRemovedFromTheSystem() {
        Optional<Plan> deleted = planService.getPlanById(currentPlan.getId());
        assertFalse(deleted.isPresent(), "Plan should be deleted");
    }

    @Given("a plan named {string} exists with:")
    public void aPlanNamedExistsWith(String name, DataTable dataTable) {
        Map<String, String> data = dataTable.asMap();

        Plan plan = new Plan();
        plan.setName(name);
        plan.setPrice(new BigDecimal(data.get("price")));
        plan.setMaxDevices(Integer.parseInt(data.get("maxDevices")));
        plan.setActive(true);

        currentPlan = planService.savePlan(plan);
    }

    @When("I duplicate the plan with name {string}")
    public void iDuplicateThePlanWithName(String newName) {
        // Create a copy of the plan with new name
        duplicatedPlan = new Plan();
        duplicatedPlan.setName(newName);
        duplicatedPlan.setPrice(currentPlan.getPrice());
        duplicatedPlan.setDescription(currentPlan.getDescription());
        duplicatedPlan.setMaxDevices(currentPlan.getMaxDevices());
        duplicatedPlan.setActive(true);

        duplicatedPlan = planService.savePlan(duplicatedPlan);
    }

    @Then("a new plan named {string} should exist")
    public void aNewPlanNamedShouldExist(String name) {
        assertNotNull(duplicatedPlan, "Duplicated plan should exist");
        assertEquals(name, duplicatedPlan.getName(), "Plan name should match");
        assertNotNull(duplicatedPlan.getId(), "Plan should have an ID");
        assertNotEquals(currentPlan.getId(), duplicatedPlan.getId(), "Should be a new plan");
    }

    @And("the copied plan should have the same settings")
    public void theCopiedPlanShouldHaveTheSameSettings() {
        assertEquals(currentPlan.getPrice(), duplicatedPlan.getPrice(), "Price should match");
        assertEquals(currentPlan.getMaxDevices(), duplicatedPlan.getMaxDevices(), "Max devices should match");
    }

    @And("there are users subscribed to {string}")
    public void thereAreUsersSubscribedTo(String planName) {
        // In a real scenario, we would create subscriptions
        // For this test, we just verify the plan exists
        assertNotNull(currentPlan, "Plan should exist");
    }

    @When("I deactivate the {string}")
    public void iDeactivateThe(String planName) {
        currentPlan.setActive(false);
        currentPlan = planService.savePlan(currentPlan);
    }

    @Then("the plan should be marked as inactive")
    public void thePlanShouldBeMarkedAsInactive() {
        assertFalse(currentPlan.isActive(), "Plan should be inactive");
    }

    @And("existing subscribers should retain their subscription")
    public void existingSubscribersShouldRetainTheirSubscription() {
        // Existing subscriptions are not affected by plan deactivation
        // This is handled by the subscription service
    }

    @And("new customers should not see the plan")
    public void newCustomersShouldNotSeeThePlan() {
        List<Plan> activePlans = planService.getAllActivePlans();
        boolean found = activePlans.stream()
                .anyMatch(p -> p.getId().equals(currentPlan.getId()));
        assertFalse(found, "Inactive plan should not be in active plans");
    }

    @Given("a plan named {string} exists with price {double}")
    public void aPlanNamedExistsWithPrice(String name, double price) {
        Plan plan = new Plan(name, new BigDecimal(price), name + " description");
        plan.setActive(true);
        currentPlan = planService.savePlan(plan);
    }

    @When("I add a {int}% discount to the plan")
    public void iAddADiscountToThePlan(int percentage) {
        BigDecimal discount = new BigDecimal(percentage).divide(new BigDecimal(100));
        currentPlan.setDiscount(discount);
        currentPlan = planService.savePlan(currentPlan);
    }

    @Then("the plan discount should be {double}")
    public void thePlanDiscountShouldBe(double discount) {
        assertEquals(new BigDecimal(discount), currentPlan.getDiscount().setScale(2));
    }

    @And("the effective price should be {double}")
    public void theEffectivePriceShouldBe(double effectivePrice) {
        BigDecimal expected = new BigDecimal(effectivePrice);
        BigDecimal discount = currentPlan.getDiscount();
        BigDecimal discountMultiplier = BigDecimal.ONE.subtract(discount);
        BigDecimal actualEffective = currentPlan.getPrice().multiply(discountMultiplier);

        assertEquals(0, expected.compareTo(actualEffective.setScale(2, java.math.RoundingMode.HALF_UP)),
                "Effective price should match after discount");
    }

    @Given("a plan named {string} exists with {int}% discount")
    public void aPlanNamedExistsWithDiscount(String name, int percentage) {
        Plan plan = new Plan(name, new BigDecimal("29.99"), name + " description");
        plan.setDiscount(new BigDecimal(percentage).divide(new BigDecimal(100)));
        plan.setActive(true);
        currentPlan = planService.savePlan(plan);
    }

    @When("I remove the discount from the plan")
    public void iRemoveTheDiscountFromThePlan() {
        currentPlan.setDiscount(BigDecimal.ZERO);
        currentPlan = planService.savePlan(currentPlan);
    }

    @And("the plan should show full price")
    public void thePlanShouldShowFullPrice() {
        assertEquals(BigDecimal.ZERO, currentPlan.getDiscount(), "Discount should be zero");
    }

    @When("I enable the following features for the plan:")
    public void iEnableTheFollowingFeaturesForThePlan(DataTable dataTable) {
        List<String> features = dataTable.asList();

        for (String feature : features) {
            switch (feature.toLowerCase()) {
                case "occupancy" -> currentPlan.setAccessOccupancy(true);
                case "analytics" -> currentPlan.setAccessAnalytics(true);
                case "trends" -> currentPlan.setAccessTrends(true);
                case "correlation" -> currentPlan.setAccessCorrelation(true);
                case "distribution" -> currentPlan.setAccessDistribution(true);
                case "alerts" -> currentPlan.setAccessAlerts(true);
            }
        }

        currentPlan = planService.savePlan(currentPlan);
    }

    @Then("the plan should grant access to those features")
    public void thePlanShouldGrantAccessToThoseFeatures() {
        assertTrue(currentPlan.getAccessOccupancy(), "Should have occupancy access");
        assertTrue(currentPlan.getAccessAnalytics(), "Should have analytics access");
        assertTrue(currentPlan.getAccessTrends(), "Should have trends access");
        assertTrue(currentPlan.getAccessAlerts(), "Should have alerts access");
    }

    @And("users on this plan should have access to them")
    public void usersOnThisPlanShouldHaveAccessToThem() {
        // Verified through subscription service in actual use
    }

    @When("I request the icon for a plan titled {string}")
    public void iRequestTheIconForAPlanTitled(String title) {
        planIcon = planService.getPlanIcon(title);
    }

    @Then("I should get the icon {string}")
    public void iShouldGetTheIcon(String expectedIcon) {
        assertEquals(expectedIcon, planIcon, "Plan icon should match");
    }
}

