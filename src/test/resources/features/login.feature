Feature: Login

  @smoke
  Scenario: Valid user logs in
    Given the app is launched
    When the user logs in as "test.user"
    Then the home screen is displayed
