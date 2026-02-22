package framework.playwright;

/**
 * System property-based configuration for Playwright.
 *
 * Usage: mvn test -Dbrowser=firefox -Dheadless=true -Dtracing=true -Dvideo=false
 *
 * Properties:
 *   browser  - "chromium" (default), "firefox", "webkit"
 *   headless - false (default) for debugging, true for CI
 *   tracing  - true (default) for Playwright traces
 *   video    - false (default) for video recording
 *   timeout  - 30000 (default) action timeout in ms
 */
public final class PlaywrightConfig {

    private PlaywrightConfig() {} // utility class

    /** Browser type: "chromium" (default), "firefox", "webkit" */
    public static String getBrowserType() {
        return System.getProperty("browser", "chromium");
    }

    /** Headless mode: false (default) for debugging, true for CI */
    public static boolean isHeadless() {
        return Boolean.parseBoolean(System.getProperty("headless", "false"));
    }

    /** Enable Playwright tracing: true (default) */
    public static boolean isTracingEnabled() {
        return Boolean.parseBoolean(System.getProperty("tracing", "true"));
    }

    /** Enable video recording: false (default) */
    public static boolean isVideoEnabled() {
        return Boolean.parseBoolean(System.getProperty("video", "false"));
    }

    /** Default action timeout in ms: 30000 (default) */
    public static double getDefaultTimeout() {
        return Double.parseDouble(System.getProperty("timeout", "30000"));
    }
}
