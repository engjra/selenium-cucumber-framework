@public @content
Feature: Homepage visible copy (configured via environment)

  Scenario: Hero and primary calls-to-action
    Given I open the public storefront page
    Then I should see each visible substring from env "E2E_PUBLIC_HOME_TEXTS"

  Scenario: Main navigation labels
    Given I open the public storefront page
    Then I should see each visible substring from env "E2E_PUBLIC_NAV_TEXTS"
