package com.org.taf.stepdefs;

import com.org.taf.context.TestContext;
import com.org.taf.pages.BasicWebPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;

/**
 * Step definitions for the Basic Web Page UI feature.
 */
public class BasicWebPageStepDefs {

    private static final Logger log = LoggerFactory.getLogger(BasicWebPageStepDefs.class);

    private final TestContext context;
    private BasicWebPage basicWebPage;

    public BasicWebPageStepDefs(TestContext context) {
        this.context = context;
    }

    private BasicWebPage page() {
        if (basicWebPage == null) {
            basicWebPage = new BasicWebPage(context.getDriver());
        }
        return basicWebPage;
    }

    @Given("the user navigates to the Basic Web Page")
    public void userNavigatesToBasicWebPage() {
        log.info("Navigating to Basic Web Page");
        page().navigateTo();
    }

    @Then("the page heading should be {string}")
    public void pageHeadingShouldBe(String expectedHeading) {
        String actualHeading = page().getHeadingText();
        log.info("Verifying heading: expected='{}', actual='{}'", expectedHeading, actualHeading);
        Assert.assertEquals(actualHeading, expectedHeading, "Basic Web Page heading mismatch");
    }

    @Then("the first paragraph should be {string}")
    public void firstParagraphShouldBe(String expectedText) {
        String actualText = page().getFirstParagraphText();
        log.info("Verifying first paragraph: expected='{}', actual='{}'", expectedText, actualText);
        Assert.assertEquals(actualText, expectedText, "First paragraph text mismatch");
    }

    @Then("the second paragraph should be {string}")
    public void secondParagraphShouldBe(String expectedText) {
        String actualText = page().getSecondParagraphText();
        log.info("Verifying second paragraph: expected='{}', actual='{}'", expectedText, actualText);
        Assert.assertEquals(actualText, expectedText, "Second paragraph text mismatch");
    }
}
