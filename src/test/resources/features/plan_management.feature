@plans
Feature: Product and Plan Management
  As a product manager
  I want to manage subscription plans
  So that I can oversee and maintain the catalog

  Background:
    Given the plan management system is initialized

  # User Story: View list of all products and plans
  @view
  Scenario: View all active plans
    Given there are active plans in the system
    When I request to see all active plans
    Then I should see a list of active plans with names and prices

  @view
  Scenario: View all plans including inactive ones
    Given there are both active and inactive plans
    When I request to see all plans as admin
    Then I should see both active and inactive plans

  # User Story: Create, edit and delete plans
  @create
  Scenario: Create a new subscription plan
    When I create a new plan with:
      | name        | Basic Plan           |
      | price       | 9.99                 |
      | description | Entry level plan     |
      | maxDevices  | 3                    |
    Then the plan should be saved successfully
    And the plan should appear in the active plans list

  @edit
  Scenario: Edit an existing plan
    Given a plan named "Basic Plan" exists
    When I update the plan price to 12.99
    Then the plan price should be updated
    And the plan should remain active

  @delete
  Scenario: Delete a plan
    Given a plan named "Test Plan" exists
    When I delete the plan
    Then the plan should be removed from the system

  # User Story: Duplicate existing plans
  @duplicate
  Scenario: Duplicate an existing plan
    Given a plan named "Original Plan" exists with:
      | price       | 19.99               |
      | maxDevices  | 5                   |
    When I duplicate the plan with name "Copy Plan"
    Then a new plan named "Copy Plan" should exist
    And the copied plan should have the same settings

  # User Story: Deactivate outdated plans without affecting existing users
  @deactivate
  Scenario: Deactivate a plan
    Given a plan named "Legacy Plan" exists
    And there are users subscribed to "Legacy Plan"
    When I deactivate the "Legacy Plan"
    Then the plan should be marked as inactive
    And existing subscribers should retain their subscription
    And new customers should not see the plan

  # User Story: Add promotional discounts or trial periods
  @promotion
  Scenario: Add discount to a plan
    Given a plan named "Premium Plan" exists with price 29.99
    When I add a 20% discount to the plan
    Then the plan discount should be 0.20
    And the effective price should be 23.99

  @promotion
  Scenario: Remove discount from a plan
    Given a plan named "Premium Plan" exists with 20% discount
    When I remove the discount from the plan
    Then the plan discount should be 0
    And the plan should show full price

  # Feature flags for plans
  @features
  Scenario: Configure feature access for a plan
    Given a plan named "Pro Plan" exists
    When I enable the following features for the plan:
      | occupancy    |
      | analytics    |
      | trends       |
      | alerts       |
    Then the plan should grant access to those features
    And users on this plan should have access to them

  # Plan icon mapping
  @icons
  Scenario Outline: Get correct icon for plan type
    When I request the icon for a plan titled "<title>"
    Then I should get the icon "<icon>"

    Examples:
      | title      | icon |
      | Basic      | 🆓   |
      | Free       | 🆓   |
      | Pro        | ⭐   |
      | Premium    | ⭐   |
      | Enterprise | 🏢   |
      | Business   | 🏢   |
      | Ultimate   | 💎   |
      | Unknown    | 📋   |

