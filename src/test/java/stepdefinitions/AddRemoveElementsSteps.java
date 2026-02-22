package stepdefinitions;

import framework.healing.HealingMetrics;
import framework.locators.LocatorRegistry;
import framework.pages.AddRemoveElementsPage;
import framework.playwright.PlaywrightEngine;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.io.IOException;

import static org.junit.Assert.assertTrue;

/**
 * AddRemoveElementsSteps - Cucumber step definitions for add/remove elements feature
 *
 * Migrated from MCPSeleniumClient to PlaywrightEngine.
 * Uses tagged hooks (@add_remove) to isolate from other features.
 */
public class AddRemoveElementsSteps {

    private PlaywrightEngine engine;
    private LocatorRegistry locatorRegistry;
    private HealingMetrics healingMetrics;
    private AddRemoveElementsPage addRemovePage;

    @Before("@add_remove")
    public void setUp() throws IOException {
        System.out.println("\n=== STARTING ADD/REMOVE ELEMENTS TEST SCENARIO ===\n");

        engine = new PlaywrightEngine("chromium", false);
        engine.initialize();
        engine.startTracing("add-remove-scenario");

        locatorRegistry = new LocatorRegistry();
        try {
            locatorRegistry.loadRegistry();
        } catch (IOException e) {
            System.out.println("Could not load existing registry, will create new one");
        }

        healingMetrics = new HealingMetrics();
        addRemovePage = new AddRemoveElementsPage(engine, locatorRegistry, healingMetrics);
        addRemovePage.initializeLocators();

        System.out.println("Setup complete\n");
    }

    @After("@add_remove")
    public void tearDown() {
        System.out.println("\n=== CLEANING UP ADD/REMOVE ELEMENTS TEST SCENARIO ===\n");

        if (healingMetrics != null) {
            healingMetrics.printHealingReport();
        }
        if (locatorRegistry != null) {
            try { locatorRegistry.saveRegistry(); } catch (IOException e) {
                System.err.println("Could not save registry: " + e.getMessage());
            }
        }
        if (engine != null) {
            engine.stopTracing("target/traces/add-remove-trace.zip");
            engine.shutdown();
        }
        System.out.println("Cleanup complete\n");
    }

    // -- Navigation --

    @Given("user navigates to add remove elements page")
    public void userNavigatesToAddRemoveElementsPage() throws IOException {
        addRemovePage.navigateToAddRemovePage();
    }

    @Then("add remove elements page should be displayed")
    public void addRemoveElementsPageShouldBeDisplayed() throws IOException {
        addRemovePage.verifyPageLoaded();
    }

    @Then("the page heading should be {string}")
    public void thePageHeadingShouldBe(String expectedHeading) throws IOException {
        String actual = addRemovePage.getPageHeading();
        assertTrue("Expected heading '" + expectedHeading + "' but got '" + actual + "'",
                actual.contains(expectedHeading));
    }

    // -- Add Element --

    @When("user clicks Add Element button")
    public void userClicksAddElementButton() throws IOException {
        addRemovePage.clickAddElement();
    }

    @When("user clicks Add Element button {int} times")
    public void userClicksAddElementButtonMultipleTimes(int times) throws IOException {
        for (int i = 0; i < times; i++) {
            addRemovePage.clickAddElement();
        }
    }

    // -- Delete Element --

    @When("user clicks delete button at position {int}")
    public void userClicksDeleteButtonAtPosition(int position) throws IOException {
        addRemovePage.clickDeleteButton(position);
    }

    // -- Verification --

    @Then("there should be {int} delete button(s) on the page")
    public void thereShouldBeDeleteButtonsOnThePage(int expectedCount) throws IOException {
        addRemovePage.verifyDeleteButtonCount(expectedCount);
    }
}
