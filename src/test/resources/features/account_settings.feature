@account
Feature: Account Customization
  As a user
  I want to customize my settings
  So that I can personalize the interface and experience

  Background:
    Given the settings system is initialized
    And I am a logged in user

  # User Story: Customize my settings
  @profile
  Scenario: Update profile information
    Given I am on my account settings page
    When I update my username to "newusername"
    And I save the changes
    Then my profile should be updated
    And I should see a success message

  @profile
  Scenario: Update email address
    Given I am on my account settings page
    When I change my email to "newemail@example.com"
    And I verify the new email
    Then my email should be updated

  @preferences
  Scenario: Change notification preferences
    Given I am on the preferences page
    When I disable email notifications
    And I save preferences
    Then I should not receive email notifications

  @preferences
  Scenario: Change dashboard display preferences
    Given I am on the preferences page
    When I set dashboard theme to "dark"
    And I set temperature unit to "fahrenheit"
    Then my dashboard should reflect these changes

  @preferences
  Scenario: Set alert thresholds
    Given I am on the alert settings page
    When I set CO2 threshold to 1200 ppm
    And I set temperature threshold to 28 degrees
    Then I should receive alerts based on these thresholds

  @security
  Scenario: Change password
    Given I am on the security settings page
    When I enter my current password
    And I set a new password "newSecurePass123"
    Then my password should be updated
    And I should be able to login with the new password

  @security
  Scenario: Enable two-factor authentication
    Given I am on the security settings page
    When I enable two-factor authentication
    Then I should receive a setup QR code
    And 2FA should be required on next login

  @rooms
  Scenario: Manage room settings
    Given I have devices in multiple rooms
    When I rename a room to "Main Office"
    Then the room name should be updated
    And all devices in the room should show the new name

  @language
  Scenario: Change language preference
    Given I am on the preferences page
    When I change the language to "Dutch"
    Then the interface should be displayed in Dutch

