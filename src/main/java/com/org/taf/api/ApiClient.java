package com.org.taf.api;

import com.org.taf.config.ConfigManager;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.Objects;

/**
 * Reusable REST API client built on REST-assured with JSON defaults and SLF4J logging.
 */
public class ApiClient {

    private static final Logger LOG = LoggerFactory.getLogger(ApiClient.class);

    private final String baseUri;
    private final RequestSpecification baseSpec;

    /**
     * Creates an {@link ApiClient} targeting the base URL from {@link ConfigManager#getApiBaseUrl()}.
     */
    public ApiClient() {
        this(ConfigManager.getApiBaseUrl());
    }

    /**
     * Creates an {@link ApiClient} targeting the given {@code baseUri}.
     *
     * @param baseUri base URI for API requests
     * @throws IllegalArgumentException if {@code baseUri} is null or blank
     */
    public ApiClient(String baseUri) {
        if (baseUri == null || baseUri.isBlank()) {
            throw new IllegalArgumentException("Base URI must not be null or blank");
        }
        this.baseUri = stripTrailingSlash(baseUri.trim());
        this.baseSpec = new RequestSpecBuilder()
                .setBaseUri(this.baseUri)
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .build();
    }

    /**
     * Returns the configured base URI for this client.
     */
    public String getBaseUri() {
        return baseUri;
    }

    /**
     * Sends an HTTP GET request to {@code path}.
     */
    public Response get(String path) {
        Objects.requireNonNull(path, "Path must not be null");
        LOG.info("API GET {}{}", baseUri, path);
        Response response = request()
                .when()
                .get(path)
                .then()
                .log().ifValidationFails()
                .extract()
                .response();
        LOG.info("API response: GET {} -> {}", path, response.getStatusCode());
        return response;
    }

    /**
     * Sends an HTTP GET request to {@code path} with the provided query parameters.
     */
    public Response get(String path, Map<String, ?> queryParams) {
        Objects.requireNonNull(path, "Path must not be null");
        LOG.info("API GET {}{} params={}", baseUri, path, queryParams);
        RequestSpecification spec = request();
        if (queryParams != null && !queryParams.isEmpty()) {
            spec.queryParams(queryParams);
        }
        Response response = spec
                .when()
                .get(path)
                .then()
                .log().ifValidationFails()
                .extract()
                .response();
        LOG.info("API response: GET {} -> {}", path, response.getStatusCode());
        return response;
    }

    /**
     * Sends an HTTP POST request to {@code path} with the given JSON-serializable body.
     */
    public Response post(String path, Object body) {
        Objects.requireNonNull(path, "Path must not be null");
        LOG.info("API POST {}{}", baseUri, path);
        RequestSpecification spec = request();
        if (body != null) {
            spec.body(body);
        }
        Response response = spec
                .when()
                .post(path)
                .then()
                .log().ifValidationFails()
                .extract()
                .response();
        LOG.info("API response: POST {} -> {}", path, response.getStatusCode());
        return response;
    }

    /**
     * Sends an HTTP PUT request to {@code path} with the given JSON-serializable body.
     */
    public Response put(String path, Object body) {
        Objects.requireNonNull(path, "Path must not be null");
        LOG.info("API PUT {}{}", baseUri, path);
        RequestSpecification spec = request();
        if (body != null) {
            spec.body(body);
        }
        Response response = spec
                .when()
                .put(path)
                .then()
                .log().ifValidationFails()
                .extract()
                .response();
        LOG.info("API response: PUT {} -> {}", path, response.getStatusCode());
        return response;
    }

    /**
     * Sends an HTTP DELETE request to {@code path}.
     */
    public Response delete(String path) {
        Objects.requireNonNull(path, "Path must not be null");
        LOG.info("API DELETE {}{}", baseUri, path);
        Response response = request()
                .when()
                .delete(path)
                .then()
                .log().ifValidationFails()
                .extract()
                .response();
        LOG.info("API response: DELETE {} -> {}", path, response.getStatusCode());
        return response;
    }

    /**
     * Creates a fresh {@link RequestSpecification} initialized from the reusable base specification.
     */
    protected RequestSpecification request() {
        return RestAssured.given().spec(baseSpec);
    }

    private static String stripTrailingSlash(String value) {
        int end = value.length();
        while (end > 0 && value.charAt(end - 1) == '/') {
            end--;
        }
        return value.substring(0, end);
    }
}
