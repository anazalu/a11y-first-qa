@web @api-setup
Feature: Log in to the personal account
  Users log in to manage their applications and payments.
  Most visitors use phones, so mobile profiles come first.

  @smoke
  Scenario Outline: A registered user logs in on <device>
    Given a registered user created through the API
    When the user logs in on "<device>"
    Then the personal account page is shown
    And the page has no serious or critical accessibility violations

    Examples:
      | device    |
      | pixel-7   |
      | iphone-13 |
      | desktop   |
