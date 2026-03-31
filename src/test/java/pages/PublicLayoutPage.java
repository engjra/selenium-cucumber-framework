package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class PublicLayoutPage extends BasePage {

  public PublicLayoutPage(WebDriver driver) {
    super(driver);
  }

  private By searchInput() {
    return By.cssSelector("input[placeholder*='Search' i], input[aria-label*='search' i]");
  }

  private By signInHeaderLink() {
    return By.xpath("//a[contains(translate(normalize-space(.), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'),'sign in')]");
  }

  private By basketHeaderLink() {
    return By.xpath("//a[contains(translate(normalize-space(.), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'),'basket')]");
  }

  public boolean isPublicHeaderVisible() {
    waitForPreviewGateToClear();
    WebElement signIn = wait.until(ExpectedConditions.presenceOfElementLocated(signInHeaderLink()));
    WebElement basket = wait.until(ExpectedConditions.presenceOfElementLocated(basketHeaderLink()));
    return signIn.isDisplayed() && basket.isDisplayed();
  }

  public boolean isSearchVisible() {
    waitForPreviewGateToClear();
    WebElement search = wait.until(ExpectedConditions.presenceOfElementLocated(searchInput()));
    return search.isDisplayed();
  }

  public boolean isTextVisible(String text) {
    waitForPreviewGateToClear();
    String escaped = text.replace("'", "\\'");
    By locator = By.xpath("//*[contains(normalize-space(.), '" + escaped + "')]");
    WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
    return element.isDisplayed();
  }
}
