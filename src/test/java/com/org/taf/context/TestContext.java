package com.org.taf.context;

import com.org.taf.api.ApiClient;
import com.org.taf.api.models.UserRequest;
import com.org.taf.driver.DriverManager;
import io.restassured.response.Response;
import org.openqa.selenium.WebDriver;

/**
 * Per-scenario dependency injection container managed by Cucumber PicoContainer.
 * Shares API client, request/response state, and driver access across step definitions.
 */
public class TestContext {

    private ApiClient apiClient;
    private Response lastResponse;
    private UserRequest lastUserRequest;

    /**
     * Returns the lazily initialized {@link ApiClient} for the current scenario.
     *
     * @return scenario API client
     */
    public ApiClient getApiClient() {
        if (apiClient == null) {
            apiClient = new ApiClient();
        }
        return apiClient;
    }

    /**
     * Sets a custom {@link ApiClient} instance (useful for overriding base URI in tests).
     *
     * @param apiClient API client instance
     */
    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Returns the last HTTP response captured in the scenario.
     *
     * @return last REST-assured response
     */
    public Response getLastResponse() {
        return lastResponse;
    }

    /**
     * Stores the last HTTP response captured in the scenario.
     *
     * @param lastResponse REST-assured response
     */
    public void setLastResponse(Response lastResponse) {
        this.lastResponse = lastResponse;
    }

    /**
     * Returns the last {@link UserRequest} payload sent in the scenario.
     *
     * @return last user request payload
     */
    public UserRequest getLastUserRequest() {
        return lastUserRequest;
    }

    /**
     * Stores the last {@link UserRequest} payload sent in the scenario.
     *
     * @param lastUserRequest user request payload
     */
    public void setLastUserRequest(UserRequest lastUserRequest) {
        this.lastUserRequest = lastUserRequest;
    }

    /**
     * Returns the current thread's {@link WebDriver} managed by {@link DriverManager}.
     *
     * @return active WebDriver instance
     */
    public WebDriver getDriver() {
        return DriverManager.getDriver();
    }
}
