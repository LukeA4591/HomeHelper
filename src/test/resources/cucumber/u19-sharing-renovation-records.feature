Feature: U19 - As Inaya, I want to be able to make my renovation record public so that I can share my progress with other.

  Scenario: AC1 - A renovation can be set to public
    Given A user with the email 'user@test.com' is logged in
    And They own a renovation titled 'Test Renovation'
    And The renovation visibility is set to 'false'
    When The user sets the renovation visibility to 'true'
    Then The renovation is set to public
    And The user is redirected to the individual renovation page

  Scenario: AC2 - A renovation can be set to private
    Given A user with the email 'user@test.com' is logged in
    And They own a renovation titled 'Test Renovation'
    And The renovation visibility is set to 'true'
    When The user sets the renovation visibility to 'false'
    Then The renovation is set to private
    And The user is redirected to the individual renovation page