package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.logging.LogEntry;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

public abstract class BasePage {
  protected final WebDriver driver;
  protected final WebDriverWait wait;
  protected final Path debugDir;

  protected BasePage(WebDriver driver) {
    this.driver = driver;
    this.wait = new WebDriverWait(driver, Duration.ofSeconds(25));
    this.debugDir = Path.of("target", "selenium-debug");
  }

  public void open(String url) {
    long deadline = System.currentTimeMillis() + 20_000;
    RuntimeException last = null;

    while (System.currentTimeMillis() < deadline) {
      try {
        driver.get(url);
        maybeBypassPreviewGate();
        return;
      } catch (org.openqa.selenium.WebDriverException e) {
        last = e;
        String msg = e.getMessage() == null ? "" : e.getMessage();
        if (msg.contains("ERR_CONNECTION_REFUSED") || msg.contains("Connection refused")) {
          try {
            Thread.sleep(1000);
          } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            throw e;
          }
          continue;
        }
        throw e;
      }
    }

    dumpDebugArtifacts("open-connection-refused");
    throw last != null ? last : new RuntimeException("Failed to open url: " + url);
  }

  protected void scrollIntoViewCenter(WebElement element) {
    ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", element);
  }

  protected String attr(WebElement element, String name) {
    String value = element.getAttribute(name);
    return value == null ? "" : value;
  }

  protected boolean parseBooleanEnv(String key, String defaultValue) {
    String value = System.getenv(key);
    if (value == null || value.isBlank()) {
      value = defaultValue;
    }
    return Boolean.parseBoolean(value);
  }

  protected int parseIntEnv(String key, int defaultValue) {
    String value = System.getenv(key);
    if (value == null || value.isBlank()) {
      return defaultValue;
    }
    try {
      return Integer.parseInt(value.trim());
    } catch (NumberFormatException ignored) {
      return defaultValue;
    }
  }

  protected void waitForPreviewGateToClear() {
    if (parseBooleanEnv("HEADLESS", "true")) {
      return;
    }
    int waitSeconds = parseIntEnv("CAPTCHA_WAIT_SECONDS", 300);
    long deadline = System.currentTimeMillis() + (waitSeconds * 1000L);
    while (System.currentTimeMillis() < deadline && isStillOnPreviewGate()) {
      try {
        Thread.sleep(1000);
      } catch (InterruptedException ie) {
        Thread.currentThread().interrupt();
        return;
      }
    }
  }

  private void maybeBypassPreviewGate() {
    String page = driver.getPageSource();
    boolean isPreviewGate = page != null && (
      page.contains("Coming Soon") ||
      page.contains("Preview Code") ||
      page.contains("This store will be launching shortly")
    );

    if (!isPreviewGate) {
      return;
    }

    String previewCode = System.getenv("PREVIEW_CODE");
    if (previewCode == null || previewCode.isBlank()) {
      throw new RuntimeException(
        "A store preview gate was detected but PREVIEW_CODE is not set in the environment."
      );
    }

    WebElement input = wait.until(ExpectedConditions.presenceOfElementLocated(previewCodeInput()));
    input.clear();
    input.sendKeys(previewCode);
    wait.until(ExpectedConditions.elementToBeClickable(previewSubmitButton())).click();

    if (parseBooleanEnv("HEADLESS", "true")) {
      if (isStillOnPreviewGate()) {
        throw new RuntimeException(
          "Preview gate still active after submit (likely reCAPTCHA required). Run with HEADLESS=false and solve CAPTCHA manually."
        );
      }
      return;
    }

    waitForPreviewGateToClear();
  }

  private boolean isStillOnPreviewGate() {
    String page = driver.getPageSource();
    return page != null && (
      page.contains("Coming Soon") ||
      page.contains("Preview Code") ||
      page.contains("This store will be launching shortly")
    );
  }

  private By previewCodeInput() {
    return By.cssSelector(
      "input[name='store_password'], input[name='password'], input[placeholder*='Preview' i], input[aria-label*='Preview' i], input[id*='preview' i], input[type='password'], input[type='text']"
    );
  }

  private By previewSubmitButton() {
    return By.cssSelector("button[type='submit'], input[type='submit']");
  }

  public void dumpDebugArtifacts(String label) {
    try {
      Files.createDirectories(debugDir);
      String safe = label.replaceAll("[^a-zA-Z0-9._-]", "_");

      byte[] png = ((org.openqa.selenium.TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
      Files.write(debugDir.resolve(safe + ".png"), png);

      String html = driver.getPageSource();
      Files.writeString(debugDir.resolve(safe + ".html"), html);

      JavascriptExecutor js = (JavascriptExecutor) driver;
      String appInnerHtml = String.valueOf(js.executeScript(
        "var el=document.getElementById('app'); return el ? el.innerHTML : null;"
      ));
      Files.writeString(debugDir.resolve(safe + ".appInnerHtml.txt"), appInnerHtml);

      String initDataInfo = String.valueOf(js.executeScript(
        "return {initData: (window.__INIT_DATA_FROM_SERVER_RENDER__ !== undefined), asyncState: (window.ASYNC_COMPONENTS_STATE !== undefined), maintenance: !!window.MAINTENANCE_DATA};"
      ));
      Files.writeString(debugDir.resolve(safe + ".initDataInfo.json.txt"), initDataInfo);

      try {
        List<LogEntry> browserLogs = driver.manage().logs().get(LogType.BROWSER).getAll();
        String logsText = browserLogs.stream()
          .map(le -> le.getLevel() + ": " + le.getMessage())
          .collect(Collectors.joining("\n"));
        Files.writeString(debugDir.resolve(safe + ".browserLogs.txt"), logsText);
      } catch (Exception ignoredLogs) {
      }
    } catch (IOException ignored) {
    }
  }
}
