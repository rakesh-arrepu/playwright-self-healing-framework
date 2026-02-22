package framework.pages;

import framework.healing.HealingMetrics;
import framework.healing.SelfHealingElement;
import framework.locators.LocatorRegistry;
import framework.playwright.PlaywrightEngine;

import com.microsoft.playwright.Page;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Base class for all page objects. Provides self-healing element
 * access, navigation, assertions, and screenshot capabilities.
 *
 * Reference: https://playwright.dev/java/docs/pom
 */
public abstract class BasePage {

    protected static final String BASE_URL = "https://the-internet.herokuapp.com";

    protected final PlaywrightEngine engine;
    protected final LocatorRegistry locatorRegistry;
    protected final HealingMetrics healingMetrics;

    public BasePage(PlaywrightEngine engine, LocatorRegistry locatorRegistry,
                    HealingMetrics healingMetrics) {
        this.engine = engine;
        this.locatorRegistry = locatorRegistry;
        this.healingMetrics = healingMetrics;
        System.out.println("[BasePage] " + this.getClass().getSimpleName() + " initialized");
    }

    /** Subclasses must register their element locator strategies. */
    public abstract void initializeLocators();

    /**
     * Creates a SelfHealingElement for the named element.
     * The element's locators must be registered via initializeLocators().
     */
    protected SelfHealingElement element(String elementName) {
        return new SelfHealingElement(elementName, engine, locatorRegistry, healingMetrics);
    }

    /**
     * Navigates to a URL.
     * Reference: https://playwright.dev/java/docs/api/class-page#page-navigate
     */
    protected void navigateTo(String url) throws IOException {
        try {
            engine.navigate(url);
            log("Navigated to: " + url);
        } catch (Exception e) {
            throw new IOException("Failed to navigate to: " + url, e);
        }
    }

    protected void navigateToHomePage() throws IOException {
        navigateTo(BASE_URL);
    }

    /**
     * Waits for an element to become visible.
     * Default timeout: 10 seconds.
     */
    protected void waitForElementVisible(String elementName) throws IOException {
        waitForElementVisible(elementName, 10000);
    }

    /**
     * Waits for an element to become visible with custom timeout.
     * Uses the self-healing chain to find the element first.
     */
    protected void waitForElementVisible(String elementName, long timeoutMs)
            throws IOException {
        try {
            element(elementName).waitForVisible(timeoutMs);
            log("Element visible: " + elementName);
        } catch (IOException e) {
            logError("Timeout waiting for element: " + elementName);
            throw e;
        }
    }

    /**
     * Asserts that an element is visible on the page.
     * Uses isVisible() which returns boolean without throwing.
     */
    protected void assertElementVisible(String elementName) throws IOException {
        if (!element(elementName).isVisible()) {
            throw new IOException("Element not visible: " + elementName);
        }
        log("Asserted visible: " + elementName);
    }

    /** Asserts element text matches exactly (after trimming). */
    protected void assertElementText(String elementName, String expectedText)
            throws IOException {
        String actual = element(elementName).getText();
        if (actual == null || !actual.trim().equals(expectedText.trim())) {
            throw new IOException("Expected text '" + expectedText
                    + "' but got '" + actual + "' for element: " + elementName);
        }
        log("Asserted text match for: " + elementName);
    }

    /** Asserts element text contains a substring. */
    protected void assertElementTextContains(String elementName, String expectedSubstring)
            throws IOException {
        String actual = element(elementName).getText();
        if (actual == null || !actual.contains(expectedSubstring)) {
            throw new IOException("Expected text containing '" + expectedSubstring
                    + "' but got '" + actual + "' for element: " + elementName);
        }
        log("Asserted text contains for: " + elementName);
    }

    /**
     * Takes a screenshot.
     * Reference: https://playwright.dev/java/docs/api/class-page#page-screenshot
     */
    protected void takeScreenshot(String screenshotName) throws IOException {
        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String filePath = "screenshots/current/" + screenshotName + "_" + timestamp + ".png";
        try {
            engine.takeScreenshot(filePath);
            log("Screenshot saved: " + filePath);
        } catch (Exception e) {
            throw new IOException("Failed to take screenshot: " + screenshotName, e);
        }
    }

    /**
     * Presses a keyboard key.
     * Reference: https://playwright.dev/java/docs/api/class-keyboard#keyboard-press
     */
    protected void pressKey(String key) throws IOException {
        try {
            engine.pressKey(key);
        } catch (Exception e) {
            throw new IOException("Failed to press key: " + key, e);
        }
    }

    protected void sleep(long milliseconds) {
        try {
            log("Sleeping for " + milliseconds + "ms");
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** Returns the PlaywrightEngine (replaces getMcp()). */
    protected PlaywrightEngine getEngine() { return engine; }

    /** Returns the Playwright Page for direct access. */
    protected Page getPage() { return engine.getPage(); }

    protected LocatorRegistry getLocatorRegistry() { return locatorRegistry; }

    protected HealingMetrics getHealingMetrics() { return healingMetrics; }

    protected void printHealingReport() { healingMetrics.printHealingReport(); }

    protected String getPageName() { return this.getClass().getSimpleName(); }

    protected void log(String message) {
        System.out.println("[" + getPageName() + "] " + message);
    }

    protected void logError(String message) {
        System.err.println("[" + getPageName() + "] ERROR: " + message);
    }
}
