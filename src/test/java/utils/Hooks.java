package utils;

import io.cucumber.java.AfterAll;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Before;

public class Hooks {

  @Before("@smoke or @login or @signup or @content or @public")
  public void beforeUiScenario() {
    DriverFactory.getDriver();
  }

  @AfterStep
  public void afterEachStepSlowMo() {
    int slowMs = parseIntEnv("SLOW_MO_MS", 0);
    if (slowMs <= 0) {
      return;
    }
    try {
      Thread.sleep(slowMs);
    } catch (InterruptedException ie) {
      Thread.currentThread().interrupt();
    }
  }

  @AfterAll
  public static void afterAllScenarios() {
    holdBrowserIfConfigured();
    DriverFactory.quitDriver();
  }

  private static void holdBrowserIfConfigured() {
    if (parseBooleanEnvStatic("HEADLESS", "true")) {
      return;
    }

    int holdSeconds = parseIntEnvStatic("HOLD_BROWSER_SECONDS", 0);
    if (holdSeconds <= 0) {
      return;
    }

    try {
      Thread.sleep(holdSeconds * 1000L);
    } catch (InterruptedException ie) {
      Thread.currentThread().interrupt();
    }
  }

  private static boolean parseBooleanEnvStatic(String key, String defaultValue) {
    String value = System.getenv(key);
    if (value == null || value.isBlank()) {
      value = defaultValue;
    }
    return Boolean.parseBoolean(value);
  }

  private int parseIntEnv(String key, int defaultValue) {
    return parseIntEnvStatic(key, defaultValue);
  }

  private static int parseIntEnvStatic(String key, int defaultValue) {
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
}

