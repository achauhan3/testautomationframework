@ui @regression
Feature: Drag and Drop Interaction
  As a user
  I want to drag an element into a drop zone
  So that I can verify drag-and-drop functionality updates the target state

  Scenario: Drag the first item to the drop zone
    Given the user navigates to the Drag and Drop page
    When the user drags the first draggable item to the drop zone
    Then the drop zone text should be "Dropped!"
