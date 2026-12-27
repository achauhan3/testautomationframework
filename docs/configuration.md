# Configuration Reference

All runtime settings are resolved through `com.org.taf.config.ConfigManager`. Values can be customized via properties files, environment variables, or JVM `-D` system properties without modifying source code.

## Precedence Order

When resolving a configuration key (for example, `ui.base.url`), `ConfigManager` checks sources from highest to lowest priority:

1. **JVM system property** (`-D<key>=<value>`, e.g., `-Dbrowser=firefox -Dheadless=false`)
2. **Environment variable** (uppercase with dots replaced by underscores, e.g., `UI_BASE_URL`, `API_BASE_URL`, `BROWSER`, `HEADLESS`)
3. **Environment-specific properties file** (selected with `-Denv=<name>`, e.g., `-Denv=staging` loads `src/test/resources/config-staging.properties` if present on the classpath)
4. **Default properties file** (`src/test/resources/config.properties`)

> [!TIP]
> For personal overrides you do not want committed, place secrets or local settings in environment variables or a gitignored `config-local.properties` / `*.local.properties` file.

## `src/test/resources/config.properties`

Default values shipped with the repository:

| Property | Default | Environment Variable | Description |
| --- | --- | --- | --- |
| `browser` | `chrome` | `BROWSER` | Target browser for UI tests: `chrome`, `firefox`, or `edge`. |
| `headless` | `true` | `HEADLESS` | Run browser without a visible window (`true` or `false`). Recommended `true` in CI/Linux. |
| `ui.base.url` | `https://testpages.eviltester.com` | `UI_BASE_URL` | Base URL for UI Page Objects (migrated from deprecated `testpages.herokuapp.com`). |
| `api.base.url` | `https://reqres.in` | `API_BASE_URL` | Base URI for `ApiClient` REST-assured requests. |
| `implicit.wait.seconds` | `0` | `IMPLICIT_WAIT_SECONDS` | Selenium implicit wait timeout. Keep at `0` so explicit waits remain deterministic. |
| `explicit.wait.seconds` | `15` | `EXPLICIT_WAIT_SECONDS` | Default timeout for `WebDriverWait` inside `WaitUtils` and `BasePage`. |
| `page.load.timeout.seconds` | `30` | `PAGE_LOAD_TIMEOUT_SECONDS` | Maximum wait for browser page navigation (`pageLoadTimeout`). |
| `screenshot.dir` | `target/screenshots` | `SCREENSHOT_DIR` | Directory where failure screenshots are written by `ScreenshotUtils`. |
| `screenshot.on.failure` | `true` | `SCREENSHOT_ON_FAILURE` | Save a PNG screenshot to `screenshot.dir` when a `@ui` scenario fails. |

### Common Runtime Overrides

```bash
# Run UI tests in visible Firefox
mvn test -Pui -Dbrowser=firefox -Dheadless=false

# Run UI tests against a staging environment
mvn test -Pui -Denv=staging -Dui.base.url=https://staging.example.com

# Run API tests against a custom base URL
mvn test -Papi -Dapi.base.url=https://api.staging.example.com

# Filter scenarios by Cucumber tag expression
mvn test -Dcucumber.filter.tags="@smoke and not @wip"
```

## `src/test/resources/cucumber.properties`

Controls Cucumber runtime defaults:

```properties
cucumber.publish.quiet=true
```

| Property | Default | Description |
| --- | --- | --- |
| `cucumber.publish.quiet` | `true` | Suppresses the Cucumber Cloud report publishing banner in console output. |

You can also pass standard Cucumber system properties on the Maven command line, such as `-Dcucumber.filter.tags="@smoke"` or `-Dcucumber.execution.dry-run=true`.

## `src/test/resources/logback-test.xml`

SLF4J 2.0.16 + Logback 1.5.12 logging configuration used during test execution:

- **Appenders:**
  - `CONSOLE`: prints formatted logs to stdout.
  - `FILE`: writes formatted logs to `target/logs/test-execution.log` (`<append>false</append>`, starting fresh each run).
- **Pattern:** `%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n`
- **Logger levels:**
  - `com.org.taf`: `INFO`
  - `org.openqa.selenium`, `io.netty`, `org.asynchttpclient`, `io.restassured`, `org.apache.http`: `WARN`
  - Root logger: `INFO`

To inspect verbose HTTP or WebDriver diagnostics while debugging locally, temporarily raise the relevant logger level to `DEBUG` in `logback-test.xml`.

## Maven Profiles & TestNG Suites

| Profile | Command | TestNG Suite XML | Target |
| --- | --- | --- | --- |
| `all` (default) | `mvn test` or `mvn test -Pall` | `testng.xml` | `com.org.taf.runners.TestRunner` (all UI & API features) |
| `unit` | `mvn test -Punit` | `testng-unit.xml` | `com.org.taf.unit` (offline unit tests) |
| `api` | `mvn test -Papi` | `testng-api.xml` | `com.org.taf.runners.ApiTestRunner` (`@api` features) |
| `ui` | `mvn test -Pui` | `testng-ui.xml` | `com.org.taf.runners.UiTestRunner` (`@ui` features) |

## Output Artifacts

| Artifact | Location |
| --- | --- |
| Cucumber HTML & JSON reports | `target/cucumber-reports/` |
| Surefire XML & text reports | `target/surefire-reports/` |
| Failure screenshots (PNG) | `target/screenshots/` |
| Execution log | `target/logs/test-execution.log` |
