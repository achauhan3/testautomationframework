# CI/CD Guide

Continuous integration is powered by GitHub Actions in [`.github/workflows/ci.yml`](../.github/workflows/ci.yml).

## Workflow Triggers

| Trigger | Behavior |
| --- | --- |
| `push` to `master` / `main` | Runs **Build & Unit Tests** and **API Tests**; runs **UI Tests** on pushes to `master`. |
| `pull_request` to `master` / `main` | Runs **Build & Unit Tests** and **API Tests** to keep PR feedback fast. |
| `workflow_dispatch` | Manual run with optional inputs: `suite` (`unit`, `api`, `ui`, `all`) and `browser` (`chrome`, `firefox`, `edge`). |

Concurrency is configured per workflow and ref so newer commits cancel superseded in-progress runs.

## Pipeline Jobs

```mermaid
flowchart LR
    Unit["build-and-unit-tests\n(mvn -B clean test -Punit)"]
    Api["api-tests\n(mvn -B test -Papi)\ncontinue-on-error: true"]
    Ui["ui-tests\n(mvn -B test -Pui -Dheadless=true)\ncontinue-on-error: true"]

    Unit --> Api
    Unit --> Ui
```

### 1. `build-and-unit-tests`

- Runs on `ubuntu-latest` with Eclipse Temurin **Java 17** (`actions/setup-java@v4` with Maven cache enabled).
- Executes `mvn -B clean test -Punit` — compiles main and test sources and verifies offline unit tests.
- Uploads `target/surefire-reports/` as artifact `unit-surefire-reports` (`if: always()`).
- **Required gate:** any compilation error or unit-test failure fails the workflow.

### 2. `api-tests`

- Depends on `build-and-unit-tests`.
- Executes `mvn -B test -Papi` against `https://reqres.in`.
- Uses `continue-on-error: true` because the public demo API may rate-limit or return transient errors in shared CI runners.
- Uploads `target/cucumber-reports/`, `target/surefire-reports/`, and `target/logs/` as artifact `api-test-reports`.

### 3. `ui-tests`

- Runs on `push` to `master` or when manually dispatched with `suite` set to `ui` or `all`.
- Depends on `build-and-unit-tests`.
- Installs Google Chrome with `browser-actions/setup-chrome@v1` (Selenium Manager automatically resolves the matching ChromeDriver binary).
- Executes `mvn -B test -Pui -Dbrowser="${BROWSER}" -Dheadless=true` (defaults to `chrome`).
- Uses `continue-on-error: true` because the external demo site (`https://testpages.eviltester.com`) may experience transient slowness or availability issues.
- Uploads `target/cucumber-reports/`, `target/screenshots/`, `target/surefire-reports/`, and `target/logs/` as artifact `ui-test-reports`.

## Running Headless in Linux / CI

When running UI tests in headless Linux containers or CI agents without an X server:

- Always pass `-Dheadless=true` (also the default in `config.properties`).
- `DriverManager` configures headless flags (such as Chrome's `--headless=new`, `--no-sandbox`, `--disable-dev-shm-usage`, and a deterministic window size).
- Never commit `chromedriver`, `geckodriver`, or `msedgedriver` binaries; Selenium `4.25.0` resolves them automatically at runtime.
- If running inside a locked-down corporate network that blocks Selenium Manager downloads, pre-install the matching browser/driver on the runner image or point Selenium to an internal mirror.

## Inspecting Report Artifacts

1. Open the **Actions** tab in GitHub and select the workflow run.
2. Scroll to **Artifacts** at the bottom of the run summary.
3. Download:
   - `unit-surefire-reports`: TestNG/Surefire XML and HTML output.
   - `api-test-reports`: Cucumber HTML/JSON reports, Surefire reports, and `test-execution.log`.
   - `ui-test-reports`: Cucumber HTML/JSON reports (with embedded failure screenshots), raw PNGs in `target/screenshots/`, Surefire reports, and `test-execution.log`.

## Extending to Docker / Selenium Grid

To run UI tests against a containerized Selenium Grid (for cross-browser scaling or reproducible browser versions):

1. Add a `docker-compose.yml` running `selenium/hub` plus `selenium/node-chrome`, `selenium/node-firefox`, and `selenium/node-edge` (or use Testcontainers / GitHub Actions `services:`).
2. Add a `remote.url` property (e.g., `http://localhost:4444/wd/hub`) to `ConfigManager` and `config.properties`.
3. Update `DriverManager` to instantiate `RemoteWebDriver(new URL(remoteUrl), options)` when `remote.url` is non-empty, falling back to local `ChromeDriver` / `FirefoxDriver` / `EdgeDriver` otherwise.
4. Override in CI with `-Dremote.url=http://selenium-hub:4444/wd/hub -Dbrowser=firefox`.
5. Optionally enable parallel execution in `testng-ui.xml` (`parallel="tests"` or `data-provider-thread-count`), which `ThreadLocal<WebDriver>` in `DriverManager` and per-scenario `TestContext` already support.
