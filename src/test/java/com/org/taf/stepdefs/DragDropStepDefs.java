package com.org.taf.stepdefs;

import com.org.taf.context.TestContext;
import com.org.taf.pages.DragDropPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;

/**
 * Step definitions for the Drag and Drop UI feature.
 */
public class DragDropStepDefs {

    private static final Logger log = LoggerFactory.getLogger(DragDropStepDefs.class);

    private final TestContext context;
    private DragDropPage dragDropPage;

    public DragDropStepDefs(TestContext context) {
        this.context = context;
    }

    private DragDropPage page() {
        if (dragDropPage == null) {
            dragDropPage = new DragDropPage(context.getDriver());
        }
        return dragDropPage;
    }

    @Given("the user navigates to the Drag and Drop page")
    public void userNavigatesToDragAndDropPage() {
        log.info("Navigating to Drag and Drop page");
        page().navigateTo();
    }

    @When("the user drags the first draggable item to the drop zone")
    public void userDragsFirstItemToDropZone() {
        log.info("Dragging first item into drop zone");
        page().dragFirstItemToDropZone();
    }

    @Then("the drop zone text should be {string}")
    public void dropZoneTextShouldBe(String expectedText) {
        String actualText = page().getDropZoneText();
        log.info("Verifying drop zone text: expected='{}', actual='{}'", expectedText, actualText);
        Assert.assertEquals(actualText, expectedText, "Drop zone text mismatch after drag and drop");
    }
}
