package com.org.taf.utils;

import com.org.taf.config.ConfigManager;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Cross-platform screenshot capture and persistence utilities.
 */
public final class ScreenshotUtils {

    private static final Logger LOG = LoggerFactory.getLogger(ScreenshotUtils.class);
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private ScreenshotUtils() {
        // Utility class
    }

    /**
     * Captures the current viewport as PNG bytes.
     *
     * @param driver active {@link WebDriver} instance
     * @return PNG bytes, or an empty array if the driver is {@code null}, does not support screenshots,
     *         or capture fails
     */
    public static byte[] captureBytes(WebDriver driver) {
        if (!(driver instanceof TakesScreenshot screenshotDriver)) {
            LOG.warn("Cannot capture screenshot: driver is null or does not implement TakesScreenshot");
            return new byte[0];
        }
        try {
            return screenshotDriver.getScreenshotAs(OutputType.BYTES);
        } catch (RuntimeException ex) {
            LOG.warn("Failed to capture screenshot: {}", ex.getMessage());
            return new byte[0];
        }
    }

    /**
     * Captures the current viewport and saves it as a timestamped PNG under the configured screenshot directory.
     *
     * @param driver     active {@link WebDriver} instance
     * @param namePrefix base prefix for the screenshot filename
     * @return path to the written PNG file, or {@code null} if no screenshot bytes could be captured
     */
    public static Path saveScreenshot(WebDriver driver, String namePrefix) {
        byte[] bytes = captureBytes(driver);
        if (bytes.length == 0) {
            return null;
        }

        String sanitizedPrefix = sanitizeFileName(namePrefix);
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
        Path screenshotDir = Paths.get(ConfigManager.getScreenshotDir());
        Path targetFile = screenshotDir.resolve(sanitizedPrefix + "_" + timestamp + ".png");

        try {
            Files.createDirectories(screenshotDir);
            Files.write(targetFile, bytes);
            LOG.info("Saved screenshot to {}", targetFile.toAbsolutePath());
            return targetFile;
        } catch (IOException ex) {
            LOG.error("Failed to write screenshot to {}", targetFile, ex);
            throw new UncheckedIOException("Failed to save screenshot to " + targetFile, ex);
        }
    }

    private static String sanitizeFileName(String namePrefix) {
        if (namePrefix == null || namePrefix.isBlank()) {
            return "screenshot";
        }
        String sanitized = namePrefix.trim()
                .replaceAll("[^a-zA-Z0-9._-]+", "_")
                .replaceAll("^_+|_+$", "");
        return sanitized.isEmpty() ? "screenshot" : sanitized;
    }
}
