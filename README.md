# SeleAuto-08 — Automated UI tests with Selenium

UI automation suite for [Demo Web Shop](https://demowebshop.tricentis.com) built with
**Selenium WebDriver 4**, **TestNG** and **Allure Report 3**.

---

## Requirements

- JDK **21** (the project compiles with `release 21`)
- Maven 3.9+
- A local Chrome, Edge or Firefox installation (Selenium Manager resolves the driver)
- Optional: MySQL only if `AUTO_DB_VALIDATION=true`

## Quick start

```bash
# 1. Run everything (default browser: chrome)
mvn clean test

# 2. Run with a specific suite / browser / headless mode
mvn clean test -Dsurefire.suiteXmlFiles=testng.xml -Dbrowser=firefox -Dheadless=true

# 3. Generate and open the report
mvn allure:report
mvn allure:serve
```

`testng.xml` runs the full suite; `testng_2.xml` is a minimal cart-only suite used while debugging.
The `browser` parameter declared in a TestNG suite takes precedence over `-Dbrowser` / `AUTO_BROWSER`.

---

## Configuration

No credentials or endpoints are hard-coded in the flow logic. `Config` resolves every
value from, in order: **JVM system property → `AUTO_*` environment variable → default**.

| Property | Environment variable | Default | Purpose |
|---|---|---|---|
| `app.url` | `AUTO_APP_URL` | `https://demowebshop.tricentis.com` | Application under test |
| `browser` | `AUTO_BROWSER` | `chrome` | `chrome`, `edge` or `firefox` (installed locally) |
| `headless` | `AUTO_HEADLESS` | `false` | Headless mode for CI |
| `timeout.seconds` | `AUTO_TIMEOUT_SECONDS` | `15` | Explicit wait timeout |
| `retry.count` | `AUTO_RETRY_COUNT` | `2` | Extra attempts per failed test |
| `users.file` | `AUTO_USERS_FILE` | `users.csv` | Credentials CSV on the classpath |
| `db.url` / `db.user` / `db.password` | `AUTO_DB_*` | `…/selenium`, `root`, empty | Optional DB validation |
| `db.validation` | `AUTO_DB_VALIDATION` | `false` | Enables the DB assertion in registration |
| `login.email` / `login.password` | `AUTO_LOGIN_*` | empty | Optional credentials used by `LoginPage.fillOutForm()` |

Copy `.env.example` and export the variables you need. Never commit real secrets.

---

## Structure

```
src/test/java/com/store/
├── listeners/  TestListener.java          # retries + Allure evidence on failure
├── pages/      BasePage.java              # single driver + explicit waits only
│               HomePage, LoginPage, RegisterPage,
│               ProductPage, CartPage, CheckoutPage, SecurityPage
│               RegistrationData.java      # record returned by registration helpers
├── tests/      HomeTest, LoginTest, RegisterTest,
│               ProductTest, CartTest, CheckoutTest, SecurityTest
└── utils/      BaseTest.java              # session fixture (@BeforeMethod/@AfterMethod)
                Config.java                # externalised configuration
                CsvData, DataProviders     # data driven tests and injection payloads
                DBValidation               # optional SQL checks
                MenuCategory, Retry, TestFlows, AllureUtils
src/test/resources/
├── allure.properties
└── users.csv                              # email,password,expected
testng.xml                                 # full suite (default)
testng_2.xml                               # cart-only debugging suite
.github/workflows/selenium.yml             # GitHub Actions
```

### Design rules

- `BaseTest` owns the WebDriver and creates **one local browser session per test method**;
  every test class extends it. Page Objects do **not** extend `BaseTest` and hold no duplicate driver.
- There is no remote Grid: Chrome, Edge and Firefox are launched locally and Selenium Manager
  resolves the driver binary. Headless mode is controlled by `AUTO_HEADLESS` / `-Dheadless`.
- `BasePage` uses only `WebDriverWait` (no implicit waits) and exposes `find`, `visible`,
  `click`, `type`, `submit`, `text`, `isDisplayedElement`.
- All page actions are annotated with `@Step`, so the Allure report reads like a manual test.
- `TestFlows` contains shared preconditions (register a user, log in, add a product).

---

## Test coverage

| Module | Tests |
|---|---|
| Home | logo, search input, top menu, footer, title, featured products, screenshot evidence |
| Login | data-driven valid/invalid login (`users.csv`), form elements, invalid credentials |
| Register | success, empty email, mismatching and weak passwords, missing first name, form elements |
| Product | product details, price format, add-to-cart confirmation |
| Cart | add, remove, total calculation, page load, quantity counter |
| Checkout | authenticated flow, missing authentication, step elements, guest behaviour, place order |
| Security | SQL injection payloads, script injection, password policy, search XSS, session invalidation, HTTPS |

`users.csv` rows declare the expected result so the same data provider covers both
successful and failed logins:

```csv
username,password,expected
user@example.com,secret123,success
admin@example.com,wrong,failure
```

---

## Reports and CI

Every test failure attaches: retry attempt info, a screenshot for each attempt, a final
screenshot and the page source. Results are written to `target/allure-results`
(see `allure.properties`) and `mvn allure:report` renders them under
`target/site/allure-maven-plugin`.

The GitHub Actions workflow runs the configured TestNG suite in a local headless Chrome,
generates the Allure report and publishes it to GitHub Pages.

---

## Useful commands

```bash
mvn clean test -Dtest=HomeTest
mvn clean test -Dtest=HomeTest#verifyMainLogo
mvn clean test -Dsurefire.suiteXmlFiles=testng.xml -Dbrowser=edge -Dheadless=true
mvn clean test -Dsurefire.suiteXmlFiles=testng_2.xml
mvn clean test -Ddb.validation=true -Ddb.password=...
```
