@public @content
Feature: Header utility copy (configured via environment)

  Scenario: Header utility strings
    Given I open the public storefront page
    Then I should see each visible substring from env "E2E_PUBLIC_HEADER_TEXTS"
