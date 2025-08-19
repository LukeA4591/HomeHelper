Feature: U28C - As Susan, I want to create discussion channels so I can keep conversations organized by room, trade, or project phase

  # Reuse common setup steps from budgeting features
  # (Register → Login → Own a renovation)

  Scenario Outline: AC1 - Given I own a renovation with multiple contributors and I am on the discussions page, when I click the add channel button, then a new channel modal appears
    Given A user registers with first name "<first_name>", last name "<last_name>", email "<email>" and password "<password>"
    And A user logs in with the email "<email>", password "<password>"
    And They own a renovation called "<renovation_name>"
    And They are on the overview page for the renovation "<renovation_name>"
    When The user clicks the "Add Channel" button
    Then The "Add Channel" modal appears

    Examples:
      | first_name | last_name | email               | password   | renovation_name  |
      | Alice      | Smith     | alice@example.com   | Password1! | Kitchen Reno     |

  Scenario Outline: AC2 - Given I have opened the add channel modal, when I click the “Cancel” button, then the modal is closed, no channel is created, and all modal inputs are cleared
    Given A user registers with first name "<first_name>", last name "<last_name>", email "<email>" and password "<password>"
    And A user logs in with the email "<email>", password "<password>"
    And They own a renovation called "<renovation_name>"
    And They type "Painting" into the "Channel name" input
    When The user clicks the "Cancel" button in the modal
    Then The "Add Channel" modal is closed
    And No new channel is created
    And All modal inputs are cleared

    Examples:
      | first_name | last_name | email             | password   | renovation_name |
      | Alice      | Smith     | alice@example.com | Password1! | Kitchen Reno    |

  Scenario Outline: AC3 - Given I have entered a valid channel name, when I click the "Create Channel" button, the modal closes and I can see the new channel
    Given A user registers with first name "<first_name>", last name "<last_name>", email "<email>" and password "<password>"
    And A user logs in with the email "<email>", password "<password>"
    And They own a renovation called "<renovation_name>"
    And They type "<valid_name>" into the "Channel name" input
    When The user clicks the "Create Channel" button
    Then The "Add Channel" modal is closed
    And I can see a channel named "<valid_name>" in the Channels tab

    Examples:
      | first_name | last_name | email               | password   | renovation_name | valid_name           |
      | Alice      | Smith     | alice@example.com   | Password1! | Kitchen Reno    | General              |
      | Susan      | Susanson  | susan@susan.susan   | Abc123!!   | Wine Cellar     | Paint & Prep         |
      | Steve      | Minecraft | steve@microsoft.com | Dirt@3     | Dirt Hut        | Electrical - Stage 2 |
      | Alex       | Minecraft | alex@microsoft.com  | Stone@4    | Cow Farm        | John's Updates       |
      | Alice      | Smith     | alice@example.com   | Password1! | Kitchen Reno    | Tiling.Outside       |

  Scenario Outline: AC4 - Given I am on the add channel modal, when I click the “Create Channel” button and I have entered no channel name, then I am shown an error message
    Given A user registers with first name "<first_name>", last name "<last_name>", email "<email>" and password "<password>"
    And A user logs in with the email "<email>", password "<password>"
    And They own a renovation called "<renovation_name>"
    And The "Channel name" input is empty
    When The user clicks the "Create Channel" button
    Then I am shown an error message "Channel name cannot be empty"
    And The "Add Channel" modal remains open
    And The "Channel name" input remains empty

    Examples:
      | first_name | last_name | email             | password   | renovation_name |
      | Alice      | Smith     | alice@example.com | Password1! | Kitchen Reno    |

  Scenario Outline: AC5 - Given I entered an invalid channel name, when I click "Create Channel", then I see the detailed validation error and my inputs are preserved
    Given A user registers with first name "<first_name>", last name "<last_name>", email "<email>" and password "<password>"
    And A user logs in with the email "<email>", password "<password>"
    And They own a renovation called "<renovation_name>"
    And They type "<invalid_name>" into the "Channel name" input
    When The user clicks the "Create Channel" button
    Then I am shown an error message "Channel name must only include letters, numbers, spaces, dots, hyphens, or apostrophes, and must contain at least one letter or number"
    And The "Add Channel" modal remains open
    And The "Channel name" input still shows "<invalid_name>"

    Examples:
      | first_name | last_name | email             | password   | renovation_name | invalid_name |
      | Alice      | Smith     | alice@example.com | Password1! | Kitchen Reno    | ***          |
      | Alice      | Smith     | alice@example.com | Password1! | Kitchen Reno    | @@           |
      | Alice      | Smith     | alice@example.com | Password1! | Kitchen Reno    | !!! Plan     |

  Scenario Outline: AC6 - Given I entered a channel name over 64 characters, when I click "Create Channel", then I see the length error and my inputs are preserved
    Given A user registers with first name "<first_name>", last name "<last_name>", email "<email>" and password "<password>"
    And A user logs in with the email "<email>", password "<password>"
    And They own a renovation called "<renovation_name>"
    And They type "<too_long_name>" into the "Channel name" input
    When The user clicks the "Create Channel" button
    Then I am shown an error message "Channel name must be 64 characters or less"
    And The "Add Channel" modal remains open
    And The "Channel name" input still shows "<too_long_name>"

    Examples:
      | first_name | last_name | email             | password   | renovation_name | too_long_name                                                                 |
      | Alice      | Smith     | alice@example.com | Password1! | Kitchen Reno    | This name is definitely going to be longer than sixty-four characters total!!! |

  Scenario Outline: AC7 - Given I entered a channel name that already exists in the current renovation, when I click "Create Channel", then I see the duplicate error and the modal stays open
    Given A user registers with first name "<first_name>", last name "<last_name>", email "<email>" and password "<password>"
    And A user logs in with the email "<email>", password "<password>"
    And They own a renovation called "<renovation_name>"
    And The renovation already has a channel named "<existing_channel>"
    And They type "<existing_channel>" into the "Channel name" input
    When The user clicks the "Create Channel" button
    Then I am shown an error message "A channel with this name already exists"
    And The "Add Channel" modal remains open
    And The "Channel name" input still shows "<existing_channel>"

    Examples:
      | first_name | last_name | email             | password   | renovation_name | existing_channel |
      | Alice      | Smith     | alice@example.com | Password1! | Kitchen Reno    | General          |
