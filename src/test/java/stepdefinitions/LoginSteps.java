package stepdefinitions;

import framework.healing.HealingMetrics;
import framework.locators.LocatorRegistry;
import framework.pages.LoginPage;
import framework.playwright.PlaywrightEngine;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.io.IOException;

/**
 * LoginSteps - Cucumber step definitions for login feature
 *
 * Migrated from MCPSeleniumClient to PlaywrightEngine.
 * Key changes: setUp() creates PlaywrightEngine instead of MCP client,
 * tearDown() saves traces and shuts down Playwright.
 */
public class LoginSteps {

    private PlaywrightEngine engine;
    private LocatorRegistry locatorRegistry;
    private HealingMetrics healingMetrics;
    private LoginPage loginPage;

    @Before("@login")
    public void setUp() throws IOException {
        System.out.println("\n=== STARTING LOGIN TEST SCENARIO ===\n");

        System.out.println("-> Initializing Playwright Engine...");
        engine = new PlaywrightEngine("chromium", false);
        engine.initialize();
        engine.startTracing("login-scenario");

        System.out.println("-> Initializing Locator Registry...");
        locatorRegistry = new LocatorRegistry();
        try {
            locatorRegistry.loadRegistry();
        } catch (IOException e) {
            System.out.println("Could not load existing registry, will create new one");
        }

        System.out.println("-> Initializing Healing Metrics...");
        healingMetrics = new HealingMetrics();

        System.out.println("-> Initializing Login Page...");
        loginPage = new LoginPage(engine, locatorRegistry, healingMetrics);
        loginPage.initializeLocators();

        System.out.println("\n=== Login Test Setup Complete ===\n");
    }

    @After("@login")
    public void tearDown() {
        System.out.println("\n=== CLEANING UP LOGIN TEST SCENARIO ===\n");

        if (healingMetrics != null) {
            System.out.println("-> Printing healing metrics report...");
            healingMetrics.printHealingReport();
        }

        if (locatorRegistry != null) {
            System.out.println("-> Saving locator registry...");
            try {
                locatorRegistry.saveRegistry();
            } catch (IOException e) {
                System.err.println("Could not save registry: " + e.getMessage());
            }
        }

        if (engine != null) {
            engine.stopTracing("target/traces/login-trace.zip");
            engine.shutdown();
        }

        System.out.println("\n=== Login Test Cleanup Complete ===\n");
    }

    @Given("user navigates to login page")
    public void userNavigatesToLoginPage() throws IOException {
        System.out.println("\n-> STEP: User navigates to login page");
        loginPage.navigateToLoginPage();
        System.out.println("Navigation complete\n");
    }

    @Then("user should see login page")
    public void userShouldSeeLoginPage() throws IOException {
        System.out.println("\n-> STEP: Verify login page is displayed");
        loginPage.verifyPageLoaded();
        System.out.println("Login page verified\n");
    }

    @When("user enters {string} and password {string}")
    public void userEntersUsernameAndPassword(String username, String password) throws IOException {
        System.out.println("\n-> STEP: User enters username and password");
        System.out.println("   Username: " + username);
        System.out.println("   Password: " + "***" + password.substring(Math.max(0, password.length() - 3)));

        loginPage.enterUsername(username);
        loginPage.enterPassword(password);

        System.out.println("Credentials entered\n");
    }

    @When("user clicks login button")
    public void userClicksLoginButton() throws IOException {
        System.out.println("\n-> STEP: User clicks login button");
        loginPage.clickLoginButton();
        System.out.println("Login button clicked\n");

        // Brief wait for page transition
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Then("dashboard should be displayed")
    public void dashboardShouldBeDisplayed() throws IOException {
        System.out.println("\n-> STEP: Verify dashboard is displayed");
        loginPage.verifyLoginSuccess();
        System.out.println("Dashboard verified - Login successful\n");
    }

    @Then("error message should appear {string}")
    public void errorMessageShouldAppear(String expectedError) throws IOException {
        System.out.println("\n-> STEP: Verify error message appears");
        System.out.println("   Expected: " + expectedError);

        loginPage.verifyLoginError(expectedError);

        System.out.println("Error message verified\n");
    }

    @When("user takes screenshot {string}")
    public void userTakesScreenshot(String screenshotName) throws IOException {
        System.out.println("\n-> STEP: Taking screenshot: " + screenshotName);
        loginPage.captureLoginPageScreenshot(screenshotName);
        System.out.println("Screenshot captured\n");
    }

    @When("user waits for {int} seconds")
    public void userWaitsForSeconds(int seconds) {
        System.out.println("\n-> STEP: Waiting for " + seconds + " seconds");
        try {
            Thread.sleep(seconds * 1000L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.println("Wait complete\n");
    }

    @Given("user navigates to {string}")
    public void userNavigatesTo(String url) throws IOException {
        System.out.println("\n-> STEP: User navigates to: " + url);
        engine.navigate(url);
        System.out.println("Navigation complete\n");
    }

    @When("user clears username field")
    public void userClearsUsernameField() throws IOException {
        System.out.println("\n-> STEP: Clearing username field");
        loginPage.clearUsername();
        System.out.println("Username field cleared\n");
    }

    @When("user clears password field")
    public void userClearsPasswordField() throws IOException {
        System.out.println("\n-> STEP: Clearing password field");
        loginPage.clearPassword();
        System.out.println("Password field cleared\n");
    }

    @Then("error message is displayed")
    public void errorMessageIsDisplayed() throws IOException {
        System.out.println("\n-> STEP: Verify error message is displayed");
        if (!loginPage.isErrorDisplayed()) {
            throw new IOException("Error message is not displayed");
        }
        System.out.println("Error message is displayed\n");
    }

    @Then("success message is displayed")
    public void successMessageIsDisplayed() throws IOException {
        System.out.println("\n-> STEP: Verify success message is displayed");
        if (!loginPage.isSuccessDisplayed()) {
            throw new IOException("Success message is not displayed");
        }
        System.out.println("Success message is displayed\n");
    }

    @When("user prints healing report")
    public void userPrintsHealingReport() {
        System.out.println("\n-> STEP: Printing healing report");
        healingMetrics.printHealingReport();
        System.out.println("Report printed\n");
    }
}
