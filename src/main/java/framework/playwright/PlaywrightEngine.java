package framework.playwright;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import framework.locators.LocatorRegistry.LocatorStrategy;

import java.nio.file.Paths;

/**
 * Manages Playwright lifecycle and provides the bridge between
 * LocatorStrategy objects and Playwright Locator instances.
 *
 * Replaces MCPSeleniumClient by communicating directly with
 * browsers via CDP/WebSocket instead of JSON-RPC over stdio.
 *
 * Reference: https://playwright.dev/java/docs/api/class-playwright
 */
public class PlaywrightEngine {

    private Playwright playwright;
    private Browser browser;
    private BrowserContext context;
    private Page page;
    private boolean tracingActive = false;

    private final String browserType;
    private final boolean headless;

    public PlaywrightEngine() {
        this(PlaywrightConfig.getBrowserType(), PlaywrightConfig.isHeadless());
    }

    public PlaywrightEngine(String browserType, boolean headless) {
        this.browserType = browserType;
        this.headless = headless;
    }

    /**
     * Creates Playwright instance, launches browser, creates context and page.
     * Replaces: MCPSeleniumClient.startMCPServer() + startBrowser()
     *
     * Reference: https://playwright.dev/java/docs/api/class-playwright
     */
    public void initialize() {
        System.out.println("[PlaywrightEngine] Initializing...");
        playwright = Playwright.create();

        BrowserType.LaunchOptions launchOptions = new BrowserType.LaunchOptions()
                .setHeadless(headless);

        // Map browser name to Playwright browser type
        // Reference: https://playwright.dev/java/docs/browsers
        browser = switch (browserType.toLowerCase()) {
            case "firefox" -> playwright.firefox().launch(launchOptions);
            case "webkit", "safari" -> playwright.webkit().launch(launchOptions);
            default -> playwright.chromium().launch(launchOptions); // "chromium" or "chrome"
        };

        // Create context with optional video recording
        // Reference: https://playwright.dev/java/docs/videos
        Browser.NewContextOptions contextOptions = new Browser.NewContextOptions();
        if (PlaywrightConfig.isVideoEnabled()) {
            contextOptions.setRecordVideoDir(Paths.get("target/videos/"));
        }

        context = browser.newContext(contextOptions);
        context.setDefaultTimeout(PlaywrightConfig.getDefaultTimeout());

        page = context.newPage();
        System.out.println("[PlaywrightEngine] Initialized: " + browserType
                + " (headless=" + headless + ")");
    }

    /**
     * Converts a LocatorStrategy into a Playwright Locator.
     * This is the critical bridge between the self-healing registry
     * and Playwright's native API.
     *
     * Reference: https://playwright.dev/java/docs/locators
     */
    public Locator resolveLocator(LocatorStrategy strategy) {
        String type = strategy.getStrategy();
        String value = strategy.getValue();

        return switch (type) {
            // --- Selenium-compatible strategies ---
            case "id" -> page.locator("id=" + value);
            case "css" -> page.locator(value);
            case "xpath" -> page.locator("xpath=" + value);
            case "name" -> page.locator("[name='" + value + "']");
            case "className" -> page.locator("." + value);
            case "tagName" -> page.locator(value);

            // linkText: exact text match
            // Reference: https://playwright.dev/java/docs/api/class-page#page-get-by-text
            case "linkText" -> page.getByText(value,
                    new Page.GetByTextOptions().setExact(true));

            // partialLinkText: substring match
            case "partialLinkText" -> page.getByText(value);

            // --- Playwright-native strategies (new) ---
            // Reference: https://playwright.dev/java/docs/api/class-page#page-get-by-role
            case "role" -> page.getByRole(AriaRole.valueOf(value.toUpperCase()));

            // Reference: https://playwright.dev/java/docs/api/class-page#page-get-by-label
            case "label" -> page.getByLabel(value);

            // Reference: https://playwright.dev/java/docs/api/class-page#page-get-by-placeholder
            case "placeholder" -> page.getByPlaceholder(value);

            // Reference: https://playwright.dev/java/docs/api/class-page#page-get-by-test-id
            case "testId" -> page.getByTestId(value);

            // Reference: https://playwright.dev/java/docs/api/class-page#page-get-by-text
            case "text" -> page.getByText(value);

            default -> throw new IllegalArgumentException(
                    "Unknown locator strategy: " + type);
        };
    }

    /**
     * Navigates to a URL.
     * Replaces: mcp.navigate(url)
     *
     * Reference: https://playwright.dev/java/docs/api/class-page#page-navigate
     */
    public void navigate(String url) {
        page.navigate(url);
        System.out.println("[PlaywrightEngine] Navigated to: " + url);
    }

    /**
     * Takes a full-page screenshot.
     * Replaces: mcp.takeScreenshot(outputPath)
     *
     * Reference: https://playwright.dev/java/docs/api/class-page#page-screenshot
     */
    public void takeScreenshot(String outputPath) {
        page.screenshot(new Page.ScreenshotOptions()
                .setPath(Paths.get(outputPath))
                .setFullPage(true));
        System.out.println("[PlaywrightEngine] Screenshot saved: " + outputPath);
    }

    /**
     * Presses a keyboard key.
     * Replaces: mcp.pressKey(key)
     *
     * Reference: https://playwright.dev/java/docs/api/class-keyboard#keyboard-press
     */
    public void pressKey(String key) {
        page.keyboard().press(key);
    }

    /**
     * Starts Playwright tracing with screenshots, DOM snapshots, and sources.
     * NEW capability -- not available in the MCP version.
     *
     * Reference: https://playwright.dev/java/docs/trace-viewer-intro
     */
    public void startTracing(String traceName) {
        if (PlaywrightConfig.isTracingEnabled()) {
            context.tracing().start(new Tracing.StartOptions()
                    .setScreenshots(true)
                    .setSnapshots(true)
                    .setSources(true)
                    .setName(traceName));
            tracingActive = true;
            System.out.println("[PlaywrightEngine] Tracing started: " + traceName);
        }
    }

    /**
     * Stops tracing and saves to a zip file.
     * View traces: npx playwright show-trace target/traces/trace.zip
     *
     * Reference: https://playwright.dev/java/docs/api/class-tracing#tracing-stop
     */
    public void stopTracing(String outputPath) {
        if (tracingActive) {
            context.tracing().stop(new Tracing.StopOptions()
                    .setPath(Paths.get(outputPath)));
            tracingActive = false;
            System.out.println("[PlaywrightEngine] Trace saved: " + outputPath);
        }
    }

    /**
     * Returns the Playwright Page for direct access.
     * Used by AddRemoveElementsPage for dynamic element patterns.
     */
    public Page getPage() {
        return page;
    }

    /** Returns the BrowserContext for advanced scenarios. */
    public BrowserContext getContext() {
        return context;
    }

    /**
     * Shuts down everything in correct order.
     * Replaces: mcp.closeBrowser() + mcp.stopMCPServer()
     */
    public void shutdown() {
        System.out.println("[PlaywrightEngine] Shutting down...");
        if (tracingActive) {
            stopTracing("target/traces/final-trace.zip");
        }
        if (page != null) { page.close(); page = null; }
        if (context != null) { context.close(); context = null; }
        if (browser != null) { browser.close(); browser = null; }
        if (playwright != null) { playwright.close(); playwright = null; }
        System.out.println("[PlaywrightEngine] Shutdown complete.");
    }

    public boolean isInitialized() {
        return playwright != null && browser != null
                && browser.isConnected() && page != null && !page.isClosed();
    }
}
