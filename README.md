# Selenium + Cucumber (Page Object Model)

Maven-based UI tests with Selenium WebDriver, Cucumber, and page objects.

## Layout

- `src/test/java/pages` — page objects
- `src/test/java/steps` — step definitions
- `src/test/java/runners/TestRunner.java` — default: `@smoke`
- `src/test/java/runners/FullTestRunner.java` — `@smoke`, `@login`, `@signup`, `@content`
- `src/test/resources/features` — Gherkin features

## Prerequisites

- JDK 17+
- Maven
- Chrome (or Chrome for Testing) and a matching ChromeDriver (or WebDriverManager fallback)
- Target application available at `BASE_URL` / `LOGIN_URL`

## Run

Smoke (login form + public header/search):

```bash
cd selenium-cucumber-framework
mvn test
```

Full tagged suite:

```bash
mvn test -Dtest=runners.FullTestRunner
```

## Environment variables

See `env.example`. Export variables in the shell before `mvn test` (the JVM does not read `.env` on its own).

| Variable | Purpose |
|----------|---------|
| `BASE_URL` | App root (default `http://localhost:5050` or `http://localhost:$NODE_PORT`) |
| `LOGIN_URL` | Login URL when not `{BASE_URL}/login` |
| `E2E_LOGIN_EMAIL` / `E2E_LOGIN_PASSWORD` | Login scenario |
| `E2E_SIGNUP_EMAIL` / `E2E_SIGNUP_PASSWORD` | Sign-up; reused for post-sign-in if login vars are unset |
| `E2E_SIGNUP_FIRST_NAME` / `E2E_SIGNUP_LAST_NAME` | Optional (defaults `Test` / `User`) |
| `E2E_PUBLIC_HOME_TEXTS` | Pipe-separated substrings, homepage (`@content`) |
| `E2E_PUBLIC_NAV_TEXTS` | Pipe-separated substrings, nav (`@content`) |
| `E2E_PUBLIC_HEADER_TEXTS` | Pipe-separated substrings, header (`@content`) |
| `PREVIEW_CODE` | Store preview / password gate |
| `HEADLESS` | Default `true` |
| `CAPTCHA_WAIT_SECONDS` | Headed mode: manual CAPTCHA wait (`BasePage`) |
| `SLOW_MO_MS`, `HOLD_BROWSER_SECONDS`, `CHROMEDRIVER_PORT`, … | `DriverFactory`, `Hooks` |

```bash
export BASE_URL=http://localhost:5050
export E2E_PUBLIC_HEADER_TEXTS='Sign in|Basket'
mvn test -Dtest=runners.FullTestRunner
```

## Reports

- HTML: `target/cucumber-report.html`
- Debug artifacts: `target/selenium-debug/` (on certain failures)
