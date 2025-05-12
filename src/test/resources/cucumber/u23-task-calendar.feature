Feature: U23 - As Kaia, I want to see a calendar displaying my upcoming tasks, so I know which ones need to be prioritised.

  Scenario: AC3 - Access new task form through task calendar
    Given A user with the email 'user1@test.com' is logged in
    And They own a renovation titled 'Test Renovation 1'
    When The user double clicks the date '2025-06-05' on the task calendar
    Then They are directed to a new task form
    And The date is prefilled with '2025-06-05'