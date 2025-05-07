Feature: U20 - As Inaya, I want to be able to tag my renovation records with common tags so that my renovation records are more easily browsable by others interested in those tags.

  Scenario Outline: AC1 - Existing and partially matching tags are displayed when searching for tags
    Given a user with the email "<email>" is logged in
    And they own a renovation titled "<renovation>"
    And they are viewing the renovation page for "<renovation>"
    And the following tags exist in the system:
      | existing_tags |
      | kitchen       |
      | kitchen2   |
      | bathroom      |
      | basement      |
      | living room   |
      | library       |
    When the user inputs "<search_input>" into the tag search bar
    Then the user should see autocomplete suggestions containing "<shown_tags>"
    Examples:
      | email                    | renovation     | search_input | shown_tags          |
      | jane.doe@gmail.com       | Kitchen        | ki           | kitchen,kitchen2 |
      | bob.smith@gmail.com      | Spa Bathroom   | ba           | bathroom            |
      | daniel2000@outlook.com   | Lounge Area    | li           | living room,library |


  Scenario Outline: AC4 - Selecting an autocomplete tag adds it to the renovation and clears it from the search bar
    Given a user with the email "<email>" is logged in
    And they own a renovation titled "<renovation>"
    And they are viewing the renovation page for "<renovation>"
    And they have typed "<search_input>" into the tag search bar
    And the following tags exist in the system:
      | existing_tags |
      | kitchen       |
      | kitchenware   |
      | bathroom      |
      | basement      |
      | living room   |
      | library       |
    And autocomplete suggestions are visible
    When they click on the "<selected_tag>" suggestion
    Then the tag "<selected_tag>" is added to the renovation record
    And the tag search bar should be cleared
    Examples:
      | email                    | renovation     | search_input | selected_tag |
      | jane.doe@gmail.com       | Kitchen        | ki           | kitchen      |
      | bob.smith@gmail.com      | Spa Bathroom   | ba           | bathroom     |
      | daniel2000@outlook.com   | Lounge Area    | li           | library      |


  Scenario Outline: AC6.1 - Show "No matching tags" message when no tag matches the input
    Given a user with the email "<email>" is logged in
    And they own a renovation titled "<renovation>"
    And they are viewing the renovation page for "<renovation>"
    And the following tags exist in the system:
      | existing_tags |
      | kitchen       |
      | kitchenware   |
      | bathroom      |
      | basement      |
      | living room   |
      | library       |
    When the user inputs "<search_input>" into the tag search bar
    Then they see the message "No matching tags"
    Examples:
      | email                    | renovation     | search_input |
      | jane.doe@gmail.com       | Kitchen        | build        |
      | bob.smith@gmail.com      | Spa Bathroom   | patio        |
      | daniel2000@outlook.com   | Lounge Area    | lawn         |


    Scenario Outline: AC6.2 - User creates a new tag with the name of their input if no matches are found
      Given a user with the email "<email>" is logged in
      And they own a renovation titled "<renovation>"
      And they are viewing the renovation page for "<renovation>"
      And they have typed "<search_input>" into the tag search bar
      And the message "No matching tags" is visible
      When the user creates the new tag
      Then the tag "<created_tag>" is added to the renovation record
      And the tag input field is cleared
      And the tag "<created_tag>" is added to the autocomplete list for future usage
      Examples:
        | email                    | renovation     | search_input | created_tag |
        | jane.doe@gmail.com       | Kitchen        | Build        | build       |
        | bob.smith@gmail.com      | Spa Bathroom   | pAtIo        | patio       |
        | daniel2000@outlook.com   | Lounge Area    | lawn2        | lawn2       |