package steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.junit.Assert;
import org.openqa.selenium.WebDriver;
import pages.LoginPage;
import pages.SignupPage;
import utils.DriverFactory;

public class LoginSteps {
  private final LoginPage loginPage;
  private final SignupPage signupPage;

  public LoginSteps() {
    WebDriver driver = DriverFactory.getDriver();
    this.loginPage = new LoginPage(driver);
    this.signupPage = new SignupPage(driver);
  }

  @Given("I open the login page")
  public void iOpenTheLoginPage() {
    loginPage.open(DriverFactory.getLoginUrl());
  }

  @When("I enter email {string}, password {string} and click Sign in")
  public void iEnterEmailPasswordAndClickSignIn(String email, String password) {
    try {
      loginPage.enterEmail(email);
      loginPage.enterPassword(password);
      loginPage.clickSignIn();
    } catch (Exception e) {
      loginPage.dumpDebugArtifacts("enter-sign-in-failed");
      throw e;
    }
  }

  @When("I enter credentials from environment and click Sign in")
  public void iEnterCredentialsFromEnvironmentAndClickSignIn() {
    String email = CredentialSupport.loginOrSignupEmail();
    String password = CredentialSupport.loginOrSignupPassword();
    iEnterEmailPasswordAndClickSignIn(email, password);
  }

  @When("I fill signup form from environment")
  public void iFillSignupFormFromEnvironment() {
    String firstName = CredentialSupport.optionalEnv("E2E_SIGNUP_FIRST_NAME", "Test");
    String lastName = CredentialSupport.optionalEnv("E2E_SIGNUP_LAST_NAME", "User");
    String email = CredentialSupport.requiredEnv("E2E_SIGNUP_EMAIL");
    String password = CredentialSupport.requiredEnv("E2E_SIGNUP_PASSWORD");
    signupPage.fillCreateAccountForm(firstName, lastName, email, password);
  }

  @Then("I fill extra required fields with sample data if present")
  public void iFillExtraRequiredFieldsWithSampleDataIfPresent() {
    loginPage.fillOptionalFieldsWithSampleData();
  }

  @Then("I should see the sign in form")
  public void iShouldSeeTheSignInForm() {
    boolean visible = loginPage.isSignInFormVisible();
    if (!visible) {
      loginPage.dumpDebugArtifacts("sign-in-form-not-visible");
    }
    Assert.assertTrue("Sign in form should be visible", visible);
  }

  @When("I click Create account on login page")
  public void iClickCreateAccountOnLoginPage() {
    loginPage.clickCreateAccountFromLogin();
  }

  @Then("I should see the create account form")
  public void iShouldSeeTheCreateAccountForm() {
    Assert.assertTrue("Create account form should be visible", signupPage.isCreateAccountFormVisible());
  }

  @When("I fill signup form with first name {string}, last name {string}, email {string}, password {string}")
  public void iFillSignupForm(String firstName, String lastName, String email, String password) {
    signupPage.fillCreateAccountForm(firstName, lastName, email, password);
  }

  @When("I accept signup checkboxes")
  public void iAcceptSignupCheckboxes() {
    signupPage.tickSignupCheckboxes();
  }

  @When("I submit create account")
  public void iSubmitCreateAccount() {
    signupPage.clickCreateAccountSubmit();
  }
}

