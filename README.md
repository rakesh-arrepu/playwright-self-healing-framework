# Playwright Self-Healing Test Framework

> **Self-Healing Test Automation with Playwright Java and Cucumber BDD**

A test automation framework that combines **Playwright Java**, **Self-Healing Locators**, and **Cucumber BDD** to deliver resilient test execution. Multiple locator strategies per element with success-rate sorting ensure tests survive DOM changes without manual locator updates.

Migrated from the [Selenium-MCP Framework](https://github.com/rakesh-arrepu/selenium-mcp-framework), eliminating the Node.js MCP intermediary layer for direct browser communication via CDP/WebSocket.

---

## Key Features

- **Self-Healing Locators**: Automatic fallback through multiple locator strategies, sorted by success rate
- **Intelligent Learning**: Tracks success/failure per locator strategy and optimizes selection over time
- **Zero External Dependencies**: Playwright bundles its own browsers -- no Node.js, no WebDriver, no MCP server
- **Cross-Browser Support**: Chromium, Firefox, and WebKit from a single API
- **BDD with Cucumber**: Full Gherkin scenario support with tagged execution
- **Playwright Tracing**: DOM snapshots, screenshots, network, and console at every action
- **Comprehensive Metrics**: Detailed per-element healing reports identifying brittle and robust elements
- **Page Object Model**: Clean POM architecture with `BasePage` inheritance and element name constants

---

## Architecture

```text
Cucumber BDD (.feature files)
  -> Step Definitions (stepdefinitions/)
    -> Page Objects (pages/ extending BasePage)
      -> SelfHealingElement (healing/) -- retry/fallback chain
        -> LocatorRegistry (locators/) -- multi-strategy, JSON-persisted
          -> PlaywrightEngine (playwright/) -- direct CDP/WebSocket
            -> Browser (Chromium, Firefox, WebKit)
```

### Design Patterns

| Pattern | Implementation |
| --- | --- |
| Page Object Model | `BasePage` + page subclasses with element constants |
| Chain of Responsibility | Locator fallback chain in `SelfHealingElement` |
| Strategy | `LocatorStrategy` objects selected dynamically by success rate |
| Registry | `LocatorRegistry` -- in-memory + JSON persistence |
| Decorator | `SelfHealingElement` wraps all browser actions with healing |

---

## Quick Start

### Prerequisites

- **Java 21+**
- **Maven 3.6+**

No Node.js required -- Playwright downloads its own browser binaries.

### Installation

1. **Clone the repository**:

   ```bash
   git clone <repository-url>
   cd playwright-self-healing-framework
   ```

2. **Build the project** (auto-installs Playwright browsers):

   ```bash
   mvn clean install
   ```

3. **Run tests**:

   ```bash
   mvn test
   ```

---

## Project Structure

```text
playwright-self-healing-framework/
├── src/
│   ├── main/java/framework/
│   │   ├── playwright/
│   │   │   ├── PlaywrightEngine.java          # Browser lifecycle + strategy-to-locator bridge
│   │   │   └── PlaywrightConfig.java          # System property configuration
│   │   ├── locators/
│   │   │   └── LocatorRegistry.java           # Element-to-strategies store, JSON persistence
│   │   ├── healing/
│   │   │   ├── SelfHealingElement.java        # Core healing algorithm with Locator.waitFor() probe
│   │   │   └── HealingMetrics.java            # Per-element performance tracking and reports
│   │   └── pages/
│   │       ├── BasePage.java                  # POM base class (element(), navigateTo(), assertions)
│   │       ├── LoginPage.java                 # Login page (the-internet.herokuapp.com/login)
│   │       ├── CheckboxPage.java              # Checkboxes page (elements without IDs)
│   │       └── AddRemoveElementsPage.java     # Add/Remove Elements page (dynamic elements)
│   └── test/
│       ├── java/
│       │   ├── runners/
│       │   │   └── RunCucumberTest.java       # Cucumber JUnit runner
│       │   └── stepdefinitions/
│       │       ├── LoginSteps.java            # Login feature step definitions
│       │       ├── CheckboxSteps.java         # Checkbox feature step definitions
│       │       └── AddRemoveElementsSteps.java # Add/Remove feature step definitions
│       └── resources/
│           ├── features/
│           │   ├── login.feature              # Login scenarios (3 scenarios)
│           │   ├── checkbox.feature           # Checkbox scenarios (3 scenarios)
│           │   └── add_remove_elements.feature # Add/Remove scenarios (10 scenarios)
│           └── locators/
│               └── locators.json             # Locator configuration with success stats
├── pom.xml
├── CLAUDE.md
└── README.md
```

---

## Test Coverage

All tests target [the-internet.herokuapp.com](https://the-internet.herokuapp.com). There are **16 scenarios** across 3 feature files:

### Login (`@login` -- 3 scenarios)

- Successful login with valid credentials
- Login fails with invalid password
- Login fails with non-existent user

### Checkboxes (`@checkbox` -- 3 scenarios)

- Verify checkboxes page displays correct heading
- Toggle first checkbox on and off
- Toggle second checkbox off and on

### Add/Remove Elements (`@add_remove` -- 10 scenarios)

- Verify page heading
- Add single and multiple elements
- Delete elements and verify count changes
- No delete buttons present initially
- Add and delete returns to empty state
- Add many elements and verify all present
- Delete all elements one by one
- Delete from middle shifts remaining
- Add, delete, and add more elements

---

## How It Works

### Self-Healing Element Discovery

When you interact with an element, the framework:

1. **Retrieves all registered locator strategies** for that element
2. **Sorts strategies by success rate** (higher rate wins; on tie, lower priority number wins)
3. **Probes DOM with `Locator.waitFor()`** -- 3s timeout per probe, 3 retries per strategy, 300ms delay
4. **Returns Playwright Locator** for the action (click, fill, etc.) with auto-waiting
5. **Records success/failure** counts for continuous learning
6. **Persists stats to locators.json** at test teardown for future runs

### Example

```java
// Traditional Playwright (brittle):
page.locator("#login-btn").click();

// Self-healing:
element("loginButton").click();
```

Behind the scenes, the framework tries strategies in success-rate order:

1. `css=button[type='submit']` (100% success rate)
2. `css=button.radius` (if #1 fails)
3. `xpath=//button[@type='submit']` (if #2 fails)
4. `css=#login button` (if #3 fails)

---

## Running Tests

```bash
# Run all tests
mvn test

# Run a specific feature file
mvn test -Dcucumber.options="src/test/resources/features/login.feature"

# Run by tag
mvn test -Dcucumber.options="--tags @login"

# Cross-browser testing
mvn test -Dbrowser=firefox
mvn test -Dbrowser=webkit

# Headless mode (for CI)
mvn test -Dheadless=true

# Disable tracing
mvn test -Dtracing=false

# Enable video recording
mvn test -Dvideo=true

# View Playwright traces
npx playwright show-trace target/traces/login-trace.zip
```

---

## Configuration

### System Properties

| Property | Default | Description |
| --- | --- | --- |
| `browser` | `chromium` | Browser: chromium, firefox, webkit |
| `headless` | `false` | Headless mode for CI |
| `tracing` | `true` | Playwright trace recording |
| `video` | `false` | Video recording |
| `timeout` | `30000` | Default action timeout (ms) |

### Locator Registry (locators.json)

Each element has multiple fallback strategies with priority and tracked success stats:

```json
{
  "loginButton": [
    {
      "strategy": "css",
      "value": "button[type='submit']",
      "priority": 1,
      "successCount": 1,
      "failureCount": 0,
      "successRate": "100.00%"
    },
    {
      "strategy": "css",
      "value": "button.radius",
      "priority": 2,
      "successCount": 0,
      "failureCount": 0,
      "successRate": "50.00%"
    }
  ]
}
```

The registry tracks **13 elements** with **41 locator strategies** across all page objects.

---

## Supported Locator Strategies

| Strategy | Example | Playwright API |
| --- | --- | --- |
| `id` | `username` | `page.locator("id=username")` |
| `css` | `button.radius` | `page.locator("button.radius")` |
| `xpath` | `//button[@type='submit']` | `page.locator("xpath=//button[@type='submit']")` |
| `name` | `username` | `page.locator("[name='username']")` |
| `role` | `BUTTON` | `page.getByRole(AriaRole.BUTTON)` |
| `label` | `Username` | `page.getByLabel("Username")` |
| `placeholder` | `Enter username` | `page.getByPlaceholder("Enter username")` |
| `testId` | `login-btn` | `page.getByTestId("login-btn")` |
| `text` | `Log in` | `page.getByText("Log in")` |

---

## Key Files

| File | Purpose |
| --- | --- |
| `PlaywrightEngine.java` | Creates Playwright, launches browser, maps LocatorStrategy to Locator. Supports tracing and screenshots. |
| `PlaywrightConfig.java` | System property configuration for browser, headless, tracing, video, timeout. |
| `LocatorRegistry.java` | Stores element-to-strategies mappings, tracks success/failure counts, loads/saves JSON. |
| `SelfHealingElement.java` | Core healing: tries strategies by success rate, probes with waitFor(), retries 3x. |
| `HealingMetrics.java` | Aggregates per-element stats, identifies brittle (<80%) and robust (100%) elements. |
| `BasePage.java` | POM base with `element()`, `navigateTo()`, `waitForElementVisible()`, `assertElementVisible()`. |

---

## Dependencies

| Dependency | Version | Purpose |
| --- | --- | --- |
| Playwright Java | 1.50.0 | Browser automation (Chromium, Firefox, WebKit) |
| Cucumber (Java + JUnit) | 7.14.0 | BDD framework |
| Jackson (Databind + Core) | 2.15.3 | JSON processing for locators and metrics |
| JUnit 4 | 4.13.2 | Test runner |

---

## Comparison: Selenium-MCP vs Playwright

| Aspect | Selenium-MCP (original) | Playwright (this project) |
| --- | --- | --- |
| Browser communication | JSON-RPC 2.0 via stdio to Node.js MCP server | Direct CDP/WebSocket |
| External dependencies | Node.js + npm + `@executeautomation/mcp-selenium` | None (Playwright bundles browsers) |
| Cross-browser | Chrome, Firefox | Chromium, Firefox, WebKit |
| Auto-waiting | Manual waits | Built-in actionability checks |
| Tracing | Screenshots only | Full DOM snapshots + network + console |
| Element probe | `mcp.findElement()` (5s timeout) | `Locator.waitFor()` (3s timeout) |
| Text input | `sendKeys()` (appends) | `fill()` (clears + sets) |
| Dynamic elements | Try N+1, expect failure | `locator.count()` |
| Lines of code (engine) | 620 (MCPSeleniumClient) | 190 (PlaywrightEngine) |

---

## License

This project is licensed under the MIT License.
