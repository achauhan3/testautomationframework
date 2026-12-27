package com.org.taf.driver;

import com.org.taf.config.ConfigManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.Locale;

/**
 * Thread-safe WebDriver lifecycle manager backed by a {@link ThreadLocal}.
 * Supports Chrome, Firefox, and Edge with Selenium Manager handling driver binaries automatically.
 */
public final class DriverManager {

    private static final Logger LOG = LoggerFactory.getLogger(DriverManager.class);
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverManager() {
        // Utility class
    }

    /**
     * Initializes a {@link WebDriver} instance for the current thread using
     * {@code browser} and {@code headless} settings from {@link ConfigManager}.
     */
    public static void initDriver() {
        initDriver(ConfigManager.getBrowser(), ConfigManager.isHeadless());
    }

    /**
     * Initializes a {@link WebDriver} instance for the current thread with explicit browser settings.
     *
     * @param browser  browser name ({@code chrome}, {@code firefox}, or {@code edge})
     * @param headless {@code true} to run in headless mode
     * @throws IllegalArgumentException if the browser name is blank or unsupported
     */
    public static void initDriver(String browser, boolean headless) {
        if (browser == null || browser.isBlank()) {
            throw new IllegalArgumentException("Browser name must not be null or blank");
        }
        if (DRIVER.get() != null) {
            LOG.warn("WebDriver already initialized on current thread; quitting existing instance first");
            quitDriver();
        }

        String normalizedBrowser = browser.trim().toLowerCase(Locale.ROOT);
        WebDriver driver = switch (normalizedBrowser) {
            case "chrome" -> createChromeDriver(headless);
            case "firefox" -> createFirefoxDriver(headless);
            case "edge" -> createEdgeDriver(headless);
            default -> throw new IllegalArgumentException(
                    "Unsupported browser: '" + browser + "'. Supported values: chrome, firefox, edge");
        };

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(ConfigManager.getImplicitWaitSeconds()));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(ConfigManager.getPageLoadTimeoutSeconds()));
        if (!headless) {
            driver.manage().window().maximize();
        }

        DRIVER.set(driver);
        LOG.info("Initialized {} WebDriver (headless={}) on thread '{}'",
                normalizedBrowser, headless, Thread.currentThread().getName());
    }

    /**
     * Returns the {@link WebDriver} bound to the current thread.
     *
     * @return active {@link WebDriver} instance
     * @throws IllegalStateException if no driver has been initialized on the current thread
     */
    public static WebDriver getDriver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException(
                    "WebDriver has not been initialized for the current thread. Call DriverManager.initDriver() first.");
        }
        return driver;
    }

    /**
     * Returns {@code true} if a {@link WebDriver} instance is currently bound to this thread.
     */
    public static boolean hasDriver() {
        return DRIVER.get() != null;
    }

    /**
     * Safely quits the current thread's {@link WebDriver} and clears the {@link ThreadLocal} reference.
     */
    public static void quitDriver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            return;
        }
        try {
            driver.quit();
            LOG.info("Quit WebDriver on thread '{}'", Thread.currentThread().getName());
        } catch (Exception ex) {
            LOG.warn("Error while quitting WebDriver on thread '{}': {}",
                    Thread.currentThread().getName(), ex.getMessage());
        } finally {
            DRIVER.remove();
        }
    }

    private static WebDriver createChromeDriver(boolean headless) {
        ChromeOptions options = new ChromeOptions();
        if (headless) {
            options.addArguments(
                    "--headless=new",
                    "--no-sandbox",
                    "--disable-dev-shm-usage",
                    "--window-size=1920,1080"
            );
        }
        return new ChromeDriver(options);
    }

    private static WebDriver createFirefoxDriver(boolean headless) {
        FirefoxOptions options = new FirefoxOptions();
        if (headless) {
            options.addArguments("-headless", "--width=1920", "--height=1080");
        }
        return new FirefoxDriver(options);
    }

    private static WebDriver createEdgeDriver(boolean headless) {
        EdgeOptions options = new EdgeOptions();
        if (headless) {
            options.addArguments("--headless=new", "--window-size=1920,1080");
        }
        return new EdgeDriver(options);
    }
}
