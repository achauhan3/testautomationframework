package com.org.taf.stepdefs;

import com.org.taf.api.models.UserRequest;
import com.org.taf.api.models.UserResponse;
import com.org.taf.context.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;

import java.util.List;
import java.util.Map;

/**
 * Step definitions for ReqRes Users REST API scenarios.
 */
public class ApiStepDefs {

    private static final Logger log = LoggerFactory.getLogger(ApiStepDefs.class);

    private final TestContext context;

    public ApiStepDefs(TestContext context) {
        this.context = context;
    }

    @Given("the API client is initialized")
    public void apiClientIsInitialized() {
        Assert.assertNotNull(context.getApiClient(), "API client should be initialized");
        log.info("API client ready for scenario");
    }

    @When("a GET request is sent to {string}")
    public void getRequestIsSentTo(String endpoint) {
        log.info("Sending GET request to {}", endpoint);
        Response response = context.getApiClient().get(endpoint);
        context.setLastResponse(response);
        log.info("Received HTTP {} for GET {}", response.getStatusCode(), endpoint);
    }

    @When("a POST request is sent to {string} with name {string} and job {string}")
    public void postRequestIsSentWithNameAndJob(String endpoint, String name, String job) {
        UserRequest request = new UserRequest(name, job);
        context.setLastUserRequest(request);
        log.info("Sending POST request to {} with payload {}", endpoint, request);
        Response response = context.getApiClient().post(endpoint, request);
        context.setLastResponse(response);
        log.info("Received HTTP {} for POST {}", response.getStatusCode(), endpoint);
    }

    @Then("the response status code should be {int}")
    public void responseStatusCodeShouldBe(int expectedStatusCode) {
        Response response = context.getLastResponse();
        Assert.assertNotNull(response, "Response should not be null");
        log.info("Verifying status code: expected={}, actual={}", expectedStatusCode, response.getStatusCode());
        Assert.assertEquals(response.getStatusCode(), expectedStatusCode, "Unexpected HTTP status code");
    }

    @Then("the response content type should contain {string}")
    public void responseContentTypeShouldContain(String expectedContentType) {
        Response response = context.getLastResponse();
        String actualContentType = response.getContentType();
        Assert.assertNotNull(actualContentType, "Content-Type header should not be null");
        Assert.assertTrue(
                actualContentType.toLowerCase().contains(expectedContentType.toLowerCase()),
                "Expected Content-Type to contain '" + expectedContentType + "' but was '" + actualContentType + "'"
        );
    }

    @Then("the response should contain a non-empty users list in {string}")
    public void responseShouldContainNonEmptyList(String jsonPath) {
        Response response = context.getLastResponse();
        List<Map<String, Object>> users = response.jsonPath().getList(jsonPath);
        Assert.assertNotNull(users, "Expected JSON array at path '" + jsonPath + "'");
        Assert.assertFalse(users.isEmpty(), "Expected non-empty JSON array at path '" + jsonPath + "'");
        log.info("Verified {} user entries in '{}'", users.size(), jsonPath);
    }

    @Then("the created user response should match the request and include id and createdAt")
    public void createdUserResponseShouldMatchRequest() {
        Response response = context.getLastResponse();
        UserRequest expectedRequest = context.getLastUserRequest();
        UserResponse actualUser = response.as(UserResponse.class);

        log.info("Deserialized UserResponse: {}", actualUser);
        Assert.assertNotNull(expectedRequest, "Stored UserRequest should not be null");
        Assert.assertEquals(actualUser.getName(), expectedRequest.getName(), "Created user name mismatch");
        Assert.assertEquals(actualUser.getJob(), expectedRequest.getJob(), "Created user job mismatch");
        Assert.assertNotNull(actualUser.getId(), "Created user id should not be null");
        Assert.assertFalse(actualUser.getId().isBlank(), "Created user id should not be blank");
        Assert.assertNotNull(actualUser.getCreatedAt(), "Created user createdAt should not be null");
        Assert.assertFalse(actualUser.getCreatedAt().isBlank(), "Created user createdAt should not be blank");
    }
}
