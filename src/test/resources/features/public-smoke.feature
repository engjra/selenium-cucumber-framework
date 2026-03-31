@public @smoke
Feature: Public storefront smoke

  Scenario: Header and search are visible
    Given I open the public storefront page
    Then I should see the public header links
    And I should see the search box
