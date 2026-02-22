package framework.healing;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.TimeoutError;
import com.microsoft.playwright.options.MouseButton;
import com.microsoft.playwright.options.WaitForSelectorState;
import framework.locators.LocatorRegistry;
import framework.locators.LocatorRegistry.LocatorStrategy;
import framework.playwright.PlaywrightEngine;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Self-healing element that tries multiple locator strategies sorted by
 * success rate. Uses Playwright's Locator.waitFor() as the DOM probe,
 * then returns the Locator for the caller to perform actions on.
 *
 * Playwright's auto-waiting handles actionability checks (visible, stable,
 * enabled, receives events) AFTER the locator is resolved.
 *
 * Reference: https://playwright.dev/java/docs/actionability
 */
public class SelfHealingElement {

    private static final int MAX_RETRY_ATTEMPTS = 3;
    private static final long PROBE_TIMEOUT_MS = 3000;  // Reduced from 5000 (MCP was slower)
    private static final long RETRY_DELAY_MS = 300;     // Reduced from 500

    private final String elementName;
    private final PlaywrightEngine engine;
    private final LocatorRegistry registry;
    private final HealingMetrics metrics;

    public SelfHealingElement(String elementName, PlaywrightEngine engine,
                              LocatorRegistry registry, HealingMetrics metrics) {
        this.elementName = elementName;
        this.engine = engine;
        this.registry = registry;
        this.metrics = metrics;
    }

    // ──────────────────────────────────────────────────
    // Action Methods
    // ──────────────────────────────────────────────────

    /**
     * Clicks the element using self-healing locator resolution.
     *
     * Playwright auto-waits for: visible, stable, receives events, enabled.
     * Reference: https://playwright.dev/java/docs/actionability
     */
    public void click() throws IOException {
        System.out.println("[SelfHealing] Attempting to click: " + elementName);
        Locator locator = findElementWithHealing();
        if (locator == null) {
            throw new IOException("All strategies failed for element: " + elementName);
        }
        try {
            locator.click();
            System.out.println("[SelfHealing] Successfully clicked: " + elementName);
        } catch (Exception e) {
            throw new IOException("Failed to click: " + elementName, e);
        }
    }

    /**
     * Types text into the element. Uses Playwright fill() which clears first.
     *
     * Playwright auto-waits for: visible, enabled, editable.
     * Reference: https://playwright.dev/java/docs/api/class-locator#locator-fill
     */
    public void typeText(String text) throws IOException {
        System.out.println("[SelfHealing] Attempting to type into: " + elementName);
        Locator locator = findElementWithHealing();
        if (locator == null) {
            throw new IOException("All strategies failed for element: " + elementName);
        }
        try {
            locator.fill(text);
            System.out.println("[SelfHealing] Successfully typed into: " + elementName);
        } catch (Exception e) {
            throw new IOException("Failed to type into: " + elementName, e);
        }
    }

    /**
     * Gets the text content of the element.
     *
     * Reference: https://playwright.dev/java/docs/api/class-locator#locator-text-content
     */
    public String getText() throws IOException {
        System.out.println("[SelfHealing] Attempting to get text: " + elementName);
        Locator locator = findElementWithHealing();
        if (locator == null) {
            throw new IOException("All strategies failed for element: " + elementName);
        }
        try {
            String text = locator.textContent();
            System.out.println("[SelfHealing] Got text from: " + elementName);
            return text;
        } catch (Exception e) {
            throw new IOException("Failed to get text: " + elementName, e);
        }
    }

    /**
     * Hovers over the element.
     *
     * Playwright auto-waits for: visible, stable, receives events.
     * Reference: https://playwright.dev/java/docs/api/class-locator#locator-hover
     */
    public void hover() throws IOException {
        System.out.println("[SelfHealing] Attempting to hover: " + elementName);
        Locator locator = findElementWithHealing();
        if (locator == null) {
            throw new IOException("All strategies failed for element: " + elementName);
        }
        try {
            locator.hover();
            System.out.println("[SelfHealing] Successfully hovered: " + elementName);
        } catch (Exception e) {
            throw new IOException("Failed to hover: " + elementName, e);
        }
    }

    /**
     * Double-clicks the element.
     *
     * Reference: https://playwright.dev/java/docs/api/class-locator#locator-dblclick
     */
    public void doubleClick() throws IOException {
        System.out.println("[SelfHealing] Attempting to double-click: " + elementName);
        Locator locator = findElementWithHealing();
        if (locator == null) {
            throw new IOException("All strategies failed for element: " + elementName);
        }
        try {
            locator.dblclick();
            System.out.println("[SelfHealing] Successfully double-clicked: " + elementName);
        } catch (Exception e) {
            throw new IOException("Failed to double-click: " + elementName, e);
        }
    }

    /**
     * Right-clicks the element.
     *
     * Reference: https://playwright.dev/java/docs/api/class-locator#locator-click
     */
    public void rightClick() throws IOException {
        System.out.println("[SelfHealing] Attempting to right-click: " + elementName);
        Locator locator = findElementWithHealing();
        if (locator == null) {
            throw new IOException("All strategies failed for element: " + elementName);
        }
        try {
            locator.click(new Locator.ClickOptions().setButton(MouseButton.RIGHT));
            System.out.println("[SelfHealing] Successfully right-clicked: " + elementName);
        } catch (Exception e) {
            throw new IOException("Failed to right-click: " + elementName, e);
        }
    }

    // ──────────────────────────────────────────────────
    // New methods (not in MCP version)
    // ──────────────────────────────────────────────────

    /**
     * Checks if the element is visible using the healing chain.
     * Returns false instead of throwing if no strategy works.
     */
    public boolean isVisible() {
        try {
            Locator locator = findElementWithHealing();
            return locator != null && locator.isVisible();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Waits for the element to become visible with a custom timeout.
     *
     * Reference: https://playwright.dev/java/docs/api/class-locator#locator-wait-for
     */
    public void waitForVisible(long timeoutMs) throws IOException {
        Locator locator = findElementWithHealing();
        if (locator == null) {
            throw new IOException("All strategies failed for element: " + elementName);
        }
        try {
            locator.waitFor(new Locator.WaitForOptions()
                    .setState(WaitForSelectorState.VISIBLE)
                    .setTimeout(timeoutMs));
        } catch (TimeoutError e) {
            throw new IOException("Timeout waiting for visible: " + elementName, e);
        }
    }

    /**
     * Clears the element's text content.
     *
     * Reference: https://playwright.dev/java/docs/api/class-locator#locator-clear
     */
    public void clear() throws IOException {
        Locator locator = findElementWithHealing();
        if (locator == null) {
            throw new IOException("All strategies failed for element: " + elementName);
        }
        try {
            locator.clear();
        } catch (Exception e) {
            throw new IOException("Failed to clear: " + elementName, e);
        }
    }

    /**
     * Checks a checkbox (idempotent -- does nothing if already checked).
     *
     * Reference: https://playwright.dev/java/docs/api/class-locator#locator-check
     */
    public void check() throws IOException {
        Locator locator = findElementWithHealing();
        if (locator == null) {
            throw new IOException("All strategies failed for element: " + elementName);
        }
        try {
            locator.check();
        } catch (Exception e) {
            throw new IOException("Failed to check: " + elementName, e);
        }
    }

    /**
     * Unchecks a checkbox (idempotent -- does nothing if already unchecked).
     *
     * Reference: https://playwright.dev/java/docs/api/class-locator#locator-uncheck
     */
    public void uncheck() throws IOException {
        Locator locator = findElementWithHealing();
        if (locator == null) {
            throw new IOException("All strategies failed for element: " + elementName);
        }
        try {
            locator.uncheck();
        } catch (Exception e) {
            throw new IOException("Failed to uncheck: " + elementName, e);
        }
    }

    // ──────────────────────────────────────────────────
    // Core Healing Algorithm
    // ──────────────────────────────────────────────────

    /**
     * Probes the DOM using each locator strategy in success-rate order.
     *
     * Uses Locator.waitFor() as the probe mechanism:
     * - waitFor() checks that the element exists and matches the selector
     * - On success, returns the Locator for the caller to perform actions
     * - On TimeoutError, moves to the next strategy
     *
     * This preserves the self-healing chain while leveraging Playwright's
     * auto-waiting for the actual action (click, fill, etc.).
     *
     * Reference: https://playwright.dev/java/docs/api/class-locator#locator-wait-for
     */
    private Locator findElementWithHealing() {
        LocatorRegistry.ElementLocator elementLocator = registry.getElement(elementName);
        if (elementLocator == null) {
            System.out.println("[SelfHealing] Element not registered: " + elementName);
            return null;
        }

        List<LocatorStrategy> strategies = elementLocator.getStrategiesBySuccessRate();
        if (strategies.isEmpty()) {
            System.out.println("[SelfHealing] No strategies for element: " + elementName);
            return null;
        }

        List<LocatorStrategy> attemptedStrategies = new ArrayList<>();

        for (LocatorStrategy strategy : strategies) {
            attemptedStrategies.add(strategy);

            for (int attempt = 1; attempt <= MAX_RETRY_ATTEMPTS; attempt++) {
                try {
                    System.out.printf("[SelfHealing]   -> Trying: %s=%s (success rate: %.1f%%)%n",
                            strategy.getStrategy(), strategy.getValue(),
                            registry.getSuccessRate(elementName, strategy) * 100);

                    // Convert strategy to Playwright Locator
                    Locator locator = engine.resolveLocator(strategy);

                    // Probe: waitFor checks the element exists in the DOM
                    locator.waitFor(new Locator.WaitForOptions()
                            .setTimeout(PROBE_TIMEOUT_MS));

                    // Success -- record and return the Locator
                    System.out.printf("[SelfHealing]   Found with: %s=%s%n",
                            strategy.getStrategy(), strategy.getValue());
                    registry.recordSuccess(elementName, strategy);
                    metrics.recordHealingSuccess(elementName, strategy);
                    return locator;

                } catch (TimeoutError e) {
                    if (attempt < MAX_RETRY_ATTEMPTS) {
                        System.out.printf("[SelfHealing]   Attempt %d failed, retrying...%n",
                                attempt);
                        try {
                            Thread.sleep(RETRY_DELAY_MS);
                        } catch (InterruptedException ie) {
                            Thread.currentThread().interrupt();
                        }
                    } else {
                        System.out.printf("[SelfHealing]   Failed with: %s after %d attempts%n",
                                strategy.getStrategy(), MAX_RETRY_ATTEMPTS);
                        registry.recordFailure(elementName, strategy);
                    }
                } catch (Exception e) {
                    // Non-timeout exceptions (invalid selector, etc.)
                    System.out.printf("[SelfHealing]   Error with %s: %s%n",
                            strategy.getStrategy(), e.getMessage());
                    registry.recordFailure(elementName, strategy);
                    break; // Skip remaining retries for this strategy
                }
            }
        }

        // All strategies exhausted
        System.out.println("[SelfHealing] All strategies failed for: " + elementName);
        metrics.recordHealingFailure(elementName, attemptedStrategies);
        return null;
    }

    // ──────────────────────────────────────────────────
    // Utility
    // ──────────────────────────────────────────────────

    public String getElementName() {
        return elementName;
    }

    public String getHealingStats() {
        HealingMetrics.ElementHealingStats stats = metrics.getElementStats(elementName);
        if (stats == null) return "No stats for: " + elementName;
        return String.format("%s: %.1f%% success (%d/%d attempts)",
                elementName, stats.getHealingSuccessRate(),
                stats.getSuccessfulHeals(), stats.getTotalAttempts());
    }
}
