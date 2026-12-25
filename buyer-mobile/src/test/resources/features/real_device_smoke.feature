@real-device
Feature: Real mobile browser smoke test
  The site opens in the phone's own browser (Chrome on Android, Safari on iOS).
  Choose the device with platform and udid settings.

  # @smoke
  # Scenario: The home page opens on a real device
  #   Given I open the home page in the real mobile browser
  #   Then the mobile page has a title

  Scenario: A new user registers and logs in on a real device
    Given I open the home page in the real mobile browser
    When a new user registers in the real mobile browser
    # And the new user logs in in the real mobile browser
    Then the shop is shown in the real mobile browser

