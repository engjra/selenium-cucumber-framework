package steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import org.junit.Assert;
import pages.PublicLayoutPage;
import utils.DriverFactory;

public class PublicSteps {
  private final PublicLayoutPage page;

  public PublicSteps() {
    this.page = new PublicLayoutPage(DriverFactory.getDriver());
  }

  @Given("I open the public storefront page")
  public void iOpenThePublicStorefrontPage() {
    page.open(DriverFactory.getLoginUrl());
  }

  @Then("I should see the public header links")
  public void iShouldSeeThePublicHeaderLinks() {
    Assert.assertTrue("Public header links should be visible", page.isPublicHeaderVisible());
  }

  @Then("I should see the search box")
  public void iShouldSeeTheSearchBox() {
    Assert.assertTrue("Search box should be visible", page.isSearchVisible());
  }

  @Then("I should see text {string}")
  public void iShouldSeeText(String text) {
    Assert.assertTrue("Expected visible text: " + text, page.isTextVisible(text));
  }

  @Then("I should see each visible substring from env {string}")
  public void iShouldSeeEachVisibleSubstringFromEnv(String envVarName) {
    String raw = System.getenv(envVarName);
    Assert.assertNotNull(
      "Set " + envVarName + " to pipe-separated visible substrings (e.g. Sign in|Basket).",
      raw
    );
    Assert.assertFalse(envVarName + " must not be blank.", raw.isBlank());
    for (String part : raw.split("\\|")) {
      String t = part.strip();
      if (t.isEmpty()) {
        continue;
      }
      Assert.assertTrue("Expected visible text fragment: " + t, page.isTextVisible(t));
    }
  }
}
