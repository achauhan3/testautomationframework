# Writing Tests

This guide provides copy-paste-ready walkthroughs for adding:

1. A new **UI test** (feature + Page Object + step definitions with DI)
2. A new **API test** (Jackson POJOs + `ApiClient` call + feature + step definitions)
3. An offline **unit test** (TestNG)

---

## 1. Adding a New UI Test

Every UI scenario must be tagged with `@ui` so `Hooks` initializes and tears down the `ThreadLocal<WebDriver>` automatically.

### Step 1 — Create the Feature File

Add `src/test/resources/features/ui/checkboxes.feature`:

```gherkin
@ui @regression
Feature: Checkboxes Interaction
  As a user
  I want to toggle checkboxes on the HTML Form page
  So that I can verify selection state

  @smoke
  Scenario: User selects a checkbox
    Given the user opens the HTML Form example page
    When the user selects checkbox 1
    Then checkbox 1 should be selected
```

### Step 2 — Create the Page Object

Extend `BasePage` and declare locators as `private static final By` constants. Use `BasePage` helper methods backed by explicit waits—do not use `PageFactory`, `@CacheLookup`, or `Thread.sleep`.

Add `src/test/java/com/org/taf/pages/HtmlFormPage.java`:

```java
package com.org.taf.pages;

import com.org.taf.base.BasePage;
import com.org.taf.config.ConfigManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page object for the HTML Form example on testpages.eviltester.com.
 */
public class HtmlFormPage extends BasePage {

    private static final String PAGE_PATH = "/styled/basic-html-form-test.html";

    private static final By CHECKBOX_1 = By.cssSelector("input[type='checkbox'][value='cb1']");

    public HtmlFormPage(WebDriver driver) {
        super(driver);
    }

    public void navigateTo() {
        open(ConfigManager.getUiBaseUrl() + PAGE_PATH);
    }

    public void selectCheckbox1() {
        if (!find(CHECKBOX_1).isSelected()) {
            click(CHECKBOX_1);
        }
    }

    public boolean isCheckbox1Selected() {
        return find(CHECKBOX_1).isSelected();
    }
}
```

### Step 3 — Create Step Definitions with PicoContainer DI

Inject `TestContext` via the constructor and keep assertions in the step definition class.

Add `src/test/java/com/org/taf/stepdefs/HtmlFormStepDefs.java`:

```java
package com.org.taf.stepdefs;

import com.org.taf.context.TestContext;
import com.org.taf.pages.HtmlFormPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;

/**
 * Step definitions for the HTML Form checkboxes feature.
 */
public class HtmlFormStepDefs {

    private static final Logger log = LoggerFactory.getLogger(HtmlFormStepDefs.class);

    private final TestContext context;
    private HtmlFormPage htmlFormPage;

    public HtmlFormStepDefs(TestContext context) {
        this.context = context;
    }

    private HtmlFormPage page() {
        if (htmlFormPage == null) {
            htmlFormPage = new HtmlFormPage(context.getDriver());
        }
        return htmlFormPage;
    }

    @Given("the user opens the HTML Form example page")
    public void userOpensHtmlFormPage() {
        log.info("Opening HTML Form example page");
        page().navigateTo();
    }

    @When("the user selects checkbox 1")
    public void userSelectsCheckbox1() {
        page().selectCheckbox1();
    }

    @Then("checkbox 1 should be selected")
    public void checkbox1ShouldBeSelected() {
        Assert.assertTrue(page().isCheckbox1Selected(), "Expected checkbox 1 to be selected");
    }
}
```

### Step 4 — Run the New UI Test

```bash
mvn test -Pui -Dbrowser=chrome -Dheadless=true -Dcucumber.filter.tags="@ui and @smoke"
```

> [!TIP]
> On failure, `Hooks` automatically attaches a PNG screenshot to `target/cucumber-reports/` and writes a copy to `target/screenshots/` (when `screenshot.on.failure=true`).

---

## 2. Adding a New API Test

Tag API features with `@api` so `Hooks` skips browser initialization entirely.

### Step 1 — Add Request / Response POJOs

Follow the pattern in `src/test/java/com/org/taf/api/models/UserRequest.java` and `UserResponse.java`: include a no-arg constructor for Jackson and `@JsonIgnoreProperties(ignoreUnknown = true)` on response models so additive API fields do not break deserialization.

Example `src/test/java/com/org/taf/api/models/UserUpdateRequest.java`:

```java
package com.org.taf.api.models;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({"name", "job"})
public class UserUpdateRequest {

    private String name;
    private String job;

    public UserUpdateRequest() {
    }

    public UserUpdateRequest(String name, String job) {
        this.name = name;
        this.job = job;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getJob() {
        return job;
    }

    public void setJob(String job) {
        this.job = job;
    }
}
```

### Step 2 — Call the Endpoint via `ApiClient`

`src/main/java/com/org/taf/api/ApiClient.java` already provides `get(path)`, `get(path, queryParams)`, `post(path, body)`, `put(path, body)`, and `delete(path)` backed by `ConfigManager.getApiBaseUrl()` and JSON defaults. Add a domain helper method on top of `protected request()` only when an endpoint needs custom headers or path logic:

```java
// Already available on ApiClient:
public Response put(String path, Object body) {
    return request()
            .body(body)
            .when()
            .put(path)
            .then()
            .log().ifValidationFails()
            .extract()
            .response();
}
```

### Step 3 — Add the Feature File

Add `src/test/resources/features/api/users_update.feature`:

```gherkin
@api @regression
Feature: Users Update API
  As an API consumer
  I want to update an existing user record
  So that profile changes are persisted

  Scenario: Update a user's job title
    Given an updated user payload with name "morpheus" and job "zion resident"
    When I send a PUT request to "/api/users/2"
    Then the response status code should be 200
    And the response should contain name "morpheus" and job "zion resident"
```

### Step 4 — Add Step Definitions Using `TestContext`

Store the response in `TestContext` so subsequent `Then` steps (potentially in another step-definition class) can inspect the same HTTP response cleanly.

```java
package com.org.taf.stepdefs;

import com.org.taf.api.models.UserRequest;
import com.org.taf.api.models.UserResponse;
import com.org.taf.context.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import org.testng.Assert;

public class UserUpdateStepDefs {

    private final TestContext context;

    public UserUpdateStepDefs(TestContext context) {
        this.context = context;
    }

    @Given("an updated user payload with name {string} and job {string}")
    public void preparePayload(String name, String job) {
        context.setLastUserRequest(new UserRequest(name, job));
    }

    @When("I send a PUT request to {string}")
    public void sendPutRequest(String path) {
        Response response = context.getApiClient().put(path, context.getLastUserRequest());
        context.setLastResponse(response);
    }

    @Then("the response should contain name {string} and job {string}")
    public void verifyUpdatedUser(String expectedName, String expectedJob) {
        UserResponse user = context.getLastResponse().as(UserResponse.class);
        Assert.assertEquals(user.getName(), expectedName, "Updated user name mismatch");
        Assert.assertEquals(user.getJob(), expectedJob, "Updated user job mismatch");
    }
}
```

### Step 5 — Run the New API Test

```bash
mvn test -Papi -Dcucumber.filter.tags="@api"
```

---

## 3. Adding Offline Unit Tests

Place fast, deterministic TestNG unit tests under `src/test/java/com/org/taf/unit/` (alongside `ConfigManagerTest` and `UserModelTest`). Unit tests must not launch a browser or call external networks.

Example `src/test/java/com/org/taf/unit/UserUpdateRequestTest.java`:

```java
package com.org.taf.unit;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.org.taf.api.models.UserRequest;
import org.testng.Assert;
import org.testng.annotations.Test;

public class UserUpdateRequestTest {

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    public void shouldRoundTripUserRequestJson() throws Exception {
        UserRequest input = new UserRequest("morpheus", "zion resident");
        String json = mapper.writeValueAsString(input);
        UserRequest restored = mapper.readValue(json, UserRequest.class);

        Assert.assertEquals(restored, input);
    }
}
```

Run all unit tests (always clean up any temporary `System.setProperty(...)` overrides in `@AfterMethod` if testing `ConfigManager`):

```bash
mvn -B clean test -Punit
```

---

## Quick Checklist

- Every UI feature is tagged `@ui`; every API feature is tagged `@api`.
- Page Objects extend `BasePage`, use `By` locators, and rely on explicit waits.
- Step definitions share state only through `TestContext` constructor injection.
- All logs use SLF4J (`LoggerFactory.getLogger(...)`).
- Assertions live in step definitions or unit tests—not inside Page Objects or `ApiClient`.
