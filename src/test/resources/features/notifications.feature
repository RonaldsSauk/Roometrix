@notifications
Feature: Notifications and Communication
  As a product manager
  I want to send notifications to subscribers
  So that I can inform them about updates or maintenance

  Background:
    Given the notification system is initialized
    And I am logged in as an admin

  # User Story: Send notifications to subscribers
  @broadcast
  Scenario: Send broadcast notification to all users
    Given there are active subscribers
    When I compose a notification with:
      | subject | System Maintenance Notice     |
      | message | Scheduled maintenance at 2AM  |
    And I send the notification
    Then all active users should receive the notification

  @broadcast
  Scenario: Send notification to specific plan subscribers
    Given there are subscribers to the "Professional" plan
    When I compose a notification for "Professional" plan users
    And I send the notification
    Then only Professional plan users should receive it

  @maintenance
  Scenario: Schedule maintenance notification
    Given there is a scheduled maintenance window
    When I create a maintenance notification
    Then users should receive advance notice
    And the notification should include maintenance duration

  @email
  Scenario: Send email notification
    Given there are users with valid email addresses
    When I send an email notification
    Then emails should be queued for delivery
    And delivery status should be trackable

  @dashboard
  Scenario: Display dashboard notification
    Given I have sent a dashboard notification
    When users log in to the dashboard
    Then they should see the notification banner
    And they should be able to dismiss it

