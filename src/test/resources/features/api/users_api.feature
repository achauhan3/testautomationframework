@api
Feature: Users REST API
  As an API consumer
  I want to retrieve and create users via the ReqRes API
  So that I can verify core REST endpoints behave as expected

  @smoke
  Scenario: Retrieve the list of users
    Given the API client is initialized
    When a GET request is sent to "/api/users"
    Then the response status code should be 200
    And the response content type should contain "application/json"
    And the response should contain a non-empty users list in "data"

  @regression
  Scenario: Create a new user
    Given the API client is initialized
    When a POST request is sent to "/api/users" with name "morpheus" and job "leader"
    Then the response status code should be 201
    And the response content type should contain "application/json"
    And the created user response should match the request and include id and createdAt
