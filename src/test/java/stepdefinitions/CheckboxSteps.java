package stepdefinitions;

import framework.healing.HealingMetrics;
import framework.locators.LocatorRegistry;
import framework.pages.CheckboxPage;
import framework.playwright.PlaywrightEngine;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.io.IOException;

import static org.junit.Assert.assertTrue;

/**
 * CheckboxSteps - Cucumber step definitions for checkbox feature
 *
 * Migrated from MCPSeleniumClient to PlaywrightEngine.
 * Uses tagged hooks (@checkbox) to isolate from other features.
 */
public class CheckboxSteps {

    private PlaywrightEngine engine;
    private LocatorRegistry locatorRegistry;
    private HealingMetrics healingMetrics;
    private CheckboxPage checkboxPage;

    @Before("@checkbox")
    public void setUp() throws IOException {
        System.out.println("\n=== STARTING CHECKBOX TEST SCENARIO ===\n");

        engine = new PlaywrightEngine("chromium", false);
        engine.initialize();
        engine.startTracing("checkbox-scenario");

        locatorRegistry = new LocatorRegistry();
        try {
            locatorRegistry.loadRegistry();
        } catch (IOException e) {
            System.out.println("Could not load existing registry, will create new one");
        }

        healingMetrics = new HealingMetrics();
        checkboxPage = new CheckboxPage(engine, locatorRegistry, healingMetrics);
        checkboxPage.initializeLocators();

        System.out.println("Setup complete\n");
    }

    @After("@checkbox")
    public void tearDown() {
        System.out.println("\n=== CLEANING UP CHECKBOX TEST SCENARIO ===\n");

        if (healingMetrics != null) {
            healingMetrics.printHealingReport();
        }
        if (locatorRegistry != null) {
            try { locatorRegistry.saveRegistry(); } catch (IOException e) {
                System.err.println("Could not save registry: " + e.getMessage());
            }
        }
        if (engine != null) {
            engine.stopTracing("target/traces/checkbox-trace.zip");
            engine.shutdown();
        }
        System.out.println("Cleanup complete\n");
    }

    @Given("user navigates to checkboxes page")
    public void userNavigatesToCheckboxesPage() throws IOException {
        checkboxPage.navigateToCheckboxPage();
    }

    @Then("checkboxes page should be displayed")
    public void checkboxesPageShouldBeDisplayed() throws IOException {
        checkboxPage.verifyPageLoaded();
    }

    @Then("page heading should display {string}")
    public void pageHeadingShouldDisplay(String expectedText) throws IOException {
        String actual = checkboxPage.getPageHeading();
        assertTrue("Expected heading '" + expectedText + "' but got '" + actual + "'",
                actual.contains(expectedText));
    }

    @When("user clicks on checkbox {int}")
    public void userClicksOnCheckbox(int checkboxNumber) throws IOException {
        if (checkboxNumber == 1) {
            checkboxPage.clickCheckbox1();
        } else if (checkboxNumber == 2) {
            checkboxPage.clickCheckbox2();
        }
    }

    @Then("checkbox {int} should be present")
    public void checkboxShouldBePresent(int checkboxNumber) throws IOException {
        String elementName = checkboxNumber == 1 ? CheckboxPage.CHECKBOX_1 : CheckboxPage.CHECKBOX_2;
        checkboxPage.assertElementPresent(elementName);
    }
}
