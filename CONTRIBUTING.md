# Contributing

Thank you for contributing to **TestAutomationFramework**. This guide outlines the conventions, workflow, and local checks expected for every pull request.

## Prerequisites

- JDK **17 LTS**
- Maven **3.9+**
- Chrome, Firefox, or Edge installed locally if running UI tests

## Coding Conventions

- **Formatting:** Follow `.editorconfig` (UTF-8, LF line endings, 4-space indentation for Java/XML/properties, 2-space indentation for YAML/JSON/Markdown).
- **Package layout:**
  - Reusable framework infrastructure goes under `src/main/java/com/org/taf/`.
  - Tests, runners, page objects, API models, hooks, step definitions, and unit tests go under `src/test/java/com/org/taf/`.
  - Features, properties, logging configs, and test fixtures go under `src/test/resources/`.
- **UI & Page Objects:**
  - Extend `BasePage` and define locators as `private static final By` fields.
  - Use explicit waits from `BasePage` / `WaitUtils` rather than `Thread.sleep(...)`.
  - Do **not** use `PageFactory` or `@CacheLookup`.
- **State management:**
  - Share per-scenario state (such as `Response`, page objects, or test data) through PicoContainer constructor injection of `TestContext`.
  - Do **not** introduce static mutable state between scenarios.
- **API layer:**
  - Keep HTTP calls inside `ApiClient` (or dedicated API helper/service classes) and model request/response payloads as Jackson POJOs under `src/test/java/com/org/taf/api/models/`.
- **Logging:**
  - Use SLF4J (`LoggerFactory.getLogger(...)`) instead of `System.out.println` or `printStackTrace()`.
- **Repository hygiene:**
  - Never commit browser driver binaries (`chromedriver`, `geckodriver`, `msedgedriver`, `*.exe`). Selenium Manager resolves drivers automatically.
  - Never commit secrets, `.env` files, `*.local.properties`, `target/`, or screenshots.

## Branch & Pull Request Workflow

1. Create a descriptive branch from `master`:
   - `feat/<short-description>` for new tests or framework features
   - `fix/<short-description>` for bug fixes or flaky test stabilization
   - `docs/<short-description>` for documentation updates
   - `refactor/<short-description>` for structural improvements
2. Keep changes focused and minimal—avoid unrelated edits in the same PR.
3. Use clear, imperative commit messages (e.g., `Add checkbox page object and Cucumber scenario`).
4. Run the relevant local checks below before opening a PR.
5. Open a pull request against `master` and complete the checklist in `.github/pull_request_template.md`.

## Checklist for Adding a New UI Test

1. Add a `.feature` file under `src/test/resources/features/ui/` with appropriate tags (e.g., `@ui`, `@smoke`, `@regression`).
2. Create a Page Object under `src/test/java/com/org/taf/pages/` extending `BasePage`.
3. Create a step definition class under `src/test/java/com/org/taf/stepdefs/` injecting `TestContext` via its constructor.
4. Keep assertions readable and business-focused inside step definitions, not inside Page Objects.
5. Verify with `mvn test -Pui -Dheadless=true -Dcucumber.filter.tags="@your-tag"`.

## Checklist for Adding a New API Test

1. Add request/response POJO models under `src/test/java/com/org/taf/api/models/` (with Jackson annotations where needed).
2. Add or reuse methods on `src/main/java/com/org/taf/api/ApiClient.java`.
3. Add a `.feature` file under `src/test/resources/features/api/` tagged with `@api` (and `@smoke` if fast and critical).
4. Add or update step definitions under `src/test/java/com/org/taf/stepdefs/` using `TestContext`.
5. Add offline unit tests under `src/test/java/com/org/taf/unit/` for any new serialization or utility logic.
6. Verify with `mvn test -Punit` and `mvn test -Papi`.

## Running Checks Locally

```bash
# Fast offline verification (required for every PR)
mvn -B clean test -Punit

# API suite (calls https://reqres.in)
mvn -B test -Papi

# UI suite in headless Chrome (calls https://testpages.eviltester.com)
mvn -B test -Pui -Dbrowser=chrome -Dheadless=true

# Filter scenarios by Cucumber tag
mvn test -Dcucumber.filter.tags="@smoke"
```

See [docs/writing-tests.md](docs/writing-tests.md) for complete copy-paste-ready walkthroughs.
