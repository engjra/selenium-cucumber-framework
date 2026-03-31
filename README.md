# Selenium + Cucumber (Page Object Model)

Template UI test project: no credentials, hostnames, or product copy are committed. Configure everything via **environment variables** (see `env.example`).

## Layout

- `src/test/java/pages` — page objects
- `src/test/java/steps` — step definitions
- `src/test/java/runners/TestRunner.java` — default run: `@smoke` only (no secrets required)
- `src/test/java/runners/FullTestRunner.java` — optional: `@smoke`, `@login`, `@signup`, `@content`
- `src/test/resources/features` — Gherkin features

## Prerequisites

- JDK 17+
- Maven
- Chrome (or Chrome for Testing) and a matching ChromeDriver (or WebDriverManager fallback)
- Application reachable at `BASE_URL` / `LOGIN_URL` (your deployment — not stored in this repo)

## Run

Default (smoke: login form visibility + public header/search):

```bash
cd selenium-cucumber-framework
mvn test
```

Full tagged suite (needs env vars below):

```bash
mvn test -Dtest=runners.FullTestRunner
```

## Environment variables

Copy `env.example` to `.env` for documentation; export variables in your shell before `mvn test` (Java does not load `.env` automatically).

| Variable | Purpose |
|----------|---------|
| `BASE_URL` | App root (default `http://localhost:5050` or `http://localhost:$NODE_PORT`) |
| `LOGIN_URL` | Full login URL if not `{BASE_URL}/login` |
| `E2E_LOGIN_EMAIL` / `E2E_LOGIN_PASSWORD` | Login scenario |
| `E2E_SIGNUP_EMAIL` / `E2E_SIGNUP_PASSWORD` | Sign-up scenario; also used after sign-up if login vars unset |
| `E2E_SIGNUP_FIRST_NAME` / `E2E_SIGNUP_LAST_NAME` | Optional (defaults `Test` / `User`) |
| `E2E_PUBLIC_HOME_TEXTS` | Pipe-separated visible substrings for homepage hero scenario (`@content`) |
| `E2E_PUBLIC_NAV_TEXTS` | Same for navigation labels (`@content`) |
| `E2E_PUBLIC_HEADER_TEXTS` | Same for header utility copy (`@content`) |
| `PREVIEW_CODE` | If the storefront shows a password/preview gate |
| `HEADLESS` | Default `true` |
| `CAPTCHA_WAIT_SECONDS` | Headed mode: wait for manual CAPTCHA (see `BasePage`) |
| `SLOW_MO_MS`, `HOLD_BROWSER_SECONDS`, `CHROMEDRIVER_PORT`, … | See `DriverFactory` / `Hooks` |

Example (values are illustrative only):

```bash
export BASE_URL=http://localhost:5050
export E2E_PUBLIC_HEADER_TEXTS='Sign in|Basket'
mvn test -Dtest=runners.FullTestRunner
```

## Reports

- HTML: `target/cucumber-report.html`
- Debug dumps: `target/selenium-debug/` (on some failures)

## Policy

Do not commit real passwords, API keys, preview codes, or internal URLs. Use `env.example` for keys only; keep secrets in CI secrets or a local `.env` (gitignored).
 sekenium-cucumber-pom
