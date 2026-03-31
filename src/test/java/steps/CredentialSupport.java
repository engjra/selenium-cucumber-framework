package steps;

import org.junit.Assert;

final class CredentialSupport {
  private CredentialSupport() {
  }

  static String requiredEnv(String name) {
    String v = System.getenv(name);
    Assert.assertNotNull("Required environment variable is not set: " + name, v);
    Assert.assertFalse("Environment variable must not be blank: " + name, v.isBlank());
    return v.strip();
  }

  static String optionalEnv(String name, String defaultValue) {
    String v = System.getenv(name);
    if (v == null || v.isBlank()) {
      return defaultValue;
    }
    return v.strip();
  }

  static String loginOrSignupEmail() {
    String login = System.getenv("E2E_LOGIN_EMAIL");
    if (login != null && !login.isBlank()) {
      return login.strip();
    }
    return requiredEnv("E2E_SIGNUP_EMAIL");
  }

  static String loginOrSignupPassword() {
    String login = System.getenv("E2E_LOGIN_PASSWORD");
    if (login != null && !login.isBlank()) {
      return login.strip();
    }
    return requiredEnv("E2E_SIGNUP_PASSWORD");
  }
}
