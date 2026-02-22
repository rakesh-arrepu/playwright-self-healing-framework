package framework.pages;

import com.microsoft.playwright.Locator;
import framework.healing.HealingMetrics;
import framework.locators.LocatorRegistry;
import framework.locators.LocatorRegistry.LocatorStrategy;
import framework.playwright.PlaywrightEngine;

import java.io.IOException;

/**
 * AddRemoveElementsPage - Page object for the-internet.herokuapp.com/add_remove_elements/
 *
 * Handles the Add/Remove Elements page where clicking "Add Element" creates
 * Delete buttons and clicking "Delete" removes them. Uses direct Playwright
 * locators for dynamic delete buttons (positions shift on add/remove) and
 * self-healing locators for static elements (Add button, heading, homepage link).
 */
public class AddRemoveElementsPage extends BasePage {

    public static final String HOMEPAGE_ADD_REMOVE_LINK = "homepageAddRemoveLink";
    public static final String ADD_BUTTON = "addElementButton";
    public static final String PAGE_HEADING = "addRemovePageHeading";

    public AddRemoveElementsPage(PlaywrightEngine engine, LocatorRegistry locatorRegistry, HealingMetrics healingMetrics) {
        super(engine, locatorRegistry, healingMetrics);
    }

    public void initializeLocators() {
        log("Initializing locators for AddRemoveElementsPage");

        locatorRegistry.addElement(HOMEPAGE_ADD_REMOVE_LINK,
                new LocatorStrategy("css", "a[href='/add_remove_elements/']", 1),
                new LocatorStrategy("xpath", "//a[text()='Add/Remove Elements']", 2),
                new LocatorStrategy("xpath", "//a[contains(@href,'add_remove_elements')]", 3)
        );

        locatorRegistry.addElement(ADD_BUTTON,
                new LocatorStrategy("xpath", "//button[text()='Add Element']", 1),
                new LocatorStrategy("css", "div.example > button", 2),
                new LocatorStrategy("xpath", "//div[@class='example']/button[text()='Add Element']", 3)
        );

        locatorRegistry.addElement(PAGE_HEADING,
                new LocatorStrategy("css", "div.example h3", 1),
                new LocatorStrategy("xpath", "//h3[text()='Add/Remove Elements']", 2),
                new LocatorStrategy("xpath", "//div[@class='example']/h3", 3)
        );

        log("Locators initialized successfully");
    }

    public void navigateToAddRemovePage() throws IOException {
        log("Navigating to Add/Remove Elements page via homepage");
        navigateToHomePage();
        element(HOMEPAGE_ADD_REMOVE_LINK).click();
        log("Reached Add/Remove Elements page");
    }

    public void clickAddElement() throws IOException {
        element(ADD_BUTTON).click();
        log("Clicked Add Element button");
    }

    /**
     * Clicks the delete button at the given position (1-based).
     * Uses direct Playwright locator since delete buttons are dynamic.
     *
     * BEFORE (MCP): mcp.clickElement("xpath", "//div[@id='elements']/button[" + position + "]")
     * AFTER:        getPage().locator(...).click()
     */
    public void clickDeleteButton(int position) throws IOException {
        try {
            getPage().locator("xpath=//div[@id='elements']/button[" + position + "]").click();
            log("Clicked Delete button at position " + position);
        } catch (Exception e) {
            throw new IOException("Failed to click delete button at position " + position, e);
        }
    }

    /**
     * Verifies the exact number of delete buttons on the page.
     * Uses Playwright's Locator.count() -- much cleaner than the MCP approach
     * of trying to find button[N+1] and expecting failure.
     *
     * Reference: https://playwright.dev/java/docs/api/class-locator#locator-count
     */
    public void verifyDeleteButtonCount(int expectedCount) throws IOException {
        try {
            Locator deleteButtons = getPage()
                    .locator("xpath=//div[@id='elements']/button");
            int actualCount = deleteButtons.count();

            if (actualCount != expectedCount) {
                throw new AssertionError("Expected " + expectedCount
                        + " delete button(s) but found " + actualCount);
            }
            log("Verified " + expectedCount + " delete button(s) on the page");
        } catch (AssertionError e) {
            throw e;
        } catch (Exception e) {
            // If the #elements div doesn't exist yet (0 buttons expected)
            if (expectedCount == 0) {
                log("Verified 0 delete buttons on the page");
                return;
            }
            throw new IOException("Failed to verify delete button count", e);
        }
    }

    public String getPageHeading() throws IOException {
        return element(PAGE_HEADING).getText();
    }

    public void verifyPageLoaded() throws IOException {
        log("Verifying Add/Remove Elements page loaded");
        assertElementVisible(PAGE_HEADING);
        assertElementVisible(ADD_BUTTON);
        log("Add/Remove Elements page loaded successfully");
    }
}
