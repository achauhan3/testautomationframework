@ui @regression
Feature: JavaScript Alerts Handling
  As a user
  I want to interact with simple, confirm, and prompt dialogs
  So that I can verify browser alert handling works correctly

  Background:
    Given the user navigates to the Alerts page

  Scenario: Trigger and accept a simple alert
    When the user triggers the simple alert
    Then the alert dialog message should not be empty
    When the user accepts the alert dialog
    Then the alert explanation should be "You triggered and handled the alert dialog"

  Scenario: Trigger and dismiss a confirm dialog
    When the user triggers the confirm alert
    Then the alert dialog message should not be empty
    When the user dismisses the alert dialog
    Then the confirm result should be "false"

  Scenario: Trigger a prompt dialog, enter text, and accept
    When the user triggers the prompt alert
    Then the alert dialog message should not be empty
    When the user enters "TestAutomation" into the prompt and accepts
    Then the prompt result should be "TestAutomation"
