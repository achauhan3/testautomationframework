@ui @regression
Feature: File Upload Functionality
  As a user
  I want to upload a general text file
  So that I can verify the application accepts and confirms file uploads

  Scenario: Upload a sample text file as a general file
    Given the user navigates to the File Upload page
    When the user uploads the test file "sample.txt" as a general file
    Then the upload confirmation should show the file upload result for "sample.txt"
