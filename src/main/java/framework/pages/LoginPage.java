package framework.pages;

import framework.healing.HealingMetrics;
import framework.locators.LocatorRegistry;
import framework.locators.LocatorRegistry.LocatorStrategy;
import framework.playwright.PlaywrightEngine;

import java.io.IOException;

/**
 * LoginPage - Page object for the-internet.herokuapp.com/login
 *
 * Demonstrates self-healing locators with multiple strategies per element.
 * Each element has 3-4 fallback locators (id, css, xpath, name) to ensure
 * resilience against DOM changes.
 */
public class LoginPage extends BasePage {

    // Element name constants
    public static final String USERNAME_INPUT = "usernameInput";
    public static final String PASSWORD_INPUT = "passwordInput";
    public static final String LOGIN_BUTTON = "loginButton";
    public static final String ERROR_MESSAGE = "errorMessage";
    public static final String SUCCESS_MESSAGE = "successMessage";
    public static final String HOMEPAGE_LOGIN_LINK = "homepageLoginLink";

    public LoginPage(PlaywrightEngine engine, LocatorRegistry locatorRegistry, HealingMetrics healingMetrics) {
        super(engine, locatorRegistry, healingMetrics);
    }

    /**
     * Initializes all locators for the login page.
     * Each element has 4 fallback strategies for maximum resilience.
     */
    public void initializeLocators() {
        log("Initializing locators for LoginPage");

        // Username input field - Multiple strategies for finding it
        locatorRegistry.addElement(USERNAME_INPUT,
                new LocatorStrategy("id", "username", 1),
                new LocatorStrategy("name", "username", 2),
                new LocatorStrategy("css", "input[type='text'][name='username']", 3),
                new LocatorStrategy("xpath", "//input[@id='username' or @name='username']", 4)
        );

        // Password input field
        locatorRegistry.addElement(PASSWORD_INPUT,
                new LocatorStrategy("id", "password", 1),
                new LocatorStrategy("name", "password", 2),
                new LocatorStrategy("css", "input[type='password'][name='password']", 3),
                new LocatorStrategy("xpath", "//input[@id='password' or @name='password']", 4)
        );

        // Login button (the-internet uses button.radius with type=submit)
        locatorRegistry.addElement(LOGIN_BUTTON,
                new LocatorStrategy("css", "button[type='submit']", 1),
                new LocatorStrategy("css", "button.radius", 2),
                new LocatorStrategy("xpath", "//button[@type='submit']", 3),
                new LocatorStrategy("css", "#login button", 4)
        );

        // Error message (the-internet uses div#flash.flash.error)
        locatorRegistry.addElement(ERROR_MESSAGE,
                new LocatorStrategy("css", "#flash.error", 1),
                new LocatorStrategy("css", ".flash.error", 2),
                new LocatorStrategy("xpath", "//div[@id='flash' and contains(@class,'error')]", 3),
                new LocatorStrategy("id", "flash", 4)
        );

        // Success message (the-internet uses div#flash.flash.success on /secure page)
        locatorRegistry.addElement(SUCCESS_MESSAGE,
                new LocatorStrategy("css", "#flash.success", 1),
                new LocatorStrategy("css", ".flash.success", 2),
                new LocatorStrategy("xpath", "//div[@id='flash' and contains(@class,'success')]", 3),
                new LocatorStrategy("id", "flash", 4)
        );

        // Homepage link to reach login page
        locatorRegistry.addElement(HOMEPAGE_LOGIN_LINK,
                new LocatorStrategy("css", "a[href='/login']", 1),
                new LocatorStrategy("xpath", "//a[text()='Form Authentication']", 2),
                new LocatorStrategy("xpath", "//a[contains(@href,'login')]", 3)
        );

        log("Locators initialized successfully");
    }

    public void navigateToLoginPage() throws IOException {
        log("Navigating to login page via homepage");
        navigateToHomePage();
        element(HOMEPAGE_LOGIN_LINK).click();
        log("Reached login page via homepage link");
    }

    public void enterUsername(String username) throws IOException {
        log("Entering username: " + username);
        element(USERNAME_INPUT).typeText(username);
    }

    public void enterPassword(String password) throws IOException {
        log("Entering password: " + "***" + password.substring(Math.max(0, password.length() - 3)));
        element(PASSWORD_INPUT).typeText(password);
    }

    public void clickLoginButton() throws IOException {
        log("Clicking login button");
        element(LOGIN_BUTTON).click();
    }

    public void loginWith(String username, String password) throws IOException {
        log("Performing login with username: " + username);
        enterUsername(username);
        enterPassword(password);
        clickLoginButton();
        log("Login attempt completed");
    }

    public String getErrorMessage() throws IOException {
        log("Getting error message");
        String errorText = element(ERROR_MESSAGE).getText();
        log("Error message: " + errorText);
        return errorText;
    }

    public String getSuccessMessage() throws IOException {
        log("Getting success message");
        String successText = element(SUCCESS_MESSAGE).getText();
        log("Success message: " + successText);
        return successText;
    }

    public void verifyLoginSuccess() throws IOException {
        log("Verifying login success");
        try {
            waitForElementVisible(SUCCESS_MESSAGE, 5000);
            String message = getSuccessMessage();
            log("Login successful - Message: " + message);
        } catch (IOException e) {
            logError("Login verification failed");
            throw new IOException("Login success verification failed", e);
        }
    }

    public void verifyLoginError(String expectedError) throws IOException {
        log("Verifying login error: " + expectedError);
        try {
            waitForElementVisible(ERROR_MESSAGE, 5000);
            String actualError = getErrorMessage();

            if (!actualError.contains(expectedError)) {
                logError("Error message mismatch - Expected: '" + expectedError + "', Got: '" + actualError + "'");
                throw new IOException("Error message mismatch: expected '" + expectedError + "' but got '" + actualError + "'");
            }

            log("Login error verified - Message: " + actualError);
        } catch (IOException e) {
            logError("Login error verification failed");
            throw new IOException("Login error verification failed", e);
        }
    }

    public void verifyPageLoaded() throws IOException {
        log("Verifying login page loaded");
        try {
            assertElementVisible(USERNAME_INPUT);
            assertElementVisible(PASSWORD_INPUT);
            assertElementVisible(LOGIN_BUTTON);
            log("Login page loaded successfully");
        } catch (IOException e) {
            logError("Login page verification failed");
            throw new IOException("Login page not loaded properly", e);
        }
    }

    public void clearUsername() throws IOException {
        log("Clearing username field");
        element(USERNAME_INPUT).typeText("");
    }

    public void clearPassword() throws IOException {
        log("Clearing password field");
        element(PASSWORD_INPUT).typeText("");
    }

    public boolean isErrorDisplayed() {
        try {
            element(ERROR_MESSAGE).getText();
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public boolean isSuccessDisplayed() {
        try {
            element(SUCCESS_MESSAGE).getText();
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public void captureLoginPageScreenshot(String screenshotName) throws IOException {
        log("Capturing login page screenshot: " + screenshotName);
        takeScreenshot("login_" + screenshotName);
    }
}
