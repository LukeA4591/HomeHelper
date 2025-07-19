Feature: U9 - As Kaia, I want to create a record of my renovation so that I can manage all the tasks that must be
  completed

  Scenario: AC2 - Create a new renovation record
    Given A user with the email 'user@test.com' is logged in
    And I input 'RenovationName' into the renovation record 'name' field
    And I input 'RenovationDescription' into the renovation record 'description' field
    When I click the Create button
    Then A new renovation record is created with name 'RenovationName' and description 'RenovationDescription'
    And The user is redirected to the created renovation page

