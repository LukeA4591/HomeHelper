Feature: U1 - As Sarah, I want to register on Home Helper so that I can use its awesome features.

  Scenario: AC1.1 - Blank first name input
    Given I am on the registration form
    When I enter " " as the "first name" on the registration form
    And I click the Sign Up button on the registration form
    Then I should see an error message for the field "first name" "First name cannot be empty" on the registration form
    And no account should be created

  Scenario Outline: AC1.2 - Invalid first name input
    Given I am on the registration form
    When I enter "<value>" as the "first name" on the registration form
    And I click the Sign Up button on the registration form
    Then I should see an error message for the field "first name" "First name must only include letters, spaces, hyphens or apostrophes" on the registration form
    And no account should be created

    Examples:
      | value   |
      | J&ane   |
      | J@ane!  |
      | Doe#    |