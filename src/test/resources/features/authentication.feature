@authentication
Feature: User Authentication
  As a user of the Roometrix system
  I want to be able to sign in and sign up
  So that only authenticated users can access private data

  Background:
    Given the authentication system is initialized

  # User Story: Handle signing in and up for a user
  @registration
  Scenario: Successful user registration
    Given a new user with email "newuser@example.com" and username "newuser"
    When I register with password "securePass123"
    Then the user should be created successfully
    And the user should be able to log in

  @registration
  Scenario: Registration fails with duplicate email
    Given an existing user with email "existing@example.com" and username "existinguser"
    When a new user tries to register with email "existing@example.com" and username "differentuser"
    Then the registration should fail with an email error

  @registration
  Scenario: Registration fails with duplicate username
    Given an existing user with email "existing@example.com" and username "existinguser"
    When a new user tries to register with email "different@example.com" and username "existinguser"
    Then the registration should fail with a username error

  # User Story: Check for correct user's input in textfields
  @login
  Scenario: Successful login with valid credentials
    Given an existing user with email "user@example.com" and password "validPass"
    When I login with email "user@example.com" and password "validPass"
    Then I should be logged in successfully

  @login
  Scenario: Login fails with invalid password
    Given an existing user with email "user@example.com" and password "validPass"
    When I login with email "user@example.com" and password "wrongPass"
    Then the login should fail with an error message

  @login
  Scenario: Login fails with non-existent email
    When I login with email "nonexistent@example.com" and password "anyPass"
    Then the login should fail with an error message

  # User Story: Block an IP for few minutes after several unsuccessful login attempts
  @security @bruteforce
  Scenario: IP is blocked after multiple failed login attempts
    Given I am attempting to login from IP "192.168.1.100"
    When I fail to login 5 times consecutively
    Then my IP should be blocked
    And I should see a message about waiting before trying again

  @security @bruteforce
  Scenario: IP block counter resets on successful login
    Given I am attempting to login from IP "192.168.1.101"
    And I have failed to login 3 times
    When I successfully login
    Then my failed attempt counter should be reset
    And I should not be blocked

  @security
  Scenario: IP is unblocked after block duration expires
    Given I am attempting to login from IP "192.168.1.102"
    And my IP has been blocked
    When the block duration has expired
    Then I should be able to attempt login again

  # User Story: Handle user's password reset request
  @password-reset
  Scenario: Request password reset with valid email
    Given an existing user with email "reset@example.com"
    When I request a password reset for "reset@example.com"
    Then a password reset token should be generated
    And a confirmation email should be queued for sending

  @password-reset
  Scenario: Reset password with valid token
    Given an existing user with email "reset@example.com"
    And a valid password reset token has been generated
    When I reset my password using the token with new password "newSecurePass123"
    Then my password should be updated successfully

  @password-reset
  Scenario: Reset password with expired token fails
    Given an existing user with email "reset@example.com"
    And an expired password reset token exists
    When I try to reset my password using the expired token
    Then the password reset should fail

