package com.org.taf.pages;

import com.org.taf.base.BasePage;
import com.org.taf.config.ConfigManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page object for the Basic Web Page example on testpages.eviltester.com.
 */
public class BasicWebPage extends BasePage {

    private static final String PAGE_PATH = "/styled/basic-web-page-test.html";

    private static final By HEADING = By.tagName("h1");
    private static final By FIRST_PARAGRAPH = By.id("para1");
    private static final By SECOND_PARAGRAPH = By.id("para2");

    /**
     * Creates a new {@link BasicWebPage} instance.
     *
     * @param driver active WebDriver
     */
    public BasicWebPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Navigates directly to the Basic Web Page.
     */
    public void navigateTo() {
        open(ConfigManager.getUiBaseUrl() + PAGE_PATH);
    }

    /**
     * Returns the main page heading text.
     *
     * @return heading text
     */
    public String getHeadingText() {
        return getText(HEADING);
    }

    /**
     * Returns the text of the first paragraph.
     *
     * @return first paragraph text
     */
    public String getFirstParagraphText() {
        return getText(FIRST_PARAGRAPH);
    }

    /**
     * Returns the text of the second paragraph.
     *
     * @return second paragraph text
     */
    public String getSecondParagraphText() {
        return getText(SECOND_PARAGRAPH);
    }
}
