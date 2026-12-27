package com.org.taf.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

/**
 * Primary TestNG Cucumber runner executing all feature files.
 * Supports runtime tag filtering via {@code -Dcucumber.filter.tags="..."}.
 */
@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"com.org.taf.stepdefs", "com.org.taf.hooks"},
        plugin = {
                "pretty",
                "html:target/cucumber-reports/cucumber.html",
                "json:target/cucumber-reports/cucumber.json"
        }
)
public class TestRunner extends AbstractTestNGCucumberTests {
}
