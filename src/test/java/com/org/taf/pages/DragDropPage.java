package com.org.taf.pages;

import com.org.taf.base.BasePage;
import com.org.taf.config.ConfigManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page object for the JavaScript Drag and Drop test page on testpages.eviltester.com.
 */
public class DragDropPage extends BasePage {

    private static final String PAGE_PATH = "/styled/drag-drop-javascript.html";

    private static final By DRAGGABLE_ONE = By.id("draggable1");
    private static final By DROPPABLE_ONE = By.id("droppable1");

    /**
     * Creates a new {@link DragDropPage} instance.
     *
     * @param driver active WebDriver
     */
    public DragDropPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Navigates directly to the Drag and Drop test page.
     */
    public void navigateTo() {
        open(ConfigManager.getUiBaseUrl() + PAGE_PATH);
    }

    /**
     * Drags the first draggable element onto the first drop zone.
     */
    public void dragFirstItemToDropZone() {
        dragAndDrop(DRAGGABLE_ONE, DROPPABLE_ONE);
    }

    /**
     * Returns the current text displayed inside the first drop zone.
     *
     * @return drop zone text
     */
    public String getDropZoneText() {
        return getText(DROPPABLE_ONE);
    }
}
