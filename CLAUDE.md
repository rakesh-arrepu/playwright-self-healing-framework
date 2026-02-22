# CLAUDE.md

This file provides guidance to Claude Code when working with this repository.

## Build & Test Commands

```bash
mvn clean install                # Build + install Playwright browsers + run tests
mvn test                         # Run all tests
mvn clean compile                # Compile only (no tests)
mvn test -Dcucumber.options="src/test/resources/features/login.feature"  # Run specific feature
mvn test -Dcucumber.options="--tags @login"                              # Run by tag
mvn test -Dbrowser=firefox -Dheadless=true                               # Firefox headless
mvn test -Dbrowser=webkit                                                # WebKit
```

**Prerequisites:** Java 21+, Maven 3.6+. No Node.js needed -- Playwright bundles its own browsers.

## Architecture

This is a Playwright Java test framework with self-healing locator capabilities and Cucumber BDD:

```text
Cucumber BDD (.feature files)
  -> Step Definitions (stepdefinitions/)
    -> Page Objects (pages/ extending BasePage)
      -> SelfHealingElement (healing/) -- retry/fallback chain
        -> LocatorRegistry (locators/) -- multi-strategy, JSON-persisted
          -> PlaywrightEngine (playwright/) -- direct CDP/WebSocket
            -> Browser (Chromium, Firefox, WebKit)
```

### Core Concepts

- **Self-Healing Locators**: Each element has multiple `LocatorStrategy` entries (id, css, xpath, etc.) with priorities. `SelfHealingElement.findElementWithHealing()` tries strategies sorted by success rate. Uses `Locator.waitFor()` as DOM probe (3s timeout, 3 retries, 300ms delay). Success/failure counts persist to `locators.json`.

- **PlaywrightEngine**: Manages Playwright lifecycle (create -> launch browser -> new context -> new page). Maps LocatorStrategy types to Playwright Locator instances via `resolveLocator()`. Supports tracing and video recording.

- **Page Object Model**: Pages extend abstract `BasePage`, define element name constants (`public static final String`), implement `initializeLocators()` to register strategies, and use `element("name")` to get a `SelfHealingElement`.

- **Test Lifecycle**: `@Before` hook creates PlaywrightEngine -> initializes browser -> loads LocatorRegistry -> creates page objects. `@After` prints metrics, saves registry, stops tracing, shuts down engine.

## Key Patterns

| Pattern | Implementation |
|---|---|
| Page Object Model | `BasePage` + page subclasses with element constants |
| Chain of Responsibility | Locator fallback chain in `SelfHealingElement` |
| Strategy | `LocatorStrategy` objects selected dynamically by success rate |
| Registry | `LocatorRegistry` -- in-memory + JSON persistence |
| Decorator | `SelfHealingElement` wraps all browser actions with healing |

## Key Files

- `src/main/java/framework/playwright/PlaywrightEngine.java` -- Browser lifecycle, strategy-to-locator bridge
- `src/main/java/framework/playwright/PlaywrightConfig.java` -- System property configuration
- `src/main/java/framework/locators/LocatorRegistry.java` -- Element-to-strategies store, JSON serialization
- `src/main/java/framework/healing/SelfHealingElement.java` -- Core healing algorithm with Locator.waitFor() probe
- `src/main/java/framework/healing/HealingMetrics.java` -- Per-element success tracking, report generation
- `src/main/java/framework/pages/BasePage.java` -- POM base: `element()`, `navigateTo()`, `assertElementVisible()`
- `src/test/resources/locators/locators.json` -- Locator configuration (read at start, written at end with updated stats)

## Adding New Pages

1. Create class extending `BasePage` with element name constants
2. Implement `initializeLocators()` with 3-4 strategies per element (id, css, xpath, role, testId, etc.)
3. Add action methods that use `element("name").click()`, `.typeText()`, `.getText()`
4. Register locators in step definition `@Before` hook

## Configuration

System properties (set via `-D` flags):

| Property | Default | Description |
|---|---|---|
| `browser` | `chromium` | Browser type: chromium, firefox, webkit |
| `headless` | `false` | Headless mode for CI |
| `tracing` | `true` | Playwright trace recording |
| `video` | `false` | Video recording |
| `timeout` | `30000` | Default action timeout (ms) |
