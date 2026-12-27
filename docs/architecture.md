# Architecture

**TestAutomationFramework** (`com.org:TestAutomationFramework:2.0.0-SNAPSHOT`) follows a layered architecture that separates test specifications, glue/state management, domain abstractions (Page Objects and API clients), and reusable core infrastructure.

## Layered Architecture

```mermaid
flowchart TD
    subgraph Runners["Test Execution & Specs"]
        Profiles["Maven Profiles (all / unit / api / ui)"]
        Suites["TestNG XML Suites"]
        TestRunners["TestRunner / UiTestRunner / ApiTestRunner"]
        Features["Gherkin Features (features/ui, features/api)"]
        UnitTests["Offline Unit Tests (com.org.taf.unit)"]
    end

    subgraph Glue["Glue, Lifecycle & DI"]
        Hooks["Hooks (@Before/@After @ui & @api)"]
        Context["TestContext (PicoContainer DI)"]
        StepDefs["Step Definitions (UI & API)"]
    end

    subgraph Domain["Domain Layer"]
        Pages["Page Objects (BasicWebPage, AlertWebPage, DragDropPage, FileUploadPage)"]
        Models["API POJOs (UserRequest, UserResponse)"]
    end

    subgraph Core["Core Framework (src/main/java/com/org/taf)"]
        BasePage["BasePage"]
        WaitUtils["WaitUtils"]
        DriverManager["DriverManager (ThreadLocal WebDriver)"]
        ScreenshotUtils["ScreenshotUtils"]
        ApiClient["ApiClient (REST-assured + Jackson)"]
        ConfigManager["ConfigManager"]
    end

    Profiles --> Suites --> TestRunners --> Features
    Suites --> UnitTests
    TestRunners --> Hooks
    TestRunners --> StepDefs
    Hooks --> Context
    StepDefs --> Context
    StepDefs --> Pages
    StepDefs --> Models
    Context --> ApiClient
    Context --> DriverManager
    Hooks --> DriverManager
    Hooks --> ScreenshotUtils
    Pages --> BasePage
    BasePage --> WaitUtils
    DriverManager --> ConfigManager
    ApiClient --> ConfigManager
    WaitUtils --> ConfigManager
    ScreenshotUtils --> ConfigManager
    UnitTests --> ConfigManager
    UnitTests --> Models
```

### Package Responsibilities

| Layer | Location | Responsibility |
| --- | --- | --- |
| Core configuration | `src/main/java/com/org/taf/config/ConfigManager.java` | Layered lookup of runtime properties with precedence rules |
| Driver lifecycle | `src/main/java/com/org/taf/driver/DriverManager.java` | Thread-safe `WebDriver` creation (Selenium Manager), headless/browser options, cleanup |
| Page base | `src/main/java/com/org/taf/base/BasePage.java` | Common navigation, click, input, text, alert, and wait-backed interactions |
| Utilities | `src/main/java/com/org/taf/utils/WaitUtils.java`, `ScreenshotUtils.java` | Explicit `WebDriverWait` helpers and PNG screenshot capture |
| API client | `src/main/java/com/org/taf/api/ApiClient.java` | REST-assured request specification, base URI setup, typed HTTP helpers |
| API models | `src/test/java/com/org/taf/api/models/` | Jackson request/response POJOs (`UserRequest`, `UserResponse`) |
| DI container | `src/test/java/com/org/taf/context/TestContext.java` | Per-scenario state shared via Cucumber PicoContainer |
| Lifecycle hooks | `src/test/java/com/org/taf/hooks/Hooks.java` | Tag-scoped `@Before`/`@After` setup and teardown |
| Page Objects | `src/test/java/com/org/taf/pages/` | Page-specific `By` locators and high-level user actions |
| Runners | `src/test/java/com/org/taf/runners/` | TestNG + Cucumber runners (`TestRunner`, `UiTestRunner`, `ApiTestRunner`) |
| Step definitions | `src/test/java/com/org/taf/stepdefs/` | Gherkin-to-code glue and TestNG assertions |
| Unit tests | `src/test/java/com/org/taf/unit/` | Fast, offline TestNG verification of core logic and POJOs |

## Scenario Lifecycle

### UI Scenario (`@ui`)

`Hooks` isolates WebDriver creation strictly to `@ui` scenarios so API tests never pay browser startup cost.

```mermaid
sequenceDiagram
    participant Runner as "UiTestRunner / TestRunner"
    participant Pico as "PicoContainer (TestContext)"
    participant Hooks as "Hooks (@ui)"
    participant DM as "DriverManager (ThreadLocal)"
    participant Step as "UI StepDefs"
    participant Page as "Page Object / BasePage"
    participant Shots as "ScreenshotUtils"

    Runner->>Pico: Create fresh TestContext for scenario
    Runner->>Hooks: @Before("@ui")
    Hooks->>DM: initDriver()
    DM-->>Hooks: WebDriver bound to current thread
    Runner->>Step: Execute Gherkin steps
    Step->>Pico: getDriver()
    Pico->>DM: getDriver()
    Step->>Page: Perform user actions (explicit waits + By locators)
    Page-->>Step: Text / state values
    Step-->>Runner: Assert results (TestNG Assert)
    Runner->>Hooks: @After("@ui")
    alt Scenario failed
        Hooks->>Shots: captureBytes(driver) & saveScreenshot(driver, name)
        Shots-->>Hooks: PNG attached to Cucumber report & target/screenshots/
    end
    Hooks->>DM: quitDriver() (finally block, clears ThreadLocal)
```

### API Scenario (`@api`)

API scenarios execute entirely without a browser, sharing `ApiClient`, request payload, and `Response` through `TestContext`.

```mermaid
sequenceDiagram
    participant Runner as "ApiTestRunner / TestRunner"
    participant Pico as "PicoContainer (TestContext)"
    participant Hooks as "Hooks (@api)"
    participant Step as "ApiStepDefs"
    participant Client as "ApiClient (REST-assured)"
    participant API as "https://reqres.in"

    Runner->>Pico: Create fresh TestContext for scenario
    Runner->>Hooks: @Before("@api")
    Runner->>Step: Execute Given / When / Then steps
    Step->>Pico: getApiClient() (lazy init)
    Step->>Client: Send HTTP request with UserRequest POJO
    Client->>API: HTTP JSON request
    API-->>Client: HTTP JSON response
    Client-->>Step: REST-assured Response
    Step->>Pico: setLastResponse(response)
    Step->>Step: Deserialize UserResponse (Jackson) & assert
    Runner->>Hooks: @After("@api")
```

## Key Design Decisions

### ThreadLocal `DriverManager`

`DriverManager` stores each browser instance in a `ThreadLocal<WebDriver>` rather than a static singleton:

- **Parallel safety:** Each TestNG/Cucumber worker thread gets its own isolated browser session with no cross-test cookie or navigation bleed.
- **No committed driver binaries:** Selenium `4.25.0` includes **Selenium Manager**, which automatically resolves and caches the matching browser driver binary for Chrome, Firefox, or Edge.
- **Guaranteed cleanup:** `Hooks.afterUiScenario(...)` always invokes `DriverManager.quitDriver()` inside a `finally` block so browser processes do not leak and `ThreadLocal.remove()` prevents memory retention on pooled threads.
- **Lazy/explicit init:** `Hooks.beforeUiScenario` calls `initDriver()` only when a scenario is tagged `@ui`.

### PicoContainer `TestContext` Dependency Injection

Instead of inheritance chains (a legacy `BaseClass`) or static mutable fields, step definitions receive `TestContext` through constructor injection managed by `cucumber-picocontainer`:

- A brand-new `TestContext` instance is created per scenario and garbage-collected when the scenario ends.
- Multiple step-definition classes participating in the same scenario share the exact same `ApiClient`, `lastResponse`, `lastUserRequest`, and `WebDriver` access.
- Step definitions stay decoupled and easy to read and refactor.

### Why `BasePage` Uses Explicit Waits and `By` Locators (Not `PageFactory` / `@CacheLookup`)

Legacy Selenium frameworks often relied on `PageFactory.initElements(...)` and `@FindBy` / `@CacheLookup`. This framework intentionally uses `private static final By` locators paired with explicit `WebDriverWait` helpers in `BasePage` and `WaitUtils`:

1. **Eliminates `StaleElementReferenceException` traps:** `@CacheLookup` stores a DOM element reference that breaks as soon as JavaScript re-renders a node. `By` locators re-query the DOM cleanly on each interaction.
2. **Avoids implicit + explicit wait conflicts:** `implicit.wait.seconds` defaults to `0`, allowing `WebDriverWait` (`explicit.wait.seconds=15`) to behave deterministically instead of compounding timeouts unpredictably.
3. **Clearer failure diagnostics:** Explicit expected conditions (visibility, clickability, presence) fail immediately with the exact locator and condition that timed out.
4. **No reflection proxy overhead:** `By` constants are immutable, thread-safe, zero-allocation, and trivial to compose or parameterize for dynamic elements.
5. **Clean separation:** `BasePage` enforces consistent waiting and logging across every Page Object without duplicating boilerplate.

## Logging & Observability

- All framework and test classes log through **SLF4J 2.0.16** backed by **Logback 1.5.12** (`src/test/resources/logback-test.xml`).
- `com.org.taf` logs at `INFO`; noisy third-party libraries (`org.openqa.selenium`, `io.restassured`, `io.netty`, `org.apache.http`) are tuned to `WARN`.
- Logs stream to both stdout and `target/logs/test-execution.log` (overwritten per run with `<append>false</append>`).
- On UI failure, `Hooks` both attaches the PNG screenshot directly to the Cucumber report and saves it to `target/screenshots/` when `screenshot.on.failure=true`.
