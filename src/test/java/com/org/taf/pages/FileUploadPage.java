package com.org.taf.pages;

import com.org.taf.base.BasePage;
import com.org.taf.config.ConfigManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.nio.file.Path;

/**
 * Page object for the File Upload test page on testpages.eviltester.com.
 */
public class FileUploadPage extends BasePage {

    private static final String PAGE_PATH = "/styled/file-upload-test.html";

    private static final By FILE_INPUT = By.id("fileinput");
    private static final By GENERAL_FILE_RADIO = By.id("itsafile");
    private static final By UPLOAD_BUTTON = By.cssSelector("input[name='upload']");
    private static final By UPLOADED_FILE_NAME = By.id("uploadedfilename");
    private static final By RESULT_HEADING = By.tagName("h1");

    /**
     * Creates a new {@link FileUploadPage} instance.
     *
     * @param driver active WebDriver
     */
    public FileUploadPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Navigates directly to the File Upload test page.
     */
    public void navigateTo() {
        open(ConfigManager.getUiBaseUrl() + PAGE_PATH);
    }

    /**
     * Selects a local file for upload via the file input element.
     *
     * @param filePath absolute path to the file to upload
     */
    public void selectFile(Path filePath) {
        uploadFile(FILE_INPUT, filePath);
    }

    /**
     * Selects the "A General File" radio option.
     */
    public void chooseGeneralFileType() {
        click(GENERAL_FILE_RADIO);
    }

    /**
     * Submits the file upload form.
     */
    public void clickUploadButton() {
        click(UPLOAD_BUTTON);
    }

    /**
     * Returns the heading text displayed after submitting the upload form.
     *
     * @return result heading text
     */
    public String getResultHeadingText() {
        return getText(RESULT_HEADING);
    }

    /**
     * Returns the uploaded file name displayed on the confirmation page.
     *
     * @return uploaded file name text
     */
    public String getUploadedFileName() {
        return getText(UPLOADED_FILE_NAME);
    }
}
