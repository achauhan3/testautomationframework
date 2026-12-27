# TestAutomationFramework

[![CI](https://github.com/achauhan3/testautomationframework/actions/workflows/ci.yml/badge.svg)](https://github.com/achauhan3/testautomationframework/actions/workflows/ci.yml)
![Java 17](https://img.shields.io/badge/Java-17%20LTS-blue)
![Maven 3.9+](https://img.shields.io/badge/Maven-3.9%2B-C71A36)
![Selenium 4.25.0](https://img.shields.io/badge/Selenium-4.25.0-43B02A)
![Cucumber 7.18.1](https://img.shields.io/badge/Cucumber-7.18.1-23D96C)
![TestNG 7.10.2](https://img.shields.io/badge/TestNG-7.10.2-FF6B00)
![REST-assured 5.5.0](https://img.shields.io/badge/REST--assured-5.5.0-3C78D8)

A standardized, layered UI & API test automation framework (`com.org:TestAutomationFramework:2.0.0-SNAPSHOT`) built with **Java 17 LTS**, **Selenium 4**, **Cucumber 7 BDD (PicoContainer DI)**, **TestNG**, **REST-assured**, **Jackson**, and **SLF4J/Logback**.

## Key Features

- **Zero driver binaries:** Uses Selenium `4.25.0`'s built-in **Selenium Manager** for Chrome, Firefox, and Edge—no committed `.exe` or driver executables.
- **Parallel-safe WebDriver:** `ThreadLocal<WebDriver>` lifecycle in `DriverManager`, initialized only for `@ui` scenarios and always cleaned up in `@After`.
- **Clean BDD state isolation:** Per-scenario dependency injection via **Cucumber PicoContainer** (`TestContext`) with no static mutable state.
- **Resilient Page Objects:** `BasePage` uses explicit `WebDriverWait` (`WaitUtils`) and `By` locators instead of `PageFactory` / `@CacheLookup`.
- **Typed API testing:** `ApiClient` backed by **REST-assured 5.5.0** and **Jackson 2.17.2** request/response POJOs.
- **Layered configuration:** Override any setting via `-D` system properties, environment variables, environment-specific properties files, or `config.properties`.
- **Maven profile separation:** Run `unit`, `api`, `ui`, or `all` suites independently, plus tag-based filtering.
- **Rich reporting & logging:** Cucumber HTML/JSON reports, Surefire reports, automatic failure screenshots (embedded and saved), and structured Logback logs.
- **CI ready:** GitHub Actions pipeline runs unit, API, and headless Chrome UI suites with uploaded artifacts.

## Architecture Overview

```mermaid
flowchart TD
    Runners["Runners & Suites\n(Maven Profiles + TestNG XML + Cucumber)"]
    Glue["Hooks & Step Definitions\n(PicoContainer TestContext DI)"]
    Domain["Page Objects & API POJOs"]
    Core["Core Infrastructure\n(ConfigManager, DriverManager, BasePage, WaitUtils, ScreenshotUtils, ApiClient)"]
    Targets["Target Systems\ntestpages.eviltester.com (UI) | reqres.in (API)"]

    Runners --> Glue
    Glue --> Domain
    Glue --> Core
    Domain --> Core
    Core --> Targets
```

See [docs/architecture.md](docs/architecture.md) for the full layered design, sequence diagrams, and engineering rationale.

## Prerequisites

- **JDK 17 LTS** (`java -version`)
- **Maven 3.9+** (`mvn -version`)
- **Browser** (Chrome, Firefox, or Edge) for local UI test runs — Selenium Manager fetches the matching driver automatically.

## Quick Start

```bash
# Clone the repository
git clone https://github.com/achauhan3/testautomationframework.git
cd testautomationframework

# 1. Run fast offline unit tests (no browser or network required)
mvn -B clean test -Punit

# 2. Run the API test suite (targets https://reqres.in)
mvn test -Papi

# 3. Run the UI test suite in headless Chrome (targets https://testpages.eviltester.com)
mvn test -Pui -Dbrowser=chrome -Dheadless=true
```

## Command Reference

| Task | Command |
| --- | --- |
| Run all UI & API tests (`testng.xml`) | `mvn test` or `mvn test -Pall` |
| Run offline unit tests (`testng-unit.xml`) | `mvn test -Punit` |
| Run API tests only (`testng-api.xml`) | `mvn test -Papi` |
| Run UI tests only (`testng-ui.xml`) | `mvn test -Pui` |
| Filter by Cucumber tag | `mvn test -Dcucumber.filter.tags="@smoke"` |
| Switch browser | `mvn test -Pui -Dbrowser=firefox` (or `chrome`, `edge`) |
| Run UI tests with visible browser | `mvn test -Pui -Dheadless=false` |
| Select environment properties | `mvn test -Denv=staging` |
| Override target base URLs | `mvn test -Dui.base.url=https://example.com -Dapi.base.url=https://api.example.com` |

## Project Layout

```text
.
├── .github/
│   ├── pull_request_template.md
│   └── workflows/ci.yml
├── docs/
│   ├── architecture.md
│   ├── ci-cd.md
│   ├── configuration.md
│   └── writing-tests.md
├── src/
│   ├── main/java/com/org/taf/
│   │   ├── api/ApiClient.java
│   │   ├── base/BasePage.java
│   │   ├── config/ConfigManager.java
│   │   ├── driver/DriverManager.java
│   │   └── utils/
│   │       ├── ScreenshotUtils.java
│   │       └── WaitUtils.java
│   └── test/
│       ├── java/com/org/taf/
│       │   ├── api/models/          # UserRequest, UserResponse
│       │   ├── context/             # TestContext (PicoContainer DI)
│       │   ├── hooks/               # Hooks (@Before/@After @ui & @api)
│       │   ├── pages/               # BasicWebPage, AlertWebPage, DragDropPage, FileUploadPage
│       │   ├── runners/             # TestRunner, UiTestRunner, ApiTestRunner
│       │   ├── stepdefs/            # BasicWebPageStepDefs, AlertStepDefs, DragDropStepDefs, FileUploadStepDefs, ApiStepDefs
│       │   └── unit/                # ConfigManagerTest, UserModelTest
│       └── resources/
│           ├── features/
│           │   ├── api/users_api.feature
│           │   └── ui/              # basic_web_page, alerts, drag_and_drop, file_upload
│           ├── testdata/sample.txt
│           ├── config.properties
│           ├── cucumber.properties
│           └── logback-test.xml
├── pom.xml
├── testng.xml                       # Default / -Pall
├── testng-unit.xml                  # -Punit
├── testng-api.xml                   # -Papi
├── testng-ui.xml                    # -Pui
├── .editorconfig
├── .gitignore
├── CHANGELOG.md
├── CONTRIBUTING.md
└── README.md
```

## Configuration Summary

Precedence order: **JVM `-D` system property** > **Environment variable** > **env-specific `config-<env>.properties`** > **`src/test/resources/config.properties`**.

| Property | Default | Purpose |
| --- | --- | --- |
| `browser` | `chrome` | `chrome`, `firefox`, or `edge` |
| `headless` | `true` | Headless browser mode |
| `ui.base.url` | `https://testpages.eviltester.com` | UI demo target (migrated from deprecated `testpages.herokuapp.com`) |
| `api.base.url` | `https://reqres.in` | API demo target |
| `implicit.wait.seconds` | `0` | Selenium implicit wait (kept at `0` for explicit wait determinism) |
| `explicit.wait.seconds` | `15` | Default explicit `WebDriverWait` timeout |
| `page.load.timeout.seconds` | `30` | Page load timeout |
| `screenshot.dir` | `target/screenshots` | Failure screenshot directory |
| `screenshot.on.failure` | `true` | Save PNG screenshots on `@ui` failure |

See [docs/configuration.md](docs/configuration.md) for full details, `cucumber.properties`, and Logback configuration.

## Reporting

| Report / Output | Path |
| --- | --- |
| Cucumber HTML & JSON reports | `target/cucumber-reports/` |
| Surefire test reports | `target/surefire-reports/` |
| Screenshots on UI failure | `target/screenshots/` |
| Execution log | `target/logs/test-execution.log` |

## CI/CD

GitHub Actions (`.github/workflows/ci.yml`) runs on `push` / `pull_request` to `master` and `main`, and supports manual `workflow_dispatch` with `suite` (`unit`, `api`, `ui`, `all`) and `browser` (`chrome`, `firefox`, `edge`) inputs:

- **`build-and-unit-tests`:** required gate (`mvn -B clean test -Punit`), uploads Surefire reports.
- **`api-tests`:** `mvn -B test -Papi` (`continue-on-error: true` for external API rate limits), uploads Cucumber, Surefire, and log artifacts.
- **`ui-tests`:** runs on `push` to `master` or manual dispatch using Chrome headless (`continue-on-error: true`), uploads Cucumber reports, screenshots, Surefire reports, and logs.

See [docs/ci-cd.md](docs/ci-cd.md) for details and Docker/Selenium Grid extension notes.

## Documentation

- [Architecture](docs/architecture.md)
- [Configuration](docs/configuration.md)
- [Writing Tests](docs/writing-tests.md)
- [CI/CD Guide](docs/ci-cd.md)
- [Contributing](CONTRIBUTING.md)
- [Changelog](CHANGELOG.md)

## Troubleshooting

- **Wrong Java version / `release version 17 not supported`:** Ensure `JAVA_HOME` points to JDK 17 LTS and verify with `mvn -version`.
- **Browser or driver fails to launch in headless Linux:** Pass `-Dheadless=true` and ensure the browser binary (Chrome/Firefox/Edge) is installed; Selenium Manager handles the driver binary automatically when outbound internet access is available.
- **Corporate proxy blocks Selenium Manager:** Configure Maven/HTTP proxy settings or pre-provision the matching WebDriver on `PATH`.
- **API tests fail with HTTP 429 or timeouts:** `https://reqres.in` is a public demo API that can rate-limit requests. Re-run later or point to a local/mock server via `-Dapi.base.url=...`.
- **UI tests fail intermittently:** `https://testpages.eviltester.com` is an external demo site. Check `target/screenshots/` and `target/logs/test-execution.log` for diagnostics, or increase `-Dexplicit.wait.seconds=25`.
- **Stale Maven artifacts:** Run `mvn -B clean test -Punit` to clear `target/` before re-running.

## License

No `LICENSE` file is currently included in this repository. If you plan to publish or redistribute this project, choose and add an appropriate license file (for example, MIT or Apache-2.0).
