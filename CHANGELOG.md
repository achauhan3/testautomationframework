# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [2.0.0] - 2026-12-27

### Added

- Layered framework architecture under `com.org.taf` with clear separation between core utilities (`src/main/java`) and test assets (`src/test/java`, `src/test/resources`).
- `ConfigManager` with layered property precedence (`-D` system properties > environment variables > environment-specific properties > default `config.properties`).
- Thread-safe `DriverManager` using `ThreadLocal<WebDriver>` and Selenium 4's built-in Selenium Manager for Chrome, Firefox, and Edge (including headless mode).
- `BasePage`, `WaitUtils`, and `ScreenshotUtils` built around explicit `WebDriverWait` and `By` locators.
- Reusable `ApiClient` backed by REST-assured 5.5.0 and Jackson 2.17.2 with typed `UserRequest` / `UserResponse` models.
- PicoContainer dependency injection via `TestContext` for per-scenario state isolation across step definitions and `Hooks`.
- Dedicated TestNG runners (`TestRunner`, `UiTestRunner`, `ApiTestRunner`) and Maven profiles (`all`, `unit`, `api`, `ui`) paired with `testng.xml`, `testng-unit.xml`, `testng-api.xml`, and `testng-ui.xml`.
- Offline unit tests (`ConfigManagerTest`, `UserModelTest`) runnable without network or browser access.
- Structured logging via SLF4J 2.0.16 and Logback 1.5.12 (`src/test/resources/logback-test.xml`, writing to `target/logs/test-execution.log`).
- Reorganized feature files under `src/test/resources/features/ui/` (`basic_web_page.feature`, `alerts.feature`, `drag_and_drop.feature`, `file_upload.feature`) and `src/test/resources/features/api/users_api.feature`, plus test fixture `src/test/resources/testdata/sample.txt`.
- GitHub Actions CI workflow (`.github/workflows/ci.yml`), PR template (`.github/pull_request_template.md`), `.editorconfig`, expanded `.gitignore`, and documentation (`README.md`, `CONTRIBUTING.md`, `docs/*.md`).

### Changed

- Upgraded project version to `2.0.0-SNAPSHOT` and standardized compiler target on Java 17 LTS with Maven 3.9+.
- Upgraded core dependencies: Selenium `4.25.0`, Cucumber `7.18.1` (with `cucumber-picocontainer`), TestNG `7.10.2`, REST-assured `5.5.0`, Jackson `2.17.2`, SLF4J `2.0.16`, Logback `1.5.12`.
- Migrated UI test target from deprecated `testpages.herokuapp.com` to `https://testpages.eviltester.com`.
- Refactored UI and API page objects, step definitions, and hooks into dedicated classes (`BasicWebPage`, `AlertWebPage`, `DragDropPage`, `FileUploadPage`, `BasicWebPageStepDefs`, `AlertStepDefs`, `DragDropStepDefs`, `FileUploadStepDefs`, `ApiStepDefs`, `Hooks`).
- Standardized screenshot output under `target/screenshots/` and Cucumber reports under `target/cucumber-reports/`.

### Removed

- Committed browser driver binaries (`src/test/resources/driver/chromedriver.exe`, `src/test/resources/driver/geckodriver.exe`).
- `WebDriverManager` dependency (replaced by Selenium Manager).
- Duplicate Maven dependencies, mismatched compiler versions (`1.8` vs `18`), and unused JUnit 4 / `cucumber-junit` dependencies.
- Scratch/unrelated classes under `src/main/java/non/` (`MultithreadingExample.java`, `Sample.java`, `TestAutomationFramework.java`, `mul.java`) and unused `LoginPage.java`.
- Monolithic legacy `Helper.java`, `BaseClass.java`, `TestStepDef.java`, and `Runner.java` under `testing`.

## [1.0.0] - 2023-08-01

### Added

- Initial Maven-based test automation baseline (`com.org:TestAutomationFramework:1.0-SNAPSHOT`).
- UI automation with Selenium `4.11.0`, Cucumber `7.13.0`, TestNG `7.8.0`, and `WebDriverManager` `5.4.1`.
- API automation with REST-assured `5.3.1` and initial `CreateUsers` POJO.
- Baseline Gherkin features for basic web page, alerts, drag and drop, file upload, and user API flows.
- Single `testng.xml` suite pointing to `testing.Runner`.
