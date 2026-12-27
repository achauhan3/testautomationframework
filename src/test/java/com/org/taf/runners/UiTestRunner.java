package com.org.taf.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

/**
 * TestNG Cucumber runner scoped to {@code @ui} scenarios.
 */
@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"com.org.taf.stepdefs", "com.org.taf.hooks"},
        tags = "@ui",
        plugin = {
                "pretty",
                "html:target/cucumber-reports/ui-cucumber.html",
                "json:target/cucumber-reports/ui-cucumber.json"
        }
)
public class UiTestRunner extends AbstractTestNGCucumberTests {
}
