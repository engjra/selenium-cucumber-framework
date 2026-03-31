@signup
Feature: Create account

  Scenario: User registers then signs in
    Given I open the login page
    When I click Create account on login page
    Then I should see the create account form
    When I fill signup form from environment
    And I accept signup checkboxes
    And I submit create account
    And I open the login page
    Then I should see the sign in form
    When I enter credentials from environment and click Sign in
