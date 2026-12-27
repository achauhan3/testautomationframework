package com.org.taf.base;

import com.org.taf.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;

import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

/**
 * Abstract base class for Page Objects using explicit waits and {@link By} locators.
 */
public abstract class BasePage {

    protected final WebDriver driver;

    /**
     * Constructs a page object backed by the given {@link WebDriver}.
     *
     * @param driver active WebDriver instance
     */
    protected BasePage(WebDriver driver) {
        this.driver = Objects.requireNonNull(driver, "WebDriver must not be null");
    }

    /**
     * Navigates the browser to the specified URL.
     */
    public void open(String url) {
        Objects.requireNonNull(url, "URL must not be null");
        driver.get(url);
    }

    /**
     * Returns the title of the current page.
     */
    public String getTitle() {
        return driver.getTitle();
    }

    /**
     * Returns the URL of the current page.
     */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    /**
     * Navigates back one entry in the browser history.
     */
    public void navigateBack() {
        driver.navigate().back();
    }

    /**
     * Waits for an element to be clickable and clicks it.
     */
    public void click(By locator) {
        WaitUtils.waitForClickable(driver, locator).click();
    }

    /**
     * Waits for an element to be visible, clears its existing value, and types {@code text}.
     */
    public void type(By locator, String text) {
        Objects.requireNonNull(text, "Text to type must not be null");
        WebElement element = WaitUtils.waitForVisibility(driver, locator);
        element.clear();
        element.sendKeys(text);
    }

    /**
     * Uploads a local file via a file input element located by {@code locator}.
     * Uses DOM presence rather than visibility so hidden file inputs are supported.
     */
    public void uploadFile(By locator, Path filePath) {
        Objects.requireNonNull(filePath, "File path must not be null");
        WebElement fileInput = WaitUtils.waitForPresence(driver, locator);
        fileInput.sendKeys(filePath.toAbsolutePath().normalize().toString());
    }

    /**
     * Waits for an element to be visible and returns its visible text.
     */
    public String getText(By locator) {
        return WaitUtils.waitForVisibility(driver, locator).getText();
    }

    /**
     * Checks whether the element located by {@code locator} is currently present and visible
     * without blocking on the full explicit wait timeout.
     */
    public boolean isDisplayed(By locator) {
        Objects.requireNonNull(locator, "Locator must not be null");
        try {
            List<WebElement> elements = driver.findElements(locator);
            return !elements.isEmpty() && elements.get(0).isDisplayed();
        } catch (StaleElementReferenceException ex) {
            return false;
        }
    }

    /**
     * Waits for and returns the visible element located by {@code locator}.
     */
    public WebElement find(By locator) {
        return WaitUtils.waitForVisibility(driver, locator);
    }

    /**
     * Performs a drag-and-drop action from {@code source} onto {@code target}.
     */
    public void dragAndDrop(By source, By target) {
        WebElement sourceElement = WaitUtils.waitForVisibility(driver, source);
        WebElement targetElement = WaitUtils.waitForVisibility(driver, target);
        new Actions(driver).dragAndDrop(sourceElement, targetElement).perform();
    }

    /**
     * Waits for a browser alert dialog and accepts it.
     */
    public void acceptAlert() {
        WaitUtils.waitForAlert(driver).accept();
    }

    /**
     * Waits for a browser alert dialog and dismisses it.
     */
    public void dismissAlert() {
        WaitUtils.waitForAlert(driver).dismiss();
    }

    /**
     * Waits for a browser alert dialog and returns its message text.
     */
    public String getAlertText() {
        return WaitUtils.waitForAlert(driver).getText();
    }

    /**
     * Waits for a browser prompt dialog and sends {@code text} to it.
     */
    public void sendKeysToAlert(String text) {
        Objects.requireNonNull(text, "Alert input text must not be null");
        WaitUtils.waitForAlert(driver).sendKeys(text);
    }
}
