package com.org.taf.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Properties;

/**
 * Centralized configuration loader for the test automation framework.
 *
 * <p>Values are resolved in the following order of precedence:
 * <ol>
 *   <li>JVM system properties ({@code -Dkey=value})</li>
 *   <li>Environment variables ({@code KEY_WITH_UNDERSCORES})</li>
 *   <li>Environment-specific properties file ({@code config-&lt;env&gt;.properties}) when {@code env} is set</li>
 *   <li>Default classpath properties file ({@code config.properties})</li>
 * </ol>
 */
public final class ConfigManager {

    private static final Logger LOG = LoggerFactory.getLogger(ConfigManager.class);
    private static final String DEFAULT_CONFIG_FILE = "config.properties";
    private static final String ENV_KEY = "env";

    private static volatile Properties properties = new Properties();

    static {
        reload();
    }

    private ConfigManager() {
        // Utility class
    }

    /**
     * Reloads {@code config.properties} and any optional {@code config-<env>.properties}
     * overlay from the classpath.
     */
    public static synchronized void reload() {
        Properties loaded = new Properties();
        loadResource(DEFAULT_CONFIG_FILE, loaded, true);

        String env = firstNonBlank(
                System.getProperty(ENV_KEY),
                System.getenv("ENV")
        );
        if (env != null) {
            String envConfigFile = "config-" + env + ".properties";
            loadResource(envConfigFile, loaded, false);
        }

        properties = loaded;
        LOG.info("Configuration loaded (env={}, propertyCount={})",
                env != null ? env : "default", loaded.size());
    }

    /**
     * Returns the trimmed configuration value for the given key.
     *
     * @param key the configuration key
     * @return the resolved non-blank value
     * @throws IllegalArgumentException if the key is blank or no value is configured
     */
    public static String get(String key) {
        String value = resolve(key);
        if (value == null) {
            throw new IllegalArgumentException("Missing required configuration property: " + key);
        }
        return value;
    }

    /**
     * Returns the trimmed configuration value for the given key, or {@code defaultValue}
     * if the key is not configured or blank.
     *
     * @param key          the configuration key
     * @param defaultValue fallback value returned when the key is unset
     * @return the resolved value or {@code defaultValue}
     */
    public static String get(String key, String defaultValue) {
        String value = resolve(key);
        return value != null ? value : defaultValue;
    }

    /**
     * Returns the configuration value parsed as an {@code int}, or {@code defaultValue}
     * if the key is unset or blank.
     *
     * @param key          the configuration key
     * @param defaultValue fallback value returned when the key is unset
     * @return the parsed integer value or {@code defaultValue}
     * @throws IllegalArgumentException if the configured value is not a valid integer
     */
    public static int getInt(String key, int defaultValue) {
        String value = resolve(key);
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(
                    "Invalid integer value for configuration property '" + key + "': " + value, ex);
        }
    }

    /**
     * Returns the configuration value parsed as a {@code boolean}, or {@code defaultValue}
     * if the key is unset or blank.
     *
     * @param key          the configuration key
     * @param defaultValue fallback value returned when the key is unset
     * @return the parsed boolean value or {@code defaultValue}
     */
    public static boolean getBoolean(String key, boolean defaultValue) {
        String value = resolve(key);
        return value != null ? Boolean.parseBoolean(value) : defaultValue;
    }

    /**
     * Returns the configured browser name (defaults to {@code chrome}).
     */
    public static String getBrowser() {
        return get("browser", "chrome");
    }

    /**
     * Returns whether browsers should run in headless mode (defaults to {@code true}).
     */
    public static boolean isHeadless() {
        return getBoolean("headless", true);
    }

    /**
     * Returns the base URL for UI tests.
     */
    public static String getUiBaseUrl() {
        return get("ui.base.url");
    }

    /**
     * Returns the base URL for API tests.
     */
    public static String getApiBaseUrl() {
        return get("api.base.url");
    }

    /**
     * Returns the explicit wait timeout in seconds (defaults to {@code 15}).
     */
    public static int getExplicitWaitSeconds() {
        return getInt("explicit.wait.seconds", 15);
    }

    /**
     * Returns the implicit wait timeout in seconds (defaults to {@code 0}).
     */
    public static int getImplicitWaitSeconds() {
        return getInt("implicit.wait.seconds", 0);
    }

    /**
     * Returns the page load timeout in seconds (defaults to {@code 30}).
     */
    public static int getPageLoadTimeoutSeconds() {
        return getInt("page.load.timeout.seconds", 30);
    }

    /**
     * Returns the directory path where failure screenshots are saved (defaults to {@code target/screenshots}).
     */
    public static String getScreenshotDir() {
        return get("screenshot.dir", "target/screenshots");
    }

    /**
     * Returns whether screenshots should be captured on test failure (defaults to {@code true}).
     */
    public static boolean isScreenshotOnFailure() {
        return getBoolean("screenshot.on.failure", true);
    }

    private static String resolve(String key) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Configuration key must not be null or blank");
        }
        String trimmedKey = key.trim();
        String envVarName = trimmedKey.toUpperCase(Locale.ROOT).replace('.', '_');

        return firstNonBlank(
                System.getProperty(trimmedKey),
                System.getenv(envVarName),
                properties.getProperty(trimmedKey)
        );
    }

    private static String firstNonBlank(String... candidates) {
        for (String candidate : candidates) {
            if (candidate != null) {
                String trimmed = candidate.trim();
                if (!trimmed.isEmpty()) {
                    return trimmed;
                }
            }
        }
        return null;
    }

    private static void loadResource(String resourceName, Properties target, boolean isDefault) {
        ClassLoader classLoader = ConfigManager.class.getClassLoader();
        try (InputStream stream = classLoader.getResourceAsStream(resourceName)) {
            if (stream == null) {
                if (isDefault) {
                    LOG.warn("Default configuration file '{}' not found on classpath", resourceName);
                } else {
                    LOG.info("Optional environment configuration file '{}' not found on classpath", resourceName);
                }
                return;
            }
            target.load(stream);
            LOG.debug("Loaded configuration file '{}'", resourceName);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to load configuration resource: " + resourceName, ex);
        }
    }
}
