Feature: U0 - As Sarah, I want to be able to log out of Home Helper when I am done so other people cannot access my account from my device.

  Scenario Outline: AC1 - Navigation contains a Logout button
    Given A user registers with first name "<first_name>", last name "<last_name>", email "<email>", password "<password>"
    When A user logs in with the email "<email>" and password "<password>"
    Then There is a button labeled Logout visible on the navigation bar
    Examples:
      | email           | first_name | last_name | password |
      | johnny@test.net | Johnny     | Test      | Abc123!! |

  Scenario Outline: AC2 - Clicking Logout button logs the user out
    Given A user registers with first name "<first_name>", last name "<last_name>", email "<email>", password "<password>"
    And A user logs in with the email "<email>" and password "<password>"
    When A user clicks the Logout button on the navigation bar
    Then The user is logged out of their account
    Examples:
      | email            | first_name | last_name | password |
      | johnny@test2.net | Johnny     | Test      | Abc123!! |

  Scenario Outline: AC3 - No Logout button is shown when user is not authenticated
    Given A user registers with first name "<first_name>", last name "<last_name>", email "<email>", password "<password>"
    And A user logs in with the email "<email>" and password "<password>"
    When A user clicks the Logout button on the navigation bar
    And The user is logged out of their account
    Then There is no button labeled Logout visible on the navigation bar
    Examples:
      | email            | first_name | last_name | password |
      | johnny@test3.net | Johnny     | Test      | Abc123!! |