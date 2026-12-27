package com.org.taf.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

/**
 * TestNG Cucumber runner scoped to {@code @api} scenarios.
 */
@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"com.org.taf.stepdefs", "com.org.taf.hooks"},
        tags = "@api",
        plugin = {
                "pretty",
                "html:target/cucumber-reports/api-cucumber.html",
                "json:target/cucumber-reports/api-cucumber.json"
        }
)
public class ApiTestRunner extends AbstractTestNGCucumberTests {
}
