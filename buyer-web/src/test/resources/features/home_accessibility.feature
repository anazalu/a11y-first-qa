@web @accessibility
Feature: Home page accessibility
  The public home page must meet WCAG AA on phones and on desktop.

  @smoke
  Scenario Outline: The home page has no blocking accessibility issues on <device>
    Given I open the home page on "<device>"
    Then the page has no serious or critical accessibility violations

    Examples:
      | device    |
      | pixel-7   |
      | iphone-13 |
      | desktop   |
