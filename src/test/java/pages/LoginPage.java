package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class LoginPage extends BasePage {

  public LoginPage(WebDriver driver) {
    super(driver);
  }

  private By emailInput() {
    return By.cssSelector(
      "input[name='email'], input[type='email'], input[id*='email' i], input[placeholder*='email' i]"
    );
  }

  private By passwordInput() {
    return By.cssSelector("input[name='password'], input[type='password'], input[placeholder*='password' i]");
  }

  private By signInButton() {
    return By.xpath("//button[contains(translate(normalize-space(.), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'),'sign in')]");
  }

  private By createAccountButtonOnLogin() {
    return By.xpath("//button[contains(translate(normalize-space(.), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'),'create account')]");
  }

  public void enterEmail(String email) {
    WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(emailInput()));
    scrollIntoViewCenter(input);
    input.clear();
    input.sendKeys(email);
  }

  public void enterPassword(String password) {
    WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(passwordInput()));
    scrollIntoViewCenter(input);
    input.clear();
    input.sendKeys(password);
  }

  public void clickSignIn() {
    wait.until(ExpectedConditions.elementToBeClickable(signInButton())).click();
  }

  public void clickCreateAccountFromLogin() {
    WebElement button = wait.until(ExpectedConditions.elementToBeClickable(createAccountButtonOnLogin()));
    scrollIntoViewCenter(button);
    button.click();
  }

  public void fillOptionalFieldsWithSampleData() {
    List<WebElement> inputs = driver.findElements(By.cssSelector("input, textarea"));
    for (WebElement input : inputs) {
      try {
        if (!input.isDisplayed() || !input.isEnabled()) {
          continue;
        }
        String type = attr(input, "type").toLowerCase();
        String current = attr(input, "value");
        if (!current.isBlank()) {
          continue;
        }

        if ("email".equals(type) || "password".equals(type) || "hidden".equals(type) || "submit".equals(type)) {
          continue;
        }

        String key = (attr(input, "name") + " " + attr(input, "id") + " " + attr(input, "placeholder")).toLowerCase();
        String sample = "test";
        if (key.contains("phone") || key.contains("mobile") || key.contains("tel")) {
          sample = "12345678";
        } else if ("number".equals(type)) {
          sample = "12345678";
        } else if (key.contains("postcode") || key.contains("zip")) {
          sample = "12345";
        }

        input.sendKeys(sample);
      } catch (Exception ignored) {
      }
    }
  }

  public boolean isSignInFormVisible() {
    waitForPreviewGateToClear();

    WebElement email = wait.until(ExpectedConditions.presenceOfElementLocated(emailInput()));
    WebElement pass = wait.until(ExpectedConditions.presenceOfElementLocated(passwordInput()));
    WebElement button = wait.until(ExpectedConditions.presenceOfElementLocated(signInButton()));
    scrollIntoViewCenter(email);
    return email.isDisplayed() && pass.isDisplayed() && button.isDisplayed();
  }
}
