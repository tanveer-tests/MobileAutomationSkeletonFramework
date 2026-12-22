# Mobile Automation Skeleton Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Dummy, compilable Appium + Java + Maven + Cucumber/TestNG + Allure skeleton for Android and iOS, run locally.

**Architecture:** Cucumber features run through a TestNG runner (`AbstractTestNGCucumberTests`). A Cucumber `@Before` hook starts a ThreadLocal `AppiumDriver` (UiAutomator2 or XCUITest, chosen by the `platform` config key); `@After` attaches a screenshot on failure and quits. Page objects extend a `BasePage` with explicit waits. Allure results come from the `allure-cucumber8-jvm` plugin.

**Tech Stack:** Java 21 (release target; JDK 25 installed), Maven (IntelliJ-bundled `mvn`), Appium java-client 11.1.0, Cucumber 8.1.0 (`cucumber-java`, `cucumber-testng`, which brings TestNG transitively), Allure BOM 3.2.0 + `allure-cucumber8-jvm`, `allure-maven` plugin 3.2.1, logback-classic 1.6.10, surefire 3.7.0, compiler plugin 3.16.0. Versions checked on Maven Central 2026-12-22.

**Spec:** user answers in session: Android + iOS, Cucumber + TestNG, local execution only, Allure reporting.

## Global Constraints

- Base package: `com.framework` under `src/test/java` (everything is test scope; no `src/main`).
- No real locators, apps or credentials: use `TODO_FILL_FROM_SOURCE_*` placeholders.
- No hard waits (`Thread.sleep`); use `WebDriverWait`.
- Config precedence: `-Dkey=value` system property > `src/test/resources/config.properties`.
- No git commits unless the user asks.

## Review Focus

1. Missing config key → fail fast with `IllegalStateException("Missing config key: <key>")`, not an NPE deep in Appium. (Task 1)
2. Unknown `platform` value → `IllegalArgumentException` naming the value. (Task 2)
3. Appium server not running → driver creation error surfaces in the scenario, and `@After` must not NPE on a null driver. (Task 2)
4. Failed scenario → screenshot attached in Allure. (Task 2, verified on a real device only)
5. Glue/feature mismatch → caught by Cucumber dry-run without a device. (Task 3)

---

### Task 1: Maven build + config

**Files:**
- Create: `pom.xml`, `src/test/java/com/framework/config/Config.java`, `src/test/resources/config.properties`, `src/test/resources/allure.properties`
- Modify: `.gitignore` (add `target/`)

**Interfaces:**
- Produces: `static String Config.get(String key)`; throws `IllegalStateException("Missing config key: " + key)` if absent.

- [ ] **Step 1:** `pom.xml`: `maven.compiler.release=21`, UTF-8, deps above (Allure BOM imported), surefire runs `**/TestRunner.java`, `allure-maven` configured with `resultsDirectory` = `target/allure-results`.
- [ ] **Step 2:** `config.properties` keys: `platform=android`, `appium.url=http://127.0.0.1:4723`, `android.deviceName`, `android.app`, `ios.deviceName`, `ios.platformVersion`, `ios.app` (placeholders), `wait.seconds=10`. `allure.properties`: `allure.results.directory=target/allure-results`.
- [ ] **Step 3:** `Config` loads the properties file once from the classpath.
- [ ] **Step 4: Verify** — `mvn -q test-compile` → BUILD SUCCESS.

### Task 2: Driver + hooks

**Files:**
- Create: `src/test/java/com/framework/driver/DriverManager.java`, `src/test/java/com/framework/hooks/Hooks.java`, `src/test/resources/logback-test.xml` (INFO to console)

**Interfaces:**
- Consumes: `Config.get`
- Produces: `static void DriverManager.start()`, `static AppiumDriver DriverManager.get()`, `static void DriverManager.quit()` (null-safe, clears ThreadLocal).

- [ ] **Step 1:** `start()` switches on `Config.get("platform")`: `android` → `AndroidDriver` + `UiAutomator2Options`, `ios` → `IOSDriver` + `XCUITestOptions`, else `IllegalArgumentException("Unsupported platform: " + p)`.
- [ ] **Step 2:** `Hooks`: `@Before` → `start()`; `@After(Scenario s)` → if `s.isFailed()` and driver non-null, `s.attach(screenshotBytes, "image/png", "failure")`; then `quit()`.
- [ ] **Step 3: Verify** — `mvn -q test-compile` → BUILD SUCCESS.

### Task 3: Page objects, feature, steps, runner

**Files:**
- Create: `src/test/java/com/framework/pages/BasePage.java`, `src/test/java/com/framework/pages/LoginPage.java`, `src/test/java/com/framework/steps/LoginSteps.java`, `src/test/java/com/framework/runners/TestRunner.java`, `src/test/resources/features/login.feature`

**Interfaces:**
- Consumes: `DriverManager.get()`, `Config.get("wait.seconds")`
- Produces: `BasePage` protected `click(By)`, `type(By, String)`, `isDisplayed(By)`; `LoginPage.login(String user, String pass)`, `LoginPage.isHomeVisible()`.

- [ ] **Step 1:** Locators are `AppiumBy.accessibilityId("TODO_FILL_FROM_SOURCE_<name>")`; accessibility id works on both platforms, so no per-platform locator switch.
- [ ] **Step 2:** Feature `login.feature` with one `@smoke` scenario: given app launched, when login with synthetic user `test.user` / password from env `APP_PASSWORD`, then home is visible (TestNG `Assert.assertTrue` with message).
- [ ] **Step 3:** `TestRunner extends AbstractTestNGCucumberTests`, `features = "src/test/resources/features"`, `glue = "com.framework"`, plugins `pretty` + the Allure Cucumber 8 plugin class (verify exact FQN from the jar).
- [ ] **Step 4: Verify** — `mvn test -Dcucumber.execution.dry-run=true` → 1 scenario, no undefined steps, BUILD SUCCESS; `target/allure-results/*-result.json` exists.

### Task 4: Allure report + README

**Files:**
- Modify: `README.md`

- [ ] **Step 1:** README: prerequisites (JDK 21+, Maven, Appium 2+ with `uiautomator2`/`xcuitest` drivers), placeholders to fill, run commands (`mvn test`, `-Dplatform=ios`, `-Dcucumber.filter.tags=@smoke`), report (`mvn allure:serve` / `allure:report`).
- [ ] **Step 2: Verify** — `mvn allure:report` → HTML report generated under `target/` (exact folder per plugin output).

**Out of scope (YAGNI):** cloud execution, parallel runs / `testng.xml`, retries, per-environment config files, AspectJ `@Step` (Cucumber steps already appear as Allure steps).
