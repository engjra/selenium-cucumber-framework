package utils;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.IOException;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

/**
 * Chrome WebDriver per thread ({@link ThreadLocal}).
 * Env: BASE_URL, HEADLESS, NODE_PORT (default base port 5050 if unset), LOGIN_URL, etc.
 */
public class DriverFactory {
  private static final ThreadLocal<WebDriver> driverHolder = new ThreadLocal<>();

  private static void configureWebDriverManagerCache() {
    String envPath = System.getenv("WDM_CACHE_PATH");
    Path cacheDir = (envPath == null || envPath.isBlank())
      ? Path.of("target", "wdm-cache")
      : Path.of(envPath);

    try {
      Files.createDirectories(cacheDir);
    } catch (Exception ignored) {
    }

    System.setProperty("wdm.cachePath", cacheDir.toAbsolutePath().toString());
    System.setProperty("wdm.avoidResolutionCache", "true");
  }

  public static WebDriver getDriver() {
    if (driverHolder.get() == null) {
      driverHolder.set(createDriver());
    }
    return driverHolder.get();
  }

  public static void quitDriver() {
    WebDriver driver = driverHolder.get();
    if (driver != null) {
      driver.quit();
    }
    driverHolder.remove();
  }

  public static String getBaseUrl() {
    String baseUrl = System.getenv("BASE_URL");
    if (baseUrl != null && !baseUrl.isBlank()) {
      return baseUrl;
    }

    String nodePort = System.getenv("NODE_PORT");
    String port = (nodePort == null || nodePort.isBlank()) ? "5050" : nodePort;
    return "http://localhost:" + port;
  }

  public static String getLoginUrl() {
    String loginUrl = System.getenv("LOGIN_URL");
    if (loginUrl != null && !loginUrl.isBlank()) {
      return loginUrl;
    }
    return getBaseUrl() + "/login";
  }

  private static WebDriver createDriver() {
    // In restricted sandboxes, `localhost` can resolve in a way where connecting
    // to the driver server times out (IPv6-related restrictions). Prefer IPv4.
    System.setProperty("java.net.preferIPv4Stack", "true");

    boolean headless = parseBooleanEnv("HEADLESS", "true");

    ChromeOptions options = new ChromeOptions();

    String envBinary = System.getenv("CHROME_BINARY");
    String chromeBinaryTesting = "/Applications/Google Chrome for Testing.app/Contents/MacOS/Google Chrome for Testing";
    String chromeBinaryStable = "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome";

    String chosenBinary = envBinary;
    if (chosenBinary == null || chosenBinary.isBlank()) {
      if (Files.exists(Path.of(chromeBinaryTesting))) chosenBinary = chromeBinaryTesting;
      else if (Files.exists(Path.of(chromeBinaryStable))) chosenBinary = chromeBinaryStable;
    }
    if (chosenBinary != null && !chosenBinary.isBlank()) {
      options.setBinary(chosenBinary);
    }

    String sysDriver = System.getenv("WEBDRIVER_CHROME_DRIVER");
    if (sysDriver == null || sysDriver.isBlank()) {
      sysDriver = "/usr/local/bin/chromedriver";
    }
    if (Files.exists(Path.of(sysDriver))) {
      System.setProperty("webdriver.chrome.driver", sysDriver);
    } else {
      configureWebDriverManagerCache();
      WebDriverManager.chromedriver().setup();
    }

    options.addArguments("--no-sandbox");
    options.addArguments("--disable-dev-shm-usage");
    options.addArguments("--disable-gpu");
    options.addArguments("--disable-software-rasterizer");

    if (headless) {
      options.addArguments("--headless=new");
    }

    options.addArguments("--window-size=1400,900");

    // ChromeDriverService on an OS-assigned port (Selenium's default port probing can fail in sandboxes).
    String portEnv = System.getenv("CHROMEDRIVER_PORT");
    if (portEnv != null && !portEnv.isBlank()) {
      try {
        int port = Integer.parseInt(portEnv.trim());
        WebDriver driver = new ChromeDriver(buildChromeDriverService(port), options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));
        return driver;
      } catch (Exception e) {
        System.err.println("[DriverFactory] ChromeDriver failed using CHROMEDRIVER_PORT=" + portEnv + ", falling back to OS-assigned port. Cause: " + e);
      }
    }

    int osPort = pickOsAssignedPort();
    WebDriver driver = new ChromeDriver(buildChromeDriverService(osPort), options);

    driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));

    return driver;
  }

  private static ChromeDriverService buildChromeDriverService(int port) {
    boolean verbose = parseBooleanEnv("CHROMEDRIVER_VERBOSE", "false");
    OutputStream logOut = OutputStream.nullOutputStream();
    String logMode = System.getenv("CHROMEDRIVER_LOG");
    if (logMode != null && !logMode.isBlank()) {
      if ("stdout".equalsIgnoreCase(logMode.trim())) logOut = System.out;
      else if ("stderr".equalsIgnoreCase(logMode.trim())) logOut = System.err;
    }

    return new ChromeDriverService.Builder()
      .usingPort(port)
      .withAllowedListIps("127.0.0.1")
      .withVerbose(verbose)
      .withLogOutput(logOut)
      .build();
  }

  private static int pickOsAssignedPort() {
    try (ServerSocket socket = new ServerSocket(0)) {
      socket.setReuseAddress(true);
      return socket.getLocalPort();
    } catch (IOException e) {
      throw new RuntimeException("Failed to acquire an OS-assigned free port for ChromeDriver", e);
    }
  }

  private static boolean parseBooleanEnv(String key, String defaultValue) {
    String value = System.getenv(key);
    if (value == null || value.isBlank()) value = defaultValue;
    return Boolean.parseBoolean(value);
  }
}

