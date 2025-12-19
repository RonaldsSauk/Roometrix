@api
Feature: Backend API Platform
  As a backend web application
  I want to handle API calls correctly
  So that the website functions correctly and stays synchronized

  Background:
    Given the API system is initialized

  # User Story: Listen for upcoming POST and GET commands
  @endpoints
  Scenario: GET request returns data
    Given there is sensor data in the database
    When I send a GET request to "/api/sensors/latest"
    Then I should receive a 200 OK response
    And the response should contain sensor data

  @endpoints
  Scenario: POST request creates data
    Given I am authenticated
    When I send a POST request to "/api/rooms" with valid data
    Then I should receive a 201 Created response
    And the room should be created in the database

  @endpoints
  Scenario: Invalid request returns error
    When I send a malformed request
    Then I should receive a 400 Bad Request response
    And the response should contain error details

  # User Story: Perform queries on database
  @database
  Scenario: Retrieve stored data for frontend
    Given there is historical data in the database
    When I query for data with time range
    Then I should receive the matching records
    And the data should be properly formatted

  # User Story: Send confirmation email on registration
  @email
  Scenario: Send confirmation email on user registration
    Given a new user registers successfully
    Then a welcome email should be sent
    And the email should contain account details

  @email
  Scenario: Send confirmation email on subscription change
    Given a user upgrades their subscription
    Then a confirmation email should be sent
    And the email should contain new plan details

  # User Story: Handle all necessary API calls for frontend
  @frontend
  Scenario: Dashboard data API
    Given I am an authenticated user
    When I request dashboard data
    Then I should receive room data
    And I should receive latest sensor readings

  @frontend
  Scenario: Alert API returns active alerts
    Given there are active alerts
    When I request alerts for my rooms
    Then I should receive the alert list
    And each alert should have severity and message

  # User Story: Write logs and clean old ones
  @logging
  Scenario: API requests are logged
    When I make an API request
    Then the request should be logged
    And the log should include timestamp and endpoint

  @error-handling
  Scenario: API handles errors gracefully
    Given a database error occurs
    When I make an API request
    Then I should receive a 500 Internal Server Error
    And the error should be logged
    And no sensitive data should be exposed

