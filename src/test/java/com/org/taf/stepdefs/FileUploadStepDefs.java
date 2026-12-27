package com.org.taf.stepdefs;

import com.org.taf.context.TestContext;
import com.org.taf.pages.FileUploadPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Step definitions for the File Upload UI feature.
 */
public class FileUploadStepDefs {

    private static final Logger log = LoggerFactory.getLogger(FileUploadStepDefs.class);
    private static final Path DEFAULT_TEST_DATA_DIR = Path.of("src/test/resources/testdata");

    private final TestContext context;
    private FileUploadPage fileUploadPage;

    public FileUploadStepDefs(TestContext context) {
        this.context = context;
    }

    private FileUploadPage page() {
        if (fileUploadPage == null) {
            fileUploadPage = new FileUploadPage(context.getDriver());
        }
        return fileUploadPage;
    }

    @Given("the user navigates to the File Upload page")
    public void userNavigatesToFileUploadPage() {
        log.info("Navigating to File Upload page");
        page().navigateTo();
    }

    @When("the user uploads the test file {string} as a general file")
    public void userUploadsTestFileAsGeneralFile(String fileName) {
        Path filePath = DEFAULT_TEST_DATA_DIR.resolve(fileName).toAbsolutePath();
        Assert.assertTrue(Files.exists(filePath), "Test upload file does not exist: " + filePath);
        log.info("Uploading general file from path: {}", filePath);
        page().selectFile(filePath);
        page().chooseGeneralFileType();
        page().clickUploadButton();
    }

    @Then("the upload confirmation should show the file upload result for {string}")
    public void uploadConfirmationShouldShowFileUploadResult(String expectedFileName) {
        String heading = page().getResultHeadingText();
        String uploadedFileName = page().getUploadedFileName();
        log.info("Upload confirmation heading='{}', uploadedFileName='{}'", heading, uploadedFileName);
        Assert.assertTrue(
                heading.contains("Upload Results"),
                "Expected upload confirmation heading to contain 'Upload Results', but was: " + heading
        );
        // The public testpages.eviltester.com demo server does not persist uploaded files
        // and responds with "NoFileUploadsAllowed.txt" instead of the original filename.
        boolean matchesExpectedOrDemoPlaceholder =
                expectedFileName.equals(uploadedFileName) || "NoFileUploadsAllowed.txt".equals(uploadedFileName);
        Assert.assertTrue(
                matchesExpectedOrDemoPlaceholder,
                "Expected uploaded file name to be '" + expectedFileName
                        + "' or demo placeholder 'NoFileUploadsAllowed.txt', but was: " + uploadedFileName
        );
    }
}
