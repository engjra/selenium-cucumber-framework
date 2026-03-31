Feature: Login

  @smoke @login
  Scenario: Login page loads and sign-in form is visible
    Given I open the login page
    Then I should see the sign in form

  @login
  Scenario: Sign in using credentials from the environment
    Given I open the login page
    Then I should see the sign in form
    When I enter credentials from environment and click Sign in
    Then I fill extra required fields with sample data if present
