# SeleAuto-08 — Automated UI tests with Selenium

UI automation suite for [Demo Web Shop](https://demowebshop.tricentis.com) built with
**Selenium WebDriver 4.54.0**, **TestNG 7.12.0** and **Allure Report 3**. Tests run against a
remote **Selenium Grid** with Chrome, Edge and Firefox nodes.

---

## Requirements

- JDK **21** (the project compiles with `release 21`)
- Maven 3.9+
- Docker + Docker Compose (the tests use a remote Selenium Grid, not a local ChromeDriver)
- Optional: MySQL only if `AUTO_DB_VALIDATION=true`
- Optional: Allure CLI is only needed by the CI job; locally use `mvn allure:report`

---

## Quick start

```bash
# 1. Start the grid (chrome, edge, firefox + hub on :4444)
docker compose -f docker-compose-v3.yml up -d
curl -fsS http://localhost:4444/status

# 2. Run the full suite (chrome + firefox) against the grid
mvn clean test -Dsurefire.suiteXmlFiles=testng_grid.xml -Dheadless=true

# 3. Focused run: a single test class or a different browser
mvn clean test -Dtest=HomeTest
mvn clean test -Dtest=HomeTest -Dbrowser=edge -Dheadless=true

# 4. Generate and open the report
mvn allure:report
mvn allure:serve
```

`testng_grid.xml` is the only suite file: it runs the whole suite twice, once for Chrome and
once for Firefox. There is no single-browser suite XML — use `-Dtest=...` for a focused run
and `-Dbrowser=...` to change the browser. A `<parameter name="browser">` declared in the
suite takes precedence over `-Dbrowser` / `AUTO_BROWSER`.

The grid URL defaults to `http://localhost:4444/wd/hub`, so `-Dgrid.url` is only needed when
the hub runs elsewhere (for example `-Dgrid.url=http://my-grid:4444/wd/hub`).

---

## Configuration

No credentials or endpoints are hard-coded in the flow logic. `Config` resolves every
value from, in order: **JVM system property → `AUTO_*` environment variable → default**.

| Property | Environment variable | Default | Purpose |
|---|---|---|---|
| `app.url` | `AUTO_APP_URL` | `https://demowebshop.tricentis.com` | Application under test |
| `grid.url` | `AUTO_GRID_URL` | `http://localhost:4444/wd/hub` | Selenium Grid |
| `browser` | `AUTO_BROWSER` | `chrome` | `chrome`, `edge` or `firefox` |
| `headless` | `AUTO_HEADLESS` | `false` | Headless mode for CI |
| `timeout.seconds` | `AUTO_TIMEOUT_SECONDS` | `15` | Explicit wait timeout |
| `retry.count` | `AUTO_RETRY_COUNT` | `2` | Extra attempts per failed test |
| `users.file` | `AUTO_USERS_FILE` | `users.csv` | Credentials CSV on the classpath |
| `db.url` / `db.user` / `db.password` | `AUTO_DB_*` | `…/selenium`, `root`, empty | Optional DB validation |
| `db.validation` | `AUTO_DB_VALIDATION` | `false` | Enables the DB assertion in registration |

Copy `.env.example` and export the variables you need. Nothing reads `.env` automatically.
Never commit real secrets.

### Telemetry (QA Insight)

`qa-insight-sdk` registers `QaiTestNgListener` through the TestNG service loader, so it is
active in every run. It is optional and can be configured with `QAI_*` environment variables
or JVM properties, for example `QAI_ENABLED`, `QAI_ENDPOINT`, `QAI_PROJECT`, `QAI_API_KEY`
and `QAI_RUN_NAME`. Without configuration it points at
`http://localhost:3000/collector/v1/events`. There is no `qa-insight.properties` file in the
repository anymore.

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
├── allure.properties                      # allure.results.directory
├── users.csv                              # username,password,expected
└── META-INF/services/org.testng.ITestNGListener  # global listener registration
testng_grid.xml                            # full suite on chrome + firefox
.github/workflows/selenium.yml             # GitHub Actions
docker-compose-v3.yml                      # Selenium Grid (hub + 3 nodes)
.env.example                               # environment variable template
```

### Design rules

- `BaseTest` owns the WebDriver and creates **one remote session per test method** with
  `RemoteWebDriver` using `Config.GRID_URL`; every test class extends it. Page Objects do
  **not** extend `BaseTest` and hold no duplicate driver.
- The browser is selected by `@Parameters("browser")` in the TestNG suite, or by
  `-Dbrowser` / `AUTO_BROWSER`. Headless mode is controlled by `-Dheadless` / `AUTO_HEADLESS`.
- `TestListener` is registered globally through the TestNG service loader, so retries and
  Allure evidence also work with `mvn test -Dtest=HomeTest` (no suite XML needed).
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

Every test failure attaches retry attempt info, a screenshot for each attempt, and — on the
last attempt — a final screenshot plus the page source. Results are written to
`target/allure-results` (see `allure.properties`). `mvn allure:report` renders them under
`target/site/allure-maven-plugin`; `mvn allure:serve` opens them directly.

The GitHub Actions workflow starts the Grid with `docker-compose-v3.yml` (images pinned to
`4.54.0`, overridable with `SELENIUM_VERSION`), waits for `http://localhost:4444/status`,
runs `testng_grid.xml` in headless mode for Chrome and Firefox, then generates the report
with the Allure CLI into `target/allure-report`, copies it to `public/` and publishes it to
GitHub Pages. Report and cleanup steps use `if: always()`, so they also run when tests fail.

---

## Useful commands

```bash
mvn clean test -Dtest=HomeTest
mvn clean test -Dtest=HomeTest#verifyMainLogo
mvn clean test -Dsurefire.suiteXmlFiles=testng_grid.xml -Dheadless=true
mvn clean test -Dbrowser=edge -Dheadless=true
mvn clean test -Dgrid.url=http://my-grid:4444/wd/hub
mvn clean test -Ddb.validation=true -Ddb.password=...
mvn clean verify -Dsurefire.suiteXmlFiles=testng_grid.xml -Dheadless=true
```
