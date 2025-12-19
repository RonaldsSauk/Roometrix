@analytics
Feature: Analytics and Insights
  As a product manager
  I want to view analytics on plan popularity
  So that I can decide which products to improve or remove

  Background:
    Given the analytics system is initialized
    And I am logged in as an admin

  # User Story: View analytics on plan popularity
  @plan-analytics
  Scenario: View plan popularity analytics
    Given there are subscriptions for multiple plans
    When I open the analytics section
    Then I should see subscription counts per plan
    And I should see revenue data per plan

  @plan-analytics
  Scenario: Filter analytics by date range
    Given there are subscriptions for multiple plans
    When I select a date range from "2025-01-01" to "2025-12-31"
    Then I should see analytics data for that period only

  @plan-analytics
  Scenario: View trending plans
    Given there are recent subscriptions
    When I view the trending analytics
    Then I should see plans ordered by popularity
    And I should see growth trends

  @user-analytics
  Scenario: View user activity analytics
    Given there are active users in the system
    When I view user activity analytics
    Then I should see active user counts
    And I should see user engagement metrics

  @device-analytics
  Scenario: View device analytics
    Given there are registered devices
    When I view device analytics
    Then I should see device counts by status
    And I should see data transmission statistics

