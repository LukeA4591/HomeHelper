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

  Scenario Outline: AC3.1 - An anonymous user can browse public renovations in order
    Given a user registers with first name "<first_name>", last name "<last_name>", email "<user_email>", password "<password>", retype password "<password>"
    And a user with email "<user_email>" creates a renovation with title "<title1>", description "<description1>", timestamp "<timestamp1>"
    And a user with email "<user_email>" makes the renovation with title "<title1>" public
    And a user with email "<user_email>" creates a renovation with title "<title2>", description "<description2>", timestamp "<timestamp2>"
    And a user with email "<user_email>" makes the renovation with title "<title2>" public
    And a user with email "<user_email>" creates a renovation with title "<title3>", description "<description3>", timestamp "<timestamp3>"
    And a user with email "<user_email>" creates a renovation with title "<title4>", description "<description4>", timestamp "<timestamp4>"
    When an anonymous user goes to page 1 of the browse renovations page
    Then they should see a public renovation created by "<user_email>", titled "<title2>"
    And they should see a public renovation created by "<user_email>", titled "<title1>"
    And the renovations should be displayed in descending order by timestamp

    Examples:
      | first_name | last_name | user_email       | password  | title1     | description1         | timestamp1       | title2     | description2         | timestamp2       | title3      | description3         | timestamp3       | title4     | description4         | timestamp4       |
      | Jimmy      | Smith    | jimmy@gmail.com  | Abc123!!  | Bathroom   | Bathroom Makeover    | 2004-12-20 07:30 | Kitchen    | Kitchen Makeover     | 2007-12-20 07:30 | Bedroom     | Bedroom Redesign     | 2010-06-15 09:45 | Living Room | Living Room Upgrade | 2015-09-10 14:20 |

  Scenario Outline: AC3.2 - A logged in user can browse public renovations in order
    Given a user registers with first name "<first_name>", last name "<last_name>", email "<user_email>", password "<password>", retype password "<password>"
    And a user with email "<user_email>" creates a renovation with title "<title1>", description "<description1>", timestamp "<timestamp1>"
    And a user with email "<user_email>" makes the renovation with title "<title1>" public
    And a user with email "<user_email>" creates a renovation with title "<title2>", description "<description2>", timestamp "<timestamp2>"
    And a user with email "<user_email>" makes the renovation with title "<title2>" public
    And a user with email "<user_email>" creates a renovation with title "<title3>", description "<description3>", timestamp "<timestamp3>"
    And a user with email "<user_email>" creates a renovation with title "<title4>", description "<description4>", timestamp "<timestamp4>"
    And a user registers with first name "<first_name2>", last name "<last_name2>", email "<user_email2>", password "<password2>", retype password "<password2>"
    And a user with email "<user_email2>" creates a renovation with title "<title1>", description "<description1>", timestamp "<timestamp1>"
    And a user with email "<user_email2>" makes the renovation with title "<title1>" public
    When a logged in user with "<user_email2>" goes to page 1 of the browse renovations page
    Then they should see a public renovation created by "<user_email>", titled "<title2>"
    And they should see a public renovation created by "<user_email>", titled "<title1>"
    And the renovations should be displayed in descending order by timestamp

    Examples:
      | first_name  | last_name  | user_email        | password  | title1     | description1         | timestamp1       | title2     | description2         | timestamp2       | title3      | description3         | timestamp3       | title4      | description4         | timestamp4       |
      | Jimmy       | Smith     | jimmy@gmail.com  | Abc123!!  | Bathroom   | Bathroom Makeover    | 2004-12-20 07:30 | Kitchen    | Kitchen Makeover     | 2007-12-20 07:30 | Bedroom     | Bedroom Redesign     | 2010-06-15 09:45 | Living Room | Living Room Upgrade | 2015-09-10 14:20 |
      | Sarah       | Johnson   | sarah@gmail.com  | Xyz789!!  | Garage     | Garage Renovation    | 2012-08-25 11:15 | Office     | Office Redesign      | 2016-03-18 16:50 | Garden      | Backyard Landscaping | 2019-07-22 10:00 | Basement    | Basement Makeover    | 2023-01-05 18:30 |

  Scenario Outline: AC3.3 - An anonymous user cannot browse private renovations
    Given a user registers with first name "<first_name>", last name "<last_name>", email "<user_email>", password "<password>", retype password "<password>"
    And a user with email "<user_email>" creates a renovation with title "<title>", description "<description>", timestamp "<timestamp>"
    When an anonymous user goes to page 1 of the browse renovations page
    Then they should not see a private renovation created by "<user_email>", titled "<title>"

    Examples:
      | first_name  | last_name | user_email       | password  | title    | description       | timestamp        |
      | Jimmy       | Smith     | jimmy@gmail.com  | Abc123!!  | Bathroom | Bathroom Makeover | 2004-12-20 07:30 |
      | Holly       | Johnson   | holly@gmail.com  | Xyz789!!  | Garage   | Garage Renovation | 2012-08-25 11:15 |