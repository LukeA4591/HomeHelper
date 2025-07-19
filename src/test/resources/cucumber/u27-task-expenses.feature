Feature: U27A - As Lei, I want to track material costs for tasks to make sure the renovation is sticking within the expected budget.

  Scenario: AC8 - Finalise expenses and update task total
    Given A user with the email 'user1@test.com' is logged in
    And They own a renovation titled 'Kitchen Upgrade'
    And The renovation has a task titled 'Install Cabinets'
    And The user is on the add expense form for the task 'Install Cabinets'
    And They have added an expense named 'Screws' with a price of '12.50'
    When The user clicks the 'Add to Task' button
    Then They are redirected to the task details page for 'Install Cabinets'
    And The total expenditure shows '$12.50'

  Scenario: AC8 - Finalise multiple expenses and update task total
    Given A user with the email 'user1@test.com' is logged in
    And They own a renovation titled 'Kitchen Upgrade'
    And The renovation has a task titled 'Install Cabinets'
    And The user is on the add expense form for the task 'Install Cabinets'
    And They have added an expense named 'Screws' with a price of '12.50'
    And They have added an expense named 'Cabinet Handles' with a price of '37.00'
    When The user clicks the 'Add to Task' button
    Then They are redirected to the task details page for 'Install Cabinets'
    And The total expenditure shows '$49.50'