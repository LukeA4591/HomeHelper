Feature: U2 - As Sarah, I want to log into the system so that I can have a personalised experience with it and enjoy its features

  Scenario: AC4 - Invalid email input
    Given I am on the login form
    When I enter "<value>" as the "email" on the login form
    And I click the Sign Up button on the login form
    Then I should see an error message for the field "email" "Email address must be in the form 'jane@doe.nz'" on the login form
    And I am not logged in

  Scenario: AC5 - Unknown email input
    Given a user does not exist with email "john.smith@gmail.com"
    And I am on the login form
    When I enter "<value>" as the "email" on the login form
    And I click the Sign Up button on the login form
    Then I should see an error message for the field "email" "The email address is unknown, or the password is invalid" on the login form
    And I am not logged in

  Scenario: AC6 - Known email, invalid password input
    Given a user exists with first name "John", last name "Smith", email "john.smith@gmail.com", password "Abc123!", retype password "Abc123!"
    And a user does not exist with email "john.smith@gmail.com"
    When I enter "<value>" as the "email" on the login form
    And I click the Sign Up button on the login form
    Then I should see an error message for the field "email" "The email address is unknown, or the password is invalid" on the login form
    And I am not logged in