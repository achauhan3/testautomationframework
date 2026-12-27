package com.org.taf.stepdefs;

import com.org.taf.context.TestContext;
import com.org.taf.pages.AlertWebPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;

/**
 * Step definitions for JavaScript Alert, Confirm, and Prompt dialog scenarios.
 */
public class AlertStepDefs {

    private static final Logger log = LoggerFactory.getLogger(AlertStepDefs.class);

    private final TestContext context;
    private AlertWebPage alertWebPage;
    private String lastAlertMessage;

    public AlertStepDefs(TestContext context) {
        this.context = context;
    }

    private AlertWebPage page() {
        if (alertWebPage == null) {
            alertWebPage = new AlertWebPage(context.getDriver());
        }
        return alertWebPage;
    }

    @Given("the user navigates to the Alerts page")
    public void userNavigatesToAlertsPage() {
        log.info("Navigating to Alerts page");
        page().navigateTo();
    }

    @When("the user triggers the simple alert")
    public void userTriggersSimpleAlert() {
        log.info("Triggering simple alert");
        page().triggerSimpleAlert();
        lastAlertMessage = page().getAlertMessage();
        log.info("Simple alert message: {}", lastAlertMessage);
    }

    @When("the user triggers the confirm alert")
    public void userTriggersConfirmAlert() {
        log.info("Triggering confirm alert");
        page().triggerConfirmAlert();
        lastAlertMessage = page().getAlertMessage();
        log.info("Confirm alert message: {}", lastAlertMessage);
    }

    @When("the user triggers the prompt alert")
    public void userTriggersPromptAlert() {
        log.info("Triggering prompt alert");
        page().triggerPromptAlert();
        lastAlertMessage = page().getAlertMessage();
        log.info("Prompt alert message: {}", lastAlertMessage);
    }

    @When("the user accepts the alert dialog")
    public void userAcceptsAlertDialog() {
        log.info("Accepting alert dialog");
        page().acceptAlertDialog();
    }

    @When("the user dismisses the alert dialog")
    public void userDismissesAlertDialog() {
        log.info("Dismissing alert dialog");
        page().dismissAlertDialog();
    }

    @When("the user enters {string} into the prompt and accepts")
    public void userEntersTextIntoPromptAndAccepts(String inputText) {
        log.info("Entering prompt text '{}' and accepting", inputText);
        page().enterPromptTextAndAccept(inputText);
    }

    @Then("the alert dialog message should not be empty")
    public void alertDialogMessageShouldNotBeEmpty() {
        Assert.assertNotNull(lastAlertMessage, "Alert dialog message should not be null");
        Assert.assertFalse(lastAlertMessage.isBlank(), "Alert dialog message should not be blank");
    }

    @Then("the alert explanation should be {string}")
    public void alertExplanationShouldBe(String expectedExplanation) {
        String actualExplanation = page().getAlertExplanation();
        log.info("Verifying alert explanation: expected='{}', actual='{}'", expectedExplanation, actualExplanation);
        Assert.assertEquals(actualExplanation, expectedExplanation, "Alert explanation mismatch");
    }

    @Then("the confirm result should be {string}")
    public void confirmResultShouldBe(String expectedResult) {
        String actualResult = page().getConfirmResult();
        log.info("Verifying confirm result: expected='{}', actual='{}'", expectedResult, actualResult);
        Assert.assertEquals(actualResult, expectedResult, "Confirm dialog result mismatch");
    }

    @Then("the prompt result should be {string}")
    public void promptResultShouldBe(String expectedResult) {
        String actualResult = page().getPromptResult();
        log.info("Verifying prompt result: expected='{}', actual='{}'", expectedResult, actualResult);
        Assert.assertEquals(actualResult, expectedResult, "Prompt dialog result mismatch");
    }
}
