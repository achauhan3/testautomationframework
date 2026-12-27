@ui @smoke
Feature: Basic Web Page Verification
  As a user
  I want to open the Basic Web Page
  So that I can verify its heading and paragraph content

  Scenario: Verify Basic Web Page heading and paragraphs
    Given the user navigates to the Basic Web Page
    Then the page heading should be "Basic Web Page"
    And the first paragraph should be "A paragraph of text"
    And the second paragraph should be "Another paragraph of text"
