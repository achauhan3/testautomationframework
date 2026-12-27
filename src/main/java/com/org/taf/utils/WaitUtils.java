package com.org.taf.utils;

import com.org.taf.config.ConfigManager;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Objects;

/**
 * Reusable explicit-wait helper methods wrapping {@link WebDriverWait}.
 */
public final class WaitUtils {

    private WaitUtils() {
        // Utility class
    }

    /**
     * Waits until the element located by {@code locator} is visible using the configured explicit wait timeout.
     */
    public static WebElement waitForVisibility(WebDriver driver, By locator) {
        return waitForVisibility(driver, locator, defaultTimeout());
    }

    /**
     * Waits until the element located by {@code locator} is visible within {@code timeout}.
     */
    public static WebElement waitForVisibility(WebDriver driver, By locator, Duration timeout) {
        Objects.requireNonNull(locator, "Locator must not be null");
        return createWait(driver, timeout).until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /**
     * Waits until the element located by {@code locator} is visible and enabled so it can be clicked.
     */
    public static WebElement waitForClickable(WebDriver driver, By locator) {
        Objects.requireNonNull(locator, "Locator must not be null");
        return createWait(driver, defaultTimeout()).until(ExpectedConditions.elementToBeClickable(locator));
    }

    /**
     * Waits until the element located by {@code locator} is present in the DOM (not necessarily visible).
     */
    public static WebElement waitForPresence(WebDriver driver, By locator) {
        Objects.requireNonNull(locator, "Locator must not be null");
        return createWait(driver, defaultTimeout()).until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    /**
     * Waits until a JavaScript alert/confirm/prompt dialog is present and returns it.
     */
    public static Alert waitForAlert(WebDriver driver) {
        return createWait(driver, defaultTimeout()).until(ExpectedConditions.alertIsPresent());
    }

    /**
     * Waits until {@code expectedText} is present in the element located by {@code locator}.
     */
    public static boolean waitForTextPresent(WebDriver driver, By locator, String expectedText) {
        Objects.requireNonNull(locator, "Locator must not be null");
        Objects.requireNonNull(expectedText, "Expected text must not be null");
        return createWait(driver, defaultTimeout())
                .until(ExpectedConditions.textToBePresentInElementLocated(locator, expectedText));
    }

    /**
     * Waits until the current page URL contains {@code fragment}.
     */
    public static boolean waitForUrlContains(WebDriver driver, String fragment) {
        Objects.requireNonNull(fragment, "URL fragment must not be null");
        return createWait(driver, defaultTimeout()).until(ExpectedConditions.urlContains(fragment));
    }

    private static Duration defaultTimeout() {
        return Duration.ofSeconds(ConfigManager.getExplicitWaitSeconds());
    }

    private static WebDriverWait createWait(WebDriver driver, Duration timeout) {
        Objects.requireNonNull(driver, "WebDriver must not be null");
        Objects.requireNonNull(timeout, "Timeout must not be null");
        return new WebDriverWait(driver, timeout);
    }
}
