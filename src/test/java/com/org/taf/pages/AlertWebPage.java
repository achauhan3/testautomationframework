package com.org.taf.pages;

import com.org.taf.base.BasePage;
import com.org.taf.config.ConfigManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page object for the JavaScript Alerts test page on testpages.eviltester.com.
 */
public class AlertWebPage extends BasePage {

    private static final String PAGE_PATH = "/styled/alerts/alert-test.html";

    private static final By SIMPLE_ALERT_BUTTON = By.id("alertexamples");
    private static final By CONFIRM_ALERT_BUTTON = By.id("confirmexample");
    private static final By PROMPT_ALERT_BUTTON = By.id("promptexample");
    private static final By ALERT_EXPLANATION = By.id("alertexplanation");
    private static final By CONFIRM_RETURN = By.id("confirmreturn");
    private static final By PROMPT_RETURN = By.id("promptreturn");

    /**
     * Creates a new {@link AlertWebPage} instance.
     *
     * @param driver active WebDriver
     */
    public AlertWebPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Navigates directly to the JavaScript Alerts test page.
     */
    public void navigateTo() {
        open(ConfigManager.getUiBaseUrl() + PAGE_PATH);
    }

    /**
     * Clicks the button to trigger a simple JavaScript alert dialog.
     */
    public void triggerSimpleAlert() {
        click(SIMPLE_ALERT_BUTTON);
    }

    /**
     * Clicks the button to trigger a JavaScript confirm dialog.
     */
    public void triggerConfirmAlert() {
        click(CONFIRM_ALERT_BUTTON);
    }

    /**
     * Clicks the button to trigger a JavaScript prompt dialog.
     */
    public void triggerPromptAlert() {
        click(PROMPT_ALERT_BUTTON);
    }

    /**
     * Returns the visible text of the currently active alert dialog.
     *
     * @return alert dialog message
     */
    public String getAlertMessage() {
        return getAlertText();
    }

    /**
     * Accepts the currently active alert dialog.
     */
    public void acceptAlertDialog() {
        acceptAlert();
    }

    /**
     * Dismisses the currently active alert dialog.
     */
    public void dismissAlertDialog() {
        dismissAlert();
    }

    /**
     * Sends text to the currently active prompt dialog and accepts it.
     *
     * @param text input text to submit to the prompt
     */
    public void enterPromptTextAndAccept(String text) {
        sendKeysToAlert(text);
        acceptAlert();
    }

    /**
     * Returns the explanation message displayed after handling the simple alert dialog.
     *
     * @return explanation text
     */
    public String getAlertExplanation() {
        return getText(ALERT_EXPLANATION);
    }

    /**
     * Returns the return value displayed after handling the confirm dialog.
     *
     * @return {@code "true"} if accepted, {@code "false"} if dismissed
     */
    public String getConfirmResult() {
        return getText(CONFIRM_RETURN);
    }

    /**
     * Returns the value displayed after handling the prompt dialog.
     *
     * @return entered prompt text or empty text if dismissed
     */
    public String getPromptResult() {
        return getText(PROMPT_RETURN);
    }
}
