package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class SignupPage extends BasePage {

  public SignupPage(WebDriver driver) {
    super(driver);
  }

  public boolean isCreateAccountFormVisible() {
    WebElement firstName = wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("input[placeholder='First name']")));
    WebElement lastName = wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("input[placeholder='Last name']")));
    WebElement email = wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("input[placeholder='Enter email address']")));
    return firstName.isDisplayed() && lastName.isDisplayed() && email.isDisplayed();
  }

  public void fillCreateAccountForm(String firstName, String lastName, String email, String password) {
    setInputByPlaceholder("First name", firstName);
    setInputByPlaceholder("Last name", lastName);
    setInputByPlaceholder("Enter email address", email);
    setInputByPlaceholder("Confirm email address", email);
    setInputByPlaceholder("Choose a password", password);
    setInputByPlaceholder("Confirm password", password);
  }

  public void tickSignupCheckboxes() {
    clickCheckboxByLabelContains("terms and conditions");
    clickCheckboxByLabelContains("i would like to receive health advice");
  }

  public void clickCreateAccountSubmit() {
    By createBtn = By.xpath("//button[contains(translate(normalize-space(.), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'),'create account')]");
    WebElement button = wait.until(ExpectedConditions.elementToBeClickable(createBtn));
    scrollIntoViewCenter(button);
    button.click();
  }

  private void setInputByPlaceholder(String placeholder, String value) {
    By locator = By.xpath("//input[@placeholder='" + placeholder + "']");
    WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    scrollIntoViewCenter(input);
    input.clear();
    input.sendKeys(value);
  }

  private void clickCheckboxByLabelContains(String textLowerCase) {
    String t = textLowerCase.toLowerCase();
    By labelLocator = By.xpath("//label[contains(translate(normalize-space(.), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'),'" + t + "')]");
    WebElement label = wait.until(ExpectedConditions.presenceOfElementLocated(labelLocator));
    WebElement checkbox = label.findElement(By.cssSelector("input[type='checkbox']"));
    if (!checkbox.isSelected()) {
      ((JavascriptExecutor) driver).executeScript("arguments[0].click();", checkbox);
    }
  }
}
