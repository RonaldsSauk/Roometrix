@device
Feature: Device Management
  As a user with a subscription
  I want to manage my devices
  So that I can monitor my rooms with sensors

  Background:
    Given the device management system is initialized
    And I am a logged in user with subscription

  # Device registration
  @register
  Scenario: Register a new device
    Given I have a valid device serial number
    When I register the device with my account
    Then the device should be linked to my account
    And I should see it in my device list

  @register
  Scenario: Register device fails with invalid serial
    Given I have an invalid device serial number
    When I try to register the device
    Then the registration should fail with an error

  @register
  Scenario: Device limit based on subscription
    Given my subscription allows 3 devices
    And I already have 3 devices registered
    When I try to register a new device
    Then I should see a message about upgrading my plan

  # Device assignment
  @rooms
  Scenario: Assign device to a room
    Given I have a registered device
    And I have a room named "Living Room"
    When I assign the device to "Living Room"
    Then the device should show as assigned to that room

  @rooms
  Scenario: Move device to different room
    Given I have a device assigned to "Living Room"
    And I have a room named "Kitchen"
    When I move the device to "Kitchen"
    Then the device should now be assigned to "Kitchen"

  # Device status
  @status
  Scenario: Check device online status
    Given I have a device that is actively sending data
    When I check the device status
    Then the device should show as online

  @status
  Scenario: Device shows offline when no data
    Given I have a device that hasn't sent data in 5 minutes
    When I check the device status
    Then the device should show as offline

  # Device removal
  @remove
  Scenario: Remove a device
    Given I have a registered device
    When I remove the device from my account
    Then the device should be unlinked
    And I should not see it in my device list anymore

