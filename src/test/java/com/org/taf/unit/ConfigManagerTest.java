package com.org.taf.unit;

import com.org.taf.config.ConfigManager;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

/**
 * Offline unit tests for {@link ConfigManager}.
 */
public class ConfigManagerTest {

    private static final String[] OVERRIDDEN_KEYS = {
            "browser",
            "headless",
            "explicit.wait.seconds",
            "missing.int.key",
            "missing.boolean.key"
    };

    @AfterMethod
    public void clearSystemPropertyOverrides() {
        for (String key : OVERRIDDEN_KEYS) {
            System.clearProperty(key);
        }
        ConfigManager.reload();
    }

    @Test
    public void shouldLoadDefaultConfigValues() {
        ConfigManager.reload();
        Assert.assertEquals(ConfigManager.getBrowser(), "chrome");
        Assert.assertTrue(ConfigManager.isHeadless());
        Assert.assertEquals(ConfigManager.getUiBaseUrl(), "https://testpages.eviltester.com");
        Assert.assertEquals(ConfigManager.getApiBaseUrl(), "https://reqres.in");
        Assert.assertEquals(ConfigManager.getExplicitWaitSeconds(), 15);
        Assert.assertEquals(ConfigManager.getScreenshotDir(), "target/screenshots");
        Assert.assertTrue(ConfigManager.isScreenshotOnFailure());
    }

    @Test
    public void shouldSupportSystemPropertyOverrides() {
        System.setProperty("browser", "firefox");
        System.setProperty("headless", "false");
        System.setProperty("explicit.wait.seconds", "25");

        Assert.assertEquals(ConfigManager.getBrowser(), "firefox");
        Assert.assertFalse(ConfigManager.isHeadless());
        Assert.assertEquals(ConfigManager.getExplicitWaitSeconds(), 25);
        Assert.assertEquals(ConfigManager.get("browser"), "firefox");
    }

    @Test
    public void shouldHandleMissingKeysWithDefaults() {
        Assert.assertThrows(IllegalArgumentException.class, () -> ConfigManager.get("non.existent.property"));
        Assert.assertEquals(ConfigManager.get("non.existent.property", "fallback"), "fallback");
        Assert.assertEquals(ConfigManager.getInt("missing.int.key", 42), 42);
        Assert.assertTrue(ConfigManager.getBoolean("missing.boolean.key", true));
        Assert.assertFalse(ConfigManager.getBoolean("missing.boolean.key", false));
    }

    @Test
    public void shouldReturnDefaultsForTypedGettersOnExistingValues() {
        Assert.assertEquals(ConfigManager.getInt("explicit.wait.seconds", 99), 15);
        Assert.assertTrue(ConfigManager.getBoolean("screenshot.on.failure", false));
    }
}
