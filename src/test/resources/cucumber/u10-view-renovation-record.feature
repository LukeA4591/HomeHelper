Feature: U10 - As Kaia, I want to see information about my renovation record so that I can refer to the details later.

  Scenario: AC1: Opening a renovation
    Given A user with the email 'user@test.com' is logged in
    And There exists a renovation with name 'Renovation Name' and description 'Renovation Description'
    When I click on the renovation
    Then I can see the renovation record information with name 'Renovation Name' and description 'Renovation Description'

