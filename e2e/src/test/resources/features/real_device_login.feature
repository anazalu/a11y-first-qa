@e2e @real-device
Feature: Log in on a real device with a user from the API
  The user is created through the API (fast, no UI); the login happens in the device's own browser.
  Needs base.url, api.base.url and appium.url; without them the scenario is skipped.

  Scenario: A user created through the API logs in on a real device
    Given a registered user created through the API
    And I open the home page in the real mobile browser
    When the API user logs in in the real mobile browser
    Then the shop is shown in the real mobile browser
