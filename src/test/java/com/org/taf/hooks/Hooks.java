package com.org.taf.hooks;

import com.org.taf.config.ConfigManager;
import com.org.taf.driver.DriverManager;
import com.org.taf.utils.ScreenshotUtils;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Cucumber lifecycle hooks for UI and API scenarios.
 * Ensures WebDriver is initialized only for {@code @ui} scenarios and cleanly torn down afterwards.
 */
public class Hooks {

    private static final Logger log = LoggerFactory.getLogger(Hooks.class);

    /**
     * Initializes the WebDriver before each {@code @ui} scenario.
     *
     * @param scenario current Cucumber scenario
     */
    @Before("@ui")
    public void beforeUiScenario(Scenario scenario) {
        log.info("Starting UI scenario: {}", scenario.getName());
        DriverManager.initDriver();
    }

    /**
     * Captures a screenshot on failure and quits the WebDriver after each {@code @ui} scenario.
     *
     * @param scenario current Cucumber scenario
     */
    @After("@ui")
    public void afterUiScenario(Scenario scenario) {
        try {
            if (DriverManager.hasDriver()) {
                if (scenario.isFailed()) {
                    log.warn("UI scenario failed: {}. Capturing screenshot.", scenario.getName());
                    byte[] screenshot = ScreenshotUtils.captureBytes(DriverManager.getDriver());
                    if (screenshot != null && screenshot.length > 0) {
                        scenario.attach(screenshot, "image/png", "failure-screenshot");
                    }
                    if (ConfigManager.isScreenshotOnFailure()) {
                        ScreenshotUtils.saveScreenshot(DriverManager.getDriver(), scenario.getName());
                    }
                } else {
                    log.info("UI scenario passed: {}", scenario.getName());
                }
            } else {
                log.warn("No active WebDriver found at teardown for UI scenario: {}", scenario.getName());
            }
        } catch (Exception e) {
            log.error("Error during UI scenario teardown for '{}': {}", scenario.getName(), e.getMessage(), e);
        } finally {
            DriverManager.quitDriver();
        }
    }

    /**
     * Logs the start of each {@code @api} scenario without initializing a browser.
     *
     * @param scenario current Cucumber scenario
     */
    @Before("@api")
    public void beforeApiScenario(Scenario scenario) {
        log.info("Starting API scenario: {}", scenario.getName());
    }

    /**
     * Logs the completion status of each {@code @api} scenario.
     *
     * @param scenario current Cucumber scenario
     */
    @After("@api")
    public void afterApiScenario(Scenario scenario) {
        log.info("Finished API scenario: {} - Status: {}", scenario.getName(), scenario.getStatus());
    }
}
